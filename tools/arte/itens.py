"""Itens em 3D: cada um com modelo de caixas e paleta própria. Rode: python3 tools/arte/itens.py [nomes...] (sem nomes, gera só as armas de NEW_WEAPONS)"""
import json, math, os, random, sys, zlib
from PIL import Image
from base import *

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '../..'))
ASSETS = f'{ROOT}/src/main/resources/assets/verden_world'
PREVIEW = os.environ.get('PREVIEW', '/tmp/previa')

STEEL = ('metal', (178, 186, 200)); EDGE = ('metal', (226, 232, 240)); IRON = ('metal', (112, 116, 126))
DARK = ('metal', (70, 74, 86)); GOLD = ('metal', (214, 172, 66)); WOOD = ('wood', (124, 84, 48))
DWOOD = ('wood', (78, 52, 34)); LEATHER = ('leather', (108, 64, 38)); RED = ('cloth', (156, 36, 40))
BONE = ('bone', (224, 212, 180)); BLUE = ('gem', (70, 130, 236)); RUBY = ('gem', (204, 40, 52))
GLASS = ('glass', (196, 224, 234)); PARCH = ('cloth', (226, 212, 172))

def B(x, y, z, w, h, d, mat, rot=None):
    """Caixa por centro em x/z e base em y; rot=(eixo, ângulo) gira em torno do próprio centro."""
    return ((x - w / 2, y, z - d / 2), (x + w / 2, y + h, z + d / 2), mat, rot)

def blade(y, length, width, mat=STEEL, thick=1.0):
    return [B(8, y, 8, width, length, thick, mat),
            B(8, y, 8, max(0.6, width * 0.28), length, thick + 0.3, EDGE),
            B(8, y + length - width * 0.354, 8, width * 0.707, width * 0.707, thick * 0.95, mat, ('z', 45))]

def sword(length, width, guard, grip, mat=STEEL, gmat=DARK, pommel=DARK, gem=None):
    total = 2 + grip + 1.4 + length + width * 0.5
    y = 8 - total / 2
    el = [B(8, y, 8, 2.4, 2.2, 2.0, pommel), B(8, y + 2.2, 8, 1.3, grip, 1.3, LEATHER),
          B(8, y + 2.2 + grip * 0.35, 8, 1.6, 0.6, 1.6, DWOOD), B(8, y + 2.2 + grip * 0.7, 8, 1.6, 0.6, 1.6, DWOOD),
          B(8, y + 2.2 + grip, 8, guard, 1.4, 2.0, gmat),
          B(8 - guard / 2, y + 2.2 + grip + 0.6, 8, 1.4, 1.6, 1.6, gmat), B(8 + guard / 2, y + 2.2 + grip + 0.6, 8, 1.4, 1.6, 1.6, gmat)]
    el += blade(y + 3.6 + grip, length, width, mat)
    if gem: el += [B(8, y + 2.3 + grip, 8, 1.6, 1.2, 2.6, gem), B(8, y + 0.4, 8, 1.2, 1.4, 2.5, gem)]
    return el, y + 2.2 + grip / 2

def pole(y0, y1, mat=WOOD):
    return [B(8, y0, 8, 1.3, y1 - y0, 1.3, mat), B(8, y0 - 0.8, 8, 1.7, 1.2, 1.7, IRON)]

def axe():
    el = pole(-5, 18, DWOOD) + [B(8, -1, 8, 1.6, 6, 1.6, LEATHER), B(8, 14, 8, 2.2, 6, 2.2, IRON)]
    for s in (-1, 1):
        el += [B(8 + s * 2.4, 15, 8, 3, 4, 1.0, STEEL), B(8 + s * 4.6, 13.6, 8, 2, 6.8, 0.8, STEEL), B(8 + s * 5.9, 14.4, 8, 0.8, 5.2, 0.6, EDGE)]
    return el + [B(8, 20, 8, 1.2, 2.4, 1.2, STEEL)], 1

def mace():
    el = pole(-4, 15, DWOOD) + [B(8, -1, 8, 1.6, 5.5, 1.6, LEATHER), B(8, 14, 8, 2.4, 1.4, 2.4, GOLD), B(8, 15.4, 8, 3.8, 5, 3.8, IRON)]
    for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
        el += [B(8 + dx * 2.6, 15.8, 8 + dz * 2.6, 1.6 if dx else 0.9, 4.2, 1.6 if dz else 0.9, STEEL),
               B(8 + dx * 3.6, 17.3, 8 + dz * 3.6, 0.8, 1.2, 0.8, EDGE)]
    return el + [B(8, 20.4, 8, 1.4, 2.2, 1.4, STEEL)], 1.5

