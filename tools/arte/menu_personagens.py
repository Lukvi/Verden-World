"""Peles dos personagens do menu inicial, no formato dos moradores (128x128). Rode: python3 tools/arte/menu_personagens.py
Do texto: Liam loiro e desalinhado; Rose ruiva, sardas, traje acinzentado; Luke castanho-claro, olhos escuros, manto
escuro; Milly elfa, cabelo negro, olhos verdes, arqueira; Yann de túnica. O resto (cores de roupa, cabelo de Hiraku e Yann) é escolha."""
from criaturas import *

OUT = f'{TEX}/../gui/menu'
CAST = {
    'liam': look((216, 164, 126), (222, 184, 84), (70, 110, 160), (112, 52, 46), (222, 212, 188), (70, 56, 44), ['hair_sides', 'cape', 'collar', 'satchel'], cape=(84, 48, 42)),
    'hiraku': look((190, 136, 100), (30, 26, 32), (60, 44, 36), (62, 78, 92), (178, 160, 128), (52, 46, 44), ['hair_sides', 'hair_long', 'collar', 'cape'], cape=(160, 136, 100)),
    'rose': look((226, 178, 148), (176, 58, 34), (80, 120, 70), (138, 134, 132), (170, 164, 158), (106, 100, 100), ['hair_sides', 'hair_long', 'skirt', 'satchel'], female=True),
    'luke': look((214, 164, 128), (164, 118, 70), (52, 36, 26), (78, 72, 66), (186, 170, 140), (56, 48, 42), ['hair_sides', 'cape', 'collar'], cape=(40, 38, 46)),
    'milly': look((224, 184, 154), (26, 22, 28), (40, 160, 90), (62, 96, 66), (150, 118, 80), (72, 54, 40), ['hair_sides', 'hair_long', 'cape', 'satchel'], female=True, cape=(52, 70, 52)),
    'yann': look((186, 136, 102), (168, 164, 158), (100, 66, 40), (112, 92, 68), (190, 172, 138), (82, 66, 50), ['hair_sides', 'beard', 'skirt', 'collar']),
}
SARDAS = {(3, 10), (5, 11), (4, 10), (11, 11), (12, 10), (10, 10)}

if __name__ == '__main__':
    os.makedirs(PREVIEW, exist_ok=True)
    sheets = []
    for name, L in CAST.items():
        parts = dress(name, L)
        if name == 'rose':
            head = next(p for p in parts if p.name == 'head')
            base = head.paint
            head.paint = lambda f, x, y, W, H, c, base=base: (176, 112, 92) if f == 'front' and (x, y) in SARDAS else base(f, x, y, W, H, c)
        img = emit(name, parts, f'{OUT}/{name}.png', 128, 128)
        sheets.append(draw(quads_of(parts, img, yaw=0.45, pitch=0.15, hidden=hidden_for(L))))
    w, h = sheets[0].size
    folha = Image.new('RGBA', (w * 3, h * 2))
    for i, s in enumerate(sheets):
        folha.paste(s, (i % 3 * w, i // 3 * h))
    folha.save(f'{PREVIEW}/menu_personagens.png')
