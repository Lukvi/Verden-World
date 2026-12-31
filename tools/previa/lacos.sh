#!/usr/bin/env bash
# Imagens da conversa e dos laços: bash tools/previa/lacos.sh [pasta]
set -euo pipefail
cd "$(dirname "$0")/../.."
OUT="$(mktemp -d)"
C=src/main/java/io/github/lukvi/verdenworld/core
javac -encoding UTF-8 -d "$OUT" "$C/ArcaneArts.java" "$C/GrimoireSpells.java" "$C/SpellMesh.java" "$C/SpellUi.java" \
    "$C/GrimoireView.java" "$C/PartyPolicy.java" "$C/PartyUi.java" "$C/NpcSheet.java" "$C/BondPolicy.java" "$C/BondUi.java" "$C/TalkUi.java" "$C/SocialPolicy.java" "$C/PlayersUi.java" tools/previa/PreviaMagia.java tools/previa/PreviaLacos.java
java -Djava.awt.headless=true -cp "$OUT" PreviaLacos "${1:-build/previa-lacos}"
