"""Pele da baleia (256x128): azul-acinzentada no dorso, ventre claro com pregas, olhos e cracas."""
import pathlib
import random

from PIL import Image

OUT = pathlib.Path(__file__).resolve().parents[2] / "src/main/resources/assets/verden_world/textures/entity/fauna/baleia.png"
random.seed(11)
skin = Image.new("RGBA", (256, 128), (0, 0, 0, 0))
BACK, SIDE, BELLY = (38, 62, 88), (58, 88, 116), (196, 210, 214)


def noise(color, amount=7):
    d = random.randint(-amount, amount)
    return tuple(max(0, min(255, c + d)) for c in color) + (255,)


def mix(a, b, k):
    return tuple(int(x + (y - x) * k) for x, y in zip(a, b))


def box(u, v, w, h, d, kind="body"):
    """Pinta as seis faces no desdobramento de caixa do Minecraft. A face y+ é a de baixo no mundo."""
    for x in range(w):
        for z in range(d):
            top = mix(BACK, SIDE, abs(x - w / 2) / w)
            under = BELLY if x % 3 else mix(BELLY, SIDE, 0.45)
            if kind == "fin":
                top, under = SIDE, mix(BELLY, SIDE, 0.25)
            skin.putpixel((u + d + x, v + z), noise(top))
            skin.putpixel((u + d + w + x, v + z), noise(under))
    for x in range(2 * d + 2 * w):
        for y in range(h):
            k = y / max(1, h - 1)
            color = mix(BACK, SIDE, min(1, k * 2))
            if kind != "fin" and k > 0.68:
                color = BELLY if y % 2 else mix(BELLY, SIDE, 0.4)
            if kind == "fin":
                color = SIDE
            skin.putpixel((u + x, v + d + y), noise(color))


box(0, 0, 24, 20, 40)
box(0, 60, 22, 16, 20)
box(84, 60, 20, 3, 19)
box(128, 0, 2, 5, 8, "fin")
box(0, 96, 14, 12, 18)
box(64, 96, 8, 7, 14)
box(128, 20, 32, 2, 11, "fin")
box(128, 40, 18, 2, 7, "fin")
box(128, 52, 18, 2, 7, "fin")
# Boca e olhos nas laterais da cabeça (faces laterais começam em v=80).
for x in list(range(0, 20)) + list(range(42, 62)):
    skin.putpixel((x, 90), noise((24, 38, 56), 3))
for x0 in (13, 46):
    for x in range(x0, x0 + 3):
        for y in (87, 88):
            skin.putpixel((x, y), (12, 16, 24, 255))
    skin.putpixel((x0 + 1, 87), (235, 245, 255, 255))
# Cracas no focinho e no dorso.
for _ in range(45):
    x, y = random.randrange(20, 42), random.randrange(60, 74)
    skin.putpixel((x, y), noise((178, 188, 190), 14))
for _ in range(40):
    x, y = random.randrange(40, 64), random.randrange(0, 40)
    skin.putpixel((x, y), noise((96, 126, 150), 12))
OUT.parent.mkdir(parents=True, exist_ok=True)
skin.save(OUT)
