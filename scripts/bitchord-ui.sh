#!/usr/bin/env bash
# Build only the shared UI and model layer of BitChord 1.10.1 (GPL-3.0).
set -euo pipefail
root=$(cd "$(dirname "$0")/.." && pwd)
rev=06b658585891248bb7dafa117000b22540a96673
src="$root/build/bitchord-source"
if [[ ! -d "$src/.git" ]]; then
    git init -q "$src"
fi
if ! git -C "$src" cat-file -e "$rev^{commit}" 2>/dev/null; then
    git -C "$src" fetch --no-tags --depth=1 https://github.com/kushagrasinghx/BitChord.git "$rev"
fi
git -C "$src" checkout -q --detach "$rev"
cd "$root"
python3 scripts/prepare_bitchord.py "$src"
cd "$root/build/bitchord-ui"
bash gradlew --no-daemon --max-workers=2 -Pkotlin.compiler.execution.strategy=in-process :shared:assembleRelease :sharedUi:assembleRelease
cp shared/build/outputs/aar/shared-release.aar sharedUi/build/outputs/aar/sharedUi-release.aar "$root/build/bitchord-ui/"
