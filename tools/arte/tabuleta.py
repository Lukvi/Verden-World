"""Ícone da tabuleta de taverna: placa de madeira pendurada, com uma caneca.

    cd tools/arte && python3 tabuleta.py
"""
from PIL import Image

A = '../../src/main/resources/assets/verden_world'
ART = [
    "................",
    ".iiiiiiiiiiiiii.",
    "...k........k...",
    "...k........k...",
    ".oooooooooooooo.",
    ".owwwwwwwwwwwwo.",
    ".owwweeeeewwwwo.",
    ".owwwcccccwwwwo.",
    ".owwwcgcgcccwwo.",
    ".owwwcgcgcwcwwo.",
    ".owwwcgcgcccwwo.",
    ".owwwcccccwwwwo.",
    ".owwwwwwwwwwwwo.",
    ".oooooooooooooo.",
    "................",
    "................",
]
C = {'i': (60, 60, 66), 'k': (110, 110, 118), 'o': (70, 44, 24), 'w': (150, 104, 58),
     'e': (244, 236, 214), 'c': (214, 172, 84), 'g': (236, 200, 110)}
img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
for y, row in enumerate(ART):
    for x, c in enumerate(row):
        if c != '.':
            img.putpixel((x, y), C[c] + (255,))
img.save(f'{A}/textures/item/tabuleta_taverna.png')
