"""Vida em Veroogh: pavão, estandarte, fogueira e os soldados de púrpura claro. Rode: python3 tools/arte/veroogh_vida.py"""
import math
from criaturas import *
from flerin_rua import P

ROXO, CLARO, OURO = (96, 44, 132), (166, 130, 204), (222, 184, 78)
AZUL, VERDE, MADEIRA, ACO = (30, 72, 168), (34, 128, 100), (104, 68, 40), (172, 178, 190)

def pena(f, x, y, W, H, c):
    cx, cy = (W - 1) / 2, H * .16
    d = abs(x - cx) * 1.3 + abs(y - cy)
    if d < 2: return (24, 30, 90)
    if d < 4: return (40, 170, 170)
    if d < 6: return OURO
    if abs(x - cx) < .8: return (150, 170, 110)

def pavao():
    partes = [P('body', (-3, -3, -4), (6, 6, 9), 'fur', AZUL, (0, 17, 0)),
              P('neck', (-1.2, -8, -1.2), (2.4, 9, 2.4), 'fur', AZUL, (0, 15.5, -3.6), (.2, 0, 0)),
              P('head', (-1.6, -2.6, -2), (3.2, 3, 3.6), 'fur', (40, 96, 190), (0, -8, 0), parent='neck',
                paint=lambda f, x, y, W, H, c: (240, 236, 224) if f in ('left', 'right') and y in (1, 3) and x < 4 else None),
              P('beak', (-.5, -1.2, -3.6), (1, 1, 1.8), 'metal', (188, 168, 132), parent='head'),
              P('crest', (-1.4, -5.4, -.3), (2.8, 3, .6), 'cloth', AZUL, parent='head',
                paint=lambda f, x, y, W, H, c: (0, 0, 0, 0) if y > 1 and x % 2 else (40, 170, 170)),
              P('wing_r', (-.6, -2, -3), (.8, 4, 7), 'fur', (138, 104, 66), (-3.2, 16.6, 0)),
              P('wing_l', (-.2, -2, -3), (.8, 4, 7), 'fur', (138, 104, 66), (3.2, 16.6, 0)),
              P('leg_r', (-.5, 0, -.5), (1, 5, 1), 'leather', (150, 134, 112), (-1.4, 19, .5)),
              P('leg_l', (-.5, 0, -.5), (1, 5, 1), 'leather', (150, 134, 112), (1.4, 19, .5))]
    for i in range(9):
        partes.append(P(f'feather{i}', (-2, -17, i * .05), (4, 17, .3), 'fur', VERDE, (0, 16, 4), (-1.45, 0, (i - 4) * .05), paint=pena))
    return partes

def emblema(f, x, y, W, H, c):
    """Pavão de cauda aberta: cinco penas douradas com "olho" sobre o corpo azul."""
    if f not in ('front', 'back'): return None
    cx, base = (W - 1) / 2, H * .82
    for ang in (-1.15, -.58, 0, .58, 1.15):
        ox, oy = cx + math.sin(ang) * W * .34, base - math.cos(ang) * H * .6
        d = math.hypot(x - ox, y - oy)
        if d < 1.2: return (30, 40, 120)
        if d < 2.0: return (60, 180, 170)
        if d < 3.0: return OURO
        t = ((x - cx) * (ox - cx) + (y - base) * (oy - base)) / ((ox - cx) ** 2 + (oy - base) ** 2)
        if 0 < t < 1 and math.hypot(x - cx - t * (ox - cx), y - base - t * (oy - base)) < .7: return OURO
    if abs(x - cx) < 1.6 and -5 < y - base < 3: return (56, 110, 210)

def estandarte():
    return [P('pole', (-.8, -38, -.8), (1.6, 38, 1.6), 'wood', MADEIRA, (0, 24, 0)),
            P('bar', (-8, -.8, -.8), (16, 1.4, 1.4), 'metal', OURO, (0, -13, -1)),
            P('cloth0', (-7, 0, -.4), (14, 11, .7), 'cloth', ROXO, (0, -12, -1.6), paint=emblema),
            P('cloth1', (-7, 0, -.4), (14, 8, .7), 'cloth', ROXO, (0, 11, 0), parent='cloth0',
              paint=lambda f, x, y, W, H, c: OURO if x < 2 or x >= W - 2 else None),
            P('cloth2', (-7, 0, -.4), (14, 6, .7), 'cloth', ROXO, (0, 8, 0), parent='cloth1',
              paint=lambda f, x, y, W, H, c: (0, 0, 0, 0) if y > 3 and abs(x - W / 2) < (y - 3) * 1.6 else (OURO if x < 2 or x >= W - 2 else None))]

