"""Piratas de Maariz: dois tipos, bandeira negra, canhão e tesouro. Rode: python3 tools/arte/maariz_piratas.py"""
from criaturas import *
from flerin_rua import P, barra

OURO, FERRO, ACO, MADEIRA = (228, 182, 62), (52, 52, 58), (190, 196, 208), (108, 72, 40)
PRETO, OSSO, VERMELHO = (30, 28, 32), (232, 226, 208), (158, 40, 36)

def base(nome, L):
    fora = hidden_for(L)
    return [p for p in dress(nome, L) if p.name not in fora and p.parent not in fora]

def sabre():
    return [P('grip', (-.6, 7.5, -1), (1.2, 2.5, 1.2), 'leather', (60, 38, 22), parent='right_arm'),
            P('guard', (-1.6, 9.4, -2), (3.2, 1.6, 2.4), 'metal', OURO, parent='right_arm'),
            P('blade', (-.5, 9.8, -12), (1, 2, 11), 'metal', ACO, parent='right_arm')]

def tapa_olho(partes):
    cabeca = next(p for p in partes if p.name == 'head')
    antes = cabeca.paint
    cabeca.paint = lambda f, x, y, W, H, c: PRETO if f == 'front' and (7 <= y <= 10 and 9 <= x <= 13 or y == 6 and x >= 7) \
        else (antes(f, x, y, W, H, c) if antes else None)

def capitao():
    L = look((188, 134, 100), (38, 26, 22), (60, 40, 30), (228, 220, 200), (128, 34, 38), (44, 38, 42),
             ['hair_sides', 'hair_long', 'beard', 'cape'], cape=(118, 30, 36))
    partes = base('pirata', L)
    tapa_olho(partes)
    return partes + sabre() + [
        P('brim', (-6.5, -9, -6.5), (13, 1.2, 13), 'leather', PRETO, parent='head',
          paint=lambda f, x, y, W, H, c: OURO if f == 'top' and min(x, y, W - 1 - x, H - 1 - y) == 0 else None),
        P('crown', (-4.4, -12.4, -4.4), (8.8, 3.4, 8.8), 'leather', PRETO, parent='head',
          paint=lambda f, x, y, W, H, c: OSSO if f == 'front' and ((x - W / 2 + .5) ** 2 + (y - 2) ** 2 < 4 or y == 5 and abs(x - W / 2 + .5) < 4) else None),
        P('plume', (-.6, -5, -.6), (1.2, 5, 3), 'cloth', VERMELHO, (4.6, -10, 1), (-.4, 0, .5), 'head'),
        P('coat', (-4.6, 8, -2.8), (9.2, 8, 5.6), 'cloth', (118, 30, 36), parent='body',
          paint=lambda f, x, y, W, H, c: (0, 0, 0, 0) if f == 'front' and abs(x - W / 2 + .5) < 3 else (OURO if y >= H - 2 else None))]

def marujo():
    L = look((206, 156, 120), (150, 84, 40), (60, 100, 90), (210, 200, 176), (210, 200, 176), (70, 60, 90),
             ['hair_sides', 'hair_long', 'collar', 'satchel'], female=True)
    partes = base('maruja', L)
    corpo = next(p for p in partes if p.name == 'body')
    corpo.paint = lambda f, x, y, W, H, c: VERMELHO if y % 4 < 2 and y < H * .7 else (OSSO if y < H * .7 else None)
    return partes + sabre() + [
        P('bandana', (-4.5, -8.8, -4.5), (9, 2.4, 9), 'cloth', VERMELHO, parent='head'),
        P('knot', (-1, -7.6, 4.2), (2, 5, 1), 'cloth', VERMELHO, parent='head'),
        P('earring', (-.4, 0, -.4), (.8, 1.8, .8), 'metal', OURO, (-4.3, -2.4, -1), parent='head'),
        P('parrot', (-1.4, -4.6, -1.4), (2.8, 4, 2.8), 'fur', (196, 42, 40), (1.4, -2, 0), parent='left_arm'),
        P('parrot_head', (-1.2, -2.4, -1.6), (2.4, 2.4, 2.4), 'fur', (196, 42, 40), (0, -4.6, -.4), parent='parrot'),
        P('beak', (-.5, -1.4, -2.6), (1, 1.2, 1.2), 'metal', (60, 56, 52), parent='parrot_head'),
        P('parrot_wing', (-.3, -3.6, -1), (.6, 3.4, 2.8), 'fur', (40, 100, 200), (1.6, 0, 0), parent='parrot')]

def caveira(f, x, y, W, H, c):
    if f not in ('front', 'back'): return None
    cx = (W - 1) / 2
    dx, dy = x - cx, y - H * .34
    if (dx / 6) ** 2 + (dy / 5) ** 2 < 1 or abs(dx) < 3.2 and 3 < dy < 7:
        if abs(abs(dx) - 2.6) < 1.6 and abs(dy) < 1.6 or abs(dx) < 1 and 2 < dy < 4 or dy > 5 and int(x) % 2: return PRETO
        return OSSO
    bx, by = x - cx, y - H * .76
    if abs(bx) < 10 and (abs(by - bx * .45) < 1.3 or abs(by + bx * .45) < 1.3): return OSSO

