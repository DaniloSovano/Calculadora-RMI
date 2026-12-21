#!/usr/bin/env bash
set -euo pipefail
raiz="$(cd "$(dirname "$0")/.." && pwd)"
mkdir -p "$raiz/build/classes" "$raiz/build/test-classes"
find "$raiz/src/main/java" -name '*.java' -print0 | xargs -0 javac -encoding UTF-8 -d "$raiz/build/classes"
find "$raiz/src/test/java" -name '*.java' -print0 | xargs -0 javac -encoding UTF-8 -cp "$raiz/build/classes" -d "$raiz/build/test-classes"
echo 'Compilação concluída.'
