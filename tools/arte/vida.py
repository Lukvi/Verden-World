"""Aves e borboletas do ar livre, no padrão de flerin_aves.py. Rode: python3 tools/arte/vida.py"""
from criaturas import *

def P(name, origin, size, color, pivot=(0, 0, 0), rot=(0, 0, 0), parent=None, paint=None):
    return Part(name, origin, size, ('fur', color), parent, pivot, rot, None, paint)

def olho(f, x, y, W, H, c):
    if f in ('left', 'right') and y in (1, 2) and x in (W // 2 - 1, W // 2): return (24, 18, 22) if not (x == W // 2 - 1 and y == 1) else (240, 240, 240)

def ponta(cor, inicio=.62):
    """Ponta da asa em outra cor, com penas recortadas."""
    def f(face, x, y, W, H, c):
        if face in ('top', 'bottom'):
            d = x / max(1, W - 1)
            d = 1 - d if f.direita else d
            if d > inicio: return mul(cor, 1.0 if y % 3 else .8)
    return f

def ave(corpo, peito, asa, extremo, bico, envergadura, compr, cauda):
    def barriga(face, x, y, W, H, c):
        if face == 'bottom' or (face in ('left', 'right', 'front') and y >= H // 2): return mul(peito, 1.02 - .02 * (y % 3))
    parts = [P('body', (-1.5, -1.5, -compr / 2), (3, 3, compr), corpo, (0, 20, 0), paint=barriga),
             P('head', (-1.5, -2, -2.4), (3, 3, 3), corpo, (0, 19.4, -compr / 2 + .4), paint=olho),
             P('beak', (-.5, -.6, -3.6), (1, 1, 1.4), bico, parent='head'),
             P('tail', (-1.5, -.5, 0), (3, 1, cauda), asa, (0, 19.6, compr / 2), (.15, 0, 0))]
    for lado, s in (('r', -1), ('l', 1)):
        paint = ponta(extremo); paint.direita = s < 0
        parts.append(P(f'wing_{lado}', (-envergadura if s < 0 else 0, -.25, -1.8), (envergadura, .5, 3.4), asa,
                       (1.5 * s, 19.2, -.4), (0, -.12 * s, -.5 * s), paint=paint))
    return parts

def borboleta(cor, borda, ponto):
    def asas(direita, grande):
        def f(face, x, y, W, H, c):
            if face not in ('top', 'bottom'): return (0, 0, 0, 0)
            d = x / max(1, W - 1); d = 1 - d if direita else d      # 0 no corpo, 1 na ponta
            t = y / max(1, H - 1)
            meio = .5 if grande else .42
            r = ((d - .45) / .62) ** 2 + ((t - meio) / .56) ** 2
            if r > 1 or (d < .12 and abs(t - .5) > .3): return (0, 0, 0, 0)
            if r > .62: return ponto if (x + y) % 4 == 0 else borda
            if (d - .66) ** 2 + (t - meio) ** 2 < .018: return ponto
            if abs(t - meio - (d - .1) * (.35 if grande else -.3)) < .06: return borda
            return mul(cor, 1.18 - .34 * d)
        return f
    corpo = (48, 34, 40)
    parts = [P('body', (-.5, -.5, -2), (1, 1, 4), corpo, (0, 20, 0)),
             P('head', (-.75, -.75, -1.4), (1.5, 1.5, 1.4), corpo, (0, 19.8, -2))]
    for lado, s in (('r', -1), ('l', 1)):
        parts.append(P(f'antenna_{lado}', (-.25, -2.4, -.25), (.5, 2.4, .5), corpo, (.4 * s, -.4, -1), (.5, 0, .4 * s), 'head'))
        for nome, z, larg, prof, grande in (('wing', -3.6, 5, 4, True), ('hind', .1, 4, 3, False)):
            parts.append(P(f'{nome}_{lado}', (-larg if s < 0 else 0, -.1, z), (larg, .2, prof), cor,
                           (.4 * s, 19.5, 0), (0, 0, -.6 * s), paint=asas(s < 0, grande)))
    return parts

VIDA = {
    'sabia':    ave((126, 92, 64), (226, 122, 52), (96, 70, 52), (58, 42, 34), (236, 180, 60), 6, 5, 4),
    'azulao':   ave((52, 100, 178), (150, 190, 232), (40, 78, 150), (22, 34, 76), (60, 56, 62), 6, 5, 4),
    'canario':  ave((240, 196, 52), (255, 228, 120), (214, 158, 36), (86, 66, 34), (226, 130, 50), 5, 4, 3),
    'gaivota':  ave((238, 240, 242), (252, 252, 250), (170, 180, 194), (40, 42, 52), (240, 184, 44), 10, 7, 3),
    'borboleta_dourada': borboleta((250, 164, 34), (52, 28, 22), (255, 240, 200)),
    'borboleta_azul':    borboleta((72, 168, 242), (20, 30, 76), (210, 240, 255)),
    'borboleta_ipe':     borboleta((246, 134, 188), (110, 34, 92), (255, 236, 244)),
}

def gerar():
    os.makedirs(f'{TEX}/vida', exist_ok=True)
    metodos = []
    from agua import AGUA
    for nome, partes in {**VIDA, **AGUA}.items():
        pack(partes, 64, 64)
        paint_texture(nome, partes, 64, 64).save(f'{TEX}/vida/{nome}.png')
        metodos.append(java_method(nome, partes, 64, 64))
    with open(f'{CLIENT}/LifeGeometry.java', 'w') as f:
        f.write('package io.github.lukvi.verdenworld.client;\n\nimport net.minecraft.client.model.*;\n\n'
                '/** Gerado por tools/arte/vida.py. Não edite à mão. */\n'
                'final class LifeGeometry {\n' + '\n'.join(metodos) + '}\n')

if __name__ == '__main__':
    gerar()
