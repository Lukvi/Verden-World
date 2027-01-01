"""As três pistas sobre Maroon: carta, limalha viva e diário de bordo. Rode: python3 tools/arte/maariz_pistas.py"""
from criaturas import *
from flerin_rua import P

def mesa(): return [P('crate', (-5, -7, -5), (10, 7, 10), 'wood', (116, 80, 46), (0, 24, 0))]

def carta():
    return mesa() + [P('paper', (-3.5, -.4, -4.5), (7, .4, 9), 'cloth', (232, 220, 180), (0, 17, 0), (0, .35, 0),
        paint=lambda f, x, y, W, H, c: (80, 60, 50) if f == 'top' and y % 3 == 1 and 2 <= x < W - 2 else None),
        P('seal', (-1.2, -.8, -1.2), (2.4, .8, 2.4), 'leather', (150, 30, 36), (1, 16.8, 2))]

def limalha():
    return mesa() + [P(f'bit{i}', (-.8, -h, -.8), (1.6, h, 1.6), 'metal', (178, 174, 166), (x, 17, z), (rx, 0, rz))
        for i, (x, z, h, rx, rz) in enumerate([(-2, -1, 3, .3, -.2), (1, 1, 4.4, -.2, .3), (2.4, -2, 2, .4, .4), (-1, 2.4, 2.6, -.4, -.3), (0, -2.6, 1.6, 0, .5)])]

def diario():
    return mesa() + [P('cover', (-4, -2, -3), (8, 2, 6), 'leather', (94, 58, 34), (0, 17, 0), (0, -.3, 0),
        paint=lambda f, x, y, W, H, c: (214, 172, 76) if f == 'top' and (x in (1, W - 2) or y in (1, H - 2)) else None),
        P('ribbon', (-.5, -.4, 0), (1, .4, 4), 'cloth', (150, 30, 36), (1, 15.4, 2.6))]

if __name__ == '__main__':
    metodos = ''
    for metodo, arq, partes in (('letter', 'clue_letter', carta()), ('shavings', 'clue_shavings', limalha()), ('logbook', 'clue_logbook', diario())):
        for p in partes: p.uv = None
        pack(partes, 128, 128)
        emit(arq, partes, f'{TEX}/{arq}.png', 128, 128)
        metodos += java_method(metodo, partes, 128, 128)
    with open('../../src/main/java/io/github/lukvi/verdenworld/client/ClueGeometry.java', 'w') as f:
        f.write('package io.github.lukvi.verdenworld.client;\n\nimport net.minecraft.client.model.*;\n\n'
                '/** Gerado por tools/arte/maariz_pistas.py. Não edite à mão. */\n'
                f'final class ClueGeometry {{\n{metodos}}}\n')
