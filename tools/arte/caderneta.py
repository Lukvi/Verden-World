"""Ícone da Caderneta do Viajante.

    cd tools/arte && python3 caderneta.py
"""
from PIL import Image

A = '../../src/main/resources/assets/verden_world'
ART = [
    "................",
    "...ooooooooo....",
    "..oLLLLLLLLLo...",
    "..oLdLLLLLLLop..",
    "..oLdLLrrrLLop..",
    "..oLdLrRRRrLop..",
    "..oLdLrRgRrLop..",
    "..oLdLrRRRrLop..",
    "..oLdLLrrrLLop..",
    "..oLdLLLLLLLop..",
    "..oLdLggggLLop..",
    "..oLdLLLLLLLop..",
    "..oLLLLLLLLLop..",
    "...oooooooooopp.",
    ".......b...ppp..",
    ".......b........",
]
C = {'o': (52, 30, 18), 'L': (132, 78, 44), 'd': (96, 55, 30), 'r': (150, 36, 30), 'R': (188, 58, 44),
     'g': (232, 192, 88), 'p': (236, 222, 184), 'b': (46, 104, 96)}
img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
for y, row in enumerate(ART):
    for x, c in enumerate(row):
        if c != '.':
            img.putpixel((x, y), C[c] + (255,))
img.save(f'{A}/textures/item/caderneta.png')