def halberd():
    el = pole(-9, 21) + [B(8, -1, 8, 1.6, 5, 1.6, LEATHER), B(8, 17, 8, 2, 7, 2, IRON),
                         B(10.4, 19, 8, 3, 4.6, 0.8, STEEL), B(12.4, 17.4, 8, 1.6, 7.4, 0.7, STEEL), B(13.4, 18.2, 8, 0.6, 5.8, 0.5, EDGE),
                         B(5.8, 20.4, 8, 2.6, 1.4, 0.9, STEEL), B(4.2, 19.4, 8, 1.0, 2.0, 0.7, EDGE), B(8, 15, 8, 2.2, 1.6, 2.2, RED)]
    return el + blade(24, 4.6, 1.8), 1.5

def spear():
    el = pole(-9, 19) + [B(8, -1, 8, 1.6, 5, 1.6, LEATHER), B(8, 17.2, 8, 2, 2.2, 2, IRON),
                         B(8, 15, 8, 1.8, 2.2, 1.8, RED), B(9.4, 13.4, 8, 0.6, 2.8, 0.6, RED, ('z', 22.5)),
                         B(5.9, 19, 8, 2.4, 0.9, 1.0, BONE, ('z', -22.5)), B(10.1, 19, 8, 2.4, 0.9, 1.0, BONE, ('z', 22.5))]
    return el + blade(19.4, 4.4, 2.4, BONE), 1.5

def horn():
    cream = ('bone', (206, 184, 138))
    el = [B(2.5, 10.5, 8, 2, 2, 2, DWOOD), B(3.8, 8.6, 8, 2.6, 3.0, 2.6, cream), B(5.6, 6.8, 8, 3.2, 3.4, 3.2, cream),
          B(8.2, 5.8, 8, 3.8, 3.8, 3.8, cream), B(11, 6.4, 8, 3.6, 4.6, 4.4, cream), B(13, 7.4, 8, 2.0, 5.6, 5.4, cream),
          B(14.2, 7.0, 8, 0.8, 6.4, 6.2, GOLD), B(5.6, 6.6, 8, 0.8, 3.9, 3.6, GOLD), B(10.2, 5.7, 8, 0.8, 5.5, 4.8, LEATHER),
          B(7.8, 10.6, 8, 4.8, 0.7, 0.7, LEATHER, ('z', -22.5))]
    return el, 8

def bottle(liquid, cork=WOOD, shape='round', tag=None):
    liq = ('liquid', liquid)
    if shape == 'round':
        el = [B(8, 2, 8, 6, 1, 6, GLASS), B(8, 3, 8, 8, 5, 8, liq), B(8, 8, 8, 6, 1.4, 6, liq), B(8, 9.4, 8, 4.4, 1, 4.4, GLASS),
              B(8, 10.4, 8, 2.6, 2.6, 2.6, GLASS), B(8, 13, 8, 3.4, 0.8, 3.4, GOLD), B(8, 13.8, 8, 2.2, 1.8, 2.2, cork),
              B(5.6, 5, 3.85, 0.8, 2.4, 0.2, EDGE)]
    elif shape == 'tall':
        el = [B(8, 1, 8, 5.6, 9, 5.6, liq), B(8, 10, 8, 5.6, 0.8, 5.6, GLASS), B(8, 10.8, 8, 2.4, 3, 2.4, GLASS),
              B(8, 13.8, 8, 3.0, 1.6, 3.0, cork), B(8, 3.4, 5.1, 3.8, 4, 0.3, PARCH), B(8, 4.8, 4.9, 1.2, 1.2, 0.3, tag or RUBY)]
    else:  # frasco de oficina, facetado
        el = [B(8, 1.6, 8, 6, 7, 6, liq), B(8, 1.6, 8, 8.4, 7, 3, liq), B(8, 1.6, 8, 3, 7, 8.4, liq), B(8, 8.6, 8, 4, 1.4, 4, IRON),
              B(8, 10, 8, 2, 3.4, 2, GLASS), B(8, 13.4, 8, 2.8, 1.2, 2.8, cork), B(10.2, 11, 8, 3, 0.6, 0.6, IRON)]
    return el, 6

