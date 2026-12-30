#!/usr/bin/env bash
# Imagem da voz de prisão: bash tools/previa/crime.sh [pasta]
set -euo pipefail
cd "$(dirname "$0")/../.."
OUT="$(mktemp -d)"
C=src/main/java/io/github/lukvi/verdenworld/core
javac -encoding UTF-8 -d "$OUT" "$C/ArcaneArts.java" "$C/GrimoireSpells.java" "$C/SpellMesh.java" "$C/SpellUi.java" \
    "$C/GrimoireView.java" "$C/PartyPolicy.java" "$C/PartyUi.java" "$C/CrimePolicy.java" "$C/CrimeUi.java" "$C/NpcSheet.java" tools/previa/PreviaMagia.java tools/previa/PreviaCrime.java
java -Djava.awt.headless=true -cp "$OUT" PreviaCrime "${1:-build/previa-crime}"
