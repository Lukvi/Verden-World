"""Blocos do acampamento, marco de trilha e corda: texturas, modelos, estados e saque.

    cd tools/arte && python3 acampamento.py
"""
import json, os, random
from PIL import Image

A = '../../src/main/resources/assets/verden_world'
D = '../../src/main/resources/data/verden_world'

def mul(c, f): return tuple(max(0, min(255, int(v * f))) for v in c)

def tile(name, color, kind, seed):
    rnd = random.Random(seed)
    img = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            f = 0.9 + 0.2 * rnd.random()
            if kind == 'bark' and x % 4 == 0: f *= 0.7
            if kind == 'stone' and (x + y * 3) % 7 == 0: f *= 0.75
            if kind == 'rope' and (x + y) % 4 == 0: f *= 0.68
            if kind == 'iron' and (x == 1 or y == 1): f *= 1.3
            if kind == 'glow': f *= 1.25 - abs(x - 7.5) / 30 - abs(y - 7.5) / 30
            img.putpixel((x, y), mul(color, f) + (255,))
    img.save(f'{A}/textures/block/{name}.png')

def flames():
    """Quatro quadros de labaredas."""
    img = Image.new('RGBA', (16, 64), (0, 0, 0, 0))
    for frame in range(4):
        rnd = random.Random(40 + frame)
        for cx, top, half in ((4, 6, 2.6), (8, 1, 3.4), (12, 5, 2.6)):
            top += rnd.randint(-1, 2)
            for y in range(max(0, top), 16):
                t = (y - top) / max(1, 15 - top)
                width = half * min(1.0, 0.2 + t * 1.3)
                sway = (rnd.random() - 0.5) * (1 - t) * 2
                for x in range(16):
                    d = abs(x + 0.5 - cx - sway) / max(width, 0.4)
                    if d > 1: continue
                    heat = t * (1 - d * 0.6)
                    color = (255, 236, 150) if heat > 0.55 else (250, 156, 40) if heat > 0.25 else (206, 70, 28)
                    img.putpixel((x, frame * 16 + y), color + (255,))
    img.save(f'{A}/textures/block/fogueira_viajante_chama.png')
    write(f'{A}/textures/block/fogueira_viajante_chama.png.mcmeta', {'animation': {'frametime': 3}})

