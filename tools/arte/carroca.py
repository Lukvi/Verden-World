"""Carroça de carga e blocos da estrada pavimentada. Rode: python3 tools/arte/carroca.py"""
import os, math, random
from criaturas import *

MADEIRA, ESCURA, FERRO, SACO, CORDA = (150, 104, 62), (102, 68, 40), (92, 94, 100), (188, 164, 118), (112, 84, 48)

def P(name, origin, size, kind, color, pivot=(0, 0, 0), rot=(0, 0, 0), parent=None, paint=None):
    return Part(name, origin, size, (kind, color), parent, pivot, rot, None, paint)

def tabuas(f, x, y, W, H, c):
    passo = x if f in ('top', 'bottom') else y
    if passo % 6 == 0: return mul(c, .68)

def amarra(f, x, y, W, H, c):
    if x % 9 in (4, 5): return CORDA

# Frente do modelo = -Z; y cresce para baixo e o chão fica em y = 24.
def carroca():
    partes = [P('bed', (-9, 0, -14), (18, 2, 28), 'wood', MADEIRA, (0, 11, 0), paint=tabuas),
              P('side_r', (-10, -6, -14), (2, 7, 28), 'wood', MADEIRA, (0, 11, 0), paint=tabuas),
              P('side_l', (8, -6, -14), (2, 7, 28), 'wood', MADEIRA, (0, 11, 0), paint=tabuas),
              P('front', (-8, -6, -14), (16, 6, 2), 'wood', MADEIRA, (0, 11, 0), paint=tabuas),
              P('tailboard', (-8, -5, 12), (16, 5, 2), 'wood', ESCURA, (0, 11, 0), paint=tabuas),
              P('axle', (-12, -1, -1), (24, 2, 2), 'metal', FERRO, (0, 15, 2))]
    for i, (x, z) in enumerate(((-10.5, -14.5), (8.5, -14.5), (-10.5, 12.5), (8.5, 12.5))):
        partes.append(P(f'post_{i}', (x, -8, z), (2, 10, 2), 'wood', ESCURA, (0, 11, 0)))
    # Rodas de raios: o cubo é o pai e gira levando aro e raios.
    for lado, x in (('r', -12.5), ('l', 12.5)):
        roda = f'wheel_{lado}'
        partes.append(P(roda, (-1.5, -2, -2), (3, 4, 4), 'metal', FERRO, (x, 15, 2)))
        for k in range(8):
            partes.append(P(f'rim_{lado}{k}', (-1, -9, -3.7), (2, 2, 7.4), 'wood', ESCURA,
                            rot=(k * math.pi / 4, 0, 0), parent=roda))
        for k in range(4):
            partes.append(P(f'spoke_{lado}{k}', (-.5, -7.5, -.7), (1, 15, 1.4), 'wood', MADEIRA,
                            rot=(k * math.pi / 4, 0, 0), parent=roda))
    # Varais: um só grupo, que encosta no chão quando a carroça está solta.
    partes.append(P('shafts', (-9, -1, -1), (18, 2, 2), 'wood', ESCURA, (0, 12, -14)))
    partes += [P('shaft_r', (-8, -1, -20), (2, 2, 20), 'wood', MADEIRA, parent='shafts'),
               P('shaft_l', (6, -1, -20), (2, 2, 20), 'wood', MADEIRA, parent='shafts'),
               P('tip_r', (-8.3, -1.3, -22), (2.6, 2.6, 2), 'metal', FERRO, parent='shafts'),
               P('tip_l', (5.7, -1.3, -22), (2.6, 2.6, 2), 'metal', FERRO, parent='shafts')]
    # Carga: aparece só quando há itens no baú.
    partes.append(P('cargo', (-7, -6, -10), (7, 6, 8), 'wood', ESCURA, (0, 11, 0), paint=amarra))
    partes += [P('sack_a', (1, -5, -9), (6, 5, 6), 'cloth', SACO, parent='cargo', paint=amarra),
               P('sack_b', (-6, -5, 1), (7, 5, 7), 'cloth', SACO, parent='cargo', paint=amarra),
               P('roll', (1, -4, 0), (5, 4, 10), 'cloth', (146, 62, 52), parent='cargo', paint=amarra)]
    return partes

def pedra(nome, sulco):
    rnd = random.Random(nome)
    img = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            linha = y // 4
            px = (x + linha * 3) % 16
            junta = y % 4 == 0 or px % 5 == 0
            tom = 0.9 + 0.2 * random.Random(f'{linha}/{px // 5}').random() + 0.06 * rnd.random()
            cor = (104, 92, 76) if junta else mul((142, 136, 124), tom)
            if sulco and 5 <= x <= 10:
                cor = mul(cor, 0.74 if x in (5, 10) else 0.84)
            img.putpixel((x, y), tuple(cor) + (255,))
    destino = f'{ROOT}/src/main/resources/assets/verden_world/textures/block/{nome}.png'
    img.save(destino)

if __name__ == '__main__':
    os.makedirs(PREVIEW, exist_ok=True)
    partes = carroca()
    pack(partes, 256, 128)
    img = emit('cargo_cart', partes, f'{TEX}/cargo_cart.png', 256, 128)
    draw(quads_of(partes, img, yaw=1.0, pitch=0.3), size=(640, 480)).save(f'{PREVIEW}/carroca.png')
    pedra('estrada_pavimento', False)
    pedra('estrada_sulco', True)
    with open(f'{ROOT}/src/main/java/io/github/lukvi/verdenworld/client/CartGeometry.java', 'w') as f:
        f.write('package io.github.lukvi.verdenworld.client;\n\nimport net.minecraft.client.model.*;\n\n'
                '/** Gerado por tools/arte/carroca.py. Não edite à mão. */\n'
                f'final class CartGeometry {{\n{java_method("cart", partes, 256, 128)}}}\n')
