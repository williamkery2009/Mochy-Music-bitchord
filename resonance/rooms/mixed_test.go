package main

import (
    "net/http"
    "net/http/httptest"
    "strings"
    "testing"
    "time"

    "github.com/gorilla/websocket"
)

func TestMixedRoom(t *testing.T) {
    ts:=httptest.NewServer(handler())
    defer ts.Close()
    for path,status:=range map[string]int{"/healthz":200,"/api/parties":404,"/chat":400} {
        resp,err:=http.Get(ts.URL+path)
        if err!=nil {t.Fatal(err)}
        resp.Body.Close()
        if resp.StatusCode!=status {t.Fatal(path,resp.Status)}
    }
    connect:=func(room,member string)*websocket.Conn{
        h:=http.Header{}
        h.Set("X-Prism-Room",strings.Repeat(room,64))
        h.Set("X-Prism-Member",strings.Repeat(member,64))
        c,_,err:=websocket.DefaultDialer.Dial("ws"+ts.URL[4:]+"/chat",h)
        if err!=nil {t.Fatal(err)}
        t.Cleanup(func(){c.Close()})
        c.SetReadDeadline(time.Now().Add(3*time.Second))
        if _,data,err:=c.ReadMessage();err!=nil || string(data)!="ready" {t.Fatal("missing ready",err)}
        return c
    }
    a,b,other:=connect("a","c"),connect("a","d"),connect("b","e")
    send:=func(c *websocket.Conn,s string){
        if err:=c.WriteMessage(websocket.TextMessage,[]byte(s));err!=nil {t.Fatal(err)}
    }
    read:=func(c *websocket.Conn,id,body string){
        var m message
        if err:=c.ReadJSON(&m);err!=nil {t.Fatal(err)}
        if m.Sender!=strings.Repeat(id,64)||m.Text!=body {t.Fatal(m)}
    }
    send(a,"  hello  ")
    read(a,"c","hello")
    read(b,"c","hello")
    send(other,"isolated")
    read(other,"e","isolated")
    send(b,"🎧")
    read(a,"d","🎧")
    read(b,"d","🎧")
    moved:=connect("b","d")
    send(moved,"joined")
    read(other,"d","joined")
    send(other,strings.Repeat("x",281))
    if _,_,err:=other.ReadMessage();err==nil {t.Fatal("oversize message accepted")}
}
