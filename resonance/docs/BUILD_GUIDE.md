# Build Guide

## Prerequisites

Verified versions from `resonance/build.sh`, BitChord `7fea3d11b6e76d142ff78ce36fd24034c820cac0`, and `.github/workflows/resonance.yml`:

- **JDK**: 17 (`JavaVersion.VERSION_17`, `JvmTarget.JVM_17`)
- **Android SDK**:
  - `compileSdk = 37` (`platforms;android-37.0`)
  - `targetSdk = 36`
  - `minSdk = 26`
  - `build-tools;36.0.0` (or latest installed)
  - `ndk;27.0.12077973` (pinned in BitChord `native/ffmpeg/build.sh`)
- **Rust**: stable 1.89+ with `rustup` targets `aarch64-linux-android` and `x86_64-linux-android`
- **Native tools**: `cmake`, `ninja`, `gcc`/`g++` (C++17), `nasm`, `readelf` (binutils), `make`
- **Scripting / Media**: `python3`, `ffmpeg`/`ffprobe` (for smoke test fixtures)
- **Backend**: `go` 1.23+ (`go.mod` targets `1.23`; Dockerfile uses `golang:1.27-bookworm`)

## Environment Variables

```bash
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64
export PATH="$JAVA_HOME/bin:$PATH"
export ANDROID_HOME=/opt/android-sdk
export ANDROID_SDK_ROOT=/opt/android-sdk
export ANDROID_NDK=/opt/android-sdk/ndk/27.0.12077973
export ANDROID_NDK_HOME="$ANDROID_NDK"
```

## Full Prism Build

Always run from the repository root:

```bash
bash resonance/build.sh
```

What `build.sh` does:
1. Creates a clean temporary workspace under `build/resonance.XXXXXX`.
2. Shallow-fetches BitChord `7fea3d11b6e76d142ff78ce36fd24034c820cac0`.
3. Applies the 10 patches in order (see `resonance/build.sh`).
4. Runs `python3 resonance/brand.py` to update localized strings.
5. Runs `bash resonance/objects/build.sh`:
   - Fetches OpenJOC `b7f807fc77f077056a71da1979e5166de289874c`.
   - Copies OpenJOC & SADIE II notices into `app/src/main/assets/openjoc/`.
   - Runs `voicing_test.cpp` and `test.cpp` (against `joc.lifecycle.ec3`).
   - Builds `libopenjoc_capi.a` for `aarch64-linux-android` and `x86_64-linux-android`.
6. Copies `resonance/spatial/{headphones.cpp,kemar.h}` and `Headphones.kt`.
7. Builds `ABIS=x86_64 bash native/ffmpeg/build.sh` (librempeg commit `8e8b221e207f685119fcfe276ae28c94ff6f5aa0`).
8. Checks every `libffmpegJNI.so` with `readelf -Ws` for unresolved `ff_`, `avcodec_`, or `avutil_` symbols.
9. Runs Gradle:
   - `:app:testProdDebugUnitTest` (targeted: `BitPerfectAudioSinkTest`, `JamInviteLinkTest`, `PartyHostOnlyControlTest`, `PartyQueueMoveTest`)
   - `:app:assembleProdRelease`
10. Copies APKs to `build/out/Resonance-Prism-<abi>.apk` and verifies `Resonance-Prism-arm64-v8a.apk` is non-empty.

> Never make permanent edits inside `build/resonance.*`; always update patches or files under `resonance/`.

## APK Verification Checks (matching CI)

```bash
tools=$(find "$ANDROID_HOME/build-tools" -mindepth 1 -maxdepth 1 -type d | sort -V | tail -1)
for f in build/out/*.apk; do
  "$tools/apksigner" verify "$f"
  "$tools/aapt" dump badging "$f" | grep -E "package: name='app.williamkery.resonance.prism'|native-code:"
  unzip -Z1 "$f" | grep libresonance.so
  sha256sum "$f"
done
```