def fogueira():
    partes = [P(f'stone{i}', (-1.5, -2, -1.5), (3, 2, 3), 'stone', (112, 108, 104), (math.cos(i) * 6, 24, math.sin(i) * 6)) for i in range(7)]
    partes += [P('log_a', (-5, -1.6, -1), (10, 1.6, 2), 'wood', MADEIRA, (0, 23, 0), (0, .8, 0)),
               P('log_b', (-5, -1.6, -1), (10, 1.6, 2), 'wood', (84, 54, 32), (0, 22, 0), (0, -.8, 0)),
               P('flame_a', (-1.6, -6, -1.6), (3.2, 6, 3.2), 'skin', (240, 118, 34), (0, 22, 0), (0, .5, 0)),
               P('flame_b', (-.7, -10, -.7), (1.4, 7, 1.4), 'skin', (255, 208, 74), (0, 21, 0), (0, .8, 0))]
    partes += [P(f'tongue{i}', (-.8, -h, -.8), (1.6, h, 1.6), 'skin', cor, (x, 22.4, z), (z * .08, 0, -x * .08))
               for i, (x, z, h, cor) in enumerate([(-2.6, 1, 4, (214, 66, 30)), (2.4, -1.4, 5, (232, 92, 28)),
                                                   (.8, 2.6, 3, (255, 170, 50)), (-1.2, -2.4, 3.6, (240, 130, 36))])]
    return partes

def soldado(nome, mulher):
    L = look((214, 166, 132), (70, 44, 30) if not mulher else (36, 28, 30), (70, 80, 96), CLARO, CLARO, (66, 52, 84),
             ['hair_sides', 'helmet', 'cape', 'collar'] + (['hair_long'] if mulher else ['beard']), cape=ROXO, female=mulher)
    fora = hidden_for(L)
    partes = [p for p in dress(nome, L) if p.name not in fora and p.parent not in fora]
    if mulher:
        cabeca = next(p for p in partes if p.name == 'head')
        antes = cabeca.paint
        cabeca.paint = lambda f, x, y, W, H, c: (168, 82, 76) if f == 'front' and x == 12 - (y - 6) // 3 and 6 <= y <= 12 \
            else (antes(f, x, y, W, H, c) if antes else None)
    return partes + [
        P('breast', (-4.4, -.2, -2.7), (8.8, 9, 5.4), 'metal', ACO, parent='body',
          paint=lambda f, x, y, W, H, c: (CLARO if y >= H - 5 else emblema(f, x, y, W, H, c))),
        P('pauldron_r', (-3.8, -3, -2.8), (5.2, 3.6, 5.6), 'metal', ACO, parent='right_arm'),
        P('pauldron_l', (-1.4, -3, -2.8), (5.2, 3.6, 5.6), 'metal', ACO, parent='left_arm')]

if __name__ == '__main__':
    os.makedirs(PREVIEW, exist_ok=True)
    metodos, folha = '', Image.new('RGBA', (2000, 500))
    lista = [('peacock', 'peacock', pavao()), ('banner', 'peacock_banner', estandarte()), ('bonfire', 'north_bonfire', fogueira()),
             ('soldierMan', 'north_soldier', soldado('soldado', False)), ('soldierWoman', 'north_soldier_woman', soldado('soldada', True))]
    for i, (metodo, arq, partes) in enumerate(lista):
        for p in partes: p.uv = None
        pack(partes, 256, 256)
        img = emit(arq, partes, f'{TEX}/{arq}.png', 256, 256)
        metodos += java_method(metodo, partes, 256, 256)
        if i == 0:  # prévia do pavão com a cauda aberta
            for n in range(9):
                p = next(q for q in partes if q.name == f'feather{n}'); p.rot = (-.15, 0, (n - 4) * .36)
        folha.paste(draw(quads_of(partes, img, yaw=0.4, pitch=0.2), size=(400, 500)), (i * 400, 0))
    folha.save(f'{PREVIEW}/veroogh.png')
    with open('../../src/main/java/io/github/lukvi/verdenworld/client/VerooghGeometry.java', 'w') as f:
        f.write('package io.github.lukvi.verdenworld.client;\n\nimport net.minecraft.client.model.*;\n\n'
                '/** Gerado por tools/arte/veroogh_vida.py. Não edite à mão. */\n'
                f'final class VerooghGeometry {{\n{metodos}}}\n')
