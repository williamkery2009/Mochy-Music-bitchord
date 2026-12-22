# Performance & Primary Device Target

## Primary Hardware Profile (Private Engineering Reference)

> Do **not** mention personal device models or earphone names in public-facing README graphics or release marketing.

- **Phone**: Redmi 13 5G (`2406ERN9CI`), Android 16, Snapdragon 4 Gen 2 AE, ARM64, display target nearest 120 Hz where supported
- **Listening Hardware**: Portronics Conch Theta Type-C (`AB13X USB Audio`, VID:PID `001f:0b21`, Stereo 16-bit 48 kHz)

## Existing Performance Optimizations (from `resonance/README.md` & patches)

- **One-time Redmi preset (`RedmiProfile.kt`)**: Requests supported refresh rate nearest 120 Hz, enables High Performance, Liquid Glass, progressive blur, lyric blur/blending, and 4-thread AutoMix analysis. Settings stay editable.
- **Native raster & DSP**: C++ artwork mesh/blur (`libresonance.so`) with Kotlin fallback; ARM64 NEON FIR binaural renderer (`headphones.cpp`); zero-allocation per-decoder OpenJOC voicing (`voicing.h`) with bounded scratch buffer.
- **Compose & visualizer efficiency**: Draw-phase seek fill & tint reads, second-boundary timestamps, cached lyric focus, bounded 128 px ambient thumbnail cache, FFT skipping with idle sleep when bars settle, and worker-thread spectrum analysis.
- **Built-in frame meter (`ResonanceMeter.kt`)**: On-demand sampling in Settings → Performance → Frame time (average, P95, missed deadlines on Android 12+).

## Optimization Principles

1. Preserve visual fidelity, animations, and audio quality — never fake hardware capabilities or disable thermal/safety limits.
2. Profile before optimizing: distinguish emulator numbers from physical-device measurements.
3. Prefer `dumpsys gfxinfo <pkg> framestats`, Perfetto traces, and Android Studio Profiler on the physical phone to measure jank, thermal throttling after 10+ minutes, memory churn, and audio latency.

## Baseline Status

- **Physical device**: Not connected to this remote Linux VM; physical-device frame time, thermal, battery, and USB audio latency baselines are **pending**.
- **CI emulator**: Historical `resonance.yml` runs capture `frames.txt`, `player-frames.txt`, and `timing.txt` under the `Resonance-test` artifact on `x86_64` software GPU.
