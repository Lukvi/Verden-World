#!/usr/bin/env bash
# Gera plantas rasterizadas dos blocos arquitetônicos realmente emitidos pelo worldgen.
set -euo pipefail
cd "$(dirname "$0")/.."
./tools/run_checks.sh
javac -cp build/classes -d build/classes tools/java/StructurePreview.java
java -Djava.awt.headless=true -cp build/classes StructurePreview src/main/resources/verden_world/maps build/visual-previews
