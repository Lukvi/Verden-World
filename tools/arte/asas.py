"""Asas de Ferro: dois pares de asas de lâminas articuladas, com engrenagens nas juntas.
Rode: python3 tools/arte/asas.py"""
import math, os
from PIL import Image
from base import *

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '../..'))
TEX = f'{ROOT}/src/main/resources/assets/verden_world/textures/entity/v2'
CLIENT = f'{ROOT}/src/main/java/io/github/lukvi/verdenworld/client'
PREVIEW = os.environ.get('PREVIEW', '/tmp/previa')

IRON, BRIGHT, DARK, BRASS = (138, 148, 166), (206, 214, 230), (66, 70, 82), (156, 124, 78)

# Ângulos (rolagem) por pose: (abertas, recolhidas). Positivo = para fora/para cima, nos dois lados.
ARM, FORE, LOW = (0.65, 1.30), (-0.40, -2.45), (-0.45, 0.10)
# pena: (posição no osso, comprimento, ângulo aberta, ângulo recolhida)
ON_ARM = [(2.0, 9, -0.55, -1.20), (4.5, 10, -0.45, -1.15), (7.0, 11, -0.35, -1.10), (9.3, 12, -0.20, -1.05)]
ON_FORE = [(1.5, 13, -0.05, 1.22), (3.5, 14, 0.15, 1.24), (5.5, 15, 0.35, 1.25), (7.5, 16, 0.55, 1.26),
           (9.5, 16, 0.80, 1.27), (11.3, 15, 1.10, 1.28)]
ON_LOW = [(2.0, 7, 0.10, 0.00), (4.0, 9, 0.30, 0.02), (6.0, 10, 0.50, 0.04), (8.0, 11, 0.75, 0.06), (9.6, 10, 1.05, 0.08)]

def blade(face, x, y, W, H, c):
    """Fio claro, nervura ao centro e ponta em bisel."""
    if face in ('front', 'back'):
        if y >= H - W and x >= H - y: return (0, 0, 0, 0)
        if x == 0: return mix(c, (255, 255, 255), .55)
        if x == W // 2: return mul(c, .72)
        if y < 3: return mul(c, .65)
    elif y >= H - 2:
        return (0, 0, 0, 0)

def cog(face, x, y, W, H, c):
    if face in ('front', 'back'):
        dx, dy = x - (W - 1) / 2, y - (H - 1) / 2
        r, a = math.hypot(dx, dy), math.atan2(dy, dx)
        if r > W / 2 - (0 if int((a + math.pi) / (math.pi / 6)) % 2 == 0 else 1.6) + .3: return (0, 0, 0, 0)
        if r < 1.6: return (30, 26, 22)
        if 2.6 < r < 3.6: return mul(c, .65)

def build():
    iron, edge, dark, brass = ('metal', IRON), ('metal', BRIGHT), ('metal', DARK), ('metal', BRASS)
    parts = [Part('mount', (-3, -2, 0), (6, 8, 1.5), dark, pivot=(0, 2, 2)),
             Part('mount_cog', (-2.5, -2.5, 0), (5, 5, 1), brass, 'mount', pivot=(0, 2, 1.5), paint=cog)]
    shared = {}

    def add(part, key):
        # Penas iguais dos dois lados usam o mesmo pedaço da textura.
        if key in shared: part.uv, part.paint, part.mat = None, shared[key].paint, shared[key].mat
        shared.setdefault(key, part)
        parts.append(part)

    def feathers(side, bone, table, key, depth):
        for i, (at, length, _, _) in enumerate(table):
            add(Part(f'{bone}_f{i}', (-1.5, -0.5, i * 0.06), (3, length, 0.4), edge if i % 2 else iron, bone,
                     pivot=(side * at, 0.6, depth), paint=blade), f'{key}{i}')

    for side, name in ((-1, 'right'), (1, 'left')):
        def span(length, side=side):
            return (-length, -1, -0.7) if side < 0 else (0, -1, -0.7)
        add(Part(f'{name}_arm', span(10), (10, 2, 1.4), dark, pivot=(side * 2.0, 1.5, 3.8)), 'arm')
        add(Part(f'{name}_fore', span(12), (12, 1.6, 1.2), dark, f'{name}_arm', pivot=(side * 9.6, 0, 0.3)), 'fore')
        add(Part(f'{name}_low', span(10), (10, 1.4, 1), dark, pivot=(side * 2.2, 6.5, 3.6)), 'low')
        for bone, size in (('arm', 4), ('fore', 3)):
            add(Part(f'{name}_{bone}_cog', (-size / 2, -size / 2, 0), (size, size, 0.8), brass, f'{name}_{bone}',
                     pivot=(0, 0, 0.6), paint=cog), f'cog{size}')
        feathers(side, f'{name}_arm', ON_ARM, 'a', 0.0)
        feathers(side, f'{name}_fore', ON_FORE, 'f', 0.2)
        feathers(side, f'{name}_low', ON_LOW, 'l', 0.0)
    return parts

