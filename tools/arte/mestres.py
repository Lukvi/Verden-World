#!/usr/bin/env python3
"""Peles do Mestre Yonjii (pandarino) e do Marcador. Rode: python3 tools/arte/mestres.py"""
from PIL import Image
from masmorras import SKINS, cube, faces, fill

WHITE, BLACK, ROBE, GOLD = (232, 228, 218), (34, 32, 38), (72, 96, 84), (232, 190, 74)


def yonjii():
    img = Image.new('RGBA', (128, 64), (0, 0, 0, 0))
    cube(img, 0, 0, 14, 13, 9, ROBE)                      # túnica
    f = faces(0, 0, 14, 13, 9)
    x, y, w, h = f['front']
    for i in range(5):                                    # gola cruzada sobre o peito claro
        fill(img, x + 4 + i // 2, y + i, 6 - 2 * (i // 2), 1, WHITE)
    for name in ('front', 'back', 'left', 'right'):
        x, y, w, h = f[name]
        fill(img, x, y + 9, w, 2, BLACK)                  # faixa
        fill(img, x, y + h - 1, w, 1, GOLD)
    cube(img, 46, 0, 4, 3, 3, WHITE)
    cube(img, 0, 22, 11, 9, 9, WHITE, 5)
    x, y, w, h = faces(0, 22, 11, 9, 9)['front']
    for ox in (1, 7):                                     # manchas dos olhos
        fill(img, x + ox, y + 3, 3, 3, BLACK, 4)
        fill(img, x + ox + 1, y + 4, 1, 1, (250, 250, 250), 0)
    fill(img, x + 1, y + 2, 3, 1, (196, 194, 188), 4)     # sobrancelhas de ancião
    fill(img, x + 7, y + 2, 3, 1, (196, 194, 188), 4)
    cube(img, 40, 22, 5, 3, 2, WHITE, 4)
    x, y, w, h = faces(40, 22, 5, 3, 2)['front']
    fill(img, x + 1, y, 3, 1, BLACK, 0)
    fill(img, x + 1, y + 2, 3, 1, (130, 90, 90), 0)
    cube(img, 54, 22, 4, 4, 2, BLACK)
    cube(img, 0, 42, 4, 12, 5, BLACK)
    for name in ('front', 'back', 'left', 'right'):       # manga
        x, y, w, h = faces(0, 42, 4, 12, 5)[name]
        fill(img, x, y, w, 5, ROBE)
        fill(img, x, y + 5, w, 1, GOLD)
    cube(img, 18, 42, 5, 7, 5, BLACK)
    cube(img, 72, 0, 2, 22, 2, (124, 86, 48), 16)        # bengala
    cube(img, 84, 0, 3, 3, 3, GOLD, 14)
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
