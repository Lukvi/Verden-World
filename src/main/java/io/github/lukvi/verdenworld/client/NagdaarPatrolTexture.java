package io.github.lukvi.verdenworld.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

/**
 * Textura pixel art procedural exclusiva da patrulha de Nagdaar.
 * A paleta de ferro escuro, tecido verde-musgo e filetes de latão é uma
 * adaptação visual de gameplay; não define uniforme canônico.
 */
final class NagdaarPatrolTexture {
    static final Identifier ID = Identifier.of(
            "verden_world", "textures/entity/residents/nagdaar_patrol_procedural");
    private static boolean registered;

    private NagdaarPatrolTexture() { }

    static void register() {
        if (registered) return;
        NativeImage image = new NativeImage(64, 64, true);
        int skin = color(177, 132, 98);
        int iron = color(35, 42, 40);
        int ironLight = color(67, 77, 70);
        int moss = color(63, 78, 59);
        int mossLight = color(91, 104, 75);
        int brass = color(184, 145, 72);
        int leather = color(70, 46, 34);
        int boot = color(39, 32, 29);
        int shadow = color(24, 27, 26);

        fill(image, 0, 0, 64, 64, skin);

        // Elmo baixo com faixa de latão e abertura estreita para o olhar.
        fill(image, 0, 0, 32, 6, iron);
        fill(image, 2, 1, 30, 3, ironLight);
        fill(image, 0, 6, 32, 8, brass);
        fill(image, 3, 8, 29, 15, skin);
        fill(image, 0, 8, 4, 15, iron);
        fill(image, 28, 8, 32, 15, iron);
        fill(image, 9, 10, 13, 11, shadow);
        fill(image, 19, 10, 23, 11, shadow);
        fill(image, 14, 13, 18, 14, leather);

        // Peitoral acolchoado sob placas de ferro e tecido verde-musgo.
        fill(image, 16, 16, 40, 32, moss);
        fill(image, 18, 17, 30, 30, iron);
        fill(image, 19, 18, 29, 28, mossLight);
        fill(image, 18, 17, 30, 18, brass);
        fill(image, 18, 29, 30, 30, brass);
        fill(image, 18, 18, 20, 29, ironLight);
        fill(image, 28, 18, 30, 29, ironLight);
        fill(image, 22, 20, 26, 25, iron);
        fill(image, 23, 21, 25, 24, brass);
        fill(image, 16, 30, 32, 32, leather);

        // Mangas e braçadeiras, com punhos de couro.
        fill(image, 40, 16, 56, 32, moss);
        fill(image, 40, 17, 48, 21, iron);
        fill(image, 41, 18, 47, 19, brass);
        fill(image, 41, 22, 47, 27, mossLight);
        fill(image, 40, 28, 48, 32, leather);
        fill(image, 32, 48, 48, 64, moss);
        fill(image, 34, 49, 46, 53, iron);
        fill(image, 35, 50, 45, 51, brass);
        fill(image, 34, 54, 46, 59, mossLight);
        fill(image, 32, 60, 48, 64, leather);

        // Calças reforçadas, joelheiras e botas de viagem.
        fill(image, 0, 16, 16, 32, leather);
        fill(image, 1, 17, 15, 24, moss);
        fill(image, 2, 24, 14, 28, iron);
        fill(image, 3, 25, 13, 26, brass);
        fill(image, 0, 28, 16, 32, boot);
        fill(image, 16, 48, 32, 64, leather);
        fill(image, 18, 49, 30, 55, moss);
        fill(image, 19, 55, 29, 59, iron);
        fill(image, 20, 56, 28, 57, brass);
        fill(image, 16, 60, 32, 64, boot);

        // Escudo de braço e lança curta da patrulha, em regiões UV próprias.
        fill(image, 48, 32, 64, 48, iron);
        fill(image, 50, 34, 62, 46, moss);
        fill(image, 51, 35, 61, 36, brass);
        fill(image, 53, 38, 59, 44, brass);
        fill(image, 55, 39, 57, 43, iron);
        fill(image, 48, 48, 64, 64, leather);
        fill(image, 54, 50, 58, 63, brass);
        fill(image, 52, 48, 60, 51, iron);
        fill(image, 53, 48, 59, 49, ironLight);

        // Pequenos pontos de costura e rebites para leitura em baixa resolução.
        for (int x = 20; x < 29; x += 4) {
            image.setColor(x, 19, brass);
            image.setColor(x, 27, brass);
        }
        image.setColor(42, 23, brass);
        image.setColor(45, 23, brass);
        image.setColor(5, 22, ironLight);
        image.setColor(10, 22, ironLight);
        image.setColor(22, 53, ironLight);
        image.setColor(26, 53, ironLight);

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
