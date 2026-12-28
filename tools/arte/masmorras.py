#!/usr/bin/env python3
"""Peles do Amálgama, tentáculo, Razor e sentinela, e os itens das masmorras.
Rode: python3 tools/arte/masmorras.py"""
import json
import os
import random
from PIL import Image
import itens
from itens import B, GOLD

SKINS = 'src/main/resources/assets/verden_world/textures/entity/v2/'
rnd = random.Random(7)


def jitter(color, amount=10):
    d = rnd.randint(-amount, amount)
    return tuple(max(0, min(255, c + d)) for c in color[:3]) + ((color[3],) if len(color) > 3 else (255,))


def fill(img, x, y, w, h, color, amount=8):
    for i in range(x, x + w):
        for j in range(y, y + h):
            if 0 <= i < img.width and 0 <= j < img.height:
                img.putpixel((i, j), jitter(color, amount))


def faces(u, v, w, h, d):
    """Retângulos da malha de um cubo no padrão do Minecraft."""
    return {'top': (u + d, v, w, d), 'bottom': (u + d + w, v, w, d), 'right': (u, v + d, d, h),
            'front': (u + d, v + d, w, h), 'left': (u + d + w, v + d, d, h), 'back': (u + 2 * d + w, v + d, w, h)}


def cube(img, u, v, w, h, d, color, amount=8):
    for name, rect in faces(u, v, w, h, d).items():
        shade = {'top': 1.15, 'bottom': 0.7, 'right': 0.85, 'left': 0.85, 'back': 0.9}.get(name, 1.0)
        fill(img, *rect, tuple(int(min(255, c * shade)) for c in color), amount)


