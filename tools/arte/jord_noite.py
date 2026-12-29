"""Sino do anoitecer, músico de rua e gato preto de Jord. Rode: python3 tools/arte/jord_noite.py"""
from criaturas import *
from flerin_rua import P, barra

PEDRA, FERRO, BRONZE = (92, 94, 104), (44, 44, 52), (186, 134, 62)
MADEIRA, AZUL, VINHO = (74, 52, 38), (34, 52, 92), (112, 40, 56)

def sino():
    partes = [P(f'pillar_{n}', (-2, -34, -2), (4, 34, 4), 'stone', PEDRA, (x, 24, 0)) for n, x in (('r', -11), ('l', 11))]
    partes += [P('beam', (-14, -3, -2), (28, 3, 4), 'wood', MADEIRA, (0, -10, 0)),
               P('roof_r', (-16, 0, -5), (17, 1.6, 10), 'cloth', AZUL, (0, -20, 0), (0, 0, -.45)),
               P('roof_l', (-1, 0, -5), (17, 1.6, 10), 'cloth', AZUL, (0, -20, 0), (0, 0, .45)),
               P('bell', (-1, 0, -1), (2, 3, 2), 'metal', FERRO, (0, -10, 0)),
               P('dome', (-4, 3, -4), (8, 4, 8), 'metal', BRONZE, parent='bell'),
               P('skirt', (-5.5, 7, -5.5), (11, 5, 11), 'metal', BRONZE, parent='bell', paint=barra((214, 172, 76))),
               P('clapper', (-1, 12, -1), (2, 3, 2), 'metal', FERRO, parent='bell')]
    return partes

def musico():
    L = look((180, 130, 102), (60, 38, 30), (70, 90, 70), VINHO, (190, 172, 140), (52, 46, 50),
             ['hair_sides', 'beard', 'collar', 'hat_brim', 'hat_crown'], cap=None)
    fora = hidden_for(L)
    partes = [p for p in dress('musico', L) if p.name not in fora and p.parent not in fora]
    pose = {'right_leg': (-1.5, .2, 0), 'left_leg': (-1.5, -.2, 0)}
    for p in partes:
        if p.name in pose: p.rot = pose[p.name]
    return partes + [
        P('crate', (-6, 0, -5), (12, 11, 11), 'wood', (128, 90, 52), (0, 13, 2)),
        P('lute', (-4, -3, -2), (8, 7, 2), 'wood', (176, 116, 60), (-1, 8, -4.6), (0, 0, -.25),
          paint=lambda f, x, y, W, H, c: (50, 30, 20) if f == 'front' and (x - W / 2) ** 2 + (y - H / 2) ** 2 < 8 else None),
        P('lute_neck', (4, -1.4, -1.4), (9, 1.6, 1), 'wood', MADEIRA, parent='lute'),
        P('bowl', (-2.5, 0, -2.5), (5, 1.6, 5), 'wood', (104, 66, 34), (7, 22.4, -9)),
        P('coins', (-1.5, -.6, -1.5), (3, 1, 3), 'metal', (222, 184, 70), (7, 22.6, -9))]

def gato():
    preto = (34, 30, 38)
    olhos = lambda f, x, y, W, H, c: (150, 230, 90) if f == 'front' and y in (2, 3) and x in (1, 2, W - 3, W - 2) else None
    partes = [P('body', (-2.2, -2.5, -4), (4.4, 4.6, 8), 'fur', preto, (0, 18.5, 0)),
              P('head', (-2.4, -2.4, -3.4), (4.8, 4, 4), 'fur', preto, (0, 16.4, -3.6), paint=olhos),
              P('ear_r', (-.8, -1.8, -.4), (1.6, 1.8, .8), 'fur', preto, (-1.6, -2.3, -1.6), parent='head'),
              P('ear_l', (-.8, -1.8, -.4), (1.6, 1.8, .8), 'fur', preto, (1.6, -2.3, -1.6), parent='head'),
              P('tail', (-.6, -.6, 0), (1.2, 1.2, 6), 'fur', preto, (0, 17.4, 3.8), (.5, 0, 0)),
              P('tail_tip', (-.5, -.5, 0), (1, 1, 4), 'fur', (60, 54, 66), (0, 0, 5.8), (.5, 0, 0), 'tail')]
    for n, x, z in (('leg_fr', -1.3, -3), ('leg_fl', 1.3, -3), ('leg_br', -1.3, 3), ('leg_bl', 1.3, 3)):
        partes.append(P(n, (-.7, 0, -.7), (1.4, 4, 1.4), 'fur', preto, (x, 20, z)))
    return partes

if __name__ == '__main__':
    os.makedirs(PREVIEW, exist_ok=True)
    metodos, folha = '', Image.new('RGBA', (1500, 500))
    for i, (metodo, arq, partes, tam) in enumerate((('bell', 'jord_bell', sino(), 256),
            ('musician', 'jord_musician', musico(), 256), ('cat', 'jord_cat', gato(), 64))):
        for p in partes: p.uv = None
        pack(partes, tam, tam)
        img = emit(arq, partes, f'{TEX}/{arq}.png', tam, tam)
        metodos += java_method(metodo, partes, tam, tam)
        folha.paste(draw(quads_of(partes, img, yaw=0.5, pitch=0.22), size=(500, 500)), (i * 500, 0))
    folha.save(f'{PREVIEW}/jord_noite.png')
    with open('../../src/main/java/io/github/lukvi/verdenworld/client/JordNightGeometry.java', 'w') as f:
        f.write('package io.github.lukvi.verdenworld.client;\n\nimport net.minecraft.client.model.*;\n\n'
                '/** Gerado por tools/arte/jord_noite.py. Não edite à mão. */\n'
                f'final class JordNightGeometry {{\n{metodos}}}\n')
