"""Balão de passeio. Rode: python3 tools/arte/balao.py"""
import os
from criaturas import *
from carroca import P, tabuas, classe, MADEIRA, ESCURA, OURO

VERMELHO, CREME = (168, 58, 48), (232, 218, 184)

def gomos(f, x, y, W, H, c):
    if (x // 8) % 2: return CREME

def balao():
    partes = [P('floor', (-12, 21, -12), (24, 3, 24), 'wood', ESCURA, paint=tabuas),
              P('wall_n', (-12, 11, -12), (24, 10, 2), 'wood', MADEIRA, paint=tabuas),
              P('wall_s', (-12, 11, 10), (24, 10, 2), 'wood', MADEIRA, paint=tabuas),
              P('wall_w', (-12, 11, -10), (2, 10, 20), 'wood', MADEIRA, paint=tabuas),
              P('wall_e', (10, 11, -10), (2, 10, 20), 'wood', MADEIRA, paint=tabuas)]
    for i, (x, z) in enumerate(((-12, -12), (10, -12), (-12, 10), (10, 10))):
        partes.append(P(f'rope_{i}', (x + .5, -30, z + .5), (1, 41, 1), 'wood', ESCURA))
    partes.append(P('burner', (-3, -26, -3), (6, 5, 6), 'metal', OURO))
    for i, (y, h, meia) in enumerate(((-38, 8, 14), (-52, 14, 26), (-78, 26, 32), (-92, 14, 26), (-100, 8, 15))):
        partes.append(P(f'envelope_{i}', (-meia, y, -meia), (2 * meia, h, 2 * meia), 'cloth', VERMELHO, paint=gomos))
    return partes

if __name__ == '__main__':
    os.makedirs(PREVIEW, exist_ok=True)
    partes = balao()
    pack(partes, 512, 512)
    img = emit('balloon', partes, f'{TEX}/balloon.png', 512, 512)
    draw(quads_of(partes, img, yaw=0.7, pitch=0.2), size=(480, 640)).save(f'{PREVIEW}/balao.png')
    classe('BalloonGeometry', 'balloon', partes, 512, 512)
