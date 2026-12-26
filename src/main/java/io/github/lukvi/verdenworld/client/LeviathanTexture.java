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
    static final Identifier EYES_ID = Identifier.of("verden_world", "textures/entity/leviathan_eyes_procedural");
    private static boolean registered;

    private LeviathanTexture() { }

    static void register() {
        if (registered) return;
        NativeImage image = new NativeImage(128, 128, true);
        NativeImage eyes = new NativeImage(128, 128, true);
        for (int y = 0; y < 128; y++) {
            for (int x = 0; x < 128; x++) {
                // Escamas sobrepostas: fileiras de 4 px, alternadas meia escama.
                int column = Math.floorMod(x + (y / 4 % 2) * 3, 6);
                int row = y % 4;
                boolean edge = row == 3 || (row == 2 && (column == 0 || column == 5));
                int light = edge ? -10 : row == 0 ? 14 : 4;
                int red = 20 + light / 2;
                int green = 78 + light;
                int blue = 88 + light;
                image.setColor(x, y, 0xFF000000 | blue << 16 | green << 8 | red);
                eyes.setColor(x, y, 0);
            }
        }
        // Frente e laterais da cabeça (cubo 12x10x12 em uv 0,0).
        for (int u : new int[] {13, 20, 8, 25}) {
            for (int dx = 0; dx < 3; dx++) {
                for (int dy = 0; dy < 2; dy++) {
                    int colour = dx == 1 ? 0xFFB4F4FF : 0xFF3CBEF5; // ABGR: âmbar
                    image.setColor(u + dx, 15 + dy, colour);
                    eyes.setColor(u + dx, 15 + dy, colour);
                }
            }
        }
        var textures = MinecraftClient.getInstance().getTextureManager();
        textures.registerTexture(ID, new NativeImageBackedTexture(image));
        textures.registerTexture(EYES_ID, new NativeImageBackedTexture(eyes));
        registered = true;
    }
}
