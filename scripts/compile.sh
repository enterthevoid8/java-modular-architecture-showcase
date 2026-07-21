#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
rm -rf "$ROOT/build"
mkdir -p "$ROOT/build/main" "$ROOT/build/test"
find "$ROOT/src/main/java" -name '*.java' | sort > "$ROOT/build/main-sources.txt"
javac --release 17 -Xlint:all -Werror -d "$ROOT/build/main" @"$ROOT/build/main-sources.txt"
find "$ROOT/src/test/java" -name '*.java' | sort > "$ROOT/build/test-sources.txt"
javac --release 17 -Xlint:all -Werror -cp "$ROOT/build/main" -d "$ROOT/build/test" @"$ROOT/build/test-sources.txt"
