"""Banca de comida com cozinheira e o lagarto das pedras de Flerin. Rode: python3 tools/arte/flerin_banca.py"""
from criaturas import *
from flerin_rua import P, barra, CORES

MADEIRA, FERRO = (118, 78, 42), (72, 68, 72)

def banca():
    L = look((182, 122, 88), (38, 26, 22), (70, 46, 30), (206, 186, 150), (222, 208, 176), (110, 70, 56),
             ['hair_sides', 'bun', 'collar'], female=True, apron=CORES[0])
    fora = hidden_for(L)
    cozinheira = [p for p in dress('cozinheira', L) if p.name not in fora and p.parent not in fora]
    for p in cozinheira:
        if p.parent is None: p.pivot = (p.pivot[0], p.pivot[1], p.pivot[2] + 8)
    partes = cozinheira + [
        P('ladle', (-.5, 8, -7), (1, 1, 8), 'wood', (150, 108, 62), parent='right_arm'),
        P('counter', (-16, 0, -3), (32, 11, 6), 'wood', MADEIRA, (0, 13, -3),
          paint=lambda f, x, y, W, H, c: mul(c, .7) if x % 9 == 0 else None),
        P('board', (-17, -1.4, -4), (34, 1.4, 8), 'wood', (160, 112, 64), (0, 13, -3)),
        P('pot', (-4, -6, -3.5), (8, 6, 7), 'metal', FERRO, (-6, 11.6, -3)),
        P('stew', (-3.2, -6.4, -2.8), (6.4, .6, 5.6), 'cloth', (176, 92, 34), (-6, 11.6, -3)),
        P('pole_l', (-.8, 0, -.8), (1.6, 36, 1.6), 'wood', MADEIRA, (-17, -12, -6)),
        P('pole_r', (-.8, 0, -.8), (1.6, 36, 1.6), 'wood', MADEIRA, (17, -12, -6)),
        P('pole_bl', (-.8, 0, -.8), (1.6, 36, 1.6), 'wood', MADEIRA, (-17, -12, 14)),
        P('pole_br', (-.8, 0, -.8), (1.6, 36, 1.6), 'wood', MADEIRA, (17, -12, 14)),
        P('roof', (-19, -1, -10), (38, 1.4, 27), 'cloth', (222, 208, 176), (0, -12, 0), (.08, 0, 0),
          paint=lambda f, x, y, W, H, c: mul(CORES[1], .96 + .08 * (y % 2)) if (x // 7) % 2 else None),
        P('flap', (-19, 0, -.4), (38, 4, .8), 'cloth', CORES[0], (0, -12.4, -10), paint=barra(CORES[1]))]
    for i, (x, cor) in enumerate([(2, (214, 96, 40)), (7, (112, 160, 60)), (12, (176, 46, 70))]):
        partes += [P(f'basket{i}', (-2.2, -2, -2.4), (4.4, 2, 4.8), 'wood', (128, 90, 48), (x, 11.6, -3)),
                   P(f'fruit{i}', (-1.6, -3.4, -1.8), (3.2, 1.6, 3.6), 'skin', cor, (x, 11.6, -3))]
    for i, x in enumerate((-13, -10, 9, 12)):
        partes.append(P(f'hang{i}', (-.9, 0, -.9), (1.8, 6 + i % 2 * 2, 1.8), 'leather',
                        (182, 40, 30) if i < 2 else (140, 72, 44), (x, -11, -7)))
    partes += [P(f'fly{i}', (-.4, -.4, -.4), (.8, .8, .8), 'cloth', (24, 22, 22), (7, 6, -4)) for i in range(3)]
    return partes

def lagarto():
    pintas = lambda f, x, y, W, H, c: (196, 150, 70) if f == 'top' and (x * 3 + y * 5) % 11 == 0 else None
    partes = [P('body', (-2, -2, -3.5), (4, 2.4, 7), 'leather', (150, 128, 74), (0, 22.6, 0), paint=pintas),
              P('head', (-1.6, -1.8, -3.6), (3.2, 2, 3.6), 'leather', (164, 140, 82), (0, 22.4, -3.4),
                paint=lambda f, x, y, W, H, c: (30, 22, 14) if f in ('left', 'right') and y == 1 and x in (2, 3) else None),
              P('tail', (-1, -1, 0), (2, 1.4, 5), 'leather', (140, 118, 68), (0, 22.6, 3.4), paint=pintas),
              P('tip', (-.5, -.5, 0), (1, .9, 5), 'leather', (128, 106, 60), (0, -.3, 4.8), parent='tail')]
    for nome, x, z in (('leg_fr', -2, -2.4), ('leg_fl', 2, -2.4), ('leg_br', -2, 2.4), ('leg_bl', 2, 2.4)):
        partes.append(P(nome, (-2.4 if x < 0 else 0, 0, -.6), (2.4, 1, 1.2), 'leather', (132, 110, 62), (x, 23, z)))
    return partes

if __name__ == '__main__':
    os.makedirs(PREVIEW, exist_ok=True)
    metodos, folha = '', Image.new('RGBA', (1000, 560))
    for i, (metodo, arq, partes, tam) in enumerate((('stall', 'food_stall', banca(), 256), ('lizard', 'flerin_lizard', lagarto(), 64))):
        for p in partes: p.uv = None
        pack(partes, tam, tam)
        img = emit(arq, partes, f'{TEX}/{arq}.png', tam, tam)
        folha.paste(draw(quads_of(partes, img, yaw=0.45, pitch=0.3), size=(640, 560) if i == 0 else (360, 560)), (i * 640, 0))
        metodos += java_method(metodo, partes, tam, tam)
    folha.save(f'{PREVIEW}/banca.png')
    with open('../../src/main/java/io/github/lukvi/verdenworld/client/StallGeometry.java', 'w') as f:
        f.write('package io.github.lukvi.verdenworld.client;\n\nimport net.minecraft.client.model.*;\n\n'
                '/** Gerado por tools/arte/flerin_banca.py. Não edite à mão. */\n'
                f'final class StallGeometry {{\n{metodos}}}\n')
