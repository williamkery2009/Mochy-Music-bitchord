<div align="center">

<img src="https://raw.githubusercontent.com/williamkery2009/Mochy-Music-bitchord/resonance-prism/resonance/art/cover.webp" width="100%" alt="Resonance Prism, an open-source Android music player by William Kery">

**[William Kery](https://github.com/williamkery2009) · Developer and maintainer · [@williamkery2009](https://github.com/williamkery2009)**

[![Releases](https://img.shields.io/github/v/release/williamkery2009/Mochy-Music-bitchord?color=9346dd&label=Latest%20release&style=flat-square)](https://github.com/williamkery2009/Mochy-Music-bitchord/releases/latest)
[![Android build and emulator checks](https://github.com/williamkery2009/Mochy-Music-bitchord/actions/workflows/resonance.yml/badge.svg?branch=resonance-prism)](https://github.com/williamkery2009/Mochy-Music-bitchord/actions/workflows/resonance.yml?query=branch%3Aresonance-prism)
[![License](https://img.shields.io/badge/license-GPLv3-22796b?style=flat-square)](LICENSE)

[**Download APK**](https://github.com/williamkery2009/Mochy-Music-bitchord/releases/latest) · [Install a preview](#install-on-android) · [Request a tune](#request-a-personal-tune) · [Audio guide](https://github.com/williamkery2009/Mochy-Music-bitchord/blob/resonance-prism/resonance/README.md) · [Build](#build-from-source)

</div>

**Resonance Prism** is a free Android music player that builds Home around your listening history. Switch sources mid-queue, blend tracks with AutoMix and share a seven-band EQ tune in a single line.

I started this fork on a Redmi 13 5G with a pair of USB-C earphones. I wanted to find more songs like the ones I keep replaying and compare two versions of a track without losing what’s up next.

<p align="center">
  <img src="https://raw.githubusercontent.com/williamkery2009/Mochy-Music-bitchord/resonance-prism/resonance/art/screens.webp" width="100%" alt="Android screenshots showing the welcome screen, Home before the first listen and lossless local playback with a waveform">
  <br>
  <sub>Captured on the Android emulator during <a href="https://github.com/williamkery2009/Mochy-Music-bitchord/actions/runs/50717659992">build c192ec3</a>. The player is using a local test track.</sub>
</p>

> **Looking for the source?** [Resonance Prism](https://github.com/williamkery2009/Mochy-Music-bitchord/tree/resonance-prism) lives on the `resonance-prism` branch. The `main` branch contains the original Mochy project. [Read the original guide](https://github.com/williamkery2009/Mochy-Music-bitchord/blob/483fca24dc3ed8040af360103171cd839e2f8eec/README.md).

## Install on Android

| Channel | Where to get it | Which file to open |
| --- | --- | --- |
| Published release | [GitHub Releases](https://github.com/williamkery2009/Mochy-Music-bitchord/releases/latest) | Download the APK in **Assets**. Check the release notes for included features. |
| Development preview | [Resonance workflow on `resonance-prism`](https://github.com/williamkery2009/Mochy-Music-bitchord/actions/workflows/resonance.yml?query=branch%3Aresonance-prism) | Choose the commit you want and check that **release** passed. Sign in to GitHub, download the artifact and extract its ZIP. |

For a Redmi 13 5G, choose **Resonance-arm64** and open `Resonance-Prism-arm64-v8a.apk`. If you’re unsure which processor your phone uses, choose **Resonance-universal** and open `Resonance-Prism-universal.apk`.

> [!IMPORTANT]
> Before replacing an existing installation, use **Settings → Backup and Restore → Export data** and save it outside the app. Preview builds use temporary signing keys. If Android rejects an update, check your backup before uninstalling. Restore settings and listening history after installation. Downloaded audio needs to be fetched again.

## Start listening

| Feature | How to use it |
| --- | --- |
| Personal Home | Play a few songs from Search, then pull down to refresh Home. Replay history and recent listening guide the recommendations. |
| Force Play | Open **Settings → Sources** while a song is playing. Choose an enabled source to restart the track there and keep the rest of the queue. |
| AutoMix | Open the queue and turn on AutoMix. The player downloads analysis models for transitions between songs. |
| Karaoke | Enable Karaoke in Playback settings, then tap the mic in Lyrics. On Redmi 13 5G, stereo vocal reduction keeps the vocals slider available when full separation falls behind. |
| Headphone audio | Check the audio pipeline to see whether a compatible object mix is playing through the virtual 7.1.4 headphone renderer. |

## Request a personal tune

A listener can ask for a custom EQ curve by email. William replies manually with a short code. Both people can use the same APK.

1. **Describe your setup.** In the preview, open **Settings → Request a tune** or find it in **Equalizer**. Enter your phone, headphones and connection. A specific detail like “the vocals disappear when the bass starts” helps. A reference song is optional.
2. **Review the draft.** Select **Open email** to send it to [William Kery](mailto:williamkery2009@gmail.com). Nothing is sent until you send the email. For webmail, use **Copy request**.
3. **Try the reply.** Copy only the `RP1:` code. Go to **Request a tune → Apply a tune code**, check the gains and tap **Apply EQ**. Start at low volume. **Restore previous EQ** undoes the last import.

![Seven manual EQ bands from 60 Hz to 14 kHz with example gains of +2, +1, −1, 0, +2, +1 and 0 dB](https://raw.githubusercontent.com/williamkery2009/Mochy-Music-bitchord/resonance-prism/resonance/art/bands.webp)

<details>
<summary><strong>Try the illustrated curve or make your own code</strong></summary>

The seven values below match the sliders above, from bass to treble. This example demonstrates the format and is not calibrated for a particular headset.

```text
RP1:2,1,-1,0,2,1,0
```

To make a reply, adjust **Equalizer → Manual**, then open **Request a tune → Share manual EQ → Copy code**. Only the seven gains travel with the code. Share any USB or spatial settings separately.

[Read the code format, gain limits and restore behavior](https://github.com/williamkery2009/Mochy-Music-bitchord/blob/resonance-prism/resonance/README.md#personal-tunes)

</details>

## My listening setup

I tune this fork for the **Redmi 13 5G** and **Portronics Conch Theta C** USB-C earphones. Here’s where I’d start on that setup.

1. Connect the earphones and select **Conch Theta C → Balanced** in Settings.
2. For supported Atmos mixes, turn on **Dolby Atmos** and **Headphone surround**. Turn off bit-perfect playback so the app can process the audio.
3. Start with **Music** and **KU100** under **Atmos headphone sound**. Try **KEMAR** on the same chorus and reopen the track after changing the headphone model.

The earphone presets are listening preferences. They haven’t been calibrated against an individual pair. The independent renderer needs compatible 48 kHz E-AC-3 JOC audio and has no Dolby certification.

## Choose an audio path

| What you want | Playback settings | What to check |
| --- | --- | --- |
| A custom listening profile | Use processed playback and apply a manual EQ code. | The curve stays active when you change outputs. |
| Spatial audio over stereo earphones | Enable headphone surround for a compatible object mix. | Check the active renderer in the audio pipeline. A track badge alone only describes the source. |
| Direct USB output | Choose bit-perfect playback on a compatible DAC. | This bypasses EQ and headphone processing. |

<details>
<summary><strong>Why does a song sound quieter in surround?</strong></summary>

Different masters can have different levels. The renderer also reserves headroom when combining channels. Compare the same passage at a comfortable listening level and check the active source before changing the EQ.

</details>

<details>
<summary><strong>Why is Home empty or showing songs in another language?</strong></summary>

Play a few tracks from Search, then refresh Home. Prism uses Replay history and recent plays to seed artist radios. Providers can still suggest songs in any language. Local file paths are excluded from online recommendations.

</details>

## Build from source

[Browse the app patches](https://github.com/williamkery2009/Mochy-Music-bitchord/tree/resonance-prism/resonance) · [Read the build script](https://github.com/williamkery2009/Mochy-Music-bitchord/blob/resonance-prism/resonance/build.sh) · [Inspect emulator checks](https://github.com/williamkery2009/Mochy-Music-bitchord/blob/resonance-prism/.github/workflows/resonance.yml)


The root Gradle project builds a different app. For Prism, use Python 3, JDK 17, Android SDK and NDK, CMake, NASM, readelf and Rust 1.89 or newer with rustup.

```sh
git clone --single-branch --branch resonance-prism https://github.com/williamkery2009/Mochy-Music-bitchord.git
cd Mochy-Music-bitchord
bash resonance/build.sh
```

The script writes APKs to `build/out/`. The Android package is `app.williamkery.resonance.prism`. See the [build guide](https://github.com/williamkery2009/Mochy-Music-bitchord/blob/resonance-prism/resonance/README.md#building-this-branch) for the source revision and patch order.

### Verify a build

[Build c192ec3](https://github.com/williamkery2009/Mochy-Music-bitchord/actions/runs/50717659992) passed all three jobs. On the emulator, playback switched between the two installed players without restarting either process. A synthetic object track also exercised the binaural renderer. These checks don’t measure headphone quality on a physical phone.


1. Match the commit at the top of the Actions run to the revision you built. The **release** job verifies APK signatures, package ID and native libraries.
2. Compare the extracted APK’s SHA-256 with the matching filename under **Check APK**. The ZIP has a different hash.
3. Check the **phone** and **coexistence** emulator results separately. For a listening test, use the same track and output device each time.

For a playback bug, include your Android version, output device, source and the steps that reproduce it. Remove account details and tokens from screenshots and logs.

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

[Original documentation and full contributor credits](https://github.com/williamkery2009/Mochy-Music-bitchord/blob/fb7ef0ccde06728b3ec94e0b359268177a84acea/README.md)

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
