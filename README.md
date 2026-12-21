<p align="center">
  <picture>
    <source media="(prefers-reduced-motion: no-preference)" srcset="https://raw.githubusercontent.com/williamkery2009/Resonance-Prism/cb62035c3909da4dd426c69e43bd2dda8a4bb0f7/resonance/art/record-motion.svg">
    <img src="https://raw.githubusercontent.com/williamkery2009/Resonance-Prism/cb62035c3909da4dd426c69e43bd2dda8a4bb0f7/resonance/art/record.webp" width="100%" alt="Resonance Prism — a glass record catching light along its grooves">
  </picture>
</p>

<p align="center">
  A free, open-source music player for Android.<br>
  A student project by <a href="https://github.com/williamkery2009"><strong>William Kery</strong></a>
</p>

<p align="center">
  <a href="https://github.com/williamkery2009/Resonance-Prism/releases/latest"><strong>Download APK</strong></a> &nbsp; · &nbsp;
  <a href="https://github.com/williamkery2009/Resonance-Prism/actions/workflows/resonance.yml?query=branch%3Aresonance-prism">Preview builds</a> &nbsp; · &nbsp;
  <a href="https://github.com/williamkery2009/Resonance-Prism/tree/resonance-prism/resonance">Source</a>
</p>

I started working on Prism because my most played songs were a better description of my taste than anything I could put in a search bar. I wanted to open Home and find the next song I’d play on repeat.

