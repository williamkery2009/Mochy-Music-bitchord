# Legacy & Active Patch Inventory

This inventory classifies all 22 patch files in `resonance/` (and `resonance/rooms/`) **without deleting or moving any files**. Cleanup should be performed in a separate maintenance PR after maintainer review.

## Active Patches (Applied in Order by `resonance/build.sh`)

Target upstream revision: **BitChord `7fea3d11b6e76d142ff78ce36fd24034c820cac0`** (1.11.1).

| # | Patch | Lines | Files | Status | Summary |
| --- | --- | ---: | ---: | --- | --- |
| 1 | `resonance/official-1.11.1.patch` | 4,011 | 64 | **Active** | Squashed Resonance port onto BitChord 1.11.1 (`app.williamkery.resonance.prism`): DSP, Mochy effects, CenterReduction, KaraokeDevice, ForcePlay, AudioCache, native `resonance.cpp`, onboarding, Last.fm, Settings, strings |
| 2 | `resonance/redmi.patch` | 420 | 12 | **Active** | One-time Redmi 13 5G preset, relaxed 64-bit Karaoke eligibility, Karaoke masks/status, AutoMix models |
| 3 | `resonance/objects.patch` | 403 | 8 | **Active** | OpenJOC E-AC-3 JOC integration in CMake, `FfmpegAudioDecoder`, `FfmpegAudioRenderer`, `DrainingDecoder`, `PrecisionAudioSink`, `PlaybackService` |
| 4 | `resonance/playback-fix.patch` | 85 | 3 | **Active** | `MainActivity`, `BitPerfectAudioSink`, and `SourcesScreen` playback/source switching fixes |
| 5 | `resonance/connect-isolation.patch` | 63 | 1 | **Active** | OS-assigned LAN Connect port advertised via mDNS in `LanConnect.kt` for coexistence with official BitChord |
| 6 | `resonance/voicing.patch` | 190 | 5 | **Active** | Atmos headphone voicing control (Neutral / Music / Wide) |
| 7 | `resonance/theta.patch` | 266 | 6 | **Active** | Portronics Conch Theta C (`AB13X USB Audio`) tuning profile and pipeline dialog label |
| 8 | `resonance/tunes.patch` | 272 | 5 | **Active** | Personal tune request email draft and `RP1:` 7-band EQ code import/export with single-step undo |
| 9 | `resonance/branding.patch` | 484 | 20 | **Active** | Resonance Prism branding across share cards, update checker, backup, LAN Connect, and APKs |
| 10 | `resonance/rooms/android.patch` | 710 | 3 | **Active** | Invite-only Prism room chat client (`/v2`) decoupled from official BitChord Listen Together rooms |

## Historical / Superseded Patches (NOT Applied by `resonance/build.sh`)

These 12 patches come from the earlier BitChord `06b658585891248bb7dafa117000b22540a96673` lineage documented in [`resonance/README.md`](../README.md#earlier-resonance-development-notes). Their functionality was rolled into `official-1.11.1.patch` (or replaced).

| Patch | Lines | Files | Target Package | Classification | Notes |
| --- | ---: | ---: | --- | --- | --- |
| `resonance/android.patch` | 778 | 32 | — | **Superseded** | Initial Resonance port (Mochy 8D/Freeverb, native `libresonance.so`) |
| `resonance/preview.patch` | 816 | 34 | `...preview` | **Superseded** | 0.2.0 Preview: six playback adjustments & `ResonanceMeter` frame time |
| `resonance/live.patch` | 683 | 27 | `...live` | **Superseded** | 0.3.0 Live: spectrum/waveform visualizer (`AudioTap`) |
| `resonance/motion.patch` | 612 | 27 | `...motion` | **Superseded** | 0.4.0 Motion: draw-phase seek fill, second-boundary timestamps, cached lyric focus |
| `resonance/studio.patch` | 631 | 28 | `...studio` | **Superseded** | 0.5.0 Studio: direct DAC controls, Last.fm setup, quality cap override |
| `resonance/atmos.patch` | 287 | 3 | — | **Superseded** | E-AC-3 / Dolby Atmos decoder preference order |
| `resonance/decoder.patch` | 49 | 2 | — | **Obsolete / Potentially Reusable** | x86_64 FFmpeg NASM build script tweak; verify if still relevant if upstream changes `native/ffmpeg/build.sh` |
| `resonance/space.patch` | 505 | 27 | `...space` | **Superseded** | 0.6.0 Space: KEMAR 5.1/7.1 headphone surround integration (now copied directly from `resonance/spatial/`) |
| `resonance/flow.patch` | 548 | 26 | `...flow` | **Superseded** | 0.7.0 Flow: FFT skipping, visualizer idle sleep, document picker fallback |
| `resonance/pulse.patch` | 686 | 30 | `...pulse` | **Superseded** | 0.8.0 Pulse: Force Play, 128px ambient thumbnail cache, P95 frame meter |
| `resonance/pulsefix.patch` | 410 | 24 | `...pulsefix` | **Superseded** | 0.8.1 Pulse: Welcome keyboard insets & signed-out Home banner removal |
| `resonance/prism.patch` | 605 | 34 | `...prism` | **Superseded** | 0.9.0 Prism: adaptive launcher icon, radial brush reuse, offscreen gradient pause |

## Totals

- **Active**: 10 patches, 6,904 lines
- **Historical (unapplied)**: 12 patches, 6,610 lines

## Recommended Cleanup Plan (Separate Maintenance PR)

1. Verify `resonance/official-1.11.1.patch` contains all needed logic from the 12 historical patches (especially `decoder.patch`).
2. Move the 12 historical patches into `resonance/archive/` (preserving git history).
3. Update `resonance/README.md` links to point to `resonance/archive/` if referenced.
