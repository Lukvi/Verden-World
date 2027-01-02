"""Oon, Maroon e a fusão, a partir das ilustrações do autor. Desenhados no dobro do tamanho (o jogo reduz à
metade), para ter o dobro de detalhe. Rode: python3 tools/arte/maariz_chefe.py"""
import math
from criaturas import *
from flerin_rua import P

PRATA, ESCURO, LUZ, FOSCO = (122, 120, 122), (58, 58, 66), (196, 196, 200), (88, 86, 90)
OURO, AZUL, PELE, CABELO = (178, 146, 78), (36, 48, 68), (172, 120, 88), (28, 24, 28)

def tom(c, f, x, y, W, H, brilho=1.0):
    """Sombreado liso: topo claro, base escura e um fio de reflexo na lateral esquerda."""
    k = {'top': 1.22, 'bottom': .62, 'back': .82, 'left': .9, 'right': .78}.get(f, 1.0)
    k *= 1.12 - .26 * y / max(1, H - 1)
    if W >= 4 and f not in ('top', 'bottom'):
        if x == 1: k *= 1.0 + .42 * brilho
        elif x == W - 1: k *= .68
    return mul(c, k)

def M(nome, origem, tam, cor=PRATA, pivo=(0, 0, 0), rot=(0, 0, 0), pai=None, brilho=1.0, paint=None):
    base = lambda f, x, y, W, H, c: tom(cor, f, x, y, W, H, brilho)
    if paint:
        antes = base
        base = lambda f, x, y, W, H, c: paint(f, x, y, W, H, c) or antes(f, x, y, W, H, c)
    return P(nome, origem, tam, 'metal', cor, pivo, rot, pai, base)

def corrente(nome, pivo, yaw, curvas, comps, larg, fim, cor, pai=None, esp=1.0, torce=0.0):
    """Cadeia de gomos curvos: cada um herda o anterior e acrescenta a sua curva."""
    partes, anterior, n = [], pai, len(curvas)
    for k, (curva, comp) in enumerate(zip(curvas, comps)):
        w = larg + (fim - larg) * k / max(1, n - 1)
        nome_k = f'{nome}_{k}'
        partes.append(M(nome_k, (-w / 2, -.4, -w * esp / 2), (w, comp + .8, w * esp), cor,
                        pivo if k == 0 else (0, comps[k - 1] - .2, 0),
                        (curva, yaw if k == 0 else 0, torce * (1 if k % 2 else -1)), anterior, 1.3))
        anterior = nome_k
    return partes

def rosto(pele, olhos, sombra, boca, barba=None, metade=None):
    """Rosto em 24x28 pixels. metade = cor de metal para a fusão (lado esquerdo do desenho)."""
    def f(face, x, y, W, H, c):
        if face != 'front': return None
        p = metade if metade and x >= W // 2 else pele
        u, v, d = x / (W - 1), y / (H - 1), abs(x - (W - 1) / 2) / (W / 2)
        k = 1.08 - .3 * d * d - .08 * v
        if v < .10: return None
        if .34 <= v < .41 and .14 < d < .78: return mul(sombra, 1.0 if v < .38 else 1.25)
        if .31 <= v < .34 and .3 < d < .7: return mul(sombra, 1.1)
        if .41 <= v < .52 and .2 < d < .66:
            if olhos[0] > 220: return olhos
            if .34 < d < .50: return olhos if v > .44 else mul(sombra, .8)
            return (222, 216, 208) if v > .44 else mul(p, k * .72)
        if .52 <= v < .57 and .2 < d < .62: return mul(p, k * .82)
        if .44 <= v < .68 and d < .09: return mul(p, k * 1.14)
        if .64 <= v < .69 and .09 <= d < .22: return mul(p, k * .7)
        if .78 <= v < .82 and d < .36: return mul(boca, .8)
        if .82 <= v < .86 and d < .26: return boca
        if barba and v > .72 and not (.78 <= v < .86 and d < .36): return mul(barba, 1.0 if (x + y) % 2 else 1.18) if v > .84 or d > .45 else mul(p, k * .8)
        if v > .6 and d > .55: return mul(p, k * .84)
        return mul(p, k)
    return f

