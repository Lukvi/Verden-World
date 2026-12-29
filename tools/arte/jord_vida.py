"""Vida noturna de Jord: gárgula, lampião a óleo, banca da noite, Patrulha Real e rato. Rode: python3 tools/arte/jord_vida.py
Do livro: gárgulas nas esquinas, lanternas a óleo, ratos nos becos, patrulha de armadura brilhante. As cores são escolha."""
import math
from criaturas import *
from flerin_rua import P, barra

PEDRA, FERRO, ACO = (92, 94, 104), (44, 44, 52), (188, 196, 210)
AZUL, OURO, MADEIRA = (34, 52, 92), (214, 172, 76), (74, 52, 38)

def gargula():
    partes = [P('plinth', (-5, -8, -5), (10, 8, 10), 'stone', (70, 72, 80), (0, 24, 0)),
              P('ledge', (-6, -2, -6), (12, 2, 12), 'stone', PEDRA, (0, 16, 0)),
              P('body', (-3.5, -7, -2.5), (7, 8, 7), 'stone', PEDRA, (0, 13, 1), (.35, 0, 0)),
              P('head', (-3, -5, -4), (6, 5, 6), 'stone', (104, 106, 116), (0, 6.6, -2)),
              P('snout', (-2, -2.4, -6), (4, 2.4, 2.4), 'stone', PEDRA, parent='head')]
    for s, x in (('r', -1), ('l', 1)):
        partes += [P(f'horn_{s}', (-.7, -4, -.7), (1.4, 4, 1.4), 'stone', (130, 130, 138), (x * 2.2, -4.6, -.5), (-.4, 0, x * .5), 'head'),
                   P(f'eye_{s}', (-.7, -.6, -.2), (1.4, 1.2, .4), 'skin', (255, 196, 60), (x * 1.5, -3.2, -4.1), parent='head'),
                   P(f'wing_{s}', (-.4 if x < 0 else -.4, -10, 0), (.8, 11, 7), 'stone', (78, 80, 90), (x * 3.6, 10, 2), (-.3, x * .5, x * .35)),
                   P(f'paw_{s}', (-1.3, 0, -3), (2.6, 6, 3), 'stone', PEDRA, (x * 2.8, 10, -2.4))]
    return partes

def lampiao():
    return [P('post', (-1, -34, -1), (2, 34, 2), 'metal', FERRO, (0, 24, 0)),
            P('foot', (-2.5, -4, -2.5), (5, 4, 5), 'stone', PEDRA, (0, 24, 0)),
            P('arm', (-.6, -.6, -8), (1.2, 1.2, 8), 'metal', FERRO, (0, -8, 0)),
            P('lamp', (-.3, 0, -.3), (.6, 2, .6), 'metal', FERRO, (0, -7.6, -7)),
            P('cap', (-3, 2, -3), (6, 1.4, 6), 'metal', FERRO, parent='lamp'),
            P('glass', (-2.2, 3.4, -2.2), (4.4, 5.4, 4.4), 'skin', (255, 190, 86), parent='lamp'),
            P('base', (-2.6, 8.8, -2.6), (5.2, 1.2, 5.2), 'metal', FERRO, parent='lamp')]

