<p align="center">
  <picture>
    <source media="(prefers-reduced-motion: no-preference)" srcset="resonance/art/record-cinematic.svg">
    <img src="resonance/art/record-cinematic-still.svg" width="100%" alt="Resonance Prism: a glass record with shifting prisms of light and a miniature audio spectrum">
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
  <a href="resonance/art/screenshots/home.png"><img src="resonance/art/screenshots/home.png" width="31%" alt="Prism Home with Blinding Lights playing in the mini player"></a>
  <a href="resonance/art/screenshots/now-playing.png"><img src="resonance/art/screenshots/now-playing.png" width="31%" alt="Blinding Lights by The Weeknd playing in Prism with After Hours artwork"></a>
  <a href="resonance/art/screenshots/lyrics.png"><img src="resonance/art/screenshots/lyrics.png" width="31%" alt="Synchronized lyrics and playback controls for Blinding Lights"></a>
</p>

<p align="center">
  <sub>Home &nbsp; · &nbsp; Now Playing &nbsp; · &nbsp; Lyrics</sub><br>
  <sub><a href="https://music.apple.com/us/album/blinding-lights/1499378108?i=1499378607">Blinding Lights — The Weeknd</a> &nbsp; · &nbsp; 30-second preview &nbsp; · &nbsp; <a href="https://github.com/williamkery2009/Resonance-Prism/actions/runs/50783220177">Android 16</a></sub>
</p>

**Home** learns from recent plays and the songs you replay. To try it, play a few tracks from Search and refresh Home.

**The queue** stays in place when you switch sources with Force Play. Turn on AutoMix to blend one track into the next.

**Listen Together** lets friends on Prism and BitChord share a queue. Sign in with YouTube Music, create a party and share the six-character code. [Room chat](resonance/rooms/README.md) is invite-only for Prism listeners. The host shares a separate one-time chat code.

**Personal tunes** are seven EQ settings you can share in a single line. In the preview, open **Settings → Request a tune** and tell me what you hear. I’ll send back a code you can try and undo.

<details>
<summary><strong>Install a preview</strong></summary>

Sign in to GitHub, open a successful [Resonance build](https://github.com/williamkery2009/Resonance-Prism/actions/workflows/resonance.yml?query=branch%3Aresonance-prism) and download **Resonance-arm64** or **Resonance-universal** if you’re unsure. Extract the ZIP and open the APK.

**Back up before switching builds.** In **Settings → Backup and Restore → Export data**, save a copy outside Prism. Preview signing keys change, so Android may require you to uninstall the previous version. Downloaded music is excluded from backups.

</details>

<details>
<summary><strong>Build from source</strong></summary>

Prism lives on the `resonance-prism` branch. Use the [build guide](resonance/README.md#building-this-branch) to set up the Android toolchain, then run the Prism build script.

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

<!-- mochy-credit:start · f208ad37 -->
## Forking Mochy

Forks are welcome, that's what open source is for! Just two asks:

- **Keep the credit.** If you rename it, please keep credits of this app, the other project that helped mochy possible.
- **Keep it free.** Mochy is not monetized and never will be. Please don't put features behind a paywall. A donation page is fine.

<!-- mochy-credit:end -->
