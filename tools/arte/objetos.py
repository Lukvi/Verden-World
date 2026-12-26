"""Objetos que ainda usavam ícone do Minecraft (ou textura inexistente): um modelo 3D para cada.
Rode: python3 tools/arte/objetos.py  (também gera as texturas da mesa e do banco de taverna)"""
import os, random, sys
from PIL import Image
import itens
from itens import (B, build, bottle, book, sword, pole, preview, ASSETS, PREVIEW, IRON, STEEL, EDGE, DARK,
                   GOLD, WOOD, DWOOD, LEATHER, RED, BONE, BLUE, RUBY, GLASS, PARCH)
from base import mul

def c(color): return ('cloth', color)
def br(color): return ('bread', color)
def mt(color): return ('meat', color)
def lf(color): return ('leather', color)
def gm(color): return ('gem', color)
def me(color): return ('metal', color)
def lq(color): return ('liquid', color)
CLAY = br((150, 88, 60)); CLAYD = br((110, 62, 44)); STRAW = c((214, 180, 96)); GREEN = c((84, 140, 66)); GREEND = c((52, 100, 48))

def jar(content, lid=c((180, 60, 50)), label=PARCH):
    return [B(8, 1, 8, 8, 1, 8, GLASS), B(8, 2, 8, 9, 7, 9, lq(content)), B(8, 9, 8, 7.4, 1.4, 7.4, GLASS),
            B(8, 10.4, 8, 8, 1.8, 8, lid), B(8, 12.2, 8, 5, .6, 5, lid), B(8, 3.6, 3.4, 5, 4, .3, label), B(8, 9.6, 8, 8.4, .6, 8.4, LEATHER)], 6

def bowl(food, bits, wood=WOOD, rim=DWOOD, steam=False):
    el = [B(8, 3, 8, 7, 1.4, 7, rim), B(8, 4.4, 8, 10, 2, 10, wood), B(8, 6.4, 8, 12, 2.2, 12, wood),
          B(8, 8.4, 8, 10.4, .6, 10.4, lq(food))]
    for dx, dz, w in ((0, -5.6, 12), (0, 5.6, 12)): el.append(B(8 + dx, 8.6, 8 + dz, w, .9, .9, rim))
    for dx in (-5.6, 5.6): el.append(B(8 + dx, 8.6, 8, .9, .9, 10.4, rim))
    for i, b in enumerate(bits):
        x, z = ((5.6, 6), (10, 9.4), (7.4, 10.4), (10.4, 5.8), (8, 7.8))[i % 5]
        el.append(B(x, 8.8, z, 2.0, 1.2, 1.8, b))
    el.append(B(12.6, 9.2, 4.6, .9, 5.4, .9, DWOOD, ('z', -22.5)))
    if steam: el += [B(6, 11, 8, .7, 2, .7, PARCH), B(7, 13.4, 8, .7, 2, .7, PARCH)]
    return el, 8

def pie(crust, filling, deco):
    el = [B(8, 3, 8, 12, 3.6, 9, br(crust)), B(8, 3, 8, 9, 3.6, 12, br(crust)), B(8, 6.6, 8, 9, 1, 9, filling)]
    for x, z in ((3, 8), (13, 8), (8, 3), (8, 13), (4.6, 4.6), (11.4, 11.4), (4.6, 11.4), (11.4, 4.6)):
        el.append(B(x, 6.6, z, 1.8, 1.4, 1.8, br(mul(crust, 1.15))))
    for x, z in ((6, 6.4), (10, 9), (7, 10), (9.6, 5.8)): el.append(B(x, 7.6, z, 1.6, 1, 1.6, deco))
    return el + [B(8, 2.2, 8, 13, .8, 10, IRON)], 6

def loaf(color, crumb, seeds=None):
    el = [B(8, 3, 8, 12, 4.4, 7, br(color)), B(8, 7.4, 8, 10.6, 1.6, 6, br(color)), B(8, 9, 8, 8, .8, 4.4, br(mul(color, 1.12))),
          B(1.7, 3.4, 8, .6, 4.4, 5.6, br(crumb))]
    for x in (5, 8, 11): el.append(B(x, 9.5, 8, .8, .5, 3.8, br(crumb), ('y', 22.5)))
    if seeds:
        for x, z in ((4, 6.4), (6.6, 9.4), (9.4, 6.8), (12, 9)): el.append(B(x, 9.8, z, .9, .5, .9, seeds))
    return el, 6

def steak(color, fat, grill=False):
    el = [B(8, 6, 8, 11, 3, 8, mt(color)), B(8, 6.4, 8, 12.6, 2.2, 6, mt(color)), B(8, 5.6, 4.2, 9, 3.4, 1, mt(fat)),
          B(10.4, 9, 8.4, 2.6, .5, 2.2, mt(fat))]
    if grill:
        for x in (4.6, 7.4, 10.2): el.append(B(x, 9.1, 8, .9, .3, 6.4, mt(mul(color, .45)), ('y', 22.5)))
    el += [B(8, 3.6, 8, 14, 1.2, 10.4, WOOD), B(14.6, 4, 8, 2.4, .8, 2, DWOOD)]
    return el, 7

