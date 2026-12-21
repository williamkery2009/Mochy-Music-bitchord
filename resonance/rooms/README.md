# Prism Together

The [BitChord 1.11.1 backend](https://github.com/kushagrasinghx/BitChord/tree/7fea3d11b6e76d142ff78ce36fd24034c820cac0/backend) supplies the original protocol and synchronization. This fork adds a two-app invitation page, optional Prism guest profiles and ephemeral chat. The original license applies. The Android build applies `rooms/android.patch` after branding.

## Listen with a BitChord friend

1. Open **Settings → Listen Together → Use your own server** and enter the HTTPS address of the deployed room service. A sleeping free service can take a minute to respond. Open its `/healthz` page and retry if necessary.
2. Start a party in Prism. A signed-out Prism listener can use a nickname on a server advertising guest access. A guest name is not a verified identity. Signed-in profiles still use the original profile and avatar flow.
3. Share the **full link**. Friends using official BitChord 1.11.1 should sign in to YouTube Music and tap **Open in BitChord**. Review the server address and room preview before joining. If Android does not open it, enter the same server address manually and use the six-character code. Codes only work on the server that created them.
4. Everyone needs a playable source. The server sends timing, track details and queue changes. It never distributes the audio. Different sources can return different versions.

The stock client has its normal playback and queue controls, subject to host restrictions. It cannot display chat or reactions. Only opted-in Prism clients receive chat frames. The newest 50 messages are kept in the app's current room state, with no message history for new arrivals. Messages are visible to the room server and compatible participants. Avoid sharing private information or posting invitation links publicly. Share the invitation again after recreating an expired room.

## Operate the service

The root Render blueprint uses one free Singapore web service, with automatic deploys off. No database is required. A restart clears rooms. A deployment does not replace the official service or change the settings on anyone's phone. The custom server can be removed after leaving the party.

The Dockerfile checks out the same pinned upstream release as the APK, applies `server.patch`, tests mixed clients and builds a Go binary. The default public origin comes from Render. For a local test use `docker build -t prism-rooms resonance/rooms` and `docker run --rm -p 127.0.0.1:8000:8000 -e PORT=8000 -e JAM_TRUST_PROXY=false prism-rooms`. Use HTTPS for guest clients.

The mixed test runs an isolated server, joins three protocol clients, exercises the shared queue from the stock protocol, checks server-attributed chat and verifies both Android package links. It does not sign into a real YouTube account.
