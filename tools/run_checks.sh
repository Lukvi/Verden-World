#!/usr/bin/env bash
# Compila o núcleo (Java puro, sem Minecraft) e roda as verificações.
set -euo pipefail
cd "$(dirname "$0")/.."
OUT=build/classes; mkdir -p "$OUT"
javac -encoding UTF-8 -d "$OUT" src/main/java/io/github/lukvi/verdenworld/core/*.java src/main/java/io/github/lukvi/verdenworld/core/sim/*.java src/test/java/io/github/lukvi/verdenworld/core/*.java
java -cp "$OUT" io.github.lukvi.verdenworld.core.CoreChecks src/main/resources/verden_world/maps
java -cp "$OUT" io.github.lukvi.verdenworld.core.SimChecks src/main/resources/verden_world/sim