def fish(body, belly, fin, spots=None, round_=False, plate=False):
    h = 7.4 if round_ else 5
    y = 8 - h / 2
    el = [B(8, y, 8, 8, h, 3.4, me(body)), B(8, y - .2, 8, 7, h * .36, 3.6, me(belly)), B(12.8, y + .8, 8, 2, h - 1.6, 3, me(body)),
          B(14.4, y + 1.6, 8, 1.4, h - 3.2, 2.2, me(body)), B(3, y + 1.2, 8, 2.2, h - 2.4, 2.4, me(body)),
          B(1.4, y - .4, 8, 1.6, h * .5, .8, c(fin)), B(1.4, y + h * .55, 8, 1.6, h * .5, .8, c(fin)),
          B(8, y + h, 8, 5, 1.6, .8, c(fin)), B(8.6, y - 1.4, 8, 3, 1.4, .8, c(fin)), B(9.4, y + 1.4, 6, 2.6, 1.6, .6, c(fin), ('z', -22.5)),
          B(13.4, y + h * .55, 6.3, 1.2, 1.2, .4, DARK), B(13.4, y + h * .55, 9.7, 1.2, 1.2, .4, DARK)]
    if spots:
        for x, dy in ((5.4, .62), (7.6, .4), (9.8, .68), (8.6, .82), (6.2, .34)): el.append(B(x, y + h * dy, 6.2, 1.1, 1.1, .3, gm(spots)))
    if round_:
        for x in (5, 8, 11): el += [B(x, y + h + 1.4, 8, .6, 1.2, .6, BONE), B(x, y - 1.2, 8, .6, 1.2, .6, BONE)]
    if plate: el += [B(8, y - 3, 8, 15, 1.2, 8, WOOD), B(3, y - 1.8, 5.4, 2.4, .6, 1.8, GREEN), B(12.6, y - 1.8, 5.4, 2, 1, 2, c((240, 204, 90)))]
    return el, 8

def pouch(cloth, tie, content=None):
    el = [B(8, 1.5, 8, 9, 6, 8, lf(cloth)), B(8, 2.5, 8, 10.4, 4, 6, lf(cloth)), B(8, 7.5, 8, 6.4, 1.8, 5.4, lf(cloth)),
          B(8, 9.3, 8, 3.6, 1.2, 3.2, tie), B(8, 10.5, 8, 5.4, 2, 4.6, lf(mul(cloth, 1.15)))]
    el += [B(5, 4.4, 3.8, .8, 5, .4, tie, ('z', -22.5)), B(8, 3.4, 3.8, 3, 2.6, .4, GOLD)]
    if content:
        for x, z in ((6.6, 7), (9.4, 8.6), (8, 6.4)): el.append(B(x, 12.2, z, 1.6, 1.4, 1.6, content))
    return el, 7

def box(wood, band, inside):
    return [B(8, 3, 8, 12, 6, 9, wood), B(8, 9, 8, 12.4, 2, 9.4, wood), B(8, 11, 8, 10, 1, 7, wood), B(4.5, 2.8, 8, 1, 9.4, 9.8, band),
            B(11.5, 2.8, 8, 1, 9.4, 9.8, band), B(8, 7.6, 3.2, 2.4, 2.8, .5, GOLD), B(13.4, 12, 8, 1.4, 3, 1.4, inside, ('z', -22.5)),
            B(3, 12, 9, 1.4, 2.4, 1.4, inside, ('z', 22.5))], 7

def kit(case, strap, tool):
    return [B(8, 3, 8, 13, 6, 6, case), B(8, 9, 8, 13.4, 1.4, 6.4, case), B(8, 2.8, 8, 2, 7.8, 6.8, strap),
            B(8, 10.4, 8, 5, 2.6, .8, DWOOD), B(8, 6, 4.6, 2.6, 2.6, .5, GOLD),
            B(2.6, 10, 8, .9, 5.6, .9, WOOD, ('z', 22.5)), B(1.6, 14.4, 8, 2.8, 1.6, 1.6, tool), B(13, 10.4, 8, 1.1, 5, .8, tool, ('z', -22.5))], 7

def roll(cloth, band, wide=False):
    w = 12 if wide else 10
    el = [B(8, 4, 8, w, 6, 6, c(cloth)), B(8, 3, 8, w, 8, 4, c(cloth)), B(8 - w / 2 - .1, 5.4, 8, .4, 3.2, 3.2, c(mul(cloth, .7))),
          B(8 + w / 2 + .1, 5.4, 8, .4, 3.2, 3.2, c(mul(cloth, .7))), B(6, 2.8, 8, 1.2, 8.4, 6.4, band),
          B(10.6, 10.4, 8, 1.2, 4, .5, band, ('z', -22.5))]
    return el, 7

def rope():
    r = c((176, 138, 84)); el = []
    for y, w in ((3, 11), (5.2, 12), (7.4, 11)):
        for dx, dz, sx, sz in ((0, -1, 1, 0), (0, 1, 1, 0), (-1, 0, 0, 1), (1, 0, 0, 1)):
            el.append(B(8 + dx * w / 2, y, 8 + dz * w / 2, w - 1 if sx else 1.8, 1.8, w - 1 if sz else 1.8, r))
    return el + [B(8, 2.6, 2.4, 2.4, 7.2, 2.4, LEATHER), B(13.6, 7, 4, 1.4, 6, 1.4, r, ('z', -22.5)), B(15, 12, 4, 2, 2, 2, IRON)], 6

def sheet(color, seal=None, lines=True, curl=True):
    el = [B(8, 2, 8, 10, 12, .6, c(color))]
    if curl: el += [B(8, 13.6, 8, 11, 1.8, 1.8, c(mul(color, .9))), B(8, .8, 8, 11, 1.8, 1.8, c(mul(color, .9)))]
    if lines:
        for i, w in enumerate((7, 6, 7.4, 4.6)): el.append(B(7.6, 11 - i * 2, 7.55, w, .5, .2, DWOOD))
    if seal: el += [B(10.4, 2.8, 7.4, 2.8, 2.8, .7, seal), B(10.4, 2.8, 7.4, 2.8, 2.8, .6, seal, ('z', 45)), B(9.6, .4, 7.6, 1, 3, .3, seal, ('z', 22.5))]
    return el, 8

