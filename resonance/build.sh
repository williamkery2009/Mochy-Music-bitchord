#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
base=$PWD
rev=06b658585891248bb7dafa117000b22540a96673
mkdir -p build
work=$(mktemp -d "$base/build/resonance.XXXXXX")
cd "$work"
git init -q
git fetch --depth=1 --no-tags https://github.com/kushagrasinghx/BitChord.git "$rev"
git checkout -q --detach "$rev"
git apply "$base/resonance/android.patch"
git apply "$base/resonance/preview.patch"
git apply "$base/resonance/live.patch"
git apply "$base/resonance/motion.patch"
git apply "$base/resonance/studio.patch"
git apply "$base/resonance/atmos.patch"
git apply "$base/resonance/decoder.patch"
git apply "$base/resonance/space.patch"
git apply "$base/resonance/flow.patch"
git apply "$base/resonance/pulse.patch"
git apply "$base/resonance/pulsefix.patch"
git apply "$base/resonance/prism.patch"
git apply "$base/resonance/personal.patch"
cp "$base/resonance/spatial/"{headphones.cpp,kemar.h} app/src/main/cpp/
cp "$base/resonance/spatial/Headphones.kt" app/src/main/java/com/music/bitchord/playback/audio/
if [[ -z "${ANDROID_NDK:-}" ]]; then
    export ANDROID_NDK="${ANDROID_NDK_HOME:-$(find "$ANDROID_HOME/ndk" -mindepth 1 -maxdepth 1 -type d | sort -V | tail -1)}"
fi
ABIS=x86_64 bash native/ffmpeg/build.sh
for lib in app/src/main/jniLibs/*/libffmpegJNI.so; do
    readelf -Ws "$lib" > "$work/codec-symbols"
    if grep -E 'UND +(ff_|avcodec_|avutil_)' "$work/codec-symbols"; then exit 1; fi
done
bash gradlew --no-daemon --max-workers=2 -Pkotlin.compiler.execution.strategy=in-process -Dorg.gradle.jvmargs="-Xmx5g -Dfile.encoding=UTF-8" :app:assembleProdRelease
mkdir -p "$base/build/out"
for apk in app/build/outputs/apk/prod/release/*.apk; do
  for arch in arm64-v8a universal armeabi-v7a x86_64; do
    if [[ $apk == *"$arch"* ]]; then cp "$apk" "$base/build/out/Resonance-$arch.apk"; fi
  done
done
test -s "$base/build/out/Resonance-arm64-v8a.apk"
