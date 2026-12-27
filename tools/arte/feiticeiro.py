"""Modelo e pele do feiticeiro renegado e a arte da essência de aura. Não toca nas outras criaturas.
Rode: python3 tools/arte/feiticeiro.py"""
import os
from PIL import Image
from criaturas import *

ASSETS = f'{ROOT}/src/main/resources/assets/verden_world'


def warlock():
    skin, robe, dark, trim, glow = (172, 140, 128), (52, 34, 82), (26, 18, 42), (196, 160, 82), (132, 236, 255)

    def eyes(x, y, c):
        if y in (8, 9) and x in (3, 4, 11, 12): return glow

    def runes(face, x, y, W, H, c):
        if face in ('top', 'bottom'): return None
        if y >= H - 3: return mul(trim, 1.0 if y == H - 2 else .7)
        if face == 'front' and x in (W // 2 - 1, W // 2) and y % 4 == 1: return glow
        return None

    parts = humanoid(skin, ('cloth', robe), ('cloth', mul(robe, 1.1)), ('cloth', dark), (34, 24, 30),
                     face_paint(skin, glow, beard=(196, 196, 204), brow=(150, 150, 160), extra=eyes), runes)
    parts += hood(dark, peak=True)
    parts += [
        Part('mantle', (-6, -1, -3), (12, 3, 6), ('cloth', mul(robe, 1.25)), 'body', paint=band(trim, 0.66, 1.0)),
        Part('amulet', (-1.2, 2.2, -2.9), (2.4, 2.4, 1), ('metal', glow), 'body'),
        Part('robe_front', (-3.5, 0, -0.4), (7, 11, 0.8), ('cloth', dark), 'body', pivot=(0, 9, -2.2), paint=runes),
        Part('robe_back', (-4.4, 0, 0), (8.8, 12, 0.8), ('cloth', robe), 'body', pivot=(0, 8, 2), rot=(0.1, 0, 0), paint=runes),
        Part('cape', (-5, 0, 0), (10, 13, 0.6), ('cloth', dark), 'body', pivot=(0, 0.4, 2.8), rot=(0.16, 0, 0), paint=runes),
        Part('cuff_r', (-3.5, 4.5, -2.5), (5, 3.5, 5), ('cloth', dark), 'right_arm', paint=band(trim, 0.7, 1.0)),
        Part('cuff_l', (-1.5, 4.5, -2.5), (5, 3.5, 5), ('cloth', dark), 'left_arm', paint=band(trim, 0.7, 1.0)),
    ]
    return parts


def essence():
    """Cristal de aura com brilho."""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    rows = ['......ww........', '.....wllm.......', '....wlllmm......', '....wllmmm..w...', '...wllmmmmd.....',
            '...wllmmmmd.....', '...wllmmmdd.....', '..w.llmmmdd.....', '....lmmmddd..w..', '....lmmmddd.....',
            '.....mmmdd......', '.....mmddd......', '......mdd.......', '.......d........']
    colors = {'w': (240, 236, 255), 'l': (196, 176, 255), 'm': (132, 100, 224), 'd': (76, 52, 148)}
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch in colors: img.putpixel((x + 2, y + 1), colors[ch] + (255,))
    img.save(f'{ASSETS}/textures/item/aura_essence.png')


if __name__ == '__main__':
    parts = warlock()
    pack(parts, 128, 128)
    image = emit('renegade_warlock', parts, f'{TEX}/v2/renegade_warlock.png', 128, 128)
    hat = '        root.addChild("hat", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 0.0F, 0.0F));\n'
    write_java('WarlockModel', java_method('warlock', parts, 128, 128, hat))
    path = f'{CLIENT}/WarlockModel.java'
    text = open(path).read().replace('tools/arte/criaturas.py', 'tools/arte/feiticeiro.py')
    open(path, 'w').write(text)
    essence()
    os.makedirs(PREVIEW, exist_ok=True)
    draw(quads_of(parts, image)).save(f'{PREVIEW}/feiticeiro.png')
