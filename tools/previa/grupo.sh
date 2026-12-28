#!/usr/bin/env bash
# Imagens do painel e da tela do grupo: bash tools/previa/grupo.sh [pasta]
set -euo pipefail
cd "$(dirname "$0")/../.."
OUT="$(mktemp -d)"
C=src/main/java/io/github/lukvi/verdenworld/core
javac -encoding UTF-8 -d "$OUT" "$C/ArcaneArts.java" "$C/GrimoireSpells.java" "$C/SpellMesh.java" "$C/SpellUi.java" \
    "$C/GrimoireView.java" "$C/PartyPolicy.java" "$C/PartyUi.java" "$C/NpcSheet.java" tools/previa/PreviaMagia.java tools/previa/PreviaGrupo.java
java -Djava.awt.headless=true -cp "$OUT" PreviaGrupo "${1:-build/previa-grupo}"
