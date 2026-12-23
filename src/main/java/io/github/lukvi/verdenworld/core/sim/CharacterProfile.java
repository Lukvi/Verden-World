package io.github.lukvi.verdenworld.core.sim;

import java.util.ArrayList;
import java.util.List;

/**
 * Personagem do jogador: pessoa comum, sem dinheiro, propriedade, profissão nem origem.
 * Aparência guardada como índices nas listas abaixo (opções genéricas, não são canon).
 */
public record CharacterProfile(String name, int height, int skin, int hairColor, int hairStyle, int eyes,
                               int tunic, int trousers, int scarf, long money, String profession, List<String> properties) {
    public static final String[] HEIGHTS = {"baixa", "média", "alta"};
    public static final float[] SCALES = {0.92f, 1.0f, 1.05f};
    public static final String[] SKINS = {"clara", "morena clara", "parda", "morena", "negra"};
    public static final String[] HAIR_COLORS = {"preto", "castanho", "ruivo", "loiro", "branco"};
    public static final String[] HAIR_STYLES = {"raspado", "curto", "médio", "longo", "trançado"};
    public static final String[] EYES = {"castanhos", "pretos", "verdes", "azuis", "cinzentos"};
    public static final String[] COLOR_NAMES = {"areia", "branco", "amarelo", "marrom", "azul", "vermelho", "verde"};
    public static final int[] COLORS = {0xC9B078, 0xEDE8D8, 0xD9A521, 0x6B4A2B, 0x274A8C, 0x8C2B27, 0x4E6B35};
    /** Opções de cada campo, na ordem dos índices: altura, pele, cabelo, penteado, olhos, túnica, calça, lenço. */
    public static final String[][] OPTIONS = {HEIGHTS, SKINS, HAIR_COLORS, HAIR_STYLES, EYES, COLOR_NAMES, COLOR_NAMES, COLOR_NAMES};
    public static final String[] LABELS = {"Altura", "Pele", "Cor do cabelo", "Penteado", "Olhos", "Túnica", "Calça", "Lenço"};

    public CharacterProfile { properties = List.copyOf(properties); }

    /** Nome: 2 a 24 letras, com espaço, hífen ou apóstrofo. */
    public static boolean validName(String n) { return n != null && n.strip().matches("\\p{L}[\\p{L} '\\-]{1,23}"); }

    public static CharacterProfile create(String name, int[] c) {
        if (!validName(name)) throw new IllegalArgumentException("Nome inválido (2 a 24 letras).");
        if (c.length != OPTIONS.length) throw new IllegalArgumentException("Aparência incompleta.");
        for (int i = 0; i < c.length; i++)
            if (c[i] < 0 || c[i] >= OPTIONS[i].length) throw new IllegalArgumentException("Opção inválida: " + LABELS[i]);
        return new CharacterProfile(name.strip(), c[0], c[1], c[2], c[3], c[4], c[5], c[6], c[7], 0, "", List.of());
    }
    public int[] choices() { return new int[]{height, skin, hairColor, hairStyle, eyes, tunic, trousers, scarf}; }
    public float scale() { return SCALES[height]; }

    public String describe() {
        return name + ": estatura " + HEIGHTS[height] + ", pele " + SKINS[skin] + ", cabelo " + HAIR_STYLES[hairStyle] + " " + HAIR_COLORS[hairColor]
                + ", olhos " + EYES[eyes] + ". Dinheiro: " + money + ". Profissão: " + (profession.isEmpty() ? "nenhuma" : profession)
                + ". Propriedades: " + (properties.isEmpty() ? "nenhuma" : String.join(", ", properties));
    }

    /** Uma linha separada por tabulação (nomes e textos não podem conter tab). */
    public String serialize() {
        StringBuilder b = new StringBuilder(name);
        for (int v : choices()) b.append('\t').append(v);
        b.append('\t').append(money).append('\t').append(profession);
        for (String p : properties) b.append('\t').append(p);
        return b.toString();
    }
    public static CharacterProfile parse(String line) {
        String[] f = line.split("\t", -1);
        if (f.length < 11) throw new IllegalArgumentException("Personagem corrompido");
        int[] c = new int[OPTIONS.length];
        for (int i = 0; i < c.length; i++) c[i] = Integer.parseInt(f[i + 1]);
        CharacterProfile base = create(f[0], c);
        List<String> props = new ArrayList<>();
        for (int i = 11; i < f.length; i++) props.add(f[i]);
        return new CharacterProfile(base.name, c[0], c[1], c[2], c[3], c[4], c[5], c[6], c[7], Long.parseLong(f[9]), f[10], props);
    }
}
