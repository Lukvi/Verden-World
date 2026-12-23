#!/usr/bin/env bash
# Compila o núcleo (Java puro, sem Minecraft) e roda as verificações.
set -euo pipefail
cd "$(dirname "$0")/.."
OUT=build/classes; mkdir -p "$OUT"
CORE_SOURCES=$(find src/main/java/io/github/lukvi/verdenworld/core -maxdepth 1 -name '*.java' ! -name 'RpgCanon.java' -print)
javac -d "$OUT" $CORE_SOURCES src/main/java/io/github/lukvi/verdenworld/world/*Structures.java src/main/java/io/github/lukvi/verdenworld/event/WorldNewsNetwork.java src/test/java/io/github/lukvi/verdenworld/core/ExplorationProgressChecks.java src/test/java/io/github/lukvi/verdenworld/core/WorldNewsNetworkChecks.java src/test/java/io/github/lukvi/verdenworld/core/RegionalMarketChecks.java src/test/java/io/github/lukvi/verdenworld/core/CoreChecks.java src/test/java/io/github/lukvi/verdenworld/core/FlerinChecks.java src/test/java/io/github/lukvi/verdenworld/core/VillaesChecks.java src/test/java/io/github/lukvi/verdenworld/core/WorldEventChecks.java src/test/java/io/github/lukvi/verdenworld/core/CanonStructureChecks.java
java -cp "$OUT" io.github.lukvi.verdenworld.core.CoreChecks src/main/resources/verden_world/maps
java -cp "$OUT" io.github.lukvi.verdenworld.core.FlerinChecks src/main/resources/verden_world/maps
java -cp "$OUT" io.github.lukvi.verdenworld.core.VillaesChecks src/main/resources/verden_world/maps
java -cp "$OUT" io.github.lukvi.verdenworld.core.WorldEventChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.WorldNewsNetworkChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.ExplorationProgressChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.RegionalMarketChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.CanonStructureChecks src/main/resources/verden_world/maps
