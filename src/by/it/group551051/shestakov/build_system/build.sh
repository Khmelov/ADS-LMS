#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

JAR="init.jar"
OUT="out"

if [[ ! -f "$JAR" ]]; then
    echo "Error: not found: $JAR" >&2
    exit 1
fi

rm -rf "$OUT"
mkdir -p "$OUT"

echo "Building..."
find src -name '*.java' -print0 | xargs -0 javac -cp "$JAR" -d "$OUT"

echo "Build finished: $OUT"
