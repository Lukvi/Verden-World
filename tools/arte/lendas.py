#!/usr/bin/env python3
"""Peles de Marie, Asas de Ferro e da gente da Academia, e os dois itens (as asas estão em asas.py).
Rode: python3 tools/arte/lendas.py"""
import os
from PIL import Image
import itens
from itens import B, GOLD
from masmorras import SKINS, cube, faces, fill

WHITE_HAIR, SILVER, STEEL, DARK = (222, 226, 234), (176, 184, 198), (92, 98, 110), (44, 46, 56)
RED, CLARET = (170, 30, 40), (116, 18, 30)


def humanoid(img, skin, hair, eyes, torso, arms, legs, short_hair=True, long_hair=False):
    """Corpo no mapa padrão: cabeça, camada de cabelo, tronco, braço e perna."""
    cube(img, 0, 0, 8, 8, 8, skin, 4)
    head = faces(0, 0, 8, 8, 8)
    fill(img, *head['top'], hair, 12)
    fill(img, *head['back'], hair, 12)
    for side in ('left', 'right'):
        x, y, w, h = head[side]
        fill(img, x, y, w, 7 if long_hair else 3, hair, 12)
    x, y, w, h = head['front']
    fill(img, x, y, w, 2, hair, 12)
    if long_hair:
        fill(img, x, y + 2, 1, 5, hair, 12)
        fill(img, x + w - 1, y + 2, 1, 5, hair, 12)
    for ox in (1, 5):
        fill(img, x + ox, y + 3, 2, 1, tuple(int(c * 0.5) for c in hair), 0)
        fill(img, x + ox, y + 4, 2, 1, (240, 240, 244), 0)
        fill(img, x + ox + (1 if ox == 1 else 0), y + 4, 1, 1, eyes, 0)
    fill(img, x + 3, y + 6, 2, 1, (168, 108, 104), 0)
    cube(img, 16, 16, 8, 12, 4, torso)
    cube(img, 40, 16, 4, 12, 4, arms)
    fill(img, 40, 30, 16, 2, skin, 4)                      # mãos
    cube(img, 0, 16, 4, 12, 4, legs)
    for name in ('front', 'back', 'left', 'right'):        # botas
        x, y, w, h = faces(0, 16, 4, 12, 4)[name]
        fill(img, x, y + 9, w, 3, (40, 30, 28))


