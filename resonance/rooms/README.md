# Listen Together with BitChord

Sign in with YouTube Music in each app. In Listen Together, create a party and send the six-character code. Friends enter it in **Join a party** in either Prism or official BitChord 1.11.1. Each listener needs their own playable music source. Older custom rooms and guest invites cannot transfer. Create a fresh party after upgrading.

## Room chat

Prism connects to chat automatically while the official party is live. Open Listen Together to see messages and send text or emoji. Official BitChord clients share playback and the queue but have no chat UI. If chat is waking up or offline, music continues. When the member list changes, wait for the message field to reconnect.

The app derives a channel label from the party code and sorted member IDs, plus a sender label for each member. It sends these labels and messages over TLS to prism-together-wk.onrender.com. It does not send the YouTube session, party token, original code, profile or queue to the relay. The relay can read message text. Display names come from the local roster and are unverified. A modified client in the room could impersonate another participant. Do not send sensitive information.

The relay has no history or offline delivery. Each app keeps up to 50 messages in memory until leaving. A change to the roster creates a new channel for updated clients. Messages in flight may be lost during reconnection.

## Deployment

The existing free Singapore Render service runs only the chat module. It exposes GET /healthz and a WebSocket at /chat. No database or official server modifications are needed. The Docker build runs the chat tests before compiling. Automatic deployments are disabled. The Android patch applies to BitChord 1.11.1 after branding and uses its default party service. The former custom server preference is cleared on startup.