def book(cover, clasp, mark, gem=None, pages=PARCH):
    el = [B(8, 2, 6.4, 11, 13, 1, cover), B(8, 2, 9.6, 11, 13, 1, cover), B(2.9, 2, 8, 1.2, 13, 4.2, cover), B(8.4, 2.6, 8, 9.6, 11.8, 2.2, pages),
          B(11.8, 7.6, 5.8, 4, 1.8, 0.5, clasp), B(13.6, 7.6, 8, 0.7, 1.8, 4.4, clasp), B(10, 0.2, 8, 1.2, 2.6, 0.4, mark)]
    for x, y in ((3.6, 2.2), (12.4, 2.2), (3.6, 13), (12.4, 13)): el.append(B(x, y, 5.75, 1.8, 1.8, 0.4, clasp))
    if gem: el += [B(7.4, 7.2, 5.7, 2.6, 2.6, 0.5, clasp, ('z', 45)), B(7.4, 7.8, 5.4, 1.4, 1.4, 0.5, gem, ('z', 45))]
    return el, 7

def crown():
    el = []
    for x, z, w, d in ((8, 3.5, 10, 1), (8, 12.5, 10, 1), (3.5, 8, 1, 8), (12.5, 8, 1, 8)):
        el += [B(x, 5, z, w, 2.6, d, GOLD), B(x, 5.2, z, w + 0.3, 0.5, d + 0.3, DARK)]
    for x, z, h in ((3.5, 3.5, 4), (8, 3.5, 5.4), (12.5, 3.5, 4), (3.5, 12.5, 4), (8, 12.5, 5.4), (12.5, 12.5, 4), (3.5, 8, 4.6), (12.5, 8, 4.6)):
        el += [B(x, 7.6, z, 1.2, h - 1.6, 1.0, GOLD), B(x, 6 + h, z, 0.9, 0.9, 0.9, ('gem', (120, 210, 90)))]
    return el + [B(8, 5.6, 2.8, 2, 1.6, 0.6, ('gem', (90, 30, 110)))], 8

def cylinder():
    brass = ('metal', (184, 140, 70))
    el = [B(8, 3, 8, 5, 10, 7, brass), B(8, 3, 8, 7, 10, 5, brass), B(8, 5, 8, 7.6, 1.2, 7.6, IRON), B(8, 10, 8, 7.6, 1.2, 7.6, IRON),
          B(8, 13, 8, 3.6, 1.4, 3.6, IRON), B(8, 14.4, 8, 1.4, 1.4, 1.4, brass), B(8, 15.8, 8, 4, 0.8, 1, RED),
          B(8, 7.2, 4.1, 2.6, 2.6, 0.6, PARCH), B(8, 8.3, 3.7, 0.4, 1.3, 0.3, RUBY)]
    return el, 8

def dart():
    el = [B(8, 1, 8, 1.0, 9, 1.0, IRON), B(8, 10, 8, 3, 3, 3, ('metal', (150, 60, 46))), B(8, 13, 8, 2, 1.4, 2, IRON),
          B(8, 14.4, 8, 0.8, 1.8, 0.8, EDGE), B(8, 11, 8, 3.4, 0.6, 3.4, GOLD)]
    for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
        el.append(B(8 + dx * 1.3, 1, 8 + dz * 1.3, 1.8 if dx else 0.3, 3.4, 1.8 if dz else 0.3, RED))
    return el, 7

def antler():
    el = [B(8, 1, 8, 2.6, 1.4, 2.6, DWOOD), B(8, 2.4, 8, 1.8, 6, 1.8, BONE), B(8.8, 7.8, 8, 1.6, 4.4, 1.6, BONE, ('z', -22.5)),
          B(9.6, 11.6, 8, 1.2, 4, 1.2, BONE), B(5.8, 6.6, 8, 4.2, 1.2, 1.2, BONE, ('z', -22.5)), B(4.2, 7.4, 8, 1.1, 3.4, 1.1, BONE),
          B(7, 11.4, 8, 3.4, 1.1, 1.1, BONE, ('z', -45)), B(11.6, 11, 8, 3.2, 1.0, 1.0, BONE, ('z', 45))]
    return el, 8

def tusk():
    return [B(6, 1.5, 8, 4, 3.4, 3.4, ('bone', (190, 160, 110))), B(7, 4.6, 8, 3, 4, 2.8, BONE), B(8.4, 8, 8, 2.4, 3.6, 2.2, BONE, ('z', -22.5)),
            B(10.4, 10.6, 8, 1.6, 3.2, 1.6, BONE, ('z', -45)), B(11.8, 12.4, 8, 0.9, 2, 0.9, EDGE, ('z', -45))], 8

def hide():
    fur = ('fur', (158, 108, 62))
    return [B(8, 3, 8, 9, 10, 1, fur), B(3, 11, 8, 2.6, 3.4, 0.9, fur), B(13, 11, 8, 2.6, 3.4, 0.9, fur), B(3, 1.6, 8, 2.6, 3.4, 0.9, fur),
            B(13, 1.6, 8, 2.6, 3.4, 0.9, fur), B(8, 13, 8, 4, 2, 0.9, fur), B(8, 5, 7.4, 4, 6, 0.3, ('fur', (214, 182, 136)))], 8

