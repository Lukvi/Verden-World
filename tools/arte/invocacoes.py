#!/usr/bin/env python3
"""Peles das criaturas invocadas: recolorem as peles existentes, sem tocar nas originais."""
from pathlib import Path
from PIL import Image

BASE = Path(__file__).resolve().parents[2] / "src/main/resources/assets/verden_world/textures/entity/v2"

# nome -> (pele de origem, cor escura, cor clara)
TINTS = {
    "summon_golem": ("stone_golem", (48, 34, 86), (196, 176, 255)),
    "summon_magma": ("stone_golem", (40, 12, 8), (255, 138, 40)),
    "summon_ice_golem": ("stone_golem", (30, 70, 120), (214, 244, 255)),
    "summon_titan": ("stone_golem", (42, 32, 22), (214, 178, 122)),
    "summon_golemite": ("stone_golem", (50, 38, 26), (200, 160, 108)),
    "summon_troll": ("troll", (20, 52, 70), (176, 236, 240)),
    "summon_wolf": ("dire_wolf", (22, 58, 34), (188, 236, 160)),
    "summon_spectre": ("renegade_knight", (36, 74, 92), (222, 252, 255)),
    "summon_demon": ("bandit_chief", (30, 4, 12), (228, 62, 54)),
    "summon_succubus": ("mercenary", (58, 8, 48), (255, 140, 190)),
    "summon_bones": ("bandit", (70, 64, 52), (240, 232, 208)),
    "summon_illusion": ("mercenary", (44, 30, 92), (206, 190, 255)),
}


def main():
    for name, (source, dark, light) in TINTS.items():
        image = Image.open(BASE / f"{source}.png").convert("RGBA")
        out = Image.new("RGBA", image.size)
        for y in range(image.height):
            for x in range(image.width):
                r, g, b, a = image.getpixel((x, y))
                if not a:
                    continue
                t = min(1.0, (0.3 * r + 0.59 * g + 0.11 * b) / 200.0)
                out.putpixel((x, y), tuple(round(d + (l - d) * t) for d, l in zip(dark, light)) + (a,))
        out.save(BASE / f"{name}.png")
    print(f"{len(TINTS)} peles de invocação")


if __name__ == "__main__":
    main()