def flesh(w, h):
    """Carne negra trançada de tentáculos, com veias roxas."""
    img = Image.new('RGBA', (w, h))
    for y in range(h):
        for x in range(w):
            strand = (x + 2 * ((y // 3) % 3) + y // 2) % 6
            base = (34, 25, 40) if strand < 4 else (18, 13, 22)
            if strand == 1:
                base = (52, 36, 60)
            img.putpixel((x, y), jitter(base, 6))
    for _ in range(w * h // 260):
        x, y = rnd.randrange(w), rnd.randrange(h)
        for _ in range(rnd.randint(3, 7)):
            img.putpixel((x % w, y % h), jitter((126, 46, 128), 14))
            x, y = x + rnd.choice((-1, 0, 1)), y + 1
    return img


def amalgam():
    img = flesh(128, 128)
    fill(img, 118, 0, 10, 4, (255, 206, 44), 10)            # olhos amarelos
    cube(img, 108, 8, 2, 5, 2, (30, 20, 34))
    for u, v, w, h in ((96, 30, 22, 6), (56, 44, 6, 7)):     # presas e garras
        fill(img, u, v, w, h, (214, 204, 178), 16)
    for x in range(97, 118, 2):
        fill(img, x, 35, 1, 1, (90, 30, 40))
    cube(img, 108, 56, 6, 6, 2, (196, 30, 44), 30)           # núcleo exposto
    fill(img, 112, 60, 2, 2, (255, 196, 160), 10)
    img.save(SKINS + 'amalgam.png')
    t = flesh(64, 64)
    for y in range(3, 64, 5):
        for x in range(2, 64, 7):
            fill(t, x, y, 2, 1, (134, 82, 138), 10)          # ventosas
    t.save(SKINS + 'tentacle.png')


def razor():
    img = Image.new('RGBA', (128, 64), (0, 0, 0, 0))
    skin, hair, coat, black = (232, 214, 202), (222, 190, 108), (38, 36, 46), (20, 19, 25)
    cube(img, 0, 0, 8, 8, 8, skin, 4)
    for name, (x, y, w, h) in faces(0, 0, 8, 8, 8).items():
        if name in ('top', 'back'):
            fill(img, x, y, w, h, hair, 14)
        elif name in ('right', 'left'):
            fill(img, x, y, w, 4, hair, 14)
    fill(img, 8, 8, 8, 2, hair, 14)                          # franja
    fill(img, 8, 10, 1, 3, hair, 14)
    for x in (9, 13):
        fill(img, x, 11, 2, 1, (70, 20, 30), 0)              # sobrancelhas
        fill(img, x, 12, 1, 1, (255, 232, 232), 0)
        fill(img, x + 1, 12, 1, 1, (224, 10, 34), 0)         # olhos escarlates
    fill(img, 10, 14, 4, 1, (140, 70, 76), 0)                # sorriso de canto
    fill(img, 14, 13, 1, 1, (140, 70, 76), 0)
    cube(img, 16, 16, 8, 12, 4, coat)
    fill(img, 22, 20, 4, 6, (236, 232, 226), 4)              # camisa
    fill(img, 23, 21, 2, 7, (150, 20, 36), 6)                # gravata
    for y in range(20, 28):                                  # lapelas
        fill(img, 21 + (y - 20) // 4, y, 1, 1, black)
        fill(img, 26 - (y - 20) // 4, y, 1, 1, black)
    fill(img, 20, 29, 8, 1, black)
    fill(img, 23, 29, 2, 1, (206, 170, 70))
    cube(img, 40, 16, 4, 12, 4, coat)
    for x, y, w, h in [(40, 29, 16, 3), (48, 16, 4, 4)]:     # mãos
        fill(img, x, y, w, h, skin, 4)
    fill(img, 40, 28, 16, 1, (206, 170, 70))                 # punhos dourados
    cube(img, 0, 16, 4, 12, 4, black)
    fill(img, 0, 29, 16, 3, (52, 34, 30), 6)                 # sapatos
    cube(img, 64, 0, 12, 1, 12, black, 4)                    # aba da cartola
    cube(img, 64, 16, 8, 8, 8, black, 4)                     # copa
    fill(img, 64, 29, 32, 2, (132, 18, 34), 6)               # fita
    fill(img, 74, 29, 3, 2, (214, 176, 72), 8)               # fivela
    cube(img, 64, 34, 9, 11, 1, coat)
    cube(img, 86, 34, 1, 11, 4, coat)
    fill(img, 64, 45, 34, 1, (132, 18, 34), 6)
    cube(img, 98, 34, 9, 3, 2, black)
    img.save(SKINS + 'razor.png')
    echo = img.copy()
    for y in range(echo.height):
        for x in range(echo.width):
            r, g, b, a = echo.getpixel((x, y))
            if not a:
                continue
            eye = r > 180 and g < 60
            tint = (r, g, b) if eye else (int(r * 0.45 + 40), int(g * 0.35 + 22), int(b * 0.5 + 72))
            echo.putpixel((x, y), tint + (255 if eye else 150 if (y % 4) else 100,))
    echo.save(SKINS + 'razor_echo.png')


def sentinel():
    golem = Image.open(SKINS + 'stone_golem.png').convert('RGBA')
    out = Image.new('RGBA', golem.size)
    for y in range(golem.height):
        for x in range(golem.width):
            r, g, b, a = golem.getpixel((x, y))
            if not a:
                continue
            light = (r * 30 + g * 59 + b * 11) / 100 / 125
            if r > 190 and b < 130:
                color = (255, 236, 160)
            else:
                color = tuple(int(min(255, c * light)) for c in (222, 218, 210))
                if y % 16 == 0 or x % 24 == 0:
                    color = (206, 168, 74)                   # frisos dourados
            out.putpixel((x, y), color + (a,))
    out.save(SKINS + 'seal_sentinel.png')


def items():
    flesh_mat = ('leather', (58, 40, 66)); vein = ('gem', (158, 52, 160)); fang = ('bone', (222, 212, 188))
    eye = ('gem', (255, 206, 44)); felt = ('leather', (30, 28, 36)); band = ('leather', (140, 20, 38))
    white = ('bone', (228, 224, 214)); light = ('gem', (255, 232, 150))
    claw = [B(8, -6, 8, 2.2, 8, 2.2, flesh_mat), B(8, -8, 8, 3, 2, 3, fang), B(8, 2, 8, 6, 3, 3.4, flesh_mat),
            B(8, 2.6, 8, 2, 2, 4, eye)]
    for side, lean in ((-1, 22.5), (0, 0), (1, -22.5)):
        x = 8 + side * 2.6
        claw += [B(x, 5, 8, 2.2, 8, 2.0, flesh_mat, ('z', lean)), B(x + side * 1.6, 12, 8, 1.6, 7, 1.4, fang, ('z', lean)),
                 B(x + side * 0.4, 6.5, 8, 0.8, 5, 2.4, vein, ('z', lean))]
        claw.append(B(x + side * 3.2, 18.4, 8, 0.8, 3.6, 0.8, fang, ('z', lean)))
    orb = [B(8, 3, 8, 3, 5, 3, GOLD), B(8, 1.6, 8, 7, 1.4, 7, white), B(8, 8, 8, 8, 1, 8, GOLD),
           B(8, 9.6, 8, 5.6, 5.6, 5.6, light), B(8, 9.6, 8, 5.6, 5.6, 5.6, light, ('y', 45)),
           B(8, 15.6, 8, 1.2, 2.4, 1.2, GOLD)]
    for dx, dz in ((-1, 0), (1, 0), (0, -1), (0, 1)):
        orb.append(B(8 + dx * 4.6, 8.6, 8 + dz * 4.6, 1, 7, 1, white))
    # Na cabeça, 6,4 unidades acima do centro ficam o topo do crânio: a aba assenta ali.
    hat = [B(8, 13.6, 8, 19, 1.2, 19, felt), B(8, 14.8, 8, 13.6, 2.4, 13.6, band),
           B(8, 17.2, 8, 13.2, 9, 13.2, felt), B(8, 26.2, 8, 14, 1.2, 14, felt),
           B(8, 14.9, 1.1, 3.4, 2.2, 0.6, GOLD), B(8, 15.4, 0.8, 1.4, 1.2, 0.4, ('gem', (224, 30, 44)))]
    os.makedirs(itens.PREVIEW, exist_ok=True)
    for name, elements, grip, weapon in (('amalgam_claw', claw, -2, True), ('casthiel_seal', orb, 4, False),
                                         ('razor_hat', hat, 8, False)):
        tex = itens.build(name, elements, grip, weapon)
        mats = []
        for element in elements:
            if element[2] not in mats:
                mats.append(element[2])
        itens.preview.mats = mats
        itens.preview(elements, tex, weapon).save(f'{itens.PREVIEW}/{name}.png')
    path = f'{itens.ASSETS}/models/item/razor_hat.json'
    model = json.load(open(path))
    model['display']['head'] = {'rotation': [0, 0, 0], 'translation': [0, 0, 0], 'scale': [1, 1, 1]}
    json.dump(model, open(path, 'w'), indent=1)


if __name__ == '__main__':
    amalgam()
    razor()
    sentinel()
    items()
