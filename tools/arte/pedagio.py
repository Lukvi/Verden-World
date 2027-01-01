"""Skins 64x64 do cobrador encapuzado e de Franklin Kurt."""
import pathlib
import random

from PIL import Image, ImageDraw

OUT = pathlib.Path(__file__).resolve().parents[2] / "src/main/resources/assets/verden_world/textures/entity/v2"
random.seed(23)


def box(image, u, v, w, h, d, color):
    """Pinta as seis faces de um cubo no desdobramento do Minecraft, com leve variação."""
    faces = [(u + d, v, w, d, 1.12), (u + d + w, v, w, d, 0.7), (u, v + d, d, h, 0.82),
             (u + d, v + d, w, h, 1.0), (u + d + w, v + d, d, h, 0.88), (u + 2 * d + w, v + d, w, h, 0.76)]
    for x, y, fw, fh, light in faces:
        for i in range(fw):
            for j in range(fh):
                shade = light * random.uniform(0.92, 1.08) * (1.06 - 0.14 * j / max(1, fh - 1))
                image.putpixel((x + i, y + j), tuple(min(255, int(c * shade)) for c in color) + (255,))


def biped(head, torso, arms, legs):
    image = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    box(image, 0, 0, 8, 8, 8, head)
    box(image, 16, 16, 8, 12, 4, torso)
    box(image, 40, 16, 4, 12, 4, arms)
    box(image, 0, 16, 4, 12, 4, legs)
    return image


def rect(image, x0, y0, x1, y1, color):
    ImageDraw.Draw(image).rectangle((x0, y0, x1, y1), fill=color + (255,))


def collector():
    skin, cloth, leather = (168, 122, 92), (66, 54, 44), (96, 62, 36)
    image = biped(skin, (84, 68, 50), cloth, (46, 40, 36))
    # Olhos na sombra, sorriso de dentes manchados e barba por fazer.
    rect(image, 8, 8, 15, 10, (78, 56, 44))
    for x in (10, 13):
        image.putpixel((x, 11), (235, 196, 80, 255))
    rect(image, 9, 13, 14, 15, (104, 76, 60))
    for i, x in enumerate(range(10, 14)):
        image.putpixel((x, 14), ((206, 188, 120) if i % 2 == 0 else (150, 122, 70)) + (255,))
    # Capuz: camada do chapéu com o rosto aberto.
    box(image, 32, 0, 8, 8, 8, cloth)
    for x in range(41, 47):
        for y in range(10, 16):
            image.putpixel((x, y), (0, 0, 0, 0))
    rect(image, 20, 28, 27, 29, leather)
    image.putpixel((23, 28), (220, 184, 80, 255))
    for i in range(8):  # bandoleira
        rect(image, 20 + i, 20 + i, 20 + i, 21 + i, leather)
    rect(image, 44, 29, 47, 31, skin)
    rect(image, 4, 28, 7, 31, (52, 34, 22))
    box(image, 0, 48, 9, 11, 5, (74, 60, 46))
    box(image, 28, 48, 10, 15, 1, (52, 42, 36))
    return image


def franklin():
    skin, hair, coat = (212, 170, 140), (150, 150, 156), (116, 88, 58)
    image = biped(skin, (206, 198, 180), coat, (54, 52, 60))
    # Cabelo grisalho no alto, dos lados e atrás.
    box(image, 32, 0, 8, 8, 8, hair)
    for x in range(40, 48):
        for y in range(11, 16):
            image.putpixel((x, y), (0, 0, 0, 0))
    for x in (40, 47):
        rect(image, x, 11, x, 12, hair)
    # Óculos que refletem a luz, e barba rala.
    rect(image, 8, 11, 15, 11, (60, 50, 40))
    for x in (9, 13):
        rect(image, x, 11, x + 1, 12, (190, 232, 245))
        image.putpixel((x, 11), (255, 255, 255, 255))
    for x in range(9, 15):
        for y in (14, 15):
            if (x + y) % 2 == 0 or y == 15:
                image.putpixel((x, y), (140, 132, 128, 255))
    rect(image, 11, 14, 12, 14, (150, 96, 86))
    # Casaco aberto com colete e correias.
    rect(image, 20, 20, 21, 31, coat)
    rect(image, 26, 20, 27, 31, coat)
    for y in (22, 25):
        image.putpixel((23, y), (205, 165, 70, 255))
    rect(image, 20, 29, 27, 30, (70, 44, 26))
    rect(image, 44, 29, 47, 31, skin)
    rect(image, 4, 29, 7, 31, (40, 28, 20))
    # Manopla de latão, fios e cilindros acesos.
    box(image, 0, 32, 5, 7, 5, (150, 112, 60))
    for y in (38, 41):
        rect(image, 0, y, 19, y, (88, 66, 38))
    for x in (6, 8):
        rect(image, x, 37, x, 43, (255, 150, 40))
    box(image, 24, 32, 1, 5, 1, (255, 160, 50))
    rect(image, 24, 33, 27, 33, (255, 225, 140))
    box(image, 0, 48, 9, 9, 5, coat)
    return image


collector().save(OUT / "cobrador.png")
franklin().save(OUT / "franklin.png")
