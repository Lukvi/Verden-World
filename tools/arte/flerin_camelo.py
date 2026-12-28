"""Camelo de caravana de Flerin, carregado de fardos e jarros. Rode: python3 tools/arte/flerin_camelo.py"""
from criaturas import *

PELO, ESCURO, PANO, OURO = (198, 154, 100), (120, 86, 54), (146, 46, 62), (214, 164, 62)
AZUL, COURO, BARRO = (46, 118, 112), (112, 74, 40), (176, 100, 62)

def P(name, origin, size, kind, color, pivot=(0, 0, 0), rot=(0, 0, 0), parent=None, paint=None):
    return Part(name, origin, size, (kind, color), parent, pivot, rot, None, paint)

def tapete(f, x, y, W, H, c):
    if f == 'top':
        if min(x, W - 1 - x, y, H - 1 - y) in (2, 3): return OURO
        if abs(x % 10 - 5) + abs(y % 10 - 5) == 3: return AZUL
    elif y >= H - 3: return OURO if x % 4 < 2 else (0, 0, 0, 0)
    elif y in (2, 3): return AZUL

def cinta(f, x, y, W, H, c):
    if x % 8 in (3, 4): return mul(COURO, .9)

def focinho(f, x, y, W, H, c):
    if f == 'front' and y in (2, 3) and x in (1, 2, W - 3, W - 2): return ESCURO
    if f == 'front' and y == H - 3: return ESCURO

def olho(f, x, y, W, H, c):
    if f in ('left', 'right') and 3 <= y <= 4 and 3 <= x <= 5: return (30, 20, 16) if x > 3 else (240, 232, 220)

def camelo():
    partes = [P('body', (-5, 0, -10), (10, 9, 20), 'fur', PELO, (0, 2, 0)),
              P('hump', (-3.5, -5, -5), (7, 5, 10), 'fur', PELO, parent='body'),
              P('neck', (-2.5, -12, -3), (5, 14, 5), 'fur', PELO, (0, 7, -9), (.35, 0, 0)),
              P('head', (-3, -4, -7), (6, 5, 9), 'fur', PELO, (0, -12, -.5), (-.35, 0, 0), 'neck', olho),
              P('muzzle', (-2, -2, -10), (4, 3, 3), 'fur', (214, 180, 132), parent='head', paint=focinho),
              P('halter', (-3.3, -2.4, -5), (6.6, 1.2, 1.2), 'cloth', PANO, parent='head'),
              P('ear_r', (-.8, -2.4, -.5), (1.6, 2.6, 1), 'fur', ESCURO, (-2.4, -3.8, .5), (0, 0, -.35), 'head'),
              P('ear_l', (-.8, -2.4, -.5), (1.6, 2.6, 1), 'fur', ESCURO, (2.4, -3.8, .5), (0, 0, .35), 'head'),
              P('bell', (-1, 0, -1), (2, 2.4, 2), 'metal', OURO, (0, 1, -3.2), parent='neck'),
              P('tail', (-.8, 0, -.5), (1.6, 9, 1.4), 'fur', ESCURO, (0, 3, 10.2), (.25, 0, 0)),
              P('blanket', (-6, -.6, -7), (12, 6, 14), 'cloth', PANO, (0, 2, 0), paint=tapete),
              P('strap', (-5.4, 5, -4), (10.8, 4.6, 1.6), 'leather', COURO, parent='body', paint=cinta)]
    for lado, x in (('r', -8.6), ('l', 5.6)):
        partes += [P(f'bale_{lado}', (0, 0, -4), (3, 6, 8), 'cloth', AZUL if lado == 'r' else OURO, (x, 3.5, -1), paint=cinta),
                   P(f'jar_{lado}', (0, 0, -1.6), (3, 4.4, 3.2), 'stone', BARRO, (x, 5, 5.2))]
    partes.append(P('roll', (-5, -2, -2), (10, 2.6, 3), 'cloth', (206, 186, 140), (0, -2.6, 5.5), paint=cinta))
    for nome, x, z in (('leg_fr', -3.2, -7), ('leg_fl', 3.2, -7), ('leg_br', -3.2, 7), ('leg_bl', 3.2, 7)):
        partes.append(P(nome, (-1.6, 0, -1.6), (3.2, 14, 3.2), 'fur', mul(PELO, .9), (x, 10, z),
                        paint=lambda f, x, y, W, H, c: ESCURO if y >= H - 3 or (H // 2 <= y < H // 2 + 2) else None))
    return partes

if __name__ == '__main__':
    os.makedirs(PREVIEW, exist_ok=True)
    partes = camelo()
    pack(partes, 128, 128)
    img = emit('caravan_camel', partes, f'{TEX}/caravan_camel.png', 128, 128)
    draw(quads_of(partes, img, yaw=1.0, pitch=0.25), size=(640, 520)).save(f'{PREVIEW}/camelo.png')
    with open('../../src/main/java/io/github/lukvi/verdenworld/client/CamelGeometry.java', 'w') as f:
        f.write('package io.github.lukvi.verdenworld.client;\n\nimport net.minecraft.client.model.*;\n\n'
                '/** Gerado por tools/arte/flerin_camelo.py. Não edite à mão. */\n'
                f'final class CamelGeometry {{\n{java_method("camel", partes, 128, 128)}}}\n')