def angles(open_, beat=0.0):
    """Rotação de cada parte animada, com open_ de 0 (recolhidas) a 1 (abertas)."""
    lerp = lambda pair: pair[1] + (pair[0] - pair[1]) * open_
    out = {}
    for side, name in ((-1, 'right'), (1, 'left')):
        turn = -side
        yaw = turn * (0.45 - 0.25 * open_ + beat)
        out[f'{name}_arm'] = (0, yaw, turn * (lerp(ARM) + beat * 1.4))
        out[f'{name}_fore'] = (0, turn * beat * 0.8, turn * lerp(FORE))
        out[f'{name}_low'] = (0, yaw, turn * (lerp(LOW) + beat * 0.8))
        for bone, table in (('arm', ON_ARM), ('fore', ON_FORE), ('low', ON_LOW)):
            for i, (_, _, wide, shut) in enumerate(table):
                out[f'{name}_{bone}_f{i}'] = (0, 0, turn * lerp((wide, shut)))
    return out

def java_pose():
    table = lambda rows: ', '.join('{' + f'{w}F, {s}F' + '}' for _, _, w, s in rows)
    return f'''
    private static final float[][] ON_ARM = {{{table(ON_ARM)}}};
    private static final float[][] ON_FORE = {{{table(ON_FORE)}}};
    private static final float[][] ON_LOW = {{{table(ON_LOW)}}};

    /** {{@code open}}: 0 recolhidas, 1 abertas; {{@code beat}}: batida das asas. */
    static void pose(ModelPart root, float open, float beat) {{
        for (int side : new int[]{{-1, 1}}) {{
            String name = side < 0 ? "right" : "left";
            float turn = -side, yaw = turn * (0.45F - 0.25F * open + beat);
            ModelPart arm = root.getChild(name + "_arm"), fore = arm.getChild(name + "_fore"),
                    low = root.getChild(name + "_low");
            arm.yaw = yaw;
            arm.roll = turn * (lerp(open, {ARM[0]}F, {ARM[1]}F) + beat * 1.4F);
            fore.yaw = turn * beat * 0.8F;
            fore.roll = turn * lerp(open, {FORE[0]}F, {FORE[1]}F);
            low.yaw = yaw;
            low.roll = turn * (lerp(open, {LOW[0]}F, {LOW[1]}F) + beat * 0.8F);
            feathers(arm, name + "_arm_f", ON_ARM, open, turn);
            feathers(fore, name + "_fore_f", ON_FORE, open, turn);
            feathers(low, name + "_low_f", ON_LOW, open, turn);
        }}
    }}

    private static void feathers(ModelPart bone, String prefix, float[][] table, float open, float turn) {{
        for (int i = 0; i < table.length; i++)
            bone.getChild(prefix + i).roll = turn * lerp(open, table[i][0], table[i][1]);
    }}

    private static float lerp(float open, float wide, float shut) {{
        return shut + (wide - shut) * open;
    }}
'''

def main():
    os.makedirs(PREVIEW, exist_ok=True)
    parts = build(); pack(parts, 128, 64)
    img = paint_texture('iron_wings', parts, 128, 64)
    img.save(f'{TEX}/iron_wings.png')
    body = [Part('b_head', (-4, -8, -4), (8, 8, 8), ('cloth', (222, 226, 234))),
            Part('b_body', (-4, 0, -2), (8, 12, 4), ('cloth', (70, 74, 86))),
            Part('b_legs', (-4, 12, -2), (8, 12, 4), ('cloth', (44, 46, 56)))]
    pack(body, 64, 64)
    skin = paint_texture('dummy', body, 64, 64)
    shots = []
    for open_, yaw in ((1, math.pi), (1, math.pi - 0.7), (0, math.pi), (0, math.pi - 0.9)):
        pose = angles(open_)
        for p in parts:
            if p.name in pose: p.rot = pose[p.name]
        quads = quads_of(body, skin, yaw=yaw, pitch=0.15) + quads_of(parts, img, yaw=yaw, pitch=0.15)
        shots.append(draw(quads, size=(520, 420), zoom=8.5))
    sheet = Image.new('RGBA', (1040, 840))
    for i, shot in enumerate(shots): sheet.paste(shot, ((i % 2) * 520, (i // 2) * 420))
    sheet.save(f'{PREVIEW}/asas.png')
    for p in parts:
        if p.name in angles(1): p.rot = angles(0)[p.name]
    java = ('package io.github.lukvi.verdenworld.client;\n\n'
            'import net.minecraft.client.model.ModelData;\nimport net.minecraft.client.model.ModelPart;\n'
            'import net.minecraft.client.model.ModelPartBuilder;\n'
            'import net.minecraft.client.model.ModelPartData;\nimport net.minecraft.client.model.ModelTransform;\n'
            'import net.minecraft.client.model.TexturedModelData;\n\n'
            '/** Geometria e poses geradas por tools/arte/asas.py; edite o script, não este arquivo. */\n'
            'final class IronWingsGeometry {\n    private IronWingsGeometry() { }\n'
            + java_pose() +
            '\n    static TexturedModelData data() {\n        ModelData data = new ModelData();\n'
            '        ModelPartData root = data.getRoot();\n' + java_parts(parts) +
            '\n        return TexturedModelData.of(data, 128, 64);\n    }\n}\n')
    open(f'{CLIENT}/IronWingsGeometry.java', 'w').write(java)

if __name__ == '__main__':
    main()