def page(ink, sigil):
    """Folha de classe: pergaminho com sigilo colorido que identifica a habilidade."""
    el = [B(8, 1.5, 8, 10, 13, .6, PARCH), B(8, 14.2, 8, 11, 1.6, 1.6, c(ink)), B(8, .4, 8, 11, 1.6, 1.6, c(ink))]
    g = gm(ink)
    for x, y, w, h in sigil: el.append(B(x, y, 7.45, w, h, .5, g))
    for i, w in enumerate((6.4, 4.8)): el.append(B(8, 4.2 - i * 1.6, 7.6, w, .5, .2, DWOOD))
    return el, 8

SIG = {
    'note': ((6.6, 6.6, 2.6, 2), (7.6, 8, .9, 4.6), (9, 11.4, 2.4, 1.2)),
    'flute': ((8, 9, 6.6, 1.2), (5.6, 9.3, .8, .8), (6, 11.4, 1.6, 1.6), (10, 6.6, 1.6, 1.6)),
    'flame': ((8, 6.6, 4.4, 3), (8.4, 9.6, 2.8, 2), (7.8, 11.4, 1.4, 1.6)),
    'cross': ((8, 6.4, 1.8, 6.4), (8, 8.8, 5.4, 1.8)),
    'rock': ((8, 6.4, 6.4, 2.4), (7.4, 8.8, 4, 2.2), (8.4, 11, 2, 1.6)),
    'bolt': ((9, 10.4, 2.4, 2.6), (8, 8.6, 3.6, 1.8), (7, 6.2, 2.2, 2.6)),
    'eye': ((8, 8.6, 6.4, 1.6), (8, 10.2, 3.8, 1), (8, 7.6, 3.8, 1), (8, 8.4, 1.8, 2)),
    'star': ((8, 6.6, 1.2, 6), (8, 9, 6, 1.2), (8, 8.2, 2.8, 2.8)),
    'leaf': ((8, 7, 4.4, 3.4), (8, 10.4, 2.6, 1.8), (8, 5.6, .8, 2)),
    'drum': ((8, 6.6, 5.4, 4), (8, 10.6, 6.2, 1.2), (5, 11.8, .9, 2), (11, 11.8, .9, 2)),
    'fist': ((8, 7.4, 4.6, 3.6), (8, 11, 4.6, 1.2), (5.4, 8.4, 1.2, 2), (8, 5.6, 2.6, 1.8)),
}

def food_on_board(items):
    return [B(8, 3, 8, 14, 1.4, 11, WOOD), B(15.6, 3.2, 8, 1.6, 1, 2.6, DWOOD)] + items, 6

def mushroom(cap, spots=False):
    el = [B(7, 2, 8, 3, 6, 3, BONE), B(7, 8, 8, 9, 2.4, 9, br(cap)), B(7, 10.4, 8, 6.4, 1.6, 6.4, br(cap)),
          B(12.4, 2, 9, 1.8, 3.4, 1.8, BONE), B(12.4, 5.4, 9, 4.4, 1.8, 4.4, br(cap))]
    if spots:
        for x, z in ((5, 6), (9, 10), (8, 6)): el.append(B(x, 12, z, 1.4, .4, 1.4, BONE))
    return el, 6

def herbs(leaf, flower=None, tie=c((180, 60, 50))):
    el = []
    for x, h, ang in ((5.4, 10, 22.5), (8, 12, 0), (10.6, 10, -22.5)):
        el += [B(x, 2, 8, .8, h, .8, GREEND, ('z', ang)), B(x - ang / 12, h - .5, 8, 3.2, 2.6, 1.6, c(leaf), ('z', ang)),
               B(x - ang / 22, h - 3.6, 7.4, 2.6, 1.4, 1, c(leaf), ('z', ang))]
        if flower: el.append(B(x - ang / 9, h + 2.2, 8, 1.6, 1.6, 1.6, gm(flower)))
    return el + [B(8, 4, 8, 3.6, 1.6, 2, tie)], 6

def grain(color):
    el = []
    for x, h, ang in ((5, 9, 22.5), (6.8, 11, 0), (9.2, 11, 0), (11, 9, -22.5)):
        el.append(B(x, 1, 8, .7, h, .7, STRAW, ('z', ang)))
        for i in range(3): el.append(B(x - ang / 9, h - 1 + i * 1.6, 8, 1.8, 1.4, 1.6, c(color), ('y', 45)))
    return el + [B(8, 3.6, 8, 6.4, 1.4, 2.4, LEATHER)], 5

def cane():
    el = []
    for x, h in ((5, 13), (8, 15), (11, 12)):
        el.append(B(x, 1, 8, 2.2, h - 1, 2.2, c((140, 176, 84))))
        for y in range(4, h, 4): el.append(B(x, y, 8, 2.6, .7, 2.6, GREEND))
        el.append(B(x + 1.8, h - 2, 8, 2.4, 1, .6, GREEN, ('z', 22.5)))
    return el + [B(8, 4, 8, 9.4, 1.4, 3, LEATHER)], 5

