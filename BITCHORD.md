# BitChord 1.10.1 in Mochy Music

This fork of [Mochy Music by realidkroo](https://github.com/realidkroo/Mochy-Music) uses the [original sharedUi from BitChord by kushagrasinghx](https://github.com/kushagrasinghx/BitChord/tree/06b658585891248bb7dafa117000b22540a96673/sharedUi) under GPL-3.0. See LICENSE and upstream credits. Adapted 2026-12-13. Upstream assets retain their respective notices.

Open the full player, long-press the background and select BitChord. Select Flagship to return. The original NowPlayingScreen, PlayerControls, PlayerLyrics, PlayerQueue, PlayerDock, artwork renderers, motion and controls timer come from the pinned source. The adapter supplies Mochy playback and its providers, downloads, metadata, volume and lyric timing. Animated canvas and BitChord network services are disabled. Output selection, source selection, overflow actions and some queue operations open Mochy sheets. BitChord's standalone party, account, bulk selection and cast services are not integrated. Menu frost uses the phone snapshot backdrop on Android 12 and later, and the shared fallback on older devices. Identical rendering and gesture behavior require device comparison.

## Building

Use JDK 21, Android SDK 36, NDK 27.0.12077973 and an Android 8 or later device. Run from the repository root.

```sh
bash scripts/bitchord-ui.sh
bash gradlew :app:compileArm64FossDebugKotlin :app:assembleArm64FossDebug :app:testArm64FossDebugUnitTest
```

The first command fetches the pinned source, builds upstream sharedUi with its Gradle wrapper and generates two local AARs. Repeat after cleaning build outputs. The preparation script selects just the models required by the UI, inlines a library shelf label, and provides the phone theme and fonts. No upstream app, playback engine or login is bundled. Both debug workflows run this step. CI generates a fresh debug key. Back up data before removing any previous debug build with a different signature. Official Mochy uses a separate ID.

## Device checks pending

Compare the same track and timestamps at identical display density, insets and font size on both apps. Include play and pause, full-bleed art, art changes, missing art, timed and plain lyrics, controls after five seconds, tap-to-seek, queue, volume, rotation, minimize, provider changes and switching back to Flagship.
