package io.github.lukvi.verdenworld.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

/**
 * Textura pixel art procedural exclusiva de Lina, responsável pela taverna de Villaes.
 * A paleta costeira e o avental são escolhas visuais de gameplay, não cânone dos livros.
 */
final class LinaTexture {
    static final Identifier ID = Identifier.of(
            "verden_world", "textures/entity/residents/lina_procedural");
    private static boolean registered;

    private LinaTexture() { }

    static void register() {
        if (registered) return;
        NativeImage image = new NativeImage(64, 64, true);
        int skin = color(202, 157, 125);
        int hair = color(47, 35, 34);
        int hairLight = color(83, 55, 47);
        int teal = color(35, 91, 91);
        int tealLight = color(58, 126, 119);
        int seaGlass = color(130, 174, 157);
        int cream = color(231, 219, 190);
        int ochre = color(171, 112, 61);
        int ochreLight = color(205, 151, 83);
        int leather = color(83, 54, 39);
        int shadow = color(38, 31, 30);
        int copper = color(174, 111, 69);

        fill(image, 0, 0, 64, 64, skin);

        // Cabelo escuro enquadra o rosto; faixa clara diferencia a silhueta facial.
        fill(image, 0, 0, 32, 8, hair);
        fill(image, 1, 1, 31, 3, hairLight);
        fill(image, 0, 6, 5, 16, hair);
        fill(image, 27, 6, 32, 16, hair);
        fill(image, 7, 7, 25, 15, skin);
        fill(image, 8, 7, 24, 8, cream);
        fill(image, 10, 10, 13, 11, shadow);
        fill(image, 19, 10, 22, 11, shadow);
        fill(image, 14, 13, 18, 14, copper);
        fill(image, 2, 16, 6, 29, hair);
        fill(image, 26, 16, 30, 29, hair);

        // Fita de cabelo e mechas laterais nas regiões de sobrecamada da cabeça.
        fill(image, 32, 0, 60, 7, hair);
        fill(image, 34, 1, 58, 3, hairLight);
        fill(image, 32, 7, 60, 9, cream);
        fill(image, 32, 9, 36, 16, hair);
        fill(image, 56, 9, 60, 16, hair);
        fill(image, 48, 48, 64, 60, teal);
        fill(image, 50, 49, 62, 51, seaGlass);
        fill(image, 50, 56, 62, 58, hair);

        // Blusa verde-mar com gola de linho e costuras claras.
        fill(image, 16, 16, 40, 32, teal);
        fill(image, 17, 17, 39, 31, tealLight);
        fill(image, 18, 18, 22, 30, teal);
        fill(image, 34, 18, 38, 30, teal);
        fill(image, 23, 17, 33, 22, cream);
        fill(image, 25, 20, 31, 23, cream);
        fill(image, 24, 24, 32, 30, teal);
        fill(image, 27, 25, 29, 28, copper);
        fill(image, 16, 30, 40, 32, hair);

        // Avental ocre frontal e faixa na cintura.
        fill(image, 0, 32, 14, 52, ochre);
        fill(image, 1, 33, 13, 34, leather);
        fill(image, 2, 35, 12, 49, ochreLight);
        fill(image, 2, 50, 12, 51, leather);
        fill(image, 5, 39, 9, 40, cream);
        fill(image, 5, 45, 9, 46, copper);
        fill(image, 16, 30, 40, 32, leather);

        // Mangas verde-mar, punhos de linho e braços.
        fill(image, 40, 16, 56, 32, teal);
        fill(image, 41, 17, 47, 27, tealLight);
        fill(image, 48, 17, 55, 27, seaGlass);
        fill(image, 40, 28, 48, 32, cream);
        fill(image, 48, 28, 56, 32, cream);
        fill(image, 32, 48, 48, 64, teal);
        fill(image, 33, 49, 39, 58, tealLight);
        fill(image, 40, 49, 47, 58, seaGlass);
        fill(image, 32, 59, 40, 64, leather);
        fill(image, 40, 59, 48, 64, leather);

        // Calças escuras e botas resistentes para o trabalho diário.
        fill(image, 0, 16, 16, 32, leather);
        fill(image, 1, 17, 7, 27, hair);
        fill(image, 8, 17, 15, 27, leather);
        fill(image, 1, 28, 7, 32, shadow);
        fill(image, 8, 28, 15, 32, shadow);
        fill(image, 16, 48, 32, 64, leather);
        fill(image, 17, 49, 23, 58, hair);
        fill(image, 24, 49, 31, 58, leather);
        fill(image, 17, 59, 23, 64, shadow);
        fill(image, 24, 59, 31, 64, shadow);

        // Pequenos detalhes de cobre no avental e nas mangas.
        for (int x = 24; x <= 32; x += 4) {
            image.setColor(x, 19, copper);
            image.setColor(x, 29, copper);
        }
        image.setColor(27, 22, cream);
        image.setColor(28, 22, cream);
        image.setColor(42, 22, cream);
        image.setColor(45, 22, cream);
        image.setColor(35, 53, copper);
        image.setColor(44, 53, copper);

        MinecraftClient.getInstance().getTextureManager()
                .registerTexture(ID, new NativeImageBackedTexture(image));
        registered = true;
    }

    private static void fill(NativeImage image, int x1, int y1, int x2, int y2, int color) {
        for (int y = y1; y < y2; y++) {
            for (int x = x1; x < x2; x++) image.setColor(x, y, color);
        }
    }

    /** NativeImage usa a ordem ABGR nos inteiros de cor. */
    private static int color(int red, int green, int blue) {
        return 0xFF000000 | blue << 16 | green << 8 | red;
    }
}
