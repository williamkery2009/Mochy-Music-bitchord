# AI Handoff

## Current Status

- **Phase**: Initial environment setup & baseline verification (no feature changes made)
- **Active branch**: `antigravity/development` (tracking `origin/resonance-prism`)
- **Latest integration commit**: `512bd29b64550135f64d9d20e0b09b2dd3c5275a` (`Add cinematic glass-record animation to the README [skip ci]`)
- **Latest code commit**: `73ed4956762918138fa2aeed312d85bfce3f5539` (tag `prism-v0.9.0-room-chat`, `Require one-time invitations and verified Prism chat sessions`)
- **Pinned BitChord revision**: `7fea3d11b6e76d142ff78ce36fd24034c820cac0`
- **Pinned OpenJOC revision**: `b7f807fc77f077056a71da1979e5166de289874c`
- **Responsible assistant**: Google Antigravity

## Completed in Setup

- Configured full remote branch tracking (`+refs/heads/*:refs/remotes/origin/*`), fetched all branches & tags, created `antigravity/development`.
- Verified GitHub CLI auth (`williamkery2009`, 0 open PRs).
- Installed missing host build tools: `nasm` 2.16.01, `ffmpeg` 6.1.1, `openjdk-17-jdk-headless`, Rust Android targets (`aarch64-linux-android`, `x86_64-linux-android`), Android SDK `platforms;android-37.0`, `ndk;27.0.12077973`, `build-tools;36.0.0`.
- Verified host tests pass:
  - `resonance/spatial/test.cpp` (44.1/48 kHz × 2/6/8 ch) — PASS
  - `resonance/objects/voicing_test.cpp` (bass +1.32 dB, center +0.95 dB, side +1.24 dB) — PASS
  - `go -C resonance/rooms test -v ./...` (`TestMixedRoom`, 0.42s) — PASS
- Drafted and moved shared engineering docs into `resonance/docs/` (`ARCHITECTURE.md`, `DEVELOPMENT.md`, `BUILD_GUIDE.md`, `AUDIO_ENGINE.md`, `PERFORMANCE.md`, `BACKEND.md`, `TESTING.md`, `AI_HANDOFF.md`, `PATCH_INVENTORY.md`).

## Ownership Boundaries

- **ChatGPT Codex**: Audio engine & DSP, spatial audio, AutoMix, backend infrastructure, Listen Together networking, room chat, GitHub releases, final integration.
- **Google Antigravity**: UI rendering, animation engineering, performance profiling, memory optimization, UI testing, Android debugging, development documentation.

## In Progress / Blockers

- **Baseline Android build (`bash resonance/build.sh`)**: Retrying `:app:testProdDebugUnitTest` + `:app:assembleProdRelease` inside `build/resonance.Ocsf3d` after earlier Maven Central HTTP 429 rate limiting.
- **First engineering assignment**: UI performance audit on `antigravity/feature-ui-performance` (no major code edits until maintainer approves the audit & roadmap).
- **Physical device & emulator**: Not available on this remote VM; no physical-device benchmarks or emulator runs performed locally.

## Files Being Modified

- `resonance/docs/*.md` (initial documentation PR from `antigravity/development` → `resonance-prism`).

## Known Technical Debt / Risks

1. **Stacked patch coupling**: `SettingsSheet.kt` (6 patches), `AppSettings.kt` (5), `DspChain.kt` (4), `PrecisionAudioSink.kt` (4), `MainActivity.kt` (3), and `PlaybackService.kt` (3) are repeatedly patched in sequence — fragile for upstream BitChord updates and parallel AI edits.
2. **Historical patches mixed in `resonance/`**: 12 unused legacy patches sit alongside the 10 active ones (documented in `PATCH_INVENTORY.md`).
3. **Host tool gaps**: `kotlinc` is not installed standalone (so `ThetaTest.kt` and `TuneCodeTest.kt` are not wired into CI automatically).
4. **Go version drift**: `resonance/rooms/go.mod` declares `go 1.23`, VM has `go 1.24.3`, and `Dockerfile` / `prism-rooms.yml` use `go 1.27`.
5. **Signing keys**: CI uses temporary debug signing keys; preview upgrades can require uninstall/reinstall after manual backup.
6. **In-memory chat relay**: Free Render instances restart/sleep; active rooms (4h max) and pending invites (5m) are lost on restart.

## Pending Decisions for Maintainer

1. Review and merge the initial documentation PR (`antigravity/development` → `resonance-prism`).
2. Approve UI performance optimization roadmap before Antigravity implements changes on `antigravity/feature-ui-performance`.
3. Schedule a separate maintenance PR to move the 12 superseded patches into `resonance/archive/`.
