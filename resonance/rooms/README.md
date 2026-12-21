# Listen Together with BitChord

Sign in with YouTube Music in each app. Create a party in Listen Together and share the six-character listening code. Friends can use **Join a party** in either Prism or official BitChord. Music and queues still use the official BitChord service. Older custom-server rooms cannot transfer.

## Prism room chat

1. The host opens **Room chat → Start chat** and chooses their chat name.
2. For each friend using Prism, the host enters a name and shares a separate, one-time chat code privately. Codes expire in five minutes.
3. The friend first joins the listening party, then pastes the private code into **Join chat**. Official BitChord listeners can join playback, but cannot use Prism chat.

The relay uses a separate session per member. It assigns the name chosen by the host and a unique number, and attaches that identity to each message. The room and codes are separate from BitChord, so a listening code alone does not grant chat access. Share one-time codes privately: the first person to redeem a code gets that chat seat. Chat names are not verified Google or BitChord identities.

The relay receives chat names and messages over TLS; it doesn't get the listening code, account/session credentials or queue. The relay can read messages. It stores no message history, and the app keeps only the latest 50 in memory until leaving chat. The host can close chat without stopping playback. A chat room lasts up to four hours; a service restart closes it sooner. Leaving the listening room clears local chat; a host's app also asks the relay to close the room.

## Deployment

The existing free Singapore Render service runs the standalone chat relay. Health is at `/healthz`, and the invite, membership and WebSocket endpoints use `/v2`. Clients using the old chat protocol need the new APK. The Docker build runs the chat tests before compiling. Automatic deploys are disabled. No BitChord server changes or database are required.
