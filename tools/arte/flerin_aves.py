"""Pombas brancas da praça de Flerin. Rode: python3 tools/arte/flerin_aves.py"""
from criaturas import *

BRANCO, CINZA, BICO, PE = (236, 230, 218), (164, 160, 162), (220, 150, 62), (196, 96, 84)

def P(name, origin, size, color, pivot=(0, 0, 0), rot=(0, 0, 0), parent=None, paint=None):
    return Part(name, origin, size, ('fur', color), parent, pivot, rot, None, paint)

def pontas(f, x, y, W, H, c):
    if f in ('top', 'bottom') and (x < 2 or x >= W - 2) and y % 3: return mul(CINZA, .95)

def olho(f, x, y, W, H, c):
    if f in ('left', 'right') and y in (1, 2) and x in (1, 2): return (34, 24, 26)

def pomba():
    return [P('body', (-2, -2, -3), (4, 4, 6), BRANCO, (0, 20, 0), (-.15, 0, 0)),
            P('head', (-1.5, -3, -2), (3, 3, 3), BRANCO, (0, 18.5, -2.4), paint=olho),
            P('beak', (-.5, -1.6, -3.4), (1, 1, 1.6), BICO, parent='head'),
            P('wing_r', (-.6, 0, -2.4), (.8, 3.2, 5.4), CINZA, (-2.2, 18.4, 0)),
            P('wing_l', (-.2, 0, -2.4), (.8, 3.2, 5.4), CINZA, (2.2, 18.4, 0)),
            P('tail', (-1.5, -.5, 0), (3, 1, 4), BRANCO, (0, 20, 2.6), (.25, 0, 0), paint=pontas),
            P('leg_r', (-.4, 0, -.4), (.8, 2.4, .8), PE, (-1, 21.6, 0)),
            P('leg_l', (-.4, 0, -.4), (.8, 2.4, .8), PE, (1, 21.6, 0))]

if __name__ == '__main__':
    os.makedirs(PREVIEW, exist_ok=True)
    partes = pomba()
    pack(partes, 64, 64)
    img = emit('dove', partes, f'{TEX}/flerin_dove.png', 64, 64)
    draw(quads_of(partes, img, yaw=0.8, pitch=0.3), size=(360, 300)).save(f'{PREVIEW}/pomba.png')
    with open('../../src/main/java/io/github/lukvi/verdenworld/client/DoveGeometry.java', 'w') as f:
        f.write('package io.github.lukvi.verdenworld.client;\n\nimport net.minecraft.client.model.*;\n\n'
                '/** Gerado por tools/arte/flerin_aves.py. Não edite à mão. */\n'
                f'final class DoveGeometry {{\n{java_method("dove", partes, 64, 64)}}}\n')
