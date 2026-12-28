"""Encantador de cobras de Flerin (roupas largas e coloridas, flauta, cobra coral). Rode: python3 tools/arte/flerin_rua.py"""
from criaturas import *

SKIN, HAIR = (176, 120, 86), (40, 28, 24)
CORES = [(150, 44, 60), (214, 150, 44), (44, 128, 120), (112, 62, 132)]
CORAL = [(186, 32, 30), (30, 24, 26), (232, 206, 96), (30, 24, 26)]

def cor(c): return lambda f, x, y, W, H, b: mul(c, (.9, 1.0, 1.08, .96)[(x + y // 2) % 4])
def listras(f, x, y, W, H, b): return mul(CORES[(y // 3) % 4], 1.1 if x % 3 == 0 else .95)
def rosto(f, x, y, W, H, b):
    if f == 'top' or (f != 'front' and f != 'bottom' and y < 7) or (f == 'front' and y < 3): return mul(HAIR, 1.1 if x % 3 else .9)
    if f == 'front':
        if y == 7 and (3 <= x <= 5 or 10 <= x <= 12): return HAIR
        if y == 9 and x in (4, 5, 10, 11): return (40, 24, 20)
        if y >= 12 and not (y == 13 and 6 <= x <= 9): return mul(HAIR, .95)
    return SKIN

def P(name, origin, size, paint, pivot=(0, 0, 0), rot=(0, 0, 0), parent=None):
    return Part(name, origin, size, ('cloth', (90, 80, 70)), parent, pivot, rot, None, paint)

def encantador():
    partes = [
        P('head', (-4, -8, -4), (8, 8, 8), rosto, (0, 9, 0)),
        P('flute', (-.5, -.5, -9), (1, 1, 9), cor((190, 150, 92)), (0, -1.6, -3.6), (.45, 0, 0), 'head'),
        P('body', (-4, 0, -2), (8, 12, 4), listras, (0, 9, 0)),
        P('right_arm', (-3, -2, -2), (4, 11, 4), listras, (-5, 11, 0), (-1.05, -.35, 0)),
        P('left_arm', (-1, -2, -2), (4, 11, 4), listras, (5, 11, 0), (-1.05, .35, 0)),
        P('right_leg', (-2, 0, -2), (4, 11, 4), cor(CORES[3]), (-2, 21.6, 0), (-1.5, .5, 0)),
        P('left_leg', (-2, 0, -2), (4, 11, 4), cor(CORES[3]), (2, 21.6, 0), (-1.5, -.5, 0)),
        P('lap', (-5.5, 0, -5), (11, 3, 8), cor(CORES[0]), (0, 20.6, 0)),
        P('rug', (-10, 0, -18), (20, 1, 24), lambda f, x, y, W, H, b: (214, 160, 70) if x < 3 or y < 3 or x > W - 4 or y > H - 4 else (122, 34, 36), (0, 23.2, 0)),
        P('basket', (-3.5, 0, -3.5), (7, 5, 7), lambda f, x, y, W, H, b: (148, 104, 56) if (x // 2 + y // 2) % 2 else (110, 74, 40), (0, 18.4, -12))]
    for i in range(9):
        partes.append(P(f'seg{i}', (-1, -1.6, -1), (2, 1.8, 2), cor(CORAL[i % 4]), (0, 19 - i * 1.5, -12)))
    partes.append(P('snake_head', (-1.5, -2, -2.5), (3, 2, 3.5), cor(CORAL[1]), (0, 5.6, -12)))
    return partes

if __name__ == '__main__':
    os.makedirs(PREVIEW, exist_ok=True)
    partes = encantador()
    pack(partes, 128, 128)
    img = emit('snake_charmer', partes, f'{TEX}/snake_charmer.png', 128, 128)
    draw(quads_of(partes, img, yaw=0.7, pitch=0.35), size=(480, 440)).save(f'{PREVIEW}/encantador.png')
    with open('../../src/main/java/io/github/lukvi/verdenworld/client/SnakeCharmerGeometry.java', 'w') as f:
        f.write('package io.github.lukvi.verdenworld.client;\n\nimport net.minecraft.client.model.*;\n\n'
                '/** Gerado por tools/arte/flerin_rua.py. Não edite à mão. */\n'
                f'final class SnakeCharmerGeometry {{\n{java_method("charmer", partes, 128, 128)}}}\n')
