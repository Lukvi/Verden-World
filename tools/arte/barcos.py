"""Barco à vela e navio mercante. Rode: python3 tools/arte/barcos.py"""
import os
from criaturas import *
from carroca import P, tabuas, amarra, classe, MADEIRA, ESCURA, FERRO, SACO, OURO

PANO = (226, 216, 190)

def costura(f, x, y, W, H, c):
    if y % 8 == 0 or x % 12 == 0: return mul(c, .86)

def casco(meia, frente, tras, altura):
    """Fundo, amuradas, popa e proa em degraus. Frente = -Z; a linha d'água fica em y = 24."""
    base = 24
    comp = frente + tras
    partes = [P('keel', (-meia + 2, base - 3, -frente), (2 * meia - 4, 3, comp), 'wood', ESCURA, paint=tabuas),
              P('deck', (-meia, base - 5, -frente), (2 * meia, 2, comp), 'wood', MADEIRA, paint=tabuas),
              P('wall_r', (-meia - 2, base - 5 - altura, -frente), (2, altura + 2, comp), 'wood', ESCURA, paint=tabuas),
              P('wall_l', (meia, base - 5 - altura, -frente), (2, altura + 2, comp), 'wood', ESCURA, paint=tabuas),
              P('stern', (-meia, base - 8 - altura, tras - 2), (2 * meia, altura + 5, 3), 'wood', ESCURA, paint=tabuas)]
    largura, z = meia, -frente
    for i in range(3):
        largura = round(largura * .68)
        z -= 5
        partes.append(P(f'bow_{i}', (-largura, base - 5 - altura, z), (2 * largura, altura + 4 - i, 5),
                        'wood', ESCURA, paint=tabuas))
    partes += [P('rudder', (-1, base - 8, tras + 1), (2, 9, 5), 'wood', MADEIRA),
               P('tiller', (-1, base - 10 - altura, tras - 7), (2, 2, 10), 'wood', MADEIRA)]
    return partes

def mastro(nome, z, altura, meia_vela, alt_vela):
    topo = 19 - altura
    return [P(f'{nome}', (-1, topo, z), (2, altura, 2), 'wood', MADEIRA),
            P(f'{nome}_yard', (-meia_vela - 1, topo + 3, z - 1), (2 * meia_vela + 2, 2, 2), 'wood', ESCURA),
            P(f'{nome}_sail', (-meia_vela, topo + 5, z - 1.5), (2 * meia_vela, alt_vela, 1), 'cloth', PANO, paint=costura),
            P(f'{nome}_flag', (-.5, topo - 4, z), (1, 4, 9), 'cloth', (146, 62, 52))]

def veleiro():
    return casco(10, 14, 14, 6) + mastro('mast', -3, 44, 13, 26)

def navio():
    partes = casco(19, 30, 30, 10) + mastro('mast', -16, 70, 22, 40) + mastro('mizzen', 10, 58, 18, 32)
    partes += [P('cabin', (-14, 7, 17), (28, 12, 11), 'wood', MADEIRA, paint=tabuas),
               P('cabin_roof', (-15, 5, 16), (30, 2, 13), 'wood', ESCURA, paint=tabuas),
               P('rail_gold', (-14, 8, 16.5), (28, 1, 1), 'metal', OURO)]
    for i, (x, z) in enumerate(((-15, -8), (-15, 1), (8, -6), (7, 3))):
        partes.append(P(f'crate_{i}', (x, 12, z), (8, 7, 7), 'wood' if i % 2 else 'cloth',
                        MADEIRA if i % 2 else SACO, paint=amarra))
    return partes

if __name__ == '__main__':
    os.makedirs(PREVIEW, exist_ok=True)
    for nome, metodo, arquivo, partes, lado in (
            ('SailingBoatGeometry', 'sailingBoat', 'sailing_boat', veleiro(), 256),
            ('MerchantShipGeometry', 'merchantShip', 'merchant_ship', navio(), 512)):
        pack(partes, lado, lado)
        img = emit(arquivo, partes, f'{TEX}/{arquivo}.png', lado, lado)
        draw(quads_of(partes, img, yaw=0.9, pitch=0.3), size=(640, 560)).save(f'{PREVIEW}/{arquivo}.png')
        classe(nome, metodo, partes, lado, lado)