Prism is my fork of [Mochy Music](https://github.com/realidkroo/Mochy-Music) by realidkroo. The player, original logo and AutoMix come from [BitChord](https://github.com/kushagrasinghx/BitChord) by Kushagra Singh.

## In the player

<p align="center">
  <a href="https://github.com/williamkery2009/Resonance-Prism/blob/45eb8fe8cd36e5d70cc5bfb6e23742b28c5b90d8/resonance/art/screenshots/home.png"><img src="https://raw.githubusercontent.com/williamkery2009/Resonance-Prism/45eb8fe8cd36e5d70cc5bfb6e23742b28c5b90d8/resonance/art/screenshots/home.png" width="31%" alt="Prism Home with Blinding Lights playing in the mini player"></a>
  <a href="https://github.com/williamkery2009/Resonance-Prism/blob/45eb8fe8cd36e5d70cc5bfb6e23742b28c5b90d8/resonance/art/screenshots/now-playing.png"><img src="https://raw.githubusercontent.com/williamkery2009/Resonance-Prism/45eb8fe8cd36e5d70cc5bfb6e23742b28c5b90d8/resonance/art/screenshots/now-playing.png" width="31%" alt="Blinding Lights by The Weeknd playing in Prism with After Hours artwork"></a>
  <a href="https://github.com/williamkery2009/Resonance-Prism/blob/45eb8fe8cd36e5d70cc5bfb6e23742b28c5b90d8/resonance/art/screenshots/lyrics.png"><img src="https://raw.githubusercontent.com/williamkery2009/Resonance-Prism/45eb8fe8cd36e5d70cc5bfb6e23742b28c5b90d8/resonance/art/screenshots/lyrics.png" width="31%" alt="Synchronized lyrics and playback controls for Blinding Lights"></a>
</p>

<p align="center">
  <sub>Home &nbsp; · &nbsp; Now Playing &nbsp; · &nbsp; Lyrics</sub><br>
  <sub><a href="https://music.apple.com/us/album/blinding-lights/1499378108?i=1499378607">Blinding Lights — The Weeknd</a> &nbsp; · &nbsp; 30-second preview &nbsp; · &nbsp; <a href="https://github.com/williamkery2009/Resonance-Prism/actions/runs/50783220177">Android 16</a></sub>
</p>

**Home** learns from recent plays and the songs you replay. To try it, play a few tracks from Search and refresh Home.

**The queue** stays in place when you switch sources with Force Play. Turn on AutoMix to blend one track into the next.

**Listen Together** lets friends on Prism and BitChord share a queue. Sign in with YouTube Music, create a party and share the six-character code. [Room chat](https://github.com/williamkery2009/Resonance-Prism/blob/resonance-prism/resonance/rooms/README.md) opens automatically for Prism listeners in the preview.

**Personal tunes** are seven EQ settings you can share in a single line. In the preview, open **Settings → Request a tune** and tell me what you hear. I’ll send back a code you can try and undo.

<details>
<summary><strong>Install a preview</strong></summary>

Sign in to GitHub, open a successful [Resonance build](https://github.com/williamkery2009/Resonance-Prism/actions/workflows/resonance.yml?query=branch%3Aresonance-prism) and download **Resonance-arm64** or **Resonance-universal** if you’re unsure. Extract the ZIP and open the APK.

**Back up before switching builds.** In **Settings → Backup and Restore → Export data**, save a copy outside Prism. Preview signing keys change, so Android may require you to uninstall the previous version. Downloaded music is excluded from backups.

</details>

<details>
<summary><strong>Build from source</strong></summary>

Prism lives on the `resonance-prism` branch. Use the [build guide](https://github.com/williamkery2009/Resonance-Prism/blob/resonance-prism/resonance/README.md#building-this-branch) to set up the Android toolchain, then run the Prism build script.

```sh
git clone --single-branch --branch resonance-prism https://github.com/williamkery2009/Resonance-Prism.git
cd Resonance-Prism
bash resonance/build.sh
```

The APKs appear in `build/out/`. The root Gradle project builds Mochy.

</details>

## Credits and licenses

Resonance Prism is free and open source. See the [repository license](LICENSE) and the licenses and notices distributed with each component.

- [Kushagra Singh](https://github.com/kushagrasinghx) · [BitChord 1.11.1](https://github.com/kushagrasinghx/BitChord/tree/7fea3d11b6e76d142ff78ce36fd24034c820cac0), player, original logo and AutoMix
- [realidkroo](https://github.com/realidkroo) · [Mochy Music](https://github.com/realidkroo/Mochy-Music), original fork and audio effects
- [chyinan](https://github.com/chyinan) · [OpenJOC](https://github.com/chyinan/OpenJOC), object decoding and binaural rendering
- University of York · [SADIE II](https://www.york.ac.uk/sadie-project/database.html) headphone measurements
- Bill Gardner and Keith Martin · MIT Media Lab KEMAR measurements
- Orchard contributors · transition code under the AGPL

**Additional upstream acknowledgements**<br>
[ViviMusic](https://github.com/vivizzz007/vivi-music) · [Metrolist](https://github.com/mostafaalagamy/Metrolist) · [SimpMusic](https://github.com/maxrave-dev/SimpMusic) · [ArchiveTune](https://github.com/rukamori/ArchiveTune) · [RiMusic](https://github.com/fast4x/RiMusic) · [LRCLIB](https://lrclib.net/) · [Monochrome Music](https://github.com/monochrome-music/monochrome) · [AutoEq](https://autoeq.app) · [lrc.red](https://lrc.red) · [InnertubeX](https://github.com/metrolistGroup/innertubex) · [Kurl](https://github.com/johnshields/kurl) · [Redomi](https://github.com/acszo/Redomi) · [LyricsPlus](https://github.com/ibratabian17/LyricsPlus) · [Better Lyrics](https://github.com/better-lyrics/api) · [Unison Lyrics](https://github.com/better-lyrics/unison)

[Original documentation and full contributor credits](https://github.com/williamkery2009/Resonance-Prism/blob/fb7ef0ccde06728b3ec94e0b359268177a84acea/README.md)

## Disclaimer

Mochy is an independent, unofficial project made for personal and educational use. It is provided as is, without warranty of any kind.

- Mochy is a fully open source project that is created purely for educational and personal use. That's why we don't sell this software or monetize it. We do not have any intent to add commercial values in the future. Thanks!
- We deeply respect the hard work of artists, musicians and content creators. Without them there is also no Mochy: I strongly suggest that you, as a user, subscribe to Apple Music or YouTube Premium, to support the creators you listen to. I do not intend to hurt creators with this app.
- It is **not affiliated with, endorsed by, or sponsored by** YouTube, YouTube Music, Google, Spotify, Apple, Last.fm, Shazam, Discord or any other service it can connect to. All names, logos and brands belong to their respective owners.
- Mochy does not host, store or distribute any music. Everything is fetched from third-party services when you ask for it, and those services can change or stop working at any time.
- You are responsible for how you use the app, including the terms of service of the accounts and services you connect and the copyright laws where you live.
- Importing from other services (Spotify, etc.) uses your own account. Don't share your login data or tokens with anyone.
- Importing music MAY need your own account with its password. WE'RE NEVER see your password.

---

<!-- mochy-credit:start · f208ad37 -->
## Forking Mochy

Forks are welcome, that's what open source is for! Just two asks:

- **Keep the credit.** If you rename it, please keep credits of this app, the other project that helped mochy possible.
- **Keep it free.** Mochy is not monetized and never will be. Please don't put features behind a paywall. A donation page is fine.

<!-- mochy-credit:end -->

---

## These incredible project helped mochy a lot! check them out too :3

- **ViviMusic** by [vivizzz007Z](https://github.com/vivizzz007Z) )[Their repo](https://github.com/vivizzz007/vivi-music)) -- For the base app. This app is a fork from this project.
- **Metrolist** by [Mostafa Alagamy](https://github.com/mostafaalagamy) ([Repository](https://github.com/mostafaalagamy/Metrolist)) -- For the base framework.
- **SimpMusic** by [maxrave-dev](https://github.com/maxrave-dev) ([Repository](https://github.com/maxrave-dev/SimpMusic)) -- For the lyrics API provider.
- **Archivetune** by [Rukamori](https://github.com/rukamori) ([Repository](https://github.com/rukamori/ArchiveTune)) -- For design and architectural inspiration.
- **RiMusic / InnerTube** by [fast4x](https://github.com/fast4x) ([Repository](https://github.com/fast4x/RiMusic)) -- For YouTube Music InnerTube API service wrapper.
- **LRCLib** by [tranxuanthang](https://github.com/tranxuanthang) ([Repository](https://github.com/tranxuanthang/lrclib) / [Website](https://lrclib.net/)) -- For synchronized LRC lyrics provider integration.
- **Monochrome Music** by [monochrome-music](https://github.com/monochrome-music) ([Repository](https://github.com/monochrome-music/monochrome) / ([Website](https://monochrome.st)) -- Flac streams, visit their web, very cool one.
- **Auto Eq** ([Web](https://autoeq.app)) -- The equalizer database
- **lrc.red** ([Web](https://lrc.red)) -- Word-timed lyrics for millions of songs, free for everyone
- **InnertubeX** by [nyxiereal](https://github.com/nyxiereal) [Their repo](https://github.com/metrolistGroup/innertubex) For The Youtube stream extration lib
- **Kurl** by [John Shields](https://github.com/johnshields) [Their repo](https://github.com/johnshields/kurl) The default music link resolver for "Share to streaming apps", and it can be self-hosted (see [docs/notes/link-resolvers.md](docs/notes/link-resolvers.md))
- **Redomi** by [acszo](https://github.com/acszo) [Their repo](https://github.com/acszo/Redomi) Inspiration for finding a song across streaming services

---

## Open source APIs mochy talks to!!

These are the open source apis and server we get gets its lyrics, streams and data from. They r free for everyone because of these good people, so go give them a star!

- **LyricsPlus** by [Ibra Al Tabian](https://github.com/ibratabian17) ([repos](https://github.com/ibratabian17/LyricsPlus)) s
- **Better Lyrics API** by [Boidushya](https://github.com/boidushya) ([repos](https://github.com/better-lyrics/api)) 
- **LRCLIB** by [tranxuanthang](https://github.com/tranxuanthang) ([repos](https://github.com/tranxuanthang/lrclib) / [Website](https://lrclib.net/)) 
- **SimpMusic Lyrics** by [maxrave-dev](https://github.com/maxrave-dev) ([repos](https://github.com/maxrave-dev/SimpMusic))
- **Unison Lyrics** ([repos](https://github.com/better-lyrics/unison))

---
