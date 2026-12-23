#!/usr/bin/env bash
# Compila o núcleo (Java puro, sem Minecraft) e roda as verificações.
set -euo pipefail
cd "$(dirname "$0")/.."
OUT=build/classes; mkdir -p "$OUT"
javac -d "$OUT" src/main/java/io/github/lukvi/verdenworld/core/*.java src/main/java/io/github/lukvi/verdenworld/world/FlerinStructures.java src/test/java/io/github/lukvi/verdenworld/core/CoreChecks.java src/test/java/io/github/lukvi/verdenworld/core/FlerinChecks.java
java -cp "$OUT" io.github.lukvi.verdenworld.core.CoreChecks src/main/resources/verden_world/maps
java -cp "$OUT" io.github.lukvi.verdenworld.core.FlerinChecks src/main/resources/verden_world/maps
