// Invite-only chat relay. It never receives BitChord credentials or party codes.
package main

import (
	"crypto/rand"
	"encoding/base64"
	"encoding/json"
	"log"
	"net/http"
	"os"
	"strconv"
	"strings"
	"sync"
	"time"
	"unicode"
	"unicode/utf8"

	"github.com/gorilla/websocket"
)

type message struct {
	Sender string `json:"sender"`
	Text   string `json:"text"`
}

type member struct {
	room  *room
	label string
	host  bool
}

type invitation struct {
	room    *room
	name    string
	expires time.Time
}

type room struct {
	expires time.Time
	serial  int
	peers   map[*peer]bool
}

type peer struct {
	out chan message
}

type relay struct {
	mu       sync.Mutex
	rooms    map[*room]bool
	sessions map[string]*member
	invites  map[string]*invitation
	slots    chan struct{}
}

const roomLifetime = 4 * time.Hour
const inviteLifetime = 5 * time.Minute
const roomCapacity = 16

var upgrade = websocket.Upgrader{HandshakeTimeout: 8 * time.Second}

func handler() http.Handler {
	r := &relay{
		rooms: make(map[*room]bool), sessions: make(map[string]*member),
		invites: make(map[string]*invitation), slots: make(chan struct{}, 500),
	}
	mux := http.NewServeMux()
	mux.HandleFunc("GET /healthz", func(w http.ResponseWriter, _ *http.Request) {
		reply(w, map[string]any{"ok": true, "prismChat": 2})
	})
	mux.HandleFunc("POST /v2/rooms", r.create)
	mux.HandleFunc("POST /v2/invites", r.invite)
	mux.HandleFunc("POST /v2/join", r.join)
	mux.HandleFunc("DELETE /v2/rooms", r.closeRoom)
	mux.HandleFunc("GET /v2/chat", r.chat)
	return mux
}

func token() string {
	b := make([]byte, 32)
	if _, err := rand.Read(b); err != nil {
		panic("random source unavailable")
	}
	return base64.RawURLEncoding.EncodeToString(b)
}

func credential(req *http.Request) string {
	s, ok := strings.CutPrefix(req.Header.Get("Authorization"), "Bearer ")
	if !ok || len(s) != 43 {
		return ""
	}
	return s
}

func reply(w http.ResponseWriter, body map[string]any) {
	w.Header().Set("Content-Type", "application/json")
	w.Header().Set("Cache-Control", "no-store")
	_ = json.NewEncoder(w).Encode(body)
}

func readValue(w http.ResponseWriter, req *http.Request) (string, bool) {
	req.Body = http.MaxBytesReader(w, req.Body, 384)
	var body struct {
		Value string `json:"value"`
	}
	if err := json.NewDecoder(req.Body).Decode(&body); err != nil {
		http.Error(w, "Invalid request", http.StatusBadRequest)
		return "", false
	}
	return strings.TrimSpace(body.Value), true
}

func readName(w http.ResponseWriter, req *http.Request) (string, bool) {
	name, ok := readValue(w, req)
	if !ok {
		return "", false
	}
	if name == "" || utf8.RuneCountInString(name) > 32 || strings.ContainsFunc(name, func(r rune) bool {
		return !(unicode.IsLetter(r) || unicode.IsNumber(r) || r == ' ' || r == '_' || r == '-' || r == '.')
	}) {
		http.Error(w, "Invalid chat name", http.StatusBadRequest)
		return "", false
	}
	return name, true
}

// Call with the mutex held; only authenticated host actions can close a live room.
func (r *relay) removeRoom(v *room) {
	delete(r.rooms, v)
	for t, m := range r.sessions {
		if m.room == v {
			delete(r.sessions, t)
		}
	}
	for t, i := range r.invites {
		if i.room == v {
			delete(r.invites, t)
		}
	}
	for p := range v.peers {
		close(p.out)
		delete(v.peers, p)
	}
}

func (r *relay) prune(now time.Time) {
	for v := range r.rooms {
		if !now.Before(v.expires) {
			r.removeRoom(v)
		}
	}
	for t, i := range r.invites {
		if !now.Before(i.expires) {
			delete(r.invites, t)
		}
	}
}

func (r *relay) enroll(v *room, name string, host bool) string {
	v.serial++
	t := token()
	r.sessions[t] = &member{room: v, label: name + " [" + strconv.Itoa(v.serial) + "]", host: host}
	return t
}

func (r *relay) create(w http.ResponseWriter, req *http.Request) {
	name, ok := readName(w, req)
	if !ok {
		return
	}
	now := time.Now()
	r.mu.Lock()
	defer r.mu.Unlock()
	r.prune(now)
	if len(r.rooms) >= 128 {
		http.Error(w, "Chat is at capacity", http.StatusServiceUnavailable)
		return
	}
	v := &room{expires: now.Add(roomLifetime), peers: make(map[*peer]bool)}
	r.rooms[v] = true
	reply(w, map[string]any{"session": r.enroll(v, name, true)})
}

