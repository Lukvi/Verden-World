"""Mercador e acampamento da caravana de Flerin. Rode: python3 tools/arte/flerin_caravana.py"""
from criaturas import *
from flerin_rua import P, barra, CORES

def mercador():
    """Mesma base dos moradores, com turbante, manto de viagem e cajado."""
    L = look((172, 116, 82), (50, 36, 28), (70, 46, 30), (150, 104, 60), (222, 202, 160), (92, 70, 52),
             ['hair_sides', 'beard', 'collar', 'satchel', 'skirt', 'cape'], cape=CORES[2], skirt=(150, 104, 60))
    fora = hidden_for(L)
    partes = [p for p in dress('mercador', L) if p.name not in fora and p.parent not in fora]
    return partes + [
        P('turban', (-4.6, -10.4, -4.6), (9.2, 3, 9.2), 'cloth', (222, 208, 176), parent='head', paint=barra(CORES[0])),
        P('tail_cloth', (-2, -8, 4), (4, 9, .8), 'cloth', (222, 208, 176), parent='head', paint=barra(CORES[0])),
        P('staff', (-.6, -8, -.6), (1.2, 22, 1.2), 'wood', (112, 72, 40), (-.6, 9, -2), parent='right_arm')]

def acampamento():
    pano = lambda cor: (lambda f, x, y, W, H, c: mul(cor, .96 + .08 * (y % 2)) if (x // 6) % 2 else None)
    partes = [
        P('rug', (-18, 0, -14), (36, 1, 28), 'cloth', CORES[0], (0, 23, 0),
          paint=lambda f, x, y, W, H, c: (206, 156, 66) if 2 <= min(x, y, W - 1 - x, H - 1 - y) <= 4 else None),
        P('roof_l', (-18, 0, -12), (19, 1.2, 24), 'cloth', (222, 208, 176), (0, -8, 2), (0, 0, -.55), paint=pano(CORES[2])),
        P('roof_r', (-1, 0, -12), (19, 1.2, 24), 'cloth', (222, 208, 176), (0, -8, 2), (0, 0, .55), paint=pano(CORES[2])),
        P('flag', (0, 0, -.3), (8, 5, .6), 'cloth', CORES[0], (.6, -16, -10), paint=barra(CORES[1])),
        P('pole_f', (-.8, 0, -.8), (1.6, 32, 1.6), 'wood', (112, 72, 40), (0, -16, -10)),
        P('pole_b', (-.8, 0, -.8), (1.6, 32, 1.6), 'wood', (112, 72, 40), (0, -16, 13))]
    for i, (x, z, w, h, d, kind, cor) in enumerate([
            (-14, 6, 8, 8, 8, 'wood', (150, 104, 56)), (-13, 8, 6, 5, 6, 'wood', (130, 88, 46)),
            (7, 8, 7, 7, 6, 'cloth', (196, 172, 120)), (11, 2, 6, 6, 6, 'cloth', (178, 150, 100)),
            (-4, 9, 9, 4, 4, 'cloth', CORES[3]), (-14, -4, 5, 7, 5, 'stone', (176, 100, 62))]):
        y = 23 - h - (8 if i == 1 else 0)
        partes.append(P(f'goods{i}', (0, 0, 0), (w, h, d), kind, cor, (x, y, z), paint=barra(CORES[1]) if kind != 'wood' else None))
    for i, (x, z) in enumerate([(-3, -21), (1, -21), (-1, -19)]):
        partes.append(P(f'stone{i}', (0, 0, 0), (3, 1.6, 3), 'stone', (110, 104, 98), (x, 22.4, z)))
    partes += [P('log', (-4, 0, -1), (8, 1.6, 2), 'wood', (84, 52, 30), (0, 21.6, -20), (0, .7, 0)),
               P('flame_a', (-1.6, -6, -1.6), (3.2, 6, 3.2), 'skin', (240, 122, 36), (0, 22, -19.5)),
               P('flame_b', (-.9, -8, -.9), (1.8, 5, 1.8), 'skin', (255, 206, 72), (0, 21, -19.5), (0, .8, 0))]
    return partes

if __name__ == '__main__':
    os.makedirs(PREVIEW, exist_ok=True)
    metodos, telas = '', []
    for nome, arq, partes in (('merchant', 'caravan_merchant', mercador()), ('camp', 'caravan_camp', acampamento())):
        for p in partes: p.uv = None
        pack(partes, 256, 256)
        img = emit(arq, partes, f'{TEX}/{arq}.png', 256, 256)
        telas.append(draw(quads_of(partes, img, yaw=0.6, pitch=0.3), size=(500, 500)))
        metodos += java_method(nome, partes, 256, 256)
    folha = Image.new('RGBA', (1000, 500))
    for i, t in enumerate(telas): folha.paste(t, (i * 500, 0))
    folha.save(f'{PREVIEW}/caravana.png')
    with open('../../src/main/java/io/github/lukvi/verdenworld/client/CaravanGeometry.java', 'w') as f:
        f.write('package io.github.lukvi.verdenworld.client;\n\nimport net.minecraft.client.model.*;\n\n'
                '/** Gerado por tools/arte/flerin_caravana.py. Não edite à mão. */\n'
                f'final class CaravanGeometry {{\n{metodos}}}\n')
