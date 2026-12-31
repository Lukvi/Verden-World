"""Itens das missões da Prosa, em caixas, no mesmo estilo de itens.py. Rode: python3 tools/arte/prosa_itens.py"""
import os
from PIL import Image
from itens import *

STEM = ('cloth', (72, 122, 62)); LEAF = ('cloth', (98, 152, 72)); SOIL = ('leather', (92, 62, 40))
PETAL = ('gem', (74, 132, 232)); PETAL2 = ('gem', (138, 188, 255)); CORE = ('gem', (250, 232, 140))
POPPY = ('cloth', (196, 36, 40)); POPPY2 = ('cloth', (150, 22, 34)); SEED = ('leather', (38, 24, 24))
BARK = ('wood', (96, 64, 40)); CUT = ('wood', (196, 154, 100)); ROPE = ('cloth', (178, 148, 96))
STRAW = ('cloth', (214, 178, 78)); EAR = ('bone', (236, 204, 108))
FISH = ('metal', (126, 160, 176)); BELLY = ('bone', (214, 222, 216))
CLAY = ('bone', (172, 98, 62)); CLAY2 = ('bone', (142, 76, 50)); WATER = ('liquid', (70, 146, 206))
FLAME = ('gem', (255, 138, 32)); HOT = ('gem', (255, 224, 96)); PAPER = ('glass', (255, 196, 108))
WOOL = ('cloth', (166, 34, 42)); WOOL2 = ('cloth', (204, 58, 62))

def lunia():
    el = [B(8, 0, 8, 7, 1.4, 7, SOIL), B(8, 1.4, 8, 1, 9, 1, STEM),
          B(5.8, 4, 8, 3.6, 0.6, 1.8, LEAF, ('z', -22.5)), B(10.2, 5.6, 8, 3.6, 0.6, 1.8, LEAF, ('z', 22.5))]
    for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
        el += [B(8 + dx * 2.4, 10.4, 8 + dz * 2.4, 3.2 if dx else 2.6, 0.8, 3.2 if dz else 2.6, PETAL),
               B(8 + dx * 4.2, 11.0, 8 + dz * 4.2, 1.0 if dx else 1.6, 0.8, 1.0 if dz else 1.6, PETAL2)]
    return el + [B(8, 10.6, 8, 2.2, 1.6, 2.2, CORE), B(8, 12.2, 8, 0.8, 1.4, 0.8, PETAL2)]

def papoula():
    el = [B(8, 0, 8, 0.9, 10, 0.9, STEM), B(6.2, 3, 8, 3.4, 0.6, 1.4, LEAF, ('z', -45))]
    el += [B(8, 10, 8, 3, 1, 3, POPPY2), B(8, 11, 8, 2, 1.4, 2, SEED)]
    for s in (-1, 1):
        el += [B(8 + s * 2.4, 10.6, 8, 1.4, 4, 4.4, POPPY), B(8, 10.6, 8 + s * 2.4, 4.4, 3.2, 1.4, POPPY2)]
    return el

def lenha():
    el = []
    for x, y, z in ((5, 3, 6.5), (11, 3, 6.5), (8, 3, 10), (6.5, 6.4, 8), (9.8, 6.4, 8.4)):
        el += [B(x, y, z, 3.2, 3.4, 12, BARK), B(x, y + 0.4, z - 6.1, 2.4, 2.6, 0.3, CUT), B(x, y + 0.4, z + 6.1, 2.4, 2.6, 0.3, CUT)]
    # Duas cordas finas: topo, base e laterais.
    for z in (5, 11):
        el += [B(8, 9.8, z, 7.6, 0.5, 0.8, ROPE), B(8, 2.6, z, 9.6, 0.5, 0.8, ROPE),
               B(3.2, 2.6, z, 0.5, 4.4, 0.8, ROPE), B(12.8, 2.6, z, 0.5, 4.4, 0.8, ROPE),
               B(4.6, 6.8, z, 0.5, 3.4, 0.8, ROPE, ('z', -22.5)), B(11.4, 6.8, z, 0.5, 3.4, 0.8, ROPE, ('z', 22.5))]
    return el

def trigo():
    el = []
    for i, (x, tilt) in enumerate(((5.4, 22.5), (6.8, 0), (8, 0), (9.2, 0), (10.6, -22.5))):
        z = 7.2 if i % 2 else 8.8
        el += [B(x, 0, z, 0.8, 11, 0.8, STRAW, ('z', tilt) if tilt else None)]
        top = x - tilt / 22.5 * 2.1
        el += [B(top, 10.6, z, 1.6, 3.6, 1.4, EAR), B(top, 14.2, z, 0.5, 2, 0.5, STRAW)]
    return el + [B(8, 4, 8, 6.4, 1.8, 3.6, ('cloth', (150, 60, 40)))]

