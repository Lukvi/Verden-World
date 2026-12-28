# Textura da aliança: python3 tools/arte/alianca.py
from PIL import Image

LINHAS = [
    "................",
    "......kkkk......",
    ".....kWccCk.....",
    ".....kcCCck.....",
    "......kcck......",
    ".....kkYYkk.....",
    "....kYyooyYk....",
    "...kYyk..koYk...",
    "..kYyk....koYk..",
    "..kyk......kok..",
    "..kyk......kok..",
    "..kyok....kook..",
    "...koyk..kyok...",
    "....koyyyyok....",
    ".....kkookk.....",
    ".......kk.......",
]
CORES = {".": (0, 0, 0, 0), "k": (58, 36, 14, 255), "Y": (255, 232, 130, 255), "y": (240, 190, 60, 255),
         "o": (184, 128, 36, 255), "W": (255, 255, 255, 255), "c": (150, 232, 245, 255), "C": (70, 170, 210, 255)}

imagem = Image.new("RGBA", (16, 16))
for y, linha in enumerate(LINHAS):
    for x, letra in enumerate(linha):
        imagem.putpixel((x, y), CORES[letra])
imagem.save("src/main/resources/assets/verden_world/textures/item/alianca.png")
