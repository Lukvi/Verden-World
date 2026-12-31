"""Texturas das armaduras vestidas (viajante, guarda e placas), no lugar das do Minecraft.

    cd tools/arte && python3 armaduras.py   # prévia em /tmp/previa/armaduras.png
"""
import os, random, zlib
from PIL import Image

DEST = '../../src/main/resources/assets/verden_world/textures/models/armor'

def mul(c, f): return tuple(max(0, min(255, int(v * f))) for v in c)

LEATHER, DARK_LEATHER, GREEN, GOLD = (122, 90, 52), (84, 52, 34), (74, 108, 66), (214, 170, 62)
STEEL, BRIGHT, DARK_STEEL = (146, 153, 168), (196, 204, 220), (78, 82, 96)
BLUE, RED = (52, 76, 136), (158, 34, 38)

# Caixas do corpo na textura 64x32: canto (u, v) e tamanho (largura, altura, fundo).
BOXES = {'head': (0, 0, 8, 8, 8), 'hat': (32, 0, 8, 8, 8), 'body': (16, 16, 8, 12, 4),
         'arm': (40, 16, 4, 12, 4), 'leg': (0, 16, 4, 12, 4)}

def faces(part):
    u, v, w, h, d = BOXES[part]
    return [('top', u + d, v, w, d), ('bottom', u + d + w, v, w, d), ('right', u, v + d, d, h),
            ('front', u + d, v + d, w, h), ('left', u + d + w, v + d, d, h), ('back', u + 2 * d + w, v + d, w, h)]

def cloth(c, x, y): return mul(c, 1.07 if (x + y) % 2 == 0 else 0.95)
def leather(c, x, y): return mul(c, 1.28 if y % 4 == 3 and x % 2 == 0 else 1.0)
def mail(c, x, y): return mul(c, (1.18, 0.78)[(x + (y % 2)) % 2])
def plate(c, x, y, h): return mul(c, 1.24 if y == 0 else 0.72 if y == h - 1 else 1.1 if x == 1 else 1.0)

# ------------------------------------------------------------------ viajante: capuz verde, gibão de couro

def viajante(layer, part, face, x, y, w, h):
    if part == 'head':
        if face == 'bottom': return None
        if face == 'front' and 1 <= x <= 6 and y >= 2: return None          # rosto de fora
        if face in ('right', 'left') and y >= 7: return None
        if face == 'front' and (y == 1 or x in (0, 7)): return mul(GREEN, 0.68)  # barra do capuz
        return cloth(GREEN, x, y)
    if part == 'hat':  # ponta caída do capuz
        return cloth(mul(GREEN, 0.9), x, y) if face == 'back' and y <= 6 and abs(x - 3.5) <= 3.6 - y * 0.5 else None
    if part == 'body':
        if layer == 2: return (GOLD if 3 <= x <= 4 and face == 'front' else DARK_LEATHER) if y in (8, 9) and face not in ('top', 'bottom') else None
        if face == 'bottom': return None
        if face == 'front' and y <= 2 - abs(x - 3.5) * 0.8: return None        # gola em V
        if y == 9: return GOLD if face == 'front' and x in (3, 4) else DARK_LEATHER
        if face == 'front' and x == y + 1 and y < 9: return DARK_LEATHER      # alça da bolsa
        if face == 'back' and x == 6 - y and y < 9: return DARK_LEATHER
        return leather(LEATHER, x, y)
    if part == 'arm':
        if face == 'bottom' or y >= 10: return None
        if y >= 7: return leather(DARK_LEATHER, x, y)                       # braçadeira
        return leather(LEATHER, x, y) if y <= 2 else cloth(GREEN, x, y)
    if part == 'leg':
        if layer == 2:
            if face in ('top', 'bottom') or y >= 9: return None
            return leather(DARK_LEATHER, x, y) if face == 'front' and 4 <= y <= 6 else cloth((104, 86, 62), x, y)
        if face == 'top' or y < 7: return None
        if y == 7: return mul(LEATHER, 1.2)                                  # dobra da bota
        return mul(DARK_LEATHER, 0.7) if y == 11 or face == 'bottom' else leather(DARK_LEATHER, x, y)

# ------------------------------------------------------------------ guarda: cota de malha e tabardo azul

def guarda(layer, part, face, x, y, w, h):
    if part == 'head':
        if face == 'bottom': return None
        if face == 'front' and 1 <= x <= 6 and 2 <= y <= 6: return None
        if y == 1 and face != 'top': return GOLD if face == 'front' and x in (3, 4) else DARK_STEEL
        return mail(STEEL, x, y)
    if part == 'hat': return None
    if part == 'body':
        if layer == 2: return leather(DARK_LEATHER, x, y) if y == 9 and face not in ('top', 'bottom') else None
        if face == 'bottom': return None
        if face in ('front', 'back') and 1 <= x <= 6:
            if y == 9: return GOLD if x in (3, 4) else DARK_LEATHER
            if x in (1, 6): return GOLD                                      # debrum do tabardo
            if face == 'front' and ((x in (3, 4) and 2 <= y <= 6) or (y == 3 and 2 <= x <= 5)): return GOLD
            return cloth(BLUE, x, y)
        return mail(STEEL, x, y)
    if part == 'arm':
        if face == 'bottom' or y >= 10: return None
        if y <= 2 or face == 'top': return plate(DARK_STEEL, x, y, 3)        # ombreira
        return leather(DARK_LEATHER, x, y) if y >= 7 else mail(STEEL, x, y)
    if part == 'leg':
        if layer == 2:
            if face in ('top', 'bottom') or y >= 9: return None
            if y <= 2: return cloth(BLUE, x, y) if face in ('front', 'back') else mail(STEEL, x, y)
            return mail(STEEL, x, y)
        if face == 'top' or y < 6: return None
        if y == 6: return DARK_STEEL
        return mul(DARK_LEATHER, 0.7) if y == 11 or face == 'bottom' else leather(DARK_LEATHER, x, y)

