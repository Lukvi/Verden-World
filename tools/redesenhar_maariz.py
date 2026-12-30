#!/usr/bin/env python3
"""Redesenha a costa de Maariz a partir do mapa do dono (docs/mapas/maariz.png).
Só altera os rasters perto da ilha. Rode uma vez sobre os rasters originais."""
import numpy as np
from PIL import Image
from scipy import ndimage as nd

M = 'src/main/resources/verden_world/maps/'
img = np.array(Image.open('docs/mapas/maariz.png').convert('RGB')).astype(int)
land = (img[..., 0] - img[..., 2]) > 12
land = nd.binary_closing(land, iterations=3)
# tira navios e enfeites; fecha os buracos dos nomes, mas mantém o lago
lab, n = nd.label(land)
land = np.isin(lab, 1 + np.flatnonzero(nd.sum(land, lab, range(1, n + 1)) > 900))
holes, n = nd.label(~land)
land |= np.isin(holes, 1 + np.flatnonzero(nd.sum(~land, holes, range(1, n + 1)) < 2500))

land[425:495, 485:565] = False  # navio desenhado no golfo
S, X0, Y0 = 0.183, 1175 - 180 * 0.183, 350.0
sdf = np.array(Image.open(M + 'sdf.png')).astype(np.int32)
old = sdf > 32768
lab, _ = nd.label(old)
antiga = lab == lab[420, 1285]
h, w = old.shape
yy, xx = np.mgrid[0:h, 0:w]
ix = np.round((xx - X0) / S).astype(int); iy = np.round((yy - Y0) / S).astype(int)
dentro = (ix >= 0) & (iy >= 0) & (ix < land.shape[1]) & (iy < land.shape[0])
nova = np.zeros_like(old); nova[dentro] = land[iy[dentro], ix[dentro]]
outras = old & ~antiga
assert not (nova & outras).any(), 'a ilha nova encostaria em outra terra'
mask = outras | nova
signed = np.where(mask, nd.distance_transform_edt(mask) - .5, .5 - nd.distance_transform_edt(~mask))
perto = nd.distance_transform_edt(~(antiga | nova)) <= nd.distance_transform_edt(~outras)
troca = perto | antiga | nova
novo = np.clip(32768 + signed * 512, 0, 65535).astype(np.int32)
Image.fromarray(np.where(troca, novo, sdf).astype(np.uint16)).save(M + 'sdf.png')
# terra nova herda o relevo e o bioma da terra antiga mais próxima
_, (ny, nx) = nd.distance_transform_edt(~antiga, return_indices=True)
ganhou, perdeu = nova & ~old, antiga & ~nova
for nome in ('height', 'rough', 'biome', 'cold'):
    im = Image.open(M + nome + '.png'); a = np.array(im)
    a[ganhou] = a[ny[ganhou], nx[ganhou]]
    if nome == 'biome': a[perdeu] = 0
    out = Image.fromarray(a, im.mode) if im.mode != 'I;16' else Image.fromarray(a)
    if im.mode == 'P': out.putpalette(im.getpalette())
    out.save(M + nome + '.png')

# povoados: posição de cada nome no mapa
def mundo(px, py): return int(round((X0 + px * S - 742) * 400)), int(round((Y0 + py * S - 503) * 400))
povos = [('tortuga', 'Tortuga', 'vila-porto', 340, 268), ('barba_douro', "Barba D'Ouro", 'vila', 775, 228),
         ('manari', 'Manari', 'vila', 1085, 415), ('bahabas', 'Bahabas', 'vila', 810, 455),
         ('sodom', 'Sodom', 'vila', 872, 774)]
linhas = open(M + 'locations.txt', encoding='utf-8').read().rstrip('\n').split('\n')
for i, l in enumerate(linhas):
    f = l.split('|')
    if f[0] == 'maariz':   # a cidade rica passa a ser Sancarib
        x, z = mundo(455, 633); f[1] = 'Sancarib'; f[4], f[5] = str(x), str(z); linhas[i] = '|'.join(f)
for id_, nome, tipo, px, py in povos:
    x, z = mundo(px, py)
    linhas.append(f'{id_}|{nome}|{tipo}|Maariz|{x}|{z}|150|90|CANON|0')
open(M + 'locations.txt', 'w', encoding='utf-8').write('\n'.join(linhas) + '\n')
print('terra nova', int(ganhou.sum()), 'virou mar', int(perdeu.sum()))
