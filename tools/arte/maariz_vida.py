"""Vida no litoral de Maariz: pescador, redes, defumadouro, criança e caranguejo. Rode: python3 tools/arte/maariz_vida.py"""
from criaturas import *
from flerin_rua import P, barra

MADEIRA, CORDA, PEDRA, ESCURO = (120, 92, 62), (168, 146, 104), (120, 116, 112), (44, 58, 70)
PEIXE = (150, 170, 184)

def rede(f, x, y, W, H, c):
    if f in ('front', 'back') and (x + y) % 4 and (x - y) % 4: return (0, 0, 0, 0)

def peixe(nome, x, y, z, pai=None):
    return P(nome, (-1, 0, -.5), (2, 6, 1), 'leather', PEIXE, (x, y, z), parent=pai,
             paint=lambda f, a, b, W, H, c: (30, 30, 36) if b == 1 and a == W // 2 else ((110, 128, 146) if b >= H - 2 and a % 2 else None))

def varal_de_redes():
    partes = [P(f'post_{n}', (-1, -30, -1), (2, 30, 2), 'wood', MADEIRA, (x, 24, 0)) for n, x in (('a', -18), ('b', 18))]
    partes += [P('beam', (-19, -1, -.8), (38, 1.4, 1.6), 'wood', MADEIRA, (0, -5, 0)),
               P('net_r', (-8, 0, -.3), (16, 20, .5), 'leather', CORDA, (-8.5, -4.6, -.6), paint=rede),
               P('net_l', (-8, 0, -.3), (16, 17, .5), 'leather', CORDA, (8.5, -4.6, .6), paint=rede)]
    partes += [peixe(f'fish{i}', -12 + i * 8, -3.8, -2) for i in range(4)]
    partes += [P(f'float{i}', (-1.2, -1.2, -1.2), (2.4, 2.4, 2.4), 'cloth', (178, 60, 44), (-15 + i * 6, 23, 4)) for i in range(3)]
    return partes

def defumadouro():
    return [P('base', (-8, -7, -7), (16, 7, 14), 'stone', PEDRA, (0, 24, 0)),
            P('mouth', (-3, -5, -.4), (6, 5, .8), 'skin', (240, 130, 40), (0, 24, -7)),
            P('wall_r', (-1, -18, -6), (2, 18, 12), 'wood', MADEIRA, (-7, 17, 0)),
            P('wall_l', (-1, -18, -6), (2, 18, 12), 'wood', MADEIRA, (7, 17, 0)),
            P('back', (-6, -18, -1), (12, 18, 2), 'wood', (96, 72, 50), (0, 17, 5)),
            P('roof', (-10, -2.4, -8), (20, 2.4, 16), 'wood', (70, 56, 46), (0, -1, 0)),
            P('chimney', (-2, -5, -2), (4, 5, 4), 'stone', PEDRA, (0, -3.4, 2)),
            P('rod', (-6, -.4, -.4), (12, .8, .8), 'wood', (84, 60, 40), (0, 2, -2))] + [
            peixe(f'fish{i}', -4 + i * 4, 2.4, -2) for i in range(3)]

def pessoa(nome, L):
    fora = hidden_for(L)
    return [p for p in dress(nome, L) if p.name not in fora and p.parent not in fora]

def pescador():
    L = look((168, 112, 78), (40, 30, 26), (60, 44, 34), ESCURO, (190, 178, 150), (58, 52, 46),
             ['hair_sides', 'beard', 'collar', 'satchel'])
    partes = pessoa('pescador', L)
    for p in partes:
        if p.name in ('right_leg', 'left_leg'): p.rot = (-1.5, .25 if p.name == 'right_leg' else -.25, 0)
    return partes + [
        P('cap', (-4.6, -9.6, -4.6), (9.2, 3, 9.2), 'cloth', (112, 40, 44), parent='head'),
        P('crate', (-5, 0, -5), (10, 11, 10), 'wood', MADEIRA, (0, 13, 2)),
        P('net', (-9, 0, -7), (18, .6, 10), 'leather', CORDA, (0, 13, -4), (.25, 0, 0),
          paint=lambda f, x, y, W, H, c: (0, 0, 0, 0) if (x + y) % 4 and (x - y) % 4 else None),
        P('needle', (-.4, 10, -3), (.8, .8, 4), 'wood', (220, 196, 140), parent='right_arm')]

def crianca():
    L = look((176, 118, 82), (66, 44, 28), (70, 48, 34), (44, 96, 116), (214, 196, 160), (96, 76, 52), ['hair_sides'])
    partes = pessoa('crianca', L)
    for p in partes:
        k = .8 if p.name == 'head' or p.parent == 'head' else .62
        p.origin = tuple(v * k for v in p.origin); p.size = tuple(v * k for v in p.size)
        x, y, z = p.pivot
        p.pivot = (x * .62, y * k if p.parent else 24 - (24 - y) * .62, z * .62)
    return partes

def caranguejo():
    cor = (192, 72, 44)
    partes = [P('body', (-4, -2, -3), (8, 3, 6), 'leather', cor, (0, 21.6, 0)),
              P('eye_r', (-.5, -2, -.5), (1, 2, 1), 'leather', (30, 22, 20), (-1.6, 19.6, -2.6)),
              P('eye_l', (-.5, -2, -.5), (1, 2, 1), 'leather', (30, 22, 20), (1.6, 19.6, -2.6))]
    for s, x in (('r', -1), ('l', 1)):
        partes.append(P(f'claw_{s}', (-1.6, -1.4, -3.4), (3.2, 2.4, 3.4), 'leather', (214, 96, 52), (x * 4.4, 21, -2.6), (0, -x * .4, 0)))
        for i in range(3):
            partes.append(P(f'leg_{s}{i}', (-3.4 if x < 0 else 0, -.4, -.4), (3.4, .8, .8), 'leather', cor,
                            (x * 4, 21.8, -1.4 + i * 1.8), (0, 0, x * .5)))
    return partes

if __name__ == '__main__':
    os.makedirs(PREVIEW, exist_ok=True)
    metodos, folha = '', Image.new('RGBA', (2000, 500))
    lista = [('rack', 'maariz_nets', varal_de_redes(), 256), ('smokehouse', 'maariz_smokehouse', defumadouro(), 128),
             ('fisher', 'maariz_fisher', pescador(), 256), ('child', 'maariz_child', crianca(), 128), ('crab', 'maariz_crab', caranguejo(), 64)]
    for i, (metodo, arq, partes, tam) in enumerate(lista):
        for p in partes: p.uv = None
        pack(partes, tam, tam)
        img = emit(arq, partes, f'{TEX}/{arq}.png', tam, tam)
        metodos += java_method(metodo, partes, tam, tam)
        folha.paste(draw(quads_of(partes, img, yaw=0.45, pitch=0.25), size=(400, 500)), (i * 400, 0))
    folha.save(f'{PREVIEW}/maariz.png')
    with open('../../src/main/java/io/github/lukvi/verdenworld/client/MaarizGeometry.java', 'w') as f:
        f.write('package io.github.lukvi.verdenworld.client;\n\nimport net.minecraft.client.model.*;\n\n'
                '/** Gerado por tools/arte/maariz_vida.py. Não edite à mão. */\n'
                f'final class MaarizGeometry {{\n{metodos}}}\n')
