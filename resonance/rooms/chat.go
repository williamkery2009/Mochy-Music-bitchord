// A memory-only fanout service. No playback API, history, account or party credentials.
package main

import (
    "log"
    "net/http"
    "os"
    "regexp"
    "strings"
    "sync"
    "time"
    "unicode/utf8"

    "github.com/gorilla/websocket"
)

type message struct {
    Sender string `json:"sender"`
    Text string `json:"text"`
}
type peer struct {
    id string
    out chan message
}
type relay struct {
    mu sync.Mutex
    rooms map[string]map[*peer]bool
    slots chan struct{}
}

var digest = regexp.MustCompile("^[0-9a-f]{64}$")
var upgrade = websocket.Upgrader{HandshakeTimeout: 8*time.Second}

func handler() http.Handler {
    r := &relay{rooms: make(map[string]map[*peer]bool), slots: make(chan struct{}, 500)}
    mux := http.NewServeMux()
    mux.HandleFunc("GET /healthz", func(w http.ResponseWriter, _ *http.Request) {
        w.Header().Set("Content-Type","application/json")
        w.Write([]byte(`{"ok":true,"prismChat":1}`))
    })
    mux.HandleFunc("GET /chat", r.chat)
    return mux
}

func (r *relay) chat(w http.ResponseWriter, req *http.Request) {
    room, id := req.Header.Get("X-Prism-Room"), req.Header.Get("X-Prism-Member")
    if !digest.MatchString(room) || !digest.MatchString(id) {
        http.Error(w, "Missing chat identity", 400)
        return
    }
    select {
    case r.slots <- struct{}{}:
        defer func(){ <-r.slots }()
    default:
        http.Error(w, "Busy", 503)
        return
    }
    c, err := upgrade.Upgrade(w,req,nil)
    if err != nil {return}
    defer c.Close()
    p := &peer{id,make(chan message,16)}
    r.mu.Lock()
    if r.rooms[room]==nil {r.rooms[room]=make(map[*peer]bool)}
    if len(r.rooms[room])>=50 {r.mu.Unlock(); return}
    r.rooms[room][p]=true
    r.mu.Unlock()
    defer func(){
        r.mu.Lock()
        delete(r.rooms[room],p)
        if len(r.rooms[room])==0 {delete(r.rooms,room)}
        close(p.out)
        r.mu.Unlock()
    }()
    c.SetReadLimit(2048)
    renew := func(string) error {return c.SetReadDeadline(time.Now().Add(80*time.Second))}
    renew("")
    c.SetPongHandler(renew)
    c.SetWriteDeadline(time.Now().Add(5*time.Second))
    if c.WriteMessage(websocket.TextMessage,[]byte("ready"))!=nil {return}
    go func(){
        defer c.Close()
        tick:=time.NewTicker(25*time.Second)
        defer tick.Stop()
        for {
            select {
            case m,ok:=<-p.out:
                if !ok {return}
                c.SetWriteDeadline(time.Now().Add(5*time.Second))
                if c.WriteJSON(m)!=nil {return}
            case <-tick.C:
                if c.WriteControl(websocket.PingMessage,nil,time.Now().Add(5*time.Second))!=nil {return}
            }
        }
    }()
    var next time.Time
    for {
        kind, data, err := c.ReadMessage()
        if err!=nil || kind!=websocket.TextMessage || !utf8.Valid(data) {return}
        body:=strings.TrimSpace(string(data))
        if body=="" || utf8.RuneCountInString(body)>280 || time.Now().Before(next) {return}
        next=time.Now().Add(400*time.Millisecond)
        r.mu.Lock()
        for target := range r.rooms[room] {
            select {
            case target.out <- message{p.id,body}:
            default: // A stalled reader cannot block other listeners.
            }
        }
        r.mu.Unlock()
    }
}

func main(){
    port:=os.Getenv("PORT")
    if port=="" {port="8000"}
    server:=http.Server{Addr:":"+port,Handler:handler(),ReadHeaderTimeout:8*time.Second,IdleTimeout:60*time.Second}
    log.Fatal(server.ListenAndServe())
}
