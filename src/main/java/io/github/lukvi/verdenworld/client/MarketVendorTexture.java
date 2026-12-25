package io.github.lukvi.verdenworld.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

/**
 * Textura pixel art procedural exclusiva dos comerciantes de Verden.
 * Avental, gorro e paleta de lona/couro são identidade visual de gameplay,
 * não uniforme ou costume atribuído pelo cânone.
 */
final class MarketVendorTexture {
    static final Identifier ID = Identifier.of(
            "verden_world", "textures/entity/residents/market_vendor_procedural");
    private static boolean registered;

    private MarketVendorTexture() { }

    static void register() {
        if (registered) return;
        NativeImage image = new NativeImage(64, 64, true);
        int skin = color(190, 145, 111);
        int hair = color(63, 43, 34);
        int canvas = color(205, 190, 151);
        int canvasLight = color(232, 218, 181);
        int umber = color(91, 62, 43);
        int brass = color(184, 143, 69);
        int cream = color(231, 222, 195);
        int leather = color(75, 49, 35);
        int shadow = color(35, 31, 29);

        fill(image, 0, 0, 64, 64, skin);

        // Gorro de tecido: aba e copa na região UV da cabeça.
        fill(image, 0, 0, 32, 7, umber);
        fill(image, 2, 1, 30, 3, canvas);
        fill(image, 4, 3, 28, 6, canvasLight);
        fill(image, 0, 6, 32, 8, brass);
        fill(image, 3, 8, 7, 15, hair);
        fill(image, 25, 8, 29, 15, hair);
        fill(image, 8, 8, 24, 16, skin);
        fill(image, 10, 10, 13, 11, shadow);
        fill(image, 19, 10, 22, 11, shadow);
        fill(image, 14, 13, 18, 14, umber);

        // Aba e copa do gorro usam UVs de sobrecamada reservados do atlas.
        fill(image, 32, 0, 60, 16, umber);
        fill(image, 34, 1, 58, 3, canvas);
        fill(image, 36, 3, 56, 5, canvasLight);
        fill(image, 32, 7, 60, 9, brass);
        fill(image, 48, 48, 64, 60, canvas);
        fill(image, 50, 49, 62, 51, canvasLight);
        fill(image, 50, 56, 62, 58, umber);

        // UV reservado para o avental 3D: não reutiliza pixels de pernas ou tronco.
        fill(image, 0, 32, 14, 52, canvas);
        fill(image, 1, 33, 13, 34, umber);
        fill(image, 2, 35, 12, 49, canvasLight);
        fill(image, 2, 50, 12, 51, umber);
        fill(image, 5, 39, 9, 40, brass);
        fill(image, 5, 45, 9, 46, leather);

        // Camisa de linho, colete e avental frontal com bolso.
        fill(image, 16, 16, 40, 32, cream);
        fill(image, 17, 17, 39, 31, canvas);
        fill(image, 18, 18, 22, 30, cream);
        fill(image, 34, 18, 38, 30, cream);
        fill(image, 23, 17, 33, 31, umber);
        fill(image, 24, 18, 32, 30, canvas);
        fill(image, 25, 20, 31, 29, canvasLight);
        fill(image, 24, 19, 32, 20, brass);
        fill(image, 25, 25, 31, 26, umber);
        fill(image, 27, 27, 29, 28, leather);
        fill(image, 16, 30, 40, 32, leather);

        // Mangas claras com punhos escuros e costuras.
        fill(image, 40, 16, 56, 32, cream);
        fill(image, 41, 17, 47, 27, canvas);
        fill(image, 48, 17, 55, 27, canvasLight);
        fill(image, 40, 28, 48, 32, leather);
        fill(image, 48, 28, 56, 32, umber);
        fill(image, 32, 48, 48, 64, cream);
        fill(image, 33, 49, 39, 58, canvas);
        fill(image, 40, 49, 47, 58, canvasLight);
        fill(image, 32, 59, 40, 64, leather);
        fill(image, 40, 59, 48, 64, umber);

        // Calças de viagem e botas em couro castanho.
        fill(image, 0, 16, 16, 32, umber);
        fill(image, 1, 17, 7, 27, leather);
        fill(image, 8, 17, 15, 27, umber);
        fill(image, 1, 28, 7, 32, shadow);
        fill(image, 8, 28, 15, 32, shadow);
        fill(image, 16, 48, 32, 64, umber);
        fill(image, 17, 49, 23, 58, leather);
        fill(image, 24, 49, 31, 58, umber);
        fill(image, 17, 59, 23, 64, shadow);
        fill(image, 24, 59, 31, 64, shadow);

        // Rebites, fivela e pespontos em pixels individuais.
        for (int x = 24; x <= 32; x += 4) {
            image.setColor(x, 19, brass);
            image.setColor(x, 29, brass);
        }
        image.setColor(27, 22, brass);
        image.setColor(28, 22, brass);
        image.setColor(42, 22, umber);
        image.setColor(45, 22, umber);
        image.setColor(35, 53, brass);
        image.setColor(44, 53, brass);

        MinecraftClient.getInstance().getTextureManager()
                .registerTexture(ID, new NativeImageBackedTexture(image));
        registered = true;
    }

    private static void fill(NativeImage image, int x1, int y1, int x2, int y2, int color) {
        for (int y = y1; y < y2; y++)
            for (int x = x1; x < x2; x++) image.setColor(x, y, color);
    }

    /** NativeImage usa a ordem ABGR nos inteiros de cor. */
    private static int color(int red, int green, int blue) {
        return 0xFF000000 | blue << 16 | green << 8 | red;
    }
}
