#!/usr/bin/env bash
# Imagem da tela de uma loja: bash tools/previa/loja.sh [pasta]
set -euo pipefail
cd "$(dirname "$0")/../.."
OUT="$(mktemp -d)"
C=src/main/java/io/github/lukvi/verdenworld/core
javac -encoding UTF-8 -d "$OUT" "$C/ArcaneArts.java" "$C/GrimoireSpells.java" "$C/SpellMesh.java" "$C/SpellUi.java" \
    "$C/GrimoireView.java" "$C/PartyPolicy.java" "$C/PartyUi.java" "$C/ShopUi.java" "$C/DicePolicy.java" "$C/NpcSheet.java" tools/previa/PreviaMagia.java tools/previa/PreviaLoja.java
java -Djava.awt.headless=true -cp "$OUT" PreviaLoja "${1:-build/previa-loja}"
