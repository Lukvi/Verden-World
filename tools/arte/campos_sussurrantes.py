"""Texturas 16x16 das plantas dos Campos Sussurrantes."""
import pathlib
import random

from PIL import Image

OUT = pathlib.Path(__file__).resolve().parents[2] / "src/main/resources/assets/verden_world/textures/block"
random.seed(11)


def canvas():
    return Image.new("RGBA", (16, 16), (0, 0, 0, 0))


def flower():
    image = canvas()
    stem = (52, 104, 92, 255)
    for base, top, lean in ((5, 7, -1), (10, 4, 1), (8, 10, 0)):
        for y in range(top, 16):
            image.putpixel((base if y > top + 2 else base + lean, y), stem)
        x = base + lean
        for dx, dy, tone in ((0, -2, 2), (-1, -1, 1), (1, -1, 1), (0, -1, 3), (-2, 0, 0), (-1, 0, 2), (0, 0, 3),
                             (1, 0, 2), (2, 0, 0), (0, 1, 1)):
            color = [(70, 150, 220), (110, 200, 245), (170, 235, 255), (240, 255, 255)][tone]
            if 0 <= x + dx < 16 and 0 <= top + dy < 16:
                image.putpixel((x + dx, top + dy), color + (255,))
    for x, y in ((3, 13), (4, 12), (12, 14), (11, 13)):
        image.putpixel((x, y), (78, 140, 110, 255))
    return image


def golden_grass():
    image = canvas()
    for blade in range(11):
        x, lean = blade * 16 // 11 + random.randrange(2), random.choice([-1, 0, 1])
        top = random.randrange(2, 8)
        for y in range(top, 16):
            shift = lean if y < top + 3 else 0
            tone = (246, 220, 128) if y < top + 2 else (214, 172, 74) if y < 11 else (150, 128, 56)
            image.putpixel((min(15, max(0, x + shift)), y), tone + (255,))
        if top < 5:  # espiga
            for dx in (-1, 1):
                image.putpixel((min(15, max(0, x + lean + dx)), top + 1), (255, 238, 170, 255))
    return image


def silver_leaves():
    image = canvas()
    shades = [(120, 150, 160), (158, 188, 194), (192, 214, 218), (220, 236, 238), (246, 252, 252)]
    for x in range(16):
        for y in range(16):
            if random.random() < 0.86:
                image.putpixel((x, y), shades[random.choice([0, 1, 1, 2, 2])] + (255,))
    for _ in range(22):
        x, y, tone = random.randrange(16), random.randrange(16), random.choice([2, 3, 3])
        for dx, dy, lift in ((0, 0, 1), (1, 0, 0), (-1, 0, 0), (0, 1, -1), (1, 1, -1)):
            image.putpixel(((x + dx) % 16, (y + dy) % 16), shades[max(0, min(4, tone + lift))] + (255,))
    return image


flower().save(OUT / "flor_sussurrante.png")
golden_grass().save(OUT / "capim_dourado.png")
silver_leaves().save(OUT / "folhas_prateadas.png")
