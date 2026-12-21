package main

import (
	"bytes"
	"encoding/json"
	"net/http"
	"net/http/httptest"
	"strings"
	"testing"
	"time"

	"github.com/gorilla/websocket"
)

func TestMixedRoom(t *testing.T) {
	ts := httptest.NewServer(handler())
	defer ts.Close()
	request := func(method, path, value, session string, want int) map[string]string {
		t.Helper()
		b, _ := json.Marshal(map[string]string{"value": value})
		req, err := http.NewRequest(method, ts.URL+path, bytes.NewReader(b))
		if err != nil {
			t.Fatal(err)
		}
		if session != "" {
			req.Header.Set("Authorization", "Bearer "+session)
		}
		resp, err := ts.Client().Do(req)
		if err != nil {
			t.Fatal(err)
		}
		defer resp.Body.Close()
		if resp.StatusCode != want {
			t.Fatalf("%s %s: got %d want %d", method, path, resp.StatusCode, want)
		}
		var out map[string]string
		if want == 200 && method == http.MethodPost {
			if err := json.NewDecoder(resp.Body).Decode(&out); err != nil {
				t.Fatal(err)
			}
		}
		return out
	}
	request("GET", "/healthz", "", "", 200)
	request("GET", "/api/parties", "", "", 404)
	request("GET", "/chat", "", "", 404)
	request("GET", "/v2/chat", "", "", 401)
	request("POST", "/v2/rooms", "Host [1]", "", 400)
	host := request("POST", "/v2/rooms", "Host", "", 200)["session"]
	invite := request("POST", "/v2/invites", "Friend", host, 200)["invite"]
	friend := request("POST", "/v2/join", invite, "", 200)["session"]
	request("POST", "/v2/join", invite, "", 403)
	request("POST", "/v2/invites", "Other", friend, 403)
	request("DELETE", "/v2/rooms", "", friend, 403)
	other := request("POST", "/v2/rooms", "Other", "", 200)["session"]
	connect := func(session string) *websocket.Conn {
		t.Helper()
		h := http.Header{}
		h.Set("Authorization", "Bearer "+session)
		c, _, err := websocket.DefaultDialer.Dial("ws"+ts.URL[4:]+"/v2/chat", h)
		if err != nil {
			t.Fatal(err)
		}
		t.Cleanup(func() { c.Close() })
		c.SetReadDeadline(time.Now().Add(5 * time.Second))
		if _, data, err := c.ReadMessage(); err != nil || string(data) != "ready" {
			t.Fatal("missing ready", err)
		}
		return c
	}
	a, b, c := connect(host), connect(friend), connect(other)
	send := func(c *websocket.Conn, s string) {
		t.Helper()
		if err := c.WriteMessage(websocket.TextMessage, []byte(s)); err != nil {
			t.Fatal(err)
		}
	}
	read := func(c *websocket.Conn, id, body string) {
		t.Helper()
		var m message
		if err := c.ReadJSON(&m); err != nil {
			t.Fatal(err)
		}
		if m.Sender != id || m.Text != body {
			t.Fatal(m)
		}
	}
	send(a, "  hello  ")
	read(a, "Host [1]", "hello")
	read(b, "Host [1]", "hello")
	send(b, "🎧")
	read(a, "Friend [2]", "🎧")
	read(b, "Friend [2]", "🎧")
	send(c, "isolated")
	read(c, "Other [1]", "isolated")
	request("DELETE", "/v2/rooms", "", host, 204)
	if _, _, err := b.ReadMessage(); err == nil {
		t.Fatal("closed room still connected")
	}
	request("GET", "/v2/chat", "", friend, 401)
	time.Sleep(410 * time.Millisecond)
	send(c, strings.Repeat("x", 281))
	if _, _, err := c.ReadMessage(); err == nil {
		t.Fatal("oversize message accepted")
	}
}