def figura(i, x, y, z, pose, pai):
    """Uma pessoa em relevo: cabeça grande e clara, tronco, braços erguidos e pernas dobradas."""
    n = f'gente{i}'
    b = 1 if pose % 2 else -1
    return [M(n, (-1.2, 0, -.8), (2.4, 3.8, 1.6), PRATA, (x, y, z), (0, 0, b * (.12 + .1 * (pose % 3))), pai),
            M(f'{n}c', (-1.5, -2.9, -1.5), (3, 2.9, 3), LUZ, pai=n),
            M(f'{n}a', (-.5, -3, -.5), (1, 3.2, 1), PRATA, (-1.4, .9, 0), (0, 0, -.65 - .25 * (pose % 2)), n),
            M(f'{n}b', (-.5, -3, -.5), (1, 3.2, 1), PRATA, (1.4, .9, 0), (0, 0, .55 + .3 * (pose % 3)), n),
            M(f'{n}p', (-.6, 0, -.6), (1.2, 2.8, 1.2), FOSCO, (-.7, 3.6, 0), (-.3, 0, .35 * b), n),
            M(f'{n}q', (-.6, 0, -.6), (1.2, 2.8, 1.2), FOSCO, (.7, 3.6, 0), (-.3, 0, -.25), n)]

def oon(fundido=False):
    pele_rosto = rosto(PRATA if not fundido else PELE, (246, 248, 255), ESCURO if not fundido else CABELO,
                       FOSCO if not fundido else (132, 80, 70), metade=PRATA if fundido else None)
    p = [M('head', (-6, -14, -6), (12, 14, 12), PRATA, (0, -49, 0), paint=pele_rosto),
         M('nariz', (-1, -8, -7.2), (2, 5, 1.4), LUZ if not fundido else PELE, pai='head'),
         # a coroa dobrada, como um chapéu de papel
         M('aba', (-7.2, -17, -7.2), (14.4, 4, 14.4), LUZ, pai='head', brilho=1.4),
         M('copa', (-5.4, -19.6, -5.4), (10.8, 2.8, 10.8), LUZ, pai='head'),
         M('cume', (-3.4, -21.6, -3.4), (6.8, 2.2, 6.8), LUZ, pai='head'),
         M('bico', (-4.2, -4.2, -.5), (8.4, 8.4, 1), LUZ, (0, -16, -7.6), (0, 0, .785), 'head', 1.4),
         M('neck', (-2.6, -50, -2.4), (5.2, 5, 4.8), FOSCO),
         M('body', (-10, -46, -5), (20, 13, 10), FOSCO),
         M('ventre', (-7, -33.4, -3.8), (14, 13, 7.6), FOSCO),
         M('cinto', (-8.6, -22.4, -5), (17.2, 3.6, 10), OURO, brilho=1.4),
         M('fivela', (-3.4, -3.4, -.6), (6.8, 6.8, 1.2), LUZ, (0, -20.4, -5.4), (0, 0, .785), brilho=1.5)]
    i = 0
    for linha, (y, z, xs) in enumerate([(-43, -5.6, (-6.4, 0, 6.4)), (-37, -5.8, (-3.4, 3.4)),
                                         (-31, -4.6, (-4.4, .2, 4.6)), (-25.6, -4.4, (-2.4, 2.4))]):
        for x in xs:
            p += figura(i, x, y, z, i + linha, None); i += 1
    for nome, s in (('right', -1), ('left', 1)):
        p += [M(f'{nome}_arm', (-2.8, -2, -2.8), (5.6, 17, 5.6), FOSCO, (s * 11.5, -43, 0), (0, 0, -s * (1.38 if not fundido else .55))),
              M(f'{nome}_ombro', (-3.8, -3, -3.6), (7.6, 6, 7.2), PRATA, pai=f'{nome}_arm'),
              M(f'{nome}_ante', (-2.2, 0, -2.2), (4.4, 15, 4.4), PRATA, (0, 14.6, 0), pai=f'{nome}_arm'),
              M(f'{nome}_mao', (-2.6, 0, -1.4), (5.2, 4.6, 2.8), LUZ, (0, 14.6, 0), pai=f'{nome}_ante')]
        for d in range(4):
            p.append(M(f'{nome}_dedo{d}', (-.55, 0, -.55), (1.1, 5 - abs(d - 1.5), 1.1), LUZ, (-1.9 + d * 1.27, 4.2, 0), (0, 0, (d - 1.5) * .16), f'{nome}_mao'))
        for d in range(2):  # gente agarrada aos braços
            p += figura(i, 0, 3 + d * 7.4, -3.4, i, f'{nome}_arm'); i += 1
    # saia rasgada
    rasgo = lambda f, x, y, W, H, c: (0, 0, 0, 0) if f in ('front', 'back') and y > H * .55 and (x * 7 + y // 2) % 11 < (y - H * .55) * 22 / H else None
    for k, (x, z, w, h, rx, rz) in enumerate([(0, -5.2, 9, 24, -.16, 0), (-6, -4, 6, 19, -.2, .22), (6, -4, 6, 20, -.2, -.22),
                                              (-7.6, 1, 2, 22, 0, .3), (7.6, 1, 2, 22, 0, -.3)]):
        p.append(M(f'pano{k}', (-w / 2, 0, -.4), (w, h, .8), ESCURO, (x, -19, z), (rx, 0, rz), brilho=1.5, paint=rasgo))
    # a juba: mechas onduladas que descem até o chão
    for k in range(16):
        lado = -1 if k % 2 else 1
        j = k // 2
        x, z = lado * (5.4 - j * .55), 1.6 + j * .65
        abre = lado * (1.05 - j * .13)
        p += corrente(f'h{k}', (x, -11 + j * .35 - 49, z), 0, [.06 + j * .02] + [0] * 5, [9, 10, 10, 11, 11, 11],
                      3.6, 1.0, ESCURO if k % 3 else FOSCO, esp=.55)
        base = p[-6:]
        for s, seg in enumerate(base):
            seg.rot = (seg.rot[0] + (.04 if s > 1 else .02), 0, -abre if s == 0 else lado * (.62 if s % 2 else -.48))
    # os tentáculos que o sustentam
    for k in range(14):
        a = k * math.tau / 14
        fora = 1.0 + (k % 3) * .22
        p += corrente(f't{k}', (math.sin(a) * 5, -20, math.cos(a) * 3.4), a, [fora * .6, -.26, -.24, -.08, .28, .5, .75],
                      [8, 8, 9, 8, 7, 6, 5], 3.8 if k % 2 else 3.0, .8, PRATA if k % 2 else FOSCO, torce=.12)
    if fundido:  # a lâmina serrilhada segue o antebraço
        p += [M('lamina', (-.8, 15, -4), (1.6, 30, 8), FOSCO, pai='right_ante', brilho=1.8),
              M('ponta', (-.7, -2.8, -2.8), (1.4, 5.6, 5.6), LUZ, (0, 45, 0), (.785, 0, 0), 'right_ante', 1.6)]
        p += [M(f'farpa{k}', (-.6, -.8, -4.6), (1.2, 1.8, 4.6), LUZ, (0, 19 + k * 5.2, -3.4 if k % 2 else 3.4),
                (.65 if k % 2 else 3.14 - .65, 0, 0), 'right_ante') for k in range(5)]
    return p

def maroon():
    barra = lambda f, x, y, W, H, c: OURO if f in ('front', 'back') and (y >= H - 2 or x in (0, W - 1)) else None
    mecha = lambda f, x, y, W, H, c: (206, 210, 218) if x == W - 2 and y % 7 > 1 else None
    p = [M('head', (-6, -13, -6), (12, 13, 12), PELE, (0, -24, 0), brilho=0,
           paint=lambda f, x, y, W, H, c: rosto(PELE, (134, 158, 176), CABELO, (140, 88, 76), barba=(74, 56, 48))(f, x, y, W, H, c)
           or (tom(CABELO, f, x, y, W, H) if f == 'top' or f == 'back' or f in ('left', 'right') and y < H * .55 or f == 'front' and y < H * .14 else None)),
         M('nariz', (-1, -7.6, -7.2), (2, 4.6, 1.4), PELE, pai='head', brilho=0),
         M('topete', (-6.4, -14.6, -6.4), (12.8, 2.4, 12.8), CABELO, pai='head', paint=mecha),
         M('body', (-8, -24, -4), (16, 24, 8), (42, 36, 36), brilho=.3,
           paint=lambda f, x, y, W, H, c: PELE if f == 'front' and y < 11 and abs(x - (W - 1) / 2) < 5 - y * .45 else
           ((66, 62, 52) if f == 'front' and y < 15 and abs(x - (W - 1) / 2) < 7 - y * .45 else None)),
         M('cinto', (-8.4, -8.6, -4.5), (16.8, 3.6, 9), (74, 46, 30), brilho=.3),
         M('fivela', (-2.6, -9, -5.2), (5.2, 4.4, 1), OURO, brilho=1.5),
         M('faixa', (1.6, -5.4, -4.8), (3.4, 13, .7), (52, 66, 62), brilho=.3)]
    for k in range(5):
        p.append(M(f'colete{k}', (-.7, -20 + k * 2.6, -4.7), (1.4, 1.4, .8), OURO, brilho=1.6))
    for nome, s in (('right', -1), ('left', 1)):
        p += [M(f'{nome}_arm', (-3.2, -2, -3.2), (6.4, 20, 6.4), AZUL, (s * 11, -22, 0), (0, 0, -s * .06), brilho=.4),
              M(f'{nome}_dragona', (-3.8, -3, -3.8), (7.6, 2.2, 7.6), AZUL, pai=f'{nome}_arm', paint=barra, brilho=.4),
              M(f'{nome}_punho', (-3.8, 14, -3.8), (7.6, 6, 7.6), AZUL, pai=f'{nome}_arm', brilho=.4,
                paint=lambda f, x, y, W, H, c: OURO if y == 0 or f == 'front' and x in (4, 10) and 3 <= y <= 9 else None),
              M(f'{nome}_mao', (-2.4, 20, -2.4), (4.8, 5.4, 4.8), PELE, pai=f'{nome}_arm', brilho=0),
              M(f'{nome}_leg', (-3.4, 0, -3.4), (6.8, 20, 6.8), (30, 28, 34), (s * 3.8, 0, 0), brilho=.4),
              M(f'{nome}_bota', (-3.8, 19, -4.4), (7.6, 5, 8.4), (44, 30, 24), pai=f'{nome}_leg', brilho=.4),
              M(f'aba_{nome}', (-2.8, 0, -.6), (5.6, 30, 1.2), AZUL, (s * 5.8, -24, -4.8), (-.02, 0, -s * .04), paint=barra, brilho=.3),
              M(f'flanco_{nome}', (-.6, 0, -4.4), (1.2, 30, 9.4), AZUL, (s * 8.6, -10, 0), (0, 0, -s * .08), paint=barra, brilho=.3),
              M(f'lapela_{nome}', (-2, 0, -.5), (4, 14, 1), AZUL, (s * 5.4, -24.4, -5.3), (0, 0, s * .22), paint=barra, brilho=.4),
              M(f'gola_{nome}', (-.8, -7, -4), (1.6, 8, 8.4), AZUL, (s * 7.2, -23, .6), (0, 0, s * .28), paint=barra, brilho=.4)]
        for k in range(6):
            p.append(M(f'botao_{nome}{k}', (-1, -1, -.7), (2, 2, 1.4), OURO, (s * 6.2, -20 + k * 4.2, -5.9), brilho=1.8))
    p.append(M('costas', (-9, -23, 4), (18, 42, 1.4), AZUL, brilho=.3, paint=barra))
    for k in range(14):  # cabelo comprido e molhado
        u = k / 13 - .5
        x, z = u * 13.5, 4.6 + 1.6 * (1 - (2 * u) ** 2) - (2.6 if abs(u) > .4 else 0)
        cor = (196, 200, 210) if k in (2, 11) else CABELO
        p += corrente(f'h{k}', (x, -36 + abs(u) * 3, z), 0, [.1, .03, -.04, .02], [7, 7, 6, 5], 2.2 if k not in (2, 11) else .8, .5, cor, esp=.6)
        for s, seg in enumerate(p[-4:]):
            seg.rot = (seg.rot[0], 0, -u * .34 if s == 0 else (.2 if s % 2 else -.17) * (1 if k % 2 else -1))
    for k, (x, comp) in enumerate([(-6.6, 8), (6.6, 8)]):
        p += corrente(f'franja{k}', (x, -35, -3), 0, [.05, .02, -.03], [comp, 7, 5], 1.9, .6, CABELO, esp=.8)
    for k in range(8):  # patas de metal líquido
        lado = -1 if k < 4 else 1
        j = k % 4
        yaw = lado * (.75 + j * .68)
        p += corrente(f'leg{k}', (lado * 3.4, -14 + j * 1.6, 4.4), yaw, [2.25, -.36, -.52, -.52, -.46, -.3],
                      [14, 14, 16, 18, 21, 22], 3.4, .9, PRATA if j % 2 else LUZ, torce=.1)
    return p

def ajustar(partes):
    for p in partes: p.uv = None
    return partes

if __name__ == '__main__':
    os.makedirs(PREVIEW, exist_ok=True)
    metodos, folha = '', Image.new('RGBA', (2100, 900))
    for i, (metodo, arq, partes) in enumerate((('oon', 'oon_statue', oon()), ('maroon', 'maroon', maroon()), ('fused', 'maroon_fused', oon(True)))):
        ajustar(partes)
        pack(partes, 1024, 1024)
        img = emit(arq, partes, f'{TEX}/{arq}.png', 1024, 1024)
        metodos += java_method(metodo, partes, 1024, 1024)
        folha.paste(draw(quads_of(partes, img, yaw=0.3, pitch=0.1), size=(700, 900)), (i * 700, 0))
    folha.save(f'{PREVIEW}/chefe_v2.png')
    with open('../../src/main/java/io/github/lukvi/verdenworld/client/BossGeometry.java', 'w') as f:
        f.write('package io.github.lukvi.verdenworld.client;\n\nimport net.minecraft.client.model.*;\n\n'
                '/** Gerado por tools/arte/maariz_chefe.py. Não edite à mão. */\n'
                f'final class BossGeometry {{\n{metodos}}}\n')
