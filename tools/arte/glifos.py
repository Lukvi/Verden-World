#!/usr/bin/env python3
"""Figuras brancas 16x16 das habilidades; o jogo tinge cada uma com a cor da escola."""
from pathlib import Path
from PIL import Image, ImageDraw, ImageFilter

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


def flame(d):
    d.polygon([(8, 0), (10, 4), (13, 7), (13, 11), (10, 15), (5, 15), (2, 11), (3, 7), (5, 9), (5, 4)], fill=W)
    d.polygon([(8, 7), (10, 11), (9, 13), (6, 13), (5, 11)], fill=G)


def snow(d):
    for a, b in (((7, 0), (7, 15)), ((1, 4), (14, 11)), ((1, 11), (14, 4))):
        d.line([a, b], fill=W, width=2)
    for a, b in (((5, 1), (7, 3)), ((10, 1), (8, 3)), ((5, 14), (7, 12)), ((10, 14), (8, 12))):
        d.line([a, b], fill=W)


def gust(d):
    for y, end in ((3, 11), (7, 14), (11, 9)):
        d.line([(0, y), (end, y)], fill=W, width=2)
        d.arc([end - 3, y - 3, end + 1, y + 1], 180, 90, fill=W, width=2)


def lift(d):
    d.polygon([(8, 0), (13, 5), (9, 5), (9, 9), (6, 9), (6, 5), (3, 5)], fill=W)
    d.arc([1, 8, 14, 15], 0, 180, fill=G, width=2)


def drop(d):
    d.polygon([(8, 0), (13, 9), (3, 9)], fill=W)
    d.ellipse([3, 5, 13, 15], fill=W)
    d.arc([5, 7, 11, 13], 90, 180, fill=G, width=2)


def sand(d):
    d.polygon([(2, 1), (13, 1), (8, 8), (7, 8)], fill=W)
    d.polygon([(7, 8), (8, 8), (13, 14), (2, 14)], fill=G)
    d.line([(1, 0), (14, 0)], fill=W, width=2)
    d.line([(1, 15), (14, 15)], fill=W, width=2)


def mist(d):
    d.ellipse([1, 4, 8, 11], fill=W)
    d.ellipse([5, 1, 13, 9], fill=W)
    d.ellipse([9, 5, 15, 11], fill=W)
    for y, a, b in ((12, 2, 9), (14, 5, 14)):
        d.line([(a, y), (b, y)], fill=G, width=1)


def sun(d):
    d.ellipse([4, 4, 11, 11], fill=W)
    for a, b in (((7, 0), (7, 2)), ((7, 13), (7, 15)), ((0, 7), (2, 7)), ((13, 7), (15, 7)),
                 ((2, 2), (3, 3)), ((12, 12), (13, 13)), ((13, 2), (12, 3)), ((2, 13), (3, 12))):
        d.line([a, b], fill=W, width=2)


def blast(d):
    d.polygon([(8, 0), (10, 5), (15, 3), (12, 8), (15, 12), (10, 11), (8, 15), (6, 11), (1, 13), (4, 8),
               (0, 3), (6, 5)], fill=W)
    d.ellipse([6, 6, 9, 9], fill=G)


def bug(d):
    d.ellipse([4, 4, 11, 14], fill=W)
    d.ellipse([6, 1, 9, 4], fill=W)
    for y in (6, 9, 12):
        d.line([(0, y - 1), (4, y)], fill=G)
        d.line([(11, y), (15, y - 1)], fill=G)
    d.line([(7, 6), (7, 13)], fill=CLEAR)


def clock(d):
    d.ellipse([1, 1, 14, 14], outline=W, width=2)
    d.line([(7, 7), (7, 3)], fill=W, width=2)
    d.line([(7, 7), (11, 9)], fill=W, width=2)


def skull(d):
    d.ellipse([2, 0, 13, 11], fill=W)
    d.rectangle([5, 9, 10, 14], fill=W)
    d.ellipse([4, 4, 6, 7], fill=CLEAR)
    d.ellipse([9, 4, 11, 7], fill=CLEAR)
    for x in (6, 9):
        d.line([(x, 12), (x, 14)], fill=CLEAR)


def dragon(d):
    d.polygon([(1, 6), (7, 2), (9, 0), (10, 3), (14, 0), (12, 5), (15, 8), (9, 8), (13, 12), (6, 11),
               (2, 14), (4, 9)], fill=W)
    d.rectangle([8, 4, 9, 5], fill=CLEAR)


def detail(image):
    """Amplia a silhueta, arredonda, clareia o topo e escurece a borda de baixo."""
    big = image.resize((128, 128), Image.NEAREST).filter(ImageFilter.GaussianBlur(3))
    mask = big.getchannel("A").point(lambda v: 255 if v > 118 else 0)
    tone = image.convert("L").resize((128, 128), Image.BICUBIC)
    inner = mask.filter(ImageFilter.MinFilter(9))
    out = Image.new("RGBA", (128, 128), CLEAR)
    px, m, i, t = out.load(), mask.load(), inner.load(), tone.load()
    for y in range(128):
        light = 1.08 - 0.38 * y / 127
        for x in range(128):
            if not m[x, y]:
                continue
            base = 255 if t[x, y] > 200 else 185
            value = base * light
            if not i[x, y]:
                value *= 0.62
            elif y > 7 and not i[x, y - 7]:
                value = 255
            value = max(0, min(255, int(value)))
            px[x, y] = (value, value, value, 255)
    return out.resize((32, 32), Image.LANCZOS)


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    glyphs = (bolt, rain, nova, summon, heal, shield, blade, wing, eye, spiral, paw, portal, heart, coin,
              wall, totem, ghost,
              flame, snow, gust, lift, drop, sand, mist, sun, blast, bug, clock, skull, dragon)
    for draw in glyphs:
        image = Image.new("RGBA", (16, 16), CLEAR)
        draw(ImageDraw.Draw(image))
        detail(image).save(OUT / f"{draw.__name__}.png")
    print(f"{len(glyphs)} figuras de magia")


if __name__ == "__main__":
    main()
