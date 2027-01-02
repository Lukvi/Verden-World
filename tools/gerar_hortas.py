"""Gera texturas, modelos, saques e receitas das hortas. Rode da raiz do repositório."""
import json, os, random
from PIL import Image, ImageDraw

A = 'src/main/resources/assets/verden_world/'
D = 'src/main/resources/data/'
LEAF, DARK = (72, 140, 56, 255), (44, 96, 40, 255)
# cor do fruto, e se ele aparece pendurado (True) ou saindo da terra (False)
CROPS = {'nabo': ((228, 222, 232), False), 'morango': ((206, 36, 52), True), 'cebola': ((196, 142, 74), False),
         'pimenta': ((214, 52, 24), True), 'inhame': ((140, 96, 66), False)}


def write(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w') as f:
        json.dump(data, f, indent=2, ensure_ascii=False)
        f.write('\n')


def png(path, im):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    im.save(path)


def stage(name, n, color, hanging):
    rng = random.Random(name)
    im = Image.new('RGBA', (16, 16))
    d = ImageDraw.Draw(im)
    height = [3, 6, 9, 11][n]
    for x in (2, 6, 10, 13):
        top = 15 - height + rng.randint(-1, 1)
        d.line([x, 15, x, top], fill=DARK)
        for y in range(top, 15, 3):
            d.line([x - 1, y, x - 1, y + 1], fill=LEAF)
            d.line([x + 1, y + 1, x + 1, y + 2], fill=LEAF)
        if n == 3:
            if hanging:
                y = rng.randint(top + 2, 11)
                d.rectangle([x - 1, y, x, y + (2 if name == 'pimenta' else 1)], fill=color + (255,))
                d.point([x - 1, y - 1], fill=DARK)
            else:
                d.rectangle([x - 1, 13, x, 15], fill=color + (255,))
                d.point([x - 1, 12], fill=color + (255,))
    return im


def icon(name, color):
    im = Image.new('RGBA', (16, 16))
    d = ImageDraw.Draw(im)
    c, shade = color + (255,), tuple(int(v * 0.65) for v in color) + (255,)
    light = tuple(min(255, v + 55) for v in color) + (255,)
    if name == 'morango':
        d.polygon([(3, 5), (12, 5), (13, 8), (8, 14), (7, 14), (2, 8)], fill=c, outline=shade)
        for p in ((5, 7), (8, 8), (10, 7), (6, 10), (9, 11)):
            d.point(p, fill=(250, 220, 120, 255))
        d.polygon([(4, 5), (7, 2), (8, 4), (10, 2), (11, 5)], fill=LEAF)
    elif name == 'pimenta':
        d.polygon([(10, 4), (12, 6), (9, 11), (4, 14), (3, 13), (7, 9), (8, 5)], fill=c, outline=shade)
        d.line([10, 4, 12, 2], fill=DARK, width=2)
        d.point((9, 6), fill=light)
    elif name == 'inhame':
        d.ellipse([2, 6, 13, 13], fill=c, outline=shade)
        for p in ((5, 8), (9, 10), (11, 8), (6, 11)):
            d.point(p, fill=shade)
        d.line([12, 7, 14, 4], fill=DARK)
    else:
        d.ellipse([3, 5, 12, 14], fill=c, outline=shade)
        d.point((5, 8), fill=light)
        if name == 'nabo':
            d.rectangle([4, 5, 11, 7], fill=(150, 80, 150, 255))
        d.polygon([(7, 5), (4, 1), (7, 3), (8, 1), (9, 3), (11, 2), (8, 5)], fill=LEAF)
    return im


def bowl(fill):
    im = Image.new('RGBA', (16, 16))
    d = ImageDraw.Draw(im)
    d.pieslice([1, 2, 14, 14], 0, 180, fill=(120, 82, 44, 255), outline=(78, 52, 28, 255))
    d.ellipse([1, 5, 14, 10], fill=fill, outline=(78, 52, 28, 255))
    for p, col in (((5, 7), (228, 222, 232)), ((9, 8), (196, 142, 74)), ((11, 7), (140, 96, 66)), ((7, 8), (80, 150, 60))):
        d.rectangle([p[0], p[1], p[0] + 1, p[1]], fill=col + (255,))
    return im


def pie():
    im = Image.new('RGBA', (16, 16))
    d = ImageDraw.Draw(im)
    d.ellipse([1, 5, 14, 13], fill=(196, 140, 70, 255), outline=(120, 80, 40, 255))
    d.ellipse([3, 6, 12, 10], fill=(206, 36, 52, 255))
    for p in ((5, 7), (8, 9), (10, 7)):
        d.rectangle([p[0], p[1], p[0] + 1, p[1]], fill=(240, 110, 120, 255))
    return im


def item_model(name):
    write(A + f'models/item/{name}.json', {'parent': 'minecraft:item/generated',
                                          'textures': {'layer0': f'verden_world:item/{name}'}})


def main():
    for name, (color, hanging) in CROPS.items():
        block = name + '_plantado'
        for n in range(4):
            png(A + f'textures/block/{block}_{n}.png', stage(name, n, color, hanging))
            write(A + f'models/block/{block}_{n}.json', {'parent': 'minecraft:block/crop',
                                                        'textures': {'crop': f'verden_world:block/{block}_{n}'}})
        write(A + f'blockstates/{block}.json', {'variants': {
            f'age={age}': {'model': f'verden_world:block/{block}_{[0, 0, 1, 1, 2, 2, 2, 3][age]}'} for age in range(8)}})
        png(A + f'textures/item/{name}.png', icon(name, color))
        item_model(name)
        mature = {'condition': 'minecraft:block_state_property', 'block': f'verden_world:{block}',
                  'properties': {'age': '7'}}
        write(D + f'verden_world/loot_table/blocks/{block}.json', {'type': 'minecraft:block', 'pools': [
            {'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': f'verden_world:{name}'}]},
            {'rolls': 1, 'conditions': [mature], 'entries': [{'type': 'minecraft:item', 'name': f'verden_world:{name}',
             'functions': [{'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': 1, 'max': 3}}]}]}]})
    png(A + 'textures/item/sopa_da_horta.png', bowl((214, 150, 70, 255)))
    png(A + 'textures/item/torta_de_morango.png', pie())
    item_model('sopa_da_horta')
    item_model('torta_de_morango')
    for result, items in (('sopa_da_horta', ['verden_world:nabo', 'verden_world:cebola', 'verden_world:inhame', 'minecraft:bowl']),
                          ('torta_de_morango', ['verden_world:morango'] * 3 + ['minecraft:wheat', 'minecraft:sugar'])):
        write(D + f'verden_world/recipe/{result}.json', {'type': 'minecraft:crafting_shapeless', 'category': 'food',
              'ingredients': [{'item': i} for i in items], 'result': {'id': f'verden_world:{result}', 'count': 1}})
    for tag in ('crops', 'maintains_farmland'):
        path = D + f'minecraft/tags/block/{tag}.json'
        values = json.load(open(path))['values'] if os.path.exists(path) else []
        values += [v for v in (f'verden_world:{n}_plantado' for n in CROPS) if v not in values]
        write(path, {'replace': False, 'values': values})
    names = {'nabo': ('Nabo', 'Turnip'), 'morango': ('Morango', 'Strawberry'), 'cebola': ('Cebola', 'Onion'),
             'pimenta': ('Pimenta', 'Chili'), 'inhame': ('Inhame', 'Yam'),
             'sopa_da_horta': ('Sopa da Horta', 'Garden Soup'), 'torta_de_morango': ('Torta de Morango', 'Strawberry Pie')}
    for i, lang in enumerate(('pt_br', 'en_us')):
        path = A + f'lang/{lang}.json'
        text = open(path).read().rstrip()
        add = {f'item.verden_world.{k}': v[i] for k, v in names.items()}
        add.update({f'block.verden_world.{k}_plantado': names[k][i] for k in CROPS})
        add = {k: v for k, v in add.items() if f'"{k}"' not in text}
        if add:
            body = ',\n'.join(f'  {json.dumps(k)}: {json.dumps(v, ensure_ascii=False)}' for k, v in add.items())
            open(path, 'w').write(text[:-1].rstrip() + ',\n' + body + '\n}\n')
        json.load(open(path))


main()
