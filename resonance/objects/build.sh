#!/usr/bin/env bash
# Run inside the pinned BitChord checkout. Keep OpenJOC outside Gradle's source roots.
set -euo pipefail
objects=$(cd "$(dirname "$0")" && pwd)
cpp=$PWD/app/src/main/cpp
assets=$PWD/app/src/main/assets/openjoc
mkdir -p "$assets" "$cpp/arm64-v8a" "$cpp/x86_64"
mkdir openjoc
cd openjoc
revision=b7f807fc77f077056a71da1979e5166de289874c
git init -q
git fetch --quiet --depth=1 --no-tags https://github.com/chyinan/OpenJOC.git "$revision"
git checkout -q --detach "$revision"
cp LICENSE THIRD_PARTY_NOTICES.md "$assets/"
for preset in d1-ku100 d2-kemar; do
    cp "crates/openjoc-hrtf-sadie-ii-$preset/NOTICE" "$assets/$preset-NOTICE"
done
cp crates/openjoc-capi/include/openjoc.h "$objects/joc.cpp" "$objects/voicing.h" "$cpp/"
rustup target add aarch64-linux-android x86_64-linux-android
export CARGO_BUILD_JOBS=3
build_capi() {
    cargo rustc --locked --release -p openjoc-capi --lib --crate-type staticlib "$@"
}
g++ -O3 -std=c++17 "$objects/voicing_test.cpp" -o test-tone
./test-tone
build_capi
g++ -std=c++17 -O3 -Icrates/openjoc-capi/include "$objects/test.cpp" target/release/libopenjoc_capi.a -ldl -lm -lpthread -o test-joc
./test-joc crates/openjoc-capi/tests/fixtures/joc.lifecycle.ec3
for triple in aarch64-linux-android x86_64-linux-android; do
    abi=arm64-v8a
    if [[ $triple == x86_64* ]]; then abi=x86_64; fi
    build_capi --target "$triple"
    cp "target/$triple/release/libopenjoc_capi.a" "$cpp/$abi/"
done