def dice_food(color, leaf=None):
    el = []
    for x, y, z, s in ((5.4, 4.4, 7, 3.4), (9.4, 4.4, 8.6, 3.2), (7.4, 7.6, 8, 3), (11, 4.4, 5.6, 2.6), (5, 4.4, 10.4, 2.6)):
        el.append(B(x, y, z, s, s, s, br(color)))
        if leaf: el.append(B(x, y + s, z, 1.2, .8, 1.2, leaf))
    return food_on_board(el)

def berries(color, dry=False):
    el = [B(8, 2, 8, 10, 2.6, 8, WOOD), B(8, 4.6, 8, 11, 1, 9, DWOOD)]
    for i, (x, y, z) in enumerate(((5, 5.6, 6), (8, 5.6, 7), (11, 5.6, 6.4), (6.4, 5.6, 9.6), (9.6, 5.6, 10), (7, 7.8, 7.6), (9.4, 7.8, 8.4))):
        el.append(B(x, y, z, 2.6, 1.8 if dry else 2.4, 2.6, gm(mul(color, .9 + .06 * (i % 3)))))
    return el + [B(8, 10.2, 8, 2.6, .8, 1.6, GREEN, ('y', 45))], 6

def candy(color):  # conservas de maçã
    el, g = jar(color, c((60, 110, 70)))
    return el + [B(8, 4.6, 3.2, 2.4, 2.4, .2, RUBY), B(8, 6.8, 3.2, .5, 1, .2, GREEN)], g

def drink(color, mug=WOOD, foam=None, steam=True):
    el = [B(8, 2, 8, 8, 1, 8, DWOOD), B(7, 3, 8, 8.4, 8, 8.4, mug), B(7, 4.4, 8, 8.8, .9, 8.8, IRON), B(7, 8.8, 8, 8.8, .9, 8.8, IRON),
          B(7, 11, 8, 7, .5, 7, lq(color)), B(12.6, 4.6, 8, 2.8, 1.2, 1.4, mug), B(12.6, 8.4, 8, 2.8, 1.2, 1.4, mug), B(13.6, 5.8, 8, 1.2, 2.6, 1.4, mug)]
    if foam: el += [B(7, 11.4, 8, 7.6, 1.4, 7.6, c(foam)), B(5.6, 12.6, 7, 3, 1.2, 3, c(foam))]
    if steam: el += [B(5.6, 12.6, 8, .7, 2, .7, PARCH), B(7, 14.6, 8, .7, 2, .7, PARCH), B(9, 12.8, 9, .7, 1.8, .7, PARCH)]
    return el, 7

def waterskin():
    return [B(8, 2, 8, 9, 7, 5, lf((120, 84, 52))), B(8, 3, 8, 11, 5, 4, lf((120, 84, 52))), B(8, 9, 8, 6, 2, 4, lf((120, 84, 52))),
            B(8, 11, 8, 2.6, 2, 2.6, lf((90, 60, 38))), B(8, 13, 8, 2, 1.6, 2, WOOD), B(8, 5, 5.3, 4, 3.4, .3, BLUE),
            B(3, 9, 8, .8, 6, .8, c((180, 60, 50)), ('z', -22.5))], 7

def helmet(mat, trim, style):
    el = [B(8, 6, 8, 11, 6, 11, mat), B(8, 12, 8, 9, 2, 9, mat), B(8, 2, 13, 11, 4, 1.4, mat), B(2.9, 2, 9, 1.4, 4, 9, mat),
          B(13.1, 2, 9, 1.4, 4, 9, mat), B(8, 6, 2.6, 11.4, 1.2, .8, trim)]
    if style == 'knight':
        el += [B(8, 2, 2.9, 11, 4, 1.2, mat), B(8, 4.4, 2.2, 8, .9, .4, DARK), B(8, 14, 8, 1.4, 1, 9.4, trim), B(8, 15, 10, 1.2, 2.4, 6, c((150, 34, 40)))]
    elif style == 'guard':
        el += [B(8, 6.2, 8, 13.6, .9, 13.6, trim), B(8, 14, 8, 4, 1.4, 4, mat), B(8, 2.4, 2.6, 1.2, 4, .8, trim)]
    else:  # capuz de viagem
        el += [B(8, 12.4, 12, 7, 2.4, 6, mat), B(8, 9, 14.6, 4, 4, 2, mat), B(2.6, 2, 3, 1, 10, 1, trim), B(13.4, 2, 3, 1, 10, 1, trim)]
    return el, 8

def chest(mat, trim, style):
    el = [B(8, 2, 8, 9, 11, 4, mat), B(2.4, 8.4, 8, 3, 4.6, 4.4, mat), B(13.6, 8.4, 8, 3, 4.6, 4.4, mat), B(5, 13, 8, 3, 1.4, 4.2, mat),
          B(11, 13, 8, 3, 1.4, 4.2, mat), B(8, 2, 8, 9.4, 1.6, 4.4, LEATHER), B(8, 2.2, 5.6, 2.2, 1.4, .4, GOLD)]
    if style == 'knight':
        el += [B(8, 7, 5.8, 5.4, 5, .6, trim), B(8, 3.8, 5.8, 1.2, 9, .4, GOLD), B(2.4, 12.8, 8, 3.8, 1.6, 5, trim), B(13.6, 12.8, 8, 3.8, 1.6, 5, trim)]
    elif style == 'guard':
        for y in (5, 7.4, 9.8): el.append(B(8, y, 5.8, 8.6, .7, .3, DARK))
        el += [B(8, 6.4, 5.7, 3.6, 5, .5, c((52, 78, 140))), B(8, 8, 5.4, 1.4, 1.4, .3, GOLD)]
    else:
        el += [B(8, 4, 5.8, .8, 8.4, .4, trim), B(6.4, 4, 5.7, 4, .8, .4, trim, ('z', 45)), B(2.4, 4.4, 8, 2.6, 4, 3.4, trim), B(13.6, 4.4, 8, 2.6, 4, 3.4, trim)]
    return el, 8

