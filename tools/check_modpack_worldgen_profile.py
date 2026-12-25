import json
from pathlib import Path

country = json.loads(Path("modpack/config/countryroads.json").read_text(encoding="utf-8"))
new_worlds = country["newWorlds"]
assert new_worlds["roadReach"] == 650
assert new_worlds["bridges"] is True
assert new_worlds["villageStreets"] is False
assert new_worlds["waysideCamps"] is False
assert new_worlds["roadsideProps"] == 35
assert new_worlds["wheatFields"] == 0
assert country["roadsInOldChunks"] is False
assert country["housePaths"] is True
assert country["backgroundThreads"] == 0

roadweaver = json.loads(Path("modpack/config/roadweaver/roadweaver.json").read_text(encoding="utf-8"))
assert roadweaver["structurePrediction"]["enabled"] is False
fabric = json.loads(Path("src/main/resources/fabric.mod.json").read_text(encoding="utf-8"))
suggests = fabric["suggests"]
for mod_id in ("countryroads", "roadweaver", "cardinal-components", "commonnetworking",
               "kyaniteportals", "glitchcore", "terrablender", "cloth-config"):
    assert mod_id in suggests, f"{mod_id} ausente das sugestões do mod"
assert list(suggests).count("architectury") == 1

assert not Path("modpack/config/roadweaver/structure_selection.json").exists()
readme = Path("modpack/README.md").read_text(encoding="utf-8")
assert "repõe `#minecraft:village`" in readme, "o fallback de seleção do RoadWeaver precisa estar documentado"

service = Path("src/main/java/io/github/lukvi/verdenworld/compat/CompanionModService.java").read_text(encoding="utf-8")
assert "não registradas como StructureStart" in service
assert "roadweaver.json" in service and "Country Roads" in service
print("ModpackWorldgenProfileChecks: Country Roads selecionado, RoadWeaver sem previsão automática e metadados consistentes.")
