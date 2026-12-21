#!/usr/bin/env bash
# Stage just the standalone chat module for the existing CI test directory.
set -euo pipefail
kit=$(cd "$(dirname "$0")" && pwd)
mkdir -p backend
cp "$kit"/{go.mod,go.sum,chat.go,mixed_test.go} backend/