def meat(raw, fat):
    m = ('meat', raw); f = ('meat', fat)
    return [B(8, 5, 8, 10, 4, 7, m), B(8, 5.6, 8, 11.4, 2.8, 5, m), B(8, 9, 8, 7, 1, 4.6, m), B(10, 9.9, 8.6, 2.6, 0.3, 2, f),
            B(8, 4.6, 8, 10.4, 0.8, 7.4, f), B(2, 6, 8, 2.2, 1.8, 1.8, BONE), B(0.8, 5.4, 8, 1.4, 3, 2.4, BONE)], 7

def cheese():
    y = ('cheese', (236, 190, 64)); r = ('cheese', (204, 128, 40))
    return [B(8, 4, 8, 12, 5, 8, y), B(8, 9, 8, 12, 0.8, 8, r), B(1.8, 4, 8, 0.6, 5.8, 8, r), B(8, 3.4, 8, 12, 0.6, 8, r),
            B(6, 6, 3.9, 2, 2, 0.3, r), B(11, 5, 3.9, 1.2, 1.2, 0.3, r), B(10, 9.8, 9, 2, 0.2, 2, ('cheese', (176, 104, 30)))], 7

def pie():
    crust = ('bread', (196, 130, 62)); top = ('bread', (224, 164, 84))
    el = [B(8, 3, 8, 12, 4, 9, crust), B(8, 3, 8, 9, 4, 12, crust), B(8, 7, 8, 10, 1.4, 8, top), B(8, 7, 8, 8, 1.4, 10, top)]
    for x in (5.4, 8, 10.6): el.append(B(x, 8.4, 8, 0.8, 0.5, 7.6, crust))
    return el + [B(8, 8.4, 8, 7.6, 0.6, 0.8, crust), B(8, 2.4, 8, 12.8, 0.8, 9.8, IRON)], 6

def sausage():
    s = ('meat', (132, 56, 36))
    el = []
    for x, y in ((2.6, 8.8), (6.2, 6.8), (9.8, 6.8), (13.4, 8.8)):
        el += [B(x, y, 8, 3.4, 3.0, 3.0, s), B(x + 1.9, y + 0.9, 8, 0.6, 1.2, 1.2, PARCH)]
    return el, 8

def fairy():
    glow = ('gem', (150, 230, 255))
    return [B(8, 1.6, 8, 8, 6, 8, LEATHER), B(8, 7.6, 8, 6, 1.6, 6, LEATHER), B(8, 9.2, 8, 3.2, 1, 3.2, GOLD), B(8, 10.2, 8, 5, 1.8, 5, LEATHER),
            B(5, 12.6, 7, 1, 1, 1, glow), B(10.6, 13.6, 9, 1.2, 1.2, 1.2, glow), B(8, 12.4, 8, 1.6, 1.6, 1.6, glow, ('z', 45)), B(12, 11, 6, .8, .8, .8, glow)], 7

WEAPONS = {
    'longsword': sword(17, 2.6, 8, 5),
    'curved_dagger': (lambda: (sword(6, 2.2, 4.4, 4, gmat=IRON)[0] + [B(9.4, 14.2, 8, 1.6, 3.2, 0.9, STEEL, ('z', -22.5)), B(10.6, 16.6, 8, 0.9, 2, 0.8, EDGE, ('z', -45))], 4.5))(),
    'lumina': sword(18, 2.8, 9, 5, mat=('metal', (206, 228, 255)), gmat=GOLD, pommel=GOLD, gem=BLUE),
    'virtuosa': (lambda s: (s[0] + [B(8, y, 7.35, 0.9, 1.1, 0.2, RUBY) for y in (7, 10, 13, 16)] + [B(8, y, 8.65, 0.9, 1.1, 0.2, RUBY) for y in (7, 10, 13, 16)], s[1]))(
        sword(16, 2.2, 7, 5, gmat=('metal', (96, 40, 56)), pommel=GOLD, gem=RUBY)),
    'war_axe': axe(), 'war_mace': mace(), 'halberd': halberd(), 'boar_spear': spear(),
}
PROPS = {
    'hunting_horn': horn(),
    'healing_potion': bottle((200, 34, 46)),
    'ferticilios_potion': bottle((208, 82, 62), shape='tall', tag=GOLD),
    'lycanthropy_antidote': bottle((96, 190, 150), cork=DARK, shape='facet'),
    'grimoire': book(('leather', (58, 40, 96)), GOLD, RED, gem=BLUE),
    'black_leather_notebook': book(('leather', (34, 30, 34)), IRON, ('cloth', (110, 100, 90))),
    'vitality_draining_crown': crown(), 'pressure_cylinder': cylinder(), 'explosive_dart': dart(),
    'antler': antler(), 'boar_tusk': tusk(), 'deer_hide': hide(), 'fairy_dust': fairy(),
    'venison': meat((162, 42, 50), (222, 176, 166)), 'cooked_venison': meat((118, 66, 36), (188, 134, 82)),
    'boar_meat': meat((198, 90, 98), (242, 218, 204)), 'cooked_boar_meat': meat((150, 88, 44), (218, 170, 106)),
    'cheese': cheese(), 'meat_pie': pie(), 'smoked_sausage': sausage(),
}