def peixes():
    el = [B(8, 14.4, 8, 13, 0.7, 0.7, ROPE)]
    for x, y in ((4, 4), (8, 2), (12, 4)):
        el += [B(x, y + 7, 8, 0.4, 14.4 - y - 7, 0.4, ROPE), B(x, y + 1.6, 8, 2.8, 5.4, 1.6, FISH),
               B(x, y + 2.2, 8, 1.6, 4, 1.9, BELLY), B(x, y + 7, 8, 1.6, 1.4, 1.2, FISH),
               B(x - 0.9, y, 8, 1.4, 1.8, 0.5, FISH, ('z', -22.5)), B(x + 0.9, y, 8, 1.4, 1.8, 0.5, FISH, ('z', 22.5)),
               B(x + 0.6, y + 5.8, 8, 0.6, 0.6, 2.1, SEED)]
    return el

def barra():
    el = []
    for x, y, z in ((8, 3, 5.4), (8, 3, 10.6), (8, 6, 8)):
        el += [B(x, y, z, 12, 2, 4.6, IRON), B(x, y + 2, z, 10, 1, 3.2, STEEL), B(x - 3.4, y + 3, z, 1.4, 0.3, 1.4, DARK)]
    return el

def cantaro():
    return [B(8, 0, 8, 6, 1.2, 6, CLAY2), B(8, 1.2, 8, 9, 6.6, 9, CLAY), B(8, 3.6, 8, 9.3, 1.2, 9.3, CLAY2),
            B(8, 7.8, 8, 7, 1.8, 7, CLAY), B(8, 9.6, 8, 4, 2.6, 4, CLAY2), B(8, 12.2, 8, 5.4, 1.2, 5.4, CLAY),
            B(8, 13.2, 8, 3.6, 0.4, 3.6, WATER), B(12.6, 6, 8, 1.2, 6, 1.6, CLAY2), B(11.2, 11, 8, 2.4, 1.2, 1.6, CLAY2)]

def archote():
    el = [B(8, -1, 8, 2, 12, 2, DWOOD), B(8, 2, 8, 2.4, 3, 2.4, LEATHER), B(8, 10, 8, 3.6, 1, 3.6, IRON),
          B(8, 11, 8, 3, 3, 3, ('cloth', (70, 52, 40))), B(8, 13.6, 8, 3.4, 2.6, 3.4, FLAME),
          B(8.4, 16.2, 7.8, 2, 2.4, 2, HOT), B(7.6, 18.6, 8.2, 1, 1.6, 1, FLAME)]
    return el

def votiva():
    el = [B(8, 1, 8, 9, 1.4, 9, DWOOD), B(8, 2.4, 8, 6.6, 8, 6.6, PAPER), B(8, 4, 8, 2, 3.6, 2, HOT)]
    for dx in (-1, 1):
        for dz in (-1, 1):
            el.append(B(8 + dx * 3.5, 2.4, 8 + dz * 3.5, 1, 8, 1, DWOOD))
    return el + [B(8, 10.4, 8, 8.6, 1.2, 8.6, DWOOD), B(8, 11.6, 8, 5, 1.2, 5, RED), B(8, 12.8, 8, 2.4, 1, 2.4, GOLD),
                 B(6.6, 13.8, 8, 0.6, 2.4, 0.6, IRON), B(9.4, 13.8, 8, 0.6, 2.4, 0.6, IRON), B(8, 16, 8, 3.4, 0.6, 0.6, IRON)]

def novelo():
    return [B(8, 3, 8, 8, 8, 8, WOOL), B(8, 4.4, 8, 10, 5.2, 6, WOOL), B(8, 4.4, 8, 6, 5.2, 10, WOOL),
            B(8, 1.8, 8, 5.6, 10.4, 5.6, WOOL), B(8, 6.4, 8, 10.4, 1, 6.6, WOOL2), B(8, 2, 8, 1, 10.4, 10.4, WOOL2),
            B(12.4, 1.2, 10.4, 4.4, 0.7, 0.7, WOOL2, ('y', -22.5)), B(14.4, 1.2, 11.8, 0.7, 0.7, 2.6, WOOL2)]

ITENS = {'flor_de_lunia': lunia, 'papoula_rubra': papoula, 'feixe_de_lenha': lenha, 'feixe_de_trigo': trigo,
         'fieira_de_peixes': peixes, 'barra_forjada': barra, 'cantaro_dagua': cantaro, 'archote_vigia': archote,
         'lanterna_votiva': votiva, 'novelo_rubro': novelo}

if __name__ == '__main__':
    os.makedirs(PREVIEW, exist_ok=True)
    shots = []
    for name, make in ITENS.items():
        elements = make()
        tex = build(name, elements, 4, False)
        preview.mats = list(dict.fromkeys(e[2] for e in elements))
        shots.append(preview(elements, tex, False))
    sheet = Image.new('RGBA', (5 * 220, 2 * 220), (44, 46, 54, 255))
    for i, shot in enumerate(shots):
        sheet.paste(shot, ((i % 5) * 220, (i // 5) * 220))
    sheet.save(f'{PREVIEW}/prosa_itens.png')
