# UI Performance Audit — Resonance Prism

- **Branch**: `antigravity/feature-ui-performance` (branched from `origin/resonance-prism` at `512bd29`)
- **Inspected source**: Patched BitChord `7fea3d11b6e76d142ff78ce36fd24034c820cac0` tree inside `build/resonance.Ocsf3d`
- **Scope**: Static source & configuration audit only. **No fabricated benchmarks.** Physical-device Perfetto/`gfxinfo`/Macrobenchmark measurements remain pending until a device is connected.

## What Already Works Well (Preserve)

- **R8 & resource shrinking**: `release` enables `isMinifyEnabled = true` and `isShrinkResources = true`, plus a dedicated `benchmark` buildType (`app/build.gradle.kts`).
- **Scaled blur sampling**: `OptimizedHaze.kt` uses `HazeInputScale.Fixed(0.33f)` so mini-player and nav-bar blur do not sample at full resolution every scroll frame.
- **Shader & artwork caching**: `RuntimeShaderCache.kt` caches AGSL `RuntimeShader` instances; `ArtworkMeshBackdrop.kt` bakes full blur into cached `ImageBitmap`s; `Resonance` already uses a bounded 128 px ambient thumbnail cache and draw-phase seek fill / tint reads.
- **Zero `SubcomposeAsyncImage` calls**: All 118 Coil/image references avoid the expensive `SubcomposeAsyncImage` layout-on-load anti-pattern.
- **Built-in frame meter**: `ResonanceMeter.kt` measures frame timings on Android 12+.

## Ranked Bottlenecks & Findings

### P0 — No Baseline Profile or Macrobenchmark Module
- **Evidence**: Zero `*baseline*` / `*benchmark*` Gradle modules or `.prof` files exist in the project (`app/build.gradle.kts`, `settings.gradle.kts`).
- **Impact**: Cold startup and first scroll/player-expansion transitions suffer JIT compilation overhead and class-loading spikes on Snapdragon 4 Gen 2 AE.
- **Solution**: Add a `benchmark` Macrobenchmark + Baseline Profile generator module targeting cold start, Home scroll, player expand/collapse, and lyrics scroll (keeping existing `benchmark` buildType intact).

### P1 — No Compose Compiler Stability Config or Metrics Reports
- **Evidence**: No `composeCompiler { ... }` block, `stabilityConfigurationFile`, or compiler metrics/reports exist in `build.gradle.kts`, `app/build.gradle.kts`, or `sharedUi/build.gradle.kts`.
- **Impact**: Unstable collections/DTOs from `:shared` / external libraries can trigger broad recompositions inside massive screens (`NowPlayingScreen.kt` 4,852 lines, `SettingsSheet.kt` 3,684 lines, `PlayerLyrics.kt` 3,438 lines, `PlayerControls.kt` 2,581 lines, `DetailScreen.kt` 2,539 lines).
- **Solution**: Enable opt-in Compose compiler reports/metrics Gradle task and author a `compose_compiler_config.conf` covering immutable domain/playback types without changing runtime behavior.

### P1 — Missing `key` & `contentType` and Unmemoized `.chunked()` in Lazy Lists
- **Evidence**: Across `app/src/main/java/com/music/bitchord/ui` and `sharedUi/src`:
  - **48** total `items()` / `itemsIndexed()` calls
  - Only **28** specify `key =` (**20 missing**)
  - Only **1** specifies `contentType =` (**47 missing** — `SpeedDialShelf.kt:132`)
  - High-impact hot spots:
    - `HomeScreen.kt:530` — `items(shelf.items.chunked(RECENT_TRACKS_PER_COLUMN))` (allocates new lists on every recomposition + missing `key`/`contentType`)
    - `DetailScreen.kt:754` — `items(top.chunked(SONGS_PER_COLUMN))` (same pattern)
    - `HomeScreen.kt:347` (`chips`), `HomeScreen.kt:996` (`shelf.items`) — missing `key`/`contentType`
    - `DetailScreen.kt:856`, `DetailScreen.kt:875` — missing `key`/`contentType`
    - `PlayerLyrics.kt:2106` (`itemsIndexed(lines)`) — missing `key`/`contentType`
    - `SearchScreen.kt:365`, `HistoryScreen.kt:70`, `SpeedDialShelf.kt:132,166`, `TopPicksShelf.kt:214`
- **Impact**: Reordering, track changes, or shelf refreshes force extra recompositions, discard composition slots, and allocate short-lived lists during scrolling.
- **Solution**: Wrap `.chunked(...)` in `remember(items) { ... }`, add deterministic `key` lambdas and `contentType` strings to all hot `LazyList`/`LazyGrid` sites.

