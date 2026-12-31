#!/usr/bin/env python3
"""Gera texturas 32x32, modelos e dados dos blocos decorativos (ver DecorContent)."""
import json, random
from pathlib import Path
from PIL import Image, ImageDraw

R = Path(__file__).resolve().parent.parent / "src/main/resources"
A, D = R / "assets/verden_world", R / "data/verden_world"
N = 32
B = "verden_world:block/"

def dump(p, o):
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(json.dumps(o, indent=2, ensure_ascii=False) + "\n")

def clamp(c): return tuple(max(0, min(255, int(v))) for v in c)
def shade(c, d): return clamp([v + d for v in c[:3]]) + (255,)

def noise(seed):
    """Ruído suave em duas escalas, que repete nas bordas."""
    r = random.Random(seed)
    def grid(s): return [[r.uniform(-1, 1) for _ in range(s)] for _ in range(s)]
    big, mid = grid(4), grid(8)
    def at(g, x, y):
        s = len(g); fx, fy = x * s / N, y * s / N; ix, iy = int(fx), int(fy); tx, ty = fx - ix, fy - iy
        v = lambda a, b: g[b % s][a % s]
        return ((v(ix, iy) * (1 - tx) + v(ix + 1, iy) * tx) * (1 - ty)
                + (v(ix, iy + 1) * (1 - tx) + v(ix + 1, iy + 1) * tx) * ty)
    fine = [[r.uniform(-1, 1) for _ in range(N)] for _ in range(N)]
    return lambda x, y: at(big, x, y) * .55 + at(mid, x, y) * .3 + fine[y][x] * .15

def stone(base, amp, seed):
    f, im = noise(seed), Image.new("RGBA", (N, N))
    for y in range(N):
        for x in range(N): im.putpixel((x, y), shade(base, f(x, y) * amp))
    return im

