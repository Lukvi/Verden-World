#!/usr/bin/env python3
"""Desenha os ícones do mapa GPS (textures/gui/gps). Rode de qualquer pasta."""
from pathlib import Path
from PIL import Image

OUT = Path(__file__).resolve().parent.parent / "src/main/resources/assets/verden_world/textures/gui/gps"
INK, WHITE = (22, 16, 12, 255), (255, 250, 236, 255)

GLYPHS = {
    "tavern": ["........", ".#####..", ".#####.#", ".#####.#", ".#####.#", ".######.", ".#####..", "........"],
    "inn": ["........", "#.......", "#.##....", "#.##.###", "########", "########", "#......#", "........"],
    "food": ["........", "..####..", ".##.###.", "###.####", "########", "########", ".######.", "........"],
    "shop": ["...##...", "..#..#..", ".######.", ".######.", ".##..##.", ".######.", ".######.", "........"],
    "tailor": ["........", "##....##", ".##..##.", "..####..", "...##...", "..#..#..", ".##..##.", "........"],
    "arms": [".......#", "......##", ".....##.", "#...##..", ".#.##...", "..##....", ".####...", "##..#..."],
    "health": ["........", "..####..", "..####..", "########", "########", "..####..", "..####..", "........"],
    "books": ["........", "###..###", "####.###", "########", "########", "########", "###..###", "........"],
    "temple": ["...##...", "..####..", "########", ".#.##.#.", ".#.##.#.", ".#.##.#.", "########", "........"],
    "landmark": ["...##...", "...##...", "########", ".######.", "..####..", ".######.", ".##..##.", "##....##"],
    "capital": ["........", "#..##..#", "##.##.##", "########", "########", "########", "........", "########"],
    "town": ["........", "...##...", "..####..", ".######.", "########", ".##..##.", ".##..##.", "........"],
    "person": ["...##...", "..####..", "..####..", "...##...", ".######.", "########", "########", "........"],
    "flag": [".#......", ".#####..", ".######.", ".#####..", ".#......", ".#......", ".#......", "###....."],
    "death": ["..####..", ".######.", "#..##..#", "#..##..#", "########", ".######.", "..#..#..", "........"],
    "mission": ["...##...", "...##...", "...##...", "...##...", "...##...", "........", "...##...", "...##..."],
}
COLORS = {
    "tavern": (217, 130, 43), "inn": (196, 81, 61), "food": (110, 156, 62), "shop": (50, 138, 124),
    "tailor": (164, 76, 152), "arms": (99, 110, 124), "health": (208, 80, 102), "books": (72, 98, 166),
    "temple": (190, 152, 46), "landmark": (126, 90, 190), "capital": (186, 140, 40), "town": (112, 98, 78),
    "mission": (214, 160, 20),
    "person": (44, 134, 170), "flag": (60, 150, 90), "death": (150, 44, 52),
}

def badge(name):
    """Medalhão redondo com aro, brilho no alto e sombra embaixo."""
    img = Image.new("RGBA", (16, 16))
    base = COLORS[name]
    for y in range(16):
        for x in range(16):
            d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if d <= 6.4:
                light = 1.22 - y * 0.03
                img.putpixel((x, y), tuple(min(255, int(c * light)) for c in base) + (255,))
            elif d <= 7.3:
                img.putpixel((x, y), (240, 208, 134, 255) if y < 8 else (176, 134, 72, 255))
            elif d <= 8.3:
                img.putpixel((x, y), INK)
    marks = [(4 + x, 4 + y) for y, row in enumerate(GLYPHS[name]) for x, c in enumerate(row) if c == "#"]
    for x, y in marks:
        img.putpixel((x, y + 1), tuple(int(c * 0.45) for c in base) + (255,))
    for x, y in marks:
        img.putpixel((x, y), WHITE)
    return img

def shape(rows, palette):
    img = Image.new("RGBA", (len(rows[0]), len(rows)))
    for y, row in enumerate(rows):
        for x, c in enumerate(row):
            if c != ".":
                img.putpixel((x, y), palette[c])
    return img

ARROW = shape([
    "................", ".......##.......", "......#oo#......", "......#oo#......",
    ".....#oooo#.....", ".....#oooo#.....", "....#oooooo#....", "....#oooooo#....",
    "...#oooooooo#...", "...#oooooooo#...", "..#oooooooooo#..", "..#oooo##oooo#..",
    ".#ooo##..##ooo#.", ".#o##......##o#.", ".##..........##.", "................",
], {"#": INK, "o": (110, 230, 244, 255)})

PIN = shape([
    ".....######.....", "...##yyyyyy##...", "..#yyyyyyyyyy#..", ".#yyyyy##yyyyy#.",
    ".#yyy##ww##yyy#.", ".#yyy#wwww#yyy#.", ".#yyy#wwww#yyy#.", ".#yyy##ww##yyy#.",
    ".#yyyyy##yyyyy#.", "..#yyyyyyyyyy#..", "...#dddddddd#...", "....#dddddd#....",
    ".....#dddd#.....", "......#dd#......", ".......##.......", "................",
], {"#": INK, "y": (232, 92, 214, 255), "d": (158, 48, 152, 255), "w": WHITE})

OUT.mkdir(parents=True, exist_ok=True)
for name in GLYPHS:
    badge(name).save(OUT / f"{name}.png")
ARROW.save(OUT / "arrow.png")
PIN.save(OUT / "pin.png")
sheet = Image.new("RGBA", (16 * 15, 16), (45, 70, 55, 255))
for i, f in enumerate([*GLYPHS, "arrow", "pin"]):
    sheet.alpha_composite(Image.open(OUT / f"{f}.png"), (i * 16, 0))
sheet.resize((16 * 15 * 5, 80), Image.NEAREST).save("/tmp/icones_gps.png")
