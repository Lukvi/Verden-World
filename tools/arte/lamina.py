#!/usr/bin/env python3
"""Lâmina do Selo, em 3D. Rode: python3 tools/arte/lamina.py"""
import os
from PIL import Image
import itens
from itens import B, GOLD, sword

PALE = ('metal', (214, 206, 188)); EMBER = ('gem', (255, 122, 40))
ICE = ('gem', (146, 214, 255)); STORM = ('gem', (186, 140, 255))


def seal_blade():
    el, grip = sword(17, 3.2, 9.6, 5, mat=PALE, gmat=GOLD, pommel=GOLD)
    top = max(e[1][1] for e in el if e[2] == GOLD)
    for index, rune in enumerate((EMBER, ICE, STORM)):
        el.append(B(8, top + 2.5 + index * 4.2, 8, 1.4, 2.0, 1.9, rune, ('y', 45)))
    for s in (-1, 1):
        el.append(B(8 + s * 5.2, top - 1.0, 8, 1.6, 3.4, 1.4, GOLD, ('z', -22.5 * s)))
    return el, grip


def main():
    os.makedirs(itens.PREVIEW, exist_ok=True)
    elements, grip = seal_blade()
    tex = itens.build('seal_blade', elements, grip, True)
    mats = []
    for element in elements:
        if element[2] not in mats:
            mats.append(element[2])
    itens.preview.mats = mats
    itens.preview(elements, tex, True).save(f'{itens.PREVIEW}/lamina.png')


if __name__ == '__main__':
    main()
