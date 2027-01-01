"""Textura 16x16 das folhas avermelhadas da árvore do lago (Interseção dos Rios)."""
import pathlib
import random

from PIL import Image

random.seed(7)
image = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
shades = [(92, 22, 28), (126, 30, 34), (158, 42, 38), (186, 62, 44), (206, 92, 52)]
for x in range(16):
    for y in range(16):
        if random.random() < 0.86:
            image.putpixel((x, y), shades[random.choice([0, 0, 1, 1, 1])] + (255,))
# Folhinhas em losango, claras em cima, para dar volume.
for _ in range(22):
    x, y, tone = random.randrange(16), random.randrange(16), random.choice([2, 2, 3])
    for dx, dy, lift in ((0, 0, 1), (1, 0, 0), (-1, 0, 0), (0, 1, -1), (1, 1, -1)):
        image.putpixel(((x + dx) % 16, (y + dy) % 16), shades[max(0, min(4, tone + lift))] + (255,))
target = pathlib.Path(__file__).resolve().parents[2] / "src/main/resources/assets/verden_world/textures/block/folhas_rubras.png"
image.save(target)
