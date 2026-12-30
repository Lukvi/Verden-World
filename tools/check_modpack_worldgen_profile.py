import json
from pathlib import Path

roadweaver = json.loads(Path("modpack/config/roadweaver/roadweaver.json").read_text(encoding="utf-8"))
assert roadweaver["structurePrediction"]["enabled"] is False
fabric = json.loads(Path("src/main/resources/fabric.mod.json").read_text(encoding="utf-8"))
suggests = fabric["suggests"]
for mod_id in ("roadweaver", "cardinal-components", "commonnetworking",
               "kyaniteportals", "glitchcore", "terrablender", "cloth-config"):
    assert mod_id in suggests, f"{mod_id} ausente das sugestões do mod"
assert list(suggests).count("architectury") == 1
# Country Roads saiu do perfil: não pode voltar como sugestão nem como configuração.
assert "countryroads" not in suggests
assert not Path("modpack/config/countryroads.json").exists()

assert not Path("modpack/config/roadweaver/structure_selection.json").exists()
readme = Path("modpack/README.md").read_text(encoding="utf-8")
assert "repõe `#minecraft:village`" in readme, "o fallback de seleção do RoadWeaver precisa estar documentado"

service = Path("src/main/java/io/github/lukvi/verdenworld/compat/CompanionModService.java").read_text(encoding="utf-8")
assert "roadweaver.json" in service and "Country Roads não faz parte" in service
print("ModpackWorldgenProfileChecks: Country Roads fora do perfil, RoadWeaver sem previsão automática.")
