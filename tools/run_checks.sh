#!/usr/bin/env bash
# Compila o núcleo (Java puro, sem Minecraft) e roda as verificações.
set -euo pipefail
cd "$(dirname "$0")/.."
OUT=build/classes; mkdir -p "$OUT"
CORE_SOURCES=$(find src/main/java/io/github/lukvi/verdenworld/core -maxdepth 1 -name '*.java' ! -name 'RpgCanon.java' -print)
javac -d "$OUT" $CORE_SOURCES src/test/java/io/github/lukvi/verdenworld/core/MailChecks.java src/test/java/io/github/lukvi/verdenworld/core/OwnTavernChecks.java src/test/java/io/github/lukvi/verdenworld/core/RegularChecks.java src/test/java/io/github/lukvi/verdenworld/core/FishChecks.java src/test/java/io/github/lukvi/verdenworld/core/CropChecks.java src/test/java/io/github/lukvi/verdenworld/core/CineShotChecks.java src/test/java/io/github/lukvi/verdenworld/core/LanternFestivalChecks.java src/test/java/io/github/lukvi/verdenworld/core/AmbienceLevelChecks.java src/test/java/io/github/lukvi/verdenworld/core/KaramarrawPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/InnPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/WingGasPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/PeddlerPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/NightSkyPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/CartTowPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/WindPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/WildLifeChecks.java src/test/java/io/github/lukvi/verdenworld/core/CapitalFlyoverPathChecks.java src/test/java/io/github/lukvi/verdenworld/core/RaceTraitPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/CityAtmospherePolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/ArrivalBannerPolicyChecks.java src/main/java/io/github/lukvi/verdenworld/world/CityStructures.java src/main/java/io/github/lukvi/verdenworld/world/House.java src/main/java/io/github/lukvi/verdenworld/world/VillageLayouts.java src/main/java/io/github/lukvi/verdenworld/world/VillageFeatures.java src/main/java/io/github/lukvi/verdenworld/world/Trades.java src/main/java/io/github/lukvi/verdenworld/world/ShopSpots.java src/test/java/io/github/lukvi/verdenworld/world/SealedHomeChecks.java src/test/java/io/github/lukvi/verdenworld/core/FamePolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/NpcSheetChecks.java src/test/java/io/github/lukvi/verdenworld/core/NpcCombatPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/PartyPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/BondPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/SocialPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/ShopPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/ShopCatalogChecks.java src/test/java/io/github/lukvi/verdenworld/core/TavernNightChecks.java src/test/java/io/github/lukvi/verdenworld/core/TavernLifeChecks.java src/test/java/io/github/lukvi/verdenworld/core/GossipPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/HouseholdChecks.java src/test/java/io/github/lukvi/verdenworld/core/PlacementPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/CrimePolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/PrisonPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/GatePolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/StreetSceneChecks.java src/test/java/io/github/lukvi/verdenworld/core/FolkTalkChecks.java src/test/java/io/github/lukvi/verdenworld/core/PlayerLinesChecks.java src/test/java/io/github/lukvi/verdenworld/core/EventPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/RivalPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/CompanionPolicyChecks.java src/main/java/io/github/lukvi/verdenworld/world/RealEstate.java src/test/java/io/github/lukvi/verdenworld/world/RealEstateChecks.java src/test/java/io/github/lukvi/verdenworld/core/QuestPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/BlockadePolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/CharacterLookChecks.java src/test/java/io/github/lukvi/verdenworld/core/PopulationPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/SettlementDialogueChecks.java src/main/java/io/github/lukvi/verdenworld/world/*Structures.java src/main/java/io/github/lukvi/verdenworld/event/WorldNewsNetwork.java src/test/java/io/github/lukvi/verdenworld/core/CombatExperiencePolicyChecks.java src/test/java/io/github/lukvi/verdenworld/world/RoadNetworkChecks.java src/test/java/io/github/lukvi/verdenworld/world/SettlementInteriorChecks.java src/test/java/io/github/lukvi/verdenworld/world/RegionalLandmarkChecks.java src/test/java/io/github/lukvi/verdenworld/core/ExplorationProgressChecks.java src/test/java/io/github/lukvi/verdenworld/core/LocationDiscoveryChecks.java src/test/java/io/github/lukvi/verdenworld/core/LycanthropyCyclePolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/ExplorationScanPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/WorldNewsNetworkChecks.java src/test/java/io/github/lukvi/verdenworld/core/WorldNewsOrderingPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/RegionalMarketChecks.java src/test/java/io/github/lukvi/verdenworld/core/RegionalEconomyPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/RegionalReputationPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/CoreChecks.java src/test/java/io/github/lukvi/verdenworld/core/FlerinChecks.java src/test/java/io/github/lukvi/verdenworld/world/VillageChecks.java src/test/java/io/github/lukvi/verdenworld/world/StrongholdChecks.java src/test/java/io/github/lukvi/verdenworld/core/WorldEventChecks.java src/test/java/io/github/lukvi/verdenworld/core/WorldEventNarrativePolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/CanonStructureChecks.java src/test/java/io/github/lukvi/verdenworld/core/SettlementDressingChecks.java src/test/java/io/github/lukvi/verdenworld/core/SettlementPocketParkChecks.java src/test/java/io/github/lukvi/verdenworld/core/SettlementLifeStructuresChecks.java src/test/java/io/github/lukvi/verdenworld/core/TerrainDiagnosticsChecks.java src/test/java/io/github/lukvi/verdenworld/core/StructurePreviewDiagnosticsChecks.java src/test/java/io/github/lukvi/verdenworld/core/HydrologyChecks.java src/test/java/io/github/lukvi/verdenworld/core/SettlementRoadChecks.java src/test/java/io/github/lukvi/verdenworld/world/RegionalRoadChecks.java src/test/java/io/github/lukvi/verdenworld/core/CinematicCameraPathChecks.java src/test/java/io/github/lukvi/verdenworld/core/ArrivalTourPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/MarketVendorCatalogChecks.java src/test/java/io/github/lukvi/verdenworld/core/DailyRoutineChecks.java src/test/java/io/github/lukvi/verdenworld/core/RoutineCachePolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/WalkableTargetResolverChecks.java src/test/java/io/github/lukvi/verdenworld/core/GuardAlertPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/PatrolThreatPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/RoutineDestinationResolverChecks.java src/test/java/io/github/lukvi/verdenworld/core/AmbientRoutinePlannerChecks.java src/test/java/io/github/lukvi/verdenworld/core/RelationshipMilestonePolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/CommunitySupportPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/ResidentAidPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/TavernServicePolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/ResidentSocialRewardPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/WorkshopProductionPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/WorkshopStoragePolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/WorkshopCooldownPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/WorkshopCooldownLedgerChecks.java src/test/java/io/github/lukvi/verdenworld/core/WorkshopSearchPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/SettlementClearancePolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/StructurePlacementPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/TravelerDeparturePolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/MarketStockPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/MarketConsignmentPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/MarketAccessPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/DailyCooldownPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/ResidentHomePolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/DimensionCachePolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/CharacterHealthPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/CharacterProgressChecks.java src/test/java/io/github/lukvi/verdenworld/core/CharacterAttributePolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/DiceRollPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/AbilityEffectPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/AbilityAdaptationPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/AbilityOwnershipPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/AbilityActivationPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/AbilityRuleProfileChecks.java src/test/java/io/github/lukvi/verdenworld/core/CombatShieldPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/DailyAbilityUsePolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/AbilityLoadoutPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/VerdenCalendarChecks.java src/test/java/io/github/lukvi/verdenworld/core/ResidentEventRoutinePolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/RoadEncounterPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/TravelerEventDialoguePolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/MarketVendorPresencePolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/AtlasNavigationPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/AuraHudPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/AbilityCooldownHudPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/LeviathanSurgePolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/WorkstationReservationPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/FaunaBehaviorPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/DialogueTextPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/IntroductionPanelPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/GrimoireSpellsChecks.java src/test/java/io/github/lukvi/verdenworld/core/GroundCoverChecks.java src/main/java/io/github/lukvi/verdenworld/world/Canvas.java src/main/java/io/github/lukvi/verdenworld/world/StreetLife.java src/main/java/io/github/lukvi/verdenworld/world/Districts.java src/test/java/io/github/lukvi/verdenworld/world/KingdomStructuresChecks.java src/test/java/io/github/lukvi/verdenworld/world/CastleStructuresChecks.java src/test/java/io/github/lukvi/verdenworld/world/HouseChecks.java src/test/java/io/github/lukvi/verdenworld/world/DistrictsChecks.java src/test/java/io/github/lukvi/verdenworld/world/DungeonChecks.java src/test/java/io/github/lukvi/verdenworld/core/GuardianPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/BossPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/MentorPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/SafeTownPolicyChecks.java src/test/java/io/github/lukvi/verdenworld/core/ProsaChecks.java src/test/java/io/github/lukvi/verdenworld/core/JourneyChecks.java src/test/java/io/github/lukvi/verdenworld/core/CareerChecks.java src/test/java/io/github/lukvi/verdenworld/core/GuildChecks.java src/test/java/io/github/lukvi/verdenworld/core/SkyChecks.java
# Impede que uma verificação seja invocada sem seu .java estar na compilação.
echo "[checks] integridade: classes invocadas também precisam ser compiladas"
python3 - <<'PY'
import re
from pathlib import Path
script = Path("tools/run_checks.sh").read_text(encoding="utf-8")
javac = next((line for line in script.splitlines() if line.startswith("javac -d ")), "")
assert javac, "comando javac do núcleo ausente"
invoked = set(re.findall(r'java -cp "\$OUT" io\.github\.lukvi\.verdenworld\.core\.([A-Za-z0-9_]+)', script))
missing = sorted(name for name in invoked if f"src/test/java/io/github/lukvi/verdenworld/core/{name}.java" not in javac)
assert not missing, "checks invocados sem compilação: " + ", ".join(missing)
print(f"RunChecksCompilationCoverage: {len(invoked)} classes invocadas possuem fonte na compilação.")
PY

java -cp "$OUT" io.github.lukvi.verdenworld.core.GroundCoverChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.JourneyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.CareerChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.GuildChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.SkyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.CoreChecks src/main/resources/verden_world/maps
java -cp "$OUT" io.github.lukvi.verdenworld.core.AuraHudPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.ArrivalBannerPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.CityAtmospherePolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.RaceTraitPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.CapitalFlyoverPathChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.WildLifeChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.CartTowPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.WindPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.NightSkyPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.AmbienceLevelChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.LanternFestivalChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.CineShotChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.DialogueTextPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.IntroductionPanelPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.AbilityCooldownHudPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.AbilityOwnershipPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.AbilityActivationPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.AtlasNavigationPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.FlerinChecks src/main/resources/verden_world/maps
java -cp "$OUT" io.github.lukvi.verdenworld.world.VillageChecks src/main/resources/verden_world/maps
javac -nowarn -d "$OUT" -sourcepath src/main/java:src/test/java src/test/java/io/github/lukvi/verdenworld/world/StampChecks.java
java -cp "$OUT" io.github.lukvi.verdenworld.world.StampChecks src/main/resources/verden_world/maps
java -cp "$OUT" io.github.lukvi.verdenworld.core.MailChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.OwnTavernChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.RegularChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.FishChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.CropChecks
java -cp "$OUT" io.github.lukvi.verdenworld.world.StrongholdChecks src/main/resources/verden_world/maps
java -cp "$OUT" io.github.lukvi.verdenworld.world.DungeonChecks src/main/resources/verden_world/maps
java -cp "$OUT" io.github.lukvi.verdenworld.core.GuardianPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.BossPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.MentorPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.SafeTownPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.KaramarrawPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.InnPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.PeddlerPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.WingGasPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.WorldEventChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.WorldEventNarrativePolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.WorldNewsNetworkChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.WorldNewsOrderingPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.ExplorationProgressChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.LocationDiscoveryChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.LycanthropyCyclePolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.ExplorationScanPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.RegionalMarketChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.RegionalEconomyPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.RegionalReputationPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.CanonStructureChecks src/main/resources/verden_world/maps
java -cp "$OUT" io.github.lukvi.verdenworld.core.SettlementDressingChecks src/main/resources/verden_world/maps
java -cp "$OUT" io.github.lukvi.verdenworld.core.SettlementPocketParkChecks src/main/resources/verden_world/maps
java -cp "$OUT" io.github.lukvi.verdenworld.core.SettlementLifeStructuresChecks src/main/resources/verden_world/maps
java -cp "$OUT" io.github.lukvi.verdenworld.core.HydrologyChecks src/main/resources/verden_world/maps
java -cp "$OUT" io.github.lukvi.verdenworld.core.SettlementRoadChecks src/main/resources/verden_world/maps
java -cp "$OUT" io.github.lukvi.verdenworld.world.RegionalRoadChecks src/main/resources/verden_world/maps
java -cp "$OUT" io.github.lukvi.verdenworld.core.CinematicCameraPathChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.ArrivalTourPolicyChecks
# A lista de bancas deve permanecer estável e sem coordenadas repetidas.
java -cp "$OUT" io.github.lukvi.verdenworld.core.MarketVendorCatalogChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.DailyRoutineChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.ResidentEventRoutinePolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.RoadEncounterPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.TravelerEventDialoguePolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.MarketVendorPresencePolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.RoutineCachePolicyChecks
# Descanso usa diretamente a cama atribuída; não calcula waypoint genérico descartável.
echo "[checks] rotina: evitar busca descartada durante descanso"
python3 - <<'PY'
from pathlib import Path
source = Path("src/main/java/io/github/lukvi/verdenworld/event/ResidentRoutineService.java").read_text(encoding="utf-8")
tick_start = source.index("private static void tick(ServerWorld world)")
decision_start = source.index("BlockPos safeTarget;", tick_start)
work_start = source.index("if (activity == DailyRoutine.Activity.WORK)", decision_start)
decision = source[decision_start:work_start]
home_start = decision.index("if (activity == DailyRoutine.Activity.HOME || activity == DailyRoutine.Activity.REST)")
else_start = decision.index("} else {", home_start)
home_branch = decision[home_start:else_start]
public_branch = decision[else_start:]
assert "findNearestBedApproach(world, resident)" in home_branch, "descanso deve usar a cama atribuída"
assert "findWalkablePosition(world, x, z, 4)" not in home_branch, "descanso não deve calcular waypoint descartável"
assert "findWalkablePosition(world, x, z, 4)" in public_branch, "trabalho e convívio ainda precisam resolver waypoint caminhável"
assert "if (safeTarget == null) continue;" in public_branch, "destino público inválido deve ser ignorado"
PY
java -cp "$OUT" io.github.lukvi.verdenworld.core.WalkableTargetResolverChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.GuardAlertPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.PatrolThreatPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.RoutineDestinationResolverChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.WorkshopProductionPolicyChecks
# Toda receita de oficina precisa ter os itens resolvidos pelo serviço físico.
echo "[checks] oficinas: itens de receitas registrados"
python3 - <<'PY'
from pathlib import Path
import re
policy = Path("src/main/java/io/github/lukvi/verdenworld/core/WorkshopProductionPolicy.java").read_text(encoding="utf-8")
service = Path("src/main/java/io/github/lukvi/verdenworld/event/ResidentWorkshopService.java").read_text(encoding="utf-8")
# Etapas em recarga não podem bloquear outra receita pronta do mesmo posto.
loop_start = service.index("for (WorkshopProductionPolicy.Recipe recipe")
loop_end = service.index("Item output = item(recipe.outputItemId());", loop_start)
recipe_selection = service[loop_start:loop_end]
assert "resident.canProduceWorkshopAt(world.getTime(), recipe)" in recipe_selection, "busca da oficina deve ignorar receitas cuja recarga individual ainda não terminou"
item_pattern = r'((?:minecraft|verden_world):[a-z0-9_]+)'
recipe_ids = set(re.findall(r'new Recipe\([^)]*?"' + item_pattern + r'"\s*,\s*\d+\s*,\s*"' + item_pattern + r'"', policy))
mapped_ids = set(re.findall(r'case "' + item_pattern + r'" ->', service))
assert recipe_ids, "nenhuma receita de oficina foi reconhecida pelo verificador"
extra_inputs = set(re.findall(r'new Ingredient\("' + item_pattern, policy))
recipe_inputs = {item for pair in recipe_ids for item in pair} | extra_inputs
assert {"minecraft:bowl", "minecraft:carrot", "minecraft:potato"} <= extra_inputs, "ingredientes adicionais da taverna não foram reconhecidos"
missing = sorted(recipe_inputs - mapped_ids)
assert not missing, f"itens de receitas sem mapeamento no serviço físico: {missing}"
market = Path("src/main/java/io/github/lukvi/verdenworld/core/RegionalMarket.java").read_text(encoding="utf-8")
trade = Path("src/main/java/io/github/lukvi/verdenworld/event/RegionalMarketTradeService.java").read_text(encoding="utf-8")
consignment = Path("src/main/java/io/github/lukvi/verdenworld/event/MarketConsignmentService.java").read_text(encoding="utf-8")
panel = Path("src/main/java/io/github/lukvi/verdenworld/client/VerdenPanelScreen.java").read_text(encoding="utf-8")
outputs = {output for _, output in recipe_ids}
market_ids = set(re.findall(r'new Good\("' + item_pattern, market))
trade_ids = set(re.findall(r'new Good\("' + item_pattern, trade))
consigned_ids = set(re.findall(r'new Product\("' + item_pattern, consignment))
assert outputs <= market_ids, f"saídas de oficina sem cotação regional: {sorted(outputs - market_ids)}"
assert outputs <= trade_ids, f"saídas de oficina sem negociação: {sorted(outputs - trade_ids)}"
assert outputs <= consigned_ids, f"saídas de oficina sem consignação: {sorted(outputs - consigned_ids)}"
assert 'new Product("verden_world:travel_stew", VerdenWorldMod.TRAVEL_STEW)' in consignment, "ensopado preparado não pode ser consignado no mercado"
assert 'new Product("verden_world:tavern_table", VerdenWorldMod.TAVERN_TABLE_ITEM)' in consignment
assert 'new Product("verden_world:tavern_stool", VerdenWorldMod.TAVERN_STOOL_ITEM)' in consignment
assert 'new Good("verden_world:travel_stew", VerdenWorldMod.TRAVEL_STEW)' in trade, "ensopado consignado precisa de cotação e negociação"
assert 'new Good("verden_world:tavern_table", VerdenWorldMod.TAVERN_TABLE_ITEM)' in trade
assert 'new Good("verden_world:tavern_stool", VerdenWorldMod.TAVERN_STOOL_ITEM)' in trade
assert "Depósito: baú/barril «Consignação»" in panel, "painel deve explicar como consignar produtos no mercado"
PY
java -cp "$OUT" io.github.lukvi.verdenworld.core.WorkshopStoragePolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.WorkshopCooldownPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.WorkshopCooldownLedgerChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.WorkshopSearchPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.SettlementClearancePolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.StructurePlacementPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.TravelerDeparturePolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.MarketStockPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.MarketConsignmentPolicyChecks
# A coleta deve ignorar metadados regionais ausentes sem interromper as demais bancas.
echo "[checks] bloco Python 2"
python3 - <<'PY'
from pathlib import Path
policy = Path("src/main/java/io/github/lukvi/verdenworld/core/MarketConsignmentPolicy.java").read_text(encoding="utf-8")
service = Path("src/main/java/io/github/lukvi/verdenworld/event/MarketConsignmentService.java").read_text(encoding="utf-8")
assert "normalizeRegion(String region)" in policy, "normalização de região ausente"
assert "region == null) continue;" in service, "consignação não ignora região inválida"
assert "activeOn(day, region)" in service, "eventos regionais não usam a chave normalizada"
PY
java -cp "$OUT" io.github.lukvi.verdenworld.core.MarketAccessPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.ResidentHomePolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.DimensionCachePolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.CharacterHealthPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.CharacterProgressChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.CharacterAttributePolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.DiceRollPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.AmbientRoutinePlannerChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.RelationshipMilestonePolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.CommunitySupportPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.ResidentAidPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.TavernServicePolicyChecks
# A compra deve ser intencional; carregar Mønters não pode consumir a interação social.
echo "[checks] taverna: pedido explícito sem interceptar conversa"
python3 - <<'PY'
from pathlib import Path
policy = Path("src/main/java/io/github/lukvi/verdenworld/core/TavernServicePolicy.java").read_text(encoding="utf-8")
panel = Path("src/main/java/io/github/lukvi/verdenworld/client/VerdenPanelScreen.java").read_text(encoding="utf-8")
service = Path("src/main/java/io/github/lukvi/verdenworld/event/TavernService.java").read_text(encoding="utf-8")
resident = Path("src/main/java/io/github/lukvi/verdenworld/entity/VerdenResidentEntity.java").read_text(encoding="utf-8")
assert "shouldHandleOrder(String profileId, boolean explicitOrder)" in policy
assert "isTavernHost(profileId) && explicitOrder" in policy
assert "player.isSneaking()" in service, "pedido precisa de gesto explícito"
assert 'Text.translatable("message.verden_world.tavern.meal_unaffordable"' in service
pt = Path("src/main/resources/assets/verden_world/lang/pt_br.json").read_text(encoding="utf-8")
assert '"message.verden_world.tavern.meal_unaffordable": "Lina: O ensopado de viagem custa %s Mønters.' in pt
assert "TavernServicePolicy.TRAVEL_STEW_PRICE" in service
assert "Lina: agache e interaja para pedir ensopado (4 Mønters)." in panel
assert "TavernService.tryServeTravelStew(serverPlayer, this)" in resident
assert "ResidentConversationService.begin(serverPlayer, this)" in resident, "conversa normal deve continuar disponível"
print("Tavern interaction: pedido explícito e conversa preservada.")
PY
java -cp "$OUT" io.github.lukvi.verdenworld.core.ResidentSocialRewardPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.TerrainDiagnosticsChecks src/main/resources/verden_world/maps
java -cp "$OUT" io.github.lukvi.verdenworld.core.StructurePreviewDiagnosticsChecks src/main/resources/verden_world/maps

# Destinos de rotina precisam compartilhar a mesma regra de piso seguro do spawn.
echo "[checks] bloco Python 3"
python3 - <<'PY'
from pathlib import Path
source = Path("src/main/java/io/github/lukvi/verdenworld/event/ResidentRoutineService.java").read_text(encoding="utf-8")
assert source.count("ResidentPopulationService.isSafeResidentGround(world, floor)") == 1, "destinos no nível de camas/oficinas devem preservar o piso seguro"
assert "ResidentPopulationService.findSafeStandPosition(world, x, z)" in source, "destinos ambientais devem usar o resolvedor de piso sem altura de telhado"
assert "world.getBlockState(floor).isSolidBlock(world, floor)" not in source, "validação simplificada de piso reapareceu nas rotinas"
assert "AMBIENT_APPROACH_CACHE" in source and "AMBIENT_CACHE_TTL = 200L" in source, "cache curto de destinos ambientais ausente"
ambient = source.split("private static void tickAmbientResidents", 1)[1].split("private static boolean usesAmbientRoutine", 1)[0]
assert "cachedApproach(AMBIENT_APPROACH_CACHE, resident, world" in ambient, "destino de figurante ainda é recalculado a cada ciclo"
assert "approach.getX() >> 4, approach.getZ() >> 4" in ambient, "cache ambiental deve validar chunk carregado"
assert "() -> findWalkablePosition(world, desiredX, desiredZ, 4)" in ambient, "busca segura de piso deve continuar como fallback do cache"
PY

# A publicação administrativa deve ignorar metadados regionais ausentes.
echo "[checks] bloco Python 4"
python3 - <<'PY'
from pathlib import Path
source = Path("src/main/java/io/github/lukvi/verdenworld/event/WorldEventService.java").read_text(encoding="utf-8")
assert ".anyMatch(candidate -> candidate != null && candidate.equalsIgnoreCase(normalizedRegion))" in source, "publicação de eventos ainda pode falhar com região nula"
PY

# Valida todos os JSONs de recursos e o catálogo de receitas/objetos.
echo "[checks] bloco Python 5"
python3 - <<'PY'
import json
import re
from pathlib import Path

resources = Path("src/main/resources")

def verify_rgba_png(path, expected_size):
    import binascii
    import struct
    import zlib
    data = path.read_bytes()
    assert data[:8] == bytes([137, 80, 78, 71, 13, 10, 26, 10]), f"PNG inválido: {path}"
    offset = 8
    image_data = bytearray()
    dimensions = None
    while offset < len(data):
        length = struct.unpack(">I", data[offset:offset + 4])[0]
        kind = data[offset + 4:offset + 8]
        payload = data[offset + 8:offset + 8 + length]
        crc = struct.unpack(">I", data[offset + 8 + length:offset + 12 + length])[0]
        assert (binascii.crc32(kind + payload) & 0xFFFFFFFF) == crc, f"CRC PNG inválido: {path}"
        if kind == b"IHDR":
            width, height, depth, color_type, compression, filtering, interlace = struct.unpack(">IIBBBBB", payload)
            dimensions = (width, height)
            assert (depth, color_type, compression, filtering, interlace) == (8, 6, 0, 0, 0), f"PNG deve ser RGBA8 sem entrelaçamento: {path}"
        elif kind == b"IDAT":
            image_data.extend(payload)
        elif kind == b"IEND":
            break
        offset += 12 + length
    assert dimensions == expected_size, f"dimensões incorretas em {path}: {dimensions}"
    decoded = zlib.decompress(image_data)
    assert len(decoded) == expected_size[1] * (1 + expected_size[0] * 4), f"dados PNG truncados: {path}"
    assert all(decoded[y * (1 + expected_size[0] * 4)] in (0, 1, 2, 3, 4) for y in range(expected_size[1])), f"filtro PNG inválido: {path}"

json_files = list(resources.rglob("*.json"))
for path in json_files:
    with path.open(encoding="utf-8") as stream:
        json.load(stream)

recipes = resources / "data/verden_world/recipe"
stew_recipes = sorted(recipes.glob("travel_stew*.json"))
assert len(stew_recipes) == 10, f"esperadas 10 variações de ensopado, encontradas {len(stew_recipes)}"
for path in stew_recipes:
    data = json.loads(path.read_text(encoding="utf-8"))
    assert data["result"]["id"] == "verden_world:travel_stew", path
    assert len(data["ingredients"]) >= 4, path

crate_files = [
    resources / "assets/verden_world/blockstates/wooden_crate.json",
    resources / "assets/verden_world/models/block/wooden_crate.json",
    resources / "assets/verden_world/models/item/wooden_crate.json",
    recipes / "wooden_crate.json",
]
assert all(path.is_file() for path in crate_files), "recursos do caixote incompletos"
for recipe_name in ("pressure_cylinder.json", "explosive_dart.json"):
    recipe = json.loads((recipes / recipe_name).read_text(encoding="utf-8"))
    assert recipe["result"]["id"] in ("verden_world:pressure_cylinder", "verden_world:explosive_dart")
for locale in ("pt_br", "en_us"):
    language = json.loads((resources / f"assets/verden_world/lang/{locale}.json").read_text(encoding="utf-8"))
    assert "block.verden_world.wooden_crate" in language, f"tradução ausente: {locale}"
    assert "item.verden_world.pressure_cylinder" in language, f"cilindro sem tradução: {locale}"
    assert "item.verden_world.explosive_dart" in language, f"dardo sem tradução: {locale}"

    # Alertas e mensagens do mercado precisam existir nos dois idiomas.
    assert "message.verden_world.guard_alert" in language, f"alerta de patrulha sem tradução: {locale}"
    assert "message.verden_world.guard_alert_lycanthrope" in language, f"alerta de licantropo sem tradução: {locale}"
    assert "message.verden_world.market_closed" in language, f"mercado fechado sem tradução: {locale}"
    assert "message.verden_world.market_full" in language, f"mercado cheio sem tradução: {locale}"

# O serviço de transações deve usar as chaves localizadas, não mensagens fixas em português.
trade_source = Path("src/main/java/io/github/lukvi/verdenworld/event/RegionalMarketTradeService.java").read_text(encoding="utf-8")
assert 'Text.translatable("message.verden_world.market_closed")' in trade_source
assert 'Text.translatable("message.verden_world.market_full")' in trade_source
assert "DataComponentTypes.CUSTOM_DATA" in trade_source
assert "removeOneForSale" in trade_source
assert "sold.acquisitionPrice()" in trade_source
assert "MarketAccessPolicy.isMarketDimension(dimensionId)" in trade_source, "negociação fora do Overworld não foi bloqueada"
assert "region == null || !MarketAccessPolicy.isWithinStall" in trade_source, "localidade nula não foi protegida"
assert "message.verden_world.market_overworld_only" in trade_source, "mensagem de dimensão do mercado ausente"
market_access_policy = Path("src/main/java/io/github/lukvi/verdenworld/core/MarketAccessPolicy.java").read_text(encoding="utf-8")
assert 'return "minecraft:overworld".equals(dimensionId)' in market_access_policy, "política dimensional do mercado incorreta"


mod = json.loads((resources / "fabric.mod.json").read_text(encoding="utf-8"))
mixins = json.loads((resources / "verden_world.mixins.json").read_text(encoding="utf-8"))
assert "io.github.lukvi.verdenworld.VerdenProgressionMod" in mod["entrypoints"]["main"]
assert "FishingBobberMixin" in mixins["mixins"] and "ItemCraftedMixin" in mixins["mixins"]

# A fórmula de HP do Tomo precisa alcançar o atributo real, ao entrar, renascer e salvar a ficha.
health_service = Path("src/main/java/io/github/lukvi/verdenworld/event/CharacterHealthService.java").read_text(encoding="utf-8")
sheet_service = Path("src/main/java/io/github/lukvi/verdenworld/event/CharacterSheetService.java").read_text(encoding="utf-8")
main_source = Path("src/main/java/io/github/lukvi/verdenworld/VerdenWorldMod.java").read_text(encoding="utf-8")
assert "ServerPlayConnectionEvents.JOIN.register" in health_service, "vida da ficha não é aplicada ao entrar"
assert "ServerPlayerEvents.AFTER_RESPAWN.register" in health_service, "vida da ficha não é reaplicada ao renascer"
assert "calculateHealth(" in health_service and "setBaseValue(targetMaximum)" in health_service, "fórmula canônica não alcança o atributo de vida"
assert "CharacterHealthService.apply(player)" in sheet_service, "salvar ficha não atualiza a vida"
assert "CharacterHealthService.register()" in main_source, "serviço de vida não foi registrado"

# Protege a recuperação da introdução contra regressões de integração.
intro_service = Path("src/main/java/io/github/lukvi/verdenworld/event/IntroductionService.java").read_text(encoding="utf-8")
commands_source = Path("src/main/java/io/github/lukvi/verdenworld/world/VerdenCommands.java").read_text(encoding="utf-8")
assert "resetIntroduction(ServerPlayerEntity player)" in intro_service
assert 'CommandManager.literal("intro")' in commands_source
assert 'CommandManager.literal("reset")' in commands_source
assert "IntroductionCitySceneBuilder.clear(player)" in intro_service
assert "IntroductionSceneBuilder.finish(player)" in intro_service

# Regiões cinematográficas só podem ser reivindicadas quando vazias e só são
# limpas pelo jogador que possui o marcador persistido da própria cena.
intro_state = Path("src/main/java/io/github/lukvi/verdenworld/player/IntroductionProgressState.java").read_text(encoding="utf-8")
city_scene = Path("src/main/java/io/github/lukvi/verdenworld/event/IntroductionCitySceneBuilder.java").read_text(encoding="utf-8")
hall_scene = Path("src/main/java/io/github/lukvi/verdenworld/event/IntroductionSceneBuilder.java").read_text(encoding="utf-8")
assert "city_scene_owned" in intro_state and "hall_scene_owned" in intro_state
assert "citySceneOwners" in intro_state and "hallSceneOwners" in intro_state
assert "ownsCityScene(playerId)" in city_scene and "setCitySceneOwned(playerId, false)" in city_scene
assert "ownsHallScene(playerId)" in hall_scene and "setHallSceneOwned(player.getUuid(), false)" in hall_scene
assert "isRegionEmpty(world, base)" in city_scene and "isHallRegionEmpty(world, base)" in hall_scene
assert "isExistingScene(world, base)" in city_scene and "state.returnPoint(playerId) != null" in city_scene
assert "isExistingHallScene(world, base)" in hall_scene and "state.returnPoint(playerId) != null" in hall_scene
assert "world.getBlockState(pos).isAir()" in city_scene and "world.getBlockEntity(pos) != null" in city_scene
assert "world.getBlockState(pos).isAir()" in hall_scene and "world.getBlockEntity(pos) != null" in hall_scene
assert "if (newlyClaimed) clear(w,b);" in city_scene and "clearDynamicElements(w,b)" in city_scene
assert "if (w.getBlockEntity(pos) != null) return;" in city_scene and "!isSceneBlock(current)" in city_scene
assert "if (world.getBlockEntity(pos) != null) return;" in hall_scene and "current != Blocks.SEA_LANTERN) return;" in hall_scene
assert "w.getBlockEntity(pos) != null" in city_scene and "isSceneBlock(current.getBlock())" in city_scene
assert "world.getBlockEntity(pos) != null) continue;" in hall_scene
assert "current.isOf(Blocks.SMOOTH_QUARTZ)" in hall_scene
city_prepare = city_scene[city_scene.index("static void prepare"):city_scene.index("static void tick")]
hall_prepare = hall_scene[hall_scene.index("static void prepare"):hall_scene.index("static void finish")]
assert city_prepare.index("isRegionEmpty(world, base)") < city_prepare.index("buildStreet(world, base, stage, newlyClaimed, playerId)")
assert "spawnIntroductionCrowd(w, b, owner)" in city_scene, "multidão 3D da abertura não é criada"
street_build = city_scene[city_scene.index("private static void buildStreet"):city_scene.index("private static void clearDynamicElements")]
assert "if (stage <= 1)" in street_build and "spawnIntroductionCrowd(w, b, owner)" in street_build, "multidão deve permanecer nos dois quadros da rua"
offset_start = city_scene.index("INTRO_CROWD_OFFSETS")
offset_end = city_scene.index("};", offset_start)
crowd_slots = re.findall(r"\{\s*-?\d+\s*,\s*-?\d+\s*\}", city_scene[offset_start:offset_end])
assert len(crowd_slots) == 14, f"esperados 14 slots de figurantes, encontrados {len(crowd_slots)}"
dynamic_cleanup = city_scene[city_scene.index("private static void clearDynamicElements"):city_scene.index("private static Box introductionCrowdBounds")]
assert "clearPedestrian(w, b, -10, z)" in dynamic_cleanup and "clearPedestrian(w, b, 10, z)" in dynamic_cleanup, "pedestres provisórios precisam sair antes do quadro do acidente"
assert "clearIntroductionCrowd(player.getServerWorld(), base(player), playerId)" in city_scene, "multidão não é removida ao sair da rua"
assert "INTRO_CROWD_OFFSETS" in city_scene and "isChunkLoaded(worldX >> 4, worldZ >> 4)" in city_scene, "multidão deve usar posições limitadas sem forçar chunks"
assert "assignIntroductionCrowd(owner, feet, slot" in city_scene, "figurantes precisam de dono e slot estável"
resident_crowd = Path("src/main/java/io/github/lukvi/verdenworld/entity/VerdenResidentEntity.java").read_text(encoding="utf-8")
assert "verden_intro_crowd_owner" in resident_crowd, "dono da multidão precisa persistir em NBT"
assert "TrackedData<Boolean> INTRODUCTION_CROWD" in resident_crowd and "TrackedData<Integer> INTRODUCTION_CROWD_SLOT" in resident_crowd, "variações visuais da multidão precisam ser sincronizadas ao cliente"
assert "dataTracker.set(INTRODUCTION_CROWD, true)" in resident_crowd, "figurante precisa publicar seu estado ao cliente"
assert "Math.floorMod(introductionCrowdSlot, 4) != 0" in resident_crowd, "a multidão precisa variar entre passeantes e observadores"
assert "0.30D + Math.floorMod(introductionCrowdSlot, 4) * 0.04D" in resident_crowd, "a velocidade de caminhada deve variar por figurante"
assert "else if (age % 5 == 0)" in resident_crowd and "getNavigation().stop();" in resident_crowd, "movimento dos figurantes deve ser limitado e sem recálculo excessivo"
assert "getBoundingBox().expand(8.0D)" in resident_crowd, "figurantes próximos precisam reconhecer grupos"
assert "swingHand(Hand.MAIN_HAND)" in resident_crowd, "interações sociais precisam de gesto visível"
assert "if (introductionCrowdOwner != null) return ActionResult.PASS;" in resident_crowd, "figurantes da abertura não devem abrir conversas de gameplay"
assert "setInvulnerable(true)" in resident_crowd[resident_crowd.index("assignIntroductionCrowd"):resident_crowd.index("public String getProfileId")], "figurantes da abertura não podem ser mortos durante a cena"
renderer = Path("src/main/java/io/github/lukvi/verdenworld/client/VerdenResidentRenderer.java").read_text(encoding="utf-8")
assert "entity.isIntroductionCrowd()" in renderer, "figurantes precisam de renderização visual própria"
for skin in ("amalia.png", "tomas.png", "ivo.png", "market_vendor.png", "local.png"):
    assert skin in renderer, f"variação visual ausente na multidão: {skin}"
assert hall_prepare.index("isHallRegionEmpty(world, base)") < hall_prepare.index("buildHall(world, base)")

# Fallback seguro: região ocupada encerra a introdução sem mover a câmera
# para um cenário que não foi construído nem tocar em blocos de terceiros.
assert "private static boolean prepareStage(" in intro_service
assert "ownsCurrentScene(state, player, sceneStage)" in intro_service
assert "if (!ownsCurrentScene(state, player, sceneStage)" in intro_service
assert "abortBlockedIntroduction(player, state);" in intro_service
abort = intro_service[intro_service.index("private static void abortBlockedIntroduction"):intro_service.index("private static void sendAuthoritativeProgress")]
assert "IntroductionCameraDirector.clear(player)" in abort
assert "IntroductionSceneBuilder.finish(player)" in abort
assert "state.set(player.getUuid(), 99, -1)" in abort
assert "VerdenIntroductionPayload(99, -1)" in abort
# A aba Pessoa deve refletir a ficha RPG persistida, sem deslocar os campos
# anteriores do protocolo de snapshot do painel.
panel_source = Path("src/main/java/io/github/lukvi/verdenworld/client/VerdenPanelScreen.java").read_text(encoding="utf-8")
assert "data.append(';').append(raceName.replace(';', ' '))" in commands_source
assert "characterRace = field(fields, 24" in panel_source
assert "characterClass = field(fields, 25" in panel_source
assert "characterSubclass = field(fields, 26" in panel_source
assert "characterSkills = field(fields, 27" in panel_source
assert "characterBaseHealth = (int) number(fields, 28" in panel_source
assert "Ficha RPG ainda não criada." in panel_source
assert "Perícias profissionais: nenhuma selecionada." in panel_source

# A limpeza do carro da introdução deve devolver todo o volume temporário ao ar.
city_scene = Path("src/main/java/io/github/lukvi/verdenworld/event/IntroductionCitySceneBuilder.java").read_text(encoding="utf-8")
car_cleanup_start = city_scene.index("private static void clearCar(")
car_cleanup_end = city_scene.index("private static void clear(", car_cleanup_start)
car_cleanup = city_scene[car_cleanup_start:car_cleanup_end]
assert "Blocks.GRAY_CONCRETE" not in car_cleanup, "a limpeza do carro não pode deixar plataformas no asfalto"
assert "for (int y = 1; y <= 3; y++)" in car_cleanup, "a limpeza deve percorrer os três níveis do veículo"
assert "w.getBlockEntity(pos) != null" in car_cleanup, "a limpeza do veículo deve preservar block entities"
assert "Blocks.RED_CONCRETE" in car_cleanup and "Blocks.BLACK_CONCRETE" in car_cleanup, "a limpeza deve reconhecer somente blocos do veículo"
car_cleanup_compact = "".join(car_cleanup.split())
assert "z=carZ-3;z<=carZ+3;z++" in car_cleanup_compact, "a limpeza deve cobrir todo o comprimento do veículo"

# Valida o modelo cinematográfico de Lys como asset cúbico de escala Minecraft.
geo_path = resources / "assets/verden_world/geo/cinematic/lys.geo.json"
anim_path = resources / "assets/verden_world/animations/cinematic/lys.animation.json"
texture_path = resources / "assets/verden_world/textures/cinematic/lys/lys_base.png"
geometry = json.loads(geo_path.read_text(encoding="utf-8"))["minecraft:geometry"][0]
bones = geometry["bones"]
bone_names = {bone["name"] for bone in bones}
root_bones = [bone for bone in bones if bone["name"] == "root"]
assert len(root_bones) == 1, "o rig deve ter exatamente um osso raiz"
assert "parent" not in root_bones[0], "o osso raiz não pode apontar para si mesmo"
assert geometry["description"]["identifier"] == "geometry.verden_world.lys"
assert len(bone_names) >= 8, "rig cinematográfico de Lys incompleto"
assert all(bone.get("parent") in bone_names for bone in bones if bone["name"] != "root"), "osso com parent inexistente"
cube_count = 0
for bone in bones:
    for cube in bone.get("cubes", []):
        cube_count += 1
        assert len(cube["origin"]) == 3 and len(cube["size"]) == 3, f"cubo inválido: {cube.get('name')}"
        assert all(float(axis) > 0 for axis in cube["size"]), f"dimensão não positiva: {cube.get('name')}"
        assert max(float(axis) for axis in cube["size"]) <= 40, f"volume fora da escala Minecraft: {cube.get('name')}"
assert cube_count >= 20, "geometria de Lys perdeu peças essenciais"
animation_data = json.loads(anim_path.read_text(encoding="utf-8"))["animations"]
assert {"animation.lys.idle", "animation.lys.speaking", "animation.lys.welcome",
        "animation.lys.explain", "animation.lys.empathy", "animation.lys.farewell"} <= set(animation_data)
for animation in animation_data.values():
    for bone_name in animation.get("bones", {}):
        assert bone_name in bone_names, f"animação referencia osso inexistente: {bone_name}"
png_header = texture_path.read_bytes()[:24]
assert png_header[:8] == bytes([137, 80, 78, 71, 13, 10, 26, 10]), "textura de Lys não é PNG"
texture_width = int.from_bytes(png_header[16:20], "big")
texture_height = int.from_bytes(png_header[20:24], "big")
assert (texture_width, texture_height) == (128, 128), "atlas de Lys deve permanecer em 128x128"
# Os itens próprios usam um atlas pixel-art dedicado, não ícones vanilla.
item_ids = ["calendar","world_map","travel_compass","road_sign","grimoire","cargo_cart","travel_stew","lycanthropy_antidote","lumina","virtuosa","pressure_cylinder","explosive_dart","healing_potion","military_ration","ferticilios_potion","fairy_dust","black_leather_notebook","curved_dagger","binky_summon","vitality_draining_crown"]
atlas = resources / "assets/verden_world/textures/item/verden_items.png"
assert atlas.is_file(), "atlas de ícones próprios ausente"
header = atlas.read_bytes()[:24]
assert header[:8] == bytes([137, 80, 78, 71, 13, 10, 26, 10]), "atlas de itens não é PNG"
assert (int.from_bytes(header[16:20], "big"), int.from_bytes(header[20:24], "big")) == (224, 96), "atlas de itens fora da dimensão 224x96"
# Calendário e ensopado usam ícones individuais próprios, sem depender do atlas legado.
for name in ("calendar", "travel_stew"):
    texture_path = resources / f"assets/verden_world/textures/item/{name}.png"
    model_path = resources / f"assets/verden_world/models/item/{name}.json"
    assert texture_path.is_file(), f"ícone pixel-art próprio ausente: {name}"
    data = texture_path.read_bytes()
    assert data.startswith(bytes.fromhex("89504e470d0a1a0a")), f"{name} não é PNG"
    assert (int.from_bytes(data[16:20], "big"), int.from_bytes(data[20:24], "big")) == (16, 16), f"{name} precisa ser 16x16"
    model = json.loads(model_path.read_text(encoding="utf-8"))
    assert model["textures"]["layer0"] == f"verden_world:item/{name}"
    assert model["textures"]["particle"] == f"verden_world:item/{name}"
    for face in ("north", "south"):
        assert model["elements"][0]["faces"][face]["uv"] == [0, 0, 16, 16]
# O caixote do mod precisa de uma textura própria; não pode herdar o barril vanilla.
crate_texture = resources / "assets/verden_world/textures/block/wooden_crate.png"
crate_model_path = resources / "assets/verden_world/models/block/wooden_crate.json"
assert crate_texture.is_file(), "textura pixel-art própria do caixote ausente"
verify_rgba_png(crate_texture, (16, 16))
crate_header = crate_texture.read_bytes()[:24]
assert crate_header[:8] == bytes([137, 80, 78, 71, 13, 10, 26, 10]), "textura do caixote não é PNG"
assert (int.from_bytes(crate_header[16:20], "big"), int.from_bytes(crate_header[20:24], "big")) == (16, 16), "textura do caixote deve ser 16x16"
crate_model = json.loads(crate_model_path.read_text(encoding="utf-8"))
assert crate_model["textures"]["all"] == "verden_world:block/wooden_crate", "caixote ainda usa textura externa"
assert crate_model["textures"]["particle"] == "verden_world:block/wooden_crate", "partícula do caixote não usa textura própria"

# Blocos próprios mantêm texturas pixel-art do mod, sem aparência vanilla.
block_assets = resources / "assets/verden_world"
custom_block_textures = {
    "amber_crystal": "textures/block/amber_crystal.png",
    "fairy_lamp": "textures/block/fairy_lamp.png",
    "notice_board_wood": "textures/block/notice_board_wood.png",
    "notice_board_paper": "textures/block/notice_board_paper.png",
}
for texture_name, relative_path in custom_block_textures.items():
    texture_path = block_assets / relative_path
    assert texture_path.is_file(), f"textura própria ausente: {relative_path}"
    verify_rgba_png(texture_path, (16, 16))

amber_model = json.loads((block_assets / "models/block/amber_crystal.json").read_text(encoding="utf-8"))
assert amber_model["textures"]["all"] == "verden_world:block/amber_crystal"
assert amber_model["textures"]["particle"] == "verden_world:block/amber_crystal"

for model_name in ("fairy_lamp", "fairy_lamp_hanging"):
    model = json.loads((block_assets / f"models/block/{model_name}.json").read_text(encoding="utf-8"))
    assert model["textures"]["lantern"] == "verden_world:block/fairy_lamp", f"{model_name} ainda usa textura vanilla"
    assert model["textures"]["particle"] == "verden_world:block/fairy_lamp", f"{model_name} tem partícula vanilla"

notice_model = json.loads((block_assets / "models/block/notice_board.json").read_text(encoding="utf-8"))
assert notice_model["textures"]["wood"] == "verden_world:block/notice_board_wood"
assert notice_model["textures"]["frame"] == "verden_world:block/notice_board_wood"
assert notice_model["textures"]["panel"] == "verden_world:block/notice_board_paper"
assert notice_model["textures"]["particle"] == "verden_world:block/notice_board_wood"
crate_item = json.loads((resources / "assets/verden_world/models/item/wooden_crate.json").read_text(encoding="utf-8"))
assert crate_item["parent"] == "verden_world:block/wooden_crate", "item do caixote não reutiliza o modelo próprio"
# Todos os perfis de residentes usam texturas próprias RGBA 64x64, incluindo o fallback local.
resident_skins = ["amalia", "tomas", "ivo", "local"]
for skin_name in resident_skins:
    skin = resources / f"assets/verden_world/textures/entity/residents/{skin_name}.png"
    assert skin.is_file(), f"skin de residente ausente: {skin_name}"
    verify_rgba_png(skin, (64, 64))
profile_source = Path("src/main/java/io/github/lukvi/verdenworld/entity/ResidentProfile.java").read_text(encoding="utf-8")
for skin_name in resident_skins:
    assert f"textures/entity/residents/{skin_name}.png" in profile_source, f"perfil não aponta para a skin {skin_name}"
assert "textures/entity/residents/market_vendor_procedural" in profile_source, "perfil do comerciante não aponta para a textura procedural dedicada"
renderer_source = Path("src/main/java/io/github/lukvi/verdenworld/client/VerdenResidentRenderer.java").read_text(encoding="utf-8")
assert "entity.getResidentProfile().skin()" in renderer_source, "renderer não utiliza a skin do perfil"
assert "DefaultSkinHelper" not in renderer_source and "PlayerEntityModel" not in renderer_source, "residentes ainda dependem de aparência vanilla"
resident_model_source = Path("src/main/java/io/github/lukvi/verdenworld/client/VerdenResidentModel.java").read_text(encoding="utf-8")
assert "extends EntityModel<VerdenResidentEntity>" in resident_model_source and "ModelPartBuilder" in resident_model_source, "modelo cúbico próprio de residentes ausente"

# O endereço residencial de cada morador precisa permanecer vinculado à dimensão onde foi descoberto.
resident_entity_source = Path("src/main/java/io/github/lukvi/verdenworld/entity/VerdenResidentEntity.java").read_text(encoding="utf-8")
assert 'nbt.putString("verden_home_dimension", homeAnchorDimension)' in resident_entity_source, "dimensão do endereço residencial não é persistida"
assert 'nbt.contains("verden_home_dimension")' in resident_entity_source, "leitura da dimensão residencial ausente"
assert "getHomeAnchor();" in resident_entity_source, "validação dimensional do endereço residencial ausente"
assert "homeAnchorDimension = getWorld().getRegistryKey().getValue().toString()" in resident_entity_source, "novo endereço não registra sua dimensão"

# A descoberta residencial não deve varrer repetidamente milhares de blocos/chunks vazios.
home_policy_source = Path("src/main/java/io/github/lukvi/verdenworld/core/ResidentHomePolicy.java").read_text(encoding="utf-8")
home_assignment_source = Path("src/main/java/io/github/lukvi/verdenworld/event/ResidentHomeAssignmentService.java").read_text(encoding="utf-8")
assert "HOME_DISCOVERY_RETRY_TICKS = 600L" in home_policy_source
assert "nextDiscoveryRetry" in home_policy_source and "isDiscoveryCoolingDown" in home_policy_source
assert "MAX_DISCOVERY_RETRIES = 2048" in home_assignment_source
assert "if (current == null)" in home_assignment_source
assert home_assignment_source.index("isDiscoveryCoolingDown(now, retryAfter)") < home_assignment_source.index("world.getEntitiesByType")
home_assignment_flow = home_assignment_source.split("private static List<VerdenResidentEntity> nearbyResidents", 1)[0]
assert "world.getEntitiesByType" not in home_assignment_flow, "consultas espaciais devem ficar isoladas no helper lazy"
assert "residents = nearbyResidents(world, resident, locality)" in home_assignment_flow, "busca de moradores deve ser sob demanda"
assert "Set<BlockPos> homes = new HashSet<>()" in home_assignment_source
assert home_assignment_source.index("isChunkLoaded(candidateX >> 4, candidateZ >> 4)") < home_assignment_source.index("world.getBlockState(candidate)")
assert "deferDiscovery(resident.getUuid(), now)" in home_assignment_source

# Oficinas respeitam limites por inventário e validação de cada slot.
workshop_source = Path("src/main/java/io/github/lukvi/verdenworld/event/ResidentWorkshopService.java").read_text(encoding="utf-8")
assert "inventory.getMaxCountPerStack()" in workshop_source, "limite por pilha do inventário ignorado"
assert workshop_source.count("inventory.isValid(slot, probe)") >= 2, "validação de slots não cobre entrada e saída"
assert "Math.min(item.getMaxCount(), inventoryLimit)" in workshop_source, "capacidade de saída não respeita o limite do item"
assert 'case "minecraft:carrot" -> Items.CARROT;' in workshop_source
assert 'case "minecraft:bowl" -> Items.BOWL;' in workshop_source
assert 'case "minecraft:cooked_beef" -> Items.COOKED_BEEF;' in workshop_source
assert 'case "minecraft:stick" -> Items.STICK;' in workshop_source
assert 'case "verden_world:tavern_table" -> VerdenWorldMod.TAVERN_TABLE_ITEM;' in workshop_source
assert 'case "verden_world:tavern_stool" -> VerdenWorldMod.TAVERN_STOOL_ITEM;' in workshop_source
assert 'case "verden_world:travel_stew" -> VerdenWorldMod.TRAVEL_STEW;' in workshop_source
assert "recipe.inputs()" in workshop_source
assert "WorkshopStoragePolicy.canProduce(availableInputs" in workshop_source


# O licantropo usa geometria e textura próprias, não o lobo vanilla como aparência final.
lycan_skin = resources / "assets/verden_world/textures/entity/lycanthrope.png"
assert lycan_skin.is_file(), "textura pixel-art do licantropo ausente"
verify_rgba_png(lycan_skin, (128, 128))
lycan_model_source = Path("src/main/java/io/github/lukvi/verdenworld/client/VerdenLycanthropeModel.java").read_text(encoding="utf-8")
lycan_renderer_source = Path("src/main/java/io/github/lukvi/verdenworld/client/VerdenLycanthropeRenderer.java").read_text(encoding="utf-8")
assert "extends EntityModel<VerdenLycanthropeEntity>" in lycan_model_source and "ModelPartBuilder" in lycan_model_source, "modelo cúbico próprio do licantropo ausente"
assert "VerdenLycanthropeModel" in lycan_renderer_source and "WolfEntityModel" not in lycan_renderer_source, "renderer ainda usa modelo de lobo vanilla"
assert "textures/entity/lycanthrope.png" in lycan_renderer_source and "Identifier.ofVanilla" not in lycan_renderer_source, "renderer não usa a textura própria do licantropo"

client_source = Path("src/main/java/io/github/lukvi/verdenworld/client/VerdenWorldClient.java").read_text(encoding="utf-8")
assert "EntityModelLayerRegistry.registerModelLayer(VerdenResidentModel.LAYER" in client_source, "camada do modelo próprio de residentes não foi registrada"
assert "EntityModelLayerRegistry.registerModelLayer(VerdenLycanthropeModel.LAYER" in client_source, "camada do modelo próprio do licantropo não foi registrada"
for item_id in item_ids:
    model = json.loads((resources / f"assets/verden_world/models/item/{item_id}.json").read_text(encoding="utf-8"))
    if item_id == "cargo_cart" and "layer0" not in model.get("textures", {}):
        continue  # modelo montado com as texturas de caixote e metal do próprio mod
    if "layer0" not in model.get("textures", {}):
        # Modelo 3D próprio: várias peças, todas com a textura do próprio item.
        own = f"verden_world:item/3d/{item_id}"
        assert set(model["textures"].values()) == {own}, f"modelo 3D com textura alheia: {item_id}"
        assert (resources / f"assets/verden_world/textures/item/3d/{item_id}.png").is_file(), f"textura 3D ausente: {item_id}"
        assert len(model["elements"]) > 1, f"modelo 3D sem volume: {item_id}"
        continue
    expected_texture = f"verden_world:item/{item_id}" if item_id in {"calendar", "travel_stew"} else "verden_world:item/verden_items"
    assert model["textures"]["layer0"] == expected_texture, f"ícone próprio ausente ou inesperado: {item_id}"
    assert len(model["elements"]) == 1, f"modelo de ícone inválido: {item_id}"
print(f"ResourceChecks: {len(json_files)} JSONs válidos; 10 receitas; rig de Lys ({len(bone_names)} ossos/{cube_count} cubos), animações e textura conferidos; caixote, traduções e mixins OK.")
PY

# A introdução sempre libera o cenário e Lys, mesmo sem ponto de retorno persistido.
echo "[checks] bloco Python 6"
python3 - <<'PY'
from pathlib import Path
source = Path("src/main/java/io/github/lukvi/verdenworld/event/IntroductionSceneBuilder.java").read_text(encoding="utf-8")
finish = source.split("static void finish(ServerPlayerEntity player)", 1)[1].split("private static void act", 1)[0]
assert "if (point == null) return;" not in finish, "limpeza da introdução ainda depende do ponto de retorno"
assert finish.index("getEntitiesByClass") < finish.index("if (point != null)"), "Lys deve ser removida antes do teleporte opcional"
assert finish.index("clearHall(world, base)") < finish.index("if (point != null)"), "salão deve ser limpo antes do teleporte opcional"
PY

# A Aura precisa atualizar jogadores em qualquer dimensão usando um único relógio.
echo "[checks] bloco Python 7"
python3 - <<'PY'
from pathlib import Path
source = Path("src/main/java/io/github/lukvi/verdenworld/event/AbilityService.java").read_text(encoding="utf-8")
assert "ServerTickEvents.END_SERVER_TICK.register" in source, "Aura ainda depende do tick de uma dimensão"
assert "server.getPlayerManager().getPlayerList()" in source, "Aura não percorre todos os jogadores conectados"
assert "ServerWorld overworld = server.getOverworld();" in source, "relógio global do Overworld não definido"
assert "ServerTickEvents.END_WORLD_TICK.register" not in source, "tick por dimensão antigo ainda registrado"
PY

# Dano de habilidades usa os dados descritos no catálogo canônico, sem valores fixos substitutos.
echo "[checks] bloco Python 8"
python3 - <<'PY'
from pathlib import Path
source = Path("src/main/java/io/github/lukvi/verdenworld/event/AbilityService.java").read_text(encoding="utf-8")
assert "DiceRollPolicy.parseFirst(ability.description())" in source, "rolagem não lê a descrição canônica"
assert "player.getRandom().nextInt(sides) + 1" in source, "rolagem não usa o gerador do jogador"
assert "target.damage(player.getDamageSources().magic(), 6.0F)" not in source, "dano fixo do raio ainda substitui o dado"
assert "target.damage(player.getDamageSources().magic(), 8.0F)" not in source, "dano fixo da bola de fogo ainda substitui o dado"
assert "target.setOnFireFor(" not in source, "bola de fogo adiciona duração de queimadura não documentada"
assert 'Text.translatable("message.verden_world.ability.damage_roll", notation, result)' in source, "resultado da rolagem não é apresentado ao jogador com localização"
assert source.count("if (!CombatReactionService.strike(player, target, ability.effect(), damage)) return false;") == 4, "acerto recusado ainda pode consumir Aura"
combat = Path("src/main/java/io/github/lukvi/verdenworld/event/CombatReactionService.java").read_text(encoding="utf-8")
assert "if (!entity.damage(player.getDamageSources().magic(), damage * magic.multiplier() * weakness)) return false;" in combat, "acerto recusado ainda pode consumir Aura"
PY

# Cooldowns de habilidades compartilham o relógio persistente do Overworld.
echo "[checks] bloco Python 9"
python3 - <<'PY'
from pathlib import Path
source = Path("src/main/java/io/github/lukvi/verdenworld/event/AbilityService.java").read_text(encoding="utf-8")
assert "player.getServerWorld().getServer().getOverworld().getTime()" in source, "cooldown não usa relógio global persistente"
assert "long now = player.getWorld().getTime();" not in source, "cooldown ainda depende do relógio local da dimensão"
PY

# Cura só é aplicada a aliado ferido e não consome Aura se o alvo for inválido.
java -cp "$OUT" io.github.lukvi.verdenworld.core.AbilityEffectPolicyChecks
python3 - "$OUT/abilities.tsv" <<'PY'
import json, sys
canon = json.load(open("src/main/resources/data/verden_world/rpg/canon.json", encoding="utf-8"))
with open(sys.argv[1], "w", encoding="utf-8") as out:
    for class_name, klass in canon["classes"].items():
        for sub_name, sub in klass["subs"].items():
            for raw in sub["hab"]:
                name, _, text = raw.partition("|")
                out.write("\t".join((class_name, sub_name, name, " ".join(text.split()))) + "\n")
PY
java -cp "$OUT" io.github.lukvi.verdenworld.core.AbilityAdaptationPolicyChecks "$OUT/abilities.tsv"
java -cp "$OUT" io.github.lukvi.verdenworld.core.AbilityOwnershipPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.AbilityRuleProfileChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.CombatShieldPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.DailyAbilityUsePolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.AbilityLoadoutPolicyChecks
# A interface do Grimório não deve duplicar custos ou regras do servidor.
echo "[checks] grimório: regras de aprendizado autoritativas no servidor"
python3 - <<'PY'
from pathlib import Path
screen = Path("src/main/java/io/github/lukvi/verdenworld/client/GrimoireScreen.java").read_text(encoding="utf-8")
panel = Path("src/main/java/io/github/lukvi/verdenworld/client/VerdenPanelScreen.java").read_text(encoding="utf-8")
service = Path("src/main/java/io/github/lukvi/verdenworld/event/AbilityService.java").read_text(encoding="utf-8")
assert 'submitSelectedAbility("equip", target)' in screen, "o Grimório deve equipar nos quatro espaços"
assert 'new VerdenAbilityPayload("path"' in screen, "o Grimório deve permitir escolher classe e subclasse"
assert "esmeraldas" not in screen, "a interface não pode exibir moeda diferente da cobrada pelo servidor"
assert "learnPrice" not in screen, "preços duplicados na tela podem divergir das regras do servidor"
assert 'case "learn" -> learn(player, state, payload.abilityId())' in service
assert "AbilityOwnershipPolicy.canLearn(ability.origin())" in service, "habilidades inatas não podem ser compradas no grimório"
assert "matchesCharacterPath(state, player.getUuid(), ability)" in service, "habilidades inatas exigem ficha compatível"
assert "learnGrimoireAbility" in service and "knowsGrimoireAbility" in service, "posse do grimório deve ter API própria"
assert "AbilityRuleProfile.parse(description)" in screen, "o Tomo deve resumir somente limites explícitos"
assert "ruleSummary(ability.description())" in screen, "a interface deve exibir os dados extraídos do texto canônico"
combat = Path("src/main/java/io/github/lukvi/verdenworld/event/CombatDefenseService.java").read_text(encoding="utf-8")
assert "ServerLivingEntityEvents.ALLOW_DAMAGE" in combat, "barreiras devem ser validadas no servidor antes do dano"
assert "consumeCombatShieldHit" in combat, "ataques devem consumir cargas da barreira"
assert 'case "hit_shield" ->' in service, "habilidades defensivas precisam ativar a barreira por golpes"
assert 'case "timed_invulnerability" ->' in service, "invulnerabilidade temporária deve ter execução própria"
assert "canUseDailyAbility" in service and "recordDailyAbilityUse" in service, "usos diários explícitos devem ser persistidos"
assert "VerdenCalendar.atWorldTicks(now).dayOfWorld()" in service, "usos diários devem respeitar o dia de Verden"
assert "isAbilityInvulnerable" in combat, "invulnerabilidade deve cancelar qualquer dano antes da barreira por golpes"
progress = Path("src/main/java/io/github/lukvi/verdenworld/player/PlayerProgressState.java").read_text(encoding="utf-8")
assert 'put("ability_daily_uses"' in progress and 'getCompound("ability_daily_uses")' in progress, "usos diários precisam sobreviver ao save/load"
assert 'put("ability_invulnerability"' in progress and 'getCompound("ability_invulnerability")' in progress, "invulnerabilidade precisa sobreviver ao save/load"
assert 'put("combat_shields"' in progress and 'getCompound("combat_shields")' in progress, "barreiras por golpes precisam sobreviver ao save/load"
assert "ButtonWidget.builder" in screen, "botões nativos mantêm desenho e área clicável juntos"
assert "private static final int PANEL_H = 232;" in screen, "o painel deve caber em telas pequenas"
assert 'countMonters(player) < price' in service, "o servidor deve continuar validando o saldo real"
PY

# O painel RPG deve abrir o Grimório interativo sem duplicar a lógica de habilidades.
echo "[checks] painel RPG: acesso ao grimório"
python3 - <<'PY'
from pathlib import Path
panel = Path("src/main/java/io/github/lukvi/verdenworld/client/VerdenPanelScreen.java").read_text(encoding="utf-8")
assert 'Text.translatable("screen.verden_world.grimoire.open")' in panel, "a aba RPG deve oferecer acesso localizado ao Grimório"
assert "new GrimoireScreen()" in panel, "o atalho deve abrir a tela funcional do Grimório"
PY

# A progressão de amizade precisa anunciar marcos tanto em conversa quanto em ajuda.
echo "[checks] convivência: anúncio de marcos em todos os caminhos"
python3 - <<'PY'
from pathlib import Path

conversation = Path("src/main/java/io/github/lukvi/verdenworld/event/ResidentConversationService.java").read_text(encoding="utf-8")
aid = Path("src/main/java/io/github/lukvi/verdenworld/event/ResidentAidService.java").read_text(encoding="utf-8")

assert "static PlayerProgressState.VillagerBond recordInteraction(" in conversation, \
    "o registro comum deve devolver o vínculo anterior para detectar o marco"
assert "static void announceMilestone(" in conversation, \
    "a notificação de marcos deve ter um único ponto de implementação"
assert "announceMilestone(player, resident, previousBond);" in conversation, \
    "conversas devem anunciar marcos de afinidade"
assert "announceMilestone(player, resident, previousBond);" in aid, \
    "ajudar residentes deve anunciar marcos de afinidade"
greeting = conversation.index('player.sendMessage(Text.translatable(greetingKey, profile.displayName()), false);')
conversation_notice = conversation.index("announceMilestone(player, resident, previousBond);", greeting)
assert greeting < conversation_notice, \
    "o marco deve ser anunciado depois da saudação"
thanks = aid.index('.formatted(Formatting.GREEN), false);')
aid_notice = aid.index("announceMilestone(player, resident, previousBond);")
assert thanks < aid_notice, \
    "o agradecimento pela ajuda deve preceder o anúncio do marco"
PY

java -cp "$OUT" io.github.lukvi.verdenworld.core.VerdenCalendarChecks
java -cp "$OUT:src/main/resources" io.github.lukvi.verdenworld.core.SettlementDialogueChecks
java -cp "$OUT:src/main/resources" io.github.lukvi.verdenworld.core.PopulationPolicyChecks
java -cp "$OUT:src/main/resources" io.github.lukvi.verdenworld.core.CharacterLookChecks
java -cp "$OUT:src/main/resources" io.github.lukvi.verdenworld.core.BlockadePolicyChecks
java -cp "$OUT:src/main/resources" io.github.lukvi.verdenworld.core.QuestPolicyChecks
java -cp "$OUT:src/main/resources" io.github.lukvi.verdenworld.core.FamePolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.CompanionPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.NpcSheetChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.NpcCombatPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.PartyPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.BondPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.SocialPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.ShopPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.ShopCatalogChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.TavernNightChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.TavernLifeChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.GossipPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.HouseholdChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.PlacementPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.CrimePolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.PrisonPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.GatePolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.StreetSceneChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.FolkTalkChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.PlayerLinesChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.EventPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.core.RivalPolicyChecks
java -cp "$OUT" io.github.lukvi.verdenworld.world.RealEstateChecks src/main/resources/verden_world/maps
java -cp "$OUT:src/main/resources" io.github.lukvi.verdenworld.world.SealedHomeChecks
echo "[checks] bloco Python 10"
python3 - <<'PY'
from pathlib import Path
source = Path("src/main/java/io/github/lukvi/verdenworld/event/AbilityService.java").read_text(encoding="utf-8")
healing = source.split('case "healing_ally" -> {', 1)[1].split('default -> {', 1)[0]
assert "AbilityEffectPolicy" in healing and "canApplyAllyHealing" in healing, "cura não valida vínculo e vida do aliado"
assert "player.isTeammate(target)" in healing, "cura não valida equipe"
assert "target.heal(2.0F)" in healing, "cura não respeita os 2 HP descritos no Tomo"
assert 'Text.translatable("message.verden_world.ability.ally_heal_target")' in healing, "feedback localizado de alvo inválido ausente"
assert "canSelectCombatTarget(living instanceof Monster" in source, "ataques não restringem alvos a criaturas hostis ou jogadores adversários"
assert "canSelectTarget(player.isTeammate(living), true)" in source, "cura não restringe a seleção a aliados"
assert "findTarget(player, 18.0, false)" in source, "ataques não solicitam alvos hostis"
assert "findTarget(player, 8.0, true)" in source, "cura não solicita alvos aliados"
assert "AbilityEffectPolicy.isObstructed" in source, "seleção de alvos não verifica obstáculos na linha real de visão"
assert "RaycastContext.ShapeType.OUTLINE" in source, "linha de visão não considera colisões dos blocos"
PY

# Dados de progresso salvos no Overworld usam um relógio único em todas as dimensões.
echo "[checks] bloco Python 11"
python3 - <<'PY'
from pathlib import Path
state = Path("src/main/java/io/github/lukvi/verdenworld/player/PlayerProgressState.java").read_text(encoding="utf-8")
assert "world.getServer().getOverworld().getTime()" in state, "relógio persistente do Overworld ausente"
for path in (
    "src/main/java/io/github/lukvi/verdenworld/event/PlayerSkillEvents.java",
    "src/main/java/io/github/lukvi/verdenworld/event/ResidentConversationService.java",
    "src/main/java/io/github/lukvi/verdenworld/event/ResidentAidService.java",
    "src/main/java/io/github/lukvi/verdenworld/event/CommunityRequestService.java",
):
    source = Path(path).read_text(encoding="utf-8")
    assert "PlayerProgressState.persistentWorldTime(" in source, f"{path} não usa o relógio persistente"
    assert ".getTime()" not in source, f"{path} ainda usa relógio local da dimensão"

panel_source = Path("src/main/java/io/github/lukvi/verdenworld/world/VerdenCommands.java").read_text(encoding="utf-8")
assert "PlayerProgressState.persistentWorldTime(player.getServerWorld())" in panel_source, "painel não usa a data global persistente"
assert "getServer().getOverworld()" in panel_source and "overworld.getTimeOfDay()" in panel_source, "relógio do painel não usa o Overworld"
assert "VerdenCalendar.atWorldTicks(player.getServerWorld().getTime())" not in panel_source, "painel ainda lê a data da dimensão local"

world_events = Path("src/main/java/io/github/lukvi/verdenworld/event/WorldEventService.java").read_text(encoding="utf-8")
assert "PlayerProgressState.persistentWorldTime(world)" in world_events, "publicação de eventos não usa o calendário persistente"
assert "long worldTick = PlayerProgressState.persistentWorldTime(world);" in world_events, "eventos automáticos não usam o relógio global do Overworld"

# Eventos automáticos são processados uma única vez pelo servidor usando o relógio do Overworld.
assert "ServerTickEvents.END_SERVER_TICK.register(WorldEventService::tickAutomaticEvents)" in world_events, "eventos automáticos ainda são executados por dimensão"
assert "private static void tickAutomaticEvents(MinecraftServer server)" in world_events, "processamento global dos eventos ausente"
assert "PlayerProgressState.persistentWorldTime(world)" in world_events, "eventos automáticos não usam o relógio persistente"
assert "ServerTickEvents.END_WORLD_TICK.register" not in world_events, "registro por dimensão pode duplicar eventos globais"
PY

# Rotinas de residentes usam o mesmo calendário persistente do painel, em todas as dimensões.
echo "[checks] relógio global das rotinas de residentes"
python3 - <<'PY'
from pathlib import Path
source = Path("src/main/java/io/github/lukvi/verdenworld/event/ResidentRoutineService.java").read_text(encoding="utf-8")
tick = source.split("private static void tick(ServerWorld world)", 1)[1].split("private static void tickAmbientResidents", 1)[0]
assert "long persistentTime = PlayerProgressState.persistentWorldTime(world);" in tick, "agenda não usa o relógio persistente"
assert "if (persistentTime % 100L != 0L) return;" in tick, "frequência da agenda não usa o relógio global"
assert "ServerWorld overworld = world.getServer().getOverworld();" in tick, "Overworld não foi selecionado como referência do dia"
assert "DailyRoutine.minuteOfDay(overworld.getTimeOfDay())" in tick, "hora da agenda diverge do relógio do painel"
assert "VerdenCalendar.atWorldTicks(persistentTime).dayOfWorld()" in tick, "dia da agenda diverge do calendário persistente"
assert "DailyRoutine.minuteOfDay(world.getTimeOfDay())" not in tick and "VerdenCalendar.atWorldTicks(world.getTime())" not in tick, "agenda ainda usa relógio local da dimensão"
patrol = source.split("private static void tickNagdaarPatrols", 1)[1].split("private static BlockPos findNearestBedApproach", 1)[0]
assert "PlayerProgressState.persistentWorldTime(world)" in patrol, "patrulha não usa relógio global"
assert "long now = world.getTime();" not in patrol, "cooldown da patrulha ainda usa relógio local"
PY

# Rotinas descartam aproximações em cache quando a cama/oficina de origem foi removida.
echo "[checks] bloco Python 12"
python3 - <<'PY'
from pathlib import Path
source = Path("src/main/java/io/github/lukvi/verdenworld/event/ResidentRoutineService.java").read_text(encoding="utf-8")
cache = source.split("private static BlockPos cachedApproach", 1)[1].split("private static DailyRoutine.Segment", 1)[0]
assert "Predicate<BlockPos> sourceStillValid" in cache, "cache de rotina não recebe validador da estrutura de origem"
assert "if (!sourceStillValid.test(cached.position()))" in cache, "cache positivo não invalida estruturas removidas"
bed = source.split("private static BlockPos findNearestBedApproach", 1)[1].split("private static BlockPos scanNearestBedApproach", 1)[0]
assert "approach -> hasAdjacentBed(world, approach)" in bed, "cache de cama não valida a cama original"
work = source.split("private static BlockPos findNearestWorkstationApproach", 1)[1].split("private static BlockPos scanNearestWorkstationApproach", 1)[0]
assert "candidate -> hasAdjacentWorkstation(world, profile, candidate)" in work, "cache de oficina não valida a estação original"
assert "claimWorkstationApproach(world, resident, profile, candidate)" in work, "cache de oficina não reivindica a estação"
for method in ("hasAdjacentBed", "findAdjacentWorkstation"):
    body = source.split("private static " + ("boolean " if method == "hasAdjacentBed" else "BlockPos ") + method, 1)[1].split("\n    }", 1)[0]
    assert "isChunkLoaded" in body, f"{method} não protege a busca de chunks descarregados"
PY

# Rotinas de compra nunca consultam blocos de chunks descarregados.
echo "[checks] bloco Python 13"
python3 - <<'PY'
from pathlib import Path
source = Path("src/main/java/io/github/lukvi/verdenworld/entity/VerdenResidentEntity.java").read_text(encoding="utf-8")
storage = source.split("private BlockPos findNearbyRoutineStorage()", 1)[1].split("private static boolean isRoutineStorage", 1)[0]
assert "isRoutineStorageChunkLoaded(routineStorageCache)" in storage, "cache de armazenamento não valida chunk carregado"
assert storage.index("isRoutineStorageChunkLoaded(routineStorageCache)") < storage.index("isRoutineStorage(getWorld().getBlockState(routineStorageCache))"), "cache consulta bloco antes de validar chunk"
assert "if (!isRoutineStorageChunkLoaded(candidate)) continue;" in storage, "busca de armazenamento não ignora chunks descarregados"
assert storage.index("if (!isRoutineStorageChunkLoaded(candidate)) continue;") < storage.index("isRoutineStorage(getWorld().getBlockState(candidate))"), "busca consulta bloco antes de validar chunk"
helper = source.split("private boolean isRoutineStorageChunkLoaded", 1)[1].split("private static boolean isRoutineStorage", 1)[0]
assert "instanceof ServerWorld" in helper and "getChunkManager().isChunkLoaded" in helper, "validação não usa o estado real dos chunks do servidor"
PY

# Entregas comunitárias consomem apenas após validar e confirmar o pedido.
echo "[checks] bloco Python 14"
python3 - <<'PY'
from pathlib import Path
source = Path("src/main/java/io/github/lukvi/verdenworld/event/CommunityRequestService.java").read_text(encoding="utf-8")
start = source.index("List<ItemStack> inventoryBefore")
end = source.index("Location supportedRegion", start)
transaction = source[start:end]
assert "inventoryBefore.add(player.getInventory().getStack(slot).copy())" in transaction, "entrega não captura cópia dos slots"
assert "if (remaining != 0) {" in transaction, "entrega parcial não é interrompida"
assert transaction.count("restoreInventory(player, inventoryBefore);") == 2, "ambos os caminhos de falha devem restaurar os itens"
assert transaction.index("if (remaining != 0)") < transaction.index("saved.completeRequest"), "entrega parcial pode ser confirmada"
assert transaction.index("if (!saved.completeRequest") < transaction.index("player.getInventory().markDirty();"), "confirmação deve preceder a sincronização final"
restore_start = source.index("private static void restoreInventory")
restore_end = source.index("/**", restore_start)
restore = source[restore_start:restore_end]
assert "setStack(slot, snapshot.get(slot).copy())" in restore, "rollback não restaura cada slot"
assert "player.getInventory().markDirty();" in restore, "rollback não sincroniza o inventário"
PY

# Consignação credita apenas itens realmente removidos e devolve excedentes não aceitos.
echo "[checks] bloco Python 15"
python3 - <<'PY'
from pathlib import Path
source = Path("src/main/java/io/github/lukvi/verdenworld/event/MarketConsignmentService.java").read_text(encoding="utf-8")
tick = source.split("private static void tick", 1)[1].split("private static List<StorageAt> findStorages", 1)[0]
assert "int removed = remove(storage.inventory(), product.item(), transfer);" in tick, "consignação não mede remoção efetiva"
assert "state.adjustMarketStock(" in tick and "quote.stock(), removed" in tick, "estoque não é creditado pela quantidade removida"
assert "int credited = updatedStock - current;" in tick, "crédito efetivo do estoque não é conferido"
assert "removed - Math.max(0, credited)" in tick, "itens não aceitos não são devolvidos"
remove = source.split("private static int remove", 1)[1].split("private static void restore", 1)[0]
assert "return amount - remaining;" in remove, "remoção não informa quantidade efetiva"
restore_start = source.index("private static void restore")
restore = source[restore_start:]
assert "new ItemEntity" in restore and "world.spawnEntity" in restore, "excedente sem espaço não é devolvido ao mundo"
PY

# Pedidos comunitários restauram o inventário se a confirmação falhar.
echo "[checks] bloco Python 16"
python3 - <<'PY'
from pathlib import Path
source = Path("src/main/java/io/github/lukvi/verdenworld/event/CommunityRequestService.java").read_text(encoding="utf-8")
start = source.index("List<ItemStack> inventoryBefore")
end = source.index("Location supportedRegion", start)
transaction = source[start:end]
assert "inventoryBefore.add(player.getInventory().getStack(slot).copy())" in transaction, "entrega não captura cópia dos slots"
assert transaction.count("restoreInventory(player, inventoryBefore);") == 2, "ambos os caminhos de falha devem restaurar os itens"
assert transaction.index("if (remaining != 0)") < transaction.index("saved.completeRequest"), "entrega parcial pode ser confirmada"
assert transaction.index("if (!saved.completeRequest") < transaction.index("player.getInventory().markDirty();"), "confirmação deve preceder a sincronização final"
restore = source.split("private static void restoreInventory", 1)[1].split("private static void recognizeNearbyResidents", 1)[0]
assert "setStack(slot, snapshot.get(slot).copy())" in restore, "rollback não restaura cada slot"
assert "player.getInventory().markDirty();" in restore, "rollback não sincroniza o inventário"
PY

# Negociações recusam chaves regionais inválidas antes de debitar ou remover mercadorias.
echo "[checks] bloco Python 17"
python3 - <<'PY'
from pathlib import Path
source = Path("src/main/java/io/github/lukvi/verdenworld/event/RegionalMarketTradeService.java").read_text(encoding="utf-8")
trade = source.split("private static void trade", 1)[1].split("private static SaleItem removeOneForSale", 1)[0]
guard = trade.index("MarketStockPolicy.isValidMarketKey(region.region, good.id(), day)")
buy = trade.index("removeItems(player, VerdenWorldMod.MONTER, unitPrice)")
sell = trade.index("removeOneForSale(player, good.item())")
assert guard < buy and guard < sell, "transações podem consumir itens antes de validar a chave de estoque"
assert "temporariamente indisponível" in trade[guard:buy], "falha de chave não informa indisponibilidade"
PY

# Oficinas só concluem a produção quando entrada e saída são movimentadas integralmente.
echo "[checks] bloco Python 18"
python3 - <<'PY'
from pathlib import Path
source = Path("src/main/java/io/github/lukvi/verdenworld/event/ResidentWorkshopService.java").read_text(encoding="utf-8")
start = source.index("for (int index = 0; index < recipe.inputs().size(); index++)")
end = source.index("private record Station", start)
transaction = source[start:end]
assert "if (removed != ingredient.count())" in transaction, "produção não confere consumo integral de cada ingrediente"
assert "if (inserted != recipe.outputCount())" in transaction, "produção não confere inserção integral da saída"
assert transaction.count("restoreStorage(storage, before);") == 2, "falhas de entrada e saída devem restaurar o depósito"
assert transaction.index("if (removed != ingredient.count())") < transaction.index("int inserted = insertItems"), "saída não pode ser criada após consumo parcial"
assert transaction.index("if (inserted != recipe.outputCount())") < transaction.index("resident.markWorkshopProduction(now, recipe);"), "cooldown só pode avançar após produção integral"
restore_start = source.index("private static void restoreStorage")
restore = source[restore_start:]
assert "inventory.setStack(slot, snapshot.get(slot).copy())" in restore, "rollback não restaura todos os slots"
assert "inventory.markDirty();" in restore, "rollback não marca o depósito como alterado"
assert "return amount - remaining;" in source[source.index("private static int removeItems"):source.index("private static int insertItems")], "remoção não informa a quantidade efetiva"
assert "return amount - remaining;" in source[source.index("private static int insertItems"):restore_start], "inserção não informa a quantidade efetiva"

# Oficinas nunca consultam blocos nem alturas em chunks descarregados.
from pathlib import Path
source = Path("src/main/java/io/github/lukvi/verdenworld/event/ResidentWorkshopService.java").read_text(encoding="utf-8")
station = source.split("private static Station findStation", 1)[1].split("private static String stationId", 1)[0]
assert station.index("isChunkLoaded") < station.index("stationId(world, cursor)"), "busca de oficina lê estação antes de validar chunk"
storage = source.split("private static Inventory findStorage", 1)[1].split("private static boolean isMarketConsignmentStorage", 1)[0]
assert storage.index("isChunkLoaded") < storage.index("world.getBlockState(cursor)"), "busca de depósito lê bloco antes de validar chunk"
assert "for (int dx = -4; dx <= 4; dx++)" in storage and "for (int dz = -4; dz <= 4; dz++)" in storage, "depósito da taverna precisa ser alcançável a quatro blocos da estação"
consignment = source.split("private static boolean isMarketConsignmentStorage", 1)[1].split("private static Item item", 1)[0]
assert consignment.index("isChunkLoaded") < consignment.index("world.getTopY"), "validação do depósito consulta altura em chunk descarregado"

# A introdução não pode truncar os diálogos longos nem deslocar os hitboxes das escolhas.
intro = Path("src/main/java/io/github/lukvi/verdenworld/client/VerdenIntroductionScreen.java").read_text(encoding="utf-8")
assert "stopActiveSound();" in intro.split("@Override public void removed()", 1)[1].split("@Override public void tick()", 1)[0], "áudio da introdução deve parar quando a tela é removida"
assert "PANEL_HEIGHT = 112" in intro, "diálogo comum deve usar painel compacto"
assert "choiceStage == 1 ? 150 : PANEL_HEIGHT" in intro, "etapas com escolhas precisam reservar altura própria"
assert "int y = panelTop + 88 + row * 18;" in intro, "botões de escolha não acompanham o painel compacto"
assert "int y = panelTop + 88 + (i / 2) * 18;" in intro, "áreas de clique das escolhas não acompanham os botões"
assert "if (!any) return;" in Path("src/main/java/io/github/lukvi/verdenworld/client/MagicHud.java").read_text(encoding="utf-8"), "a HUD de magia não aparece sem habilidades equipadas"
PY

# Residentes usam o SeatEntity oficial do Another Furniture apenas em descanso/social,
# com classes do runtime Fabric e sem dependência de compilação obrigatória.
echo "[checks] bloco Python 19"
python3 - <<'PY'
from pathlib import Path
compat = Path("src/main/java/io/github/lukvi/verdenworld/compat/AnotherFurnitureSeatCompat.java").read_text(encoding="utf-8")
resident = Path("src/main/java/io/github/lukvi/verdenworld/entity/VerdenResidentEntity.java").read_text(encoding="utf-8")
build = Path("build.gradle").read_text(encoding="utf-8")
assert 'isModLoaded(MOD_ID)' in compat, "integração deve ser opcional"
assert 'Class.forName(SEAT_ENTITY_NAME)' in compat, "entidade pública do mod parceiro deve ser resolvida sem namespace Minecraft inventado"
assert 'Class.forName(SEAT_BLOCK_NAME)' in compat, "bloco público do mod parceiro deve ser resolvido sem namespace Minecraft inventado"
assert 'getConstructor(World.class, BlockPos.class)' in compat, "construtor do assento deve corresponder à API 1.21.1 e aos tipos do runtime Fabric"
assert 'isChunkLoaded(cursor.getX() >> 4, cursor.getZ() >> 4)' in compat, "busca não pode carregar chunks"
assert compat.index('isChunkLoaded(cursor.getX() >> 4, cursor.getZ() >> 4)') < compat.index('world.getBlockState(seatPos)'), "chunk deve ser validado antes de ler o bloco"
assert 'seatBlockClass.isInstance(state.getBlock())' in compat, "somente assentos reais do mod parceiro são elegíveis"
assert 'getMethod("isSittable", BlockState.class)' in compat, "assentos indisponíveis devem respeitar a validação do mod parceiro"
assert 'getMethod("isSeatBlocked", World.class, BlockPos.class)' in compat, "espaço livre deve respeitar a regra do mod parceiro"
assert 'entity.hasPassengers()' in compat, "assentos ocupados devem ser ignorados"
assert 'resident.startRiding(seat, true)' in compat, "morador deve usar a entidade de assento do mod"
assert 'catch (ReflectiveOperationException | RuntimeException | LinkageError exception)' in compat, "incompatibilidade opcional não pode derrubar o jogo"
assert 'AnotherFurnitureSeatCompat.trySit(this)' in resident, "rotina não tenta sentar no Another Furniture"
assert 'HandcraftedSeatCompat.trySit(this)' in resident, "rotina não tenta sentar no Handcrafted"
assert 'ImmersiveFurnitureSeatCompat.trySit(this)' in resident, "rotina não tenta sentar no Immersive Furniture"
assert 'AnotherFurnitureSeatCompat.standUp(this)' in resident, "morador não libera o assento Another Furniture ao sair da rotina"
assert 'HandcraftedSeatCompat.standUp(this)' in resident, "morador não libera o assento Handcrafted ao sair da rotina"
assert 'ImmersiveFurnitureSeatCompat.standUp(this)' in resident, "morador não libera o assento Immersive Furniture ao sair da rotina"
stand_up = compat.split("public static void standUp", 1)[1].split("private static void resolveSeatApi", 1)[0]
assert "seat.discard()" not in stand_up, "limpeza deve deixar o SeatEntity atualizar o sinal analógico do móvel"
try_sit = compat.split("public static boolean trySit", 1)[1].split("public static void standUp", 1)[0]
assert "seat.discard()" not in try_sit, "falha ao montar deve permitir a limpeza normal do SeatEntity e atualização do móvel"
assert "o mod parceiro também atualiza o estado analógico do assento" in try_sit, "motivo da limpeza adiada deve ficar documentado"
assert 'another_furniture' not in build, "integração não pode exigir API de compilação do mod parceiro"
PY

# Mudança de destino libera o assento antes de reiniciar a navegação do residente.
echo "[checks] bloco Python 20"
python3 - <<'PY'
from pathlib import Path
source = Path("src/main/java/io/github/lukvi/verdenworld/entity/VerdenResidentEntity.java").read_text(encoding="utf-8")
start = source.index("public boolean updateRoutineDestination")
end = source.index("public String getRoutineDestination", start)
method = source[start:end]
assert "AnotherFurnitureSeatCompat.standUp(this);" in method, "mudança de destino pode deixar o residente preso ao assento Another Furniture"
assert "HandcraftedSeatCompat.standUp(this);" in method, "mudança de destino pode deixar o residente preso ao assento Handcrafted"
assert method.index("AnotherFurnitureSeatCompat.standUp(this);") < method.index("getNavigation().stop();"), "residente deve desmontar do Another Furniture antes de reiniciar a navegação"
assert method.index("HandcraftedSeatCompat.standUp(this);") < method.index("getNavigation().stop();"), "residente deve desmontar do Handcrafted antes de reiniciar a navegação"
PY


# Comerciantes usam a mesma validação de piso seguro que os demais residentes.
echo "[checks] bloco Python 21"
python3 - <<'PY'
from pathlib import Path
population = Path("src/main/java/io/github/lukvi/verdenworld/event/ResidentPopulationService.java").read_text(encoding="utf-8")
vendors = Path("src/main/java/io/github/lukvi/verdenworld/event/MarketVendorService.java").read_text(encoding="utf-8")
assert "static boolean isSafeResidentGround(ServerWorld world, BlockPos floor)" in population, "validação compartilhada de piso seguro ausente"
assert "ResidentPopulationService.isSafeResidentGround(world, feet.down())" in vendors, "comerciantes podem surgir em piso perigoso"
assert ".sorted((left, right) -> MarketVendorPresencePolicy.compareKeeperPriority(" in vendors, "a banca deve preservar o comerciante mais próximo de forma determinística"
assert "world.getFluidState(feet).isEmpty()" in vendors and "world.getFluidState(head).isEmpty()" in vendors, "comerciante não pode surgir em fluido"
assert "isSolidBlock(world, floor)" not in vendors, "comerciante não deve usar validação simplificada de piso"
PY

# Controles de acessibilidade da introdução permanecem disponíveis em todas as etapas.
echo "[checks] bloco Python 22"
python3 - <<'PY'
from pathlib import Path
screen = Path("src/main/java/io/github/lukvi/verdenworld/client/VerdenIntroductionScreen.java").read_text(encoding="utf-8")
assert 'tr("introduction.verden.accessibility.fast_text")' in screen and 'tr("introduction.verden.accessibility.normal_text")' in screen, "controle de velocidade do texto sem localização"
assert 'tr("introduction.verden.accessibility.reduced_flash")' in screen and 'tr("introduction.verden.accessibility.normal_flash")' in screen, "controle de flashes sem localização"
assert "if (stage <= 1 && mouseY >= 12" not in screen, "acessibilidade não pode desaparecer depois da cena urbana"
assert "if (stage <= 1 && keyCode == GLFW.GLFW_KEY_F)" not in screen, "atalho de texto rápido deve funcionar durante toda a introdução"
assert "if (stage <= 1 && keyCode == GLFW.GLFW_KEY_R)" not in screen, "atalho de flashes reduzidos deve funcionar durante toda a introdução"
assert 'tr("introduction.verden.hint.choices")' in screen, "escolhas não informam todos os atalhos de acessibilidade localizados"
PY

# Handcrafted fornece cadeiras pela interface SittableBlock e pela entidade Seat.
echo "[checks] bloco Python 23"
python3 - <<'PY'
from pathlib import Path
compat = Path("src/main/java/io/github/lukvi/verdenworld/compat/HandcraftedSeatCompat.java").read_text(encoding="utf-8")
resident = Path("src/main/java/io/github/lukvi/verdenworld/entity/VerdenResidentEntity.java").read_text(encoding="utf-8")
build = Path("build.gradle").read_text(encoding="utf-8")
assert 'isModLoaded(MOD_ID)' in compat, "Handcrafted deve ser detectado antes da integração"
assert 'Class.forName(SEAT_ENTITY_NAME)' in compat, "entidade Seat do Handcrafted não é resolvida"
assert 'Class.forName(SITTABLE_BLOCK_NAME)' in compat, "interface SittableBlock do Handcrafted não é resolvida"
assert 'getMethod("of", World.class, BlockPos.class, Direction.class)' in compat, "fábrica oficial do assento não é usada"
assert 'getMethod("removeSeat")' in compat, "falha de montagem precisa limpar a entidade do Handcrafted"
assert 'isChunkLoaded(cursor.getX() >> 4, cursor.getZ() >> 4)' in compat, "busca Handcrafted não pode carregar chunks"
assert compat.index('isChunkLoaded(cursor.getX() >> 4, cursor.getZ() >> 4)') < compat.index('world.getBlockState(seatPos)'), "chunk deve ser validado antes de ler cadeira Handcrafted"
assert 'sittableBlockClass.isInstance(world.getBlockState(seatPos).getBlock())' in compat, "somente blocos sentáveis do Handcrafted são elegíveis"
assert 'entity.hasPassengers()' in compat, "cadeiras Handcrafted ocupadas devem ser ignoradas"
assert 'resident.startRiding(seat, true)' in compat, "morador deve usar a entidade Seat oficial"
assert 'removeSeatMethod.invoke(seat)' in compat, "assento vazio deve ser limpo se a montagem falhar"
assert 'resident.stopRiding();' in compat, "morador deve desmontar quando sair da rotina"
assert 'HandcraftedSeatCompat.trySit(this)' in resident, "rotina não tenta usar cadeiras Handcrafted"
assert 'HandcraftedSeatCompat.isSeated(this)' in resident, "rotina não mantém ocupação Handcrafted"
assert 'HandcraftedSeatCompat.standUp(this)' in resident, "mudança de destino não libera cadeira Handcrafted"
assert 'handcrafted' not in build, "integração não pode exigir API de compilação do Handcrafted"
PY

# A introdução deve expor os cenários 3D construídos no mundo, sem cobri-los com arte 2D.
echo "[checks] bloco Python 24"
python3 - <<'PY'
from pathlib import Path
screen = Path("src/main/java/io/github/lukvi/verdenworld/client/VerdenIntroductionScreen.java").read_text(encoding="utf-8")
render_start = screen.index("@Override public void render(DrawContext context")
render_end = screen.index("private void drawCinematicBars", render_start)
render = screen[render_start:render_end]
assert "renderCity(context, t)" not in render, "composição 2D ainda cobre o cenário urbano 3D"
assert "private void renderCity(" not in screen, "renderer 2D obsoleto da cidade deve ser removido"
assert "private void renderHall(" not in screen, "renderer 2D obsoleto do salão deve ser removido"
background_start = screen.index("@Override public void renderBackground")
background_end = screen.index("@Override public void render(", background_start)
background = screen[background_start:background_end]
assert "context.fill(" not in background and "super.renderBackground(" not in background, "o fundo da tela não pode ocultar o mundo 3D"
assert "if (stage <= 1) drawCinematicBars(context);" in render, "moldura cinematográfica da rua foi removida"
assert "renderDialogue(context, mouseX, mouseY);" in render, "diálogo deve permanecer sobre o mundo 3D"

city = Path("src/main/java/io/github/lukvi/verdenworld/event/IntroductionCitySceneBuilder.java").read_text(encoding="utf-8")
assert "buildStreet(world, base, stage, newlyClaimed, playerId);" in city, "o cenário 3D urbano não é preparado no servidor"
assert "spawnIntroductionCrowd(w, b, owner)" in city, "a rua não cria a multidão de figurantes 3D"
assert "buildCar(w,b,stage == 0 ? -12 : 16);" in city, "o veículo 3D não acompanha os estágios da rua"
camera = Path("src/main/java/io/github/lukvi/verdenworld/event/IntroductionCameraDirector.java").read_text(encoding="utf-8")
assert "IntroductionCitySceneBuilder.base(player)" in camera, "a câmera não está ancorada no cenário urbano 3D"

resident = Path("src/main/java/io/github/lukvi/verdenworld/entity/VerdenResidentEntity.java").read_text(encoding="utf-8")
start = resident.index("public void performRoutineActivity")
end = resident.index("private BlockPos findNearbyRoutineStorage", start)
activity = resident[start:end]
non_sitting = activity.split("if (!maySit)", 1)[1].split("} else if", 1)[0]
assert "AnotherFurnitureSeatCompat.standUp(this);" in non_sitting, "rotina não libera assento Another Furniture fora do descanso"
assert "HandcraftedSeatCompat.standUp(this);" in non_sitting, "rotina não libera assento Handcrafted fora do descanso"
PY

# Encontros de estrada devem reutilizar a mesma política de terreno seguro dos demais residentes.
echo "[checks] bloco Python 25"
python3 - <<'PY'
from pathlib import Path
road = Path("src/main/java/io/github/lukvi/verdenworld/event/RoadEncounterService.java").read_text(encoding="utf-8")
population = Path("src/main/java/io/github/lukvi/verdenworld/event/ResidentPopulationService.java").read_text(encoding="utf-8")
assert road.count("ResidentPopulationService.isSafeResidentGround(world, floor)") == 1, "viajante deve usar o validador central de terreno"
assert road.count("ResidentPopulationService.isSafeResidentGround(world, pos)") == 1, "acampamento deve usar o validador central de terreno"
assert "private static boolean isSafeGround(" not in road, "validador local divergente não deve voltar"
assert "static boolean isSafeResidentGround(ServerWorld world, BlockPos floor)" in population, "validador compartilhado de residentes ausente"
PY

# Viajantes só podem surgir quando a hitbox inteira estiver livre de colisões.
echo "[checks] bloco Python 26"
python3 - <<'PY'
from pathlib import Path
road = Path("src/main/java/io/github/lukvi/verdenworld/event/RoadEncounterService.java").read_text(encoding="utf-8")
position = road.index("traveler.refreshPositionAndAngles")
collision = road.index("if (!world.isSpaceEmpty(traveler)) continue;", position)
spawn = road.index("if (!world.spawnEntity(traveler))", position)
assert position < collision < spawn, "a hitbox completa do viajante deve ser validada antes do spawn"
assert "if (!world.getBlockState(feet).isAir() || !world.getBlockState(head).isAir()) continue;" in road, "a validação de espaço vertical deve ser preservada"
PY

# Falha ao inserir um viajante deve liberar a próxima posição candidata.
echo "[checks] bloco Python 27"
python3 - <<'PY'
from pathlib import Path
road = Path("src/main/java/io/github/lukvi/verdenworld/event/RoadEncounterService.java").read_text(encoding="utf-8")
start = road.index("private static void spawnTraveler")
end = road.index("private static boolean allChunksLoaded", start)
spawn = road[start:end]
failed = spawn.index("if (!world.spawnEntity(traveler))")
discard = spawn.index("traveler.discard();", failed)
retry = spawn.index("continue;", discard)
success = spawn.index("boolean campBuilt = buildSmallRoadsideCamp", retry)
finish = spawn.index("return;", success)
assert failed < discard < retry < success < finish, "falha de spawn deve descartar a entidade e tentar outro ponto"
assert spawn.count("return;") == 1, "somente o spawn bem-sucedido pode encerrar a busca"
assert "if (traveler == null) continue;" in spawn, "falha na criação do viajante deve tentar outro ponto"
assert "if (world.spawnEntity(traveler))" not in spawn, "não manter o fluxo antigo que encerra a busca após falha"
PY

# Acampamentos de estrada não podem forçar o carregamento de chunks vizinhos.
echo "[checks] bloco Python 28"
python3 - <<'PY'
from pathlib import Path
road = Path("src/main/java/io/github/lukvi/verdenworld/event/RoadEncounterService.java").read_text(encoding="utf-8")
start = road.index("private static boolean buildSmallRoadsideCamp")
camp = road[start:]
assert "allChunksLoaded(world, airPositions)" in camp, "cobertura da barraca não valida chunks das posições vazias"
assert "allChunksLoaded(world, floorPositions)" in camp, "cobertura da barraca não valida chunks do piso"
assert camp.index("allChunksLoaded(world, airPositions)") < camp.index("world.getBlockState(pos)"), "a validação de chunks deve preceder leituras de blocos"
helper_start = road.index("private static boolean allChunksLoaded")
helper_end = road.index("private static boolean buildSmallRoadsideCamp", helper_start)
helper = road[helper_start:helper_end]
assert "isChunkLoaded(pos.getX() >> 4, pos.getZ() >> 4)" in helper, "validação deve usar apenas chunks já carregados"
PY

# NPC nomeado de Villaes também valida a hitbox completa antes do spawn.
echo "[checks] bloco Python 29"
python3 - <<'PY'
from pathlib import Path
population = Path("src/main/java/io/github/lukvi/verdenworld/event/ResidentPopulationService.java").read_text(encoding="utf-8")
start = population.index("private static void spawnNamedResidents")
end = population.index("private static void spawnNagdaarPatrol", start)
named = population[start:end]
collision = named.index("if (!world.isSpaceEmpty(resident))")
spawn = named.index("if (world.spawnEntity(resident))")
rejected = named[collision:named.index("}", collision) + 1]
assert collision < spawn, "anfitrião de Villaes deve validar a hitbox antes do spawn"
assert "resident.discard();" in rejected and "continue;" in rejected, "anfitriã rejeitada por colisão deve ser descartada"
assert "findSafeStandPosition(world, x, z)" in named and "if (feet == null) continue;" in named, "morador nomeado deve usar o resolvedor de piso seguro"
PY


# Immersive Furniture fornece poses de assento configuradas nos próprios móveis.
echo "[checks] bloco Python 30"
python3 - <<'PY'
from pathlib import Path
compat = Path("src/main/java/io/github/lukvi/verdenworld/compat/ImmersiveFurnitureSeatCompat.java").read_text(encoding="utf-8")
resident = Path("src/main/java/io/github/lukvi/verdenworld/entity/VerdenResidentEntity.java").read_text(encoding="utf-8")
for required in (
    'net.conczin.immersive_furniture.block.BaseFurnitureBlock',
    'net.conczin.immersive_furniture.entity.SittingEntity',
    'getClosestPose',
    '"SITTING".equals',
    'getSubOffsetX',
    'getSubOffsetY',
    'getSubOffsetZ',
    'isChunkLoaded(cursor.getX() >> 4, cursor.getZ() >> 4)',
    'resident.startRiding(seat, true)',
    'resident.stopRiding()',
    'clampRotation.invoke(seat, resident)'
):
    assert required in compat, f"integration Immersive Furniture incompleta: {required}"
assert 'ImmersiveFurnitureSeatCompat.trySit(this)' in resident, "rotinas não tentam usar móveis Immersive Furniture"
assert resident.count('ImmersiveFurnitureSeatCompat.standUp(this)') >= 2, "residentes precisam liberar o assento ao trocar de destino e atividade"
assert 'ImmersiveFurnitureSeatCompat.isSeated(this)' in resident, "rotinas não reconhecem residentes sentados no Immersive Furniture"
assert 'sittingEntityClass.isInstance(entity) && entity.hasPassengers()' in compat, "assentos ocupados devem ser ignorados"
assert 'if (!world.spawnEntity(seat)) continue;' in compat, "entidade de assento precisa ser criada antes da montagem"
assert 'if (resident.startRiding(seat, true)) {' in compat, "residente deve montar na entidade oficial"
assert 'clampRotation.invoke(seat, resident);' in compat, "rotação oficial do assento deve ser aplicada ao residente"
assert 'seat.discard();' in compat, "assento órfão deve ser removido se a montagem falhar"
assert 'catch (ReflectiveOperationException | RuntimeException | LinkageError exception)' in compat, "falha de API parceira não pode derrubar o ciclo"
PY

# Patrulhas e habitantes ambientais também validam a hitbox completa.
echo "[checks] bloco Python 31"
python3 - <<'PY'
from pathlib import Path
population = Path("src/main/java/io/github/lukvi/verdenworld/event/ResidentPopulationService.java").read_text(encoding="utf-8")
def method(name, next_name):
    start = population.index(name)
    end = population.index(next_name, start)
    return population[start:end]
patrol = method("private static void spawnNagdaarPatrol", "private static void populateOne")
ambient_start = population.index("private static void populateOne")
ambient = population[ambient_start:]
for label, body in (("patrulha de Nagdaar", patrol), ("habitantes ambientais", ambient)):
    collision = body.index("if (!world.isSpaceEmpty(")
    spawn = body.index("world.spawnEntity(")
    assert collision < spawn, f"{label} deve validar a hitbox antes do spawn"
    assert "findSafeStandPosition(world, x, z)" in body, f"{label} deve usar o resolvedor central de piso"
helper_start = population.index("static BlockPos findSafeStandPosition")
helper_end = population.index("static boolean isSafeResidentGround", helper_start)
helper = population[helper_start:helper_end]
assert "isSafeResidentGround(world, feet.down())" in helper, "resolvedor deve validar o bloco de apoio"
assert "world.getFluidState(feet).isEmpty()" in helper and "world.getFluidState(head).isEmpty()" in helper, "resolvedor deve rejeitar fluidos"
PY

# Residentes iniciais usam pontos próximos seguros e verificam a hitbox antes do spawn.
echo "[checks] bloco Python 32"
python3 - <<'PY'
from pathlib import Path
spawn = Path("src/main/java/io/github/lukvi/verdenworld/event/ResidentSpawnService.java").read_text(encoding="utf-8")
helper_start = spawn.index("private static boolean spawnAtSafePosition")
helper_end = spawn.index("public static void spawnInitialResidents", helper_start)
helper = spawn[helper_start:helper_end]
for required in (
    "isChunkLoaded(x >> 4, z >> 4)",
    "ResidentPopulationService.findSafeStandPosition(world, x, z)",
    "world.isSpaceEmpty(resident)",
    "world.spawnEntity(resident)"
):
    assert required in helper, f"spawn inicial sem validação: {required}"
assert helper.index("world.isSpaceEmpty(resident)") < helper.index("world.spawnEntity(resident)"), "hitbox deve ser validada antes do spawn"
population = Path("src/main/java/io/github/lukvi/verdenworld/event/ResidentPopulationService.java").read_text(encoding="utf-8")
safe_start = population.index("static BlockPos findSafeStandPosition")
safe_end = population.index("static boolean isSafeResidentGround", safe_start)
safe = population[safe_start:safe_end]
assert "VerdenWorldMod.terrain().sample(x, z).surface" in safe, "spawn deve partir da superfície geográfica, não do telhado"
assert "isSafeResidentGround(world, feet.down())" in safe, "spawn deve preservar o piso seguro"
assert "world.getFluidState(feet).isEmpty()" in safe and "world.getFluidState(head).isEmpty()" in safe, "spawn deve rejeitar fluidos"
assert "world.getChunk(x >> 4, z >> 4);" in spawn, "o chunk do ponto inicial deve continuar preparado"
PY

# Falha transitória no spawn não deve encerrar a busca por pontos alternativos.
echo "[checks] bloco Python 33"
python3 - <<'PY'
from pathlib import Path
source = Path("src/main/java/io/github/lukvi/verdenworld/event/ResidentPopulationService.java").read_text(encoding="utf-8")
def method(name, next_name):
    start = source.index(name)
    end = source.index(next_name, start)
    return source[start:end]
named = method("private static void spawnNamedResidents", "private static void spawnNagdaarPatrol")
patrol = method("private static void spawnNagdaarPatrol", "private static void populateOne")
ambient_start = source.index("private static void populateOne")
ambient = source[ambient_start:]
for label, body, log in (
    ("anfitriã de Villaes", named, "NPC de gameplay {} criado em Villaes"),
    ("habitante ambiental", ambient, "Habitante ambiente criado perto de {}"),
):
    spawn = body.index("if (world.spawnEntity(resident))")
    success = body.index(log, spawn)
    return_after_log = body.index("return;", success)
    close = body.index("}", return_after_log)
    assert spawn < success < return_after_log < close, f"{label}: return deve ocorrer somente após spawn bem-sucedido"
    tail = body[close + 1:]
    assert "return;" not in tail, f"{label}: não deve haver retorno incondicional após falha de spawn"
    assert "if (resident == null) continue;" in body, f"{label}: criação nula deve tentar outra posição"
    assert "resident.discard();" in body, f"{label}: entidade rejeitada pelo spawn deve ser descartada"
assert "if (guard == null) continue;" in patrol, "patrulha deve tentar outra posição se a criação falhar"
assert "guard.discard();" in patrol, "guarda rejeitado pelo spawn deve ser descartado"
PY

# Fauna ambiente tenta outros pontos quando a entidade não pode ser criada ou inserida.
echo "[checks] bloco Python 34"
python3 - <<'PY'
from pathlib import Path
source = Path("src/main/java/io/github/lukvi/verdenworld/event/WildlifePopulationService.java").read_text(encoding="utf-8")
one_start = source.index("private static void spawnOne")
one_end = source.index("private static void spawnCompanion", one_start)
one = source[one_start:one_end]
comp_start = one_end
comp_end = source.index("private static boolean isSafeAnimalFloor", comp_start)
companion = source[comp_start:comp_end]
for label, body, entity in (("fauna principal", one, "animal"), ("companheiro", companion, "companion")):
    assert f"if ({entity} == null) continue;" in body, f"{label}: criação nula deve tentar outro ponto"
    failure = f"if (!world.spawnEntity({entity}))"
    assert failure in body, f"{label}: resultado do spawn deve ser tratado explicitamente"
    failed = body.index(failure)
    discard = body.index(f"{entity}.discard();", failed)
    retry = body.index("continue;", discard)
    success = body.index('VerdenWorldMod.LOG.debug(', retry)
    finish = body.index("return;", success)
    assert failed < discard < retry < success < finish, f"{label}: falha deve descartar entidade e tentar outro ponto"
PY

# Entidades rejeitadas por colisão precisam ser descartadas sem interromper tentativas alternativas.
echo "[checks] bloco Python 35"
python3 - <<'PY'
from pathlib import Path
population = Path("src/main/java/io/github/lukvi/verdenworld/event/ResidentPopulationService.java").read_text(encoding="utf-8")
wildlife = Path("src/main/java/io/github/lukvi/verdenworld/event/WildlifePopulationService.java").read_text(encoding="utf-8")
spawn = Path("src/main/java/io/github/lukvi/verdenworld/event/ResidentSpawnService.java").read_text(encoding="utf-8")

def section(source, start_marker, end_marker=None):
    start = source.index(start_marker)
    end = source.index(end_marker, start) if end_marker else len(source)
    return source[start:end]

def assert_rejected_candidate(body, entity, label):
    marker = f"if (!world.isSpaceEmpty({entity}))"
    start = body.index(marker)
    end = body.index("}", start) + 1
    rejected = body[start:end]
    assert f"{entity}.discard();" in rejected and "continue;" in rejected, (
        f"{label}: candidato colidido deve ser descartado antes da próxima tentativa"
    )

named = section(population, "private static void spawnNamedResidents",
                "private static void spawnNagdaarPatrol")
patrol = section(population, "private static void spawnNagdaarPatrol",
                 "private static void populateOne")
ambient = section(population, "private static void populateOne")
assert_rejected_candidate(named, "resident", "anfitriã de Villaes")
assert_rejected_candidate(patrol, "guard", "patrulheiro")
assert_rejected_candidate(ambient, "resident", "habitante ambiental")

one = section(wildlife, "private static void spawnOne", "private static void spawnCompanion")
companion = section(wildlife, "private static void spawnCompanion",
                    "private static boolean isSafeAnimalFloor")
assert_rejected_candidate(one, "animal", "fauna")
assert_rejected_candidate(companion, "companion", "companheiro de fauna")

safe_spawn = section(spawn, "private static boolean spawnAtSafePosition",
                     "public static void spawnInitialResidents")
assert "resident.discard();\n        return false;" in safe_spawn, (
    "morador inicial sem posição segura deve ser descartado ao encerrar a busca"
)
PY

# Ciclos de fauna e calendário regional usam o relógio persistente do Overworld.
echo "[checks] fauna: sincronização com calendário persistente"
python3 - <<'PY'
from pathlib import Path
source = Path("src/main/java/io/github/lukvi/verdenworld/event/WildlifePopulationService.java").read_text(encoding="utf-8")
tick_start = source.index("private static void tick(ServerWorld world)")
tick_end = source.index("private static int countNearbyWildlife", tick_start)
tick = source[tick_start:tick_end]
clock = tick.index("long persistentTime = PlayerProgressState.persistentWorldTime(world);")
interval = tick.index("if (persistentTime % SPAWN_INTERVAL_TICKS != 0L) return;")
calendar = tick.index("VerdenCalendar.atWorldTicks(persistentTime).dayOfWorld()")
assert clock < interval < calendar, "fauna deve agendar e consultar eventos pelo mesmo relógio persistente"
assert "VerdenCalendar.atWorldTicks(world.getTime())" not in tick, "calendário da fauna não pode usar relógio local da dimensão"
PY

# Postes das ruas usam modelo, colisão e registro próprios do mod.
echo "[checks] arquitetura: postes próprios de iluminação"
python3 - <<'PY'
from pathlib import Path
root = Path("src/main")
mod = (root / "java/io/github/lukvi/verdenworld/VerdenWorldMod.java").read_text(encoding="utf-8")
lamp = (root / "java/io/github/lukvi/verdenworld/block/VerdenStreetLampBlock.java").read_text(encoding="utf-8")
roads = (root / "java/io/github/lukvi/verdenworld/world/SettlementRoadStructures.java").read_text(encoding="utf-8")
assert "out.set(x, column.surface, z, avenue ? road : sidewalk);" in roads, "ruas e calçadas devem ficar niveladas com o terreno"
assert "out.set(x, column.surface + 1, z, avenue ? road : sidewalk);" not in roads, "calçadas não podem ser plataformas sobre a grama"
model_path = Path("src/main/resources/assets/verden_world/models/block/street_lamp.json")
item_path = Path("src/main/resources/assets/verden_world/models/item/street_lamp.json")
state_path = Path("src/main/resources/assets/verden_world/blockstates/street_lamp.json")
assert "Registry.register(Registries.BLOCK, id(\"street_lamp\"), STREET_LAMP);" in mod
assert "Registry.register(Registries.ITEM, id(\"street_lamp\"), STREET_LAMP_ITEM);" in mod
assert "entries.add(STREET_LAMP_ITEM);" in mod
assert "getOutlineShape" in lamp and "getCollisionShape" in lamp
assert "VoxelShapes.union" in lamp, "poste precisa de colisão proporcional à silhueta"
assert 'out.set(x, y + 3, z, "verden_world:street_lamp");' in roads
for path in (model_path, item_path, state_path):
    assert path.is_file(), f"asset ausente: {path}"
import json
model = json.loads(model_path.read_text(encoding="utf-8"))
assert model.get("elements"), "modelo próprio precisa conter cuboides"
assert model["textures"].get("metal") == "verden_world:block/street_lamp_metal"
assert model["textures"].get("glass") == "verden_world:block/street_lamp_glass"
assert all(face["texture"] == "#glass" for face in model["elements"][3]["faces"].values()), "cúpula deve usar a textura de vidro própria"
assert all(face["texture"] == "#metal" for index, element in enumerate(model["elements"]) if index != 3
           for face in element["faces"].values()), "estrutura deve usar a textura metálica própria"
assert Path("src/main/resources/assets/verden_world/textures/block/street_lamp_metal.png").is_file()
assert Path("src/main/resources/assets/verden_world/textures/block/street_lamp_glass.png").is_file()
assert "minecraft:block/lantern" not in str(model), "poste próprio não pode herdar o modelo vanilla"
# A forma física deve reproduzir cada cuboide visível do modelo.
for element in model["elements"]:
    bounds = element["from"] + element["to"]
    def coordinate(value):
        return "0.0D" if value == 0 else f"{value}.0D / 16.0D"
    shape = "VoxelShapes.cuboid(" + ", ".join(coordinate(value) for value in bounds) + ")"
    assert shape in lamp, f"colisão do poste não acompanha o cuboide {bounds}"
PY

# Comerciantes rejeitados por colisão/inserção precisam ser descartados.
echo "[checks] bloco Python 36"
python3 - <<'PY'
from pathlib import Path
source = Path("src/main/java/io/github/lukvi/verdenworld/event/MarketVendorService.java").read_text(encoding="utf-8")
marker = "if (world.isSpaceEmpty(vendor) && world.spawnEntity(vendor))"
start = source.index(marker)
discard = source.index("vendor.discard();", start)
end = source.index("\n            }", discard) + len("\n            }")
branch = source[start:end]
assert "else" in branch, "falha de inserção precisa de caminho explícito de limpeza"
assert "vendor.discard();" in branch, "comerciante não inserido precisa ser descartado"
assert branch.index("world.spawnEntity(vendor)") < branch.index("vendor.discard();"), "descarte deve ocorrer somente após falha"
assert "vendor.setAiDisabled(true);" in source, "não alterar a política atual de comerciante estático"
assert "WalkableTargetResolver.nearest(targetX, targetZ, 4" in source, "banca deve procurar uma posição segura próxima"
assert "isChunkLoaded(candidateX >> 4, candidateZ >> 4)" in source, "busca não pode forçar carregamento de chunks"
assert "world.getFluidState(feet).isEmpty()" in source and "world.getFluidState(head).isEmpty()" in source, "posição do comerciante não pode conter fluidos"
assert "ResidentPopulationService.isSafeResidentGround(world, feet.down())" in source, "posição do comerciante deve validar piso seguro"
assert "refreshPositionAndAngles(feet.getX() + 0.5, y, feet.getZ() + 0.5" in source, "comerciante deve usar as coordenadas efetivamente resolvidas"
PY

# A introdução precisa recuperar o cliente se uma ação for perdida ou ficar obsoleta.
echo "[checks] bloco Python 37"
python3 - <<'PY'
from pathlib import Path
screen = Path("src/main/java/io/github/lukvi/verdenworld/client/VerdenIntroductionScreen.java").read_text(encoding="utf-8")
service = Path("src/main/java/io/github/lukvi/verdenworld/event/IntroductionService.java").read_text(encoding="utf-8")
assert "ACTION_TIMEOUT_TICKS = 100" in screen, "ações da introdução precisam de timeout limitado"
assert "if (waiting && ++waitingTicks >= ACTION_TIMEOUT_TICKS)" in screen, "timeout precisa liberar a tela"
assert "waitingTimedOut = true;" in screen, "timeout precisa informar o jogador"
assert "requestAction(-1, -1);" in screen and "requestAction(stage, -1);" in screen, "pular e avançar precisam usar o guardião de timeout"
assert "requestAction(stage, selected);" in screen and "requestAction(stage, i);" in screen, "escolhas precisam usar o guardião de timeout"
assert "private void requestAction(int requestedStage, int requestedChoice)" in screen, "envio deve centralizar a reinicialização do timeout"
assert "sendAuthoritativeProgress(player, current);" in service, "servidor deve sincronizar estágio atual em ações obsoletas"
assert "private static void sendAuthoritativeProgress" in service, "resposta de sincronização ausente"
PY

# Banco público: geometria, textura, receita, assento e integração nas ruas.
echo "[checks] ajuda de moradores: cura limitada e alimentos adicionais"
python3 - <<'PY'
from pathlib import Path
policy = Path("src/main/java/io/github/lukvi/verdenworld/core/ResidentAidPolicy.java").read_text(encoding="utf-8")
test = Path("src/test/java/io/github/lukvi/verdenworld/core/ResidentAidPolicyChecks.java").read_text(encoding="utf-8")
service = Path("src/main/java/io/github/lukvi/verdenworld/event/ResidentAidService.java").read_text(encoding="utf-8")
assert "effectiveHealing(float missingHealth, float foodHealing, int affinity)" in policy
assert "Math.min(missingHealth, foodHealing + healingBonus(affinity))" in policy
assert "Items.COOKED_RABBIT" in service and "Items.PUMPKIN_PIE" in service
assert "effectiveHealing(missingHealth, healing, affinity)" in service
assert "cura não pode ultrapassar a vida perdida" in test
PY

echo "[checks] oficina de Tomás prepara batatas para refeições"
python3 - <<'PY'
from pathlib import Path
policy = Path("src/main/java/io/github/lukvi/verdenworld/core/WorkshopProductionPolicy.java").read_text(encoding="utf-8")
tests = Path("src/test/java/io/github/lukvi/verdenworld/core/WorkshopProductionPolicyChecks.java").read_text(encoding="utf-8")
aid = Path("src/main/java/io/github/lukvi/verdenworld/event/ResidentAidService.java").read_text(encoding="utf-8")
assert '"minecraft:potato"' in policy and '"minecraft:baked_potato"' in policy
assert '"minecraft:smoker"' in policy and '"minecraft:baked_potato"' in tests
assert "Items.BAKED_POTATO" in aid, "alimento produzido não integra a ajuda aos moradores"
PY

echo "[checks] diálogo de ajuda acompanha os alimentos aceitos"
python3 - <<'PY'
import json
from pathlib import Path
conversation = Path("src/main/java/io/github/lukvi/verdenworld/event/ResidentConversationService.java").read_text(encoding="utf-8")
aid = Path("src/main/java/io/github/lukvi/verdenworld/event/ResidentAidService.java").read_text(encoding="utf-8")
assert 'Text.translatable("message.verden_world.resident.injured"' in conversation, \
    "a orientação de ajuda precisa ser localizada"
for food in ("COOKED_RABBIT", "PUMPKIN_PIE", "BAKED_POTATO", "APPLE", "CARROT",
             "TRAVEL_STEW", "MILITARY_RATION"):
    assert f"Items.{food}" in aid or f"VerdenWorldMod.{food}" in aid, f"alimento ausente da ajuda: {food}"
expected_pt = ("coelho assado", "torta de abóbora", "batata assada", "maçã",
               "cenoura", "ensopado de viagem", "ração militar")
expected_en = ("cooked rabbit", "pumpkin pie", "baked potato", "apple",
               "carrot", "travel stew", "military rations")
for locale, expected in (("pt_br", expected_pt), ("en_us", expected_en)):
    language = json.loads(Path(f"src/main/resources/assets/verden_world/lang/{locale}.json").read_text(encoding="utf-8"))
    hint = language["message.verden_world.resident.injured"].lower()
    for food in expected:
        assert food in hint, f"orientação ausente em {locale}: {food}"
PY

echo "[checks] mercado: todos os produtos são negociáveis pelo painel"
python3 - <<'PY'
from pathlib import Path
import re
market = Path("src/main/java/io/github/lukvi/verdenworld/core/RegionalMarket.java").read_text(encoding="utf-8")
panel = Path("src/main/java/io/github/lukvi/verdenworld/client/VerdenPanelScreen.java").read_text(encoding="utf-8")
trade = Path("src/main/java/io/github/lukvi/verdenworld/event/RegionalMarketTradeService.java").read_text(encoding="utf-8")
goods = re.findall(r'new Good\("(.*?)", "(.*?)"', market)
mappings = dict(re.findall(r'case "(.*?)" -> "(.*?)";', panel))
trade_ids = set(re.findall(r'new Good\("(.*?)",', trade))
assert goods, "catálogo regional vazio"
for item_id, label in goods:
    assert mappings.get(label) == item_id, f"produto sem mapeamento correto no painel: {label} ({item_id})"
    assert item_id in trade_ids, f"produto sem suporte de transação no servidor: {item_id}"
PY

echo "[checks] mercado: ciclo de vida dos comerciantes físicos"
python3 - <<'PY'
from pathlib import Path
policy = Path("src/main/java/io/github/lukvi/verdenworld/core/MarketVendorPresencePolicy.java").read_text(encoding="utf-8")
service = Path("src/main/java/io/github/lukvi/verdenworld/event/MarketVendorService.java").read_text(encoding="utf-8")
test = Path("src/test/java/io/github/lukvi/verdenworld/core/MarketVendorPresencePolicyChecks.java").read_text(encoding="utf-8")
assert "return marketOpen && playerNearby;" in policy
assert service.count("MarketVendorPresencePolicy.shouldKeepPresent(marketOpen, playerNearby)") == 2
assert "candidate.discard();" in service
assert "MarketVendorPresencePolicy.shouldKeepVendorEntity(" in service
assert "var existingVendors =" in service
assert "shouldKeepVendorEntity(true, true, true)" in test
assert "countsAsNearbyCustomer(" in service
assert "player.isSpectator()" in service
assert "MarketVendorPresencePolicy.shouldKeepPresent(false, true)" in test
assert "countsAsNearbyCustomer(true, 1, 1)" in test
assert "SERVICE_RADIUS_BLOCKS" in test
PY

echo "[checks] mobiliário: banco público de Verden"
python3 - <<'PY'
from pathlib import Path
import json
root = Path("src/main")
mod = (root / "java/io/github/lukvi/verdenworld/VerdenWorldMod.java").read_text(encoding="utf-8")
roads = (root / "java/io/github/lukvi/verdenworld/world/SettlementRoadStructures.java").read_text(encoding="utf-8")
bench = (root / "java/io/github/lukvi/verdenworld/block/VerdenBenchBlock.java").read_text(encoding="utf-8")
model_path = root / "resources/assets/verden_world/models/block/verden_bench.json"
item_path = root / "resources/assets/verden_world/models/item/verden_bench.json"
state_path = root / "resources/assets/verden_world/blockstates/verden_bench.json"
texture_path = root / "resources/assets/verden_world/textures/block/verden_bench.png"
recipe_path = root / "resources/data/verden_world/recipe/verden_bench.json"
loot_path = root / "resources/data/verden_world/loot_table/blocks/verden_bench.json"
sit_path = Path("modpack/config/sitoneverything.json")
assert "Registry.register(Registries.BLOCK, id(\"verden_bench\"), VERDEN_BENCH);" in mod
assert "Registry.register(Registries.ITEM, id(\"verden_bench\"), VERDEN_BENCH_ITEM);" in mod
assert "entries.add(VERDEN_BENCH_ITEM);" in mod
assert "getOutlineShape" in bench and "getCollisionShape" in bench and "VoxelShapes.union" in bench
assert 'out.set(benchX, column.surface + 1, benchZ, "verden_world:verden_bench");' in roads
assert all(p.is_file() for p in (model_path, item_path, state_path, texture_path, recipe_path, loot_path))
model = json.loads(model_path.read_text(encoding="utf-8"))
assert len(model["elements"]) == 6
assert model["textures"]["wood"] == "verden_world:block/verden_bench"
assert "minecraft:block/" not in json.dumps(model), "banco próprio não pode herdar modelo vanilla"
recipe = json.loads(recipe_path.read_text(encoding="utf-8"))
assert recipe["result"]["id"] == "verden_world:verden_bench"
loot = json.loads(loot_path.read_text(encoding="utf-8"))
assert loot["pools"][0]["entries"][0]["name"] == "verden_world:verden_bench"
sit = json.loads(sit_path.read_text(encoding="utf-8"))
assert "verden_world:verden_bench" in sit["allow"]["blocks"], "banco precisa ser reconhecido como assento"
PY

# Progressão e exploração: ferramenta efetiva e relógio persistente.
echo "[checks] progressão: ferramenta correta para XP de mineração"
python3 - <<'PY'
from pathlib import Path
skill = Path("src/main/java/io/github/lukvi/verdenworld/event/PlayerSkillEvents.java").read_text(encoding="utf-8")
policy = Path("src/main/java/io/github/lukvi/verdenworld/core/MiningToolPolicy.java").read_text(encoding="utf-8")
assert "MiningToolPolicy.awardsMiningExperience(" in skill
assert "player.getMainHandStack().isIn(ItemTags.PICKAXES)" in skill
assert "player.getOffHandStack()" not in skill, "picareta na mão secundária não pode conceder XP por mineração"
assert "pickaxeMineable && mainHandPickaxe" in policy
exploration = Path("src/main/java/io/github/lukvi/verdenworld/event/ExplorationService.java").read_text(encoding="utf-8")
assert "long persistentTime = PlayerProgressState.persistentWorldTime(world);" in exploration
assert "ExplorationScanPolicy.shouldScan(persistentTime)" in exploration
assert "VerdenCalendar.atWorldTicks(persistentTime).dayOfWorld()" in exploration
assert "VerdenCalendar.atWorldTicks(world.getTime())" not in exploration
PY

# Casas em mais de um pavimento: camas e oficinas não podem ser limitadas à altura do telhado.
echo "[checks] rotinas: busca vertical de camas e oficinas"
python3 - <<'PY'
from pathlib import Path
policy = Path("src/main/java/io/github/lukvi/verdenworld/core/ResidentHomePolicy.java").read_text(encoding="utf-8")
service = Path("src/main/java/io/github/lukvi/verdenworld/event/ResidentRoutineService.java").read_text(encoding="utf-8")
assert "HORIZONTAL_RADIUS = 12" in policy
assert "dx = -ResidentHomePolicy.HORIZONTAL_RADIUS" in service
assert "dz = -ResidentHomePolicy.HORIZONTAL_RADIUS" in service
assert "MIN_VERTICAL_OFFSET = -8" in policy and "MAX_VERTICAL_OFFSET = 8" in policy
assert "dy = ResidentHomePolicy.MIN_VERTICAL_OFFSET" in service
assert "dy <= ResidentHomePolicy.MAX_VERTICAL_OFFSET" in service
assert "for (int dy = -10; dy <= 4; dy++)" in service, "oficinas precisam alcançar interiores abaixo do telhado"
assert "isChunkLoaded" in service and "findWalkablePositionAtY" in service
PY

# A moradia deve ser atribuída a uma cama de casa existente, nunca ao ponto de spawn.
echo "[checks] moradia: atribuição própria e persistente"
python3 - <<'PY'
from pathlib import Path
policy = Path("src/main/java/io/github/lukvi/verdenworld/core/ResidentHomePolicy.java").read_text(encoding="utf-8")
assignment = Path("src/main/java/io/github/lukvi/verdenworld/event/ResidentHomeAssignmentService.java").read_text(encoding="utf-8")
spawn = Path("src/main/java/io/github/lukvi/verdenworld/event/ResidentSpawnService.java").read_text(encoding="utf-8")
population = Path("src/main/java/io/github/lukvi/verdenworld/event/ResidentPopulationService.java").read_text(encoding="utf-8")
routine = Path("src/main/java/io/github/lukvi/verdenworld/event/ResidentRoutineService.java").read_text(encoding="utf-8")
entity = Path("src/main/java/io/github/lukvi/verdenworld/entity/VerdenResidentEntity.java").read_text(encoding="utf-8")
assert "HOME_ASSIGNMENT_RADIUS = 48" in policy
assert "resident.setHomeAnchor(chosen)" in assignment
assert "isAvailable(world, head, residents)" in assignment, "uma casa não pode ser atribuída a dois moradores"
assert "isSameBedReservation" in assignment, "cada morador deve reservar uma cama individual"
assert "isSameHouseReservation" not in assignment, "a reserva não pode bloquear toda a residência"
assert "HOME_BUILDING_EXCLUSION_RADIUS = 8" in policy, "limite legado permanece disponível para migração"
assert "Moradores da mesma residência podem ocupar camas distintas" in assignment, "famílias precisam compartilhar a casa"
assert "normalized.getX() >> 4, normalized.getZ() >> 4" in assignment, "endereço legado deve aguardar a metade oposta carregada"
availability = assignment[assignment.index("private static boolean isAvailable"): ]
chunk_guard = availability.index("isChunkLoaded(head.getX() >> 4, head.getZ() >> 4)")
block_read = availability.index("world.getBlockState(head)")
assert chunk_guard < block_read, "não consultar cabeceira em chunk descarregado"
assert "state.get(BedBlock.PART) != BedPart.HEAD" in availability, "validar que a posição normalizada é a cabeceira real"
assert "ResidentHomeAssignmentService.ensureHome(world, resident, locality)" in spawn
assert "ResidentHomeAssignmentService.ensureHome(world, resident, location)" in population
assert "resident.setHomeAnchor(resident.getBlockPos())" not in routine, "spawn não é endereço residencial"
assert "if (bedApproach == null) {" in routine, "HOME sem cama deve usar fallback explícito"
assert 'String restKey = "rest_without_home:" + activity.name();' in routine, (
    "descanso sem moradia deve permanecer no local atual, sem inventar endereço"
)
assert 'segment(0, 360, DailyRoutine.Activity.HOME, "home")' in routine, "Lina deve começar o dia em sua própria casa"
assert 'segment(1200, 1440, DailyRoutine.Activity.HOME, "home")' in routine, "Lina deve retornar para casa ao fim do expediente"
assert "BlockPos homeAnchor = resident.getHomeAnchor()" in routine, "figurantes só descansam na residência atribuída"
assert "discoverHomeAnchor" not in routine, "não pode existir redescoberta de cama aleatória"

assert 'nbt.putInt("verden_home_x", savedHome.getX())' in entity, "endereço residencial deve persistir no NBT"
PY

# Aura sincronizada; a HUD de magia só aparece com habilidades equipadas.
echo "[checks] HUD de magia e estado sincronizado"
python3 - <<'PY'
from pathlib import Path
client = Path("src/main/java/io/github/lukvi/verdenworld/client/VerdenWorldClient.java").read_text(encoding="utf-8")
payload = Path("src/main/java/io/github/lukvi/verdenworld/network/VerdenAuraPayload.java").read_text(encoding="utf-8")
service = Path("src/main/java/io/github/lukvi/verdenworld/event/AbilityService.java").read_text(encoding="utf-8")
hud = Path("src/main/java/io/github/lukvi/verdenworld/client/MagicHud.java").read_text(encoding="utf-8")
assert "MagicHud.register();" in client and "if (!any) return;" in hud, "HUD de magia só com habilidades equipadas"
assert "ClientPlayNetworking.registerGlobalReceiver(VerdenAuraPayload.ID" in client
assert "maximumAura = AuraHudPolicy.normalizeMaximum(payload.maximum())" in client
assert "currentAura = AuraHudPolicy.normalizeCurrent(payload.current(), maximumAura)" in client
assert "abilityCooldownsPacked = payload.cooldownsPacked();" in client
assert "String slot1, String slot2, String slot3, String slot4, int cooldownsPacked" in payload
assert "equippedAbilityName(equipped, 0)" in service and "equippedAbilityName(equipped, 3)" in service
assert "packCooldownSeconds(state, player, equipped, worldTime)" in service
assert "state.remainingAbilityCooldownTicks(player.getUuid(), equipped.get(slot), worldTime)" in service
print("AuraHudPolicyChecks: Aura, quatro habilidades e recargas continuam sincronizadas.")
PY

# Leviatã: atlas procedural deve corresponder ao modelo e preservar canais RGB.
echo "[checks] Leviatã: textura procedural e atlas"
python3 - <<'PY'
from pathlib import Path
model = Path("src/main/java/io/github/lukvi/verdenworld/client/VerdenLeviathanModel.java").read_text(encoding="utf-8")
texture = Path("src/main/java/io/github/lukvi/verdenworld/client/LeviathanTexture.java").read_text(encoding="utf-8")
renderer = Path("src/main/java/io/github/lukvi/verdenworld/client/VerdenLeviathanRenderer.java").read_text(encoding="utf-8")
entity = Path("src/main/java/io/github/lukvi/verdenworld/entity/VerdenLeviathanEntity.java").read_text(encoding="utf-8")
mod = Path("src/main/java/io/github/lukvi/verdenworld/VerdenWorldMod.java").read_text(encoding="utf-8")
client = Path("src/main/java/io/github/lukvi/verdenworld/client/VerdenWorldClient.java").read_text(encoding="utf-8")
assert "TexturedModelData.of(data, 128, 128)" in model, "atlas do modelo deve ser 128x128"
assert "jaw = head.getChild(\"jaw\")" in model, "mandíbula deve ser vinculada ao modelo"
assert "jaw.pitch = 0.035F" in model, "mandíbula deve possuir animação procedural"
assert "new NativeImage(128, 128, true)" in texture, "textura procedural deve ser 128x128 RGBA"
assert "0xFF000000 | blue << 16 | green << 8 | red" in texture, "NativeImage requer canais empacotados em ABGR"
assert "128x128" in texture, "documentação da textura deve refletir as dimensões reais"
assert "private int waveSurgeCooldown" in entity, "Leviatã precisa limitar a frequência da onda"
assert "isTouchingWater()" in entity, "onda deve depender do ambiente aquático"
assert "ParticleTypes.SPLASH" in entity, "onda deve ter feedback visual próprio de água"
assert "player.takeKnockback(LeviathanSurgePolicy.KNOCKBACK_STRENGTH" in entity, "onda deve afastar o alvo com força centralizada na política"
assert "waveSurgeCooldown = LeviathanSurgePolicy.COOLDOWN_TICKS" in entity, "onda deve usar intervalo de recarga centralizado"

assert "registerTexture(ID, new NativeImageBackedTexture(image))" in texture
assert "LeviathanTexture.register();" in renderer
assert "return LeviathanTexture.ID;" in renderer
assert "EntityModelLayerRegistry.registerModelLayer(VerdenLeviathanModel.LAYER" in client
assert "EntityRendererRegistry.register(VerdenWorldMod.LEVIATHAN, VerdenLeviathanRenderer::new)" in client
assert 'Registry.register(Registries.ENTITY_TYPE, id("leviathan"), LEVIATHAN)' in mod
assert "FabricDefaultAttributeRegistry.register(LEVIATHAN" in mod
assert "extends WaterCreatureEntity" in entity
assert "new ActiveTargetGoal<>(this, PlayerEntity.class, true)" in entity
PY

# Recursos cinematográficos de Lys: JSON válido, rig e animações coerentes.
echo "[checks] Cinemática de Lys: rig, animações e atlas"
python3 - <<'PY'
import json
import struct
from pathlib import Path

geo_path = Path("src/main/resources/assets/verden_world/geo/cinematic/lys.geo.json")
animation_path = Path("src/main/resources/assets/verden_world/animations/cinematic/lys.animation.json")
texture_path = Path("src/main/resources/assets/verden_world/textures/cinematic/lys/lys_base.png")
entity_path = Path("src/main/java/io/github/lukvi/verdenworld/entity/LysCinematicEntity.java")

geometry = json.loads(geo_path.read_text(encoding="utf-8"))
animations = json.loads(animation_path.read_text(encoding="utf-8"))
entity = entity_path.read_text(encoding="utf-8")
bones = {bone["name"] for bone in geometry["minecraft:geometry"][0]["bones"]}
animation_names = set(animations["animations"])
required_animations = {
    "animation.lys.idle", "animation.lys.speaking", "animation.lys.welcome",
    "animation.lys.explain", "animation.lys.empathy", "animation.lys.farewell",
}
assert required_animations <= animation_names, "todas as animações principais de Lys devem existir"
for name in required_animations:
    assert name in entity, f"entidade não referencia a animação {name}"
for animation_name, animation in animations["animations"].items():
    for bone_name in (animation.get("bones") or {}):
        assert bone_name in bones, f"{animation_name} referencia osso inexistente: {bone_name}"

png = texture_path.read_bytes()
assert png[:8] == bytes([137, 80, 78, 71, 13, 10, 26, 10]), "textura de Lys precisa ser PNG válido"
width, height = struct.unpack(">II", png[16:24])
assert (width, height) == (128, 128), f"atlas de Lys deve ser 128x128, encontrado {width}x{height}"
assert len(png) > 128, "atlas de Lys não pode ser vazio/truncado"
PY

# O registro de avanços é uma sequência numerada; IDs duplicados escondem trabalho e
# dificultam retomar o histórico em ciclos automatizados.
echo "[checks] Numeração única do registro de avanços"
python3 - <<'PY'
import re
from pathlib import Path

path = Path("docs/REGISTRO_100_AVANCOS.md")
numbers = []
for line_number, line in enumerate(path.read_text(encoding="utf-8").splitlines(), 1):
    match = re.match(r"^(\d+)\.\s+", line)
    if match:
        numbers.append((int(match.group(1)), line_number))
seen = {}
duplicates = []
for number, line_number in numbers:
    if number in seen:
        duplicates.append((number, seen[number], line_number))
    else:
        seen[number] = line_number
assert not duplicates, f"IDs duplicados no registro: {duplicates}"
assert numbers, "o registro de avanços não pode ficar vazio"
assert all(a[0] < b[0] for a, b in zip(numbers, numbers[1:])), (
    "a numeração do registro deve ser estritamente crescente"
)
print(f"Registro validado: {len(numbers)} avanços, numeração única e crescente.")
PY

# A tela do Grimório pode receber um Tomo sem classes (por exemplo, dados externos
# ausentes). A guarda deve preceder qualquer acesso indexado à lista.
echo "[checks] Estado vazio seguro do Grimório"
python3 - <<'PY'
from pathlib import Path

source = Path("src/main/java/io/github/lukvi/verdenworld/client/GrimoireScreen.java").read_text(encoding="utf-8")
assert source.count("if (entries.isEmpty())") >= 2, "listas vazias não podem ser acessadas por índice"
assert "if (chosen == null) return;" in source, "classe ausente não pode derrubar a tela"
assert "return super.keyPressed(keyCode, scanCode, modifiers);" in source, "Escape precisa continuar fechando a tela"
for key in ("GLFW_KEY_LEFT", "GLFW_KEY_RIGHT", "GLFW_KEY_ENTER", "GLFW_KEY_1", "GLFW_KEY_4"):
    assert key in source, f"atalho de teclado ausente: {key}"
print("GrimoireScreen: estados vazios, Escape e navegação por teclado protegidos.")
PY

# Moradores ambientes podem viver em localidades sem casas prontas; a falta de cama
# não pode impedir o spawn nem congelar suas rotinas diurnas.
echo "[checks] população ambiente sem requisito artificial de moradia"
python3 - <<'PY'
from pathlib import Path

population = Path("src/main/java/io/github/lukvi/verdenworld/event/ResidentPopulationService.java").read_text(encoding="utf-8")
routine = Path("src/main/java/io/github/lukvi/verdenworld/event/ResidentRoutineService.java").read_text(encoding="utf-8")
assert "if (!traveler) ResidentHomeAssignmentService.ensureHome(world, resident, location);" in population
assert "if (!traveler && !ResidentHomeAssignmentService.ensureHome" not in population
assert "resident.discard();" not in population.split(
    "if (!traveler) ResidentHomeAssignmentService.ensureHome(world, resident, location);", 1
)[1].split("if (!world.isSpaceEmpty(resident))", 1)[0], (
    "falha ao encontrar cama não deve descartar o figurante ambiente"
)
assert 'if (!"traveler".equals(resident.getProfileId()))' in routine
assert "&& !ResidentHomeAssignmentService.ensureHome(world, resident, location)) continue;" not in routine
rest = routine.split("if (plan.remainInPlace())", 1)[1].split("// Os destinos variam", 1)[0]
assert "homeAnchor == null ? null" in rest, "morador sem casa deve ser tratado sem endereço"
assert "resident.getNavigation().stop();" in rest, "descanso sem cama deve permanecer seguro no local"
print("ResidentPopulationService/ResidentRoutineService: moradores sem cama continuam ativos.")
PY

# Viajantes da população ambiente também precisam de prazo de permanência.
echo "[checks] viajantes ambientes com partida programada"
python3 - <<'PY'
from pathlib import Path
source = Path("src/main/java/io/github/lukvi/verdenworld/event/ResidentPopulationService.java").read_text(encoding="utf-8")
start = source.index("private static void populateOne")
end = source.index("\n    }", source.index("if (world.spawnEntity(resident))", start))
spawn = source[start:end]
profile = spawn.index("resident.assignProfile(traveler ? ResidentProfile.TRAVELER")
schedule = spawn.index("resident.scheduleTravelerDeparture(world.getTime()", profile)
identity = spawn.index("resident.assignIdentity(location.id)", schedule)
assert profile < schedule < identity, "o prazo deve ser aplicado apenas depois da atribuição do perfil viajante e antes do spawn"
assert "TravelerDeparturePolicy.DEFAULT_LIFETIME_TICKS" in spawn, "viajante ambiente deve reutilizar a duração padrão"
assert "if (traveler) resident.scheduleTravelerDeparture" in spawn, "moradores permanentes não podem receber partida programada"
print("ResidentPopulationService: viajantes ambientes temporários; moradores permanentes preservados.")
PY

# O painel central deve continuar operável sem mouse e tolerar um catálogo RPG vazio.
echo "[checks] navegação por teclado e catálogo vazio do painel /verden"
python3 - <<'PY'
from pathlib import Path

source = Path("src/main/java/io/github/lukvi/verdenworld/client/VerdenPanelScreen.java").read_text(encoding="utf-8")
assert "import org.lwjgl.glfw.GLFW;" in source, "atalhos do painel precisam usar códigos GLFW"
handler = source.find("public boolean keyPressed(")
mouse_handler = source.find("public boolean mouseClicked(", handler)
assert handler >= 0 and mouse_handler > handler, "navegação de teclado deve existir antes do clique"
key_source = source[handler:mouse_handler]
for key in ("GLFW_KEY_ESCAPE", "GLFW_KEY_LEFT", "GLFW_KEY_RIGHT", "GLFW_KEY_TAB",
            "GLFW_KEY_HOME", "GLFW_KEY_END", "GLFW_MOD_SHIFT"):
    assert key in key_source, f"controle de teclado ausente: {key}"
assert "return super.keyPressed(keyCode, scanCode, modifiers);" in key_source, (
    "Escape e teclas não tratadas devem preservar o comportamento padrão da tela"
)
assert "← → abas · Tab percorre · Esc fecha" in source, "a tela deve explicar os atalhos"
click_rpg = source.find("if (activeTab == Tab.RPG)", mouse_handler)
classes = source.find("var classes = new java.util.ArrayList<>(rpgCanon.classes().values());", click_rpg)
empty_guard = source.find("if (classes.isEmpty()) return true;", classes)
indexed_access = source.find("classes.get(", classes)
assert click_rpg >= 0 and empty_guard > classes, "aba RPG deve proteger catálogo vazio"
assert indexed_access < 0 or indexed_access > empty_guard, "a guarda deve anteceder o acesso à classe"
print("VerdenPanelScreen: navegação por teclado e estado vazio validados.")
PY

# A responsável pela taverna de Villaes vende uma refeição já registrada no mod.
echo "[checks] serviço de refeição da taverna"
python3 - <<'PY'
from pathlib import Path

entity = Path("src/main/java/io/github/lukvi/verdenworld/entity/VerdenResidentEntity.java").read_text(encoding="utf-8")
service = Path("src/main/java/io/github/lukvi/verdenworld/event/TavernService.java").read_text(encoding="utf-8")
policy = Path("src/main/java/io/github/lukvi/verdenworld/core/TavernServicePolicy.java").read_text(encoding="utf-8")
assert entity.index("TavernService.tryServeTravelStew") < entity.index("ResidentAidService.tryHelp"), (
    "pedido de refeição deve ser tratado antes da conversa/ajuda genérica"
)
assert '"villaes_tavern_host".equals(profileId)' in policy
assert "TRAVEL_STEW_PRICE = 4" in policy
assert "countMonters(player)" in service and "removeMonters(player, TavernServicePolicy.TRAVEL_STEW_PRICE)" in service
assert "shouldHandleOrder(resident.getProfileId(), player.isSneaking())" in service
assert service.index("shouldHandleOrder(resident.getProfileId(), player.isSneaking())") < service.index("countMonters(player)"), "conversa normal não deve varrer inventário"
assert 'Text.translatable("message.verden_world.tavern.meal_unaffordable"' in service
language = Path("src/main/resources/assets/verden_world/lang/pt_br.json").read_text(encoding="utf-8")
assert '"message.verden_world.tavern.meal_unaffordable":' in language
meal_line = next((line for line in language.splitlines() if '"message.verden_world.tavern.meal_unaffordable":' in line), "")
assert meal_line and "%s" in meal_line, "preço da refeição deve permanecer localizado e parametrizado"
assert "TavernServicePolicy.TRAVEL_STEW_PRICE" in service
assert "offerOrDrop(new ItemStack(VerdenWorldMod.TRAVEL_STEW))" in service
assert "resident.swingHand(Hand.MAIN_HAND)" in service
assert "SoundEvents.ENTITY_VILLAGER_YES" in service
assert "SoundCategory.NEUTRAL, 0.45F, 1.1F" in service
assert service.index("offerOrDrop(new ItemStack(VerdenWorldMod.TRAVEL_STEW))") < service.index("resident.swingHand(Hand.MAIN_HAND)")
assert "canAffordMeal(available, player.getAbilities().creativeMode)" in service
assert "if (!player.getAbilities().creativeMode" in service, "modo criativo não deve pagar moedas"
assert "if (remaining != 0) return false;" in service, "pagamento parcial não pode concluir a compra"
assert "return false;" in service.split("if (!TavernServicePolicy.isTavernHost", 1)[1].split("int available", 1)[0], (
    "outros residentes não podem vender refeições da taverna"
)
print("TavernService: integração com Lina, cobrança integral e entrega do ensopado verificadas.")
PY

# O atlas deve usar o referencial do terreno e indicar a posição atual sem sugerir rota calculada.
echo "[checks] navegação e posição do jogador no atlas"
python3 - <<'PY'
from pathlib import Path

screen = Path("src/main/java/io/github/lukvi/verdenworld/client/gps/GpsScreen.java").read_text(encoding="utf-8")
policy = Path("src/main/java/io/github/lukvi/verdenworld/core/AtlasNavigationPolicy.java").read_text(encoding="utf-8")
assert "GpsUi.arrow(context" in screen, "o mapa deve desenhar a posição do jogador"
assert "client.world.getRegistryKey() == World.OVERWORLD" in screen, (
    "não projetar a posição de outras dimensões no mapa de Verden"
)
for token in ("Math.hypot", "Math.atan2", "Double.isFinite"):
    assert token in policy, f"política cartográfica incompleta: {token}"
print("GpsScreen: posição, rumo e distância verificados.")
PY

# Residentes nomeados e a responsável pela taverna também preservam a rotina
# quando ainda não existe uma cama atribuída; o descanso fica no local seguro.
echo "[checks] rotinas nomeadas sem moradia atribuída"
python3 - <<'PY'
from pathlib import Path

source = Path("src/main/java/io/github/lukvi/verdenworld/event/ResidentRoutineService.java").read_text(encoding="utf-8")
assert "if (!ResidentHomeAssignmentService.ensureHome(world, resident, flerin)) continue;" not in source, (
    "a descoberta de cama não pode bloquear toda a rotina dos residentes de Flerin"
)
assert "if (!ResidentHomeAssignmentService.ensureHome(world, resident, villaes)) continue;" not in source, (
    "a falta de cama não pode impedir Lina de trabalhar na taverna"
)
assert 'String restKey = "rest_without_home:" + activity.name();' in source, (
    "rotina de Flerin precisa de destino estável para descanso sem cama"
)
assert 'resident.updateRoutineDestination("rest_without_home:" + activity.name());' in source, (
    "rotina de Villaes precisa de destino estável para descanso sem cama"
)
assert source.count("resident.performRoutineActivity(activity);") >= 4, (
    "trabalho/social e descanso devem continuar acionando atividades"
)
villaes_start = source.index("private static void tickVillaes")
villaes_end = source.index("private static void tickNagdaarPatrols", villaes_start)
villaes_routine = source[villaes_start:villaes_end]
arrival = villaes_routine.index("if (distance <= 4.0)")
production = villaes_routine.index("ResidentWorkshopService.tryProduce(world, resident);", arrival)
activity = villaes_routine.index("resident.performRoutineActivity(activity);", production)
assert arrival < production < activity, (
    "Lina deve tentar produzir ao chegar à taverna, antes da animação de trabalho"
)
assert "if (activity == DailyRoutine.Activity.WORK)" in villaes_routine, (
    "a produção não deve ser disparada durante descanso ou convívio"
)
panel = Path("src/main/java/io/github/lukvi/verdenworld/client/VerdenPanelScreen.java").read_text(encoding="utf-8")
kitchen = panel.split("private void renderKitchen", 1)[1].split("private void drawAction", 1)[0]
assert "Lina: agache e interaja para pedir ensopado (4 Mønters)." in kitchen
assert "Insumos da taverna: tigela, carne assada, cenoura e batata." in kitchen
assert "PANEL_W - 44" in kitchen, "instruções de cozinha devem respeitar a largura do painel"
for recipe_line in ("Base: tigela + ingrediente principal + cenoura + batata.",
                    "Carnes e peixes: boi, frango, coelho, porco, carneiro, bacalhau, salmão e peixe tropical.",
                    "Opções vegetais: beterraba, cenoura e batata; ou batata assada, beterraba e cenoura.",
                    "Receitas de gameplay · preparo na bancada de trabalho."):
    assert f'textRenderer.trimToWidth("{recipe_line}", PANEL_W - 44)' in kitchen, (
        f"linha culinária deve ser limitada à largura do painel: {recipe_line}"
    )
routine_offsets = source[source.index("private static int[] destinationOffset"):]
assert 'case "bakery" -> new int[]{100, -98};' in routine_offsets
assert 'case "fields" -> new int[]{260, 190};' in routine_offsets
assert 'case "workshop" -> new int[]{-300, -100};' in routine_offsets
life = panel.split("private void renderLife", 1)[1].split("private void renderWorld", 1)[0]
assert "Ofícios de Flerin:" in life and "PANEL_W - 44" in life
assert "Ivo · tábuas, mesas, banquetas e caixotes." in life, (
    "painel deve listar todos os produtos atuais do carpinteiro"
)
print("ResidentRoutineService: residentes nomeados e Lina continuam ativos sem cama.")
print("VillaesWorkshopRoutineChecks: a chegada ao trabalho aciona a produção física.")
PY

# Residentes: a responsável pela taverna tem gesto próprio, sem alterar a passada.
echo "[checks] residentes: saudação de Lina"
python3 - <<'PY'
from pathlib import Path

model = Path("src/main/java/io/github/lukvi/verdenworld/client/VerdenResidentModel.java").read_text(encoding="utf-8")
assert "ResidentProfile.VILLAES_TAVERN_HOST.id().equals(entity.getProfileId())" in model
assert "&& walk < 0.15F" in model, "a saudação deve ceder à animação de caminhada"
assert "float greeting = animationProgress * 0.055F;" in model
assert "rightArm.roll = -0.28F" in model and "rightArm.yaw = MathHelper.sin(greeting * 0.7F)" in model
assert "rightArm.yaw = 0.0F;" in model and "rightArm.roll = 0.0F;" in model, (
    "os eixos devem ser redefinidos a cada quadro para não acumular pose"
)
print("VerdenResidentModel: saudação exclusiva de Lina validada.")
PY

# Lina usa uma textura pixel art própria, distinta da pele genérica dos figurantes.
echo "[checks] residentes: textura exclusiva de Lina"
python3 - <<'PY'
from pathlib import Path

texture = Path("src/main/java/io/github/lukvi/verdenworld/client/LinaTexture.java").read_text(encoding="utf-8")
profile = Path("src/main/java/io/github/lukvi/verdenworld/entity/ResidentProfile.java").read_text(encoding="utf-8")
client = Path("src/main/java/io/github/lukvi/verdenworld/client/VerdenWorldClient.java").read_text(encoding="utf-8")
model = Path("src/main/java/io/github/lukvi/verdenworld/client/VerdenResidentModel.java").read_text(encoding="utf-8")
assert "new NativeImage(64, 64, true)" in texture
assert "lina_procedural" in texture
for color in ("teal", "ochre", "cream", "copper", "hairLight"):
    assert f"int {color} =" in texture, f"paleta de Lina sem {color}"
assert '"villaes_tavern_host", "Lina", VerdenWorldMod.id("textures/entity/residents/lina_procedural")' in profile
assert "LinaTexture.register();" in client
assert "ClientLifecycleEvents.CLIENT_STARTED.register(client -> {" in client, "texturas devem aguardar o cliente iniciar"
texture_startup = client.split("ClientLifecycleEvents.CLIENT_STARTED.register(client -> {", 1)[1].split("});", 1)[0]
for registration in ("NagdaarPatrolTexture.register();", "MarketVendorTexture.register();", "LinaTexture.register();", "TavernTableTexture.register();", "TavernStoolTexture.register();"):
    assert registration in texture_startup, f"registro OpenGL fora do evento seguro: {registration}"
assert "boolean tavernHost = ResidentProfile.VILLAES_TAVERN_HOST.id().equals(entity.getProfileId());" in model
assert "vendorCap.visible = vendor || tavernHost;" in model
assert "vendorApron.visible = vendor || tavernHost;" in model
print("LinaTexture: atlas 64x64, paleta própria, perfil e registro cliente validados.")
PY

# A introdução oferece efeitos isolados e controle de áudio por mouse e teclado.
echo "[checks] introdução: áudio acessível e eventos próprios"
python3 - <<'PY'
from pathlib import Path
import json

screen = Path("src/main/java/io/github/lukvi/verdenworld/client/VerdenIntroductionScreen.java").read_text(encoding="utf-8")
sounds_class = Path("src/main/java/io/github/lukvi/verdenworld/sound/VerdenIntroductionSounds.java").read_text(encoding="utf-8")
sounds = json.loads(Path("src/main/resources/assets/verden_world/sounds.json").read_text(encoding="utf-8"))
pt = json.loads(Path("src/main/resources/assets/verden_world/lang/pt_br.json").read_text(encoding="utf-8"))
en = json.loads(Path("src/main/resources/assets/verden_world/lang/en_us.json").read_text(encoding="utf-8"))
assert "private static boolean soundEnabled = true;" in screen
assert "GLFW.GLFW_KEY_M" in screen
mute_key = screen.split("if (keyCode == GLFW.GLFW_KEY_M)", 1)[1].split("if (keyCode == GLFW.GLFW_KEY_ESCAPE)", 1)[0]
assert "else {\n                stopActiveSound();\n            }" in mute_key, "atalho M deve interromper o áudio ativo ao silenciar"
assert 'tr("introduction.verden.accessibility.sound_on")' in screen and 'tr("introduction.verden.accessibility.sound_off")' in screen
assert 'tr("introduction.verden.accessibility.captions_on")' in screen and 'tr("introduction.verden.accessibility.captions_off")' in screen, "legendas de som sem controle localizado"
assert 'renderSoundCaption(context)' in screen and 'GLFW.GLFW_KEY_C' in screen, "legendas de som sem renderização ou atalho"
for key in ("caption.city", "caption.transition", "caption.hall", "caption.arrival"):
    assert f"introduction.verden.{key}" in pt and f"introduction.verden.{key}" in en, f"legenda ausente em PT/EN: {key}"
assert "if (!soundEnabled) return;" in screen
assert "stopActiveSound();" in screen
assert "getSoundManager().stopSounds(" in screen and "activeSound.getId(), SoundCategory.MASTER" in screen
assert "PositionedSoundInstance.master(sound, pitch, 0.28F)" in screen
assert "VerdenIntroductionSounds.register();" in Path("src/main/java/io/github/lukvi/verdenworld/VerdenWorldMod.java").read_text(encoding="utf-8")
for cue, vanilla in {
    "intro_city_cue": "minecraft:block.note_block.harp",
    "intro_transition_cue": "minecraft:block.beacon.deactivate",
    "intro_hall_cue": "minecraft:block.amethyst_block.chime",
    "intro_arrival_cue": "minecraft:block.beacon.activate",
}.items():
    assert cue in sounds_class and cue in sounds, f"evento não registrado: {cue}"
    assert sounds[cue]["sounds"][0]["name"] == vanilla, f"mapeamento incorreto: {cue}"
assert 'tr("introduction.verden.hint.choices")' in screen, "atalhos de acessibilidade devem aparecer nas instruções localizadas"
print("VerdenIntroductionScreen: áudio acessível, eventos isolados e sons registrados.")
PY
 
# A patrulha de Nagdaar tem identidade visual pixel art própria.
echo "[checks] patrulha: textura procedural dedicada"
python3 - <<'PY'
from pathlib import Path

profile = Path("src/main/java/io/github/lukvi/verdenworld/entity/ResidentProfile.java").read_text(encoding="utf-8")
client = Path("src/main/java/io/github/lukvi/verdenworld/client/VerdenWorldClient.java").read_text(encoding="utf-8")
texture = Path("src/main/java/io/github/lukvi/verdenworld/client/NagdaarPatrolTexture.java").read_text(encoding="utf-8")
assert 'nagdaar_patrol_procedural' in profile
assert "NagdaarPatrolTexture.register();" in client
assert "Identifier.of(" in texture and '"verden_world", "textures/entity/residents/nagdaar_patrol_procedural"' in texture
assert 'VerdenWorldMod.id("textures/entity/residents/nagdaar_patrol_procedural")' in profile
assert "new NativeImage(64, 64, true)" in texture
assert "NativeImageBackedTexture(image)" in texture
assert "fill(image, 16, 16, 40, 32, moss)" in texture, "UV completo do tronco"
assert "fill(image, 40, 16, 56, 32, moss)" in texture, "UV completo do braço direito"
model = Path("src/main/java/io/github/lukvi/verdenworld/client/VerdenResidentModel.java").read_text(encoding="utf-8")
assert 'addChild("patrol_shield"' in model and 'addChild("patrol_spear"' in model
assert "cuboid(-3.0F, -4.0F, -1.0F, 6.0F, 8.0F, 1.0F)" in model
assert "uv(56, 48)" in model, "lança deve usar UV dentro da textura 64×64"
assert "patrolShield.visible = patrol;" in model and "patrolSpear.visible = patrol;" in model

for material in ("iron", "moss", "brass", "leather", "boot"):
    assert "int " + material + " =" in texture, f"paleta ausente: {material}"
assert "PlayerEntityModel" not in texture
print("NagdaarPatrolTexture: pixel art próprio e registro no cliente validados.")
PY

 
# O comerciante usa textura pixel art procedural e acessórios cúbicos próprios.
echo "[checks] mercador: textura e modelo cúbicos dedicados"
python3 - <<'PY'
from pathlib import Path
profile = Path("src/main/java/io/github/lukvi/verdenworld/entity/ResidentProfile.java").read_text(encoding="utf-8")
client = Path("src/main/java/io/github/lukvi/verdenworld/client/VerdenWorldClient.java").read_text(encoding="utf-8")
texture = Path("src/main/java/io/github/lukvi/verdenworld/client/MarketVendorTexture.java").read_text(encoding="utf-8")
model = Path("src/main/java/io/github/lukvi/verdenworld/client/VerdenResidentModel.java").read_text(encoding="utf-8")
assert 'textures/entity/residents/market_vendor_procedural' in profile
assert "MarketVendorTexture.register();" in client
assert "new NativeImage(64, 64, true)" in texture
assert "NativeImageBackedTexture(image)" in texture
assert 'Identifier.of(' in texture and '"verden_world", "textures/entity/residents/market_vendor_procedural"' in texture
assert 'head.addChild("vendor_cap"' in model and 'body.addChild("vendor_apron"' in model
assert ".uv(32, 0)" in model and ".uv(48, 48)" in model, "gorro deve usar UVs de sobrecamada próprios"
assert 'vendor_apron", ModelPartBuilder.create().uv(0, 32)' in model, "avental 3D deve usar UV reservado"
assert "fill(image, 0, 32, 14, 52, canvas)" in texture, "avental deve ter pixels na região UV reservada"
assert "fill(image, 32, 0, 60, 16, umber)" in texture and "fill(image, 48, 48, 64, 60, canvas)" in texture, "UVs do gorro precisam de pixels próprios"
assert "vendorCap.visible = vendor || tavernHost;" in model and "vendorApron.visible = vendor || tavernHost;" in model
assert 'boolean tavernHost = ResidentProfile.VILLAES_TAVERN_HOST.id().equals(entity.getProfileId());' in model
for material in ("canvas", "umber", "brass", "cream", "leather"):
    assert "int " + material + " =" in texture, f"paleta ausente: {material}"
print("MarketVendorTexture: textura própria, acessórios e visibilidade condicional OK.")
PY


# Residentes em convívio reconhecem visitantes próximos quando não há outro morador.
echo "[checks] rotina social: foco alternativo no jogador"
python3 - <<'PY'
from pathlib import Path
source = Path("src/main/java/io/github/lukvi/verdenworld/entity/VerdenResidentEntity.java").read_text(encoding="utf-8")
social = source[source.index('if (activity == DailyRoutine.Activity.SOCIAL)'):source.index('if (activity == DailyRoutine.Activity.SHOPPING)')]
assert "if (neighbor != null)" in social
assert "getWorld().getPlayers().stream()" in social
assert ".filter(player -> !player.isSpectator()" in social
assert "squaredDistanceTo(player) <= 49.0D" in social
assert "&& canSee(player)" in social
assert "getLookControl().lookAt(nearbyPlayer, 25.0F, 25.0F)" in social
print("Resident social focus: moradores, jogadores e espectadores tratados corretamente.")
PY
# Mobiliário urbano: jardineira de Verden usa geometria, colisão e texturas próprias.
echo "[checks] mobiliário: jardineira cúbica e pixel art"
python3 - <<'PY'
from pathlib import Path
import json, struct
root = Path("src/main/resources")
model = json.loads((root / "assets/verden_world/models/block/verden_planter.json").read_text(encoding="utf-8"))
state = json.loads((root / "assets/verden_world/blockstates/verden_planter.json").read_text(encoding="utf-8"))
item = json.loads((root / "assets/verden_world/models/item/verden_planter.json").read_text(encoding="utf-8"))
recipe = json.loads((root / "data/verden_world/recipe/verden_planter.json").read_text(encoding="utf-8"))
loot = json.loads((root / "data/verden_world/loot_table/blocks/verden_planter.json").read_text(encoding="utf-8"))
java = Path("src/main/java/io/github/lukvi/verdenworld/block/VerdenPlanterBlock.java").read_text(encoding="utf-8")
registry = Path("src/main/java/io/github/lukvi/verdenworld/VerdenWorldMod.java").read_text(encoding="utf-8")
lang = json.loads((root / "assets/verden_world/lang/pt_br.json").read_text(encoding="utf-8"))
for name in ("planter", "planter_foliage"):
    data = (root / f"assets/verden_world/textures/block/verden_{name}.png").read_bytes()
    assert data[:8] == b"\x89PNG\r\n\x1a\n", f"PNG inválido: {name}"
    assert struct.unpack(">II", data[16:24]) == (16, 16), f"textura {name} deve ser 16x16"
assert model["textures"]["pot"] == "verden_world:block/verden_planter"
assert model["textures"]["foliage"] == "verden_world:block/verden_planter_foliage"
assert len(model["elements"]) >= 5
assert state["variants"][""]["model"] == "verden_world:block/verden_planter"
assert item["parent"] == "verden_world:block/verden_planter"
assert recipe["result"]["id"] == "verden_world:verden_planter"
assert loot["pools"][0]["entries"][0]["name"] == "verden_world:verden_planter"
assert "VoxelShapes.union" in java and "getCollisionShape" in java and "getOutlineShape" in java
assert "VerdenPlanterBlock" in registry and 'id("verden_planter")' in registry
assert "entries.add(VERDEN_PLANTER_ITEM)" in registry
assert lang["block.verden_world.verden_planter"] == "Jardineira de Verden"
print("VerdenPlanter: geometria, colisão, receita, loot, registro e duas texturas 16x16 OK.")
PY
# A mesa da taverna usa geometria, colisão, textura e loot próprios do mod.
echo "[checks] Villaes: mesa modular própria da taverna"
python3 - <<'PY'
from pathlib import Path
import json

root = Path("src/main/resources")
block = Path("src/main/java/io/github/lukvi/verdenworld/block/TavernTableBlock.java").read_text(encoding="utf-8")
texture = Path("src/main/java/io/github/lukvi/verdenworld/client/TavernTableTexture.java").read_text(encoding="utf-8")
client = Path("src/main/java/io/github/lukvi/verdenworld/client/VerdenWorldClient.java").read_text(encoding="utf-8")
registry = Path("src/main/java/io/github/lukvi/verdenworld/VerdenWorldMod.java").read_text(encoding="utf-8")
structures = Path("src/main/java/io/github/lukvi/verdenworld/world/House.java").read_text(encoding="utf-8")
model = json.loads((root / "assets/verden_world/models/block/tavern_table.json").read_text(encoding="utf-8"))
state = json.loads((root / "assets/verden_world/blockstates/tavern_table.json").read_text(encoding="utf-8"))
item = json.loads((root / "assets/verden_world/models/item/tavern_table.json").read_text(encoding="utf-8"))
recipe = json.loads((root / "data/verden_world/recipe/tavern_table.json").read_text(encoding="utf-8"))
loot = json.loads((root / "data/verden_world/loot_table/blocks/tavern_table.json").read_text(encoding="utf-8"))
for locale in ("pt_br", "en_us"):
    language = json.loads((root / f"assets/verden_world/lang/{locale}.json").read_text(encoding="utf-8"))
    assert "block.verden_world.tavern_table" in language, f"mesa sem tradução: {locale}"
assert "getOutlineShape" in block and "getCollisionShape" in block and "VoxelShapes.union" in block
assert "new NativeImage(32, 32, true)" in texture and "tavern_table_procedural" in texture
assert "TavernTableTexture.register();" in client
assert "TavernTableBlock" in registry and 'id("tavern_table")' in registry
assert "entries.add(TAVERN_TABLE_ITEM)" in registry
assert state["variants"][""]["model"] == "verden_world:block/tavern_table"
assert item["parent"] == "verden_world:block/tavern_table"
assert len(model["elements"]) >= 2
assert model["textures"]["wood"] == "verden_world:block/tavern_table_procedural"
assert recipe["result"]["id"] == "verden_world:tavern_table" and recipe["result"]["count"] == 3
assert loot["pools"][0]["entries"][0]["name"] == "verden_world:tavern_table"
assert '"verden_world:tavern_table"' in structures, "as tavernas das vilas usam a mesa própria"
print("TavernTable: modelo cúbico, textura procedural, colisão, receita, loot e posicionamento OK.")
PY

# As banquetas substituem assentos genéricos no interior da taverna.
echo "[checks] Villaes: banquetas cúbicas próprias"
python3 - <<'PY'
from pathlib import Path
import json

root = Path("src/main/resources")
block = Path("src/main/java/io/github/lukvi/verdenworld/block/TavernStoolBlock.java").read_text(encoding="utf-8")
texture = Path("src/main/java/io/github/lukvi/verdenworld/client/TavernStoolTexture.java").read_text(encoding="utf-8")
client = Path("src/main/java/io/github/lukvi/verdenworld/client/VerdenWorldClient.java").read_text(encoding="utf-8")
registry = Path("src/main/java/io/github/lukvi/verdenworld/VerdenWorldMod.java").read_text(encoding="utf-8")
structures = Path("src/main/java/io/github/lukvi/verdenworld/world/House.java").read_text(encoding="utf-8")
model = json.loads((root / "assets/verden_world/models/block/tavern_stool.json").read_text(encoding="utf-8"))
state = json.loads((root / "assets/verden_world/blockstates/tavern_stool.json").read_text(encoding="utf-8"))
item = json.loads((root / "assets/verden_world/models/item/tavern_stool.json").read_text(encoding="utf-8"))
recipe = json.loads((root / "data/verden_world/recipe/tavern_stool.json").read_text(encoding="utf-8"))
loot = json.loads((root / "data/verden_world/loot_table/blocks/tavern_stool.json").read_text(encoding="utf-8"))
for locale in ("pt_br", "en_us"):
    language = json.loads((root / f"assets/verden_world/lang/{locale}.json").read_text(encoding="utf-8"))
    assert "block.verden_world.tavern_stool" in language, f"banqueta sem tradução: {locale}"
assert "VoxelShapes.union" in block and "getCollisionShape" in block
assert "new NativeImage(32, 32, true)" in texture and "tavern_stool_procedural" in texture
assert "TavernStoolTexture.register();" in client
assert "TavernStoolBlock" in registry and 'id("tavern_stool")' in registry
assert "entries.add(TAVERN_STOOL_ITEM)" in registry
assert state["variants"][""]["model"] == "verden_world:block/tavern_stool"
assert item["parent"] == "verden_world:block/tavern_stool"
assert len(model["elements"]) == 5, "banqueta precisa de tampo e quatro pernas"
assert model["textures"]["wood"] == "verden_world:block/tavern_stool_procedural"
assert recipe["result"]["id"] == "verden_world:tavern_stool" and recipe["result"]["count"] == 2
assert loot["pools"][0]["entries"][0]["name"] == "verden_world:tavern_stool"
assert '"verden_world:tavern_stool"' in structures, "as tavernas das vilas usam as banquetas próprias"
print("TavernStool: cinco partes cúbicas, textura procedural, colisão, receita, loot e posicionamento OK.")
PY

# Banquetas próprias precisam permitir sentar, bloquear assento ocupado e liberar a entidade ao levantar.
echo "[checks] banqueta: interação de sentar e ciclo de vida do assento"
python3 - <<'PY'
from pathlib import Path
block = Path("src/main/java/io/github/lukvi/verdenworld/block/TavernStoolBlock.java").read_text(encoding="utf-8")
entity = Path("src/main/java/io/github/lukvi/verdenworld/entity/TavernSeatEntity.java").read_text(encoding="utf-8")
registry = Path("src/main/java/io/github/lukvi/verdenworld/VerdenWorldMod.java").read_text(encoding="utf-8")
client = Path("src/main/java/io/github/lukvi/verdenworld/client/VerdenWorldClient.java").read_text(encoding="utf-8")
renderer = Path("src/main/java/io/github/lukvi/verdenworld/client/TavernSeatRenderer.java").read_text(encoding="utf-8")
assert "ActionResult onUse(" in block and "player.startRiding(seat, true)" in block
assert "entity instanceof TavernSeatEntity && entity.hasPassengers()" in block
assert "player.sendMessage(Text.translatable(\"message.verden_world.tavern_stool.occupied\"), true)" in block
pt = Path("src/main/resources/assets/verden_world/lang/pt_br.json").read_text(encoding="utf-8")
en = Path("src/main/resources/assets/verden_world/lang/en_us.json").read_text(encoding="utf-8")
assert "message.verden_world.tavern_stool.occupied" in pt and "Este assento já está ocupado." in pt
assert "message.verden_world.tavern_stool.occupied" in en and "This seat is already occupied." in en
assert "pos.getX() + 0.35D" in block and "pos.getX() + 0.65D" in block
assert "pos.getZ() + 0.35D" in block and "pos.getZ() + 0.65D" in block
assert "VerdenWorldMod.TAVERN_SEAT.create(serverWorld)" in block
assert "getPassengerList().isEmpty()" in entity and "discard();" in entity
assert "getBlockState(getBlockPos())" in entity and "TAVERN_STOOL" in entity
assert "Registry.register(Registries.ENTITY_TYPE, id(\"tavern_seat\"), TAVERN_SEAT)" in registry
assert "EntityRendererRegistry.register(VerdenWorldMod.TAVERN_SEAT, TavernSeatRenderer::new)" in client
assert "extends EntityRenderer<TavernSeatEntity>" in renderer
print("TavernStoolSeatChecks: interação, exclusão de ocupação dupla, montagem e limpeza do assento OK.")
PY

# O CI deve propagar falhas de compilação mesmo quando o log passa por tee.
echo "[checks] build: pipeline propaga falhas do Gradle"
python3 - <<'PY'
from pathlib import Path
workflow = Path(".github/workflows/build.yml").read_text(encoding="utf-8")
ability = Path("src/main/java/io/github/lukvi/verdenworld/event/AbilityService.java").read_text(encoding="utf-8")
leviathan = Path("src/main/java/io/github/lukvi/verdenworld/entity/VerdenLeviathanEntity.java").read_text(encoding="utf-8")
road = Path("src/main/java/io/github/lukvi/verdenworld/event/RoadEncounterService.java").read_text(encoding="utf-8")
assert "set -o pipefail" in workflow, "Gradle failure must not be hidden by tee"
assert "net.minecraft.entity.mob.Monster" in ability
assert "living instanceof Monster" in ability
assert "net.minecraft.entity.mob.Hostile;" not in ability
assert "canBreatheInWater()" not in leviathan, "WaterCreatureEntity already implements underwater breathing"
assert "import io.github.lukvi.verdenworld.core.TravelerDeparturePolicy;" in road
assert "TravelerDeparturePolicy.DEFAULT_LIFETIME_TICKS" in road
print("BuildPipelineChecks: erros de compilação identificados e falhas do Gradle propagadas.")
PY
# A folhagem da jardineira usa alpha e precisa da camada cutout no cliente.
echo "[checks] jardineira: camada de renderização transparente"
python3 - <<'PY'
from pathlib import Path
client = Path("src/main/java/io/github/lukvi/verdenworld/client/VerdenWorldClient.java").read_text(encoding="utf-8")
block = Path("src/main/java/io/github/lukvi/verdenworld/block/VerdenPlanterBlock.java").read_text(encoding="utf-8")
texture = Path("src/main/resources/assets/verden_world/textures/block/verden_planter_foliage.png").read_bytes()
assert "BlockRenderLayerMap.INSTANCE.putBlock(VerdenWorldMod.VERDEN_PLANTER, RenderLayer.getCutout())" in client
assert "net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap" in client
assert "net.minecraft.client.render.RenderLayer" in client
assert texture.startswith(bytes.fromhex("89504e470d0a1a0a")), "textura da folhagem não é um PNG válido"
assert "getCollisionShape" in block, "folhagem não deve criar colisão invisível"
print("VerdenPlanterRenderChecks: alpha e camada cutout registrados no cliente.")
PY

# Moradores não devem reservar simultaneamente o mesmo bloco de aproximação de cama.
echo "[checks] descanso: aproximações de cama sem ocupação duplicada"
python3 - <<'PY'
from pathlib import Path
source = Path("src/main/java/io/github/lukvi/verdenworld/event/ResidentRoutineService.java").read_text(encoding="utf-8")
assert "private static boolean isBedApproachOccupied" in source
occupied = source.split("private static boolean isBedApproachOccupied", 1)[1].split("private static boolean hasAdjacentBed", 1)[0]
assert "new Box(approach)" in occupied
assert "candidate != resident" in occupied and "candidate.isAlive()" in occupied
assert "world.getChunkManager().isChunkLoaded" in occupied, "não consultar bloco/entidade em chunk descarregado"
cache = source.split("private static BlockPos findNearestBedApproach", 1)[1].split("private static boolean isBedApproachOccupied", 1)[0]
assert "!isBedApproachOccupied(world, resident, approach)" in cache, "cache precisa invalidar destino ocupado"
scan = source.split("private static BlockPos scanNearestBedApproach", 1)[1].split("private static BlockPos findNearestWorkstationApproach", 1)[0]
assert "approach != null && !isBedApproachOccupied(world, resident, approach)" in scan
print("ResidentBedApproachChecks: posições de descanso exclusivas, cache revalidado e chunks seguros.")
PY
# Mønter precisa de arte própria, não de um recorte do atlas provisório.
echo "[checks] moeda: textura pixel art e modelo próprios"
python3 - <<'PY'
import json, struct
from pathlib import Path
root = Path("src/main/resources")
model = json.loads((root / "assets/verden_world/models/item/monter.json").read_text(encoding="utf-8"))
texture = (root / "assets/verden_world/textures/item/monter.png").read_bytes()
assert texture.startswith(bytes.fromhex("89504e470d0a1a0a")), "textura Mønter não é PNG"
assert struct.unpack(">II", texture[16:24]) == (16, 16), "ícone Mønter deve ser pixel art 16x16"
assert model["textures"]["layer0"] == "verden_world:item/monter"
assert model["textures"]["particle"] == "verden_world:item/monter"
assert "verden_items" not in json.dumps(model), "moeda não deve depender do atlas provisório"
for face in ("north", "south"):
    assert model["elements"][0]["faces"][face]["uv"] == [0, 0, 16, 16]
print("MonterAssetChecks: textura dourada própria 16x16 e modelo com UV completo.")
PY


echo "[checks] oficina da taverna: receita física de quatro ingredientes"
python3 - <<'PY'
from pathlib import Path
policy = Path("src/main/java/io/github/lukvi/verdenworld/core/WorkshopProductionPolicy.java").read_text(encoding="utf-8")
service = Path("src/main/java/io/github/lukvi/verdenworld/event/ResidentWorkshopService.java").read_text(encoding="utf-8")
tests = Path("src/test/java/io/github/lukvi/verdenworld/core/WorkshopProductionPolicyChecks.java").read_text(encoding="utf-8")
recipe = Path("src/main/resources/data/verden_world/recipe/travel_stew.json").read_text(encoding="utf-8")
assert '"villaes_tavern_host"' in policy and '"verden_world:travel_stew"' in policy
assert 'new Ingredient("minecraft:bowl", 1)' in policy
assert 'new Ingredient("minecraft:carrot", 1)' in policy
assert 'new Ingredient("minecraft:potato", 1)' in policy
assert 'new Recipe("villaes_tavern_host", "minecraft:smoker"' in policy
assert "for (WorkshopProductionPolicy.Ingredient ingredient : recipe.inputs())" in service
assert "restoreStorage(storage, before);" in service
assert '"minecraft:cooked_beef"' in recipe and '"minecraft:bowl"' in recipe
assert '"minecraft:carrot"' in recipe and '"minecraft:potato"' in recipe
assert "tavernStew.inputs().size() == 4" in tests
print("TavernWorkshopChecks: produção multi-insumo e receita de ensopado conectadas.")
PY


echo "[checks] economia regional: liquidação diária persistente e pedidos ligados ao estoque real"
python3 - <<'PY'
from pathlib import Path
state = Path("src/main/java/io/github/lukvi/verdenworld/player/PlayerProgressState.java").read_text(encoding="utf-8")
service = Path("src/main/java/io/github/lukvi/verdenworld/event/RegionalEconomyService.java").read_text(encoding="utf-8")
mod = Path("src/main/java/io/github/lukvi/verdenworld/VerdenWorldMod.java").read_text(encoding="utf-8")
requests = Path("src/main/java/io/github/lukvi/verdenworld/event/CommunityRequestService.java").read_text(encoding="utf-8")
assert "settleMarketStock(" in state and "last_regional_economy_day" in state
assert "previousKey" in state and "dailyDelta" in state
assert "RegionalEconomyService.register()" in mod
assert "state.settleMarketStock(" in service
assert "location.isSettlement()" in service
assert "state.marketStock(normalizedRegion, quote.itemId(), day, quote.stock())" in requests
print("RegionalEconomyIntegrationChecks: OK")
PY


# Atendimento da taverna: todas as mensagens devem respeitar o idioma do jogador.
echo "[checks] taverna: mensagens localizadas em português e inglês"
python3 - <<'PY'
import json
from pathlib import Path
source = Path("src/main/java/io/github/lukvi/verdenworld/event/TavernService.java").read_text(encoding="utf-8")
keys = (
    "message.verden_world.tavern.meal_unaffordable",
    "message.verden_world.tavern.payment_failed",
    "message.verden_world.tavern.meal_served",
)
assert "Text.literal(" not in source, "atendimento não deve fixar mensagens em português"
for locale in ("pt_br", "en_us"):
    language = json.loads(Path(f"src/main/resources/assets/verden_world/lang/{locale}.json").read_text(encoding="utf-8"))
    for key in keys:
        assert key in language and language[key].strip(), f"tradução ausente: {locale}/{key}"
    assert language[keys[0]].count("%s") == 1, f"preço deve possuir um único marcador: {locale}"
for key in keys:
    assert f'Text.translatable("{key}"' in source, f"mensagem sem Text.translatable: {key}"
assert "TavernServicePolicy.TRAVEL_STEW_PRICE" in source, "o preço deve continuar vindo da política central"
print("TavernLocalizationChecks: três mensagens e preço dinâmico localizados nos dois idiomas.")
PY



# Diálogos contextuais de residentes devem ser traduzidos pelo idioma do jogador.
echo "[checks] residentes: diálogos contextuais e marcos de afinidade localizados"
python3 - <<'PY'
import json
from pathlib import Path
source = Path("src/main/java/io/github/lukvi/verdenworld/event/ResidentConversationService.java").read_text(encoding="utf-8")
keys = [
    "identity", "injured", "travel_event", "local_rumor", "carried_rumor",
    "weather.thunder", "weather.rain", "weather.night", "weather.day",
]
keys += [f"relationship.{profile}.{milestone}" for profile in ("amalia", "tomas", "ivo", "generic") for milestone in (5, 10, 25, 50, 100)]
for locale in ("pt_br", "en_us"):
    language = json.loads(Path(f"src/main/resources/assets/verden_world/lang/{locale}.json").read_text(encoding="utf-8"))
    for suffix in keys:
        key = "message.verden_world.resident." + suffix
        assert language.get(key), f"tradução ausente: {locale}/{key}"

greeting_profiles = ("amalia", "tomas", "ivo", "villaes_tavern_host", "local_warm", "local_brief", "local_curious", "local_cautious", "local", "nagdaar_patrol", "market_vendor", "traveler")
for locale in ("pt_br", "en_us"):
    language = json.loads(Path(f"src/main/resources/assets/verden_world/lang/{locale}.json").read_text(encoding="utf-8"))
    for profile in greeting_profiles:
        for kind in ("first", "familiar"):
            key = f"dialogue.verden_world.resident.{profile}.{kind}"
            assert language.get(key) and "%s" in language[key], f"saudação ausente ou sem nome: {locale}/{key}"
assert "greetingKey(profile.id(), affinity >= 3)" in source
assert "Text.translatable(greetingKey, profile.displayName())" in source
assert 'Text.literal("Raça:' not in source
assert "Levei um ferimento" not in source
assert "movimentação nas estradas" not in source
assert 'String rumor =' not in source
assert "Text.translatable(milestone)" in source
assert "Text.translatable(rumorKey" in source
assert "nearestLocation(\n                resident.getBlockX(), resident.getBlockZ())" in source, "rumores devem usar a região do residente"
assert "localObservation(" in source and "Text.translatable(observation, profile.displayName())" in source
print("ResidentDialogueLocalizationChecks: 53 chaves em PT-BR/EN-US, incluindo saudações, clima, rumores e marcos de afinidade.")
PY

# A descarga do Leviatã só pode ocorrer na água, com alvo jogador, alcance e recarga válidos.
echo "[checks] Leviatã: política de descarga de ondas"
java -cp "$OUT" io.github.lukvi.verdenworld.core.LeviathanSurgePolicyChecks
# Trocar de estação ou perder um posto deve liberar reservas antigas do residente.
echo "[checks] moradores: limpeza de reservas de estações antigas"
python3 - <<'PY'
from pathlib import Path
policy = Path("src/main/java/io/github/lukvi/verdenworld/core/WorkstationReservationPolicy.java").read_text(encoding="utf-8")
routine = Path("src/main/java/io/github/lukvi/verdenworld/event/ResidentRoutineService.java").read_text(encoding="utf-8")
assert "releaseOtherReservations(" in policy
assert "WorkstationReservationPolicy.tryReserve(" in routine
assert "releaseOtherReservations(reservations, owner, key)" in policy
method = routine.split("private static BlockPos findNearestWorkstationApproach", 1)[1].split("private static boolean claimWorkstationApproach", 1)[0]
assert "if (approach == null)" in method and "releaseWorkstationReservation(world, resident);" in method
assert "WORKSTATION_RESERVATIONS" in routine
print("ResidentWorkstationCleanupChecks: troca de posto e ausência de estação liberam reservas antigas.")
PY
java -cp "$OUT" io.github.lukvi.verdenworld.core.WorkstationReservationPolicyChecks

# A tela de identidade é individual e não deve pausar o mundo/server integrado.
echo "[checks] introdução: tela de identidade não pausa o mundo"
python3 - <<'PY'
from pathlib import Path
source = Path("src/main/java/io/github/lukvi/verdenworld/client/CharacterIdentityScreen.java").read_text(encoding="utf-8")
assert "public boolean shouldPause() { return false; }" in source
assert "public boolean shouldCloseOnEsc() { return false; }" in source
print("CharacterIdentityScreenChecks: mundo continua ativo e Esc não encerra a cena acidentalmente.")
PY

# O atendimento dos comerciantes físicos deve respeitar o idioma do jogador.
echo "[checks] mercado: saudação do comerciante localizada"
python3 - <<'PY'
import json
from pathlib import Path
service = Path("src/main/java/io/github/lukvi/verdenworld/event/MarketVendorService.java").read_text(encoding="utf-8")
profile = Path("src/main/java/io/github/lukvi/verdenworld/entity/ResidentProfile.java").read_text(encoding="utf-8")
assert '"dialogue.verden_world.market_vendor.greeting"' in service, "saudação localizada deve ser enviada pelo comerciante"
assert "ResidentProfile.MARKET_VENDOR.firstGreeting()" not in service

assert 'vendor.setCustomName(Text.translatable("entity.verden_world.market_vendor", Text.literal(location.name)))' in service
for locale in ("pt_br", "en_us"):
    language = json.loads(Path(f"src/main/resources/assets/verden_world/lang/{locale}.json").read_text(encoding="utf-8"))
    assert "%s" in language.get("entity.verden_world.market_vendor", ""), f"nome do mercador sem localidade em {locale}"
assert "MARKET_VENDOR" in profile, "o perfil de gameplay do mercador deve continuar registrado"
for locale in ("pt_br", "en_us"):
    language = json.loads(Path(f"src/main/resources/assets/verden_world/lang/{locale}.json").read_text(encoding="utf-8"))
    greeting = language.get("dialogue.verden_world.market_vendor.greeting", "")
    assert greeting.strip(), f"saudação do mercador ausente em {locale}"
print("MarketVendorLocalizationChecks: saudação traduzida em PT-BR e EN-US.")
PY


# A narrativa e todos os controles da introdução devem existir nos dois idiomas.
echo "[checks] introdução: localização integral PT-BR/EN-US"
python3 - <<'PY'
import json
from pathlib import Path
screen = Path("src/main/java/io/github/lukvi/verdenworld/client/VerdenIntroductionScreen.java").read_text(encoding="utf-8")
pt = json.loads(Path("src/main/resources/assets/verden_world/lang/pt_br.json").read_text(encoding="utf-8"))
en = json.loads(Path("src/main/resources/assets/verden_world/lang/en_us.json").read_text(encoding="utf-8"))
keys = [
    "introduction.verden.title",
    "introduction.verden.stage.0", "introduction.verden.stage.1", "introduction.verden.stage.2",
    "introduction.verden.stage.3.choice.0", "introduction.verden.stage.3.choice.1",
    "introduction.verden.stage.3.choice.2", "introduction.verden.stage.3.choice.3",
    "introduction.verden.stage.4", "introduction.verden.stage.5.choice.0",
    "introduction.verden.stage.5.choice.1", "introduction.verden.stage.5.choice.2",
    "introduction.verden.stage.5.choice.3", "introduction.verden.stage.6",
    "introduction.verden.heading.0", "introduction.verden.heading.1",
    "introduction.verden.heading.2", "introduction.verden.heading.4",
    "introduction.verden.heading.6", "introduction.verden.heading.default",
    "introduction.verden.choice.where", "introduction.verden.choice.who",
    "introduction.verden.choice.died", "introduction.verden.choice.dream",
    "introduction.verden.choice.world", "introduction.verden.choice.magic",
    "introduction.verden.choice.peace", "introduction.verden.choice.death_again",
    "introduction.verden.action.choose_name", "introduction.verden.action.continue",
    "introduction.verden.action.open_eyes", "introduction.verden.action.skip",
    "introduction.verden.accessibility.sound_on", "introduction.verden.accessibility.sound_off",
    "introduction.verden.accessibility.fast_text", "introduction.verden.accessibility.normal_text",
    "introduction.verden.accessibility.reduced_flash", "introduction.verden.accessibility.normal_flash",
    "introduction.verden.hint.choices", "introduction.verden.hint.advance",
    "introduction.verden.timeout"
]
missing = {locale: [key for key in keys if not data.get(key, "").strip()] for locale, data in (("pt_br", pt), ("en_us", en))}
assert not any(missing.values()), f"chaves da introdução ausentes: {missing}"
assert 'Text.translatable("introduction.verden.title")' in screen
assert 'private static String tr(String key)' in screen
assert 'tr("introduction.verden.stage.0")' in screen and 'tr("introduction.verden.stage.6")' in screen
print(f"IntroductionLocalizationChecks: {len(keys)} chaves presentes em PT-BR e EN-US.")
PY


echo "[checks] HUD: traduções preservadas"
python3 - <<'PY'
import json
from pathlib import Path
client = Path("src/main/java/io/github/lukvi/verdenworld/client/VerdenWorldClient.java").read_text(encoding="utf-8")
for locale in ("pt_br", "en_us"):
    language = json.loads(Path(f"src/main/resources/assets/verden_world/lang/{locale}.json").read_text(encoding="utf-8"))
    assert "%s" in language.get("hud.verden_world.aura", ""), f"chave de Aura sem valores em {locale}"
    assert language.get("hud.verden_world.beast_form", "").strip(), f"forma bestial sem tradução em {locale}"
print("AuraHudLocalizationChecks: traduções PT-BR/EN-US preservadas.")
PY


# Grimório e retorno das habilidades devem respeitar o idioma ativo.
echo "[checks] magia: Grimório e mensagens de habilidade localizados"
python3 - <<'PY'
import json
from pathlib import Path
screen = Path("src/main/java/io/github/lukvi/verdenworld/client/GrimoireScreen.java").read_text(encoding="utf-8")
panel = Path("src/main/java/io/github/lukvi/verdenworld/client/VerdenPanelScreen.java").read_text(encoding="utf-8")
service = Path("src/main/java/io/github/lukvi/verdenworld/event/AbilityService.java").read_text(encoding="utf-8")
keys = [
    "screen.verden_world.grimoire.title", "screen.verden_world.grimoire.open",
    "screen.verden_world.grimoire.tab.path", "screen.verden_world.grimoire.tab.abilities",
    "screen.verden_world.grimoire.tab.spells", "screen.verden_world.grimoire.choose",
    "screen.verden_world.grimoire.change", "screen.verden_world.grimoire.current",
    "screen.verden_world.grimoire.buy", "screen.verden_world.grimoire.balance",
    "screen.verden_world.grimoire.cost", "screen.verden_world.grimoire.choose_first",
    "screen.verden_world.grimoire.slots", "screen.verden_world.grimoire.slot",
    "message.verden_world.ability.unknown", "message.verden_world.ability.already_learned",
    "message.verden_world.ability.innate", "message.verden_world.ability.not_owned",
    "message.verden_world.ability.not_adapted", "message.verden_world.ability.wrong_path",
    "message.verden_world.ability.price", "message.verden_world.ability.learned",
    "message.verden_world.ability.equipped", "message.verden_world.ability.empty_slot",
    "message.verden_world.ability.cooldown", "message.verden_world.ability.insufficient_aura",
    "message.verden_world.ability.used", "message.verden_world.ability.no_target",
    "message.verden_world.ability.ally_heal_target", "message.verden_world.ability.not_playable",
    "message.verden_world.ability.no_damage_roll", "message.verden_world.ability.damage_roll",
    "message.verden_world.ability.block_resisted", "message.verden_world.ability.block_broken",
]
for locale in ("pt_br", "en_us"):
    language = json.loads(Path(f"src/main/resources/assets/verden_world/lang/{locale}.json").read_text(encoding="utf-8"))
    missing = [key for key in keys if not language.get(key, "").strip()]
    assert not missing, f"traduções ausentes em {locale}: {missing}"
    for key in ("screen.verden_world.grimoire.ability_count", "screen.verden_world.grimoire.slot",
                "message.verden_world.ability.price", "message.verden_world.ability.learned",
                "message.verden_world.ability.equipped", "message.verden_world.ability.insufficient_aura",
                "message.verden_world.ability.used", "message.verden_world.ability.damage_roll",
                "message.verden_world.ability.block_resisted", "message.verden_world.ability.block_broken"):
        assert "%s" in language[key], f"marcador dinâmico ausente: {locale}/{key}"
for key in keys:
    if key.startswith("screen.verden_world.grimoire."):
        assert (f'Text.translatable("{key}"' in screen
                or f'"{key}"' in screen
                or (key == "screen.verden_world.grimoire.open"
                    and f'Text.translatable("{key}"' in panel)), f"Grimório/painel sem usar tradução: {key}"
    else:
        assert f'Text.translatable("{key}"' in service, f"serviço sem usar tradução: {key}"

assert 'AbilityOwnershipPolicy.canLearn(ability.origin())' in service, "habilidades inatas não podem entrar no fluxo de compra"
assert 'Origin.CLASS_INNATE' in service, "catálogo de classes precisa marcar origem inata"
assert 'state.equipAbility(player.getUuid(), slot, abilityId, SLOT_COUNT, innatePath)' in service, "equipamento de habilidade inata deve validar a ficha"
assert 'submitSelectedAbility("equip", 0)' in screen, "Enter deve equipar a habilidade inata, não comprá-la"
assert 'VerdenAbilityPayload("learn"' not in screen, "Tomo de classes não deve enviar pedidos de compra"
print(f"GrimoireLocalizationChecks: {len(keys)} chaves e marcadores dinâmicos em PT-BR/EN-US.")
PY


# Partículas mágicas próprias: registro, atlas, fábrica e uso real no combate.
echo "[checks] magia: partículas pixel art registradas e integradas"
python3 - <<'PY'
import base64, json
from pathlib import Path
particles = Path("src/main/java/io/github/lukvi/verdenworld/particle/VerdenParticles.java").read_text(encoding="utf-8")
client = Path("src/main/java/io/github/lukvi/verdenworld/client/VerdenWorldClient.java").read_text(encoding="utf-8")
particle = Path("src/main/java/io/github/lukvi/verdenworld/client/VerdenMagicParticle.java").read_text(encoding="utf-8")
service = Path("src/main/java/io/github/lukvi/verdenworld/event/AbilityService.java").read_text(encoding="utf-8")
build = Path("build.gradle").read_text(encoding="utf-8")
assert all(name in particles for name in ("FIRE_SPARK", "LIGHT_SHARD", "HEALING_MOTE"))
assert "Registry.register(Registries.PARTICLE_TYPE" in particles
assert "ParticleFactoryRegistry.getInstance()" in client
assert all(f"factories.register(VerdenParticles.{name}" in client for name in ("FIRE_SPARK", "LIGHT_SHARD", "HEALING_MOTE"))
assert "setSprite(sprites)" in particle and "ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT" in particle
assert "setAlpha(1.0F - progress * progress)" in particle
assert "spawnCastingMotes(player, ability.effect())" in service
assert "private static void spawnTravelTrail(" in service
assert "spawnTravelTrail(world, VerdenParticles.LIGHT_SHARD" in service
assert "spawnTravelTrail(world, VerdenParticles.FIRE_SPARK" in service
assert "start.lerp(end, progress)" in service, "trajetória dos feitiços deve interpolar entre conjurador e alvo"
assert all(f"VerdenParticles.{name}" in service for name in ("FIRE_SPARK", "LIGHT_SHARD", "HEALING_MOTE"))
assert "ParticleTypes." not in service, "efeitos de habilidade ainda dependem de partículas vanilla"
for name in ("fire_spark", "light_shard", "healing_mote"):
    data = json.loads(Path(f"src/main/resources/assets/verden_world/particles/{name}.json").read_text(encoding="utf-8"))
    assert data["textures"] == ["verden_world:arcane_spark"]
png = base64.b64decode(Path("tools/assets/arcane_spark.png.b64").read_text(encoding="utf-8").strip())
assert png.startswith(b"\x89PNG\r\n\x1a\n") and len(png) > 100, "textura de partícula não é PNG válido"
assert "arcane_spark.png.b64" in build and "Base64.getDecoder().decode" in build
print("VerdenMagicParticleChecks: três famílias mágicas, textura própria e conjuração/impacto integrados.")
PY

# Bancos de praça e banquetas compartilham a entidade de assento sem descartá-la.
echo "[checks] mobiliário: bancos públicos permitem sentar"
python3 - <<'PY'
from pathlib import Path
bench = Path("src/main/java/io/github/lukvi/verdenworld/block/VerdenBenchBlock.java").read_text(encoding="utf-8")
seat = Path("src/main/java/io/github/lukvi/verdenworld/entity/TavernSeatEntity.java").read_text(encoding="utf-8")
stool = Path("src/main/java/io/github/lukvi/verdenworld/block/TavernStoolBlock.java").read_text(encoding="utf-8")
assert "ActionResult onUse(" in bench and "player.startRiding(seat, true)" in bench
assert "VerdenWorldMod.VERDEN_BENCH" in seat and "VerdenWorldMod.TAVERN_STOOL" in seat
assert "TavernSeatEntity" in bench and "getOtherEntities" in bench
assert "player.startRiding(seat, true)" in stool, "não remover assento funcional da banqueta"
print("PublicBenchSeatChecks: banco público e banqueta usam assentos interativos.")
PY

# Rotinas sociais usam os bancos próprios dos parques quando estão livres.
echo "[checks] NPCs: integração de convívio com bancos públicos"
python3 - <<'PY'
from pathlib import Path
service = Path("src/main/java/io/github/lukvi/verdenworld/event/ResidentRoutineService.java").read_text(encoding="utf-8")
parks = Path("src/main/java/io/github/lukvi/verdenworld/core/SettlementPocketParks.java").read_text(encoding="utf-8")
assert "findParkBenchTarget(world, resident, location)" in service
assert "findParkBenchTarget(world, resident, flerin)" in service
assert service.count("keepResidentOnParkBench(resident, activity)") >= 2, "rotinas nomeadas e genéricas devem compartilhar a política de assento"
assert "private static boolean keepResidentOnParkBench(VerdenResidentEntity resident," in service
assert "trySeatResidentAtBench(world, resident, parkBench.bench())" in service
assert "resident.startRiding(seat, true)" in service
assert "resident.stopRiding()" in service
assert "activity == DailyRoutine.Activity.SOCIAL" in service
assert "resident.getVehicle() instanceof TavernSeatEntity" in service
assert "resident.performRoutineActivity(activity)" in service
assert "entity instanceof TavernSeatEntity && entity.hasPassengers()" in service
assert "isParkBenchOccupied(world, bench)" in service
assert "private static boolean isParkBenchOccupied(ServerWorld world, BlockPos bench)" in service
assert "if (isParkBenchOccupied(world, bench)) return;" in service
assert "|| isParkBenchOccupied(world, bench)) continue;" in service
assert "location.x - 58, location.z - 42" in parks
assert "location.x + 62, location.z + 38" in parks
assert "location.x + 8, location.z - 104" in parks
assert "findWalkablePositionAtY(world" in service
print("ResidentPublicBenchChecks: assentos, ocupação, saída e coordenadas dos parques OK.")
PY

# A aba Pessoa permite consultar todos os vínculos, sem limitar a lista aos dois primeiros.
echo "[checks] painel: paginação dos vínculos comunitários"
python3 - <<'PY'
from pathlib import Path
panel = Path("src/main/java/io/github/lukvi/verdenworld/client/VerdenPanelScreen.java").read_text(encoding="utf-8")
assert "private int relationshipPage;" in panel
assert "case PERSON -> renderPerson(context, mouseX, mouseY);" in panel
assert "int pageCount = Math.max(1, (relationships.length + 1) / 2);" in panel
assert "relationshipPage = Math.max(0, Math.min(relationshipPage, pageCount - 1));" in panel
assert "int firstRelationship = relationshipPage * 2;" in panel
assert "relationships[firstRelationship + i]" in panel
assert "relationshipPage++;" in panel and "relationshipPage--;" in panel
assert "relationships.length > 2" in panel
print("VerdenPanelRelationshipPaginationChecks: todos os vínculos podem ser percorridos em páginas.")
PY

# Receita de redistribuição: custo raro, desbloqueio e item próprio.
echo "[checks] personagem: receita de sobrevivência do Selo de Reorientação"
python3 - <<'PY'
import json
from pathlib import Path
recipe = json.loads(Path("src/main/resources/data/verden_world/recipe/attribute_respec_seal.json").read_text(encoding="utf-8"))
advancement = json.loads(Path("src/main/resources/data/verden_world/advancement/recipes/misc/attribute_respec_seal.json").read_text(encoding="utf-8"))
assert recipe["type"] == "minecraft:crafting_shaped"
assert recipe["result"] == {"id": "verden_world:attribute_respec_seal", "count": 1}
ingredients = {key: value["item"] for key, value in recipe["key"].items()}
assert ingredients == {
    "A": "minecraft:amethyst_shard",
    "G": "minecraft:gold_ingot",
    "L": "minecraft:lapis_lazuli",
    "E": "minecraft:echo_shard",
    "P": "minecraft:paper",
}
assert recipe["pattern"] == ["AGA", "LEL", " P "]
assert advancement["parent"] == "minecraft:recipes/root"
assert advancement["criteria"]["has_echo_shard"]["trigger"] == "minecraft:inventory_changed"
assert advancement["rewards"]["recipes"] == ["verden_world:attribute_respec_seal"]
print("CharacterRespecRecipeChecks: receita rara, desbloqueio por Echo Shard e resultado customizados.")
PY

# Carisma também deve influenciar vínculos com residentes customizados, não só aldeões vanilla.
echo "[checks] personagem: Carisma aplicado aos residentes de Verden"
python3 - <<'PY'
from pathlib import Path
source = Path("src/main/java/io/github/lukvi/verdenworld/event/ResidentConversationService.java").read_text(encoding="utf-8")
state = Path("src/main/java/io/github/lukvi/verdenworld/player/PlayerProgressState.java").read_text(encoding="utf-8")
assert "CharacterAttributePolicy.charismaAffinityBonus(" in source
assert "CharacterProgress.Attribute.CHARISMA" in source
assert "resident.getGivenName(), day, 1 + charismaBonus" in source
assert "Math.max(1, Math.min(4, affinityGain))" in state
print("ResidentCharismaChecks: Carisma influencia primeiro encontro e interações diárias, respeitando o limite de afinidade.")
PY

# Recompensa de combate: inimigos hostis, escala limitada e recarga antiexploit.
echo "[checks] personagem: XP por vitória em combate"
java -cp "$OUT" io.github.lukvi.verdenworld.core.CombatExperiencePolicyChecks
python3 - <<'PY'
import json
from pathlib import Path
service = Path("src/main/java/io/github/lukvi/verdenworld/event/CharacterCombatProgressService.java").read_text(encoding="utf-8")
entrypoint = Path("src/main/java/io/github/lukvi/verdenworld/VerdenProgressionMod.java").read_text(encoding="utf-8")
for locale in ("pt_br", "en_us"):
    language = json.loads(Path(f"src/main/resources/assets/verden_world/lang/{locale}.json").read_text(encoding="utf-8"))
    assert language.get("message.verden_world.character.combat_experience")
    assert "%s" in language["message.verden_world.character.combat_experience"]
    assert "%s" in language["message.verden_world.character.level_up"]
assert "ServerLivingEntityEvents.AFTER_DEATH" in service
assert "entity instanceof HostileEntity" in service
assert "source.getAttacker() instanceof ServerPlayerEntity" in service
assert "CombatExperiencePolicy.cooldownUntil(now)" in service
assert "state.earnCharacterExperience(player.getUuid(), reward)" in service
assert "CharacterCombatProgressService.register()" in entrypoint
print("CharacterCombatProgressChecks: vitórias hostis recompensadas no servidor, com recarga e localização.")
PY

# A rede viária precisa produzir um corredor contínuo e manter a hierarquia de rotas.
echo "[checks] mundo: rede viária, propriedades rurais e 400+ colocações de estrada"
java -cp "$OUT" io.github.lukvi.verdenworld.world.RoadNetworkChecks

# Casas e edifícios de serviço precisam de mobiliário interno determinístico.
echo "[checks] mundo: interiores residenciais e comerciais"
java -cp "$OUT" io.github.lukvi.verdenworld.world.SettlementInteriorChecks

# O atlas inteiro precisa ter pontos de interesse físicos além dos grandes centros.
echo "[checks] mundo: 41 marcos regionais e povoados menores"
java -cp "$OUT" io.github.lukvi.verdenworld.world.RegionalLandmarkChecks

# A arquitetura deve remover árvores autorais sem apagar decoração ou estruturas já colocadas.
echo "[checks] mundo: precedência entre árvores, arquitetura e paisagismo"
python3 tools/check_worldgen_vegetation.py

# Configurações do perfil externo precisam preservar a malha autoral e evitar redes concorrentes.
echo "[checks] modpack: perfil coordenado de estradas externas"
python3 tools/check_modpack_worldgen_profile.py

# As prévias precisam reproduzir a mesma precedência do gerador real.
echo "[checks] mundo: ordem e precedência das prévias arquitetônicas"
python3 tools/check_structure_preview_order.py

echo "[checks] fauna própria: cervo e javali"
java -cp "$OUT" io.github.lukvi.verdenworld.core.FaunaBehaviorPolicyChecks

echo "[checks] combate: postura e reações elementais"
bash tools/run_combat_checks.sh

echo "[checks] magia: grimório"
java -cp "$OUT" io.github.lukvi.verdenworld.core.GrimoireSpellsChecks

echo "[checks] castelos e distritos"
java -cp "$OUT" io.github.lukvi.verdenworld.world.KingdomStructuresChecks src/main/resources/verden_world/maps
java -cp "$OUT" io.github.lukvi.verdenworld.world.CastleStructuresChecks src/main/resources/verden_world/maps
java -cp "$OUT" io.github.lukvi.verdenworld.world.HouseChecks src/main/resources/verden_world/maps
java -cp "$OUT" io.github.lukvi.verdenworld.world.DistrictsChecks src/main/resources/verden_world/maps

echo "[checks] cinco pilares"
bash tools/run_pillar_checks.sh
javac -nowarn -d "$OUT" -sourcepath src/main/java:src/test/java src/test/java/io/github/lukvi/verdenworld/world/VoyageRouteChecks.java
java -cp "$OUT" io.github.lukvi.verdenworld.world.VoyageRouteChecks
javac -nowarn -d "$OUT" -sourcepath src/main/java:src/test/java src/test/java/io/github/lukvi/verdenworld/world/ExploredMapChecks.java
java -cp "$OUT" io.github.lukvi.verdenworld.world.ExploredMapChecks
javac -nowarn -d "$OUT" -sourcepath src/main/java:src/test/java src/test/java/io/github/lukvi/verdenworld/world/MapRoadsChecks.java
java -cp "$OUT" io.github.lukvi.verdenworld.world.MapRoadsChecks src/main/resources/verden_world/maps

echo "[checks] PNGs inteiros"
python3 tools/check_png.py src/main/resources src/test/java/io/github/lukvi/verdenworld/core/ProsaChecks.java
