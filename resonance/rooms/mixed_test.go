package main

import (
    "encoding/json"
    "fmt"
    "io"
    "net/http"
    "strings"
    "testing"
    "time"

    "github.com/gorilla/websocket"
)

// Two opt-in Prism sockets plus an unextended BitChord 1.11.1 protocol client.
func TestMixedRoom(t *testing.T) {
    ts := setupTestServer()
    defer ts.Close()
    join := func(path, name string) (string,string) {
        t.Helper()
        body := fmt.Sprintf(`{"userId":"u%s","deviceId":"d%s","displayName":"%s"}`, name,name,name)
        r,err := http.Post(ts.URL+path,"application/json",strings.NewReader(body))
        if err != nil { t.Fatal(err) }
        defer r.Body.Close()
        var answer struct{ Code,Token string }
        if json.NewDecoder(r.Body).Decode(&answer)!=nil || answer.Token=="" { t.Fatal("join",r.Status) }
        return answer.Code,answer.Token
    }
    code,hostToken := join("/api/parties","Prism")
    _,legacyToken := join("/api/parties/"+code+"/join","BitChord")
    _,guestToken := join("/api/parties/"+code+"/join","Guest")
    receive := func(ws *websocket.Conn,kind string) map[string]any {
        t.Helper()
        ws.SetReadDeadline(time.Now().Add(3*time.Second))
        for {
            var m map[string]any
            if err:=ws.ReadJSON(&m);err!=nil {t.Fatal(kind,err)}
            if m["type"]==kind {return m}
            if m["type"]=="prismChat" {t.Fatal("unexpected chat delivery")}
        }
    }
    connect := func(token string, chat bool) *websocket.Conn {
        t.Helper()
        addr := "ws"+strings.TrimPrefix(ts.URL,"http")+"/ws/parties/"+code
        if chat {addr+="?prism=1"}
        ws,_,err:=websocket.DefaultDialer.Dial(addr,http.Header{"Authorization":{"Bearer "+token}})
        if err!=nil {t.Fatal(err)}
        t.Cleanup(func(){ws.Close()})
        welcome:=receive(ws,"welcome")
        if (welcome["prismChat"]==true)!=chat {t.Fatal("wrong capabilities")}
        return ws
    }
    host:=connect(hostToken,true)
    stock:=connect(legacyToken,false)
    guest:=connect(guestToken,true)
    if err:=stock.WriteJSON(map[string]any{"type":"control","action":"queueAdd","track":map[string]any{
        "videoId":"abc_song","title":"Test Song","artist":"Artist"}});err!=nil {t.Fatal(err)}
    for _,ws:=range []*websocket.Conn{host,guest,stock}{
        frame:=receive(ws,"queue")
        b,_:=json.Marshal(frame)
        if !strings.Contains(string(b),"abc_song"){t.Fatal("track missing")}
    }
    host.WriteJSON(map[string]any{"type":"prismChat","name":"fake","text":"  hello  "})
    for _,ws:=range []*websocket.Conn{guest,host}{
        frame:=receive(ws,"prismChat")
        if frame["text"]!="hello" || frame["name"]!="Prism" || frame["code"]!=code {t.Fatal(frame)}
    }
    stock.WriteJSON(map[string]any{"type":"ping","clientMs":123})
    receive(stock,"pong")
    r,err:=http.Get(ts.URL+"/invite/"+code)
    if err!=nil{t.Fatal(err)}
    defer r.Body.Close()
    page,_:=io.ReadAll(r.Body)
    for _,s:=range []string{"package=com.music.bitchord;end","package=app.williamkery.resonance.prism;end","bitchord://party/"+code+"?server="}{
        if !strings.Contains(string(page),s){t.Fatalf("missing %s",s)}
    }
    if strings.Contains(string(page),hostToken){t.Fatal("token in invite")}
}
