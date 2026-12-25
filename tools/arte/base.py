"""Base do gerador de arte: caixas, empacotamento de UV, pintura por material e prévia renderizada."""
import math, random, zlib
from PIL import Image, ImageDraw

def clamp(c): return tuple(max(0, min(255, int(v))) for v in c)
def mul(c, f): return clamp(v * f for v in c)
def mix(a, b, t): return clamp(x + (y - x) * t for x, y in zip(a, b))

class Part:
    def __init__(self, name, origin, size, mat, parent=None, pivot=(0, 0, 0), rot=(0, 0, 0), uv=None, paint=None):
        self.name, self.origin, self.size, self.mat = name, origin, size, mat
        self.parent, self.pivot, self.rot, self.uv, self.paint = parent, pivot, rot, uv, paint

def faces(part):
    """Para cada face: (nome, u, v, largura, altura, canto, eixoU, eixoV), no mapeamento de caixa do Minecraft."""
    x0, y0, z0 = part.origin
    w, h, d = part.size
    x1, y1, z1 = x0 + w, y0 + h, z0 + d
    iw, ih, idp = (max(1, math.ceil(v)) for v in part.size)
    u, v = part.uv
    return [
        ('top', u + idp, v, iw, idp, (x0, y0, z1), (w, 0, 0), (0, 0, -d)),
        ('bottom', u + idp + iw, v, iw, idp, (x0, y1, z1), (w, 0, 0), (0, 0, -d)),
        ('right', u, v + idp, idp, ih, (x0, y0, z1), (0, 0, -d), (0, h, 0)),
        ('front', u + idp, v + idp, iw, ih, (x0, y0, z0), (w, 0, 0), (0, h, 0)),
        ('left', u + idp + iw, v + idp, idp, ih, (x1, y0, z0), (0, 0, d), (0, h, 0)),
        ('back', u + 2 * idp + iw, v + idp, iw, ih, (x1, y0, z1), (-w, 0, 0), (0, h, 0)),
    ]

def footprint(p):
    w, h, d = (max(1, math.ceil(v)) for v in p.size)
    return 2 * (w + d), d + h

def pack(parts, width, height, start=0):
    """Posiciona em prateleiras as caixas sem UV fixo, sem sobreposição."""
    x, y, shelf = 0, start, 0
    for p in sorted((p for p in parts if p.uv is None), key=lambda p: -footprint(p)[1]):
        w, h = footprint(p)
        if x + w > width:
            x, y, shelf = 0, y + shelf, 0
        assert y + h <= height, f'textura cheia em {p.name}'
        p.uv = (x, y)
        x, shelf = x + w, max(shelf, h)

SCALE = 2  # dois pixels de textura por unidade do modelo

