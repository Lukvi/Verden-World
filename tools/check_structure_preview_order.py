from pathlib import Path

preview = Path("tools/java/StructurePreview.java").read_text(encoding="utf-8")
generator = Path("src/main/java/io/github/lukvi/verdenworld/world/VerdenChunkGenerator.java").read_text(encoding="utf-8")

start = preview.index("private static void structures(")
end = preview.index("private static long voxelKey", start)
method = preview[start:end]
ordered = (
    "RoadNetworkStructures.render", "RuralRoadsideStructures.render",
    "SettlementRoadStructures.render", "RegionalRoadStructures.render",
    "NorthernLandmarksStructures.render", "IntersectionStructures.render", "CityStructures.render",
    "FlerinStructures.render", "JordStructures.render", "NagdaarStructures.render",
    "MontainezzStructures.render", "VerooghStructures.render",
    "NoticeBoardStructures.render",
    "SettlementDressing.render", "SettlementPocketParks.render", "SettlementLifeStructures.render", "RegionalLandmarkStructures.render",
)
positions = [method.index(name) for name in ordered]
assert positions == sorted(positions), "ordem da prévia diverge da ordem do gerador real"
assert "RoadNetworkStructures.render(t,minX,minZ,maxX,maxZ,roads)" in method
assert "RuralRoadsideStructures.render(t,minX,minZ,maxX,maxZ,rural)" in method
assert "SettlementRoadStructures.render(t,minX,minZ,maxX,maxZ,roads)" in method
assert "FlerinStructures.render(t,minX,minZ,maxX,maxZ,architecture)" in method
assert "CityStructures.render(t,minX,minZ,maxX,maxZ,architecture)" in method
assert "Trees.Sink architectureWithTrees=" in preview
assert "preArchitectureCells,false,x,y,z,b" in preview, "arquitetura comum deve preservar árvores naturais"
assert "SettlementDressing.render(t,minX,minZ,maxX,maxZ,conservative)" in method
assert "SettlementPocketParks.render(t,minX,minZ,maxX,maxZ,conservative)" in method

assert "Set<Long> naturalTreeCells=new HashSet<>();" in preview
assert "Set<Long> preArchitectureCells=new HashSet<>();" in preview
assert "addPreArchitectureVoxel(" in preview
assert "addRuralVoxel(" in preview
assert "naturalTreeCells.remove(key)" in preview
assert "preArchitectureCells.remove(key)" in preview

# Confirma os mesmos grupos de precedência no gerador de produção.
road = generator.index("RoadNetworkStructures.render(")
local = generator.index("SettlementRoadStructures.render(")
regional = generator.index("RegionalRoadStructures.render(")
architecture = generator.index("FlerinStructures.landmarks(")
dressing = generator.index("SettlementDressing.render(")
parks = generator.index("SettlementPocketParks.render(")
live = generator.index("SettlementLifeStructures.render(")
landmarks = generator.index("RegionalLandmarkStructures.render(")
assert road < local < regional < architecture < dressing < parks < live < landmarks
# Cidades e vilas saem todas do mesmo planejador.
assert "CityStructures.render(t, cp.getStartX()" in generator
print("StructurePreviewOrderChecks: prévias reproduzem a ordem de vias, arquitetura e paisagismo do worldgen.")
