# Backend & Listen Together Architecture

## Split Responsibility Model

- **Official BitChord service**: Manages synchronized playback, listening parties, six-character party codes, and shared queues. Compatible with both Resonance Prism and official BitChord clients.
- **Prism Room Chat relay (`resonance/rooms/chat.go`)**: Standalone Go service hosted on Render free tier (`prism-together-wk`, region: `singapore`, `autoDeployTrigger: off` in `render.yaml`). Handles **only** invite-only Prism chat over TLS.

## Privacy & Security Boundaries

- Never sends YouTube authentication credentials, party codes, queues, or session cookies to the Prism chat relay.
- Chat names are host-assigned strings (1–32 runes; letters, numbers, space, `_`, `-`, `.`), labeled with a server-assigned unique serial (e.g., `Host [1]`, `Friend [2]`). They are **not** verified Google/BitChord identities.
- No persistent storage: message history is never stored on the relay; the app keeps only the latest 50 messages in memory until leaving chat.
- Chat failures never interrupt music playback.

## Protocol (`/v2`)

| Endpoint | Auth | Behavior |
| --- | --- | --- |
| `GET /healthz` | None | Returns `{"ok": true, "prismChat": 2}` |
| `POST /v2/rooms` | None | Creates a room (max 128 rooms, 4-hour lifetime), enrolls host, returns 43-char bearer `session` token |
| `POST /v2/invites` | Host Bearer | Issues a single-use `invite` token (5-minute TTL, room capacity 16 including pending invites) |
| `POST /v2/join` | None | Redeems & deletes a one-time invite token, returns a per-member bearer `session` token |
| `DELETE /v2/rooms` | Host Bearer | Closes the room, deletes all sessions/invites, disconnects all peers (`204`) |
| `GET /v2/chat` | Member Bearer | Upgrades to WebSocket (500 concurrent slots, 2048-byte read limit, max 280-rune messages, 400 ms rate limit, 25s ping / 80s read deadline) |

## Local Development & Testing

```bash
go -C resonance/rooms test -v ./...
docker build -t prism-rooms resonance/rooms
```

Do not deploy backend changes or enable auto-deploys without maintainer approval.
