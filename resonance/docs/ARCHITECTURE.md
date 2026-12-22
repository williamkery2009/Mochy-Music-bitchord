# Resonance Prism Architecture

## Overview

Resonance Prism (`app.williamkery.resonance.prism`) is a **patch-based Android build** living on the `resonance-prism` branch of `williamkery2009/Resonance-Prism`.

> **Critical distinction:** The root Gradle project (`app/`, `modules/`, `providers/`) is **Mochy Music**. Running `./gradlew` at the repository root builds Mochy Music, **not** Resonance Prism.

Instead, `resonance/build.sh` clones the pinned upstream **BitChord 1.11.1** commit (`7fea3d11b6e76d142ff78ce36fd24034c820cac0`), applies ten sequential patches, runs localized branding (`resonance/brand.py`), builds **OpenJOC** native object decoding and copies the **KEMAR** spatial renderer, rebuilds the `x86_64` FFmpeg/librempeg JNI decoder, runs targeted unit tests, and assembles release APKs into `build/out/`.

## Upstream Lineage & Licensing

- **BitChord** (`kushagrasinghx/BitChord`, commit `7fea3d11b6e76d142ff78ce36fd24034c820cac0`): base player, AutoMix, YouTube/source resolution, Listen Together rooms.
- **Mochy Music** (`realidkroo/Mochy-Music`, GPL-3.0): original fork base and audio effects (8D orbit, Freeverb room, visualizer tap).
- **OpenJOC** (`chyinan/OpenJOC` 0.22.1, Apache-2.0, commit `b7f807fc77f077056a71da1979e5166de289874c`): E-AC-3 JOC object decoding and binaural rendering with University of York SADIE II HRTFs.
- **MIT Media Lab KEMAR** (1994): binaural 5.1/7.1 channel-bed filter bank (`resonance/spatial/kemar.h`).
- **Orchard-derived transition code**: AGPL notices preserved.

All original credits, licenses, and `AGENTS.md` rules must be preserved. No ads, subscriptions, or paywalls.

## Repository Layout

| Path | Role |
| --- | --- |
| `resonance/build.sh` | Authoritative build pipeline (checkout → patch → brand → native → test → assemble) |
| `resonance/*.patch` | Active patches (10) plus historical archive patches (12, not applied) |
| `resonance/brand.py` | Applies `Resonance Prism` brand across localized `strings.xml` while preserving resource IDs and partner names |
| `resonance/objects/` | OpenJOC Rust C-API build script, JNI bridge (`joc.cpp`), voicing DSP (`voicing.h`), host tests |
| `resonance/spatial/` | MIT KEMAR 5.1/7.1→2ch NEON binaural renderer (`headphones.cpp`, `kemar.h`, `Headphones.kt`), host test |
| `resonance/rooms/` | Standalone Go WebSocket chat relay (`chat.go`, `mixed_test.go`, `Dockerfile`, `go.mod`) and Android patch (`android.patch`) |
| `resonance/smoke.sh` | Emulator smoke test (onboarding, WAV, 5.1 E-AC-3, raw `.ec3`, OpenJOC lifecycle fixture) |
| `resonance/test-coexistence.sh` | Side-by-side coexistence test with official BitChord v1.11.1 APK |
| `resonance/ThetaTest.kt` | Standalone Kotlin verification for `ThetaProfile` USB audio EQ |
| `resonance/TuneCodeTest.kt` | Standalone Kotlin verification for `RP1:` 7-band EQ code round-trips |
| `.github/workflows/resonance.yml` | CI build, APK verification, emulator smoke test, and coexistence job |
| `.github/workflows/prism-rooms.yml` | CI Go test and Docker build for `resonance/rooms/` |
| `render.yaml` | Free-tier Singapore Render Docker deployment config for `prism-together-wk` |

## Active Patch Order (`resonance/build.sh`)

1. `resonance/official-1.11.1.patch` (64 files, 4,011 lines) — core Resonance port onto BitChord 1.11.1 (DSP, Mochy effects, CenterReduction, KaraokeDevice, ForcePlay, AudioCache, native `resonance.cpp`, onboarding, Last.fm, Settings, strings)
2. `resonance/redmi.patch` (12 files) — Redmi 13 5G one-time preset, Karaoke masks/status, AutoMix models
3. `resonance/objects.patch` (8 files) — OpenJOC integration in `CMakeLists.txt`, `FfmpegAudioDecoder`, `FfmpegAudioRenderer`, `DrainingDecoder`, `PrecisionAudioSink`, `PlaybackService`
4. `resonance/playback-fix.patch` (3 files) — `MainActivity`, `BitPerfectAudioSink`, `SourcesScreen` fixes
5. `resonance/connect-isolation.patch` (1 file) — OS-assigned LAN Connect port advertised via mDNS in `LanConnect.kt` for coexistence with official BitChord
6. `resonance/voicing.patch` (5 files) — Atmos headphone voicing control (Neutral / Music / Wide)
7. `resonance/theta.patch` (6 files) — Portronics Conch Theta C (`AB13X USB Audio`) tuning profile and pipeline dialog label
8. `resonance/tunes.patch` (5 files) — Personal tune request draft and `RP1:` 7-band shareable EQ code import/export with single-step undo
9. `resonance/branding.patch` (20 files) — Resonance Prism package/identity (`app.williamkery.resonance.prism`), share cards, update checker, backup, LAN Connect branding
10. `resonance/rooms/android.patch` (3 files) — Invite-only Prism room chat client decoupled from official BitChord rooms

## High-Coupling Hotspots (Patch Overlap)

Several upstream files are patched multiple times in sequence:
- `SettingsSheet.kt` — 6 patches
- `AppSettings.kt` — 5 patches
- `DspChain.kt` — 4 patches
- `PrecisionAudioSink.kt` — 4 patches
- `MainActivity.kt` — 3 patches
- `PlaybackService.kt` — 3 patches

Changes to these files should be checked carefully against earlier and later patches in the sequence.
