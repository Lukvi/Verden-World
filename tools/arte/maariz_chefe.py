"""Oon (a estátua de metal vivo), Maroon (quem a controla) e a fusão dos dois, a partir das ilustrações do autor.
Rode: python3 tools/arte/maariz_chefe.py"""
import math
from criaturas import *
from flerin_rua import P

PRATA, ESCURO, LUZ, OURO = (116, 112, 108), (62, 62, 68), (178, 174, 166), (176, 142, 72)
AZUL, PELE, CABELO = (38, 50, 70), (176, 124, 90), (30, 26, 28)

def metal(base):
    """Metal líquido: fio de luz sinuoso sobre um degradê liso."""
    def f(face, x, y, W, H, c):
        luz = (W * .32) + math.sin(y * .33) * W * .14
        d = abs(x - luz)
        if d < .9: return mul(base, 1.55)
        if d < 2.2: return mul(base, 1.2)
        return mul(base, 1.0 - .28 * max(0, x - W * .55) / max(1, W))
    return f

FIGURA = ["..oo....", "..oo..o.", "o.##.o..", ".o####..", "...##...", "..#..#..", ".#....#.", "........"]

def povo(face, x, y, W, H, c):
    """Pessoas em relevo de prata se agarrando umas às outras."""
    if face in ('top', 'bottom'): return PRATA
    linha = y // 8
    px = FIGURA[y % 8][(x + linha * 4) % 8]
    if px == 'o': return LUZ
    if px == '#': return mul(PRATA, 1.22)
    return ESCURO

