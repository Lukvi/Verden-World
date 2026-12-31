#!/usr/bin/env python3
"""Fogo, cintilação e panos ondulando nas peças de decoração. Pode ser rodado várias vezes."""
import json, math, random
from pathlib import Path
from PIL import Image

A = Path(__file__).resolve().parent.parent / "src/main/resources/assets/verden_world"
TEX, MOD = A / "textures/block", A / "models/block"
N, FRAMES = 32, 16

def save(name, frames, frametime, interpolate):
    strip = Image.new("RGBA", (N, N * len(frames)))
    for k, frame in enumerate(frames): strip.paste(frame, (0, N * k))
    strip.save(TEX / f"{name}.png")
    (TEX / f"{name}.png.mcmeta").write_text(json.dumps({"animation": {"frametime": frametime, "interpolate": interpolate}}) + "\n")

def base(name): return Image.open(TEX / f"{name}.png").convert("RGBA").crop((0, 0, N, N))
def mix(a, b, t): return tuple(int(x + (y - x) * t) for x, y in zip(a, b))

def flame(core, mid, edge, seed):
    """Chama que sobe em laço: larga embaixo, línguas soltas em cima."""
    r = random.Random(seed); wobble = [r.uniform(0, math.tau) for _ in range(3)]
    out = []
    for k in range(FRAMES):
        phase, img = math.tau * k / FRAMES, Image.new("RGBA", (N, N))
        for y in range(N):
            h = 1 - y / (N - 1)                      # 0 na base, 1 na ponta
            sway = math.sin(phase + h * 6 + wobble[0]) * 3.2 * h + math.sin(2 * phase + h * 11 + wobble[1]) * 1.6 * h
            width = 12.5 * max(0, 1 - h) ** .6 * (.82 + .18 * math.sin(2 * phase - h * 9 + wobble[2])) * min(1, .55 + h * 3)
            for x in range(N):
                d = abs(x - 15.5 - sway) / width if width > .5 else 9
                if d > 1: continue
                heat = d * .75 + h * .55
                colour = mix(core, mid, min(1, heat / .55)) if heat < .55 else mix(mid, edge, min(1, (heat - .55) / .5))
                img.putpixel((x, y), colour + (255,))
        out.append(img)
    return out

def animated(name):
    """Já tem os quadros: animar de novo acumularia o sombreado."""
    return Image.open(TEX / f"{name}.png").height > N

def shimmer(name, strength, width=5):
    """Um brilho atravessa a peça na diagonal e some."""
    src, out = base(name), []
    for k in range(FRAMES):
        centre = -width + (62 + 2 * width) * k / FRAMES
        img = src.copy()
        for y in range(N):
            for x in range(N):
                c = src.getpixel((x, y))
                glint = max(0, 1 - abs(x + y - centre) / width) * strength
                if c[3] and glint: img.putpixel((x, y), mix(c[:3], (255, 255, 255), glint) + (c[3],))
        out.append(img)
    return out

def cloth(name, lag):
    """Dobras de luz e sombra descem pelo pano; o desenho e o recorte não mudam."""
    src, out = base(name), []
    for k in range(FRAMES):
        img = src.copy()
        for y in range(N):
            for x in range(N):
                c = src.getpixel((x, y))
                fold = math.sin(math.tau * (k / FRAMES - (y + lag) / 40) + x * .28) * .16
                if c[3]: img.putpixel((x, y), tuple(max(0, min(255, int(v * (1 + fold)))) for v in c[:3]) + (c[3],))
        out.append(img)
    return out

def embers(name):
    src, out = base(name), []
    for k in range(FRAMES):
        img = src.copy()
        for y in range(N):
            for x in range(N):
                c = src.getpixel((x, y))
                glow = 1 + .18 * math.sin(math.tau * k / FRAMES + x * .23 + y * .17)
                img.putpixel((x, y), tuple(min(255, int(v * glow)) for v in c[:3]) + (c[3],))
        out.append(img)
    return out

def plane(texture, x0, y0, x1, y1, z, angle=None):
    faces = {f: {"texture": "#" + texture, "uv": [0, 0, 16, 16]} for f in ("north", "south")}
    element = {"from": [x0, y0, z], "to": [x1, y1, z], "faces": faces, "shade": False}
    if angle: element["rotation"] = {"origin": [(x0 + x1) / 2, 8, z], "axis": "y", "angle": angle}
    return element

def cross(cx, cz, y0, height, width, texture="fire"):
    """Dois planos em X."""
    return [plane(texture, cx - width / 2, y0, cx + width / 2, y0 + height, cz, a) for a in (45, -45)]

def add_fire(model, texture, elements):
    path = MOD / f"{model}.json"; data = json.loads(path.read_text())
    data["textures"].pop("flame", None)
    data["textures"]["fire"] = "verden_world:block/" + texture
    # tira as chamas antigas (cubos) e as de uma execução anterior
    keep = [e for e in data["elements"] if not {f["texture"] for f in e["faces"].values()} & {"#flame", "#fire"}]
    data["elements"] = keep + elements
    path.write_text(json.dumps(data, indent=2, ensure_ascii=False) + "\n")

def main():
    save("fogo_quente", flame((255, 248, 200), (255, 160, 40), (200, 50, 20), 1), 2, False)
    save("fogo_purpura", flame((246, 230, 255), (176, 92, 240), (88, 30, 168), 2), 2, False)
    save("fogo_palido", flame((255, 255, 255), (170, 214, 245), (96, 144, 200), 3), 3, False)
    candles = []
    for x, top in ((2.5, 8), (7, 10), (11.5, 8)): candles += cross(x + 1, 8, top + 3.8, 4.5, 3.4)
    add_fire("candelabro_veroogh", "fogo_purpura", candles)
    add_fire("braseiro_ferro", "fogo_quente", cross(8, 8, 10.5, 10, 11))
    add_fire("lareira_pedra", "fogo_quente", [plane("fire", 4, 2.5, 12, 11, 9.5), plane("fire", 5, 2.5, 11, 8.5, 8)])
    add_fire("poste_chama_palida", "fogo_palido", cross(8, 8, 7, 4.8, 4.5))
    add_fire("lustre_cristal", "fogo_quente", [e for x, z in ((2, 2), (13, 2), (2, 13), (13, 13), (2, 7.5), (13, 7.5))
                                               for e in cross(x + .5, z + .5, 9.8, 3, 2)])
    if not animated("brasa"): save("brasa", embers("brasa"), 4, True)
    for name, strength in (("cristal_yettus", .55), ("cristal_lustre", .7), ("vitral_purpura", .35)):
        if not animated(name): save(name, shimmer(name, strength), 3, True)
    # Os estandartes de Jord têm desenho de outro autor e ficam como estão.
    for name in ("estandarte_flerin", "tapecaria_flerin"):
        if not animated(name): save(name, cloth(name, 0), 3, True)
        if not animated(name + "_ponta"): save(name + "_ponta", cloth(name + "_ponta", N), 3, True)

if __name__ == "__main__":
    main()
