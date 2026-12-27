#!/usr/bin/env python3
"""Texturas do cartaz de imóveis e do posto da diligência (16x16)."""
import random
from pathlib import Path

from PIL import Image, ImageDraw

SAIDA = Path(__file__).resolve().parents[2] / "src/main/resources/assets/verden_world/textures/block"
INK = (74, 50, 34, 255)


def madeira(base, semente):
    r = random.Random(semente)
    img = Image.new("RGBA", (16, 16))
    for y in range(16):
        tom = r.randint(-9, 9) - (22 if y % 5 == 4 else 0)
        for x in range(16):
            grao = tom + r.randint(-5, 5)
            img.putpixel((x, y), tuple(max(0, min(255, c + grao)) for c in base) + (255,))
    return img


def cartaz():
    img = Image.new("RGBA", (16, 16), (222, 201, 156, 255))
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 15, 15], outline=(168, 138, 92, 255))
    d.polygon([(3, 7), (8, 2), (13, 7)], fill=(150, 62, 45, 255))  # telhado
    d.rectangle([4, 7, 12, 11], fill=(236, 226, 196, 255), outline=INK)
    d.rectangle([7, 8, 9, 11], fill=INK)
    d.line([3, 13, 12, 13], fill=INK)
    d.point((1, 1), fill=(60, 60, 66, 255))
    d.point((14, 1), fill=(60, 60, 66, 255))
    return img


def placa():
    img = madeira((176, 138, 88), 7)
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 15, 15], outline=INK)
    for y in (5, 10):  # "letras"
        for x in (3, 5, 6, 8, 10, 11, 12):
            d.line([x, y, x, y + 1], fill=INK)
    return img


def espelho():
    img = Image.new("RGBA", (16, 16), (170, 205, 214, 255))
    d = ImageDraw.Draw(img)
    for i, cor in enumerate(((225, 242, 246, 255), (198, 226, 233, 255))):
        d.line([3 + i * 3, 11, 9 + i * 3, 3], fill=cor)
    d.rectangle([0, 0, 15, 15], outline=(132, 160, 170, 255))
    return img


def main():
    SAIDA.mkdir(parents=True, exist_ok=True)
    cartaz().save(SAIDA / "cartaz_papel.png")
    madeira((142, 62, 48), 3).save(SAIDA / "cartaz_moldura.png")
    placa().save(SAIDA / "posto_placa.png")
    espelho().save(SAIDA / "espelho_vidro.png")
    madeira((96, 70, 46), 11).save(SAIDA / "posto_madeira.png")


if __name__ == "__main__":
    main()
