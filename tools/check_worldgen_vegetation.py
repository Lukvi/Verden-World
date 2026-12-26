from pathlib import Path

source = Path("src/main/java/io/github/lukvi/verdenworld/world/VerdenChunkGenerator.java").read_text(encoding="utf-8")

# A cobertura do solo deve ser assentada antes das árvores, e ambas antes das vias.
order = [
    source.index("Trees.render("),
    source.index("GroundCover.render("),
    source.index("SurfaceDetails.render("),
    source.index("RoadNetworkStructures.render("),
]
assert order == sorted(order), "ordem de superfície/árvores/estradas foi alterada de forma insegura"

assert "Set<Long> naturalTreeCells = new HashSet<>();" in source
assert "naturalTreeCells.add(pos.asLong());" in source
assert "if (naturalTreeCells.remove(pos.asLong()))" in source, "a arquitetura precisa consumir apenas células de árvores autorais"

# As localidades e marcos arquitetônicos podem ocupar árvores próprias.
for renderer in (
    "FlerinStructures", "OkseStructures", "PortoJordStructures", "JordStructures",
    "VerfaegStructures", "NagdaarStructures", "MontainezzStructures", "GeerdStructures",
    "VerooghStructures", "HyjnottirStructures", "HjamStructures", "HejuryStructures",
    "RodiStructures", "VillaesStructures", "NoticeBoardStructures", "NorthernLandmarksStructures", "IntersectionStructures",
):
    # Nas capitais só os prédios nomeados vêm destas classes; o resto é do CityStructures.
    method = ".landmarks(" if renderer + ".landmarks(" in source else ".render("
    start = source.index(renderer + method)
    end = source.find("\n        });", start)
    assert end > start, f"callback de {renderer} não encontrado"
    callback = source[start:end]
    assert "placeArchitectureBlock(" in callback, f"{renderer} não limpa árvores autorais sob sua arquitetura"

start = source.index("RegionalLandmarkStructures.render(")
end = source.find("\n        if (markers)", start)
assert end > start
assert "placeArchitectureBlock(" in source[start:end], "marcos regionais devem ocupar árvores autorais quando necessário"

# Paisagismo posterior continua conservador e não apaga árvores por engano.
for renderer in ("SettlementDressing.render(", "SettlementPocketParks.render("):
    start = source.index(renderer)
    end = source.find("\n                });", start)
    assert end > start, f"callback de {renderer} não encontrado"
    assert "placeStructureBlock(" in source[start:end] or "placeOutsideCities(" in source[start:end]
    assert "placeArchitectureBlock(" not in source[start:end]

assert "naturalTreeCells.remove(pos.asLong());" in source, "escavações de marcos devem limpar o registro da árvore removida"
print("WorldgenVegetationPlacementChecks: árvores autorais, arquitetura e paisagismo têm precedência explícita.")