# ------------------------------------------------------------------ placas: elmo fechado e penacho vermelho

def placas(layer, part, face, x, y, w, h):
    if part == 'head':
        if face == 'bottom': return None
        if face == 'front':
            if y == 3 and 1 <= x <= 6: return None                           # fenda dos olhos
            if y >= 5 and x % 2 == 1 and 1 <= x <= 6: return DARK_STEEL     # respiros
            if x in (3, 4) and y < 3: return GOLD
        return plate(BRIGHT, x, y, h) if face != 'top' else mul(BRIGHT, 1.12 if x in (3, 4) else 0.95)
    if part == 'hat':  # penacho
        if face == 'top' and x in (3, 4): return cloth(RED, x, y)
        if face == 'back' and x in (3, 4) and y <= 5: return cloth(RED, x, y)
        if face in ('front', 'back') and x in (3, 4) and y == 0: return cloth(RED, x, y)
        return None
    if part == 'body':
        if layer == 2:
            if face in ('top', 'bottom') or y < 8: return None
            if y == 8: return GOLD if face == 'front' and x in (3, 4) else DARK_LEATHER
            return plate(STEEL, x, y - 9, 3)
        if face == 'bottom': return None
        if y >= 9: return leather(DARK_LEATHER, x, y) if y == 9 else plate(STEEL, x, y - 10, 2)
        if y == 0: return GOLD
        if face == 'front' and x in (3, 4): return mul(BRIGHT, 1.14)           # quilha do peitoral
        if y in (6, 8): return STEEL
        return plate(BRIGHT, x, y, 9)
    if part == 'arm':
        if face == 'bottom' or y >= 11: return None
        if y <= 3 or face == 'top': return GOLD if y == 3 else plate(BRIGHT, x, y, 4)
        if y in (4, 7): return DARK_STEEL                                    # juntas
        return plate(STEEL, x, y - 8, 3) if y >= 8 else mail(STEEL, x, y)
    if part == 'leg':
        if layer == 2:
            if face in ('top', 'bottom') or y >= 9: return None
            if y in (5, 6) and face == 'front': return GOLD if y == 5 else mul(BRIGHT, 1.1)   # joelheira
            return plate(STEEL, x, y, 9)
        if face == 'top' or y < 6: return None
        if y == 6: return GOLD
        return mul(DARK_STEEL, 0.8) if y == 11 or face == 'bottom' else plate(BRIGHT, x, y - 7, 4)

SETS = {'traveler': viajante, 'guard': guarda, 'plate': placas}
LAYERS = {1: ('head', 'hat', 'body', 'arm', 'leg'), 2: ('body', 'leg')}

def texture(name, layer):
    img = Image.new('RGBA', (64, 32), (0, 0, 0, 0))
    rnd = random.Random(zlib.crc32(f'{name}{layer}'.encode()))
    for part in LAYERS[layer]:
        for face, u, v, w, h in faces(part):
            for y in range(h):
                for x in range(w):
                    color = SETS[name](layer, part, face, x, y, w, h)
                    if color: img.putpixel((u + x, v + y), mul(color, 0.96 + 0.08 * rnd.random()) + (255,))
    return img

def doll(one, two, face):
    """Boneco de frente ou de costas vestindo o conjunto inteiro."""
    out = Image.new('RGBA', (16, 32), (0, 0, 0, 0))
    skin = (196, 150, 120, 255)
    for box in ((4, 0, 12, 8), (4, 8, 12, 20), (0, 8, 4, 20), (12, 8, 16, 20), (4, 20, 8, 32), (8, 20, 12, 32)):
        out.paste(skin, box)
    def put(img, part, at, mirror=False):
        for name, u, v, w, h in faces(part):
            if name == face:
                tile = img.crop((u, v, u + w, v + h))
                out.alpha_composite(tile.transpose(Image.FLIP_LEFT_RIGHT) if mirror else tile, at)
    for img, parts in ((two, ('leg', 'body')), (one, ('leg', 'body', 'arm', 'head', 'hat'))):
        for part in parts:
            if part == 'leg': put(img, part, (4, 20)); put(img, part, (8, 20), True)
            elif part == 'arm': put(img, part, (0, 8)); put(img, part, (12, 8), True)
            elif part == 'body': put(img, part, (4, 8))
            else: put(img, part, (4, 0))
    return out

def main():
    os.makedirs('/tmp/previa', exist_ok=True)
    sheet = Image.new('RGBA', (len(SETS) * 2 * 20, 34), (70, 74, 82, 255))
    for i, name in enumerate(SETS):
        one, two = texture(name, 1), texture(name, 2)
        one.save(f'{DEST}/{name}_layer_1.png'); two.save(f'{DEST}/{name}_layer_2.png')
        for j, face in enumerate(('front', 'back')):
            sheet.alpha_composite(doll(one, two, face), ((i * 2 + j) * 20 + 2, 1))
    sheet.resize((sheet.width * 8, sheet.height * 8), Image.NEAREST).save('/tmp/previa/armaduras.png')

if __name__ == '__main__':
    main()
