#!/usr/bin/env bash
# Imagens da tela do condutor, do painel e da barra de viagem: bash tools/previa/viagem.sh [pasta]
set -euo pipefail
cd "$(dirname "$0")/../.."
OUT="$(mktemp -d)"
javac -nowarn -encoding UTF-8 -d "$OUT" -sourcepath src/main/java:tools/previa tools/previa/PreviaViagem.java
java -Djava.awt.headless=true -cp "$OUT" PreviaViagem "${1:-build/previa-viagem}"
