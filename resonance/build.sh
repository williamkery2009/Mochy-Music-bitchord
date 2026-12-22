#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
base=$PWD
rev=7fea3d11b6e76d142ff78ce36fd24034c820cac0
mkdir -p build
work=$(mktemp -d "$base/build/resonance.XXXXXX")
cd "$work"
git init -q
git fetch --depth=1 --no-tags https://github.com/kushagrasinghx/BitChord.git "$rev"
git checkout -q --detach "$rev"
git apply "$base/resonance/official-1.11.1.patch"
git apply "$base/resonance/redmi.patch"
git apply "$base/resonance/objects.patch"
git apply "$base/resonance/playback-fix.patch"
git apply "$base/resonance/connect-isolation.patch"
git apply "$base/resonance/voicing.patch"
git apply "$base/resonance/theta.patch"
git apply "$base/resonance/tunes.patch"
git apply "$base/resonance/claude-rendering.patch"
git apply "$base/resonance/branding.patch"
git apply "$base/resonance/rooms/android.patch"
git apply "$base/resonance/ui-perf.patch"
git apply "$base/resonance/ui-perf-phase2.patch"
git apply "$base/resonance/prism-update.patch"
sed -i 's/versionName = "0.9.0-prism"/versionName = "0.9.2-prism"/; s/versionCode = rootProject.extra\["bitchordVersionCode"\] as Int/versionCode = 49/' app/build.gradle.kts
python3 "$base/resonance/brand.py"
if [[ ${1:-} == --test-updater ]]; then
    cp "$base/resonance/spatial/"{headphones.cpp,kemar.h} "$base/resonance/objects/joc.cpp" app/src/main/cpp/
    cp "$base/resonance/spatial/Headphones.kt" app/src/main/java/com/music/bitchord/playback/audio/
    bash gradlew --no-daemon --max-workers=2 -Pkotlin.compiler.execution.strategy=in-process -Dorg.gradle.jvmargs="-Xmx5g -Dfile.encoding=UTF-8" \
        :app:testProdDebugUnitTest --tests "*PrismReleaseTest" --tests "*UpdateAssetSelectionTest" --tests "*AppUpdateDownloadTest"
    exit 0
fi
bash "$base/resonance/objects/build.sh"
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
bash gradlew --no-daemon --max-workers=2 -Pkotlin.compiler.execution.strategy=in-process -Dorg.gradle.jvmargs="-Xmx5g -Dfile.encoding=UTF-8" :app:testProdDebugUnitTest --tests "*PrismReleaseTest" --tests "*UpdateAssetSelectionTest" --tests "*AppUpdateDownloadTest" --tests "*BitPerfectAudioSinkTest" --tests "*JamInviteLinkTest" --tests "*PartyHostOnlyControlTest" --tests "*PartyQueueMoveTest" :app:assembleProdRelease
mkdir -p "$base/build/out"
for apk in app/build/outputs/apk/prod/release/*.apk; do
  for arch in arm64-v8a universal armeabi-v7a x86_64; do
    if [[ $apk == *"$arch"* ]]; then cp "$apk" "$base/build/out/Resonance-Prism-$arch.apk"; fi
  done
done
test -s "$base/build/out/Resonance-Prism-arm64-v8a.apk"