def bevel(im, box, light=22, dark=-30):
    x0, y0, x1, y1 = box
    for x in range(x0, x1 + 1):
        for y, d in ((y0, light), (y1, dark)): im.putpixel((x, y), shade(im.getpixel((x, y)), d))
    for y in range(y0 + 1, y1):
        for x, d in ((x0, light // 2), (x1, dark // 2)): im.putpixel((x, y), shade(im.getpixel((x, y)), d))

def bricks(base, amp, seed, mortar, cracks=0):
    im = stone(base, amp, seed); r = random.Random(seed); d = ImageDraw.Draw(im)
    for row in range(4):
        y = row * 8; off = 8 if row % 2 else 0
        d.line([(0, y + 7), (N - 1, y + 7)], fill=mortar)
        for x0 in range(off - 16, N, 16):
            a, b = max(0, x0), min(N - 1, x0 + 14)
            if b > a: bevel(im, (a, y, b, y + 6))
            if 0 <= x0 + 15 < N: d.line([(x0 + 15, y), (x0 + 15, y + 6)], fill=mortar)
    for _ in range(cracks):
        x, y = r.randrange(4, 28), r.randrange(2, 20)
        for _ in range(r.randrange(6, 12)):
            im.putpixel((x % N, y % N), mortar); x += r.choice((-1, 0, 1)); y += 1
    return im

def veins(im, colour, seed, count):
    r = random.Random(seed)
    for _ in range(count):
        x, y = r.randrange(N), r.randrange(N)
        for _ in range(26):
            p = (x % N, y % N); old = im.getpixel(p)
            im.putpixel(p, clamp([(o + c) / 2 for o, c in zip(old[:3], colour)]) + (255,))
            x += 1; y += r.choice((-1, 0, 0, 1, 1))
    return im

def carved(base, amp, seed, motif):
    im = stone(base, amp, seed); bevel(im, (0, 0, 31, 31)); bevel(im, (3, 3, 28, 28), -34, 24)
    d = ImageDraw.Draw(im); lo, hi = shade(base, -46), shade(base, 30)
    for off, col in ((1, hi), (0, lo)):
        if motif == "flor":
            for dx, dy in ((0, -6), (6, 0), (0, 6), (-6, 0)):
                d.ellipse([13 + dx + off, 13 + dy + off, 18 + dx + off, 18 + dy + off], outline=col)
            d.rectangle([14 + off, 14 + off, 17 + off, 17 + off], outline=col)
        elif motif == "lanca":
            d.polygon([(16 + off, 6 + off), (22 + off, 14 + off), (16 + off, 26 + off), (10 + off, 14 + off)], outline=col)
            d.line([(16 + off, 8 + off), (16 + off, 24 + off)], fill=col)
        else:
            for k in (6, 10, 14): d.polygon([(16 + off, k + off), (31 - k + off, 16 + off), (16 + off, 31 - k + off), (k + off, 16 + off)], outline=col)
    return im

marble, black, sand = (222, 222, 228), (46, 43, 51), (212, 180, 125)
tex = {
    "marmore_montainezz": veins(stone(marble, 9, 1), (160, 168, 188), 11, 4),
    "marmore_tijolos": veins(bricks(marble, 8, 2, (172, 174, 186, 255)), (168, 176, 194), 12, 2),
    "marmore_lavrado": carved(marble, 8, 3, "flor"),
    "marmore_coluna": stone(marble, 7, 4),
    "marmore_coluna_topo": carved(marble, 7, 5, "losango"),
    "pedra_negra_nagdaar": veins(stone(black, 14, 6), (92, 84, 104), 16, 2),
    "pedra_negra_tijolos": bricks(black, 12, 7, (18, 16, 22, 255)),
    "pedra_negra_rachada": bricks(black, 12, 8, (14, 12, 18, 255), cracks=6),
    "pedra_negra_lavrada": carved(black, 12, 9, "lanca"),
    "arenito_lavrado_flerin": carved(sand, 12, 10, "losango"),
    "ferro_escuro": stone((56, 52, 58), 16, 13), "cera": stone((224, 214, 190), 7, 14),
    "brasa": stone((190, 78, 28), 60, 15),
}
# estrias da coluna
for x in range(N):
    k = x % 8
    for y in range(N):
        tex["marmore_coluna"].putpixel((x, y), shade(tex["marmore_coluna"].getpixel((x, y)), (-34, -14, 4, 18, 22, 10, -4, -20)[k]))
for name, core, edge in (("chama_purpura", (240, 214, 255), (128, 56, 214)), ("chama_palida", (250, 253, 255), (140, 186, 222))):
    im = Image.new("RGBA", (N, N))
    for y in range(N):
        for x in range(N):
            t = min(1, ((x - 15.5) ** 2 + (y - 18) ** 2) ** .5 / 17)
            im.putpixel((x, y), clamp([a + (b - a) * t for a, b in zip(core, edge)]) + (255,))
    tex[name] = im
# vitral: losangos de chumbo sobre vidro
glass = Image.new("RGBA", (N, N))
cols = [(122, 62, 190), (150, 84, 212), (98, 46, 168), (176, 120, 224)]
for y in range(N):
    for x in range(N):
        a, b = (x + y) // 8, (x - y + 32) // 8
        lead = (x + y) % 8 == 0 or (x - y) % 8 == 0 or x in (0, 31) or y in (0, 31)
        glass.putpixel((x, y), (34, 26, 44, 255) if lead else cols[(a * 3 + b) % 4] + (168,))
tex["vitral_purpura"] = glass
# flores de ipê rosa
ipe = Image.new("RGBA", (N, N)); d = ImageDraw.Draw(ipe); r = random.Random(20)
for x, y in ((16, 6), (8, 11), (24, 10), (13, 16), (21, 17)):
    d.line([(16, 31), (x, y)], fill=(96, 70, 44, 255), width=1)
for cx, cy in ((16, 6), (8, 11), (24, 10), (13, 16), (21, 17), (11, 5), (22, 4)):
    for _ in range(26):
        p = (cx + r.randint(-4, 4), cy + r.randint(-3, 3))
        ipe.putpixel(p, r.choice([(232, 120, 170, 255), (244, 156, 196, 255), (206, 88, 144, 255), (255, 198, 220, 255)]))
tex["flores_ipe"] = ipe
tex["terracota_vaso"] = bricks((168, 98, 66), 10, 21, (120, 66, 44, 255))

def cloth(base, seed, emblem, lower):
    im = stone(base, 9, seed); d = ImageDraw.Draw(im); gold = (222, 178, 86, 255)
    for x in range(N):
        for y in range(N): im.putpixel((x, y), shade(im.getpixel((x, y)), (6, 2, -8, -2)[(x // 3) % 4]))
    for x in (1, 30): d.line([(x, 0), (x, 31)], fill=gold, width=2)
    if not lower:
        d.line([(0, 1), (31, 1)], fill=gold, width=2)
        if emblem:  # fênix sobre espadas cruzadas
            d.polygon([(16, 7), (19, 13), (29, 9), (25, 17), (20, 19), (16, 25), (12, 19), (7, 17), (3, 9), (13, 13)], fill=(242, 193, 78, 255))
            d.ellipse([14, 5, 18, 9], fill=(250, 214, 110, 255))
            for k in (0, 1):
                d.line([(6, 20 + k), (25, 31 + k)], fill=(196, 201, 212, 255)); d.line([(26, 20 + k), (7, 31 + k)], fill=(196, 201, 212, 255))
        else:
            for k in (5, 9): d.polygon([(16, k), (31 - k, 16), (16, 31 - k), (k, 16)], outline=gold)
    else:  # ponta em V, recortada
        for y in range(N):
            for x in range(N):
                limit = 31 - abs(x - 15.5) * 0.9
                if y > limit: im.putpixel((x, y), (0, 0, 0, 0))
                elif y > limit - 2: im.putpixel((x, y), gold)
    return im
for key, base, emb in (("jord", (26, 22, 32), True), ("flerin", (164, 46, 42), False)):
    tex[f"estandarte_{key}"] = cloth(base, 30, emb, False)
    tex[f"estandarte_{key}_ponta"] = cloth(base, 31, emb, True)
for n, im in tex.items(): im.save(A / f"textures/block/{n}.png")

def el(a, b, t, faces=("north", "south", "east", "west", "up", "down")):
    return {"from": list(a), "to": list(b), "faces": {f: {"texture": "#" + t} for f in faces}}
def model(textures, elements):
    textures = {k: B + v for k, v in textures.items()}
    return {"parent": "minecraft:block/block", "textures": textures, "elements": elements}
def cube(name, t=None): dump(A / f"models/block/{name}.json", {"parent": "minecraft:block/cube_all", "textures": {"all": B + (t or name)}})
def state(name, variants): dump(A / f"blockstates/{name}.json", {"variants": variants})
def simple(name): state(name, {"": {"model": B + name}})
def item(name, parent=None): dump(A / f"models/item/{name}.json", {"parent": parent or B + name})

for n in ("marmore_montainezz", "marmore_tijolos", "marmore_lavrado", "pedra_negra_nagdaar", "pedra_negra_tijolos",
          "pedra_negra_rachada", "pedra_negra_lavrada", "arenito_lavrado_flerin", "vitral_purpura"):
    cube(n); simple(n); item(n)

dump(A / "models/block/marmore_coluna.json", {"parent": "minecraft:block/cube_column", "textures": {"end": B + "marmore_coluna_topo", "side": B + "marmore_coluna"}})
m = B + "marmore_coluna"
state("marmore_coluna", {"axis=y": {"model": m}, "axis=z": {"model": m, "x": 90}, "axis=x": {"model": m, "x": 90, "y": 90}}); item("marmore_coluna")

def turn(model_name, x, y):
    v = {"model": model_name}
    if x: v["x"] = x
    if y % 360: v["y"] = y % 360
    if x or y % 360: v["uvlock"] = True
    return v
for name, t in (("marmore_escada", "marmore_tijolos"), ("pedra_negra_escada", "pedra_negra_tijolos")):
    sides = {k: B + t for k in ("bottom", "top", "side")}
    for suffix, parent in (("", "stairs"), ("_inner", "inner_stairs"), ("_outer", "outer_stairs")):
        dump(A / f"models/block/{name}{suffix}.json", {"parent": "minecraft:block/" + parent, "textures": sides})
    v = {}
    for facing, f in (("east", 0), ("south", 90), ("west", 180), ("north", 270)):
        for half, x, right, left in (("bottom", 0, 0, -90), ("top", 180, 90, 0)):
            key = f"facing={facing},half={half},shape="
            v[key + "straight"] = turn(B + name, x, f)
            for kind in ("inner", "outer"):
                v[key + kind + "_right"] = turn(f"{B}{name}_{kind}", x, f + right)
                v[key + kind + "_left"] = turn(f"{B}{name}_{kind}", x, f + left)
    state(name, v); item(name)
for name, t in (("marmore_laje", "marmore_tijolos"), ("pedra_negra_laje", "pedra_negra_tijolos")):
    sides = {k: B + t for k in ("bottom", "top", "side")}
    dump(A / f"models/block/{name}.json", {"parent": "minecraft:block/slab", "textures": sides})
    dump(A / f"models/block/{name}_top.json", {"parent": "minecraft:block/slab_top", "textures": sides})
    state(name, {"type=bottom": {"model": B + name}, "type=top": {"model": f"{B}{name}_top"}, "type=double": {"model": B + t}}); item(name)
wall = "pedra_negra_muro"
for suffix, parent in (("_post", "template_wall_post"), ("_side", "template_wall_side"), ("_side_tall", "template_wall_side_tall"), ("_inventory", "wall_inventory")):
    dump(A / f"models/block/{wall}{suffix}.json", {"parent": "minecraft:block/" + parent, "textures": {"wall": B + "pedra_negra_tijolos"}})
parts = [{"when": {"up": "true"}, "apply": {"model": f"{B}{wall}_post"}}]
for side, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
    for height, suffix in (("low", "_side"), ("tall", "_side_tall")):
        a = {"model": B + wall + suffix, "uvlock": True}
        if y: a["y"] = y
        parts.append({"when": {side: height}, "apply": a})
dump(A / f"blockstates/{wall}.json", {"multipart": parts}); item(wall, f"{B}{wall}_inventory")

# candelabro: base escalonada, fuste com nós, dois braços curvos e três velas
els = [el((4,0,4),(12,1,12),"iron"), el((5,1,5),(11,2,11),"iron"), el((7,2,7),(9,10,9),"iron"), el((6.5,5,6.5),(9.5,6.5,9.5),"iron")]
for x0, x1 in ((3,7), (9,13)): els.append(el((x0,7,7.5),(x1,8,8.5),"iron"))
for x, top in ((2.5,8), (7,10), (11.5,8)):
    els += [el((x-.5,top,6),(x+2.5,top+1,10),"iron"), el((x,top+1,7),(x+2,top+4,9),"wax"),
            el((x+.5,top+4,7.5),(x+1.5,top+6,8.5),"flame")]
dump(A / "models/block/candelabro_veroogh.json", model({"iron":"ferro_escuro","wax":"cera","flame":"chama_purpura","particle":"ferro_escuro"}, els))
# poste: lanterna com quatro colunas e telhado em degraus
els = [el((5,0,5),(11,2,11),"iron"), el((7,2,7),(9,6,9),"iron"), el((4,6,4),(12,7,12),"iron"), el((6,7,6),(10,11,10),"flame")]
for x in (4.5, 10.5):
    for z in (4.5, 10.5): els.append(el((x,7,z),(x+1,12,z+1),"iron"))
els += [el((3,12,3),(13,13,13),"iron"), el((5,13,5),(11,14,11),"iron"), el((7,14,7),(9,16,9),"iron")]
dump(A / "models/block/poste_chama_palida.json", model({"iron":"ferro_escuro","flame":"chama_palida","particle":"ferro_escuro"}, els))
# braseiro: três pés, bacia vazada e brasas
els = [el((3,0,3),(5,7,5),"iron"), el((11,0,3),(13,7,5),"iron"), el((7,0,11),(9,7,13),"iron"), el((6,4,6),(10,7,10),"iron"),
       el((2,7,2),(14,9,14),"iron"), el((1,9,1),(15,13,3),"iron"), el((1,9,13),(15,13,15),"iron"),
       el((1,9,3),(3,13,13),"iron"), el((13,9,3),(15,13,13),"iron"), el((3,9,3),(13,11,13),"coal"),
       el((5,11,6),(8,13,9),"coal"), el((8,11,8),(11,12,11),"coal")]
dump(A / "models/block/braseiro_ferro.json", model({"iron":"ferro_escuro","coal":"brasa","particle":"ferro_escuro"}, els))
els = [el((5,0,5),(11,1,11),"pot"), el((4,1,4),(12,6,12),"pot"), el((3.5,6,3.5),(12.5,7.5,12.5),"pot")]
for a, b in (((0,6,8),(16,22,8)), ((8,6,0),(8,22,16))):
    els.append(el(a, b, "flower", ("north","south") if a[2] == b[2] else ("east","west")))
dump(A / "models/block/vaso_ipe.json", model({"pot":"terracota_vaso","flower":"flores_ipe","particle":"terracota_vaso"}, els))
for n in ("candelabro_veroogh", "poste_chama_palida", "braseiro_ferro", "vaso_ipe"): simple(n); item(n)

# estandartes de dois blocos, com haste e ponteiras
for key in ("jord", "flerin"):
    n = f"estandarte_{key}"
    els = [el((0,14.5,14),(16,15.5,15),"rod"), el((-.5,14,13.5),(1,16,15.5),"rod"), el((15,14,13.5),(16.5,16,15.5),"rod"),
           el((2,-1,14.5),(14,14.5,15),"cloth", ("north","south")), el((2,-16,14.5),(14,-1,15),"tail", ("north","south"))]
    for e in els[3:]:
        for f in e["faces"].values(): f["uv"] = [0, 0, 16, 16]
    dump(A / f"models/block/{n}.json", model({"rod":"ferro_escuro","cloth":n,"tail":n+"_ponta","particle":n}, els))
    v = {}
    for f, y in (("north",0),("east",90),("south",180),("west",270)):
        v[f"facing={f}"] = {"model": B + n, **({"y": y} if y else {})}
    state(n, v); item(n)

# --- salão real: lustre, assentos, tapeçaria, tapete e cristal
def velvet(base, seed):
    im = stone(base, 10, seed); d = ImageDraw.Draw(im)
    for x in range(4, 32, 8):
        for y in range(4, 32, 8):
            d.point((x, y), fill=shade(base, -55)); d.point((x + 1, y + 1), fill=shade(base, 34))
    return im
def gilt(seed):
    im = stone((206, 160, 66), 26, seed)
    for y in range(N):
        for x in range(N): im.putpixel((x, y), shade(im.getpixel((x, y)), (38, 14, -6, -26)[((x + y) // 4) % 4]))
    return im
def crystal(base, seed, alpha):
    f, im = noise(seed), Image.new("RGBA", (N, N))
    for y in range(N):
        for x in range(N):
            facet = ((x + 2 * y) // 9 + (2 * x - y) // 11) % 3
            im.putpixel((x, y), shade(base, (40, 4, -30)[facet] + f(x, y) * 12)[:3] + (alpha,))
    return im
tapestry = velvet((150, 36, 40), 44); d = ImageDraw.Draw(tapestry); g = (226, 184, 90, 255)
for x in (1, 30): d.line([(x, 0), (x, 31)], fill=g, width=2)
d.line([(0, 1), (31, 1)], fill=g, width=2)
for x, h in ((5, 9), (13, 14), (21, 11)):  # torres de Flerin sob o sol
    d.rectangle([x, 27 - h, x + 5, 27], fill=g)
    for k in (0, 2, 4): d.rectangle([x + k, 25 - h, x + k + 1, 27 - h], fill=g)
d.ellipse([12, 3, 19, 10], fill=(250, 214, 120, 255)); d.line([(3, 29), (28, 29)], fill=g, width=2)
rug = velvet((140, 32, 36), 45); d = ImageDraw.Draw(rug)
d.rectangle([2, 2, 29, 29], outline=(222, 178, 86, 255), width=2); d.rectangle([6, 6, 25, 25], outline=(222, 178, 86, 255))
d.polygon([(16, 9), (23, 16), (16, 23), (9, 16)], outline=(240, 204, 116, 255))
extra = {"veludo_vermelho": velvet((158, 34, 40), 40), "ouro_real": gilt(41), "cristal_lustre": crystal((204, 228, 244), 42, 255),
         "cristal_yettus": crystal((232, 168, 66), 43, 255), "tapecaria_flerin": tapestry,
         "tapecaria_flerin_ponta": cloth((150, 36, 40), 46, False, True), "tapete_real": rug}
tex.update(extra)
for n, im in extra.items(): im.save(A / f"textures/block/{n}.png")

# lustre: corrente, aro dourado, seis velas e pingentes
els = [el((7.5,9,7.5),(8.5,16,8.5),"gold"), el((6,8,6),(10,10,10),"gold"),
       el((2,6,2),(14,7,3),"gold"), el((2,6,13),(14,7,14),"gold"), el((2,6,3),(3,7,13),"gold"), el((13,6,3),(14,7,13),"gold"),
       el((3,6.5,7.5),(13,7.5,8.5),"gold"), el((7.5,6.5,3),(8.5,7.5,13),"gold"), el((7,2,7),(9,6,9),"gem"), el((7.5,0,7.5),(8.5,2,8.5),"gem")]
for x, z in ((2,2),(13,2),(2,13),(13,13),(2,7.5),(13,7.5)):
    els += [el((x,7,z),(x+1,10,z+1),"wax"), el((x+.25,10,z+.25),(x+.75,11.5,z+.75),"flame"), el((x+.25,3,z+.25),(x+.75,6,z+.75),"gem")]
dump(A / "models/block/lustre_cristal.json", model({"gold":"ouro_real","wax":"cera","flame":"brasa","gem":"cristal_lustre","particle":"ouro_real"}, els))
def seat(name, back, crest):
    els = [el((x,0,z),(x+2,6,z+2),"gold") for x in (2,12) for z in (2,12)]
    els += [el((2,6,2),(14,8,14),"gold"), el((3,8,2.5),(13,9.5,12),"velvet"), el((2,8,12),(4,back,14),"gold"),
            el((12,8,12),(14,back,14),"gold"), el((4,9,12.5),(12,back-1,13.5),"velvet"), el((4,back-1,12),(12,back,14),"gold"),
            el((1.5,11,3),(3.5,12,12),"gold"), el((12.5,11,3),(14.5,12,12),"gold"),
            el((2,8,3),(3,11,4),"gold"), el((13,8,3),(14,11,4),"gold")]
    if crest:
        els += [el((6,back,12),(10,back+2,14),"gold"), el((7,back+2,12.5),(9,back+4,13.5),"gem"),
                el((2,back,12),(4,back+2,14),"gold"), el((12,back,12),(14,back+2,14),"gold")]
    dump(A / f"models/block/{name}.json", model({"gold":"ouro_real","velvet":"veludo_vermelho","gem":"cristal_yettus","particle":"ouro_real"}, els))
seat("poltrona_real", 18, False); seat("trono_real", 24, True)
# cristais das minas: cinco pontas inclinadas
els = [el((3,0,3),(13,2,13),"rock")]
for a, b, ang, ax in (((6,1,6),(10,14,10),0,"z"), ((3,1,4),(6,10,7),22.5,"z"), ((10,1,9),(13,9,12),-22.5,"z"),
                      ((9,1,3),(11,7,5),22.5,"x"), ((4,1,10),(6,8,12),-22.5,"x")):
    e = el(a, b, "gem")
    if ang: e["rotation"] = {"origin": [(a[0]+b[0])/2, 1, (a[2]+b[2])/2], "axis": ax, "angle": ang}
    els.append(e)
dump(A / "models/block/cristal_yettus.json", model({"gem":"cristal_yettus","rock":"pedra_negra_nagdaar","particle":"cristal_yettus"}, els))
for n in ("lustre_cristal", "cristal_yettus"): simple(n); item(n)
def facing(n):
    state(n, {f"facing={f}": {"model": B + n, **({"y": y} if y else {})} for f, y in (("north",0),("east",90),("south",180),("west",270))}); item(n)
facing("poltrona_real"); facing("trono_real")
n = "tapecaria_flerin"
els = [el((-1,14.5,14),(17,15.5,15),"rod"), el((0,-1,14.5),(16,14.5,15),"cloth",("north","south")), el((0,-16,14.5),(16,-1,15),"tail",("north","south"))]
for e in els[1:]:
    for f in e["faces"].values(): f["uv"] = [0, 0, 16, 16]
dump(A / f"models/block/{n}.json", model({"rod":"ouro_real","cloth":n,"tail":n+"_ponta","particle":n}, els)); facing(n)
dump(A / "models/block/tapete_real.json", {"parent":"minecraft:block/carpet","textures":{"wool":B+"tapete_real"}}); simple("tapete_real"); item("tapete_real")

# --- porto: barril, caixa de peixe, rede, cabeço e âncora
def planks(base, seed):
    im = stone(base, 14, seed); d = ImageDraw.Draw(im)
    for x in range(0, 32, 6):
        d.line([(x, 0), (x, 31)], fill=shade(base, -45))
        d.line([(x + 1, 0), (x + 1, 31)], fill=shade(base, 20))
    return im
net = Image.new("RGBA", (N, N)); d = ImageDraw.Draw(net)
for k in range(-32, 64, 7):
    d.line([(k, 0), (k + 31, 31)], fill=(196, 170, 120, 255)); d.line([(k, 0), (k - 31, 31)], fill=(166, 140, 96, 255))
d.line([(0, 1), (31, 1)], fill=(120, 92, 56, 255), width=3)
for x in (5, 16, 27): d.ellipse([x - 3, 0, x + 2, 5], fill=(176, 60, 44, 255))
fish = stone((112, 138, 152), 18, 52); d = ImageDraw.Draw(fish)
for y in range(3, 32, 8):
    for x in range(1 + (y % 16) // 2, 30, 14):
        d.ellipse([x, y, x + 10, y + 4], fill=(184, 202, 212, 255), outline=(70, 90, 104, 255))
        d.polygon([(x + 10, y + 2), (x + 13, y), (x + 13, y + 4)], fill=(150, 172, 186, 255)); d.point((x + 2, y + 1), fill=(20, 24, 28, 255))
extra = {"madeira_porto": planks((136, 92, 52), 50), "terra_vaso": stone((86, 60, 40), 30, 51), "peixes": fish, "rede_pesca": net}
tex.update(extra)
for n, im in extra.items(): im.save(A / f"textures/block/{n}.png")
els = [el((4,0,4),(12,16,12),"wood"), el((3,1,3),(13,15,13),"wood"), el((2,3,4),(14,13,12),"wood"), el((4,3,2),(12,13,14),"wood")]
for y in (3, 11.5): els += [el((1.8,y,3.8),(14.2,y+1.5,12.2),"iron"), el((3.8,y,1.8),(12.2,y+1.5,14.2),"iron")]
dump(A / "models/block/barril_porto.json", model({"wood":"madeira_porto","iron":"ferro_escuro","particle":"madeira_porto"}, els))
els = [el((1,0,2),(15,2,14),"wood"), el((1,2,2),(15,7,3),"wood"), el((1,2,13),(15,7,14),"wood"),
       el((1,2,3),(2,7,13),"wood"), el((14,2,3),(15,7,13),"wood"), el((2,2,3),(14,5.5,13),"fish"), el((4,5.5,5),(11,6.5,10),"fish")]
dump(A / "models/block/caixa_peixe.json", model({"wood":"madeira_porto","fish":"peixes","particle":"madeira_porto"}, els))
els = [el((3,0,3),(13,2,13),"iron"), el((5,2,5),(11,10,11),"iron"), el((3.5,10,3.5),(12.5,13,12.5),"iron"), el((4.5,4,4.5),(11.5,7,11.5),"rope")]
dump(A / "models/block/cabeco_amarracao.json", model({"iron":"ferro_escuro","rope":"rede_pesca","particle":"ferro_escuro"}, els))
els = [el((7,1,7),(9,14,9),"iron"), el((3,11,7),(13,12.5,9),"iron"), el((6,14,7),(10,15,9),"iron"), el((6,15,7),(7,16,9),"iron"),
       el((9,15,7),(10,16,9),"iron"), el((2,0,7),(14,2,9),"iron"), el((2,2,7),(4,5,9),"iron"), el((12,2,7),(14,5,9),"iron"),
       el((1,4,7),(5,5.5,9),"iron"), el((11,4,7),(15,5.5,9),"iron")]
dump(A / "models/block/ancora.json", model({"iron":"ferro_escuro","particle":"ferro_escuro"}, els))
els = [el((0,0,15),(16,16,15.5),"net",("north","south"))]
dump(A / "models/block/rede_pesca.json", model({"net":"rede_pesca","particle":"rede_pesca"}, els))
for n in ("barril_porto", "caixa_peixe", "cabeco_amarracao"): simple(n); item(n)
for n in ("ancora", "rede_pesca"): facing(n)
vp = A / "models/block/vaso_ipe.json"; vm = json.loads(vp.read_text())
vm["textures"]["soil"] = B + "terra_vaso"; vm["elements"].append(el((4.5,7.5,4.5),(11.5,7.8,11.5),"soil")); dump(vp, vm)

# --- interiores: lareira, mesa de mapas, estante e canecas
chart = stone((214, 190, 140), 14, 60); d = ImageDraw.Draw(chart); ink = (96, 66, 40, 255)
d.line([(2, 6), (9, 10), (14, 16), (16, 16), (22, 21), (30, 24)], fill=(70, 112, 150, 255), width=2)
d.line([(29, 3), (22, 9), (16, 16), (9, 23), (5, 30)], fill=(70, 112, 150, 255), width=2)
for x, y in ((16, 16), (7, 25), (25, 7), (24, 27)): d.rectangle([x - 1, y - 1, x + 1, y + 1], fill=(160, 40, 36, 255))
for x, y in ((6, 16), (10, 4), (27, 14)): d.polygon([(x - 2, y + 2), (x, y - 2), (x + 2, y + 2)], outline=ink)
d.rectangle([0, 0, 31, 31], outline=ink)
books = stone((60, 40, 28), 8, 61); d = ImageDraw.Draw(books); r = random.Random(62)
for top in (1, 17):
    x = 1
    while x < 29:
        w, h = r.randint(2, 4), r.randint(10, 14)
        colour = r.choice([(140, 46, 40), (46, 84, 60), (50, 62, 110), (120, 88, 44), (96, 52, 108)])
        d.rectangle([x, top + 14 - h, min(30, x + w - 1), top + 13], fill=shade(colour, 0))
        d.line([(x, top + 16 - h), (min(30, x + w - 1), top + 16 - h)], fill=(222, 180, 90, 255))
        x += w + 1
extra = {"mapa_verden": chart, "lombadas": books}
tex.update(extra)
for n, im in extra.items(): im.save(A / f"textures/block/{n}.png")
els = [el((0,0,6),(4,12,16),"rock"), el((12,0,6),(16,12,16),"rock"), el((4,0,13),(12,12,16),"soot"), el((0,12,4),(16,14,16),"rock"),
       el((3,14,9),(13,16,16),"rock"), el((0,0,4),(16,1,6),"rock"), el((4,0,6),(12,1,13),"soot"),
       el((5,1,8),(11,3,10),"wood"), el((6,3,9),(10,5,11),"coal")]
dump(A / "models/block/lareira_pedra.json", model({"rock":"pedra_negra_tijolos","soot":"ferro_escuro","wood":"madeira_porto","coal":"brasa","particle":"pedra_negra_tijolos"}, els))
els = [el((x,0,z),(x+2,11,z+2),"wood") for x in (1,13) for z in (1,13)]
els += [el((0,11,0),(16,13,16),"wood"), el((1,13,1),(15,13.2,15),"map"), el((3,13.2,3),(4,15,4),"wax"), el((10,13.2,9),(11,14.5,10),"iron")]
dump(A / "models/block/mesa_mapas.json", model({"wood":"madeira_porto","map":"mapa_verden","wax":"cera","iron":"ferro_escuro","particle":"madeira_porto"}, els))
els = [el((0,0,8),(1,16,16),"wood"), el((15,0,8),(16,16,16),"wood"), el((1,0,15),(15,16,16),"wood")]
els += [el((1,y,8),(15,y+1,15),"wood") for y in (0,7.5,15)]
els.append(el((1,1,9),(15,15,10),"books",("north",)))
els[-1]["faces"]["north"]["uv"] = [0, 0, 16, 16]
dump(A / "models/block/estante_grimorios.json", model({"wood":"madeira_porto","books":"lombadas","particle":"madeira_porto"}, els))
els = []
for x, z in ((2,3),(9,7),(4,10)):
    els += [el((x,0,z),(x+4,5,z+4),"wood"), el((x,1,z),(x+4,1.8,z+4),"iron"), el((x+4,1,z+1.5),(x+5,4,z+2.5),"wood"), el((x+.5,5,z+.5),(x+3.5,5.8,z+3.5),"foam")]
dump(A / "models/block/canecas.json", model({"wood":"madeira_porto","iron":"ferro_escuro","foam":"cera","particle":"madeira_porto"}, els))
for n in ("mesa_mapas", "canecas"): simple(n); item(n)
for n in ("lareira_pedra", "estante_grimorios"): facing(n)

names = {
 "lareira_pedra":("Lareira de pedra","Stone Fireplace"), "mesa_mapas":("Mesa de mapas","Map Table"),
 "estante_grimorios":("Estante de grimórios","Grimoire Shelf"), "canecas":("Canecas","Tankards"),
 "barril_porto":("Barril do porto","Harbor Barrel"), "caixa_peixe":("Caixa de peixes","Fish Crate"),
 "cabeco_amarracao":("Cabeço de amarração","Mooring Bollard"), "ancora":("Âncora","Anchor"), "rede_pesca":("Rede de pesca","Fishing Net"),
 "lustre_cristal":("Lustre de cristal","Crystal Chandelier"), "poltrona_real":("Poltrona real","Royal Armchair"),
 "trono_real":("Trono real","Royal Throne"), "tapecaria_flerin":("Tapeçaria de Flerin","Flerin Tapestry"),
 "tapete_real":("Tapete real","Royal Rug"), "cristal_yettus":("Cristais de Yettus","Yettus Crystals"),
 "marmore_montainezz":("Mármore de Montainezz","Montainezz Marble"), "marmore_tijolos":("Tijolos de mármore","Marble Bricks"),
 "marmore_lavrado":("Mármore lavrado","Carved Marble"), "marmore_coluna":("Coluna de mármore","Marble Column"),
 "marmore_escada":("Escada de mármore","Marble Stairs"), "marmore_laje":("Laje de mármore","Marble Slab"),
 "pedra_negra_nagdaar":("Pedra negra de Nagdaar","Nagdaar Black Stone"), "pedra_negra_tijolos":("Tijolos de pedra negra","Black Stone Bricks"),
 "pedra_negra_rachada":("Tijolos negros rachados","Cracked Black Bricks"), "pedra_negra_lavrada":("Pedra negra lavrada","Carved Black Stone"),
 "pedra_negra_escada":("Escada de pedra negra","Black Stone Stairs"), "pedra_negra_laje":("Laje de pedra negra","Black Stone Slab"),
 "pedra_negra_muro":("Muro de pedra negra","Black Stone Wall"), "arenito_lavrado_flerin":("Arenito lavrado de Flerin","Carved Flerin Sandstone"),
 "vitral_purpura":("Vitral púrpura","Purple Stained Window"), "candelabro_veroogh":("Candelabro de chama púrpura","Purple Flame Candelabrum"),
 "poste_chama_palida":("Lampião de chama pálida","Pale Flame Lantern"), "braseiro_ferro":("Braseiro de ferro","Iron Brazier"),
 "vaso_ipe":("Vaso de ipê rosa","Pink Ipe Pot"), "estandarte_jord":("Estandarte de Jord","Banner of Jord"),
 "estandarte_flerin":("Estandarte de Flerin","Banner of Flerin")}
for loc, i in (("pt_br", 0), ("en_us", 1)):
    f = A / f"lang/{loc}.json"; text = f.read_text(); data = json.loads(text)
    for n, v in names.items():
        key = f"block.verden_world.{n}"
        if key in data:
            text = text.replace(f'"{key}": {json.dumps(data[key], ensure_ascii=False)}', f'"{key}": {json.dumps(v[i], ensure_ascii=False)}')
        else:
            text = text.rstrip()[:-1].rstrip() + f',\n  "{key}": {json.dumps(v[i], ensure_ascii=False)}\n}}\n'
    json.loads(text); f.write_text(text)
for n in names:
    dump(D / f"loot_table/blocks/{n}.json", {"type":"minecraft:block","pools":[{"rolls":1,"entries":[{"type":"minecraft:item","name":"verden_world:"+n}],"conditions":[{"condition":"minecraft:survives_explosion"}]}]})
def recipe(name, items, count):
    dump(D / f"recipe/{name}.json", {"type":"minecraft:crafting_shapeless","ingredients":[{"item":i} for i in items],"result":{"id":"verden_world:"+name,"count":count}})
V = "verden_world:"
for name, src in (("marmore_tijolos","marmore_montainezz"), ("pedra_negra_tijolos","pedra_negra_nagdaar")): recipe(name, [V+src]*4, 4)
for name, src in (("marmore_lavrado","marmore_tijolos"), ("marmore_coluna","marmore_montainezz"), ("marmore_escada","marmore_tijolos"),
                  ("pedra_negra_lavrada","pedra_negra_tijolos"), ("pedra_negra_escada","pedra_negra_tijolos"), ("pedra_negra_muro","pedra_negra_tijolos")):
    extra = {"marmore_lavrado":"minecraft:quartz","marmore_coluna":"minecraft:bone_meal","marmore_escada":"minecraft:stick",
             "pedra_negra_lavrada":"minecraft:flint","pedra_negra_escada":"minecraft:stick","pedra_negra_muro":"minecraft:cobblestone"}[name]
    recipe(name, [V+src, extra], 1)
recipe("marmore_laje", [V+"marmore_tijolos"], 2); recipe("pedra_negra_laje", [V+"pedra_negra_tijolos"], 2)
recipe("pedra_negra_rachada", [V+"pedra_negra_tijolos","minecraft:gravel"], 1)
recipe("arenito_lavrado_flerin", ["minecraft:chiseled_sandstone","minecraft:gold_nugget"], 1)
recipe("vitral_purpura", ["minecraft:glass","minecraft:purple_dye"], 1)
recipe("braseiro_ferro", ["minecraft:iron_ingot","minecraft:coal","minecraft:iron_bars"], 1)
recipe("vaso_ipe", ["minecraft:flower_pot","minecraft:pink_petals"], 1)
recipe("lustre_cristal", ["minecraft:gold_ingot","minecraft:glass","minecraft:candle"], 1)
recipe("poltrona_real", ["minecraft:red_wool","minecraft:gold_nugget","minecraft:oak_stairs"], 1)
recipe("trono_real", [V+"poltrona_real","minecraft:gold_block"], 1)
recipe("tapecaria_flerin", [V+"estandarte_flerin","minecraft:red_wool"], 1)
recipe("tapete_real", ["minecraft:red_carpet","minecraft:gold_nugget"], 1)
recipe("barril_porto", ["minecraft:barrel","minecraft:iron_nugget"], 1)
recipe("caixa_peixe", ["minecraft:barrel","minecraft:cod"], 1)
recipe("cabeco_amarracao", ["minecraft:iron_ingot","minecraft:lead"], 1)
recipe("ancora", ["minecraft:iron_ingot","minecraft:iron_block"], 1)
recipe("rede_pesca", ["minecraft:string","minecraft:string","minecraft:stick"], 2)
recipe("lareira_pedra", [V+"pedra_negra_tijolos","minecraft:campfire"], 1)
recipe("mesa_mapas", ["minecraft:crafting_table","minecraft:map"], 1)
recipe("estante_grimorios", ["minecraft:bookshelf","minecraft:book"], 1)
recipe("canecas", ["minecraft:bowl","minecraft:wheat"], 1)
recipe("cristal_yettus", ["minecraft:amethyst_shard","minecraft:orange_dye"], 1)
tags = R / "data/minecraft/tags/block"
pick = json.loads((tags/"mineable/pickaxe.json").read_text())
for n in names:
    if not n.startswith(("estandarte", "vitral", "vaso", "tapecaria", "tapete", "poltrona", "trono", "rede", "caixa", "barril", "mesa", "estante", "canecas")) and V+n not in pick["values"]: pick["values"].append(V+n)
dump(tags/"mineable/pickaxe.json", pick)
dump(tags/"walls.json", {"values":[V+wall]})

keys = list(tex)
sheet = Image.new("RGBA", (8*36, ((len(keys)+7)//8)*36), (128,128,128,255))
for k, n in enumerate(keys): sheet.alpha_composite(tex[n], ((k%8)*36+2, (k//8)*36+2))
sheet.resize((sheet.width*3, sheet.height*3), Image.NEAREST).save("/tmp/sheet2.png")

# Fogo e cintilação por cima das peças geradas.
import animar_decoracao
animar_decoracao.main()