def legs(mat, trim, style):
    el = [B(8, 11, 8, 10, 3, 5, mat), B(8, 12.8, 8, 10.4, 1.4, 5.4, LEATHER), B(8, 12.8, 5.2, 2.2, 1.6, .4, GOLD),
          B(5.2, 2, 8, 4, 9, 4.6, mat), B(10.8, 2, 8, 4, 9, 4.6, mat)]
    for x in (5.2, 10.8):
        if style == 'knight': el += [B(x, 6, 5.4, 4.2, 2.6, .8, trim), B(x, 2, 5.6, 3, 3.4, .5, trim)]
        elif style == 'guard': el += [B(x, 5.6, 5.5, 4.4, .8, .5, trim), B(x, 8.4, 5.5, 4.4, .8, .5, trim)]
        else: el += [B(x, 2, 8, 4.4, 1.2, 5, trim), B(x, 5, 5.5, 2.4, 2.4, .5, trim)]
    return el, 8

def boots(mat, trim, style):
    el = []
    for x in (4.6, 11.4):
        el += [B(x, 3, 9, 4.6, 8, 5, mat), B(x, 2, 7.4, 4.8, 3.4, 8, mat), B(x, 1, 7.4, 5.2, 1, 8.4, DWOOD), B(x, 9.6, 9, 5, 1.6, 5.4, trim)]
        if style == 'knight': el += [B(x, 2.4, 3.2, 4, 2.4, 1, trim), B(x, 6, 6.3, 3, 2.6, .5, trim)]
        elif style == 'guard': el.append(B(x, 5.4, 6.3, 4.8, .9, .5, trim))
        else: el += [B(x, 6, 6.3, 3.4, .7, .5, trim), B(x, 7.8, 6.3, 3.4, .7, .5, trim)]
    return el, 7

def shield(face, rim, emblem):
    el = [B(8, 3, 8, 11, 11, 1.4, face), B(8, 1, 8, 7, 2, 1.4, face), B(8, -.5, 8, 3, 1.5, 1.4, face),
          B(8, 14, 8, 12, 1.2, 1.8, rim), B(2.2, 3, 8, 1.2, 11, 1.8, rim), B(13.8, 3, 8, 1.2, 11, 1.8, rim), B(8, 7, 6.9, 3.6, 3.6, .8, rim, ('z', 45))]
    return el + [B(8, 4, 7.1, 1.4, 9.4, .4, emblem), B(8, 8.2, 7.1, 8.4, 1.4, .4, emblem), B(8, 6, 9.4, 1.2, 5, 1.2, LEATHER)], 8

def lantern():
    return [B(8, 1, 8, 9, 1.6, 9, DARK), B(8, 2.6, 8, 6.4, 7, 6.4, gm((255, 190, 80))), *[B(x, 2.6, z, 1.2, 7, 1.2, IRON) for x in (4.6, 11.4) for z in (4.6, 11.4)],
            B(8, 9.6, 8, 9, 1.4, 9, DARK), B(8, 11, 8, 6, 1.4, 6, DARK), B(8, 12.4, 8, 1, 2.6, 4, IRON), B(8, 15, 8, 4, 1, 1, IRON)], 7

def campfire():
    log = WOOD
    el = [B(8, 1, 5, 13, 2.4, 2.4, log), B(8, 1, 11, 13, 2.4, 2.4, log), B(5, 3.4, 8, 2.4, 2.4, 13, DWOOD), B(11, 3.4, 8, 2.4, 2.4, 13, DWOOD),
          B(8, 5, 8, 4.4, 3.4, 4.4, gm((255, 130, 40))), B(7.4, 8.4, 8, 2.8, 3, 2.8, gm((255, 186, 60))), B(8.4, 11.4, 8, 1.4, 2.4, 1.4, gm((255, 232, 140))),
          B(8, 2, 8, 6, 1, 6, DARK)]
    return el, 6

def balm(color, lid):
    return [B(8, 3, 8, 11, 5, 11, CLAY), B(8, 8, 8, 9.4, .8, 9.4, lq(color)), B(8, 2, 8, 8, 1, 8, CLAYD), B(8, 5, 2.4, 5, 2.6, .3, PARCH),
            B(13, 9, 11, 9, 1.2, 9, lid, ('z', 22.5)), B(6, 8.8, 7, 2, 1, 2, c(color))], 6

def bandage():
    el, g = roll((232, 224, 204), c((160, 40, 44)))
    return el + [B(8.6, 5.6, 4.8, 1, 3, .4, RED), B(8.6, 6.6, 4.8, 3, 1, .4, RED)], g

def pendant(stone, metal):
    el = [B(4.6, 8, 8, .7, 7.6, .7, metal, ('z', 22.5)), B(11.4, 8, 8, .7, 7.6, .7, metal, ('z', -22.5)), B(8, 6.6, 8, 2, 2, 1, metal),
          B(6.4, 3.4, 8, 3.6, 3.6, 1.4, metal), B(9.6, 3.4, 8, 3.6, 3.6, 1.4, metal), B(8, 2.2, 8, 4.4, 4.4, 1.3, metal, ('z', 45)),
          B(8, 3.6, 7.1, 2, 2, .5, stone, ('z', 45))]
    return el, 6

