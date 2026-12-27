#!/usr/bin/env python3
"""Cajados e catalisadores de conjuração, em 3D. Rode: python3 tools/arte/focos.py"""
import os
from PIL import Image
import itens
from itens import B, DWOOD, GOLD, LEATHER, IRON, BONE, pole

EMBER = ('gem', (255, 122, 40)); HOT = ('gem', (255, 208, 90)); ICE = ('gem', (146, 214, 255))
WHITE = ('gem', (226, 246, 255)); SKY = ('gem', (108, 226, 216)); COPPER = ('metal', (196, 120, 78))
VOID = ('gem', (104, 56, 162)); EYE = ('gem', (214, 126, 255)); OBSIDIAN = ('metal', (46, 34, 66))


def ember_staff():
    el = pole(-8, 17, DWOOD) + [B(8, -1, 8, 1.7, 5, 1.7, LEATHER), B(8, 16, 8, 3, 1.4, 3, GOLD)]
    for s in (-1, 1):
        el += [B(8 + s * 2.2, 17, 8, 1.1, 5, 1.1, GOLD), B(8 + s * 1.5, 21.6, 8, 2.0, 1.0, 1.0, GOLD),
               B(8, 17, 8 + s * 2.2, 1.0, 3, 1.0, IRON)]
    el += [B(8, 18.2, 8, 2.8, 3.4, 2.8, EMBER, ('y', 45)), B(8, 18.8, 8, 1.8, 2.2, 1.8, HOT),
           B(8, 22.6, 8, 1.4, 2.2, 1.4, EMBER, ('y', 45)), B(8, 24.8, 8, 0.7, 1.4, 0.7, HOT)]
    return el, 1


def glacial_staff():
    el = pole(-8, 18, ('metal', (150, 170, 196))) + [B(8, -1, 8, 1.7, 5, 1.7, LEATHER),
                                                      B(8, 16.6, 8, 3.4, 1.2, 3.4, IRON)]
    el += [B(8, 17.8, 8, 2.4, 6.4, 2.4, ICE, ('y', 45)), B(8, 24.2, 8, 1.3, 2.4, 1.3, WHITE, ('y', 45))]
    for s in (-1, 1):
        el += [B(8 + s * 2.6, 17, 8, 1.3, 4.6, 1.3, ICE, ('z', -22.5 * s)),
               B(8, 17, 8 + s * 2.4, 1.0, 3.4, 1.0, WHITE, ('x', 22.5 * s))]
    return el, 1


def storm_orb():
    el = [B(8, 1, 8, 1.6, 5, 1.6, LEATHER), B(8, -0.4, 8, 2.6, 1.6, 2.6, COPPER), B(8, 6, 8, 3.4, 1.2, 3.4, COPPER)]
    el += [B(8, 8.4, 8, 5.2, 5.2, 5.2, SKY, ('y', 45)), B(8, 9.4, 8, 3.2, 3.2, 3.2, WHITE),
           B(8, 14.2, 8, 1.6, 1.4, 1.6, COPPER)]
    for s in (-1, 1):
        el += [B(8 + s * 4.4, 7, 8, 1.0, 7, 1.0, COPPER), B(8 + s * 3.0, 13.6, 8, 2.8, 0.9, 1.0, COPPER)]
    return el, 3


def shadow_catalyst():
    el = [B(8, 0, 8, 1.6, 6, 1.6, LEATHER), B(8, -1.2, 8, 2.2, 1.4, 2.2, BONE), B(8, 6, 8, 4.4, 1.4, 3, OBSIDIAN)]
    el += [B(8, 8.2, 8, 3.8, 4.8, 3.0, VOID, ('z', 45)), B(8, 9.6, 8, 1.6, 2.0, 3.4, EYE)]
    for s in (-1, 1):
        el += [B(8 + s * 3.4, 7.2, 8, 1.2, 6.4, 1.6, OBSIDIAN, ('z', -22.5 * s)),
               B(8 + s * 2.6, 13.4, 8, 1.0, 2.6, 1.0, BONE, ('z', 22.5 * s))]
    return el, 3


def main():
    os.makedirs(itens.PREVIEW, exist_ok=True)
    shots = []
    for make in (ember_staff, glacial_staff, storm_orb, shadow_catalyst):
        elements, grip = make()
        tex = itens.build(make.__name__, elements, grip, True)
        mats = []
        for element in elements:
            if element[2] not in mats:
                mats.append(element[2])
        itens.preview.mats = mats
        shots.append(itens.preview(elements, tex, True))
    sheet = Image.new('RGBA', (880, 220), (44, 46, 54, 255))
    for index, shot in enumerate(shots):
        sheet.paste(shot, (index * 220, 0))
    sheet.save(f'{itens.PREVIEW}/focos.png')


if __name__ == '__main__':
    main()