def hammer(mat=IRON, shaft=DWOOD, big=1.0):
    el = pole(-5, 16, shaft) + [B(8, -1, 8, 1.6, 6, 1.6, LEATHER), B(8, 14.4, 8, 3, 6, 3, DARK),
                                B(8, 15, 8, 10 * big, 4.8, 4.4 * big, mat)]
    for s in (-1, 1): el.append(B(8 + s * (5 * big + 0.6), 14.6, 8, 1.4, 5.6, 5.2 * big, STEEL))
    return el + [B(8, 20.4, 8, 1.4, 2, 1.4, STEEL)], 1

def battleaxe(double=True, short=False):
    y1 = 12 if short else 18
    el = pole(-2 if short else -6, y1) + [B(8, 0, 8, 1.6, 5, 1.6, LEATHER), B(8, y1 - 5, 8, 2.2, 5, 2.2, IRON)]
    for s in ((-1, 1) if double else (1,)):
        el += [B(8 + s * 2.2, y1 - 4.4, 8, 2.6, 3.8, 1.0, STEEL), B(8 + s * 4.3, y1 - 6, 8, 2, 7, 0.8, STEEL), B(8 + s * 5.5, y1 - 5.2, 8, 0.7, 5.4, 0.6, EDGE)]
    return el, 2 if short else 1.5

def pike():
    return pole(-12, 24) + [B(8, -1, 8, 1.6, 6, 1.6, LEATHER), B(8, 21, 8, 2, 3, 2, IRON)] + blade(24, 5.5, 2.0), 1.5

def flail():
    el = pole(-4, 8, DWOOD) + [B(8, -1, 8, 1.6, 6, 1.6, LEATHER), B(8, 8, 8, 2.2, 1.4, 2.2, IRON)]
    el += [B(8 + i * 0.9, 9.4 + i * 1.5, 8, 1.0, 1.7, 1.0, STEEL, ('z', -22.5)) for i in range(4)]
    el += [B(13, 15.2, 8, 4.6, 4.6, 4.6, IRON)]
    for dx, dy, dz in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, 0, 1), (0, 0, -1)):
        el.append(B(13 + dx * 2.9, 17 + dy * 2.9, 8 + dz * 2.9, 1.1, 1.1, 1.1, EDGE))
    return el, 2

def staff():
    el = pole(-9, 18, DWOOD) + [B(8, -1, 8, 1.6, 5, 1.6, LEATHER), B(8, 17, 8, 3, 1.4, 3, GOLD), B(8, 19.6, 8, 3.2, 4.2, 3.2, BLUE)]
    for s in (-1, 1): el += [B(8 + s * 2.4, 18, 8, 0.9, 5.4, 0.9, DWOOD, ('z', -22.5 * s)), B(8 + s * 1.9, 23.2, 8, 0.9, 2.2, 0.9, GOLD)]
    return el + [B(8, 24.2, 8, 1.2, 1.8, 1.2, BLUE)], 1.5

def sabre():
    el, grip = sword(9, 2.2, 5.6, 5, gmat=GOLD, pommel=GOLD)
    top = max(e[1][1] for e in el) - 1.4
    el += [B(8.7, top - 0.4, 8, 2.0, 4.2, 0.9, STEEL, ('z', -22.5)), B(10.1, top + 2.8, 8, 1.3, 3.0, 0.8, EDGE, ('z', -45))]
    return el, grip