def bandeira():
    return [P('pole', (-.8, -46, -.8), (1.6, 46, 1.6), 'wood', MADEIRA, (0, 24, 0)),
            P('knob', (-1.4, -2.4, -1.4), (2.8, 2.4, 2.8), 'metal', OURO, (0, -22, 0)),
            P('flag0', (0, 0, -.3), (9, 14, .6), 'cloth', PRETO, (.8, -21, 0),
              paint=lambda f, x, y, W, H, c: caveira(f, x, y, W * 2, H, c)),
            P('flag1', (0, 0, -.3), (9, 14, .6), 'cloth', PRETO, (9, 0, 0), parent='flag0',
              paint=lambda f, x, y, W, H, c: (0, 0, 0, 0) if x > W - 5 and (y + x) % 5 < 2 else caveira(f, x + W, y, W * 2, H, c))]

def canhao():
    partes = [P('barrel', (-3, -3, -13), (6, 6, 18), 'metal', FERRO, (0, 18, 1), (-.12, 0, 0)),
              P('muzzle', (-3.8, -3.8, -15), (7.6, 7.6, 3), 'metal', (70, 70, 78), parent='barrel'),
              P('band', (-3.4, -3.4, -2), (6.8, 6.8, 1.6), 'metal', OURO, parent='barrel'),
              P('carriage', (-4, -3, -4), (8, 5, 12), 'wood', MADEIRA, (0, 21, 1))]
    for n, x in (('r', -5.4), ('l', 4)):
        partes.append(P(f'wheel_{n}', (0, -4, -4), (1.4, 8, 8), 'wood', (84, 54, 30), (x, 20, 3),
                        paint=lambda f, x, y, W, H, c: FERRO if f in ('left', 'right') and min(x, y, W - 1 - x, H - 1 - y) < 2 else None))
    partes += [P(f'ball{i}', (-1.6, -3.2, -1.6), (3.2, 3.2, 3.2), 'metal', (36, 36, 42), (x, 24, z)) for i, (x, z) in enumerate([(9, -2), (9, 2), (12, 0)])]
    return partes

def tesouro():
    ferragem = lambda f, x, y, W, H, c: OURO if x in (1, 2, W - 3, W - 2) else None
    partes = [P('chest', (-7, -7, -5), (14, 7, 10), 'wood', MADEIRA, (0, 24, 0), paint=ferragem),
              P('lid', (-7, -3, -10), (14, 3, 10), 'wood', MADEIRA, (0, 17, 5), (-1.25, 0, 0), paint=ferragem),
              P('gold', (-6, -1.6, -4), (12, 1.6, 8), 'metal', OURO, (0, 17.4, 0)),
              P('gem', (-1.2, -2.4, -1.2), (2.4, 2.4, 2.4), 'metal', (200, 40, 70), (2, 16.4, -1), (0, .6, .5)),
              P('cup', (-1.4, -4, -1.4), (2.8, 4, 2.8), 'metal', OURO, (-10, 24, -3))]
    partes += [P(f'coins{i}', (-2, -h, -2), (4, h, 4), 'metal', (236, 196, 76), (x, 24, z))
               for i, (x, z, h) in enumerate([(-6, -9, 1.4), (1, -10, 2.6), (8, -7, 1), (11, 2, 1.8)])]
    return partes

if __name__ == '__main__':
    os.makedirs(PREVIEW, exist_ok=True)
    metodos, folha = '', Image.new('RGBA', (2000, 560))
    lista = [('captain', 'pirate_captain', capitao(), 256), ('sailor', 'pirate_sailor', marujo(), 256),
             ('flag', 'pirate_flag', bandeira(), 256), ('cannon', 'pirate_cannon', canhao(), 128), ('treasure', 'pirate_treasure', tesouro(), 128)]
    for i, (metodo, arq, partes, tam) in enumerate(lista):
        for p in partes: p.uv = None
        pack(partes, tam, tam)
        img = emit(arq, partes, f'{TEX}/{arq}.png', tam, tam)
        metodos += java_method(metodo, partes, tam, tam)
        folha.paste(draw(quads_of(partes, img, yaw=0.5, pitch=0.25), size=(400, 560)), (i * 400, 0))
    folha.save(f'{PREVIEW}/piratas.png')
    with open('../../src/main/java/io/github/lukvi/verdenworld/client/PirateGeometry.java', 'w') as f:
        f.write('package io.github.lukvi.verdenworld.client;\n\nimport net.minecraft.client.model.*;\n\n'
                '/** Gerado por tools/arte/maariz_piratas.py. Não edite à mão. */\n'
                f'final class PirateGeometry {{\n{metodos}}}\n')
