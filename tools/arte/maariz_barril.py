"""Barril de pólvora da arena de Maroon. Rode: python3 tools/arte/maariz_barril.py"""
from criaturas import *
from flerin_rua import P

def barril():
    aro = lambda f, x, y, W, H, c: (60, 58, 62) if f not in ('top', 'bottom') and y % 6 in (1, 2) else ((110, 72, 40) if x % 4 == 0 else None)
    return [P('keg', (-6, -15, -6), (12, 15, 12), 'wood', (140, 94, 52), (0, 24, 0), paint=aro),
            P('mark', (-3, -11, -6.3), (6, 6, .3), 'cloth', (170, 36, 30), (0, 24, 0),
              paint=lambda f, x, y, W, H, c: (240, 230, 210) if abs(x - y) < 2 or abs(x + y - W + 1) < 2 else None),
            P('fuse', (-.5, -4, -.5), (1, 4, 1), 'leather', (60, 44, 28), (0, 9, 0), (0, 0, .4))]

if __name__ == '__main__':
    partes = barril()
    for p in partes: p.uv = None
    pack(partes, 128, 128)
    emit('powder_keg', partes, f'{TEX}/powder_keg.png', 128, 128)
    with open('../../src/main/java/io/github/lukvi/verdenworld/client/KegGeometry.java', 'w') as f:
        f.write('package io.github.lukvi.verdenworld.client;\n\nimport net.minecraft.client.model.*;\n\n'
                '/** Gerado por tools/arte/maariz_barril.py. Não edite à mão. */\n'
                f'final class KegGeometry {{\n{java_method("keg", partes, 128, 128)}}}\n')
