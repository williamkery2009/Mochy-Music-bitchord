# Resonance Prism

**William Kery** · [@williamkery2009](https://github.com/williamkery2009)<br>
Project lead and maintainer of the Resonance Prism Android fork

[Android builds](https://github.com/williamkery2009/Mochy-Music-bitchord/actions/workflows/resonance.yml?query=branch%3Aresonance-prism) · [Listening guide](resonance/README.md) · [Report an issue](https://github.com/williamkery2009/Mochy-Music-bitchord/issues)

I started Resonance Prism because I wanted my home screen to reflect what I actually play. I also wanted to hear how different versions of a song sound on the phone and earphones I use every day. That’s why this fork puts listening history, source selection and headphone controls within reach.

## What we built

| Feature | How to use it |
| --- | --- |
| Personal Home | Play a few songs from Search, then pull down to refresh Home. Replay history and recent listening guide the recommendations. |
| Force Play | Open **Settings → Sources** while a song is playing. Choose an enabled source to restart the track there and keep the rest of the queue. |
| AutoMix | Open the queue and turn on AutoMix. The player downloads analysis models for transitions between songs. |
| Karaoke | Enable Karaoke in Playback settings, then tap the mic in Lyrics. On Redmi 13 5G, stereo vocal reduction keeps the vocals slider available when full separation falls behind. |
| Headphone audio | Check the audio pipeline to see whether a compatible object mix is playing through the virtual 7.1.4 headphone renderer. |

## Request a personal tune

Open **Settings → Request a tune** or find the same option in **Equalizer**. Describe your phone, earphones, connection and what you want to hear differently. Add a reference song if you like. Tap **Open email**, review the draft and send it to William. If you use webmail, **Copy request** includes the address and message.

When you receive a reply, copy just the `RP1:` code. Open **Request a tune → Apply a tune code**, check the seven gains and tap **Apply EQ**. The tune applies to all processed outputs. Bit-perfect output bypasses it. Use **Restore previous EQ** to undo the last import.

[How to create and share a tune](resonance/README.md#personal-tunes)

## My listening setup

I tune this fork for the **Redmi 13 5G** and **Portronics Conch Theta C** USB-C earphones. Here’s where I’d start on that setup.

1. Connect the earphones and select **Conch Theta C → Balanced** in Settings.
2. For supported Atmos mixes, turn on **Dolby Atmos** and **Headphone surround**. Turn off bit-perfect playback so the app can process the audio.
3. Start with **Music** and **KU100** under **Atmos headphone sound**. Try **KEMAR** on the same chorus and reopen the track after changing the headphone model.

The earphone presets are listening preferences. They haven’t been calibrated against an individual pair. The independent renderer needs compatible 48 kHz E-AC-3 JOC audio and has no Dolby certification.

## Install on Android

Open [Resonance builds](https://github.com/williamkery2009/Mochy-Music-bitchord/actions/workflows/resonance.yml?query=branch%3Aresonance-prism) and choose a run with a successful **release** job. Under **Artifacts**, download **Resonance-arm64** for the Redmi 13 5G or **Resonance-universal** for other supported architectures. Extract the ZIP and open the APK.

> **Before reinstalling**, use **Settings → Backup and Restore → Export data**. Automated builds use temporary signing keys, so Android may require you to uninstall the previous version. The export includes settings and listening history. Downloaded audio needs to be fetched again.

## Build from source

Use JDK 17, Android SDK and NDK, CMake, NASM, readelf and Rust 1.89 or newer with rustup.

```sh
git clone --single-branch --branch resonance-prism https://github.com/williamkery2009/Mochy-Music-bitchord.git
cd Mochy-Music-bitchord
bash resonance/build.sh
```

The script writes APKs to `build/out/`. The Android package is `app.williamkery.resonance.prism`. See the [build guide](resonance/README.md#building-this-branch) for the source revision and patch order.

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

<!-- mochy-credit:start · f208ad37 -->
## Forking Mochy

Forks are welcome, that's what open source is for! Just two asks:

- **Keep the credit.** If you rename it, please keep credits of this app, the other project that helped mochy possible.
- **Keep it free.** Mochy is not monetized and never will be. Please don't put features behind a paywall. A donation page is fine.

<!-- mochy-credit:end -->
