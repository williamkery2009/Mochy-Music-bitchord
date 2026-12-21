#!/usr/bin/env bash
# Run in an empty build directory. Same upstream as the Android assembly.
set -euo pipefail
kit=$(cd "$(dirname "$0")" && pwd)
rev=7fea3d11b6e76d142ff78ce36fd24034c820cac0
git init -q
git fetch --depth=1 --no-tags https://github.com/kushagrasinghx/BitChord.git "$rev"
git checkout -q --detach "$rev"
git apply "$kit/server.patch"
cp "$kit/mixed_test.go" backend/
