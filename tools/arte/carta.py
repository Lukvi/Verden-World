"""Ícone da carta: envelope com lacre.

    cd tools/arte && python3 carta.py
"""
from PIL import Image

A = '../../src/main/resources/assets/verden_world'
ART = [
    "................",
    "................",
    "................",
    ".oooooooooooooo.",
    ".odppppppppppdo.",
    ".opdppppppppdpo.",
    ".oppdppppppdppo.",
    ".opppdrrrrdpppo.",
    ".oppppRgrrppppo.",
    ".opppsrrrrspppo.",
    ".oppspprrppsppo.",
    ".opsppppppppspo.",
    ".oooooooooooooo.",
    "................",
    "................",
    "................",
]
C = {'o': (92, 70, 44), 'p': (238, 226, 196), 'd': (190, 168, 128), 's': (212, 195, 158),
     'r': (150, 36, 30), 'R': (188, 58, 44), 'g': (232, 192, 88)}
img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
for y, row in enumerate(ART):
    for x, c in enumerate(row):
        if c != '.':
            img.putpixel((x, y), C[c] + (255,))
img.save(f'{A}/textures/item/carta.png')
