"""Pele do Cervo de Luar (a partir da do cervo), a camada que brilha e o ícone do galho."""
import pathlib
import random

from PIL import Image

A = pathlib.Path(__file__).resolve().parents[2] / "src/main/resources/assets/verden_world/textures"
random.seed(5)

base = Image.open(A / "entity/fauna/deer.png").convert("RGBA")
skin = Image.new("RGBA", base.size, (0, 0, 0, 0))
glow = Image.new("RGBA", base.size, (0, 0, 0, 0))
for x in range(base.width):
    for y in range(base.height):
        r, g, b, a = base.getpixel((x, y))
        if not a:
            continue
        light = (r * 3 + g * 6 + b) / 10 / 255
        value = 0.62 + 0.45 * light
        skin.putpixel((x, y), (min(255, int(222 * value)), min(255, int(232 * value)), min(255, int(246 * value)), a))


def paint(image, x, y, color):
    if 0 <= x < image.width and 0 <= y < image.height and base.getpixel((x, y))[3]:
        image.putpixel((x, y), color + (255,))


# Galhada: cada haste ocupa 4 de largura a partir destas origens.
for u, height in ((24, 8), (28, 8), (98, 5), (90, 6), (106, 4), (102, 5), (94, 6), (110, 4)):
    for x in range(u, u + 4):
        for y in range(22, 23 + height):
            tone = (170, 245, 255) if y < 25 else (120, 220, 250)
            paint(skin, x, y, tone)
            paint(glow, x, y, tone)
# Olhos nos dois lados da cabeça.
for x, y in ((64, 7), (65, 7), (72, 7), (73, 7)):
    paint(skin, x, y, (60, 210, 255))
    paint(glow, x, y, (90, 230, 255))
# Sardas de luz no dorso e nas ancas.
for _ in range(70):
    x, y = random.randrange(0, 44), random.randrange(0, 22)
    paint(skin, x, y, (200, 250, 255))
    paint(glow, x, y, (80, 180, 220))
skin.save(A / "entity/fauna/cervo_de_luar.png")
glow.save(A / "entity/fauna/cervo_de_luar_brilho.png")

icon = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
main = [(3, 14), (4, 13), (5, 12), (5, 11), (6, 10), (7, 9), (7, 8), (8, 7), (9, 6), (10, 5), (10, 4), (11, 3), (12, 2)]
tines = [(6, 7), (5, 6), (4, 5), (4, 4), (10, 7), (11, 7), (12, 6), (13, 5), (8, 4), (8, 3), (7, 2)]
for x, y in main + tines:
    for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
        if icon.getpixel((x + dx, y + dy))[3] == 0:
            icon.putpixel((x + dx, y + dy), (40, 90, 130, 255))
for x, y in main + tines:
    icon.putpixel((x, y), (150, 235, 255, 255))
for x, y in ((12, 2), (4, 4), (13, 5), (7, 2), (7, 9)):
    icon.putpixel((x, y), (255, 255, 255, 255))
icon.save(A / "item/galho_de_luar.png")