def rosto_oon(face, x, y, W, H, c):
    if face == 'front':
        if y in (8, 9) and x in (3, 4, 5, 10, 11, 12): return (244, 244, 248)
        if y == 6 + (x in (6, 9)) and 2 <= x <= 13 and x not in (7, 8): return ESCURO
        if y == 13 and 5 <= x <= 10: return ESCURO
        if y < 3: return mul(ESCURO, 1.2)
        return PRATA if x not in (7, 8) else LUZ
    return mul(ESCURO, 1.3 if (x + y // 2) % 3 == 0 else 1.0)

def tentaculo(i, ang, raio, comp, y):
    """Três gomos encadeados, cada vez mais finos."""
    x, z = math.sin(ang) * raio, math.cos(ang) * raio
    c = metal(PRATA if i % 2 else ESCURO)
    return [P(f't{i}', (-1.3, 0, -1.3), (2.6, comp, 2.6), 'metal', PRATA, (x, y, z), (math.cos(ang) * .35, 0, -math.sin(ang) * .35), paint=c),
            P(f't{i}a', (-1.0, 0, -1.0), (2.0, comp, 2.0), 'metal', PRATA, (0, comp - .6, 0), (-math.cos(ang) * .25, 0, math.sin(ang) * .25), f't{i}', paint=c),
            P(f't{i}b', (-.6, 0, -.6), (1.2, comp * .9, 1.2), 'metal', PRATA, (0, comp - .6, 0), (math.cos(ang) * .5, 0, -math.sin(ang) * .5), f't{i}a', paint=c)]

def oon(fundido=False):
    cabelo = metal(mul(ESCURO, 1.15) if not fundido else (44, 40, 46))
    partes = [
        P('head', (-4, -8, -4), (8, 8, 8), 'metal', PRATA, (0, -8, 0), paint=rosto_oon),
        P('crown_low', (-4.6, -2.6, -4.6), (9.2, 2.6, 9.2), 'metal', LUZ, (0, -8, 0), parent='head', paint=metal(LUZ)),
        P('crown_tip', (-3.2, -3.2, -3.2), (6.4, 6.4, .8), 'metal', LUZ, (0, -9.6, -1), (0, 0, .785), 'head', paint=metal(LUZ)),
        P('hair_back', (-5, -6, 3), (10, 16, 2), 'metal', ESCURO, parent='head', paint=cabelo),
        P('body', (-4.5, 0, -2.5), (9, 13, 5), 'metal', PRATA, (0, -8, 0), paint=povo),
        P('belt', (-5, 11.4, -3), (10, 2.4, 6), 'metal', OURO, parent='body', paint=metal(OURO)),
        P('buckle', (-2, 12, -3.6), (4, 3.6, .8), 'metal', LUZ, parent='body', paint=metal(LUZ)),
        P('cloth', (-3, 0, -.4), (6, 14, .8), 'cloth', ESCURO, (0, 13.6, -3.2), (-.12, 0, 0), 'body',
          paint=lambda f, x, y, W, H, c: (0, 0, 0, 0) if y > H - 8 and (x * 5 + y) % 9 < (y - (H - 8)) else mul(ESCURO, 1.25 if x % 4 == 0 else 1.0))]
    for i in range(6):  # cabeças salientes do povo no peito e ombros
        x, y = (-3.2 + (i % 3) * 3.2), (1.4 + (i // 3) * 4)
        partes.append(P(f'soul{i}', (-.9, -.9, -.9), (1.8, 1.8, 1.8), 'metal', LUZ, (x, y, -2.8), parent='body', paint=metal(LUZ)))
    for s, x in (('right', -6), ('left', 6)):
        partes += [P(f'{s}_arm', (-1.5, -1.5, -1.5), (3, 12, 3), 'metal', PRATA, (x, -6, 0), (0, 0, (1 if x < 0 else -1) * (1.35 if not fundido else .5)), paint=povo),
                   P(f'{s}_hand', (-1.8, 0, -1.2), (3.6, 4, 2.4), 'metal', PRATA, (0, 10.4, 0), parent=f'{s}_arm', paint=metal(PRATA))]
    for i, (x, z, r) in enumerate([(-4.4, -2, .5), (4.4, -2, -.5), (-5, 1.6, .9), (5, 1.6, -.9), (-3, 4, .3), (3, 4, -.3)]):
        partes += [P(f'lock{i}', (-.8, 0, -.8), (1.6, 10, 1.6), 'metal', ESCURO, (x, -14, z), (0, 0, r), paint=cabelo),
                   P(f'end{i}', (-.6, 0, -.6), (1.2, 8, 1.2), 'metal', ESCURO, (0, 9.4, 0), (0, 0, -r * 1.6), f'lock{i}', paint=cabelo)]
    for i in range(10):
        partes += tentaculo(i, i * math.tau / 10, 3.4 if i % 2 else 2.2, 10.0, 4.5)
    if fundido:
        lamina = lambda f, x, y, W, H, c: (0, 0, 0, 0) if f in ('left', 'right') and (y < 3 and x % 5 < 2) else metal(PRATA)(f, x, y, W, H, c)
        partes += [P('sword', (-.7, 10, -20), (1.4, 4.6, 19), 'metal', PRATA, parent='right_arm', paint=lamina)]
        partes += [P(f'spike{i}', (-.5, -3, -.7), (1, 3, 1.4), 'metal', PRATA, (0, 10, -5 - i * 4.4), (-.5, 0, 0), 'right_arm') for i in range(3)]
    return partes

def maroon():
    L = look(PELE, CABELO, (120, 140, 160), (56, 50, 44), AZUL, (28, 26, 30), ['hair_sides', 'hair_long'])
    fora = hidden_for(L)
    partes = [p for p in dress('maroon', L) if p.name not in fora and p.parent not in fora]
    mecha = lambda f, x, y, W, H, c: (214, 216, 222) if x % 7 == 3 and y % 5 != 0 else mul(CABELO, 1.3 if x % 3 == 0 else 1.0)
    for p in partes:
        if p.name in ('hair_sides', 'hair_long'): p.paint = mecha
        if p.name == 'body':
            p.paint = lambda f, x, y, W, H, c: (OURO if int(H * .68) <= y < int(H * .68) + 2 else
                (AZUL if f != 'front' or abs(x - (W - 1) / 2) > 3 else (LUZ if x == W // 2 and y % 4 == 1 else (40, 34, 36))))
        if p.name in ('right_arm', 'left_arm'):
            p.paint = lambda f, x, y, W, H, c: PELE if y >= H - 3 else (OURO if H - 9 <= y < H - 7 or y == H - 4 else AZUL)
    barra_ouro = lambda f, x, y, W, H, c: OURO if y >= H - 2 or x in (0, W - 1) else mul(AZUL, 1.1 if x % 6 == 0 else 1.0)
    partes += [P('coat_back', (-4.6, 11, 1.4), (9.2, 10, 1.2), 'cloth', AZUL, parent='body', paint=barra_ouro),
               P('coat_r', (-4.6, 11, -2.6), (3, 9, 1), 'cloth', AZUL, parent='body', paint=barra_ouro),
               P('coat_l', (1.6, 11, -2.6), (3, 9, 1), 'cloth', AZUL, parent='body', paint=barra_ouro),
               P('lapel_r', (-4.5, -.2, -2.8), (2.4, 9, .7), 'cloth', AZUL, parent='body', paint=barra_ouro),
               P('lapel_l', (2.1, -.2, -2.8), (2.4, 9, .7), 'cloth', AZUL, parent='body', paint=barra_ouro),
               P('collar_r', (-.8, -3.6, -2.6), (1.4, 4, 4.6), 'cloth', AZUL, (-3.8, .4, 0), (0, 0, -.25), 'body', paint=barra_ouro),
               P('collar_l', (-.6, -3.6, -2.6), (1.4, 4, 4.6), 'cloth', AZUL, (3.8, .4, 0), (0, 0, .25), 'body', paint=barra_ouro)]
    for i in range(8):  # as patas de aranha, de metal
        lado = -1 if i < 4 else 1
        z = (i % 4) * 1.6 - 2.4
        partes += [P(f'leg{i}', (-.9, -12, -.9), (1.8, 12, 1.8), 'metal', PRATA, (lado * 2.4, 5, 2.4), (z * .09, 0, lado * (1.0 + (i % 4) * .13)), paint=metal(PRATA)),
                   P(f'low{i}', (-.7, 0, -.7), (1.4, 22, 1.4), 'metal', PRATA, (0, -11.6, 0), (0, 0, -lado * (1.4 + (i % 4) * .13)), f'leg{i}', paint=metal(PRATA))]
    return partes

def escala(partes, k):
    for p in partes:
        p.origin = tuple(v * k for v in p.origin); p.size = tuple(v * k for v in p.size)
        x, y, z = p.pivot
        p.pivot = (x * k, y * k if p.parent else 24 - (24 - y) * k, z * k)
    return partes

if __name__ == '__main__':
    os.makedirs(PREVIEW, exist_ok=True)
    metodos, folha = '', Image.new('RGBA', (1800, 800))
    lista = [('oon', 'oon_statue', escala(oon(), 1.25)), ('maroon', 'maroon', maroon()), ('fused', 'maroon_fused', escala(oon(True), 1.25))]
    for i, (metodo, arq, partes) in enumerate(lista):
        for p in partes: p.uv = None
        pack(partes, 512, 512)
        img = emit(arq, partes, f'{TEX}/{arq}.png', 512, 512)
        metodos += java_method(metodo, partes, 512, 512)
        folha.paste(draw(quads_of(partes, img, yaw=0.28, pitch=0.12), size=(600, 800)), (i * 600, 0))
    folha.save(f'{PREVIEW}/chefe.png')
    with open('../../src/main/java/io/github/lukvi/verdenworld/client/BossGeometry.java', 'w') as f:
        f.write('package io.github.lukvi.verdenworld.client;\n\nimport net.minecraft.client.model.*;\n\n'
                '/** Gerado por tools/arte/maariz_chefe.py. Não edite à mão. */\n'
                f'final class BossGeometry {{\n{metodos}}}\n')
