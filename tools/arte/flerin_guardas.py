"""Aventureiros contratados pela caravana (não são guardas do reino). Rode: python3 tools/arte/flerin_guardas.py"""
from criaturas import *
from flerin_rua import P, barra, CORES

COURO, FERRO, MADEIRA = (104, 66, 38), (176, 182, 192), (112, 72, 40)

def base(nome, L):
    fora = hidden_for(L)
    return [p for p in dress(nome, L) if p.name not in fora and p.parent not in fora]

def espadachim():
    L = look((196, 138, 100), (92, 46, 26), (60, 100, 70), COURO, (128, 112, 88), (70, 60, 50),
             ['hair_sides', 'beard', 'satchel'])
    return base('guard_sword', L) + [
        P('bandana', (-4.5, -8.8, -4.5), (9, 2.2, 9), 'cloth', CORES[0], parent='head'),
        P('pauldron', (-3.6, -2.8, -2.6), (5, 3.4, 5.2), 'leather', (80, 50, 30), parent='right_arm'),
        P('grip', (-.6, 7.5, -1), (1.2, 2.5, 1.2), 'leather', (60, 38, 22), parent='right_arm'),
        P('crossguard', (-1.8, 9.6, -1.4), (3.6, 1, 2), 'metal', (200, 164, 70), parent='right_arm'),
        P('blade', (-.5, 9.8, -13), (1, 1.6, 12), 'metal', FERRO, parent='right_arm'),
        P('shield', (.8, 1, -4), (1.2, 10, 8), 'wood', (130, 86, 46), parent='left_arm',
          paint=lambda f, x, y, W, H, c: FERRO if min(x, y, W - 1 - x, H - 1 - y) < 2
          else (CORES[2] if abs(x - W / 2) < 2 or abs(y - H / 2) < 2 else None))]

def lanceira():
    L = look((214, 162, 126), (40, 26, 22), (80, 60, 40), CORES[2], (170, 150, 112), (84, 64, 46),
             ['hair_sides', 'hair_long', 'cape', 'collar', 'satchel'], cape=(72, 88, 58), female=True)
    return base('guard_spear', L) + [
        P('headband', (-4.6, -7.4, -4.6), (9.2, 1.2, 9.2), 'leather', COURO, parent='head'),
        P('bracer', (-2.3, 4, -2.3), (4.6, 4, 4.6), 'leather', COURO, parent='right_arm'),
        P('shaft', (-.6, -10, -1.8), (1.2, 26, 1.2), 'wood', MADEIRA, parent='right_arm'),
        P('tip', (-1, -15, -1.7), (2, 5, 1), 'metal', FERRO, parent='right_arm'),
        P('tassel', (-1.2, -10, -2), (2.4, 2, 1.6), 'cloth', CORES[0], parent='right_arm')]

if __name__ == '__main__':
    os.makedirs(PREVIEW, exist_ok=True)
    metodos, folha = '', Image.new('RGBA', (900, 500))
    for i, (metodo, arq, partes) in enumerate((('sword', 'guard_sword', espadachim()), ('spear', 'guard_spear', lanceira()))):
        for p in partes: p.uv = None
        pack(partes, 256, 256)
        img = emit(arq, partes, f'{TEX}/{arq}.png', 256, 256)
        folha.paste(draw(quads_of(partes, img, yaw=0.55, pitch=0.2), size=(450, 500)), (i * 450, 0))
        metodos += java_method(metodo, partes, 256, 256)
    folha.save(f'{PREVIEW}/guardas.png')
    with open('../../src/main/java/io/github/lukvi/verdenworld/client/GuardGeometry.java', 'w') as f:
        f.write('package io.github.lukvi.verdenworld.client;\n\nimport net.minecraft.client.model.*;\n\n'
                '/** Gerado por tools/arte/flerin_guardas.py. Não edite à mão. */\n'
                f'final class GuardGeometry {{\n{metodos}}}\n')