def shard(color):
    g = gm(color)
    return [B(8, 2, 8, 3.4, 9, 3.4, g), B(8, 9.4, 8, 2.4, 2.4, 2.4, g, ('z', 45)), B(5, 2, 9, 2.4, 6, 2.4, g, ('z', 22.5)),
            B(11.2, 2, 7, 2.2, 5, 2.2, g, ('z', -22.5)), B(8, .6, 8, 9, 1.8, 7, DARK)], 7

def heart(color):
    g = gm(color)
    return [B(5.4, 7, 8, 5, 5, 4, g), B(10.6, 7, 8, 5, 5, 4, g), B(8, 4.4, 8, 6.4, 6.4, 3.8, g, ('z', 45)), B(8, 9, 5.8, 1.6, 1.6, .4, GOLD, ('z', 45)),
            B(8, 2, 8, 9, 1.2, 6, DARK), B(8, 1, 8, 11, 1, 8, GOLD)], 7

def bait_worms():
    pink = mt((196, 110, 110))
    el, g = [B(8, 2, 8, 9, 6, 9, CLAY), B(8, 8, 8, 10, 1.2, 10, CLAYD), B(8, 9, 8, 8, .8, 8, lf((74, 50, 34)))], 6
    el += [B(6, 9.8, 7, 1.2, 4, 1.2, pink, ('z', 22.5)), B(10, 9.8, 9, 1.2, 3.4, 1.2, pink, ('z', -22.5)), B(8, 9.8, 6, 4, 1.2, 1.2, pink)]
    return el, g

