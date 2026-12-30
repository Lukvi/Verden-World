"""Governante de Maariz, inspirado na figura do frontispício do Leviatã de Hobbes: um soberano coroado cujo
corpo é feito de muitas pessoas, com espada numa mão e báculo na outra. Rode: python3 tools/arte/maariz_governante.py"""
from criaturas import *
from flerin_rua import P, barra

OURO, ACO, VINHO = (218, 174, 70), (182, 190, 204), (124, 30, 40)
PELES = [(222, 176, 140), (176, 120, 86), (128, 84, 60), (200, 148, 112)]

def povo(f, x, y, W, H, c):
    """Cabecinhas em fileiras: o corpo do soberano é o povo."""
    if f in ('top', 'bottom'): return None
    col, fil = (x + (y // 3) % 2) // 3, y // 3
    dx, dy = (x + (y // 3) % 2) % 3, y % 3
    if dx == 2: return (70, 60, 56)
    if dy == 0: return (40, 30, 26)
    return PELES[(col * 3 + fil * 5) % 4] if dy == 1 else [(96, 70, 120), (70, 96, 90), (128, 60, 50), (80, 80, 96)][(col + fil * 3) % 4]

def governante():
    L = look((196, 142, 108), (46, 34, 30), (60, 44, 30), (110, 96, 92), (110, 96, 92), (50, 40, 44),
             ['hair_sides', 'hair_long', 'beard', 'cape'], cape=VINHO)
    fora = hidden_for(L)
    partes = [p for p in dress('governante', L) if p.name not in fora and p.parent not in fora]
    for p in partes:
        if p.name in ('body', 'right_arm', 'left_arm'): p.paint = povo
    partes += [
        P('crown', (-4.6, -10.6, -4.6), (9.2, 2.6, 9.2), 'metal', OURO, parent='head'),
        P('mantle', (-6.4, -.8, -3), (12.8, 3, 6.4), 'cloth', VINHO, parent='body', paint=barra(OURO)),
        P('hilt', (-.6, 7, -1.2), (1.2, 3, 1.2), 'metal', OURO, parent='right_arm'),
        P('guard', (-2, 9.6, -1.6), (4, 1, 2), 'metal', OURO, parent='right_arm'),
        P('blade', (-.6, 10, -16), (1.2, 2, 15), 'metal', ACO, parent='right_arm'),
        P('staff', (-.6, -12, -1.8), (1.2, 26, 1.2), 'metal', OURO, parent='left_arm'),
        P('curl', (-.6, -15, -3.8), (1.2, 4, 3.2), 'metal', OURO, parent='left_arm')]
    partes += [P(f'point{i}', (-.6, -2.4, -.6), (1.2, 2.4, 1.2), 'metal', OURO, (x, -10.4, z), parent='head')
               for i, (x, z) in enumerate([(-3.8, -3.8), (0, -4), (3.8, -3.8), (-3.8, 3.8), (3.8, 3.8)])]
    return partes

if __name__ == '__main__':
    os.makedirs(PREVIEW, exist_ok=True)
    partes = governante()
    for p in partes:
        p.uv = None
        k = 1.3
        p.origin = tuple(v * k for v in p.origin); p.size = tuple(v * k for v in p.size)
        x, y, z = p.pivot
        p.pivot = (x * k, y * k if p.parent else 24 - (24 - y) * k, z * k)
    pack(partes, 256, 256)
    img = emit('maariz_governor', partes, f'{TEX}/maariz_governor.png', 256, 256)
    draw(quads_of(partes, img, yaw=0.4, pitch=0.18), size=(520, 620)).save(f'{PREVIEW}/governante.png')
    with open('../../src/main/java/io/github/lukvi/verdenworld/client/GovernorGeometry.java', 'w') as f:
        f.write('package io.github.lukvi.verdenworld.client;\n\nimport net.minecraft.client.model.*;\n\n'
                '/** Gerado por tools/arte/maariz_governante.py. Não edite à mão. */\n'
                f'final class GovernorGeometry {{\n{java_method("governor", partes, 256, 256)}}}\n')
