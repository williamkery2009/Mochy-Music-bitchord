# Audio Engine & DSP Pipeline

## Processing Paths

Resonance Prism preserves a strict separation between **processed float playback** and **direct bit-perfect output**:

- **Bit-perfect / direct USB**: Bypasses all DSP, EQ, `ThetaProfile`, `CenterReduction`, `MochyOrbit`, `MochyRoom`, and binaural renderers. Releases exclusive USB/AAudio routes promptly after pause (instead of holding for 30s).
- **Processed float pipeline (`DspChain` / `PrecisionAudioSink`)**: Runs source-rate float processing before final dithering to 16-bit PCM (no upsampling in `ThetaProfile`).

## Spatial & Object Decoding

### 1. OpenJOC E-AC-3 JOC → Binaural (`resonance/objects/`)
- Uses OpenJOC 0.22.1 (`b7f807fc77f077056a71da1979e5166de289874c`) built as `libopenjoc_capi.a` for `arm64-v8a` and `x86_64`.
- Processes unencrypted **48 kHz** E-AC-3 JOC access units into virtual **7.1.4 → binaural stereo** using University of York SADIE II HRTFs:
  - `OPENJOC_HRTF_SADIE_D1_KU100` (default)
  - `OPENJOC_HRTF_SADIE_D2_KEMAR`
- One `Session` per ExoPlayer decoder (including the preloaded AutoMix deck), reset on seek.
- `voicing.h` runs per-decoder, zero-allocation one-pole sections (145, 950, 4200, 500 Hz) supporting modes:
  - `0` = Neutral
  - `1` = Music (default; lifts centered bass and vocal presence)
  - `2` = Wide (adds subtle high-frequency side lift)
- Applies +3 dB (`1.41253754f`) gain with a backwards-scanned 2 ms lookahead attack and stereo-linked ~90 ms release peak limiter (`0.965` threshold), preserving interaural level cues.
- Bypasses extra spatial, orbit, and room effects on object playback.
- Falls back to channel-bed decode on incompatible packets.

### 2. MIT KEMAR 5.1/7.1 Channel-Bed Renderer (`resonance/spatial/`)
- Renders 2, 6, or 8-channel float PCM at 44.1 kHz or 48 kHz to binaural stereo in 128-frame blocks (`headphones.cpp`).
- Uses ARM64 NEON (`vfmaq_n_f32`) intrinsics when compiling for `__aarch64__`.
- Equal reference level (`gain = 0.68f`) across stereo and surround front pairs, with stereo-linked soft-knee peak limiting above `0.9`.
- History and scratch buffers live in a caller-owned direct `ByteBuffer` (no heap allocations per callback).

## Headset Tuning & Personal Tunes

- **Conch Theta C (`ThetaProfile.kt`)**: Matches processed stereo USB audio identified as `AB13X` or `Conch Theta` (or all USB devices when opted in).
  - `0` = Off, `1` = Balanced (100 Hz +1.64 dB, 330 Hz −0.69 dB, 2350 Hz +0.73 dB at 48 kHz), `2` = Bass (100 Hz +2.91 dB).
  - Reduced adjustment when combined with OpenJOC. Bypasses speakers, Bluetooth, multichannel PCM, and direct bit-perfect routes.
- **Personal Tunes (`TuneCode.kt`)**: Shareable 7-band manual EQ codes (`RP1:<b0>,...,<b6>`) at 60, 150, 400, 1000, 2500, 6000, 14000 Hz, clamped to ±12 dB rounded to 0.01 dB, with one-step undo on import.

## Vocal Reduction & Karaoke

- **AutoMix & Karaoke**: Official BitChord controller/analyzer/models preserved. `redmi.patch` relaxes the fixed 8-core check and allows 64-bit devices with ≥1.5 GB available above Android's low-memory threshold to attempt separation; the official speed test still disables it if behind.
- **Stereo Vocal Reduction (`CenterReduction.kt`)**: Model-free center attenuation (~12 dB) preserving side signal; bypassed on mono, multichannel, and direct bit-perfect playback.
