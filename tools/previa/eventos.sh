#!/usr/bin/env bash
# Imagem dos acontecimentos de rua: bash tools/previa/eventos.sh [pasta]
set -euo pipefail
cd "$(dirname "$0")/../.."
OUT="$(mktemp -d)"
C=src/main/java/io/github/lukvi/verdenworld/core
javac -encoding UTF-8 -d "$OUT" "$C/ArcaneArts.java" "$C/GrimoireSpells.java" "$C/SpellMesh.java" "$C/SpellUi.java" \
    "$C/GrimoireView.java" "$C/EventUi.java" "$C/ChronicleUi.java" "$C/InnPolicy.java" "$C/JourneyPolicy.java" "$C/JourneyUi.java" "$C/ShiftUi.java" "$C/CareerPolicy.java" "$C/GuildPolicy.java" "$C/GuildUi.java" "$C/SkyUi.java" "$C/SkyPolicy.java" "$C/PlayerProgress.java" "$C/SkillProgress.java" tools/previa/PreviaMagia.java tools/previa/PreviaEventos.java
java -Djava.awt.headless=true -cp "$OUT" PreviaEventos "${1:-build/previa-eventos}"
