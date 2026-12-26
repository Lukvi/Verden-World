from pathlib import Path

preview = Path("tools/java/StructurePreview.java").read_text(encoding="utf-8")
generator = Path("src/main/java/io/github/lukvi/verdenworld/world/VerdenChunkGenerator.java").read_text(encoding="utf-8")

start = preview.index("private static void structures(")
end = preview.index("private static long voxelKey", start)
method = preview[start:end]
ordered = (
    "RoadNetworkStructures.render", "RuralRoadsideStructures.render",
    "SettlementRoadStructures.render", "RegionalRoadStructures.render",
    "NorthernLandmarksStructures.render", "IntersectionStructures.render",
    "FlerinStructures.render", "OkseStructures.render", "PortoJordStructures.render",
    "JordStructures.render", "VerfaegStructures.render", "NagdaarStructures.render",
    "MontainezzStructures.render", "GeerdStructures.render", "VerooghStructures.render",
    "HyjnottirStructures.render", "HjamStructures.render", "HejuryStructures.render",
    "RodiStructures.render", "VillaesStructures.render", "NoticeBoardStructures.render",
    "SettlementDressing.render", "SettlementPocketParks.render", "SettlementLifeStructures.render", "RegionalLandmarkStructures.render",
)
positions = [method.index(name) for name in ordered]
assert positions == sorted(positions), "ordem da prévia diverge da ordem do gerador real"
assert "RoadNetworkStructures.render(t,minX,minZ,maxX,maxZ,roads)" in method
assert "RuralRoadsideStructures.render(t,minX,minZ,maxX,maxZ,rural)" in method
assert "SettlementRoadStructures.render(t,minX,minZ,maxX,maxZ,roads)" in method
assert "FlerinStructures.render(t,minX,minZ,maxX,maxZ,architecture)" in method
assert "RodiStructures.render(t,minX,minZ,maxX,maxZ,architectureWithTrees)" in method
assert "Trees.Sink architectureWithTrees=" in preview
assert "preArchitectureCells,false,x,y,z,b" in preview, "arquitetura comum deve preservar árvores naturais"
assert "preArchitectureCells,true,x,y,z,b" in preview, "sink excepcional de Rodi deve permitir substituição de árvores"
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
# O gerador real só permite substituição de árvores no callback de Rodi.
assert "RodiStructures.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(), (x, y, z, id) -> {" in generator
assert "placeArchitectureBlock(t, chunk, pos, preArchitectureCells, naturalTreeCells, x, y, z, id, true);" in generator
assert generator.count("placeArchitectureBlock(t, chunk, pos, preArchitectureCells, naturalTreeCells, x, y, z, id, true);") == 1
print("StructurePreviewOrderChecks: prévias reproduzem a ordem de vias, arquitetura e paisagismo do worldgen.")
