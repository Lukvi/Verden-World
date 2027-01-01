"""O vulto de Norona e o tentáculo do Golfo de Davy. Rode: python3 tools/arte/maariz_misterios.py"""
import math
from PIL import Image
from criaturas import *
from flerin_rua import P

def vulto():
    nevoa = lambda f, x, y, W, H, c: (0, 0, 0, 0) if y > H - 7 and (x * 7 + y * 3) % 5 < (y - H + 8) // 2 else mul((168, 196, 204), 1.15 if x % 5 == 0 else 1.0)
    rosto = lambda f, x, y, W, H, c: (236, 255, 255) if f == 'front' and y in (8, 9) and x in (4, 5, 10, 11) else \
        ((40, 56, 66) if f == 'front' and 3 <= y < 14 and 2 <= x < 14 else (120, 146, 156))
    return [P('head', (-4, -8, -4), (8, 8, 8), 'cloth', (150, 180, 190), (0, 2, 0), paint=rosto),
            P('hood', (-4.8, -8.8, -3.6), (9.6, 9.4, 8.4), 'cloth', (150, 180, 190), parent='head', paint=nevoa),
            P('robe', (-5, 0, -3), (10, 20, 6), 'cloth', (150, 180, 190), (0, 2, 0), paint=nevoa),
            P('arm_r', (-1.4, 0, -1.4), (2.8, 13, 2.8), 'cloth', (150, 180, 190), (-6, 3, 0), paint=nevoa),
            P('arm_l', (-1.4, 0, -1.4), (2.8, 13, 2.8), 'cloth', (150, 180, 190), (6, 3, 0), paint=nevoa),
            P('lamp', (-2, 12, -4), (4, 5, 4), 'skin', (170, 250, 220), parent='arm_r')]

def tentaculo():
    pele = lambda f, x, y, W, H, c: (196, 130, 140) if f == 'front' and (x - W // 2) ** 2 + (y % 7 - 3) ** 2 < 6 else \
        mul((74, 44, 84), 1.25 if (x * 3 + y) % 11 == 0 else (.85 if x < 2 else 1.0))
    partes, pai = [], None
    for i in range(7):
        w = 15 - i * 1.9
        partes.append(P(f'seg{i}', (-w / 2, -17, -w / 2), (w, 18, w), 'leather', (74, 44, 84),
                        (0, 24 if i == 0 else -16, 0), parent=pai, paint=pele))
        pai = f'seg{i}'
    return partes

if __name__ == '__main__':
    os.makedirs(PREVIEW, exist_ok=True)
    metodos, folha = '', Image.new('RGBA', (1000, 700))
    for i, (metodo, arq, partes, tam) in enumerate((('ghost', 'norona_ghost', vulto(), 256), ('arm', 'kraken_arm', tentaculo(), 512))):
        for p in partes: p.uv = None
        pack(partes, tam, tam)
        img = emit(arq, partes, f'{TEX}/{arq}.png', tam, tam)
        metodos += java_method(metodo, partes, tam, tam)
        if i == 1:
            for n, p in enumerate(partes): p.rot = (0, 0, .08 + n * .04)
        folha.paste(draw(quads_of(partes, img, yaw=0.45, pitch=0.18), size=(500, 700)), (i * 500, 0))
    folha.save(f'{PREVIEW}/misterios.png')
    tex = Image.open(f'{TEX}/norona_ghost.png').convert('RGBA')
    tex.putalpha(tex.getchannel('A').point(lambda a: int(a * .55)))
    tex.save(f'{TEX}/norona_ghost.png')
    with open('../../src/main/java/io/github/lukvi/verdenworld/client/MysteryGeometry.java', 'w') as f:
        f.write('package io.github.lukvi.verdenworld.client;\n\nimport net.minecraft.client.model.*;\n\n'
                '/** Gerado por tools/arte/maariz_misterios.py. Não edite à mão. */\n'
                f'final class MysteryGeometry {{\n{metodos}}}\n')
