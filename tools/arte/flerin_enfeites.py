"""Poste de lanternas e varal de tecidos de Flerin. Rode: python3 tools/arte/flerin_enfeites.py"""
from criaturas import *
from flerin_rua import P, barra, CORES

MADEIRA, FERRO = (112, 72, 40), (70, 66, 70)

def poste(acesa):
    vidro = (255, 208, 104) if acesa else (150, 118, 80)
    partes = [P('post', (-1, -30, -1), (2, 30, 2), 'wood', MADEIRA, (0, 24, 0)),
              P('foot', (-2.5, -3, -2.5), (5, 3, 5), 'stone', (150, 130, 100), (0, 24, 0)),
              P('arm', (-9, -1, -.8), (18, 1.6, 1.6), 'wood', MADEIRA, (0, -5, 0)),
              P('cap', (-1.8, -2, -1.8), (3.6, 2, 3.6), 'metal', FERRO, (0, -6, 0))]
    for lado, x in (('r', -7.5), ('l', 7.5)):
        partes += [P(f'lamp_{lado}', (-.3, 0, -.3), (.6, 3, .6), 'metal', FERRO, (x, -4.4, 0)),
                   P(f'top_{lado}', (-2.6, 3, -2.6), (5.2, 1.2, 5.2), 'metal', FERRO, parent=f'lamp_{lado}'),
                   P(f'glass_{lado}', (-2, 4.2, -2), (4, 5, 4), 'skin', vidro, parent=f'lamp_{lado}'),
                   P(f'base_{lado}', (-2.6, 9.2, -2.6), (5.2, 1.2, 5.2), 'metal', FERRO, parent=f'lamp_{lado}')]
    return partes

def varal():
    partes = [P(f'post_{n}', (-1, -30, -1), (2, 30, 2), 'wood', MADEIRA, (x, 24, 0)) for n, x in (('a', -22), ('b', 22))]
    partes.append(P('rope', (-22, 0, -.3), (44, .6, .6), 'leather', (90, 66, 40), (0, -4, 0)))
    for i, (cor, alto) in enumerate([(CORES[0], 17), (CORES[1], 13), (CORES[2], 20), ((222, 208, 176), 14), (CORES[3], 18)]):
        partes.append(P(f'cloth{i}', (-3.4, 0, -.4), (6.8, alto, .8), 'cloth', cor, (-16 + i * 8, -3.6, 0), paint=barra(CORES[1] if i != 1 else CORES[0])))
    return partes

if __name__ == '__main__':
    os.makedirs(PREVIEW, exist_ok=True)
    metodos, folha = '', Image.new('RGBA', (1000, 500))
    lista = (('post', 'lantern_post', poste(False)), (None, 'lantern_post_lit', poste(True)), ('line', 'cloth_line', varal()))
    for metodo, arq, partes in lista:
        for p in partes: p.uv = None
        pack(partes, 256, 256)
        img = emit(arq, partes, f'{TEX}/{arq}.png', 256, 256)
        if metodo: metodos += java_method(metodo, partes, 256, 256)
        if arq != 'lantern_post':
            folha.paste(draw(quads_of(partes, img, yaw=0.45, pitch=0.2), size=(500, 500)), (500 if metodo else 0, 0))
    folha.save(f'{PREVIEW}/enfeites.png')
    with open('../../src/main/java/io/github/lukvi/verdenworld/client/DecorGeometry.java', 'w') as f:
        f.write('package io.github.lukvi.verdenworld.client;\n\nimport net.minecraft.client.model.*;\n\n'
                '/** Gerado por tools/arte/flerin_enfeites.py. Não edite à mão. */\n'
                f'final class DecorGeometry {{\n{metodos}}}\n')