MODELS = {
    'agua_pura': waterskin(), 'apple_preserves': candy((200, 120, 44)),
    'arcane_shard': shard((168, 112, 236)), 'bait_box': box(WOOD, IRON, c((196, 110, 110))),
    'banquete_do_cacador': steak((122, 62, 34), (206, 150, 96), True),
    'banquete_dos_deuses': food_on_board([B(8, 4.4, 8, 9, 3.4, 5.4, mt((168, 96, 44))), B(3.4, 5, 8, 2.4, 1.4, 1.4, BONE), B(12.6, 5, 8, 2.4, 1.4, 1.4, BONE),
                           B(5, 4.4, 4.4, 2.6, 2.6, 2.6, gm((236, 190, 60))), B(11.4, 4.4, 11.4, 2.6, 2.6, 2.6, gm((176, 40, 60))),
                           B(11.6, 4.4, 4.2, 2, 4, 2, GOLD), B(4.4, 4.4, 11.6, 3, 2, 3, br((224, 164, 84)))]),
    'berry_juice': bottle((150, 36, 110), shape='tall', tag=RUBY),
    'berry_porridge': bowl((190, 130, 150), [gm((150, 40, 90)), gm((70, 60, 150)), gm((150, 40, 90))], steam=True),
    'blank_parchment': sheet((232, 220, 184), lines=False),
    'caldo_de_raiz_doce': bowl((216, 148, 62), [br((236, 120, 40)), br((214, 186, 120)), GREEN], steam=True),
    'campfire_kit': campfire(),
    'carne_assada': steak((132, 70, 36), (196, 140, 88), True), 'carne_fresca': steak((168, 40, 52), (236, 196, 186)),
    'casthiel_relic_heart': heart((90, 196, 220)),
    'cha_de_ervas': drink((136, 160, 70), CLAY), 'charcoal_pouch': pouch((86, 66, 52), IRON, me((44, 42, 48))),
    'cheese_toast': food_on_board([B(8, 4.4, 8, 10, 2, 9, br((184, 116, 54))), B(8, 6.4, 8, 9, 1, 8, ('cheese', (238, 192, 62))),
                           B(4, 4.6, 5, 1.4, 2, 1.4, ('cheese', (238, 192, 62))), B(10, 7.4, 6.6, 2, .4, 2, ('cheese', (204, 128, 40)))]),
    'cogumelo_comum': mushroom((150, 100, 66)), 'dried_berries': berries((120, 36, 48), True),
    'enchanted_notebook': book(lf((36, 70, 96)), GOLD, BLUE, gem=gm((120, 230, 220))),
    'ensopado_de_caca': bowl((126, 70, 38), [mt((120, 56, 34)), br((236, 130, 40)), mt((120, 56, 34)), GREEN], DWOOD, IRON, True),
    'erva_comum': herbs((96, 156, 70)), 'farinha': pouch((206, 190, 150), c((150, 96, 50)), c((244, 240, 226))),
    'farmer_stew': bowl((176, 112, 50), [br((214, 186, 120)), br((236, 130, 40)), GREEN], steam=True),
    'festim_real': food_on_board([B(8, 4.4, 8, 11, 1, 8, GOLD), B(7, 5.4, 8, 6, 4, 5, mt((172, 100, 46))), B(11.4, 5.4, 6, 3, 3, 3, br((230, 170, 90))),
                           B(11.6, 5.4, 10.4, 2.4, 2.4, 2.4, gm((100, 40, 130))), B(3.6, 5.4, 11, 2.2, 4.6, 2.2, GOLD), B(2.6, 7, 8, 2.6, 1.4, 1.4, BONE)]),
    'field_rations': food_on_board([B(5.6, 4.4, 7, 5, 3, 5, br((190, 140, 80))), B(10.8, 4.4, 9, 5, 2.4, 5, mt((110, 54, 36))),
                           B(8, 7.4, 8, 3, 1.6, 6, br((214, 170, 100))), B(5.6, 4.2, 7, 1, 3.6, 5.4, c((150, 60, 46)))]),
    'field_repair_kit': kit(lf((94, 66, 42)), IRON, STEEL),
    'fish_chowder': bowl((222, 208, 160), [me((150, 170, 186)), br((214, 186, 120)), GREEN], steam=True),
    'fishing_bait': bait_worms(), 'guard_spear': (pole(-9, 19) + [B(8, -1, 8, 1.6, 5, 1.6, LEATHER), B(8, 16.6, 8, 2.2, 2.6, 2.2, IRON),
                           B(10.6, 17, 8, 3.4, 4, .4, c((52, 78, 140)))] + itens.blade(19, 5, 2.6), 1.5),
    'healing_balm': balm((150, 200, 120), WOOD),
    'herb_roasted_fish': fish((170, 108, 60), (222, 180, 120), (130, 80, 44), plate=True),
    'herb_tea': drink((170, 140, 50), c((206, 214, 220))), 'herbal_bundle': herbs((110, 166, 84), (236, 236, 250)),
    'herbal_compress': roll((190, 200, 150), GREEND),
    'honey_oat_bread': loaf((204, 140, 58), (236, 200, 130), c((236, 208, 120))),
    'honeyed_carrots': food_on_board([B(x, 4.4, 8, 2.4, 2.4, 9, br((236, 128, 36))) for x in (5, 8, 11)]
                           + [B(x, 5, 13.4, .9, 1.4, 2.4, GREEN) for x in (5, 8, 11)] + [B(8, 6.8, 7, 7, .4, 3, lq((244, 188, 50)))]),
    'hunter_knife': sword(7.4, 2.6, 3.8, 4.4, STEEL, DWOOD, LEATHER),
    'infusao_de_cogumelo': drink((150, 96, 70), CLAY), 'konge_sealed_letter': sheet((226, 208, 164), seal=c((150, 28, 34))),
    'lamp_oil': bottle((226, 170, 44), shape='facet'), 'leather_pouch': pouch((134, 86, 48), DWOOD),
    'linen_bandage': bandage(), 'lumina_record': sheet((220, 228, 240), seal=BLUE), 'virtuosa_record': sheet((236, 214, 196), seal=RUBY),
    'map_case': ([B(8, 1, 8, 5, 13, 5, lf((110, 70, 42))), B(8, 14, 8, 6, 2, 6, DWOOD), B(8, 0, 8, 6, 1.4, 6, DWOOD), B(8, 4, 8, 5.6, 1, 5.6, GOLD),
                  B(8, 10, 8, 5.6, 1, 5.6, GOLD), B(11.4, 3, 8, .8, 10, .8, c((150, 96, 50))), B(8, 7, 5.3, 3, 2.4, .3, PARCH)], 7),
    'mushroom_stew': bowl((140, 100, 68), [br((196, 160, 120)), br((150, 90, 60)), br((196, 160, 120))], steam=True),
    'oat_cookies': food_on_board([B(x, y, z, 5.4, 1.4, 5.4, br((196, 140, 72))) for x, y, z in ((5.4, 4.4, 6), (10.6, 4.4, 9), (7.6, 5.8, 8.4))]
                           + [B(x, y, z, 1.1, .5, 1.1, br((96, 56, 32))) for x, y, z in ((4.6, 5.8, 5), (11.4, 5.8, 10), (7, 7.2, 7.4), (8.8, 7.2, 9.6))]),
    'okdre_pixinil': fish((96, 190, 180), (224, 240, 228), (236, 120, 160), spots=(250, 230, 120)),
    'okdre_quinronem': fish((224, 120, 50), (246, 220, 170), (60, 90, 160), spots=(250, 250, 250)),
    'okdre_turingui': fish((150, 100, 190), (222, 200, 236), (240, 180, 60)),
    'pao_rustico': loaf((160, 100, 50), (222, 188, 128)),
    'peixe_dell_aender': fish((88, 130, 196), (210, 226, 240), (60, 90, 150), spots=(170, 220, 255)),
    'peixe_grelhado': fish((150, 96, 56), (214, 170, 110), (100, 64, 40), plate=True),
    'peixe_jhoet': fish((126, 144, 110), (216, 214, 180), (90, 100, 70)),
    'peixe_leverkle': fish((200, 168, 66), (244, 230, 180), (170, 110, 40), round_=True),
    'peixe_oroke': fish((200, 66, 60), (240, 190, 170), (60, 40, 70), spots=(60, 30, 40)),
    'peixe_waeralhiquintus': fish((60, 84, 110), (150, 186, 190), (150, 220, 200), spots=(130, 255, 220), round_=True),
    'planta_fermentavel': cane(), 'pumpkin_soup': bowl((232, 130, 36), [br((246, 200, 100)), GREEN], c((196, 110, 36)), c((150, 80, 28)), True),
    'repair_kit': kit(WOOD, IRON, IRON), 'rishnuu_grimoire': book(lf((100, 34, 40)), me((150, 150, 160)), GOLD, gem=gm((240, 140, 60))),
    'roasted_roots': dice_food((190, 116, 52), GREEN), 'root_vegetable_pie': pie((196, 130, 62), br((160, 90, 40)), br((236, 130, 40))),
    'rough_cloth': roll((150, 128, 100), c((96, 74, 54)), True), 'sal_grosso': pouch((170, 150, 116), c((96, 74, 54)), gm((226, 232, 240))),
    'silver_heart_pendant': pendant(BLUE, me((206, 212, 224))),
    'smoked_trout': fish((160, 100, 44), (206, 160, 96), (110, 66, 30), spots=(96, 52, 26)),
    'sopa_de_ervas': bowl((110, 150, 66), [GREEN, br((214, 186, 120)), GREEND], steam=True),
    'torta_de_peixe': pie((190, 124, 58), br((222, 196, 140)), me((150, 170, 186))),
    'trail_marker': ([B(8, 0, 8, 2.2, 15, 2.2, DWOOD), B(8, 0, 8, 6, 2, 6, me((110, 108, 104))), B(10, 10, 8, 8, 3.6, 1, WOOD), B(14.4, 10.9, 8, 1.8, 1.8, 1, WOOD, ('z', 45)),
                      B(6.4, 6.4, 8, 6, 2.8, 1, WOOD), B(8, 15, 8, 3, 1.4, 3, c((196, 50, 46)))], 6),
    'traveler_rope': rope(), 'travelers_tea': drink((164, 96, 46), WOOD),
    'vindheed_manuscript': book(lf((150, 128, 96)), DWOOD, c((60, 110, 70))),
    'wild_berry_tart': pie((214, 150, 76), br((140, 36, 70)), gm((90, 46, 120))),
    'woodcutter_axe': (pole(-2, 17) + [B(8, 0, 8, 1.6, 5, 1.6, LEATHER), B(8, 11.6, 8, 2, 5, 2, IRON), B(10.6, 11, 8, 3.2, 6, 1, IRON),
                           B(12.8, 9.8, 8, 1.8, 8.4, .8, STEEL), B(14, 10.4, 8, .6, 7.2, .6, EDGE), B(6.2, 12.6, 8, 1.6, 3, 1.6, IRON)], 2),
    'ashen_buckler': shield(me((92, 94, 104)), DARK, me((180, 184, 196))),
    'watchman_shield': shield(c((52, 78, 140)), IRON, GOLD),
}
for name, ink, sig in (
        ('page_bard_banjo_notes', (196, 100, 40), 'note'), ('page_bard_flute_notes', (60, 150, 170), 'flute'),
        ('page_dark_flames', (110, 40, 130), 'flame'), ('page_dark_priest_healing', (130, 40, 70), 'cross'),
        ('page_earth_control', (140, 100, 56), 'rock'), ('page_elemental_magic', (50, 130, 220), 'bolt'),
        ('page_green_healing', (60, 160, 80), 'leaf'), ('page_life_drain', (170, 30, 50), 'eye'),
        ('page_light_priest_attacks', (222, 170, 50), 'star'), ('page_light_ray_arcane', (130, 100, 230), 'bolt'),
        ('page_offensive_nature', (90, 130, 40), 'leaf'), ('page_purifying_priest_attacks', (90, 180, 220), 'cross'),
        ('page_shadow_magic', (66, 52, 100), 'eye'), ('page_soul_steal', (50, 140, 120), 'eye'),
        ('page_storm_drums', (70, 100, 180), 'drum'), ('page_vital_assault', (200, 60, 90), 'fist'), ('page_windy_fist', (130, 170, 180), 'fist')):
    MODELS[name] = page(ink, SIG[sig])