NEW_WEAPONS = {
    'ohirume': (pole(-9, 17, ('wood', (232, 224, 200))) + [B(8, -1, 8, 1.6, 5, 1.6, LEATHER), B(8, 16, 8, 3.4, 1.6, 3.4, GOLD),
                 B(5.8, 17.4, 8, 1.2, 3.4, 0.9, GOLD, ('z', 22.5)), B(10.2, 17.4, 8, 1.2, 3.4, 0.9, GOLD, ('z', -22.5))]
                + blade(17.6, 6.4, 3.0, ('gem', (255, 232, 150))), 1.5),
    'dagnus': sword(7.5, 2.4, 5, 4, ('metal', (96, 108, 150)), GOLD, GOLD, BLUE),
    'legion_sword': sword(15, 3.0, 7.4, 5, gmat=GOLD, pommel=GOLD, gem=RUBY),
    'jord_greatsword': sword(21, 3.4, 10, 6, ('metal', (92, 96, 112)), DARK, DARK, RUBY),
    'throwing_knife': sword(6, 1.8, 2.6, 4.5, gmat=IRON, pommel=IRON),
    'war_hammer': hammer(),
    'smith_hammer': hammer(DARK, WOOD, 0.75),
    'shortsword': sword(10, 2.8, 6, 4.4, gmat=IRON, pommel=IRON),
    'verden_guard_sword': sword(15, 2.6, 8.4, 5, gmat=GOLD, pommel=GOLD, gem=BLUE),
    'rapier': sword(17, 1.1, 5, 4.6, EDGE, GOLD, GOLD),
    'sabre': sabre(),
    'traveler_dagger': sword(6.5, 2.0, 4.2, 4, gmat=DWOOD, pommel=DWOOD),
    'black_steel_dagger': sword(7, 2.0, 4.8, 4, ('metal', (54, 56, 68)), DARK, DARK, RUBY),
    'mace': mace(), 'battleaxe': battleaxe(), 'hand_axe': battleaxe(False, True), 'pike': pike(), 'flail': flail(),
    'ash_spear': (pole(-9, 19, ('wood', (178, 156, 116))) + [B(8, -1, 8, 1.6, 5, 1.6, LEATHER), B(8, 17.4, 8, 2, 2.2, 2, IRON)] + blade(19.4, 4.6, 2.4), 1.5),
    'rune_staff': staff(),
}

def fang():
    return [B(8, 3, 8, 3.6, 3, 2.6, ('bone', (190, 170, 130))), B(8.3, 6, 8, 2.8, 3, 2.0, BONE), B(9, 8.8, 8, 2.0, 3, 1.5, BONE, ('z', -22.5)), B(10.3, 11.2, 8, 1.0, 2.4, 1.0, BONE, ('z', -45))], 6

def core():
    stone, glow = ('bone', (118, 116, 110)), ('gem', (255, 170, 50))
    el = [B(8, 5, 8, 6, 6, 6, glow)]
    for dx in (-1, 1):
        for dy in (0, 1):
            for dz in (-1, 1): el.append(B(8 + dx * 2.8, 4 + dy * 5.4, 8 + dz * 2.8, 2.6, 2.6, 2.6, stone))
    return el, 8

def whetstone():
    return [B(8, 4, 8, 13, 2, 7, WOOD), B(8, 6, 8, 11, 3, 5, ('bone', (128, 130, 134))), B(8, 9, 8, 9, 0.6, 1.2, ('gem', (255, 170, 50))),
            B(2.6, 6, 8, 1, 3.6, 5.4, IRON), B(13.4, 6, 8, 1, 3.6, 5.4, IRON)], 6

def amulet():
    el = [B(4.5, 8, 8, 0.8, 7, 0.8, LEATHER, ('z', 22.5)), B(11.5, 8, 8, 0.8, 7, 0.8, LEATHER, ('z', -22.5)), B(8, 7, 8, 7, 1, 1, LEATHER)]
    for x, h in ((5.6, 3.2), (8, 5), (10.4, 3.2)):
        el += [B(x, 7 - h * 0.6, 8, 1.4, h * 0.6, 1.2, BONE), B(x, 7 - h, 8, 0.8, h * 0.45, 0.8, BONE)]
    return el + [B(8, 6.4, 8, 2, 2, 1.8, BLUE)], 8

MONSTER_PROPS = {
    'wolf_fang': fang(), 'golem_core': core(), 'whetstone': whetstone(), 'hunter_amulet': amulet(),
    'troll_blood': bottle((94, 132, 52), shape='flask'), 'troll_tonic': bottle((62, 176, 96), tag=RED),
}

