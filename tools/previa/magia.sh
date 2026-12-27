#!/usr/bin/env bash
# Imagens das telas e modelos de magia: bash tools/previa/magia.sh [pasta]
set -euo pipefail
cd "$(dirname "$0")/../.."
OUT="$(mktemp -d)"
C=src/main/java/io/github/lukvi/verdenworld/core
javac -encoding UTF-8 -d "$OUT" "$C/ArcaneArts.java" "$C/GrimoireSpells.java" "$C/SpellMesh.java" "$C/SpellUi.java" \
    "$C/GrimoireView.java" tools/previa/PreviaMagia.java
java -Djava.awt.headless=true -cp "$OUT" PreviaMagia "${1:-build/previa-magia}"
