"""Licantropo: corpo curvado e musculoso, focinho, juba, braços longos e pernas de fera.
Rode: python3 tools/arte/licantropo.py"""
import os
from PIL import Image
from base import *

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '../..'))
TEX = f'{ROOT}/src/main/resources/assets/verden_world/textures/entity'
CLIENT = f'{ROOT}/src/main/java/io/github/lukvi/verdenworld/client'
PREVIEW = os.environ.get('PREVIEW', '/tmp/previa')

COAT, DARK, PALE = (86, 76, 74), (44, 38, 40), (148, 128, 112)
CLAW, FANG = (226, 216, 196), (244, 240, 226)

def chest(face, x, y, W, H, c):
    if face == 'front':
        mid = abs(x - (W - 1) / 2)
        if mid < 1 and y > 3: return mul(c, .6)            # esterno
        if y in (H // 2, H // 2 + 1) and mid < W * .36: return mul(c, .65)  # peitoral
        if mid < W * .34: return mix(c, PALE, .5)
    if face in ('back', 'top') and abs(x - (W - 1) / 2) < 2: return DARK

def belly(face, x, y, W, H, c):
    if face == 'front' and 2 <= x < W - 2:
        line = y % 4 == 0 or abs(x - (W - 1) / 2) < 1
        return mul(c, .7) if line else mix(c, PALE, .4)

def skull(face, x, y, W, H, c):
    if face == 'front':
        if 4 <= y <= 6 and (2 <= x <= 5 or W - 6 <= x <= W - 3):
            if (x, y) in ((4, 5), (W - 5, 5)): return (214, 60, 44)
            return (10, 8, 10)                              # olhos negros
        if y == 3 and (1 <= x <= 6 or W - 7 <= x <= W - 2): return DARK

def snout(face, x, y, W, H, c):
    if face == 'front':
        if y < 3 and 2 <= x < W - 2: return (18, 14, 16)    # nariz
        if y >= H - 2: return (112, 34, 38)

def paw(face, x, y, W, H, c):
    if face == 'front' and y >= H - 2 and x % 4 in (1, 2): return CLAW

def inner(face, x, y, W, H, c):
    if face == 'front' and 1 <= x < W - 1 and y > 1: return (112, 70, 70)

def build():
    fur, dark, hair = ('fur', COAT), ('fur', DARK), ('hair', DARK)
    skin, bone, fang = ('fur', mul(COAT, 1.1)), ('bone', CLAW), ('bone', FANG)
    P = Part
    parts = [
        # tronco: quadril estreito e peito enorme, inclinado para a frente
        P('body', (-4, -7, -2.5), (8, 9, 5), fur, pivot=(0, 8, 2), rot=(0.42, 0, 0), paint=belly),
        P('chest', (-7, -9, -5), (14, 9, 9), fur, 'body', pivot=(0, -6, 0), paint=chest),
        P('mane', (-6, -3, -2), (12, 5, 7), hair, 'chest', pivot=(0, -8, 1), rot=(0.15, 0, 0)),
        P('ridge', (-1, -2, 0), (2, 11, 2), hair, 'chest', pivot=(0, -7, 4), rot=(-0.12, 0, 0)),
        P('hips', (-4.5, -2, -3), (9, 5, 6), dark, pivot=(0, 9, 2)),
        # cabeça projetada à frente
        P('head', (-4, -5, -6), (8, 7, 7), fur, pivot=(0, -5, -6), paint=skull),
        P('brow', (-4.5, -5.2, -6.8), (9, 2, 3), dark, 'head'),
        P('snout', (-2.5, -1.5, -11), (5, 3, 5), skin, 'head', paint=snout),
        P('jaw', (-2, 0, -5), (4, 2, 5), dark, 'head', pivot=(0, 1.5, -5.5), rot=(0.32, 0, 0)),
        P('fang_l', (-0.5, 0, -0.5), (1, 2, 1), fang, 'head', pivot=(-1.8, 1.4, -10)),
        P('fang_r', (-0.5, 0, -0.5), (1, 2, 1), fang, 'head', pivot=(1.8, 1.4, -10)),
        P('tooth_l', (-0.5, -1.5, -0.5), (1, 2, 1), fang, 'jaw', pivot=(-1.3, 0, -4.3)),
        P('tooth_r', (-0.5, -1.5, -0.5), (1, 2, 1), fang, 'jaw', pivot=(1.3, 0, -4.3)),
        P('ear_l', (-1.5, -5, -1), (3, 5, 2), dark, 'head', pivot=(-3, -4, -1), rot=(-0.2, 0, -0.28), paint=inner),
        P('ear_r', (-1.5, -5, -1), (3, 5, 2), dark, 'head', pivot=(3, -4, -1), rot=(-0.2, 0, 0.28), paint=inner),
        P('cheek_l', (-2, -1, -1), (2, 4, 3), hair, 'head', pivot=(-4, 0, -2), rot=(0, 0, 0.35)),
        P('cheek_r', (0, -1, -1), (2, 4, 3), hair, 'head', pivot=(4, 0, -2), rot=(0, 0, -0.35)),
        P('tail', (-2, -2, 0), (4, 4, 7), fur, pivot=(0, 8, 4), rot=(-0.35, 0, 0)),
        P('tail_tip', (-1.5, -1.5, 0), (3, 3, 6), hair, 'tail', pivot=(0, 0, 6.5), rot=(-0.3, 0, 0)),
    ]
    for side, s in (('right', -1), ('left', 1)):
        arm, leg = f'{side}_arm', f'{side}_leg'
        parts += [
            P(arm, (-2.5, -2, -2.5), (5, 11, 5), fur, pivot=(s * 9, -1, -2), rot=(0, 0, -s * 0.1)),
            P(f'{side}_fore', (-3, 0, -3), (6, 10, 6), skin, arm, pivot=(s * 0.3, 8, 0), rot=(-0.3, 0, 0), paint=paw),
            P(f'{side}_tuft', (-1, 0, 0), (2, 6, 2), hair, arm, pivot=(0, 6, 2), rot=(0.45, 0, 0)),
        ]
        for i, x in enumerate((-2, 0, 2)):
            parts.append(P(f'{side}_claw{i}', (-0.5, 0, -0.5), (1, 4, 1), bone, f'{side}_fore',
                           pivot=(x, 9.5, -2), rot=(-0.35, 0, 0)))
        # perna de fera: coxa para a frente, canela para trás, pata no chão
        parts += [
            P(leg, (-2.5, -1, -3), (5, 9, 6), fur, pivot=(s * 3.8, 10, 2), rot=(-0.5, 0, -s * 0.04)),
            P(f'{side}_shin', (-2, 0, -2), (4, 8, 4), dark, leg, pivot=(0, 7, -0.5), rot=(1.1, 0, 0)),
            P(f'{side}_foot', (-2.5, 0, -5), (5, 2, 7), skin, f'{side}_shin', pivot=(0, 7, 0), rot=(-0.6, 0, 0), paint=paw),
        ]
    return parts

def main():
    os.makedirs(PREVIEW, exist_ok=True)
    parts = build(); pack(parts, 128, 128)
    img = paint_texture('lycanthrope', parts, 128, 128).resize((128, 128), Image.NEAREST)
    img.save(f'{TEX}/lycanthrope.png')
    big = img.resize((256, 256), Image.NEAREST)
    shots = [draw(quads_of(parts, big, yaw=y, pitch=0.2), size=(420, 480)) for y in (0.15, 0.8, 1.55)]
    sheet = Image.new('RGBA', (1260, 480))
    for i, s in enumerate(shots): sheet.paste(s, (i * 420, 0))
    sheet.save(f'{PREVIEW}/licantropo.png')
    lowest = max(pt for pt in feet(parts))
    print('sola mais baixa em y =', round(lowest, 2))
    java = ('package io.github.lukvi.verdenworld.client;\n\n'
            'import net.minecraft.client.model.ModelData;\nimport net.minecraft.client.model.ModelPartBuilder;\n'
            'import net.minecraft.client.model.ModelPartData;\nimport net.minecraft.client.model.ModelTransform;\n'
            'import net.minecraft.client.model.TexturedModelData;\n\n'
            '/** Geometria gerada por tools/arte/licantropo.py; edite o script, não este arquivo. */\n'
            'final class LycanthropeGeometry {\n    private LycanthropeGeometry() { }\n\n'
            '    static TexturedModelData data() {\n        ModelData data = new ModelData();\n'
            '        ModelPartData root = data.getRoot();\n' + java_parts(parts) +
            '\n        return TexturedModelData.of(data, 128, 128);\n    }\n}\n')
    open(f'{CLIENT}/LycanthropeGeometry.java', 'w').write(java)

def feet(parts):
    """Alturas dos cantos das patas, já com as rotações das pernas."""
    by = {p.name: p for p in parts}
    for name in ('right_foot', 'left_foot'):
        p = by[name]
        (x0, y0, z0), (w, h, d) = p.origin, p.size
        for dx in (0, w):
            for dy in (0, h):
                for dz in (0, d):
                    pt, q = (x0 + dx, y0 + dy, z0 + dz), p
                    while q:
                        pt = tuple(a + b for a, b in zip(rotate(pt, q.rot), q.pivot))
                        q = by.get(q.parent)
                    yield pt[1]

if __name__ == '__main__':
    main()
