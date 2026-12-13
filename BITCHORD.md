# BitChord for Mochy

Open the full player and long-press its background to open the player selector. Pick BitChord. Pick Flagship to return to Mochy. Tap the cover for lyrics. The lower half of the lyrics brings the controls back after five seconds of inactivity. The queue button keeps the transport on screen. Tap the format badge for stream information.

## Source and changes

Adapted on 2026-12-13 from [kushagrasinghx/BitChord](https://github.com/kushagrasinghx/BitChord) under GPL-3.0. See LICENSE. The bc_ic_ vectors come from sharedUi commonMain. The Kotlin adaptations are in ui/player/bitchord. MeshGradient includes the Android palette and FadeCurve code. The port includes LyricLine, the swept text drawing code from PlayerLyrics, PlayerChrome, ExpandedPlayPauseMotion and PlayerSkipMotion. ThinSlider omits BitChord Automix. LyricsControlsGesture handles taps over the list. NowPlayingScreen adapts the phone layout and PlayerControls. SyncedLyricsPanel uses the PlayerLyrics falloff and backing typography with Mochy timestamps, translations, and Media3 playback.

The fork uses static covers, Mochy queue and output services, and Android system music volume. It does not port BitChord group listening, its full live glass compositor, or all dock and karaoke animation paths. The debug workflow generates a fresh test key per run. Installing over a different debug signature requires removing the previous fork first, which deletes its local data. The official app has its own ID.

## Device checks still needed

Test on ARM64 with a local file and a streaming provider. Verify pause, seek, previous and next, queue reorder, output selection, volume keys, artwork changes and missing artwork. Check plain, LRC, timed words, backing lines, offset, source selection, tap to seek, scroll and auto-hide. Rotate in each page and switch back to Flagship. Verify the official app remains installed and confirm deep-link routing in the Android chooser.
