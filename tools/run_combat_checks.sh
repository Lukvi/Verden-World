#!/usr/bin/env bash
# Verificações do sistema de combate (Java puro, sem Minecraft).
set -euo pipefail
cd "$(dirname "$0")/.."
OUT=build/combat-classes; mkdir -p "$OUT"
javac -d "$OUT" src/main/java/io/github/lukvi/verdenworld/core/CombatPolicy.java \
    src/test/java/io/github/lukvi/verdenworld/core/CombatPolicyChecks.java
java -cp "$OUT" io.github.lukvi.verdenworld.core.CombatPolicyChecks