func (r *relay) invite(w http.ResponseWriter, req *http.Request) {
	name, ok := readName(w, req)
	if !ok {
		return
	}
	now := time.Now()
	r.mu.Lock()
	defer r.mu.Unlock()
	r.prune(now)
	m := r.sessions[credential(req)]
	if m == nil || !m.host {
		http.Error(w, "Chat host required", http.StatusForbidden)
		return
	}
	pending := 0
	for _, i := range r.invites {
		if i.room == m.room {
			pending++
		}
	}
	if m.room.serial+pending >= roomCapacity {
		http.Error(w, "Chat is full", http.StatusConflict)
		return
	}
	t := token()
	r.invites[t] = &invitation{room: m.room, name: name, expires: now.Add(inviteLifetime)}
	reply(w, map[string]any{"invite": t})
}

func (r *relay) join(w http.ResponseWriter, req *http.Request) {
	t, ok := readValue(w, req)
	if !ok {
		return
	}
	r.mu.Lock()
	defer r.mu.Unlock()
	r.prune(time.Now())
	i := r.invites[t]
	if i == nil {
		http.Error(w, "Invalid, expired or used chat invite", http.StatusForbidden)
		return
	}
	delete(r.invites, t)
	reply(w, map[string]any{"session": r.enroll(i.room, i.name, false)})
}

func (r *relay) closeRoom(w http.ResponseWriter, req *http.Request) {
	r.mu.Lock()
	defer r.mu.Unlock()
	r.prune(time.Now())
	m := r.sessions[credential(req)]
	if m == nil || !m.host {
		http.Error(w, "Chat host required", http.StatusForbidden)
		return
	}
	r.removeRoom(m.room)
	w.WriteHeader(http.StatusNoContent)
}

func (r *relay) chat(w http.ResponseWriter, req *http.Request) {
	select {
	case r.slots <- struct{}{}:
		defer func() { <-r.slots }()
	default:
		http.Error(w, "Busy", http.StatusServiceUnavailable)
		return
	}
	r.mu.Lock()
	r.prune(time.Now())
	m := r.sessions[credential(req)]
	r.mu.Unlock()
	if m == nil {
		http.Error(w, "Chat invite required", http.StatusUnauthorized)
		return
	}
	c, err := upgrade.Upgrade(w, req, nil)
	if err != nil {
		return
	}
	defer c.Close()
	p := &peer{out: make(chan message, 16)}
	r.mu.Lock()
	v := m.room
	if !r.rooms[v] || len(v.peers) >= roomCapacity {
		r.mu.Unlock()
		return
	}
	v.peers[p] = true
	r.mu.Unlock()
	defer func() {
		r.mu.Lock()
		if v.peers[p] {
			delete(v.peers, p)
			close(p.out)
		}
		r.mu.Unlock()
	}()
	c.SetReadLimit(2048)
	renew := func(string) error {
		deadline := time.Now().Add(80 * time.Second)
		if v.expires.Before(deadline) {
			deadline = v.expires
		}
		return c.SetReadDeadline(deadline)
	}
	_ = renew("")
	c.SetPongHandler(renew)
	_ = c.SetWriteDeadline(time.Now().Add(5 * time.Second))
	if c.WriteMessage(websocket.TextMessage, []byte("ready")) != nil {
		return
	}
	go func() {
		defer c.Close()
		tick := time.NewTicker(25 * time.Second)
		defer tick.Stop()
		for {
			select {
			case m, ok := <-p.out:
				if !ok {
					return
				}
				_ = c.SetWriteDeadline(time.Now().Add(5 * time.Second))
				if c.WriteJSON(m) != nil {
					return
				}
			case <-tick.C:
				if c.WriteControl(websocket.PingMessage, nil, time.Now().Add(5*time.Second)) != nil {
					return
				}
			}
		}
	}()
	var next time.Time
	for {
		kind, data, err := c.ReadMessage()
		if err != nil || kind != websocket.TextMessage || !utf8.Valid(data) {
			return
		}
		body := strings.TrimSpace(string(data))
		if body == "" || utf8.RuneCountInString(body) > 280 || time.Now().Before(next) {
			return
		}
		next = time.Now().Add(400 * time.Millisecond)
		r.mu.Lock()
		if !r.rooms[v] || !time.Now().Before(v.expires) {
			r.mu.Unlock()
			return
		}
		for target := range v.peers {
			select {
			case target.out <- message{m.label, body}:
			default: // A stalled reader cannot block other listeners.
			}
		}
		r.mu.Unlock()
	}
}

func main() {
	port := os.Getenv("PORT")
	if port == "" {
		port = "8000"
	}
	server := http.Server{Addr: ":" + port, Handler: handler(), ReadHeaderTimeout: 8 * time.Second, ReadTimeout: 12 * time.Second, WriteTimeout: 15 * time.Second, IdleTimeout: 60 * time.Second, MaxHeaderBytes: 8192}
	log.Fatal(server.ListenAndServe())
}
