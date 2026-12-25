#!/usr/bin/env bash
# Gera plantas e vistas superiores dos volumes realmente emitidos pelo worldgen.
set -euo pipefail
cd "$(dirname "$0")/.."
if [ ! -f build/classes/io/github/lukvi/verdenworld/core/VerdenTerrain.class ]; then
  ./tools/run_checks.sh
fi
javac -cp build/classes -d build/classes tools/java/StructurePreview.java
java -Djava.awt.headless=true -cp build/classes StructurePreview src/main/resources/verden_world/maps build/visual-previews
