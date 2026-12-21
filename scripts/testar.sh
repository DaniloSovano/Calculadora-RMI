#!/usr/bin/env bash
set -euo pipefail
raiz="$(cd "$(dirname "$0")/.." && pwd)"
bash "$raiz/scripts/compilar.sh"
java -cp "$raiz/build/classes:$raiz/build/test-classes" br.edu.calculadorarmi.TesteCalculadora
