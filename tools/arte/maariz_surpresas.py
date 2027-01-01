"""O X do tesouro e os lutadores de Sodom. Rode: python3 tools/arte/maariz_surpresas.py"""
from criaturas import *
from flerin_rua import P

def marca():
    areia = lambda f, x, y, W, H, c: (168, 40, 34) if f == 'top' and min(abs(x - y), abs(x - (W - 1 - y))) <= 2 else None
    return [P('cross', (-8, -.6, -8), (16, .6, 16), 'stone', (214, 192, 140), (0, 24, 0), paint=areia),
            P('shovel', (-.6, -18, -.6), (1.2, 18, 1.2), 'wood', (112, 74, 40), (9, 24, 5), (0, 0, -.25)),
            P('grip', (-2, -19.4, -.6), (4, 1.4, 1.2), 'wood', (112, 74, 40), (9, 24, 5), (0, 0, -.25)),
            P('mound', (-4, -3, -4), (8, 3, 8), 'stone', (196, 172, 122), (-10, 24, 7)),
            P('skull', (-2, -3.4, -2), (4, 3.4, 4), 'stone', (232, 226, 208), (-9, 24, -8), (0, .6, 0),
              paint=lambda f, x, y, W, H, c: (30, 24, 22) if f == 'front' and y in (2, 3) and x in (1, 2, W - 3, W - 2) else None)]

def lutador(nome, faixa, cabelo):
    pele = (164, 108, 76)
    L = look(pele, cabelo, (60, 40, 30), pele, pele, (72, 52, 40), ['hair_sides', 'beard'])
    fora = hidden_for(L)
    partes = [p for p in dress(nome, L) if p.name not in fora and p.parent not in fora]
    return partes + [
        P('sash', (-4.4, 8.6, -2.4), (8.8, 2.6, 4.8), 'cloth', faixa, parent='body'),
        P('headband', (-4.5, -6.6, -4.5), (9, 1.4, 9), 'cloth', faixa, parent='head'),
        P('wrap_r', (-2.4, 5.6, -2.4), (4.8, 4.6, 4.8), 'cloth', (206, 190, 160), parent='right_arm'),
        P('wrap_l', (-2.4, 5.6, -2.4), (4.8, 4.6, 4.8), 'cloth', (206, 190, 160), parent='left_arm')]

if __name__ == '__main__':
    os.makedirs(PREVIEW, exist_ok=True)
    metodos, folha = '', Image.new('RGBA', (1200, 500))
    lista = [('mark', 'treasure_mark', marca(), 128), ('red', 'fighter_red', lutador('vermelho', (170, 40, 34), (30, 22, 20)), 256),
             ('black', 'fighter_black', lutador('negro', (36, 32, 38), (120, 70, 36)), 256)]
    for i, (metodo, arq, partes, tam) in enumerate(lista):
        for p in partes: p.uv = None
        pack(partes, tam, tam)
        img = emit(arq, partes, f'{TEX}/{arq}.png', tam, tam)
        metodos += java_method(metodo, partes, tam, tam)
        folha.paste(draw(quads_of(partes, img, yaw=0.5, pitch=0.35), size=(400, 500)), (i * 400, 0))
    folha.save(f'{PREVIEW}/surpresas.png')
    with open('../../src/main/java/io/github/lukvi/verdenworld/client/SurpriseGeometry.java', 'w') as f:
        f.write('package io.github.lukvi.verdenworld.client;\n\nimport net.minecraft.client.model.*;\n\n'
                '/** Gerado por tools/arte/maariz_surpresas.py. Não edite à mão. */\n'
                f'final class SurpriseGeometry {{\n{metodos}}}\n')
