"""Sapos e peixes saltadores, no padrão de vida.py. Rode: python3 tools/arte/agua.py"""
from vida import *

def olhos(f, x, y, W, H, c):
    if f in ('front', 'left', 'right') and 0 < x < W - 1 and 0 < y < H - 1:
        return (20, 16, 20) if y >= H // 2 - 1 else (250, 214, 70)

def sapo(pele, barriga, mancha, garganta):
    def dorso(face, x, y, W, H, c):
        if face == 'top' and ((x * 7 + y * 5) % 17 < 3 or x in (W // 2 - 1, W // 2) and y % 5 == 0): return mancha
        if face in ('front', 'left', 'right') and y >= H - 3: return mul(barriga, 1.0 - .03 * (x % 3))
        if face == 'front' and y == H - 4: return mul(mancha, .55)            # boca larga
    parts = [P('body', (-3, -3, -3), (6, 4, 6), pele, (0, 22, 0), (-.18, 0, 0), paint=dorso),
             P('throat', (-2, 0, -3.4), (4, 2, 2), garganta, (0, 21.6, 0))]
    for lado, s in (('r', -1), ('l', 1)):
        parts.append(P(f'eye_{lado}', (-1, -2, -1), (2, 2, 2), mul(pele, 1.12), (1.9 * s, 19.4, -2), paint=olhos))
        parts.append(P(f'thigh_{lado}', (-1.2, -1.5, -1.5), (2.4, 2.6, 4), mul(pele, .9), (3.5 * s, 22.4, 1.6), (0, .25 * s, 0),
                       paint=lambda f, x, y, W, H, c: mancha if (x + y * 2) % 9 < 2 else None))
        for nome, z, larg in (('foot', 2.6, 3), ('hand', -3.6, 2)):
            parts.append(P(f'{nome}_{lado}', (-larg / 2, -.5, -1.5), (larg, 1, 2.6), mul(barriga, .9), (3.3 * s, 23.5, z), (0, -.45 * s, 0)))
    return parts

def peixe(dorso, ventre, nadadeira, listra):
    def lateral(face, x, y, W, H, c):
        if face in ('left', 'right'):
            frente = W - 1 - x if face == 'left' else x
            if y >= H * .62: return mul(ventre, 1.0 if (x + y) % 2 else .94)
            if abs(y - H * .45) < 1: return listra
            if (frente + y) % 3 == 0: return mul(dorso, 1.18)                  # escamas
        if face == 'bottom': return ventre
    def cara(face, x, y, W, H, c):
        if face in ('left', 'right') and x in (1, 2) and y in (2, 3):
            return (250, 250, 250) if (x, y) == (1, 2) else (18, 16, 24)
        return lateral(face, x, y, W, H, c) if y >= 4 or face not in ('left', 'right') else None
    def franja(face, x, y, W, H, c):
        if (x + y) % 3 == 0: return mul(nadadeira, .72)
    parts = [P('body', (-1.5, -2.5, -4), (3, 5, 8), dorso, (0, 20, 0), paint=lateral),
             P('head', (-1, -2, -2), (2, 4, 2), dorso, (0, 20, -4), paint=cara),
             P('tail_base', (-.75, -1.5, 0), (1.5, 3, 2), dorso, (0, 20, 4), paint=lateral),
             P('tail', (-.25, -2, 0), (.5, 2, 3.4), nadadeira, (0, 20, 5.6), (.55, 0, 0), paint=franja),
             P('tail_low', (-.25, 0, 0), (.5, 2, 3.4), nadadeira, (0, 20, 5.6), (-.55, 0, 0), paint=franja),
             P('dorsal', (-.25, -2, -2), (.5, 2, 4), nadadeira, (0, 17.6, 0), (-.12, 0, 0), paint=franja)]
    for lado, s in (('r', -1), ('l', 1)):
        parts.append(P(f'fin_{lado}', (-.25, 0, 0), (.5, 2, 2.6), nadadeira, (1.7 * s, 21, -2), (.5, 0, -.7 * s), paint=franja))
    return parts

AGUA = {
    'sapo_verde':     sapo((92, 158, 62), (222, 214, 140), (44, 90, 40), (240, 226, 150)),
    'sapo_do_brejo':  sapo((128, 102, 66), (206, 184, 142), (72, 52, 34), (222, 196, 150)),
    'perereca_azul':  sapo((46, 138, 196), (238, 150, 60), (20, 40, 92), (250, 182, 90)),
    'peixe_dourado':  peixe((232, 148, 38), (255, 224, 150), (214, 80, 34), (255, 196, 70)),
    'truta_prateada': peixe((92, 128, 150), (226, 234, 238), (96, 100, 124), (232, 134, 150)),
    'peixe_rubro':    peixe((176, 44, 52), (244, 186, 160), (112, 22, 46), (250, 214, 120)),
}

if __name__ == '__main__':
    sheet = Image.new('RGBA', (1200, 760), (58, 84, 112, 255))
    d = ImageDraw.Draw(sheet)
    for k, (nome, partes) in enumerate(AGUA.items()):
        pack(partes, 64, 64)
        img = paint_texture(nome, partes, 64, 64)
        yaw = .6 if 'sapo' in nome or 'perereca' in nome else 1.15
        x, y = (k % 3) * 400, (k // 3) * 380
        sheet.paste(draw(quads_of(partes, img, yaw=yaw, pitch=.42), size=(400, 360), bg=(58, 84, 112, 255)), (x, y))
        d.text((x + 12, y + 8), nome.replace('_', ' '), fill=(235, 240, 250))
    sheet.save('/mnt/user-data/outputs/sapos-e-peixes.png')