def marie():
    img = Image.new('RGBA', (128, 64), (0, 0, 0, 0))
    hair = (52, 38, 38)
    humanoid(img, (238, 212, 200), hair, (226, 20, 40), (58, 40, 34), (226, 220, 210), (38, 32, 36), long_hair=True)
    # Franja em mechas e a presilha vermelha em X.
    for x, n in ((8, 4), (10, 3), (12, 4), (13, 2), (15, 3)):
        fill(img, x, 8, 1, n, hair, 14)
    for x, y in ((13, 9), (14, 10), (14, 9), (13, 10)):
        fill(img, x, y, 1, 1, RED if (x + y) % 2 == 0 else (230, 60, 60), 0)
    x, y, w, h = faces(16, 16, 8, 12, 4)['front']
    fill(img, x + 2, y, 4, 4, (232, 228, 218))             # gola branca
    for i in range(3):
        fill(img, x + 3, y + 5 + i * 2, 1, 1, RED, 0)      # cordão vermelho
        fill(img, x + 4, y + 6 + i * 2, 1, 1, RED, 0)
    for i in range(8):
        fill(img, x + i, y + 2 + i, 1, 1, (140, 92, 56))   # correia atravessada
    cube(img, 64, 0, 12, 5, 6, RED)
    x, y, w, h = faces(64, 0, 12, 5, 6)['front']
    for j in range(h):
        for i in range(4 - j // 2, w - 4 + j // 2):
            img.putpixel((x + i, y + j), (0, 0, 0, 0))     # decote da capa
    cube(img, 64, 12, 9, 5, 4, CLARET)
    cube(img, 64, 24, 14, 20, 1, RED, 10)
    x, y, w, h = faces(64, 24, 14, 20, 1)['back']
    for i in (3, 7, 10):
        fill(img, x + i, y + 4, 1, h - 4, CLARET)          # dobras
    cube(img, 96, 24, 6, 2, 1, (196, 150, 70), 18)
    img.save(SKINS + 'marie.png')


def dan():
    img = Image.new('RGBA', (128, 64), (0, 0, 0, 0))
    humanoid(img, (216, 178, 158), WHITE_HAIR, (60, 190, 255), STEEL, DARK, DARK)
    x, y, w, h = faces(0, 0, 8, 8, 8)['front']
    fill(img, x + 1, y + 7, 6, 1, (150, 130, 122), 16)     # barba por fazer
    fill(img, x + 5, y + 2, 2, 1, WHITE_HAIR, 8)
    x, y, w, h = faces(16, 16, 8, 12, 4)['front']
    fill(img, x + 1, y + 1, 6, 4, SILVER, 14)              # peitoral
    fill(img, x + 3, y + 1, 2, 7, (210, 216, 226), 8)
    fill(img, x, y + 8, w, 1, (60, 44, 34))
    for name in ('front', 'back', 'left', 'right'):
        x, y, w, h = faces(40, 16, 4, 12, 4)[name]
        fill(img, x, y, w, 3, SILVER, 14)
    cube(img, 64, 0, 2, 3, 2, WHITE_HAIR, 14)
    cube(img, 64, 8, 5, 7, 5, (58, 60, 68), 14)            # manopla
    for name in ('front', 'right', 'left'):
        x, y, w, h = faces(64, 8, 5, 7, 5)[name]
        fill(img, x, y + 2, w, 1, (150, 124, 90), 16)
    cube(img, 64, 20, 5, 2, 6, (82, 86, 96), 20)
    cube(img, 88, 0, 1, 6, 6, (138, 116, 82), 26)          # engrenagem
    x, y, w, h = faces(88, 0, 1, 6, 6)['left']
    fill(img, x + 2, y + 2, 2, 2, (50, 42, 34))
    cube(img, 88, 14, 6, 6, 2, STEEL, 18)
    cube(img, 104, 0, 1, 12, 2, (206, 214, 230), 8)        # lâmina do antebraço
    for name in ('left', 'right'):
        x, y, w, h = faces(104, 0, 1, 12, 2)[name]
        fill(img, x, y, 1, h, (244, 248, 255), 4)
    cube(img, 0, 32, 5, 4, 5, (74, 78, 90), 16)            # ombreira com engrenagem
    for name in ('left', 'front', 'back'):
        x, y, w, h = faces(0, 32, 5, 4, 5)[name]
        fill(img, x, y + h - 1, w, 1, (150, 124, 90), 12)
        fill(img, x + w // 2, y + 1, 1, 2, (176, 146, 100), 10)
    cube(img, 0, 42, 9, 2, 5, (50, 40, 36), 14)            # gola de couro
    cube(img, 30, 32, 4, 9, 1, DARK, 12)                   # abas do casaco
    for name in ('front', 'back'):
        x, y, w, h = faces(30, 32, 4, 9, 1)[name]
        fill(img, x, y + h - 1, w, 1, (96, 80, 58), 10)
    img.save(SKINS + 'asas_de_ferro.png')


# id: (pele, cabelo, olhos, veste, detalhe)
PEOPLE = {
    'yann': ((206, 170, 148), (224, 224, 228), (90, 160, 230), (52, 66, 112), GOLD[1]),
    'glarcus': ((196, 152, 122), (96, 74, 60), (80, 60, 40), (128, 94, 58), (180, 150, 100)),
    'ylva': ((236, 210, 192), (214, 176, 96), (60, 150, 110), (48, 104, 92), (210, 220, 200)),
    'borin': ((214, 164, 136), (150, 74, 40), (60, 40, 30), (112, 48, 40), (200, 170, 90)),
    'tomas_aluno': ((226, 188, 162), (74, 50, 34), (70, 100, 160), (70, 94, 150), (222, 218, 204)),
    'nia': ((134, 92, 68), (30, 24, 24), (80, 54, 30), (110, 70, 130), (226, 200, 120)),
    'elian': ((240, 218, 204), (200, 206, 214), (120, 90, 200), (60, 120, 130), (222, 218, 204)),
    'dora': ((224, 180, 152), (176, 96, 40), (60, 110, 60), (140, 110, 60), (232, 228, 218)),
    'bao': ((232, 228, 218), (34, 32, 38), (40, 34, 30), (90, 130, 90), (222, 190, 90)),
    'kael': ((172, 124, 94), (40, 30, 28), (170, 120, 40), (130, 50, 56), (222, 218, 204)),
    'mirela': ((242, 220, 208), (150, 50, 50), (60, 140, 170), (80, 80, 100), (190, 200, 220)),
    'ravi': ((190, 140, 108), (20, 20, 26), (60, 40, 30), (64, 108, 160), (232, 196, 90)),
}
LONG = {'nia', 'ylva', 'elian', 'dora', 'mirela'}


def scholars():
    for name, (skin, hair, eyes, robe, trim) in PEOPLE.items():
        img = Image.new('RGBA', (128, 64), (0, 0, 0, 0))
        humanoid(img, skin, hair, eyes, robe, robe, (50, 44, 52), long_hair=name in LONG)
        if name == 'bao':                                  # manchas do pequeno pandarino
            for ox in (1, 5):
                fill(img, 8 + ox, 11, 2, 3, (34, 32, 38), 3)
                fill(img, 8 + ox + (1 if ox == 1 else 0), 12, 1, 1, (250, 250, 250), 0)
            fill(img, 11, 13, 2, 1, (34, 32, 38), 0)
        x, y, w, h = faces(16, 16, 8, 12, 4)['front']
        fill(img, x + 3, y, 2, h, trim)
        fill(img, x, y + 8, w, 1, trim)
        cube(img, 0, 32, 9, 11, 5, robe)
        for side in ('front', 'back', 'left', 'right'):
            x, y, w, h = faces(0, 32, 9, 11, 5)[side]
            fill(img, x, y + h - 2, w, 1, trim)
        cube(img, 64, 0, 2, 2, 1, skin, 4)
        cube(img, 72, 0, 3, 3, 2, (34, 32, 38))
        cube(img, 84, 0, 6, 6, 1, hair, 16)
        cube(img, 64, 8, 12, 1, 12, robe)
        cube(img, 64, 22, 6, 4, 6, robe)
        for side in ('front', 'back', 'left', 'right'):
            x, y, w, h = faces(64, 22, 6, 4, 6)[side]
            fill(img, x, y + h - 1, w, 1, trim)
        img.save(SKINS + f'scholar_{name}.png')


def items():
    iron = ('metal', (150, 158, 172)); edge = ('metal', (226, 232, 242)); gear = ('metal', (150, 122, 80))
    red = ('cloth', (188, 30, 40)); ruby = ('gem', (230, 50, 60))
    wings = [B(8, 4, 8, 4, 8, 2, iron), B(8, 6.5, 8, 3, 3, 2.6, gear)]
    pin = [B(8, 7, 8, 13, 1.8, 1.2, red, ('z', 45)), B(8, 7, 8, 13, 1.8, 1.4, red, ('z', -45)),
           B(8, 7, 8, 2.4, 2.4, 2, ruby)]
    for side, lean in ((-1, 45), (1, -45)):
        for i, (length, x, y) in enumerate(((9, 4, 7), (8, 6, 5), (6, 7.6, 3))):
            wings.append(B(8 + side * x, y, 8, 1.8, length, 0.8, edge if i == 0 else iron, ('z', lean)))
    os.makedirs(itens.PREVIEW, exist_ok=True)
    for name, elements in (('asas_de_ferro', wings), ('marie_presilha', pin)):
        tex = itens.build(name, elements, 6, False)
        mats = []
        for element in elements:
            if element[2] not in mats:
                mats.append(element[2])
        itens.preview.mats = mats
        itens.preview(elements, tex, False).save(f'{itens.PREVIEW}/{name}.png')


if __name__ == '__main__':
    marie()
    dan()
    scholars()
    items()
