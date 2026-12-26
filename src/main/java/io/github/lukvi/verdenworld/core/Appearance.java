package io.github.lukvi.verdenworld.core;

/**
 * Aparência escolhida pelo jogador, por cima da skin. Cada campo é o índice de uma opção
 * (0 = como na skin). Vai num único inteiro, 4 bits por campo.
 */
public record Appearance(int hair, int hairColor, int beard, int eyes, int paint, int scar, boolean hidden) {
    public static final String[] FIELDS = {"Cabelo", "Cor do cabelo", "Barba", "Olhos", "Pintura", "Cicatriz"};
    private static final String[][] NAMES = {
            {"Da skin", "Curto", "Longo", "Rabo de cavalo", "Trança", "Coque", "Moicano", "Guerreiro"},
            {"Preto", "Castanho escuro", "Castanho", "Loiro", "Ruivo", "Grisalho", "Branco", "Azul-noite"},
            {"Nenhuma", "Por fazer", "Cheia", "Longa", "Bigode", "Cavanhaque"},
            {"Da skin", "Castanhos", "Azuis", "Verdes", "Cinzentos", "Âmbar", "Vermelhos"},
            {"Nenhuma", "Faixa de guerra", "Riscos no rosto", "Traço no olho", "Meia face", "Marca na testa"},
            {"Nenhuma", "No olho", "Na bochecha", "Na boca"}};
    private static final int[] HAIR_RGB = {0x1B1714, 0x3A2418, 0x6B4226, 0xD9B36A, 0xA8442A, 0x8C8C8C, 0xE8E6E0, 0x26335C};
    private static final int[] EYE_RGB = {0, 0x5A3418, 0x3B6FD1, 0x3E8E4A, 0x8A949C, 0xC98A1E, 0xB3261E};

    // Depois das tabelas: o construtor as usa.
    public static final Appearance NONE = new Appearance(0, 0, 0, 0, 0, 0, false);

    public Appearance {
        hair = clamp(hair, 0);
        hairColor = clamp(hairColor, 1);
        beard = clamp(beard, 2);
        eyes = clamp(eyes, 3);
        paint = clamp(paint, 4);
        scar = clamp(scar, 5);
    }

    private static int clamp(int value, int field) {
        return value >= 0 && value < NAMES[field].length ? value : 0;
    }

    public static int count(int field) { return NAMES[field].length; }

    public int get(int field) {
        return new int[]{hair, hairColor, beard, eyes, paint, scar}[field];
    }

    public String name(int field) { return NAMES[field][get(field)]; }

    /** Avança ou volta uma opção, dando a volta nas pontas. */
    public Appearance step(int field, int direction) {
        int[] v = {hair, hairColor, beard, eyes, paint, scar};
        v[field] = Math.floorMod(v[field] + direction, count(field));
        return of(v, hidden);
    }

    private static Appearance of(int[] v, boolean hidden) {
        return new Appearance(v[0], v[1], v[2], v[3], v[4], v[5], hidden);
    }

    /** Liga ou desliga os adicionais sem perder as escolhas; desligado, aparece só a skin. */
    public Appearance toggleHidden() {
        return new Appearance(hair, hairColor, beard, eyes, paint, scar, !hidden);
    }

    public int pack() {
        return hair | hairColor << 4 | beard << 8 | eyes << 12 | paint << 16 | scar << 20 | (hidden ? 1 << 24 : 0);
    }

    public static Appearance unpack(int packed) {
        return new Appearance(packed & 15, packed >> 4 & 15, packed >> 8 & 15,
                packed >> 12 & 15, packed >> 16 & 15, packed >> 20 & 15, (packed & 1 << 24) != 0);
    }

    public int hairRgb() { return HAIR_RGB[hairColor]; }

    public int eyeRgb() { return EYE_RGB[eyes]; }
}
