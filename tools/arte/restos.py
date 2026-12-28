"""Modelos dos restos mortais de Karamarraw, montados com texturas do próprio jogo. Rode na raiz do repositório."""
import json, pathlib

A = pathlib.Path("src/main/resources/assets/verden_world")
D = pathlib.Path("src/main/resources/data/verden_world/loot_table/blocks")

def box(a, b, tex, angle=0):
    e = {"from": a, "to": b, "faces": {f: {"texture": "#" + tex} for f in ("north", "south", "east", "west", "up", "down")}}
    if angle:
        e["rotation"] = {"origin": [(a[i] + b[i]) / 2 for i in range(3)], "axis": "y", "angle": angle}
    return e

def skull(x, z):
    return [box([x, 0, z], [x + 5, 4, z + 5], "osso", 22.5),
            box([x + 1, 1.5, z - 0.1], [x + 2, 2.5, z + 0.5], "oco", 22.5),
            box([x + 3, 1.5, z - 0.1], [x + 4, 2.5, z + 0.5], "oco", 22.5)]

def ribs(x, z):
    out = [box([x + 2.5, 0, z], [x + 3.5, 1, z + 7], "osso")]
    for i in range(3):
        out += [box([x, 0, z + 1 + 2 * i], [x + 6, 0.8, z + 2 + 2 * i], "osso"),
                box([x, 0, z + 1 + 2 * i], [x + 0.8, 2.4, z + 2 + 2 * i], "osso"),
                box([x + 5.2, 0, z + 1 + 2 * i], [x + 6, 2.4, z + 2 + 2 * i], "osso")]
    return out

def bone(x, z, long, angle):
    return [box([x, 0, z], [x + long, 1.2, z + 1.2], "osso", angle),
            box([x - 0.4, 0, z - 0.4], [x + 0.8, 1.6, z + 1.6], "osso", angle),
            box([x + long - 0.8, 0, z - 0.4], [x + long + 0.4, 1.6, z + 1.6], "osso", angle)]

BLOCKS = {
    # Marinheiro: camisa azul esfarrapada, faca e garrafa caída.
    "restos_marinheiro": ({"osso": "bone_block_side", "oco": "black_concrete", "pano": "blue_wool",
                           "ferro": "iron_block", "vidro": "green_terracotta"},
                          skull(1, 1) + ribs(6, 5) + bone(1, 9, 6, -22.5) + bone(9, 2, 5, 45)
                          + [box([5.5, 0, 6], [12.5, 0.4, 14], "pano"), box([2, 0, 13], [7, 0.6, 14], "ferro", 22.5),
                             box([13, 0, 11], [15, 2, 15], "vidro", -22.5)]),
    # Soldado de Jord: elmo e couraça escuros e a lança quebrada.
    "restos_soldado": ({"osso": "bone_block_side", "oco": "black_concrete", "aco": "netherite_block",
                        "pano": "red_wool", "cabo": "dark_oak_planks", "ferro": "iron_block"},
                       skull(2, 2) + [box([1.6, 3, 1.6], [7.4, 5.4, 7.4], "aco", 22.5),
                                      box([7, 0, 6], [13, 2.6, 12], "aco", -22.5),
                                      box([6.5, 0, 11], [13.5, 0.4, 15], "pano")]
                       + bone(1, 12, 5, 22.5) + [box([14, 0, 0], [15, 1, 11], "cabo", 22.5),
                                                 box([13.6, 0, 11], [15.4, 0.6, 15], "ferro", 22.5)]),
    # Ossada antiga, já tomada pelo musgo.
    "ossada_antiga": ({"osso": "bone_block_side", "oco": "black_concrete", "musgo": "moss_block"},
                      skull(8, 7) + bone(1, 2, 7, 22.5) + bone(2, 11, 6, -45) + bone(10, 2, 4, -22.5)
                      + [box([0, 0, 5], [6, 0.3, 10], "musgo"), box([9, 4, 9], [12, 4.4, 11], "musgo", 22.5)]),
}

def write(path, data):
    path.write_text(json.dumps(data, indent=1) + "\n")

for name, (textures, elements) in BLOCKS.items():
    textures = {k: "minecraft:block/" + v for k, v in textures.items()}
    textures["particle"] = textures["osso"]
    write(A / f"models/block/{name}.json", {"parent": "minecraft:block/block", "textures": textures, "elements": elements})
    # O giro varia de lugar para lugar.
    write(A / f"blockstates/{name}.json", {"variants": {"": [
        {"model": f"verden_world:block/{name}", "y": y} for y in (0, 90, 180, 270)]}})
    write(A / f"models/item/{name}.json", {"parent": f"verden_world:block/{name}"})
    write(D / f"{name}.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [
        {"type": "minecraft:item", "name": "minecraft:bone",
         "functions": [{"function": "minecraft:set_count", "count": {"min": 1, "max": 3}}]}]}]})