# ---------------------------------------------------------------- materiais
def material(kind, color, x, y, w, h, rnd):
    n = rnd.random()
    if kind == 'skin':
        return mul(color, 0.97 + 0.06 * n)
    if kind == 'cloth':
        weave = 1.04 if (x + y) % 2 == 0 else 0.97
        fold = 0.95 if (x % 7) == 4 else 1.0
        return mul(color, weave * fold * (0.97 + 0.05 * n))
    if kind == 'leather':
        f = 0.90 + 0.18 * n
        if y % 9 == 8 and x % 2 == 0: f *= 1.35  # pesponto
        return mul(color, f)
    if kind == 'fur':
        strand = ((x * 7 + y // 3 * 13) % 5) / 5
        return mul(color, 0.88 + 0.18 * strand + 0.10 * n)
    if kind == 'hair':
        return mul(color, 0.80 + 0.35 * (((x * 5) % 7) / 7) + 0.08 * n)
    if kind == 'metal':
        band = 1.28 if (x + y // 2) % 9 in (2, 3) else 1.0
        f = band * (0.93 + 0.08 * n)
        if (x % 7 == 1) and (y % 9 == 1): f *= 1.35  # rebite
        return mul(color, f)
    if kind == 'mail':
        return mul(color, (1.18 if (x + 2 * (y % 2)) % 4 < 2 else 0.72) * (0.95 + 0.1 * n))
    if kind == 'bone':
        return mul(color, (0.86 if y % 5 == 4 else 1.0) * (0.95 + 0.09 * n))
    if kind == 'wood':
        return mul(color, 0.82 + 0.25 * (((x * 3 + (y // 7)) % 5) / 5) + 0.08 * n)
    if kind == 'stone':
        f = 0.85 + 0.3 * n
        if (x // 3 * 7 + y // 3 * 11) % 9 == 0: f *= 0.75
        return mul(color, f)
    return color

def paint_texture(name, parts, width, height):
    img = Image.new('RGBA', (width * SCALE, height * SCALE), (0, 0, 0, 0))
    for p in parts:
        rnd = random.Random(zlib.crc32(f'{name}/{p.name}'.encode()))
        kind, color = p.mat
        for face, u, v, w, h, *_ in faces(p):
            W, H = w * SCALE, h * SCALE
            for y in range(H):
                for x in range(W):
                    c = material(kind, color, x, y, W, H, rnd)
                    # volume: topo claro, base escura, bordas levemente marcadas
                    if face == 'top': c = mul(c, 1.12)
                    elif face == 'bottom': c = mul(c, 0.68)
                    else:
                        c = mul(c, 1.07 - 0.20 * (y / max(1, H - 1)))
                        if face in ('left', 'right'): c = mul(c, 0.92)
                        if face == 'back': c = mul(c, 0.95)
                    if W > 3 and (x == 0 or x == W - 1): c = mul(c, 0.86)
                    if p.paint:
                        o = p.paint(face, x, y, W, H, c)
                        if o is not None: c = o
                    img.putpixel((u * SCALE + x, v * SCALE + y), tuple(c[:3]) + ((c[3],) if len(c) == 4 else (255,)))
    return img

# ---------------------------------------------------------------- prévia
def rotate(p, rot):
    x, y, z = p
    rx, ry, rz = rot
    y, z = y * math.cos(rx) - z * math.sin(rx), y * math.sin(rx) + z * math.cos(rx)
    x, z = x * math.cos(ry) + z * math.sin(ry), -x * math.sin(ry) + z * math.cos(ry)
    x, y = x * math.cos(rz) - y * math.sin(rz), x * math.sin(rz) + y * math.cos(rz)
    return (x, y, z)

def quads_of(parts, textures, yaw=0.55, pitch=0.28, hidden=()):
    byname = {p.name: p for p in parts}
    def chain(p):
        while p:
            yield p
            p = byname.get(p.parent)
    def world(p, pt):
        for q in chain(p):
            pt = rotate(pt, q.rot)
            pt = tuple(a + b for a, b in zip(pt, q.pivot))
        return pt
    def view(pt):
        x, y, z = pt
        x, z = x * math.cos(yaw) - z * math.sin(yaw), x * math.sin(yaw) + z * math.cos(yaw)
        y, z = y * math.cos(pitch) - z * math.sin(pitch), y * math.sin(pitch) + z * math.cos(pitch)
        return (x, y, z)
    out = []
    for p in parts:
        if any(q.name in hidden for q in chain(p)): continue
        tex = textures
        for face, u, v, w, h, o, au, av in faces(p):
            W, H = w * SCALE, h * SCALE
            def at(i, j):
                return view(world(p, tuple(o[k] + au[k] * i / W + av[k] * j / H for k in range(3))))
            a, b, c = at(0, 0), at(W, 0), at(0, H)
            e1 = [b[k] - a[k] for k in range(3)]; e2 = [c[k] - a[k] for k in range(3)]
            nz = e1[0] * e2[1] - e1[1] * e2[0]
            if nz <= 0: continue
            for j in range(H):
                for i in range(W):
                    px = tex.getpixel((u * SCALE + i, v * SCALE + j))
                    if px[3] == 0: continue
                    q = [at(i, j), at(i + 1, j), at(i + 1, j + 1), at(i, j + 1)]
                    out.append((sum(k[2] for k in q) / 4, [(k[0], k[1]) for k in q], px))
    return out

def draw(quads, size=(360, 440), zoom=None, bg=(44, 46, 54, 255)):
    xs = [x for q in quads for x, _ in q[1]]; ys = [y for q in quads for _, y in q[1]]
    z = zoom or min((size[0] - 30) / (max(xs) - min(xs)), (size[1] - 30) / (max(ys) - min(ys)))
    cx, cy = (max(xs) + min(xs)) / 2, (max(ys) + min(ys)) / 2
    img = Image.new('RGBA', size, bg)
    d = ImageDraw.Draw(img)
    for _, poly, color in sorted(quads, key=lambda q: -q[0]):
        pts = [((x - cx) * z + size[0] / 2, (y - cy) * z + size[1] / 2) for x, y in poly]
        d.polygon(pts, fill=color, outline=color)
    return img

# ---------------------------------------------------------------- Java
def jf(v): return f'{float(v):.4g}F' if '.' in f'{float(v):.4g}' else f'{float(v):.1f}F'

def java_parts(parts, fixed_names=()):
    parents = {p.parent for p in parts if p.parent}
    done, out = set(), []
    pending = list(parts)
    while pending:
        for p in list(pending):
            if p.parent and p.parent not in done: continue
            pending.remove(p); done.add(p.name)
            var = 'root' if not p.parent else f'p_{p.parent}'
            head = f'ModelPartData p_{p.name} = ' if p.name in parents else ''
            tr = (f'ModelTransform.of({", ".join(jf(v) for v in p.pivot + p.rot)})' if any(p.rot)
                  else f'ModelTransform.pivot({", ".join(jf(v) for v in p.pivot)})')
            cub = '' if p.mat is None else (f'.uv({p.uv[0]}, {p.uv[1]})\n                .cuboid('
                   f'{", ".join(jf(v) for v in p.origin + p.size)})')
            out.append(f'        {head}{var}.addChild("{p.name}", ModelPartBuilder.create(){cub},\n                {tr});')
    return '\n'.join(out)
