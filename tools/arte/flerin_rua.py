"""Encantador de cobras de Flerin (roupas largas e coloridas, flauta, cobra coral). Rode: python3 tools/arte/flerin_rua.py"""
import math
from criaturas import *

# Parte da mesma base dos moradores (rosto, trama do tecido, mãos, botas, cinto) e só acrescenta o que é dele.
CORES = [(146, 46, 62), (206, 146, 52), (46, 118, 112), (106, 64, 126)]
CORAL = [(182, 34, 30), (32, 26, 28), (228, 200, 100), (32, 26, 28)]

def P(name, origin, size, kind, color, pivot=(0, 0, 0), rot=(0, 0, 0), parent=None, paint=None):
    return Part(name, origin, size, (kind, color), parent, pivot, rot, None, paint)

def barra(cor):
    """Bainha bordada, como nas saias dos moradores."""
    def f(face, x, y, W, H, c):
        if face not in ('top', 'bottom') and y >= H - 3: return mul(cor, 1.15 if (x + y) % 2 else .85)
    return f

def encantador():
    L = look((180, 124, 90), (44, 30, 24), (92, 60, 36), CORES[2], CORES[1], CORES[3],
             ['hair_sides', 'beard', 'collar', 'satchel'])
    fora = hidden_for(L)
    partes = [p for p in dress('encantador', L) if p.name not in fora and p.parent not in fora]
    pose = {'head': ((0, 7, 0), (.1, 0, 0)), 'body': ((0, 7, 0), (0, 0, 0)),
            'right_arm': ((-5, 9, 0), (-1.05, -.35, 0)), 'left_arm': ((5, 9, 0), (-1.05, .35, 0)),
            'right_leg': ((-2, 20, 0), (-1.5, .55, 0)), 'left_leg': ((2, 20, 0), (-1.5, -.55, 0))}
    for p in partes:
        if p.name in pose: p.pivot, p.rot = pose[p.name]
    partes += [
        P('turban', (-4.6, -10.6, -4.6), (9.2, 3.2, 9.2), 'cloth', CORES[0], parent='head', paint=barra(CORES[1])),
        P('turban_knot', (-2, -12.4, -2), (4, 2, 4), 'cloth', CORES[1], parent='head'),
        P('flute', (-.5, -.5, -9), (1, 1, 9), 'wood', (186, 146, 90), (0, -2, -4), (.45, 0, 0), 'head'),
        P('sash', (-4.4, 8.4, -2.6), (8.8, 2.6, 5.2), 'cloth', CORES[0], parent='body', paint=barra(CORES[1])),
        P('cloak', (-5, -.4, 1.6), (10, 13, 1.4), 'cloth', CORES[3], parent='body', paint=barra(CORES[1])),
        P('lap', (-6, 0, -5), (12, 4, 8), 'cloth', CORES[0], (0, 19, 0), paint=barra(CORES[1])),
        P('rug', (-11, 0, -19), (22, 1, 27), 'cloth', (122, 36, 38), (0, 23.1, 0),
          paint=lambda f, x, y, W, H, c: (206, 156, 66) if 2 <= min(x, y, W - 1 - x, H - 1 - y) <= 4
          else ((214, 186, 130) if f == 'top' and (x + y) % 12 == 0 and (x - y) % 12 == 0 else None)),
        P('cushion', (-4, 0, -3), (8, 2, 6), 'cloth', CORES[2], (0, 21.4, 1), paint=barra(CORES[1])),
        P('basket', (-4, 0, -4), (8, 5, 8), 'wood', (160, 112, 60), (0, 18.2, -12),
          paint=lambda f, x, y, W, H, c: mul(c, .7) if (x // 2 + y // 2) % 2 else None),
        P('rim', (-4.5, -1, -4.5), (9, 1.4, 9), 'leather', (110, 72, 38), (0, 18.4, -12)),
        P('jar', (-2.5, 0, -2.5), (5, 7, 5), 'stone', (176, 100, 62), (-9, 16.2, -3), paint=barra(CORES[2])),
        P('jar_neck', (-1.5, -2, -1.5), (3, 2, 3), 'stone', (150, 82, 50), (-9, 16.2, -3)),
        P('bowl', (-2.5, 0, -2.5), (5, 1.6, 5), 'wood', (104, 66, 34), (8, 21.6, -14)),
        P('coins', (-1.5, -.8, -1.5), (3, 1, 3), 'metal', (222, 184, 70), (8, 21.8, -14)),
        P('lantern', (-2, 0, -2), (4, 5, 4), 'metal', (232, 172, 66), (9, -9, -12)),
        P('string', (-.3, -3, -.3), (.6, 3, .6), 'leather', (60, 40, 24), (9, -9, -12)),
        P('awning', (-13, 0, -17), (26, 1.2, 28), 'cloth', (226, 212, 180), (0, -13.6, 0), (.06, 0, 0),
          paint=lambda f, x, y, W, H, c: mul(CORES[0], .95 + .1 * (y % 2)) if (x // 6) % 2 else None),
        P('fringe', (-13, 0, -.5), (26, 3, 1), 'cloth', CORES[1], (0, -13.4, -16.8),
          paint=lambda f, x, y, W, H, c: (0, 0, 0, 0) if y > H // 2 and (x // 3) % 2 else None)]
    for i, (x, z, alto) in enumerate([(-12, -16, 37), (12, -16, 37), (-12, 9, 36), (12, 9, 36)]):
        partes.append(P(f'pole{i}', (-.8, 0, -.8), (1.6, alto, 1.6), 'wood', (112, 72, 40), (x, 24 - alto, z)))
    for i in range(10):
        lado = math.sin(i * .7) * 1.8
        partes.append(P(f'seg{i}', (-1.2, -1.6, -1.2), (2.4, 1.9, 2.4), 'leather', CORAL[i % 4], (lado, 18.6 - i * 1.4, -12)))
    partes += [P('snake_head', (-2, -2.2, -3), (4, 2.4, 4), 'leather', CORAL[1], (0, 4.8, -12),
                 paint=lambda f, x, y, W, H, c: (240, 214, 90) if f in ('left', 'right') and y < 2 and x < 3 else None),
               P('tongue', (-.3, -1, -5), (.6, .4, 2), 'cloth', (214, 60, 70), (0, 4.8, -12))]
    return partes

if __name__ == '__main__':
    os.makedirs(PREVIEW, exist_ok=True)
    partes = encantador()
    for p in partes: p.uv = None
    pack(partes, 256, 256)
    img = emit('snake_charmer', partes, f'{TEX}/snake_charmer.png', 256, 256)
    draw(quads_of(partes, img, yaw=0.6, pitch=0.25), size=(620, 620)).save(f'{PREVIEW}/encantador.png')
    with open('../../src/main/java/io/github/lukvi/verdenworld/client/SnakeCharmerGeometry.java', 'w') as f:
        f.write('package io.github.lukvi.verdenworld.client;\n\nimport net.minecraft.client.model.*;\n\n'
                '/** Gerado por tools/arte/flerin_rua.py. Não edite à mão. */\n'
                f'final class SnakeCharmerGeometry {{\n{java_method("charmer", partes, 256, 256)}}}\n')