TRAVEL, TRAVELT = lf((112, 92, 62)), c((74, 100, 70))
GUARD, GUARDT = me((140, 146, 158)), me((80, 84, 96))
KNIGHT, KNIGHTT = me((188, 194, 208)), me((120, 126, 142))
for names, mat, trim, style in ((('traveler_hood', 'traveler_tunic', 'traveler_trousers', 'traveler_boots'), TRAVEL, TRAVELT, 'travel'),
                                (('guard_coif', 'guard_hauberk', 'guard_chausses', 'guard_greaves'), GUARD, GUARDT, 'guard'),
                                (('knight_helm', 'knight_cuirass', 'knight_greaves', 'knight_sabatons'), KNIGHT, KNIGHTT, 'knight')):
    for name, fn in zip(names, (helmet, chest, legs, boots)): MODELS[name] = fn(mat, trim, style)

def tavern():
    for name, base in (('tavern_stool', (116, 76, 46)), ('tavern_table', (132, 88, 52))):
        rnd = random.Random(name); img = Image.new('RGBA', (16, 16))
        for y in range(16):
            for x in range(16):
                f = .9 + .14 * rnd.random() + (.1 if x % 4 == 1 else 0) - (.28 if x % 4 == 0 else 0)
                if (x % 4 == 2) and y in (2, 13): f = .5  # cavilhas
                img.putpixel((x, y), mul(base, f) + (255,))
        os.makedirs(f'{ASSETS}/textures/block', exist_ok=True)
        img.save(f'{ASSETS}/textures/block/{name}_procedural.png')

WEAPONLIKE = {'guard_spear', 'hunter_knife', 'woodcutter_axe'}

def main():
    os.makedirs(PREVIEW, exist_ok=True)
    wanted = sys.argv[1:] or list(MODELS)
    shots = []
    for name in wanted:
        elements, grip = MODELS[name]
        weapon = name in WEAPONLIKE
        tex = build(name, elements, grip, weapon)
        mats = []
        for e in elements:
            if e[2] not in mats: mats.append(e[2])
        preview.mats = mats
        shots.append(preview(elements, tex, weapon))
    sheet_ = Image.new('RGBA', (10 * 220, ((len(shots) + 9) // 10) * 220), (44, 46, 54, 255))
    for i, s in enumerate(shots): sheet_.paste(s, ((i % 10) * 220, (i // 10) * 220))
    sheet_.save(f'{PREVIEW}/objetos.png')
    tavern()
    print(len(shots), 'objetos')

if __name__ == '__main__':
    main()
