#!/usr/bin/env bash
# Compila o núcleo (Java puro, sem Minecraft) e roda as verificações.
set -euo pipefail
cd "$(dirname "$0")/.."
OUT=build/classes; mkdir -p "$OUT"
CORE_SOURCES=$(find src/main/java/io/github/lukvi/verdenworld/core -maxdepth 1 -name '*.java' ! -name 'RpgCanon.java' -print)
javac -d "$OUT" $CORE_SOURCES src/main/java/io/github/lukvi/verdenworld/world/Canvas.java src/main/java/io/github/lukvi/verdenworld/world/Trades.java src/main/java/io/github/lukvi/verdenworld/world/ShopSpots.java src/main/java/io/github/lukvi/verdenworld/world/*Structures.java src/main/java/io/github/lukvi/verdenworld/world/House.java src/main/java/io/github/lukvi/verdenworld/world/VillageLayouts.java src/main/java/io/github/lukvi/verdenworld/world/VillageFeatures.java src/main/java/io/github/lukvi/verdenworld/world/Districts.java src/main/java/io/github/lukvi/verdenworld/world/StreetLife.java src/test/java/io/github/lukvi/verdenworld/core/CoreChecks.java src/test/java/io/github/lukvi/verdenworld/core/FlerinChecks.java src/test/java/io/github/lukvi/verdenworld/core/SettlementDemographicsChecks.java src/test/java/io/github/lukvi/verdenworld/core/ResidentWorkCatalogChecks.java src/test/java/io/github/lukvi/verdenworld/core/HouseholdGroupingChecks.java src/test/java/io/github/lukvi/verdenworld/core/HouseholdActivityCatalogChecks.java src/test/java/io/github/lukvi/verdenworld/core/TransportCatalogChecks.java src/test/java/io/github/lukvi/verdenworld/core/RegionalProductionChecks.java src/test/java/io/github/lukvi/verdenworld/core/RegionalTradeNetworkChecks.java src/test/java/io/github/lukvi/verdenworld/core/RegionalLogisticsCatalogChecks.java src/test/java/io/github/lukvi/verdenworld/core/CargoSlotPlannerChecks.java src/test/java/io/github/lukvi/verdenworld/core/CommunityEventCalendarChecks.java src/test/java/io/github/lukvi/verdenworld/core/CommunityActivityCatalogChecks.java src/test/java/io/github/lukvi/verdenworld/core/VisualDesignCatalogChecks.java src/test/java/io/github/lukvi/verdenworld/core/SettlementRoutePlannerChecks.java src/test/java/io/github/lukvi/verdenworld/core/TransportItineraryChecks.java
java -cp "$OUT" io.github.lukvi.verdenworld.core.CoreChecks src/main/resources/verden_world/maps
java -cp "$OUT" io.github.lukvi.verdenworld.core.FlerinChecks src/main/resources/verden_world/maps

java -cp "$OUT" io.github.lukvi.verdenworld.core.SettlementDemographicsChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.ResidentWorkCatalogChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.HouseholdGroupingChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.HouseholdActivityCatalogChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.TransportCatalogChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.RegionalProductionChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.RegionalTradeNetworkChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.RegionalLogisticsCatalogChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.CargoSlotPlannerChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.CommunityEventCalendarChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.CommunityActivityCatalogChecks

java -cp "$OUT" io.github.lukvi.verdenworld.core.VisualDesignCatalogChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.SettlementRoutePlannerChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.TransportItineraryChecks