def tile(mat, seed):
    """Azulejo 16x16 de um material."""
    kind, color = mat
    rnd = random.Random(seed); img = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            if kind == 'gem': c = mul(color, 1.6 if (x % 4, y % 4) == (1, 1) else 1.25 - 0.14 * ((x + y) % 4))
            elif kind == 'glass': c = mul(color, 1.15 if (x + y) % 8 < 2 else 0.95 + 0.05 * rnd.random())
            elif kind == 'liquid': c = mul(color, 1.45 if (x % 8, y % 8) in ((2, 2), (2, 3), (3, 2)) else 0.92 + 0.16 * rnd.random() + (0.12 if y % 16 < 3 else 0))
            elif kind == 'meat': c = mix(color, (240, 214, 196), 0.45) if (x + y * 2 + rnd.randint(0, 2)) % 9 == 0 else mul(color, 0.88 + 0.22 * rnd.random())
            elif kind == 'cheese': c = mul(color, 0.95 + 0.09 * rnd.random())
            elif kind == 'bread': c = mul(color, 0.86 + 0.26 * rnd.random())
            elif kind == 'metal': c = mul(color, (1.18 if (x + y) % 11 < 2 else 0.95) + 0.08 * rnd.random())
            elif kind == 'leather': c = mul(color, 0.88 + 0.2 * rnd.random())
            else: c = material(kind, color, x, y, 16, 16, rnd)
            img.putpixel((x, y), c + (255,))
    return img

def display(elements, grip, weapon):
    lo = [min(e[0][i] for e in elements) for i in range(3)]; hi = [max(e[1][i] for e in elements) for i in range(3)]
    center = [(a + b) / 2 for a, b in zip(lo, hi)]
    def t(rot, tr, s): return {'rotation': rot, 'translation': [round(max(-80, min(80, v)), 2) for v in tr], 'scale': [round(s, 3)] * 3}
    if weapon:
        length = hi[1] - lo[1]
        gui = min(1.0, 20.5 / length)
        third, first = (1.0 if length > 26 else 0.9), 0.68
        d = center[1] - grip  # distância do punho ao centro
        return {
            'gui': t([0, 0, -45], [-(center[1] - 8) * gui * 0.71, -(center[1] - 8) * gui * 0.71, 0], gui),
            'ground': t([0, 0, -45], [0, 3, 0], 0.5 * min(1, 24 / length)),
            'fixed': t([0, 0, -45], [0, 0, 0], gui),
            'thirdperson_righthand': t([0, -90, 10], [0, -2 + d * third - (center[1] - 8) * third * 0, 0.5], third),
            'thirdperson_lefthand': t([0, 90, -10], [0, -2 + d * third, 0.5], third),
            'firstperson_righthand': t([0, -90, -20], [1.13, -1.3 + d * first * 0.94, 1.13], first),
            'firstperson_lefthand': t([0, 90, 20], [1.13, -1.3 + d * first * 0.94, 1.13], first),
        }
    size = max(hi[i] - lo[i] for i in range(3))
    s = min(1.0, 12.5 / size)
    off = [(8 - c) * s for c in center]
    return {
        'gui': t([25, 35, 0], [off[0], off[1], 0], s * 1.05), 'ground': t([0, 0, 0], [0, 3, 0], s * 0.45),
        'fixed': t([0, 0, 0], [off[0], off[1], 0], s), 'thirdperson_righthand': t([0, 0, 0], [0, 2.5, 1], s * 0.5),
        'thirdperson_lefthand': t([0, 0, 0], [0, 2.5, 1], s * 0.5),
        'firstperson_righthand': t([0, -20, 0], [1.5, 2.5, 0], s * 0.6), 'firstperson_lefthand': t([0, 20, 0], [1.5, 2.5, 0], s * 0.6),
    }

