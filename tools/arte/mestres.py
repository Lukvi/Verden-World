#!/usr/bin/env python3
"""Peles do Mestre Yonjii (pandarino) e do Marcador. Rode: python3 tools/arte/mestres.py"""
from PIL import Image
from masmorras import SKINS, cube, faces, fill

WHITE, BLACK, GOLD = (232, 228, 218), (34, 32, 38), (232, 190, 74)
BROWN, LINEN, SHADE = (86, 60, 58), (206, 202, 210), (150, 144, 158)
FUR, ROPE, BEAD = (236, 234, 230), (150, 118, 80), (206, 110, 150)


def yonjii():
    img = Image.new('RGBA', (128, 128), (0, 0, 0, 0))
    cube(img, 0, 0, 13, 13, 8, BROWN)                     # manto aberto
    x, y, w, h = faces(0, 0, 13, 13, 8)['front']
    fill(img, x + 3, y, 7, h, LINEN, 6)                   # veste clara por baixo
    for i in range(8):                                    # gola cruzada
        fill(img, x + 3 + i // 2, y + i, 1, 1, SHADE, 4)
        fill(img, x + 9 - i // 2, y + i, 1, 1, SHADE, 4)
    for name in ('front', 'back', 'left', 'right'):
        x, y, w, h = faces(0, 0, 13, 13, 8)[name]
        fill(img, x, y + 8, w, 3, ROPE, 18)               # cinto de corda
    cube(img, 0, 64, 14, 9, 9, BROWN)                     # saia
    x, y, w, h = faces(0, 64, 14, 9, 9)['front']
    fill(img, x + 3, y, 8, h, LINEN, 6)
    for i in (5, 8):
        fill(img, x + i, y + 1, 1, h - 1, SHADE, 4)       # pregas
    cube(img, 48, 64, 15, 19, 1, BROWN, 10)               # capa
    cube(img, 46, 0, 14, 3, 10, FUR, 22)                  # gola de pelo
    cube(img, 96, 0, 6, 4, 1, ROPE, 26)
    x, y, w, h = faces(96, 0, 6, 4, 1)['front']
    fill(img, x, y + 2, 1, 2, BEAD, 6)
    fill(img, x + w - 1, y + 2, 1, 2, BEAD, 6)
    cube(img, 112, 0, 2, 6, 1, ROPE, 26)
    cube(img, 0, 22, 11, 9, 9, WHITE, 8)
    x, y, w, h = faces(0, 22, 11, 9, 9)['front']
    for ox in (1, 7):                                     # manchas e olhos azuis
        fill(img, x + ox, y + 2, 3, 4, BLACK, 4)
        fill(img, x + ox + 1, y + 3, 1, 2, (96, 140, 196), 0)
        fill(img, x + ox + 1, y + 3, 1, 1, (236, 246, 255), 0)
    cube(img, 40, 22, 5, 3, 2, WHITE, 4)
    x, y, w, h = faces(40, 22, 5, 3, 2)['front']
    fill(img, x + 1, y, 3, 1, BLACK, 0)
    fill(img, x + 1, y + 2, 3, 1, (130, 90, 90), 0)
    cube(img, 54, 22, 4, 4, 2, BLACK)
    cube(img, 68, 22, 3, 3, 3, WHITE, 10)                 # coque
    x, y, w, h = faces(68, 22, 3, 3, 3)['front']
    fill(img, x, y + 2, w, 1, ROPE, 8)
    cube(img, 82, 22, 8, 2, 1, LINEN, 6)                  # fita
    cube(img, 82, 26, 2, 5, 1, LINEN, 6)
    cube(img, 0, 42, 4, 12, 5, BROWN)                     # braço com mão preta
    for name in ('front', 'back', 'left', 'right'):
        x, y, w, h = faces(0, 42, 4, 12, 5)[name]
        fill(img, x, y + 9, w, 3, BLACK)
    fill(img, *faces(0, 42, 4, 12, 5)['bottom'], BLACK)
    cube(img, 40, 42, 5, 6, 6, BROWN)                     # manga larga
    for name in ('front', 'back', 'left', 'right'):
        x, y, w, h = faces(40, 42, 5, 6, 6)[name]
        fill(img, x, y + h - 1, w, 1, SHADE, 4)
    cube(img, 18, 42, 5, 7, 5, BLACK)
    for u, v, w, h, d in ((104, 22, 2, 29, 2), (0, 100, 7, 2, 2), (24, 100, 2, 6, 2), (40, 100, 5, 2, 2),
                          (56, 100, 2, 2, 2)):
        cube(img, u, v, w, h, d, (124, 90, 56), 20)       # cajado
    cube(img, 66, 100, 3, 6, 3, ROPE, 30)
    img.save(SKINS + 'yonjii.png')


def marcador():
    img = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
    cloak, trim = (42, 38, 52), (110, 84, 46)
    cube(img, 0, 0, 8, 8, 8, (150, 122, 108), 4)          # rosto na sombra
    x, y, w, h = faces(0, 0, 8, 8, 8)['front']
    fill(img, x, y, w, 3, (58, 44, 46), 4)
    for ox in (1, 5):
        fill(img, x + ox, y + 4, 2, 1, (170, 236, 255), 0)  # olhos espectrais
    cube(img, 32, 0, 8, 8, 8, cloak)                       # capuz
    x, y, w, h = faces(32, 0, 8, 8, 8)['front']
    for i in range(1, w - 1):
        for j in range(2, h):
            img.putpixel((x + i, y + j), (0, 0, 0, 0))
    fill(img, x + 1, y + 1, w - 2, 1, trim)
    cube(img, 16, 16, 8, 12, 4, cloak)
    x, y, w, h = faces(16, 16, 8, 12, 4)['front']
    fill(img, x + 3, y, 2, h, trim)
    fill(img, x, y + 9, w, 1, trim)
    cube(img, 40, 16, 4, 12, 4, cloak)                     # braços com luvas e brilho
    for name in ('front', 'back', 'left', 'right'):
        x, y, w, h = faces(40, 16, 4, 12, 4)[name]
        fill(img, x, y + 8, w, 1, GOLD, 16)
        fill(img, x, y + 9, w, 3, (24, 22, 28))
    cube(img, 0, 16, 4, 12, 4, (30, 28, 36))
    cube(img, 0, 32, 9, 11, 5, cloak)
    for name in ('front', 'back', 'left', 'right'):
        x, y, w, h = faces(0, 32, 9, 11, 5)[name]
        fill(img, x, y + h - 2, w, 1, trim)
    img.save(SKINS + 'marcador.png')


if __name__ == '__main__':
    yonjii()
    marcador()
