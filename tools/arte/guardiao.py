#!/usr/bin/env python3
"""Pele do Guardião Selado: arenito entalhado sobre a geometria do golem, com runas acesas.
Rode: python3 tools/arte/guardiao.py"""
from PIL import Image

# Três runas pequenas (fogo, gelo, raio) repetidas em alguns blocos da pedra.
GLYPHS = [{(7, 4), (6, 5), (8, 5), (5, 6), (9, 6), (6, 7), (8, 7), (7, 8), (7, 6)},
          set(), {(7, y) for y in range(4, 11)} | {(x, 7) for x in range(4, 11)} | {(5, 5), (9, 9), (9, 5), (5, 9)},
          set(), {(9, 3), (8, 4), (7, 5), (6, 6), (7, 6), (8, 6), (7, 7), (6, 8), (5, 9)}, set()]

BASE = 'src/main/resources/assets/verden_world/textures/entity/v2/'


def main():
    golem = Image.open(BASE + 'stone_golem.png').convert('RGBA')
    out = Image.new('RGBA', golem.size)
    w, h = golem.size
    for y in range(h):
        for x in range(w):
            r, g, b, a = golem.getpixel((x, y))
            if not a:
                continue
            light = (r * 30 + g * 59 + b * 11) / 100 / 125
            if r > 190 and b < 130:                     # brilho âmbar do golem vira azul-violeta
                color = (150, 190, 255)
            else:
                color = (int(min(255, 196 * light)), int(min(255, 164 * light)), int(min(255, 112 * light)))
                if (x % 16, y % 16) in GLYPHS[(x // 16 + y // 16 * 3) % len(GLYPHS)]:
                    color = (96, 214, 220)              # runas
                elif y % 16 == 0:
                    color = tuple(int(c * 0.6) for c in color)  # juntas dos blocos
            out.putpixel((x, y), color + (a,))
    out.save(BASE + 'sealed_guardian.png')


if __name__ == '__main__':
    main()