### P2 — No `reportFullyDrawn()` Startup Measurement Hook
- **Evidence**: Zero `reportFullyDrawn` calls in `app/` or `sharedUi/`.
- **Impact**: Cannot accurately measure Time to Full Display (TTFD) via Macrobenchmark or `am start -W` / Perfetto.
- **Solution**: Wire `ReportDrawnWhen` / `reportFullyDrawn()` once Home initial content or skeleton transition settles.

### P2 — Per-Frame / Allocation Hotspots in Player & Canvas Components
- **Evidence**: Static scan found **71** `createBitmap` / `asImageBitmap` / `Paint()` / `Path()` / `Matrix()` / `runBlocking` sites across UI code, concentrated in:
  - `CanvasArtworkPlayer.kt` (10 sites; also 18 blur/shader/frame-loop sites)
  - `TopPicksShelf.kt` (7 sites)
  - `LyricsShareCard.kt` (6 sites)
  - `PlayerPlayPauseMotion.kt` (4 sites)
  - `AndroidLyricsShareSheet.kt` (3 sites)
  - `InnerShadowModifier.kt` (3 sites)
- **Impact**: Potential GC pressure and frame-time spikes on animated transitions and scrolling shelves.
- **Solution**: Profile each file with Compose metrics + Android Studio Allocations, then hoist/remember reusable `Path`/`Paint`/`Matrix` objects in draw scopes.

### P2 — Monolithic Composables Increase Recomposition Blast Radius
- **Evidence**: `NowPlayingScreen.kt` (4,852 lines), `MainViewModel.kt` (4,132 lines), `SettingsSheet.kt` (3,684 lines), `PlayerLyrics.kt` (3,438 lines), `PlayerControls.kt` (2,581 lines).
- **Impact**: Harder to isolate state reads and harder for Codex/Antigravity to edit without conflicts.
- **Solution**: Gradually introduce focused, narrow-parameter child composables (do **not** do a big-bang refactor inside a patch).

### P3 — Dual Refresh-Rate Voting (`MainActivity.kt` & `PlayerSheetMotion.kt`)
- **Evidence**: Both `MainActivity.kt:559-562` and `PlayerSheetMotion.kt:220-222` independently set `window.attributes.preferredRefreshRate` and `window.setFrameRatePowerSavingsBalanced(...)`.
- **Impact**: Reasonable (since `ModalBottomSheet` owns its own `Window`), but worth verifying on Android 16 (Redmi 13 5G) that closing the player sheet cleanly restores the activity's thermal/power vote.

## Recommended Implementation Roadmap (Awaiting Approval)

1. **Phase 1 — Measurement & Visibility (zero visual change)**
   - Enable opt-in Compose compiler stability reports + `compose_compiler_config.conf`.
   - Add `reportFullyDrawn()` hook for TTFD measurement.
   - Add Macrobenchmark / Baseline Profile module (run locally or via CI once physical device/emulator is available).
2. **Phase 2 — Zero-Risk Scroll & Recomposition Fixes (identical visuals)**
   - Memoize `.chunked(...)` in `HomeScreen.kt` and `DetailScreen.kt`.
   - Add stable `key` and `contentType` to all hot `LazyList`/`LazyRow`/`LazyGrid` call sites (Home, Detail, Lyrics, Search, SpeedDial, TopPicks, History).
3. **Phase 3 — Allocation & Motion Tuning (profile-gated)**
   - Hoist reusable `Paint`/`Path`/`Matrix` objects in `TopPicksShelf.kt`, `PlayerPlayPauseMotion.kt`, `InnerShadowModifier.kt`, and `CanvasArtworkPlayer.kt`.
   - Verify 120 Hz frame pacing, player expand/collapse, and lyrics scroll on a real Android 16 device with `dumpsys gfxinfo framestats` and Perfetto.

## Target Files (For Approval Before Editing)

Because Resonance Prism is patch-based, UI edits will be authored as a focused patch (e.g. `resonance/ui-perf.patch`) applied after the existing patches — touching only UI files outside Codex's DSP/backend/room-chat scope:
- `app/build.gradle.kts`, `sharedUi/build.gradle.kts` (Compose compiler config/metrics only)
- `sharedUi/.../ui/screens/HomeScreen.kt`
- `app/.../ui/screens/DetailScreen.kt`
- `sharedUi/.../ui/screens/SpeedDialShelf.kt`
- `sharedUi/.../ui/screens/TopPicksShelf.kt`
- `sharedUi/.../ui/screens/SearchScreen.kt`
- `app/.../ui/screens/HistoryScreen.kt`
- `sharedUi/.../ui/player/PlayerLyrics.kt`
- `sharedUi/.../ui/player/PlayerPlayPauseMotion.kt`
- `app/.../ui/components/backdrop/shadow/InnerShadowModifier.kt`
- `app/.../ui/player/CanvasArtworkPlayer.kt`
- `app/.../MainActivity.kt` (`reportFullyDrawn()` only — coordinate since `MainActivity.kt` is touched by 3 existing patches)