def build(name, elements, grip, weapon):
    mats = []
    for e in elements:
        if e[2] not in mats: mats.append(e[2])
    assert len(mats) <= 16, name
    tex = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
    for i, m in enumerate(mats):
        tex.paste(tile(m, zlib.crc32(f'{name}{i}'.encode())), ((i % 4) * 16, (i // 4) * 16))
    os.makedirs(f'{ASSETS}/textures/item/3d', exist_ok=True)
    tex.save(f'{ASSETS}/textures/item/3d/{name}.png')
    out = []
    for lo, hi, mat, rot in elements:
        assert all(-16 <= v <= 32 for v in lo + hi), (name, lo, hi)
        i = mats.index(mat); u0, v0 = (i % 4) * 4, (i // 4) * 4
        dx, dy, dz = (hi[k] - lo[k] for k in range(3))
        def uv(w, h): return [u0, v0, round(u0 + min(4, max(0.25, w / 2)), 3), round(v0 + min(4, max(0.25, h / 2)), 3)]
        sizes = {'north': (dx, dy), 'south': (dx, dy), 'east': (dz, dy), 'west': (dz, dy), 'up': (dx, dz), 'down': (dx, dz)}
        el = {'from': [round(v, 3) for v in lo], 'to': [round(v, 3) for v in hi],
              'faces': {f: {'uv': uv(*s), 'texture': '#t'} for f, s in sizes.items()}}
        if rot: el['rotation'] = {'origin': [round((a + b) / 2, 3) for a, b in zip(lo, hi)], 'axis': rot[0], 'angle': rot[1]}
        out.append(el)
    ref = f'verden_world:item/3d/{name}'
    model = {'gui_light': 'side', 'textures': {'t': ref, 'particle': ref}, 'elements': out, 'display': display(elements, grip, weapon)}
    json.dump(model, open(f'{ASSETS}/models/item/{name}.json', 'w'), indent=1)
    return tex

def preview(elements, tex, weapon):
    quads = []
    big = tex
    for lo, hi, mat, rot in elements:
        mats = preview.mats
        i = mats.index(mat)
        size = (hi[0] - lo[0], hi[1] - lo[1], hi[2] - lo[2])
        x0, y0, x1, y1 = (i % 4) * 16, (i // 4) * 16, 0, 0
        faces_ = [((lo[0], hi[1], lo[2]), (size[0], 0, 0), (0, -size[1], 0), 1.0),
                  ((hi[0], hi[1], lo[2]), (0, 0, size[2]), (0, -size[1], 0), 0.75),
                  ((lo[0], hi[1], hi[2]), (0, 0, -size[2]), (0, -size[1], 0), 0.75),
                  ((lo[0], hi[1], hi[2]), (size[0], 0, 0), (0, 0, -size[2]), 1.15),
                  ((hi[0], hi[1], hi[2]), (-size[0], 0, 0), (0, -size[1], 0), 0.8)]
        for o, au, av, shade in faces_:
            nu = max(1, round(math.sqrt(sum(a * a for a in au)))); nv = max(1, round(math.sqrt(sum(a * a for a in av))))
            def at(a, b):
                p = [o[k] + au[k] * a / nu + av[k] * b / nv for k in range(3)]
                if rot:
                    c = [(lo[k] + hi[k]) / 2 for k in range(3)]
                    ang = math.radians(rot[1])
                    r = rotate(tuple(p[k] - c[k] for k in range(3)), (0, 0, ang))
                    p = [r[k] + c[k] for k in range(3)]
                x, y, z = p[0] - 8, -(p[1] - 8), p[2] - 8
                if weapon: x, y = x * 0.707 - y * 0.707, x * 0.707 + y * 0.707
                yaw, pitch = (0.35, 0.25) if weapon else (0.6, 0.45)
                x, z = x * math.cos(yaw) - z * math.sin(yaw), x * math.sin(yaw) + z * math.cos(yaw)
                y, z = y * math.cos(pitch) - z * math.sin(pitch), y * math.sin(pitch) + z * math.cos(pitch)
                return (x, y, z)
            a, b, c = at(0, 0), at(nu, 0), at(0, nv)
            if (b[0] - a[0]) * (c[1] - a[1]) - (b[1] - a[1]) * (c[0] - a[0]) <= 0: continue
            for j in range(nv):
                for k in range(nu):
                    col = tex.getpixel((x0 + (k * 2) % 16, y0 + (j * 2) % 16))
                    q = [at(k, j), at(k + 1, j), at(k + 1, j + 1), at(k, j + 1)]
                    quads.append((sum(p[2] for p in q) / 4, [(p[0], p[1]) for p in q], mul(col[:3], shade) + (255,)))
    return draw(quads, size=(220, 220))

def main():
    os.makedirs(PREVIEW, exist_ok=True)
    shots = []
    wanted = sys.argv[1:] or list(NEW_WEAPONS)
    for group, weapon in (({**WEAPONS, **NEW_WEAPONS}, True), ({**PROPS, **MONSTER_PROPS}, False)):
        for name, (elements, grip) in group.items():
            if name not in wanted: continue
            tex = build(name, elements, grip, weapon)
            mats = []
            for e in elements:
                if e[2] not in mats: mats.append(e[2])
            preview.mats = mats
            shots.append(preview(elements, tex, weapon))
    sheet = Image.new('RGBA', (7 * 220, ((len(shots) + 6) // 7) * 220), (44, 46, 54, 255))
    for i, s in enumerate(shots): sheet.paste(s, ((i % 7) * 220, (i // 7) * 220))
    sheet.save(f'{PREVIEW}/itens.png')
    print(len(shots), 'itens')

if __name__ == '__main__':
    main()
