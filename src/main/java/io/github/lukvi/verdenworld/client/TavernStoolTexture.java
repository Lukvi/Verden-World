package io.github.lukvi.verdenworld.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

/** Textura pixel art procedural para as banquetas de madeira da taverna. */
final class TavernStoolTexture {
    static final Identifier ID = Identifier.of("verden_world", "textures/block/tavern_stool_procedural");
    private static boolean registered;

    private TavernStoolTexture() { }

    static void register() {
        if (registered) return;
        NativeImage image = new NativeImage(32, 32, true);
        int dark = color(55, 36, 27);
        int wood = color(101, 65, 40);
        int warm = color(137, 91, 54);
        int light = color(174, 122, 76);
        int brass = color(180, 132, 62);
        for (int y = 0; y < 32; y++) {
            for (int x = 0; x < 32; x++) {
                int stripe = (x / 4 + y / 8) % 4;
                int pixel = stripe == 0 ? light : stripe == 3 ? dark : wood;
                if (x % 8 == 0 || (x + y * 2) % 23 == 0) pixel = warm;
                if (y == 0 || y == 31) pixel = brass;
                image.setColor(x, y, pixel);
            }
        }
        // Veios e marcas de encaixe distinguem a banqueta da mesa comunitária.
        for (int x = 3; x < 30; x += 9) {
            image.setColor(x, 6, dark);
            image.setColor(x + 1, 6, light);
            image.setColor(x, 24, brass);
            image.setColor(x + 1, 25, dark);
        }
        MinecraftClient.getInstance().getTextureManager()
                .registerTexture(ID, new NativeImageBackedTexture(image));
        registered = true;
    }

    private static int color(int red, int green, int blue) {
        return 0xFF000000 | blue << 16 | green << 8 | red;
    }
}