def banca():
    L = look((206, 160, 130), (50, 40, 44), (60, 66, 90), (84, 62, 92), (150, 140, 128), (50, 44, 48),
             ['hair_sides', 'collar', 'hood'], cape=(60, 46, 70))
    fora = hidden_for(L)
    vend = [p for p in dress('vendedor', L) if p.name not in fora and p.parent not in fora]
    for p in vend:
        if p.parent is None: p.pivot = (p.pivot[0], p.pivot[1], p.pivot[2] + 8)
    partes = vend + [
        P('counter', (-15, 0, -3), (30, 11, 6), 'wood', MADEIRA, (0, 13, -3),
          paint=lambda f, x, y, W, H, c: mul(c, .65) if x % 8 == 0 else None),
        P('pole_l', (-.8, 0, -.8), (1.6, 36, 1.6), 'metal', FERRO, (-16, -12, -6)),
        P('pole_r', (-.8, 0, -.8), (1.6, 36, 1.6), 'metal', FERRO, (16, -12, -6)),
        P('roof', (-18, -1, -9), (36, 1.4, 22), 'cloth', AZUL, (0, -12, 0), (.1, 0, 0),
          paint=lambda f, x, y, W, H, c: mul(c, .7) if (x // 6) % 2 else None),
        P('trim', (-18, 0, -.4), (36, 3, .8), 'cloth', OURO, (0, -12.4, -9))]
    for i, (x, cor) in enumerate([(-11, (60, 150, 130)), (-5, (170, 60, 90)), (1, (214, 172, 76)), (7, (90, 110, 190))]):
        partes.append(P(f'good{i}', (0, -4 - i % 2, -2), (3.6, 4 + i % 2, 3.6), 'metal', cor, (x, 13, -3)))
    partes += [P('glow', (-2, 0, -2), (4, 5, 4), 'skin', (255, 196, 96), (13, -10, -7)),
               P('tarp', (-16, 0, -4.5), (32, 5, 9), 'cloth', (86, 86, 92), (0, 9, -3),
                 paint=lambda f, x, y, W, H, c: (180, 150, 100) if x % 14 in (6, 7) else None)]
    return partes

def patrulha():
    L = look((198, 150, 120), (44, 34, 30), (60, 70, 90), AZUL, AZUL, (36, 36, 44),
             ['hair_sides', 'helmet', 'cape', 'beard'], cape=(26, 34, 66))
    fora = hidden_for(L)
    return [p for p in dress('patrulha', L) if p.name not in fora and p.parent not in fora] + [
        P('breast', (-4.4, -.2, -2.7), (8.8, 9, 5.4), 'metal', ACO, parent='body',
          paint=lambda f, x, y, W, H, c: OURO if f == 'front' and (abs(x - W / 2) + abs(y - H * .4) < 3 or y >= H - 2) else None),
        P('pauldron_r', (-3.8, -3, -2.8), (5.2, 3.6, 5.6), 'metal', ACO, parent='right_arm'),
        P('pauldron_l', (-1.4, -3, -2.8), (5.2, 3.6, 5.6), 'metal', ACO, parent='left_arm'),
        P('crest', (-.6, -12.4, -3), (1.2, 3, 7), 'cloth', OURO, parent='head'),
        P('shaft', (-.6, -10, -1.8), (1.2, 27, 1.2), 'wood', MADEIRA, parent='right_arm'),
        P('blade', (-.5, -16, -3.4), (1, 6, 3), 'metal', ACO, parent='right_arm'),
        P('handle', (.4, 9, -1), (1.2, 2.4, 1.2), 'metal', FERRO, parent='left_arm'),
        P('lantern', (-.8, 11.4, -2), (3.6, 4, 3.6), 'skin', (255, 196, 90), parent='left_arm'),
        P('lantern_top', (-1.1, 10.8, -2.3), (4.2, .8, 4.2), 'metal', FERRO, parent='left_arm')]

def rato():
    partes = [P('body', (-2, -2.6, -3), (4, 3, 6), 'fur', (84, 74, 70), (0, 23, 0)),
              P('head', (-1.4, -2, -3), (2.8, 2.4, 3), 'fur', (98, 86, 80), (0, 22.4, -3),
                paint=lambda f, x, y, W, H, c: (20, 14, 14) if f in ('left', 'right') and y == 1 and x in (2, 3) else None),
              P('ear_r', (-.8, -1.4, -.2), (1.6, 1.6, .4), 'skin', (196, 140, 130), (-1.2, -1.8, -.6), parent='head'),
              P('ear_l', (-.8, -1.4, -.2), (1.6, 1.6, .4), 'skin', (196, 140, 130), (1.2, -1.8, -.6), parent='head'),
              P('tail', (-.3, -.3, 0), (.6, .6, 7), 'skin', (190, 138, 128), (0, 23, 3))]
    for n, x, z in (('leg_fr', -1.4, -2), ('leg_fl', 1.4, -2), ('leg_br', -1.4, 2), ('leg_bl', 1.4, 2)):
        partes.append(P(n, (-.5, 0, -.5), (1, 1.2, 1), 'skin', (190, 138, 128), (x, 22.8, z)))
    return partes

if __name__ == '__main__':
    os.makedirs(PREVIEW, exist_ok=True)
    metodos, folha = '', Image.new('RGBA', (2000, 500))
    lista = [('gargoyle', 'jord_gargoyle', gargula(), 128), ('lamp', 'jord_lamp', lampiao(), 128),
             ('stall', 'jord_stall', banca(), 256), ('patrol', 'jord_patrol', patrulha(), 256), ('rat', 'jord_rat', rato(), 64)]
    for i, (metodo, arq, partes, tam) in enumerate(lista):
        for p in partes: p.uv = None
        pack(partes, tam, tam)
        img = emit(arq, partes, f'{TEX}/{arq}.png', tam, tam)
        metodos += java_method(metodo, partes, tam, tam)
        folha.paste(draw(quads_of(partes, img, yaw=0.5, pitch=0.25, hidden={'tarp'}), size=(400, 500)), (i * 400, 0))
    folha.save(f'{PREVIEW}/jord.png')
    with open('../../src/main/java/io/github/lukvi/verdenworld/client/JordGeometry.java', 'w') as f:
        f.write('package io.github.lukvi.verdenworld.client;\n\nimport net.minecraft.client.model.*;\n\n'
                '/** Gerado por tools/arte/jord_vida.py. Não edite à mão. */\n'
                f'final class JordGeometry {{\n{metodos}}}\n')
