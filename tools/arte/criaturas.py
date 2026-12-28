"""Modelos e peles de inimigos, moradores e fauna. Rode: python3 tools/arte/criaturas.py"""
import math, os, sys
from base import *

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '../..'))
TEX = f'{ROOT}/src/main/resources/assets/verden_world/textures/entity'
CLIENT = f'{ROOT}/src/main/java/io/github/lukvi/verdenworld/client'
PREVIEW = os.environ.get('PREVIEW', '/tmp/previa')

# ---------------------------------------------------------------- detalhes pintados
def face_paint(skin, iris, hair=None, beard=None, brow=None, lips=None, extra=None):
    """Rosto em 16x16: sobrancelha, olhos com branco e pupila, nariz, boca, cabelo e barba."""
    def f(face, x, y, W, H, c):
        if hair:
            if face == 'top': return material('hair', hair, x, y, W, H, random.Random(x * 31 + y))
            line = {'front': 3 + (x in (0, 1, W - 2, W - 1)) * 4, 'back': H - 3,
                    'left': 4 + (x > W // 2) * 7, 'right': 4 + (x < W // 2) * 7}.get(face, 0)
            if y < line: return mul(hair, 0.85 + 0.3 * (((x * 5) % 7) / 7))
        if face != 'front': return None
        if brow and y == 6 and (2 <= x <= 5 or 10 <= x <= 13): return brow
        if y in (8, 9):
            if x in (3, 12): return (240, 238, 232)
            if x in (4, 11): return iris if y == 8 else mul(iris, 0.6)
        if y in (10, 11) and x in (7, 8): return mul(skin, 0.88 if y == 10 else 0.80)
        if beard:
            if y >= 11 and not (y == 12 and 6 <= x <= 9):
                if y >= 12 or x < 4 or x > 11: return mul(beard, 0.85 + 0.3 * (((x * 3 + y) % 5) / 5))
        if y == 12 and 6 <= x <= 9: return lips or mul(skin, 0.68)
        if extra: return extra(x, y, c)
        return None
    return f

def belt(color, buckle=(206, 170, 80), at=0.72):
    def f(face, x, y, W, H, c):
        row = int(H * at)
        if face in ('top', 'bottom'): return None
        if row <= y < row + 3:
            if face == 'front' and W // 2 - 2 <= x < W // 2 + 2: return buckle if not (y == row + 1 and x == W // 2 - 1) else mul(buckle, .5)
            return mul(color, 1.1 if y == row else 0.85)
        return None
    return f

def chain(*fs):
    def f(face, x, y, W, H, c):
        for g in fs:
            o = g(face, x, y, W, H, c)
            if o is not None: c = o; hit = True
        return c
    return f

def band(color, top, bottom):
    def f(face, x, y, W, H, c):
        if face not in ('top', 'bottom') and top <= y / H < bottom:
            return mul(color, 1.0 - 0.15 * ((x + y) % 2))
        return None
    return f

def laces(color):
    def f(face, x, y, W, H, c):
        if face == 'front' and 3 <= y <= 11 and x in range(W // 2 - 2, W // 2 + 2):
            return color if (x + y) % 3 == 0 or (x - y) % 3 == 0 else mul(c, 0.55)
        return None
    return f

def emblem(color):
    """Cruz em aspa sobre o tabardo."""
    def f(face, x, y, W, H, c):
        if face == 'front':
            dx, dy = x - (W - 1) / 2, y - H * 0.36
            if abs(dx) <= 5 and abs(dy) <= 6 and min(abs(dx - dy * .8), abs(dx + dy * .8)) < 1.4: return color
        if face not in ('top', 'bottom') and (y >= H - 2 or x in (0, W - 1)): return color
        return None
    return f

# ---------------------------------------------------------------- corpo humanoide
def humanoid(skin, torso, sleeve, legs, boots, head_paint, torso_paint=None):
    def hand(face, x, y, W, H, c):
        if y >= H * 0.78 or face == 'bottom': return mul(skin, 1.0 - 0.1 * (x % 3 == 0 and y > H - 4))
        if int(H * 0.72) <= y < H * 0.78: return mul(sleeve[1], 0.65)
        return None
    def boot(face, x, y, W, H, c):
        if face == 'bottom': return mul(boots, 0.6)
        if y >= H * 0.60:
            if y < H * 0.60 + 2: return mul(boots, 1.3)
            if y >= H - 2: return mul(boots, 0.55)
            return mul(boots, 0.95 + 0.1 * ((x * 3 + y) % 4 == 0))
        return None
    return [
        Part('head', (-4, -8, -4), (8, 8, 8), ('skin', skin), paint=head_paint),
        Part('body', (-4, 0, -2), (8, 12, 4), torso, paint=torso_paint),
        Part('right_arm', (-3, -2, -2), (4, 12, 4), sleeve, pivot=(-5, 2, 0), paint=hand),
        Part('left_arm', (-1, -2, -2), (4, 12, 4), sleeve, pivot=(5, 2, 0), paint=hand),
        Part('right_leg', (-2, 0, -2), (4, 12, 4), legs, pivot=(-1.9, 12, 0), paint=boot),
        Part('left_leg', (-2, 0, -2), (4, 12, 4), legs, pivot=(1.9, 12, 0), paint=boot),
    ]

def hood(color, parent='head', peak=False):
    out = [
        Part('hood_top', (-4.6, -9, -4.4), (9.2, 1.2, 9.2), ('cloth', color), parent),
        Part('hood_back', (-4.6, -8, 3.8), (9.2, 9, 1.2), ('cloth', color), parent),
        Part('hood_right', (-4.9, -8, -4.4), (1, 8.5, 8.4), ('cloth', color), parent),
        Part('hood_left', (3.9, -8, -4.4), (1, 8.5, 8.4), ('cloth', color), parent),
        Part('hood_brim', (-4, -8.2, -4.6), (8, 1.4, 1), ('cloth', mul(color, .8)), parent),
    ]
    if peak: out.append(Part('hood_peak', (-2, -1.5, 0), (4, 3, 4), ('cloth', mul(color, .9)), parent, pivot=(0, -7.5, 4), rot=(-0.6, 0, 0)))
    return out

def bandit():
    skin, coat, pants, leather, red = (196, 148, 112), (92, 66, 44), (62, 56, 50), (116, 80, 46), (132, 36, 34)
    def mask(x, y, c):
        if y >= 10: return mul(red, 1.0 - 0.2 * ((x + y) % 4 == 0) - 0.02 * (y - 10))
    def scar(x, y, c):
        if x in (11, 12) and 4 <= y <= 9 and (x + y) % 2 == 0: return (150, 90, 80)
    head = face_paint(skin, (80, 60, 40), hair=(58, 40, 26), brow=(40, 28, 18),
                      extra=lambda x, y, c: mask(x, y, c) or scar(x, y, c))
    def head_paint(face, x, y, W, H, c):
        o = head(face, x, y, W, H, c)
        if face in ('left', 'right', 'back') and y >= 10: return mul(red, .85)
        return o
    parts = humanoid(skin, ('leather', coat), ('cloth', (128, 110, 82)), ('cloth', pants), (60, 40, 28), head_paint,
                     chain(laces((180, 160, 120)), belt((52, 34, 22))))
    parts += hood((70, 62, 50))
    parts += [
        Part('pouch', (-1.5, 0, -1), (3, 3.5, 1.5), ('leather', leather), 'body', pivot=(2.6, 8.4, -2.4)),
        Part('strap', (-0.8, 0, -0.3), (1.6, 13, 0.6), ('leather', (54, 36, 24)), 'body', pivot=(3, 0.4, -2.2), rot=(0, 0, 0.55)),
        Part('pad', (-3.5, -2.8, -2.5), (5, 3, 5), ('leather', leather), 'right_arm'),
        Part('scarf', (-4.5, -0.6, -2.7), (9, 2.2, 5.4), ('cloth', red), 'body'),
        Part('scarf_tail', (-1, 0, -0.4), (2.4, 5, 0.8), ('cloth', mul(red, .85)), 'body', pivot=(-2, 1, 2.6), rot=(0.15, 0, 0.1)),
    ]
    return parts

def bandit_archer():
    skin, green, pants, leather = (188, 140, 102), (66, 96, 56), (74, 60, 44), (130, 92, 52)
    parts = humanoid(skin, ('cloth', green), ('cloth', mul(green, 1.1)), ('leather', pants), (52, 36, 26),
                     face_paint(skin, (64, 110, 70), hair=(150, 96, 44), brow=(110, 70, 34)),
                     chain(laces((200, 180, 130)), belt((70, 46, 28))))
    def fletch(face, x, y, W, H, c):
        if y < H * 0.4: return (170, 40, 36) if (x + y) % 3 else (232, 224, 204)
    parts += hood((48, 74, 44), peak=True)
    parts += [
        Part('quiver', (-2, -5, 0), (4, 10, 3), ('leather', leather), 'body', pivot=(1, 5, 2), rot=(0, 0, 0.5),
             paint=band((200, 160, 80), 0.08, 0.18)),
        Part('arrow_a', (-1.4, -9, 0.6), (1, 4.5, 1), ('wood', (170, 130, 80)), 'body', pivot=(1, 5, 2), rot=(0, 0, 0.5), paint=fletch),
        Part('arrow_b', (0.3, -10, 1.2), (1, 5.5, 1), ('wood', (170, 130, 80)), 'body', pivot=(1, 5, 2), rot=(0, 0, 0.5), paint=fletch),
        Part('bracer', (-1.4, 3.6, -2.4), (4.8, 4.2, 4.8), ('leather', (96, 62, 36)), 'left_arm', paint=laces((210, 190, 140))),
        Part('cape', (-4.5, 0, 0), (9, 11, 0.6), ('cloth', (44, 66, 40)), 'body', pivot=(0, 0.2, 2.2), rot=(0.12, 0, 0)),
    ]
    return parts

def renegade_knight():
    steel, dark, purple, gold = (132, 140, 152), (72, 76, 88), (82, 40, 104), (204, 168, 76)
    def visor(face, x, y, W, H, c):
        if face == 'front':
            if y in (8, 9) and 2 <= x <= W - 3 and x not in (8, 9): return (214, 52, 40) if x in (5, 12) else (14, 10, 14)
            if x in (8, 9) and y > 4: return mul(c, 1.25)
            if y >= 12 and x % 3 == 0 and 2 <= x <= W - 3 and y < H - 2: return (30, 28, 34)
        if face not in ('top', 'bottom') and y in (4, 5): return mul(gold, 1.0 if y == 4 else .75)
        return None
    def legs_paint(face, x, y, W, H, c):
        if face in ('top',): return None
        if y >= H * 0.55: return mul(steel, (1.2 if y % 5 == 0 else 0.95) * (0.9 if y >= H - 3 else 1))
    parts = humanoid((180, 140, 110), ('mail', dark), ('mail', dark), ('mail', dark), (90, 96, 108), None, None)
    for p in parts:
        if p.name == 'head': p.mat, p.paint = ('metal', steel), visor
        if p.name.endswith('leg'): p.paint = legs_paint
        if p.name.endswith('arm'):
            p.paint = lambda face, x, y, W, H, c: mul(steel, 1.2 if y % 6 == 0 else .95) if y >= H * 0.55 else None
    parts += [
        Part('crest', (-0.7, -10.5, -3), (1.4, 2.5, 7), ('metal', gold), 'head'),
        Part('plume', (-1, -3, 0), (2, 3, 6), ('hair', purple), 'head', pivot=(0, -9.5, 2), rot=(-0.45, 0, 0)),
        Part('tabard', (-3.5, 0, -0.4), (7, 15, 0.8), ('cloth', purple), 'body', pivot=(0, 0.6, -2.3), paint=emblem(gold)),
        Part('gorget', (-4.5, -0.8, -2.8), (9, 2.4, 5.6), ('metal', steel), 'body'),
        Part('sword_belt', (-4.4, 9, -2.9), (8.8, 1.8, 5.8), ('leather', (60, 38, 28)), 'body', paint=belt((60, 38, 28), at=0)),
        Part('pauldron_r', (-4, -3.4, -3), (6, 4, 6), ('metal', steel), 'right_arm', paint=band(gold, 0.75, 1.0)),
        Part('pauldron_l', (-2, -3.4, -3), (6, 4, 6), ('metal', steel), 'left_arm', paint=band(gold, 0.75, 1.0)),
        Part('knee_r', (-2.4, 5, -2.9), (4.8, 2.6, 1.4), ('metal', (168, 174, 186)), 'right_leg'),
        Part('knee_l', (-2.4, 5, -2.9), (4.8, 2.6, 1.4), ('metal', (168, 174, 186)), 'left_leg'),
        Part('cape', (-5, 0, 0), (10, 17, 0.6), ('cloth', (58, 26, 72)), 'body', pivot=(0, 0.3, 2.5), rot=(0.14, 0, 0),
             paint=lambda face, x, y, W, H, c: (0, 0, 0, 0) if y > H - 5 and (x // 3 + y) % 3 == 0 else None),
    ]
    return parts

def troll():
    hide, belly, moss, bone, cloth = (104, 128, 92), (142, 152, 112), (66, 98, 46), (226, 216, 184), (96, 70, 48)
    def warts(face, x, y, W, H, c):
        if (x * 13 + y * 29) % 47 == 0: return mul(c, 1.3)
        if (x * 17 + y * 11) % 53 == 0: return mul(c, 0.7)
    def chest(face, x, y, W, H, c):
        if face == 'front' and 4 <= x < W - 4 and y > 6:
            return mul(belly, (0.82 if y % 6 == 0 or x == W // 2 else 1.0))
        if face in ('back', 'top') and ((x // 3) * 5 + (y // 3) * 7) % 6 == 0: return mul(moss, 0.9 + 0.2 * (x % 2))
        return warts(face, x, y, W, H, c)
    def face_(face, x, y, W, H, c):
        if face == 'front':
            if y in (6, 7) and (3 <= x <= 5 or W - 6 <= x <= W - 4):
                return (236, 186, 40) if x not in (4, W - 5) else (40, 20, 10)
            if y >= H - 3: return (46, 26, 26)
        return warts(face, x, y, W, H, c)
    nails = lambda face, x, y, W, H, c: (60, 52, 40) if face == 'front' and y >= H - 3 and x % 4 < 2 else warts(face, x, y, W, H, c)
    ragged = lambda face, x, y, W, H, c: (0, 0, 0, 0) if y > H - 5 and (x // 2 + y // 2) % 3 == 0 else None
    return [
        Part('body', (-7.5, -13, -5), (15, 13, 10), ('skin', hide), pivot=(0, 9, 0), rot=(0.22, 0, 0), paint=chest),
        Part('hump', (-6, -15, -1), (12, 5, 7), ('skin', mul(hide, .9)), 'body', paint=chest),
        Part('hips', (-5.5, 0, -4), (11, 4, 8), ('leather', cloth), pivot=(0, 9, 0), paint=belt((60, 40, 26), bone, 0.1)),
        Part('loin', (-3.5, 0, -0.5), (7, 8, 1), ('leather', mul(cloth, .85)), 'hips', pivot=(0, 3, -4), paint=ragged),
        Part('loin_back', (-4, 0, -0.5), (8, 7, 1), ('leather', mul(cloth, .8)), 'hips', pivot=(0, 3, 4), paint=ragged),
        Part('head', (-4.5, -6, -8), (9, 9, 8), ('skin', hide), pivot=(0, -3, -5), paint=face_),
        Part('brow', (-5, -5, -9), (10, 2.4, 2), ('skin', mul(hide, .8)), 'head', paint=warts),
        Part('nose', (-1.5, -3, -10), (3, 4, 2.5), ('skin', mul(hide, 1.08)), 'head'),
        Part('jaw', (-5, 1.6, -9), (10, 3, 8), ('skin', mul(hide, .88)), 'head', paint=warts),
        Part('tusk_r', (-4.2, -1.8, -9.4), (1.6, 4, 1.6), ('bone', bone), 'head'),
        Part('tusk_l', (2.6, -1.8, -9.4), (1.6, 4, 1.6), ('bone', bone), 'head'),
        Part('ear_r', (-4, -1.5, -0.5), (4, 3, 1), ('skin', mul(hide, 1.05)), 'head', pivot=(-4.4, -2, -3), rot=(0, 0.3, 0.35)),
        Part('ear_l', (0, -1.5, -0.5), (4, 3, 1), ('skin', mul(hide, 1.05)), 'head', pivot=(4.4, -2, -3), rot=(0, -0.3, -0.35)),
        Part('tuft', (-1, -3, -4), (2, 3, 6), ('hair', (50, 62, 30)), 'head', pivot=(0, -5.5, 0)),
        Part('right_arm', (-6, -2, -3), (6, 12, 6), ('skin', hide), pivot=(-7.2, -1, -1), paint=warts),
        Part('right_fore', (-6.8, 9, -3.8), (7.4, 10, 7.4), ('skin', mul(hide, .95)), 'right_arm', paint=nails),
        Part('right_band', (-7.2, 11, -4.2), (8.2, 2.5, 8.2), ('leather', cloth), 'right_arm'),
        Part('left_arm', (0, -2, -3), (6, 12, 6), ('skin', hide), pivot=(7.2, -1, -1), paint=warts),
        Part('left_fore', (-0.6, 9, -3.8), (7.4, 10, 7.4), ('skin', mul(hide, .95)), 'left_arm', paint=nails),
        Part('right_leg', (-3, 0, -3), (6, 12, 6), ('skin', mul(hide, .92)), pivot=(-4, 12, 0), paint=nails),
        Part('left_leg', (-3, 0, -3), (6, 12, 6), ('skin', mul(hide, .92)), pivot=(4, 12, 0), paint=nails),
    ]

def bandit_chief():
    red, leather, fur, iron, gold = (128, 34, 34), (84, 54, 34), (112, 92, 70), (116, 120, 130), (204, 162, 72)
    skin = (176, 128, 96)
    face_ = face_paint(skin, (110, 70, 40), hair=(46, 28, 18), brow=(30, 20, 12), beard=(46, 28, 18),
                       extra=lambda x, y, c: (150, 80, 70) if x in (4, 5) and 5 <= y <= 11 and x - 4 == (y // 4) % 2 else None)
    def head_paint(face, x, y, W, H, c):
        if face == 'front': return face_(face, x, y, W, H, c)
        if face == 'top' or y < H * .6: return (46, 28, 18)
    parts = humanoid(skin, ('leather', leather), ('leather', mul(leather, .9)), ('cloth', (54, 46, 44)), (58, 40, 28), head_paint)
    parts += [
        Part('mantle', (-6.5, -2, -3.5), (13, 4, 7), ('fur', fur), 'body'),
        Part('beard', (-3, -1.8, -4.8), (6, 4.2, 1.4), ('hair', (46, 28, 18)), 'head'),
        Part('band', (-4.4, -7.2, -4.4), (8.8, 1.8, 8.8), ('cloth', red), 'head'),
        Part('chest_plate', (-3.5, 1, -2.7), (7, 7, 0.8), ('metal', iron), 'body', paint=band(gold, 0.0, 0.18)),
        Part('belt', (-4.4, 9, -2.9), (8.8, 2, 5.8), ('leather', (50, 30, 20)), 'body', paint=belt((50, 30, 20), gold, 0)),
        Part('pauldron_r', (-4, -3.2, -3), (6, 3.6, 6), ('metal', iron), 'right_arm', paint=band(gold, 0.7, 1.0)),
        Part('spike_r', (-2.2, -5.6, -0.7), (1.4, 2.6, 1.4), ('metal', (190, 196, 206)), 'right_arm'),
        Part('bracer_l', (-1.4, 4, -2.4), (4.8, 4, 4.8), ('metal', mul(iron, .85)), 'left_arm'),
        Part('cape', (-5, 0, 0), (10, 15, 0.6), ('cloth', mul(red, .75)), 'body', pivot=(0, 0.3, 3.2), rot=(0.16, 0, 0),
             paint=lambda face, x, y, W, H, c: (0, 0, 0, 0) if y > H - 6 and (x // 2 + y) % 4 == 0 else None),
    ]
    return parts

def mercenary():
    skin, blue, leather, steel, gold = (184, 134, 98), (48, 78, 112), (100, 70, 44), (138, 144, 156), (204, 162, 72)
    face_ = face_paint(skin, (70, 100, 130), hair=(70, 46, 28), brow=(46, 30, 18), beard=(84, 58, 36))
    head = lambda face, x, y, W, H, c: face_(face, x, y, W, H, c) if face == 'front' else ((70, 46, 28) if face == 'top' or y < H * .6 else None)
    parts = humanoid(skin, ('mail', (96, 100, 112)), ('cloth', blue), ('cloth', (66, 58, 50)), (54, 38, 26), head)
    return parts + [
        Part('tabard', (-3.5, 0, -0.4), (7, 13, 0.8), ('cloth', blue), 'body', pivot=(0, 0.4, -2.3), paint=emblem(gold)),
        Part('belt', (-4.4, 9, -2.9), (8.8, 1.8, 5.8), ('leather', leather), 'body', paint=belt(leather, gold, 0)),
        Part('pauldron_l', (-2, -3, -3), (6, 3.6, 6), ('metal', steel), 'left_arm'),
        Part('helm', (-4.4, -9, -4.4), (8.8, 3.4, 8.8), ('metal', steel), 'head', paint=band(gold, 0.75, 1.0)),
        Part('scabbard', (-0.8, 0, -0.8), (1.6, 10, 1.6), ('leather', (60, 40, 28)), 'body', pivot=(4.8, 9, 0), rot=(0.4, 0, -0.15)),
    ]

def mercenary_archer():
    skin, green, leather, blue = (152, 104, 74), (86, 96, 56), (112, 80, 48), (48, 78, 112)
    face_ = face_paint(skin, (90, 60, 36), hair=(30, 22, 18), brow=(24, 18, 14))
    head = lambda face, x, y, W, H, c: face_(face, x, y, W, H, c) if face == 'front' else ((30, 22, 18) if face == 'top' or y < H * .7 else None)
    parts = humanoid(skin, ('leather', leather), ('cloth', green), ('cloth', (70, 62, 50)), (54, 38, 26), head)
    return parts + [
        Part('headband', (-4.4, -7, -4.4), (8.8, 1.6, 8.8), ('cloth', blue), 'head'),
        Part('tail', (-1.2, 0, 0), (2.4, 6, 1.6), ('hair', (30, 22, 18)), 'head', pivot=(0, -5, 4), rot=(0.25, 0, 0)),
        Part('quiver', (-2, -5, 0), (4, 10, 3), ('leather', leather), 'body', pivot=(-1, 5, 2), rot=(0, 0, -0.5)),
        Part('arrows', (-1.4, -9, 0.6), (3, 4.5, 1.4), ('cloth', (226, 220, 200)), 'body', pivot=(-1, 5, 2), rot=(0, 0, -0.5)),
        Part('scarf', (-4.5, -0.6, -2.7), (9, 2.2, 5.4), ('cloth', blue), 'body'),
        Part('belt', (-4.4, 9, -2.9), (8.8, 1.8, 5.8), ('leather', (60, 40, 28)), 'body', paint=belt((60, 40, 28))),
        Part('bracer', (-1.4, 3.6, -2.4), (4.8, 4.2, 4.8), ('leather', leather), 'left_arm'),
    ]

def golem():
    """Mesmos nomes de peças do troll, para usar a mesma animação."""
    stone, dark, moss, glow = (126, 124, 116), (84, 82, 78), (78, 108, 54), (255, 176, 60)
    def rock(face, x, y, W, H, c):
        if (x * 3 + y * 7) % 41 == 0 or (x * 11 + y * 5) % 67 == 0: return mul(c, .62)
        if face == 'top' or (y < 4 and (x * 5 + y) % 3 == 0): return mix(c, moss, .8)
    def core(face, x, y, W, H, c):
        if face == 'front' and abs(x - (W - 1) / 2) + abs(y - (H - 1) / 2) < 4.5:
            return mix(glow, (255, 240, 180), .5) if abs(x - (W - 1) / 2) < 2 else glow
        return rock(face, x, y, W, H, c)
    def eyes(face, x, y, W, H, c):
        if face == 'front' and y in (5, 6) and (2 <= x <= 4 or W - 5 <= x <= W - 3): return glow
        return rock(face, x, y, W, H, c)
    r = lambda color: ('stone', color)
    return [
        Part('body', (-8, -14, -5), (16, 13, 10), r(stone), pivot=(0, 9, 0), rot=(0.12, 0, 0), paint=core),
        Part('crag_r', (-9, -17, -2), (6, 5, 7), r(mul(stone, .9)), 'body', paint=rock),
        Part('crag_l', (3, -16, -1), (5, 4, 6), r(mul(stone, 1.05)), 'body', paint=rock),
        Part('waist', (-4.5, -2, -3.5), (9, 6, 7), r(dark), pivot=(0, 9, 0)),
        Part('head', (-4, -6, -5), (8, 7, 7), r(mul(stone, 1.08)), pivot=(0, -4, -4), paint=eyes),
        Part('brow', (-4.5, -5.6, -6), (9, 2, 2), r(dark), 'head'),
        Part('right_arm', (-6, -3, -3), (6, 9, 6), r(stone), pivot=(-9, -1, 0), paint=rock),
        Part('right_fore', (-7.5, 6, -4), (8, 12, 8), r(mul(stone, .94)), 'right_arm', paint=rock),
        Part('left_arm', (0, -3, -3), (6, 9, 6), r(stone), pivot=(9, -1, 0), paint=rock),
        Part('left_fore', (-0.5, 6, -4), (8, 12, 8), r(mul(stone, .94)), 'left_arm', paint=rock),
        Part('right_leg', (-3.5, 0, -3.5), (7, 12, 7), r(mul(stone, .86)), pivot=(-4.5, 12, 0), paint=rock),
        Part('left_leg', (-3.5, 0, -3.5), (7, 12, 7), r(mul(stone, .86)), pivot=(4.5, 12, 0), paint=rock),
    ]

def dire_wolf():
    coat, dark, pale, fang = (70, 72, 82), (38, 40, 48), (170, 170, 174), (238, 234, 220)
    def head(face, x, y, W, H, c):
        if face == 'front' and y in (4, 5) and x in (2, 3, W - 4, W - 3): return (224, 60, 40) if y == 4 else (120, 20, 20)
    def muzzle(face, x, y, W, H, c):
        if face == 'front' and y < 3: return (22, 18, 20)
        if y > H * .6: return mix(c, pale, .6)
    def paw(face, x, y, W, H, c):
        if face == 'front' and y >= H - 2 and x % 3 == 0: return fang
    parts = [
        Part('body', (-4, -4, -3), (8, 8, 11), ('fur', coat), pivot=(0, 12, 0)),
        Part('chest', (-5, -5, -8), (10, 10, 7), ('fur', mul(coat, 1.08)), 'body'),
        Part('mane', (-1, -7, -8), (2, 3, 13), ('hair', dark), 'body'),
        Part('tail', (-1.5, -1.5, 0), (3, 3, 10), ('fur', dark), 'body', pivot=(0, -2, 8), rot=(-0.5, 0, 0)),
        Part('head', (-3.5, -4, -5), (7, 7, 6), ('fur', coat), pivot=(0, 10, -8), paint=head),
        Part('muzzle', (-2, -0.5, -9), (4, 3, 4.5), ('fur', mul(coat, 1.1)), 'head', paint=muzzle),
        Part('jaw', (-1.6, 2.6, -8), (3.2, 1.2, 4), ('fur', dark), 'head'),
        Part('fang_r', (-1.7, 2, -8.8), (0.7, 1.8, 0.7), ('bone', fang), 'head'),
        Part('fang_l', (1, 2, -8.8), (0.7, 1.8, 0.7), ('bone', fang), 'head'),
        Part('ear_r', (-1, -3, -0.5), (2.4, 3.4, 1), ('fur', dark), 'head', pivot=(-2.4, -3.6, -1), rot=(0, 0, -0.2)),
        Part('ear_l', (-1.4, -3, -0.5), (2.4, 3.4, 1), ('fur', dark), 'head', pivot=(2.4, -3.6, -1), rot=(0, 0, 0.2)),
    ]
    for name, x, z in (('right_front_leg', -3.6, -6), ('left_front_leg', 3.6, -6), ('right_hind_leg', -2.8, 6), ('left_hind_leg', 2.8, 6)):
        parts.append(Part(name, (-1.5, -1, -1.5), (3, 13, 3), ('fur', mul(coat, .88)), pivot=(x, 12, z), paint=paw))
    return parts

# ---------------------------------------------------------------- moradores
def resident_parts():
    """Geometria única dos moradores. As UVs originais são mantidas; o resto vai para a metade de baixo."""
    base = [
        Part('head', (-4, -8, -4), (8, 8, 8), 'skin', uv=(0, 0)),
        Part('vendor_cap', (-3.5, -8, -3.5), (7, 1, 7), 'cap', 'head', uv=(32, 0)),
        Part('body', (-4, 0, -2), (8, 12, 4), 'torso', uv=(16, 16)),
        Part('vendor_apron', (-3, 1, -2.45), (6, 9, 0.8), 'apron', 'body', uv=(0, 32)),
        Part('right_arm', (-2, -2, -2), (4, 12, 4), 'sleeve', pivot=(-5, 2, 0), uv=(40, 16)),
        Part('patrol_spear', (-0.5, -15, -0.5), (1, 15, 1), 'spear', 'right_arm', pivot=(0, 10, -2), uv=(56, 48)),
        Part('left_arm', (-2, -2, -2), (4, 12, 4), 'sleeve', pivot=(5, 2, 0), uv=(32, 48)),
        Part('patrol_shield', (-3, -4, -1), (6, 8, 1), 'shield', 'left_arm', pivot=(0, 6, -2), uv=(48, 32)),
        Part('right_leg', (-2, 0, -2), (4, 12, 4), 'leg', pivot=(-1.9, 12, 0), uv=(0, 16)),
        Part('left_leg', (-2, 0, -2), (4, 12, 4), 'leg', pivot=(1.9, 12, 0), uv=(16, 48)),
    ]
    extra = [
        Part('cap_top', (-2, -10, -2), (4, 2, 4), 'cap', 'head', uv=(48, 48)),
        Part('nose', (-0.8, -3.8, -4.9), (1.6, 2, 1), 'nose', 'head'),
        Part('hair_long', (-4.4, -7, 3.2), (8.8, 11, 1.6), 'hair', 'head'),
        Part('hair_sides', (-4.5, -8.4, -3.8), (9, 3, 8.4), 'hair', 'head'),
        Part('bun', (-2.5, -10, 1), (5, 4, 4.5), 'hair', 'head'),
        Part('beard', (-3, -1.8, -4.8), (6, 3.6, 1.4), 'beard', 'head'),
        Part('hat_brim', (-6.5, -7.8, -6.5), (13, 1, 13), 'hat', 'head'),
        Part('hat_crown', (-4.3, -11, -4.3), (8.6, 3.4, 8.6), 'hat', 'head'),
        Part('hood', (-4.6, -9, -3.6), (9.2, 9.6, 8.6), 'hood', 'head'),
        Part('helmet', (-4.5, -9.4, -4.5), (9, 4, 9), 'helmet', 'head'),
        Part('skirt', (-4.6, 9, -2.8), (9.2, 8.5, 5.6), 'skirt', 'body'),
        Part('cape', (-4.5, 0, 2.2), (9, 14, 0.7), 'cape', 'body'),
        Part('satchel', (-1.2, 7, -2), (3.6, 4, 1.8), 'leather', 'body', pivot=(-2.6, 2.6, -1.2)),
        Part('collar', (-4.4, -0.4, -2.5), (8.8, 1.8, 5), 'collar', 'body'),
        Part('crown', (-4.4, -10.6, -4.4), (8.8, 2.4, 8.8), 'crown', 'head'),
    ]
    pack(extra, 128, 128, start=64)
    return base + extra

OPTIONAL = ['hair_long', 'hair_sides', 'bun', 'beard', 'hat_brim', 'hat_crown', 'hood', 'helmet', 'skirt', 'cape', 'satchel', 'collar', 'crown']

def look(skin, hair, eyes, torso, sleeve, legs, extras, **k):
    return dict(skin=skin, hair=hair, eyes=eyes, torso=torso, sleeve=sleeve, legs=legs, extras=extras, **k)

LOOKS = {
    'amalia': look((214, 164, 128), (132, 62, 30), (80, 120, 70), (146, 62, 82), (222, 206, 178), (110, 46, 60), ['hair_sides', 'bun', 'skirt', 'collar'], apron=(236, 228, 208), female=True),
    'tomas': look((188, 132, 92), (74, 46, 26), (70, 100, 140), (110, 136, 64), (206, 186, 140), (98, 74, 48), ['hair_sides', 'beard', 'hat_brim', 'hat_crown', 'satchel'], hat=(212, 178, 98)),
    'ivo': look((204, 156, 122), (150, 144, 136), (70, 90, 110), (76, 96, 124), (168, 156, 136), (66, 56, 48), ['hair_sides', 'beard', 'collar', 'satchel'], apron=(122, 82, 46), workman=True),
    'lina': look((172, 116, 82), (70, 38, 24), (150, 96, 40), (42, 116, 112), (232, 220, 192), (164, 110, 44), ['hair_sides', 'hair_long', 'skirt', 'collar'], apron=(226, 210, 170), female=True),
    'nagdaar_patrol': look((184, 134, 100), (48, 34, 24), (90, 70, 50), (78, 100, 72), (96, 102, 110), (60, 56, 52), ['helmet', 'cape', 'beard'], patrol=True, cape=(62, 82, 58), helmet=(128, 134, 144)),
    'market_vendor': look((194, 142, 106), (60, 40, 30), (90, 66, 40), (196, 176, 132), (230, 220, 196), (96, 66, 44), ['hair_sides', 'satchel', 'collar', 'beard'], apron=(206, 190, 150), cap=(104, 70, 46), vest=(108, 72, 48)),
    'traveler': look((166, 112, 78), (38, 28, 22), (110, 120, 130), (128, 98, 66), (104, 82, 58), (70, 60, 50), ['hood', 'cape', 'satchel'], hood=(96, 92, 78), cape=(96, 92, 78)),
    'local': look((208, 158, 120), (100, 64, 32), (70, 110, 150), (156, 112, 66), (214, 196, 160), (88, 68, 48), ['hair_sides', 'collar']),
    'local_2': look((150, 100, 70), (34, 24, 20), (84, 58, 36), (96, 76, 128), (178, 160, 190), (64, 50, 80), ['hair_sides', 'hair_long', 'skirt'], female=True),
    'local_3': look((224, 178, 144), (182, 128, 56), (80, 130, 160), (64, 108, 132), (206, 200, 180), (54, 66, 80), ['hair_sides', 'hat_brim', 'hat_crown'], hat=(122, 84, 52)),
    'local_4': look((182, 128, 92), (112, 108, 104), (60, 80, 60), (134, 60, 48), (210, 190, 156), (96, 50, 40), ['hair_sides', 'bun', 'skirt', 'collar'], female=True, apron=(214, 204, 184)),
    'local_5': look((198, 146, 108), (138, 76, 36), (100, 130, 60), (98, 116, 56), (184, 168, 120), (80, 62, 40), ['hair_sides', 'beard', 'cape'], cape=(120, 86, 52)),
    # Corte e guardas. Cores e traços vêm dos livros quando descritos; o restante é adaptação.
    'guard_flerin': look((150, 102, 70), (40, 28, 22), (90, 62, 36), (196, 148, 66), (150, 112, 60), (112, 84, 52), ['helmet', 'cape'], patrol=True, cape=(214, 164, 60), helmet=(204, 164, 86), shield=(184, 120, 44)),
    'guard_jord': look((196, 150, 118), (30, 24, 24), (90, 60, 50), (46, 44, 52), (58, 56, 66), (36, 34, 42), ['helmet', 'cape'], patrol=True, cape=(96, 30, 38), helmet=(70, 70, 82), shield=(112, 28, 36)),
    'guard_veroogh': look((214, 170, 138), (120, 84, 48), (80, 120, 160), (222, 220, 214), (168, 170, 182), (112, 92, 140), ['helmet', 'cape'], patrol=True, cape=(112, 70, 150), helmet=(212, 214, 224), shield=(108, 66, 150)),
    'guard_nagdaar': look((176, 140, 120), (20, 20, 20), (110, 40, 30), (42, 48, 46), (60, 66, 62), (30, 32, 34), ['helmet', 'cape', 'beard'], patrol=True, cape=(40, 72, 46), helmet=(52, 58, 62), shield=(34, 62, 40)),
    'rainha_lena': look((176, 122, 84), (226, 224, 220), (96, 66, 40), (232, 208, 150), (240, 232, 208), (214, 176, 90), ['hair_sides', 'skirt', 'cape', 'collar', 'crown'], cape=(214, 154, 50), female=True),
    'rei_konge': look((232, 212, 204), (214, 216, 224), (190, 24, 30), (30, 28, 34), (38, 34, 42), (28, 26, 32), ['hair_sides', 'hair_long', 'cape', 'collar', 'crown'], cape=(24, 22, 28)),
    'rainha_harley': look((238, 204, 184), (232, 128, 168), (110, 170, 200), (176, 24, 44), (196, 40, 56), (150, 18, 38), ['hair_sides', 'hair_long', 'skirt', 'collar', 'crown'], female=True),
    'rei_kizaki': look((206, 198, 190), (36, 30, 30), (240, 130, 20), (34, 34, 40), (44, 42, 48), (28, 28, 32), ['hair_sides', 'hair_long', 'beard', 'cape', 'crown'], cape=(30, 40, 34)),
    'cavaleiro_esmeralda': look((190, 160, 140), (26, 22, 20), (16, 16, 18), (28, 128, 86), (36, 108, 80), (22, 70, 56), ['helmet', 'cape'], patrol=True, cape=(16, 60, 46), helmet=(44, 164, 112), shield=(20, 100, 74)),
    'arauto': look((190, 136, 98), (60, 42, 30), (80, 100, 70), (120, 50, 60), (214, 196, 150), (60, 52, 64), ['hair_sides', 'hat_brim', 'hat_crown', 'collar', 'satchel'], hat=(130, 40, 52)),
}

def dress(name, L):
    parts = resident_parts()
    skin, hair = L['skin'], L['hair']
    head = face_paint(skin, L['eyes'], hair=hair, brow=mul(hair, .7), lips=(170, 82, 80) if L.get('female') else None,
                      beard=mul(hair, .95) if 'beard' in L['extras'] else None,
                      extra=(lambda x, y, c: (mix(skin, (210, 90, 80), .35) if y == 11 and x in (3, 4, 11, 12) else None)) if L.get('female') else None)
    def torso(face, x, y, W, H, c):
        vest = L.get('vest')
        if vest and face == 'front' and (x < 5 or x >= W - 5): return mul(vest, 1.0 - .1 * ((x + y) % 2))
        if face == 'front' and y < 7 and abs(x - (W - 1) / 2) < 4 - y * .55: return skin if y < 4 else mul(L['sleeve'], 1.05)
        return chain(laces(mul(L['sleeve'], 1.1)), belt((76, 50, 30)))(face, x, y, W, H, c)
    def sleeve(face, x, y, W, H, c):
        if face == 'bottom' or y >= H * .80: return mul(skin, .9 if (y > H - 4 and x % 3 == 0) else 1)
        if y >= H * .70: return mul(L['torso'], .8)
    def leg(face, x, y, W, H, c):
        if face == 'bottom' or y >= H * .68:
            return mul((70, 46, 30), 1.35 if y == int(H * .68) else (0.6 if y >= H - 2 else 1.0))
    def apron(face, x, y, W, H, c):
        if face in ('front',) and (H - 9 <= y <= H - 4) and 3 <= x < W - 3:
            return mul(c, .72 if y == H - 9 or x in (3, W - 4) else .92)
    def hood_paint(face, x, y, W, H, c):
        if face == 'front' and 2 <= x < W - 2 and 4 <= y < H - 1: return (0, 0, 0, 0)
        if face == 'front' and 1 <= x < W - 1 and y >= 3: return mul(c, .65)
    def shield(face, x, y, W, H, c):
        if face == 'front':
            if x in (0, 1, W - 2, W - 1) or y in (0, 1, H - 2, H - 1): return (150, 156, 166)
            if abs(x - (W - 1) / 2) < 1.5 or abs(y - (H - 1) / 2) < 1.5: return (196, 160, 70)
    def spear(face, x, y, W, H, c):
        if y < 7: return (206, 212, 222) if x % 2 == 0 else (160, 168, 180)
        if y in (7, 8, 9): return (150, 40, 36)
    def crown_paint(face, x, y, W, H, c):
        if face in ('top', 'bottom'): return (0, 0, 0, 0)
        if y < H // 2 and x % 3 == 2: return (0, 0, 0, 0)
        if y >= H - 2 and x % 4 == 1: return (170, 40, 60)
    mats = {
        'skin': (('skin', skin), head), 'nose': (('skin', mul(skin, .93)), None),
        'torso': (('cloth', L['torso']), torso), 'sleeve': (('cloth', L['sleeve']), sleeve),
        'leg': (('cloth', L['legs']), leg), 'apron': (('cloth', L.get('apron', (200, 190, 160))), apron),
        'cap': (('cloth', L.get('cap', (120, 80, 56))), None), 'spear': (('wood', (120, 84, 50)), spear),
        'shield': (('wood', L.get('shield', (70, 92, 62))), shield), 'hair': (('hair', hair), None), 'beard': (('hair', mul(hair, .95)), None),
        'hat': (('wood' if name == 'tomas' else 'leather', L.get('hat', (150, 110, 60))), band((140, 52, 40), .55, .9)),
        'hood': (('cloth', L.get('hood', (90, 80, 70))), hood_paint), 'helmet': (('metal', L.get('helmet', (130, 134, 140))), band((188, 150, 70), .7, 1.0)),
        'skirt': (('cloth', L['legs']), band(mul(L['legs'], 1.35), .82, .92)), 'cape': (('cloth', L.get('cape', (90, 70, 60))), None),
        'crown': (('metal', (226, 184, 72)), crown_paint),
        'leather': (('leather', (118, 80, 46)), belt((72, 48, 30), at=.2)), 'collar': (('cloth', mul(L['sleeve'], 1.08)), None),
    }
    for p in parts:
        p.mat, p.paint = mats[p.mat]
    return parts

def hidden_for(L):
    shown = set(L['extras'])
    hidden = {n for n in OPTIONAL if n not in shown}
    if not L.get('apron'): hidden.add('vendor_apron')
    if not L.get('cap'): hidden |= {'vendor_cap', 'cap_top'}
    if not L.get('patrol'): hidden |= {'patrol_shield', 'patrol_spear'}
    return hidden

# ---------------------------------------------------------------- fauna e licantropo
def deer():
    coat, light, dark, bone = (146, 94, 52), (234, 218, 186), (66, 42, 28), (218, 202, 164)
    def body(face, x, y, W, H, c):
        if face == 'bottom' or (face in ('left', 'right') and y > H * .72): return mix(c, light, .75)
        if face == 'top' and abs(x - W / 2) < 2: return mul(c, .75)
        if face in ('left', 'right', 'top') and (x * 7 + y * 11) % 37 == 0 and y < H * .6: return mix(c, light, .7)
        if face == 'back' and y < H * .65: return mix(c, light, .9)
    def head(face, x, y, W, H, c):
        if face in ('left', 'right') and y in (3, 4):
            ex = x if face == 'left' else W - 1 - x
            if ex in (2, 3): return (22, 14, 10) if not (ex == 2 and y == 3) else (230, 230, 230)
    def muzzle(face, x, y, W, H, c):
        if face == 'front' and y < 3: return (34, 22, 18)
        if y > H * .55 or face == 'bottom': return mix(c, light, .8)
    hoof = lambda face, x, y, W, H, c: (44, 32, 24) if y >= H - 3 and face not in ('top',) else None
    parts = [
        Part('body', (-4, -4, -7), (8, 8, 14), ('fur', coat), pivot=(0, 11, 0), paint=body),
        Part('chest', (-3.5, -3, -8.5), (7, 7, 3), ('fur', mix(coat, light, .25)), 'body'),
        Part('tail', (-1.5, -4, 6.6), (3, 4, 2), ('fur', light), 'body'),
        Part('head', (-2.5, -9, -5.5), (5, 5, 6), ('fur', coat), pivot=(0, 9, -6), paint=head),
        Part('neck', (-2, -6, -2), (4, 9, 4), ('fur', coat), 'head', rot=(0.35, 0, 0)),
        Part('muzzle', (-1.6, -7, -8.8), (3.2, 3, 3.6), ('fur', mul(coat, 1.05)), 'head', paint=muzzle),
        Part('ear_r', (-3, -1.2, -0.5), (3, 2, 1), ('fur', coat), 'head', pivot=(-2.2, -8.5, -0.5), rot=(0, 0.2, 0.45)),
        Part('ear_l', (0, -1.2, -0.5), (3, 2, 1), ('fur', coat), 'head', pivot=(2.2, -8.5, -0.5), rot=(0, -0.2, -0.45)),
    ]
    for side, s in (('r', -1), ('l', 1)):
        parts += [
            Part(f'antler_{side}', (-0.5, -7, -0.5), (1, 7, 1), ('bone', bone), 'head', pivot=(1.4 * s, -8.8, -1), rot=(-0.25, 0, 0.42 * s)),
            Part(f'tine_{side}_a', (-0.5, -4, -0.5), (1, 4, 1), ('bone', bone), f'antler_{side}', pivot=(0, -3, 0), rot=(0.9, 0, 0)),
            Part(f'tine_{side}_b', (-0.5, -4.5, -0.5), (1, 4.5, 1), ('bone', bone), f'antler_{side}', pivot=(0, -6.5, 0), rot=(0.2, 0, 0.6 * s)),
            Part(f'tine_{side}_c', (-0.5, -3, -0.5), (1, 3, 1), ('bone', mul(bone, 1.05)), f'antler_{side}', pivot=(0, -6.8, 0), rot=(0.3, 0, -0.55 * s)),
        ]
    for name, x, z in (('right_front_leg', -2.6, -5), ('left_front_leg', 2.6, -5), ('right_hind_leg', -2.6, 5), ('left_hind_leg', 2.6, 5)):
        parts += [Part(name, (-1.2, -1, -1.5), (2.4, 6, 3), ('fur', mul(coat, .9)), pivot=(x, 15, z)),
                  Part(name + '_shin', (-0.8, 4.5, -0.8), (1.6, 4.5, 1.6), ('fur', mul(coat, .72)), name, paint=hoof)]
    return parts

def boar():
    coat, snout, dark, bone = (90, 66, 50), (160, 112, 98), (42, 32, 26), (234, 224, 196)
    def head(face, x, y, W, H, c):
        if face == 'front' and y in (5, 6) and x in (2, 3, W - 4, W - 3): return (20, 12, 10) if x in (3, W - 4) else (150, 60, 40)
    def nose(face, x, y, W, H, c):
        if face == 'front':
            if y in (2, 3) and x in (1, 2, W - 3, W - 2): return (60, 30, 30)
            return mul(snout, 1.12 if y < 2 else 1.0)
    bristle = lambda face, x, y, W, H, c: (0, 0, 0, 0) if face in ('left', 'right') and y < 4 and (x + y * 2) % 5 < 2 else None
    hoof = lambda face, x, y, W, H, c: (30, 22, 18) if y >= H - 3 and face != 'top' else None
    parts = [
        Part('body', (-5, -5, -6), (10, 10, 13), ('fur', coat), pivot=(0, 14, 0)),
        Part('shoulders', (-5.5, -6, -7), (11, 11, 6), ('fur', mul(coat, .9)), 'body'),
        Part('mane', (-1, -9, -7), (2, 4, 11), ('hair', dark), 'body', paint=bristle),
        Part('tail', (-0.5, 0, -0.5), (1, 5, 1), ('fur', dark), 'body', pivot=(0, -3, 7), rot=(0.5, 0, 0)),
        Part('head', (-4, -3.5, -6), (8, 8, 6), ('fur', coat), pivot=(0, 14.5, -7), rot=(0.12, 0, 0), paint=head),
        Part('snout', (-2.5, 0, -10), (5, 3.6, 4.2), ('skin', mul(coat, 1.15)), 'head', paint=nose),
        Part('jaw', (-2.2, 3.4, -8.6), (4.4, 1.4, 4), ('fur', dark), 'head'),
        Part('ear_r', (-1.5, -3, -0.5), (3, 3, 1), ('fur', dark), 'head', pivot=(-3, -3, -2), rot=(-0.2, 0.2, -0.35)),
        Part('ear_l', (-1.5, -3, -0.5), (3, 3, 1), ('fur', dark), 'head', pivot=(3, -3, -2), rot=(-0.2, -0.2, 0.35)),
    ]
    for side, s in (('r', -1), ('l', 1)):
        parts += [Part(f'tusk_{side}', (-0.5, -2, -0.5), (1, 3, 1), ('bone', bone), 'head', pivot=(2.9 * s, 2.6, -8.4), rot=(0, 0, 0.45 * s)),
                  Part(f'tusk_{side}_tip', (-0.4, -2.2, -0.4), (0.8, 2.2, 0.8), ('bone', mul(bone, 1.06)), f'tusk_{side}', pivot=(0, -1.8, 0), rot=(0, 0, -0.55 * s))]
    for name, x, z in (('right_front_leg', -3.4, -4.5), ('left_front_leg', 3.4, -4.5), ('right_hind_leg', -3.2, 5), ('left_hind_leg', 3.2, 5)):
        parts.append(Part(name, (-1.5, -1, -1.5), (3, 6, 3), ('fur', mul(coat, .75)), pivot=(x, 19, z), paint=hoof))
    return parts

def lycanthrope():
    """Repinta a pele do licantropo sobre as UVs do modelo já existente."""
    coat, dark, claw, fang = (92, 88, 92), (48, 44, 50), (222, 214, 196), (240, 236, 222)
    def head(face, x, y, W, H, c):
        if face == 'front':
            if y in (6, 7) and (2 <= x <= 5 or 10 <= x <= 13): return (8, 6, 8) if not (x in (3, 12) and y == 6) else (190, 40, 40)
            if y == 5 and (1 <= x <= 6 or 9 <= x <= 14): return dark
    def torso(face, x, y, W, H, c):
        if face == 'front' and 4 <= x < W - 4:
            line = x in (W // 2, W // 2 - 1) and y > 3 or y in (10, 17, 22) or (y == 9 and 4 < x < W - 5)
            return mul(c, .7) if line else mix(c, (150, 132, 124), .45)
        if face == 'back' and abs(x - W / 2) < 3: return mul(c, .6)
    def muzzle(face, x, y, W, H, c):
        if face == 'front' and y < 2: return (24, 18, 20)
        if face != 'top' and y >= H - 2: return (110, 36, 40)
    def fr(name, o, s, uv, mat, paint=None, parent=None, pivot=(0, 0, 0)):
        return Part(name, o, s, mat, parent, pivot, uv=uv, paint=paint)
    claws = ('bone', claw)
    return [
        fr('body', (-6, 0, -3), (12, 14, 6), (40, 24), ('fur', coat), torso),
        fr('head', (-4, -8, -4), (8, 8, 8), (0, 0), ('fur', coat), head),
        fr('muzzle', (-2, -1, -3), (4, 3, 4), (40, 0), ('fur', mul(coat, 1.1)), muzzle, 'head', (0, 1, -3)),
        fr('fang_l', (-0.5, 0, -0.5), (1, 2, 1), (120, 8), ('bone', fang), None, 'muzzle', (-1, 1, -2)),
        fr('fang_r', (-0.5, 0, -0.5), (1, 2, 1), (120, 8), ('bone', fang), None, 'muzzle', (1, 1, -2)),
        fr('ear_l', (-1, -4, -1), (2, 4, 2), (64, 0), ('fur', dark), None, 'head', (-3, -7, -1)),
        fr('ear_r', (-1, -4, -1), (2, 4, 2), (64, 0), ('fur', dark), None, 'head', (3, -7, -1)),
        fr('right_arm', (-2, -2, -2), (4, 12, 4), (80, 0), ('fur', coat), None, None, (-7, 2, 0)),
        fr('left_arm', (-2, -2, -2), (4, 12, 4), (100, 0), ('fur', coat), None, None, (7, 2, 0)),
        fr('claws_r', (-1.5, 0, -0.5), (1, 3, 1), (120, 0), claws, None, 'right_arm', (0, 8, -1.5)),
        fr('claws_l', (0.5, 0, -0.5), (1, 3, 1), (120, 0), claws, None, 'left_arm', (0, 8, -1.5)),
        fr('right_leg', (-2.5, 0, -2.5), (5, 14, 5), (80, 24), ('fur', mul(coat, .85)), None, None, (-3, 14, 0)),
        fr('left_leg', (-2.5, 0, -2.5), (5, 14, 5), (104, 24), ('fur', mul(coat, .85)), None, None, (3, 14, 0)),
        fr('tail', (-1.5, -1.5, 0), (3, 3, 8), (0, 48), ('fur', dark), None, None, (0, 10, 3)),
    ]

# ---------------------------------------------------------------- saída
def emit(name, parts, path, width, height):
    img = paint_texture(name, parts, width, height)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.save(path)
    return img

def java_method(method, parts, w, h, extra=''):
    return (f'    public static TexturedModelData {method}() {{\n        ModelData data = new ModelData();\n'
            f'        ModelPartData root = data.getRoot();\n{extra}{java_parts(parts)}\n'
            f'        return TexturedModelData.of(data, {w}, {h});\n    }}\n')

def resident_java():
    """Peças extras dos moradores e o que cada aparência esconde."""
    extras = [p for p in resident_parts()[10:] if p.name != 'cap_top']  # o topo da boina já está no modelo
    for p in extras: p.mat = True
    q = lambda names: ', '.join(f'"{n}"' for n in names)
    cases = ''.join(f'            case "{n}" -> Set.of({q(sorted(hidden_for(L)))});\n' for n, L in LOOKS.items() if n != 'local')
    src = ('package io.github.lukvi.verdenworld.client;\n\n'
           'import net.minecraft.client.model.ModelPartBuilder;\nimport net.minecraft.client.model.ModelPartData;\n'
           'import net.minecraft.client.model.ModelTransform;\nimport java.util.Set;\n\n'
           '/** Gerado por tools/arte/criaturas.py; edite o script, não este arquivo. */\n'
           'final class ResidentLooks {\n    private ResidentLooks() { }\n\n'
           f'    static final String[] HEAD = {{{q(p.name for p in extras if p.parent == "head")}}};\n'
           f'    static final String[] BODY = {{{q(p.name for p in extras if p.parent == "body")}}};\n\n'
           '    static void addExtras(ModelPartData p_head, ModelPartData p_body) {\n'
           + '\n'.join(java_parts(extras_for_java(extras)).split('\n')[4:]) +
           '\n    }\n\n    static Set<String> hidden(String look) {\n        return switch (look) {\n'
           + cases +
           f'            default -> Set.of({q(sorted(hidden_for(LOOKS["local"])))});\n        }};\n    }}\n}}\n')
    open(os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../src/main/java/io/github/lukvi/verdenworld/client/ResidentLooks.java'), 'w').write(src)

def extras_for_java(extras):
    """java_parts espera o pai antes do filho; aqui os pais (cabeça e corpo) já existem."""
    heads = [Part('head', (0, 0, 0), (0, 0, 0), None), Part('body', (0, 0, 0), (0, 0, 0), None)]
    return heads + extras

def main(only_preview=False):
    os.makedirs(PREVIEW, exist_ok=True)
    shots, java = {}, {}
    for name, build in (('bandit', bandit), ('bandit_archer', bandit_archer), ('renegade_knight', renegade_knight), ('troll', troll),
                        ('bandit_chief', bandit_chief), ('stone_golem', golem),
                        ('mercenary', mercenary), ('mercenary_archer', mercenary_archer)):
        parts = build(); pack(parts, 128, 128)
        img = emit(name, parts, f'{TEX}/v2/{name}.png', 128, 128)
        shots[name] = draw(quads_of(parts, img))
        hat = '' if name in ('troll', 'stone_golem') else '        root.addChild("hat", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 0.0F, 0.0F));\n'
        java[name] = java_method({'bandit': 'bandit', 'bandit_archer': 'archer', 'renegade_knight': 'knight', 'troll': 'troll', 'bandit_chief': 'chief', 'stone_golem': 'golem', 'mercenary': 'mercenary', 'mercenary_archer': 'mercenaryArcher'}[name], parts, 128, 128, hat)
    write_java('MedievalModels', ''.join(java.values()))
    for name, L in LOOKS.items():
        parts = dress(name, L)
        img = emit(name, parts, f'{TEX}/v2/resident_{name}.png', 128, 128)
        shots['morador_' + name] = draw(quads_of(parts, img, hidden=hidden_for(L)))
    resident_java()
    for name, build in (('deer', deer), ('boar', boar), ('wolf', dire_wolf)):
        parts = build(); pack(parts, 128, 64)
        img = emit(name, parts, f'{TEX}/v2/dire_wolf.png' if name == 'wolf' else f'{TEX}/fauna/{name}.png', 128, 64)
        shots[name] = draw(quads_of(parts, img, yaw=1.05, pitch=0.3), size=(440, 380))
        java[name] = java_method(name + 'Data', parts, 128, 64)
    fauna_java(java['deer'] + '\n' + java['boar'] + '\n' + java['wolf'])
    parts = lycanthrope()
    img = paint_texture('lycanthrope', parts, 128, 128).resize((128, 128), Image.NEAREST)  # o projeto fixa 128x128
    img.save(f'{TEX}/lycanthrope.png')
    big = img.resize((256, 256), Image.NEAREST)
    shots['lycanthrope'] = draw(quads_of(parts, big))
    for group, keys in (('inimigos', ['bandit', 'bandit_archer', 'renegade_knight', 'troll', 'lycanthrope']),
                        ('moradores', ['morador_' + n for n in LOOKS]), ('fauna', ['deer', 'boar'])):
        cols = min(len(keys), 6 if group == 'moradores' else 5)
        w, h = shots[keys[0]].size
        sheet = Image.new('RGBA', (cols * w, ((len(keys) + cols - 1) // cols) * h), (44, 46, 54, 255))
        for i, k in enumerate(keys):
            sheet.paste(shots[k], ((i % cols) * w, (i // cols) * h))
        sheet.save(f'{PREVIEW}/{group}.png')

def write_java(cls, body):
    open(f'{CLIENT}/{cls}.java', 'w').write(f'''package io.github.lukvi.verdenworld.client;

import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;

/** Geometria gerada por tools/arte/criaturas.py; edite o script, não este arquivo. */
final class {cls} {{
    private {cls}() {{ }}

{body}}}
''')

def fauna_java(body):
    write_java('FaunaGeometry', body)

if __name__ == '__main__':
    main()