def write(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w') as out: json.dump(data, out, indent=1)

def box(a, b, texture, rotation=None):
    faces = {}
    for face, (w, h) in {'north': (0, 1), 'south': (0, 1), 'east': (2, 1), 'west': (2, 1), 'up': (0, 2), 'down': (0, 2)}.items():
        size = [max(1, min(16, b[i] - a[i])) for i in range(3)]
        faces[face] = {'uv': [0, 0, size[w], size[h]], 'texture': '#' + texture}
    element = {'from': a, 'to': b, 'faces': faces}
    if rotation: element['rotation'] = rotation
    return element

def plane(a, b, sides, texture, rotation=None, shade=False):
    element = {'from': a, 'to': b, 'shade': shade,
               'faces': {s: {'uv': [0, 0, 16, 16], 'texture': '#' + texture} for s in sides}}
    if rotation: element['rotation'] = rotation
    return element

def model(name, textures, elements, particle):
    values = {k: f'verden_world:block/{v}' for k, v in textures.items()}
    values['particle'] = f'verden_world:block/{particle}'
    write(f'{A}/models/block/{name}.json', {'ambientocclusion': False, 'textures': values, 'elements': elements})

def drop(name, item):
    write(f'{D}/loot_table/blocks/{name}.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1,
          'entries': [{'type': 'minecraft:item', 'name': f'verden_world:{item}'}],
          'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})

def campfire():
    tile('fogueira_viajante_pedra', (128, 122, 114), 'stone', 1)
    tile('fogueira_viajante_lenha', (104, 72, 44), 'bark', 2)
    tile('fogueira_viajante_brasa', (214, 96, 34), 'glow', 3)
    tile('fogueira_viajante_cinza', (58, 52, 50), 'stone', 4)
    flames()
    stones = [([1, 0, 5], [4, 3, 8]), ([1, 0, 9], [4, 2, 12]), ([12, 0, 4], [15, 2, 7]), ([12, 0, 8], [15, 3, 11]),
              ([5, 0, 1], [8, 2, 4]), ([9, 0, 1], [12, 3, 4]), ([4, 0, 12], [7, 3, 15]), ([8, 0, 12], [11, 2, 15]),
              ([2, 0, 2], [5, 2, 5]), ([11, 0, 2], [14, 2, 5]), ([2, 0, 11], [5, 2, 14]), ([11, 0, 11], [14, 2, 14])]
    base = [box(list(a), list(b), 'stone') for a, b in stones]
    base += [box([3, 1, 6.5], [13, 3.5, 9], 'log', {'origin': [8, 2, 8], 'axis': 'y', 'angle': 45}),
             box([3, 2, 7], [13, 4.5, 9.5], 'log', {'origin': [8, 2, 8], 'axis': 'y', 'angle': -45}),
             box([7, 2.5, 4], [9, 5, 12], 'log', {'origin': [8, 3, 8], 'axis': 'x', 'angle': 22.5})]
    fire = [plane([1, 1, 8], [15, 15, 8], ('north', 'south'), 'flame', {'origin': [8, 8, 8], 'axis': 'y', 'angle': a})
            for a in (45, -45)]
    textures = {'stone': 'fogueira_viajante_pedra', 'log': 'fogueira_viajante_lenha'}
    model('fogueira_viajante', {**textures, 'ember': 'fogueira_viajante_brasa', 'flame': 'fogueira_viajante_chama'},
          base + [box([5, 0, 5], [11, 1, 11], 'ember')] + fire, 'fogueira_viajante_lenha')
    model('fogueira_viajante_apagada', {**textures, 'ash': 'fogueira_viajante_cinza'},
          base + [box([5, 0, 5], [11, 1, 11], 'ash')], 'fogueira_viajante_lenha')
    variants = {}
    for lit in ('true', 'false'):
        for facing, turn in (('south', 0), ('west', 90), ('north', 180), ('east', 270)):
            variants[f'facing={facing},lit={lit}'] = {'model': 'verden_world:block/fogueira_viajante'
                                                      + ('' if lit == 'true' else '_apagada'), 'y': turn}
    write(f'{A}/blockstates/fogueira_viajante.json', {'variants': variants})
    drop('fogueira_viajante', 'campfire_kit')

def marker():
    tile('marco_trilha_madeira', (110, 80, 50), 'bark', 5)
    tile('marco_trilha_ferro', (74, 76, 86), 'iron', 6)
    tile('marco_trilha_luz', (255, 200, 96), 'glow', 7)
    tile('marco_trilha_fita', (168, 40, 44), 'rope', 8)
    textures = {'wood': 'marco_trilha_madeira', 'iron': 'marco_trilha_ferro', 'light': 'marco_trilha_luz', 'ribbon': 'marco_trilha_fita'}

    def lamp(y):
        return [box([5.5, y, 5.5], [10.5, y + 1, 10.5], 'iron'), box([6, y + 1, 6], [10, y + 5, 10], 'light'),
                box([5.5, y + 5, 5.5], [10.5, y + 6, 10.5], 'iron'), box([7, y + 6, 7], [9, y + 7, 9], 'iron')]
    standing = [box([6, 0, 6], [10, 1, 10], 'wood'), box([7, 1, 7], [9, 7, 9], 'wood'),
                box([6.7, 4, 6.7], [9.3, 5.5, 9.3], 'ribbon'), box([9, 1, 7.6], [9.6, 4.5, 8.4], 'ribbon')] + lamp(7)
    hanging = lamp(3) + [box([7.6, 10, 7.6], [8.4, 16, 8.4], 'iron'), box([6.7, 10, 6.7], [9.3, 11, 9.3], 'ribbon')]
    model('marco_trilha', textures, standing, 'marco_trilha_madeira')
    model('marco_trilha_pendurado', textures, hanging, 'marco_trilha_madeira')
    write(f'{A}/blockstates/marco_trilha.json', {'variants': {
        'hanging=false': {'model': 'verden_world:block/marco_trilha'},
        'hanging=true': {'model': 'verden_world:block/marco_trilha_pendurado'}}})
    drop('marco_trilha', 'trail_marker')

def rope():
    tile('corda_escalada', (184, 146, 92), 'rope', 9)
    # Encostada na face sul do bloco (facing=north): duas cordas e degraus com nós.
    parts = [box([4, 0, 14], [5.5, 16, 15.5], 'rope'), box([10.5, 0, 14], [12, 16, 15.5], 'rope')]
    for y in (2, 6, 10, 14):
        parts.append(box([5.5, y, 14.2], [10.5, y + 1, 15.2], 'rope'))
        parts += [box([x, y - 0.4, 13.6], [x + 2.2, y + 1.4, 15.8], 'rope') for x in (3.6, 10.2)]
    model('corda_escalada', {'rope': 'corda_escalada'}, parts, 'corda_escalada')
    write(f'{A}/blockstates/corda_escalada.json', {'variants': {
        f'facing={facing}': {'model': 'verden_world:block/corda_escalada', 'y': turn}
        for facing, turn in (('north', 0), ('east', 90), ('south', 180), ('west', 270))}})
    write(f'{D}/loot_table/blocks/corda_escalada.json', {'type': 'minecraft:block', 'pools': []})

if __name__ == '__main__':
    campfire(); marker(); rope()
