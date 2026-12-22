# Macrobenchmark & Baseline Profile Template

This directory contains opt-in Macrobenchmark and Baseline Profile source templates targeting Resonance Prism's existing `benchmark` build type (`app.williamkery.resonance.prism.benchmark`).

It is kept under `resonance/benchmark/` (outside `settings.gradle.kts`) so ordinary builds and offline environments do not pull extra `androidx.benchmark` / `androidx.profileinstaller` artifacts.

## Target Package & Build Type
- Target app ID: `app.williamkery.resonance.prism.benchmark`
- Target build type: `prodBenchmark` (already defined in `app/build.gradle.kts` with R8 enabled, non-debuggable, signed with debug key)

## Included Benchmarks
1. **`StartupBenchmark.kt`** — Cold startup (`StartupTimingMetric`) measuring TTID and TTFD (backed by `ReportContentReady` / `ReportDrawnWhen` in `HomeScreen.kt`).
2. **`ScrollAndLyricsBenchmark.kt`** — `FrameTimingMetric` + `MemoryUsageMetric` placeholders for Home shelf scrolling, player expansion/collapse, and lyrics scrolling.
3. **`BaselineProfileGenerator.kt`** — `BaselineProfileRule` capturing cold-start + Home scroll hot paths.

## How to Run on a Physical Device (e.g. Redmi 13 5G, Android 16)
1. Ensure Maven Central is reachable.
2. Copy this directory into the generated BitChord checkout under `benchmark/` and include `:benchmark` in `settings.gradle.kts`.
3. Install `:app:installProdBenchmark` on the connected device.
4. Run:
   ```bash
   ./gradlew :benchmark:connectedBenchmarkAndroidTest
   ```
5. Record actual JSON outputs under `resonance/docs/` and distinguish emulator vs physical-device runs.
