package io.github.lukvi.verdenworld.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

/**
 * Textura procedural 128x128 em pixel art, criada pelo próprio mod para evitar
 * dependência de modelos, texturas ou ferramentas externas.
 */
final class LeviathanTexture {
    static final Identifier ID = Identifier.of("verden_world", "textures/entity/leviathan_procedural");
    private static boolean registered;

    private LeviathanTexture() { }

    static void register() {
        if (registered) return;
        NativeImage image = new NativeImage(128, 128, true);
        for (int y = 0; y < 128; y++) {
            for (int x = 0; x < 128; x++) {
                int shade = ((x / 4 + y / 4) & 1) == 0 ? 0 : 8;
                int red = 18 + shade;
                int green = 75 + shade * 2;
                int blue = 83 + shade * 2;
                if ((x % 8 == 0 || y % 8 == 0) && y > 20) {
                    red += 9; green += 18; blue += 13;
                }
                if (y < 20 && (x % 16 < 3 || x % 16 > 12)) {
                    red += 16; green += 25; blue += 18;
                }
                if (y >= 8 && y <= 12 && (x >= 12 && x <= 20 || x >= 108 && x <= 116)) {
                    red = 245; green = 185; blue = 72;
                }
                if (y >= 9 && y <= 11 && (x >= 14 && x <= 18 || x >= 110 && x <= 114)) {
                    red = 24; green = 18; blue = 20;
                }
                image.setColor(x, y, 0xFF000000 | red << 16 | green << 8 | blue);
            }
        }
        MinecraftClient.getInstance().getTextureManager()
                .registerTexture(ID, new NativeImageBackedTexture(image));
        registered = true;
    }
}
