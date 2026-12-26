#!/usr/bin/env python3
"""Figuras brancas 16x16 das habilidades; o jogo tinge cada uma com a cor da escola."""
from pathlib import Path
from PIL import Image, ImageDraw

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/verden_world/textures/gui/magic"
W = (255, 255, 255, 255)
G = (170, 170, 170, 255)
CLEAR = (0, 0, 0, 0)


def bolt(d):
    d.polygon([(9, 0), (3, 9), (7, 9), (5, 15), (13, 6), (9, 6), (12, 0)], fill=W)


def rain(d):
    for x, y in ((2, 1), (8, 3), (12, 0), (4, 8), (10, 10)):
        d.line([(x + 2, y), (x, y + 4)], fill=W, width=2)


def nova(d):
    d.ellipse([5, 5, 10, 10], fill=W)
    for a, b in (((7, 0), (7, 3)), ((7, 12), (7, 15)), ((0, 7), (3, 7)), ((12, 7), (15, 7)),
                 ((2, 2), (4, 4)), ((11, 11), (13, 13)), ((13, 2), (11, 4)), ((2, 13), (4, 11))):
        d.line([a, b], fill=G, width=2)


def summon(d):
    d.ellipse([5, 1, 10, 6], fill=W)
    d.polygon([(3, 12), (5, 7), (10, 7), (12, 12)], fill=W)
    d.arc([0, 9, 15, 15], 0, 360, fill=G)


def heal(d):
    d.rectangle([6, 2, 9, 13], fill=W)
    d.rectangle([2, 6, 13, 9], fill=W)


def shield(d):
    d.polygon([(2, 2), (13, 2), (13, 8), (8, 14), (7, 14), (2, 8)], fill=W)
    d.polygon([(5, 5), (10, 5), (10, 8), (8, 11), (7, 11), (5, 8)], fill=G)


def blade(d):
    d.polygon([(12, 1), (14, 1), (14, 3), (6, 11), (4, 9)], fill=W)
    d.line([(2, 8), (7, 13)], fill=G, width=2)
    d.line([(4, 11), (1, 14)], fill=W, width=2)


def wing(d):
    d.polygon([(1, 12), (4, 4), (14, 1), (11, 5), (14, 6), (9, 8), (11, 10), (5, 11)], fill=W)


def eye(d):
    d.polygon([(0, 8), (4, 4), (11, 4), (15, 8), (11, 11), (4, 11)], fill=W)
    d.ellipse([5, 5, 10, 10], fill=CLEAR)
    d.rectangle([7, 7, 8, 8], fill=W)


def spiral(d):
    d.arc([1, 1, 14, 14], 180, 90, fill=W, width=2)
    d.arc([4, 4, 11, 11], 0, 270, fill=W, width=2)
    d.rectangle([7, 7, 8, 8], fill=W)


def paw(d):
    d.ellipse([4, 8, 11, 14], fill=W)
    for box in ([1, 5, 4, 8], [4, 1, 7, 5], [9, 1, 12, 5], [12, 5, 15, 8]):
        d.ellipse(box, fill=W)


def portal(d):
    d.ellipse([3, 0, 12, 15], outline=W, width=2)
    d.ellipse([6, 4, 9, 11], fill=G)


def heart(d):
    d.ellipse([1, 2, 8, 9], fill=W)
    d.ellipse([7, 2, 14, 9], fill=W)
    d.polygon([(1, 7), (14, 7), (8, 14), (7, 14)], fill=W)


def coin(d):
    d.ellipse([2, 2, 13, 13], fill=W)
    d.rectangle([7, 5, 8, 10], fill=CLEAR)


def wall(d):
    for y, shift in ((2, 0), (6, 3), (10, 0)):
        for x in range(-shift, 16, 7):
            d.rectangle([max(0, x), y, min(15, x + 5), y + 2], fill=W)


def totem(d):
    d.rectangle([5, 0, 10, 15], fill=W)
    d.rectangle([1, 4, 14, 6], fill=G)
    for x, y in ((6, 2), (9, 2), (6, 9), (9, 9)):
        d.point((x, y), fill=CLEAR)


def ghost(d):
    d.ellipse([3, 1, 12, 10], fill=W)
    d.polygon([(3, 6), (12, 6), (13, 14), (10, 11), (8, 14), (6, 11), (2, 14)], fill=W)
    d.rectangle([5, 5, 6, 6], fill=CLEAR)
    d.rectangle([9, 5, 10, 6], fill=CLEAR)


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    glyphs = (bolt, rain, nova, summon, heal, shield, blade, wing, eye, spiral, paw, portal, heart, coin,
              wall, totem, ghost)
    for draw in glyphs:
        image = Image.new("RGBA", (16, 16), CLEAR)
        draw(ImageDraw.Draw(image))
        image.save(OUT / f"{draw.__name__}.png")
    print(f"{len(glyphs)} figuras de magia")


if __name__ == "__main__":
    main()
