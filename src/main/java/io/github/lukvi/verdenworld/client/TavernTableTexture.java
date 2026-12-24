package io.github.lukvi.verdenworld.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

/** Atlas pixel art procedural para o mobiliário próprio da taverna de Villaes. */
final class TavernTableTexture {
    static final Identifier ID = Identifier.of("verden_world", "textures/block/tavern_table_procedural");
    private static boolean registered;

    private TavernTableTexture() { }

    static void register() {
        if (registered) return;
        NativeImage image = new NativeImage(32, 32, true);
        int dark = color(65, 43, 31);
        int wood = color(119, 76, 46);
        int light = color(158, 108, 67);
        int highlight = color(194, 143, 91);
        int seam = color(83, 54, 37);
        for (int y = 0; y < 32; y++) {
            for (int x = 0; x < 32; x++) {
                int band = (y / 4) % 4;
                int shade = band == 0 ? highlight : band == 3 ? dark : wood;
                if (x % 8 == 0 || (x + y * 3) % 19 == 0) shade = seam;
                if (y == 1 || y == 30) shade = light;
                image.setColor(x, y, shade);
            }
        }
        // Nós e veios curtos dão leitura de madeira trabalhada em escala pixel art.
        for (int x = 4; x < 29; x += 8) {
            image.setColor(x, 5, dark);
            image.setColor(x + 1, 5, highlight);
            image.setColor(x + 2, 6, light);
            image.setColor(x, 23, highlight);
            image.setColor(x + 1, 24, seam);
        }
        MinecraftClient.getInstance().getTextureManager()
                .registerTexture(ID, new NativeImageBackedTexture(image));
        registered = true;
    }

    private static int color(int red, int green, int blue) {
        return 0xFF000000 | blue << 16 | green << 8 | red;
    }
}
