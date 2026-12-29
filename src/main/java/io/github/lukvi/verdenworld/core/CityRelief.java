package io.github.lukvi.verdenworld.core;

/**
 * Relevo das capitais, aplicado sobre o platô de cada uma. Dos livros: o Castelo do Crepúsculo fica
 * sobre uma colina acima de Jord; Nagdaar é uma capital de ruas íngremes em torno da fortaleza;
 * Veroogh ocupa um vale cercado de montanhas; um rio artificial corta Flerin rumo ao leste.
 * Alturas, larguras e traçados são adaptações de gameplay.
 */
public final class CityRelief {
    /** Meia largura da água e do cais do rio de Flerin. */
    public static final int RIVER_HALF = 7, QUAY = 4;
    /** O rio entra pelo oeste, atravessa a cidade e segue para o leste. */
    public static final int RIVER_FROM = -900, RIVER_TO = 28000;

    private CityRelief() { }

    /** Linha central do rio de Flerin, relativa ao centro da cidade. */
    public static double riverZ(double dx) {
        return -155 + 7 * Math.sin(dx / 130.0) + 3 * Math.sin(dx / 47.0);
    }

    /** Altura do terreno em (dx, dz) a partir do centro da localidade, dado o platô h. */
    public static double apply(String id, double dx, double dz, double h) {
        switch (id) {
            case "jord": {
                // Colina do castelo, com encosta longa sobre a cidade e leve ondulação.
                // Ao sul a encosta é mais curta, para o casario do porto ficar embaixo, à beira-mar.
                h += 40 * ramp(Math.hypot(dx - 45, dz > -55 ? (dz + 55) * 1.6 : dz + 55), 112, 360);
                return h + 3.0 * wave(dx, dz, 150) * fade(Math.hypot(dx, dz), 120, 640);
            }
            case "nagdaar": {
                h += 42 * ramp(Math.hypot(dx, dz), 112, 430);
                // Lombadas que deixam as ruas íngremes.
                return h + 8.0 * wave(dx, dz, 105) * fade(Math.hypot(dx, dz), 120, 640);
            }
            case "veroogh": {
                double r = Math.hypot(dx, dz);
                h += 20 * ramp(Math.hypot(dx - 8, dz + 45), 100, 280);
                if (r > 640) {
                    double rise = smooth((r - 640) / 330) * (1 - smooth((r - 1250) / 500));
                    h += rise * (70 + 34 * wave(dx, dz, 260) + 16 * wave(dx + 400, dz - 250, 90));
                }
                return h;
            }
            case "geerd": {
                // Vila de encosta: a parte norte sobe a montanha, com morros em volta.
                double r = Math.hypot(dx, dz);
                return h + 14 * uphill(-dz, 30, 140, r, 360) + 3.0 * wave(dx, dz, 120) * fade(r, 30, 200)
                        + 16.0 * Math.abs(wave(dx + 90, dz - 40, 230)) * smooth((r - 190) / 90) * (1 - smooth((r - 520) / 160));
            }
            case "hyjnottir": {
                // Chão pedregoso de trilhas desgastadas, com um afloramento a nordeste.
                double r = Math.hypot(dx, dz);
                return h + 4.5 * wave(dx, dz, 85) * fade(r, 30, 320) + knoll(dx - 90, dz + 85, 25, 70, 9);
            }
            case "suttbahr": {
                // Encosta cultivada que sobe para oeste.
                double r = Math.hypot(dx, dz);
                return h + 13 * uphill(-dx, 35, 140, r, 330) + 2.5 * wave(dx, dz, 110) * fade(r, 30, 320);
            }
            case "oerr": {
                // Colinas de mata.
                double r = Math.hypot(dx, dz);
                return h + 9 * Math.abs(wave(dx, dz, 140)) * fade(r, 30, 360);
            }
            case "juttok": {
                double r = Math.hypot(dx, dz);
                return h + 11 * uphill(-dz, 40, 130, r, 320) + 3.0 * wave(dx, dz, 110) * fade(r, 30, 320);
            }
            case "ost_sirener": {
                double r = Math.hypot(dx, dz);
                return h + knoll(dx, dz + 125, 20, 80, 11) + 3.0 * wave(dx, dz, 100) * fade(r, 30, 300);
            }
            case "hejury": {
                // Campos ondulados e a colina da torre de vigia.
                double r = Math.hypot(dx, dz);
                return h + 4.0 * wave(dx, dz, 140) * fade(r, 40, 320) + knoll(dx - 112, dz + 32, 14, 62, 12);
            }
            case "verfaeg":
            case "hjam": {
                // Ruas sobre areia ondulada e dunas em volta do povoado.
                double r = Math.hypot(dx, dz);
                return h + 4.5 * Math.abs(wave(dx + 40, dz, 80)) * fade(r, 35, 150)
                        + 11.0 * Math.abs(wave(dx, dz, 90)) * smooth((r - 165) / 60) * (1 - smooth((r - 520) / 140));
            }
            case "maariz": {
                // Cidade pirata que sobe do casario para o alto ao norte.
                return h + 13 * uphill(-dz, 30, 130, Math.hypot(dx, dz), 330);
            }
            case "okse":
                // Ao sul, as colinas floridas; ao norte, a praia e a enseada.
                return bay(dx, -dz, h + 14 * uphill(dz, 30, 150, Math.hypot(dx, dz), 380));
            case "villaes":
                // Enseada a sudoeste, na direção das águas mais próximas do mapa; o interior sobe.
                return bay((dx + dz) * -0.7071, (dz - dx) * 0.7071,
                        h + 9 * uphill((dx - dz) * 0.7071, 30, 110, Math.hypot(dx, dz), 320));
            default:
                return h;
        }
    }

    /**
     * Montainezz: vale entre cordilheiras. O casario fica no vale plano; a Academia do Norte num
     * terraço ao norte; dois terraços laterais; a Casa da Paz num cume a nordeste; o mirante de Nahy
     * a noroeste; em volta, cristas naturais que chegam a cento e tantos blocos acima das ruas e uma
     * passagem sinuosa ao sul, para Geerd e Veroogh. {@code base} é a cota do casario e {@code h} o
     * terreno natural.
     */
    public static double montainezz(double dx, double dz, double h, double base) {
        double r = Math.hypot(dx, dz);
        // Cristas distorcidas, para as serras não formarem um anel regular.
        double wx = dx + 90 * RANGE.fbm(dx / 300.0, dz / 300.0, 3);
        double wz = dz + 90 * RANGE.fbm(dx / 300.0 + 31, dz / 300.0 - 17, 3);
        double ridge = RANGE.ridged(wx / 390.0 + 5, wz / 390.0 + 9, 4);
        double s = base + smooth((r - 325) / 230)
                * (34 + 150 * ridge + 9 * RANGE.fbm(dx / 46.0, dz / 46.0, 3));
        // Os cumes mais altos se arredondam antes do limite do mundo.
        if (s > base + 115) s = base + 115 + (s - base - 115) * 0.45;
        s = terrace(s, base + ACADEMY_RISE, dx, dz + 175, 85, 50);
        s = terrace(s, base - 8, dx - 230, dz, 80, 105);
        s = terrace(s, base + 8, dx + 230, dz, 80, 105);
        s = Math.max(s, base + PEAK_RISE * (1 - smooth((Math.hypot(dx - PEAK_X, dz - PEAK_Z) - 24) / 95)));
        s = Math.max(s, base + 46 * (1 - smooth((Math.hypot(dx - NAHY_X, dz - NAHY_Z) - 10) / 80)));
        double bend = 55 * Math.sin((dz - 250) / 190.0) * smooth((dz - 250) / 220);
        double pass = (1 - smooth((Math.abs(dx - bend) - 24) / (45 + 0.1 * Math.max(0, dz)))) * smooth((dz - 130) / 40);
        double floor = base - 18 * smooth((dz - 150) / 330);
        floor += (h - floor) * smooth((dz - 600) / 700);
        s += (floor - s) * pass;
        // Templo Yak: patamar talhado na encosta oeste, com a montanha continuando atrás dele.
        s = Math.max(s, base + 72 * (1 - smooth((Math.hypot(dx - YAK_X + 75, dz - YAK_Z) - 22) / 70)));
        s = terrace(s, base + YAK_RISE, dx - YAK_X, dz - YAK_Z, 38, 34);
        return s + (h - s) * smooth((r - 950) / 450);
    }

    private static final Noise RANGE = new Noise(0x4D4F4E54L);

    /** Altura da montanha de Muzaloth e do rochedo de Motry acima do terreno em volta. */
    public static final int MUZALOTH_RISE = 62, MOTRY_RISE = 14;

    /**
     * Muzaloth: a montanha em que a torre está cravada. Cume largo, encostas com cristas e uma
     * fenda plana ao sul, por onde se chega à entrada escavada na rocha.
     */
    public static double muzaloth(double dx, double dz, double h, double base) {
        double r = Math.hypot(dx, dz);
        double peak = base + MUZALOTH_RISE * (1 - smooth((r - 36) / 190));
        if (r > 48) peak += (9 * wave(dx, dz, 70) + 5 * wave(dx - 120, dz + 80, 31)) * smooth((r - 48) / 30)
                * (1 - smooth((r - 170) / 60));
        double s = Math.max(h, peak);
        double pass = (1 - smooth((Math.abs(dx) - 9) / 14)) * smooth((dz - 41) / 3);
        return s + (base - s) * pass;
    }

    /**
     * Karamarraw: "colinas imensas que dominavam a paisagem", por cima do terreno do mapa. O centro,
     * onde ficam a clareira e a cachoeira, não muda.
     */
    public static double karamarraw(double dx, double dz, double h) {
        double r = Math.hypot(dx, dz);
        double hills = Math.max(knoll(dx + 190, dz + 90, 18, 115, 58), knoll(dx - 185, dz + 55, 14, 110, 46));
        hills = Math.max(hills, Math.max(knoll(dx - 50, dz - 215, 22, 120, 36), knoll(dx, dz + 235, 30, 115, 52)));
        // O Círculo de Razor, a leste, fica no terreno original.
        double circle = smooth((Math.hypot(dx - 100, dz) - 50) / 65);
        return h + (hills + 6 * wave(dx, dz, 75) * fade(r, 75, 340)) * circle;
    }

    /**
     * Minas de Yettus: a serra onde a boca da mina se abre, ao norte, e rochas sedimentares de
     * paredes íngremes espalhadas pelo deserto em volta.
     */
    public static double yettus(double dx, double dz, double h) {
        double rise = knoll(dx, dz + 92, 30, 40, 27);
        for (int[] b : YETTUS_BUTTES)
            rise = Math.max(rise, knoll(dx - b[0], dz - b[1], b[2], 9, b[3]));
        return h + rise;
    }

    /** {dx, dz, raio do topo, altura} de cada rochedo de Yettus. */
    private static final int[][] YETTUS_BUTTES = {{-125, -55, 18, 24}, {138, -80, 24, 31}, {-150, 85, 13, 17},
            {115, 110, 16, 21}, {-65, -170, 20, 28}, {90, -175, 12, 19}, {185, 30, 14, 16}, {-195, -20, 22, 26}};

    /** Motry: um bloco de rocha de paredes quase verticais, com uma enseada plana ao sul. */
    public static double motry(double dx, double dz, double h, double base) {
        double out = Math.max(Math.abs(dx), Math.abs(dz)) - 37 - 2.5 * wave(dx, dz, 23);
        double s = Math.max(h, base + MOTRY_RISE * (1 - smooth(out / 7)));
        double landing = (1 - smooth((Math.abs(dx) - 7) / 6)) * smooth((dz - 44) / 3);
        return s + (base - s) * landing;
    }

    /** Centro e altura do patamar do Templo Yak. */
    public static final int YAK_X = -375, YAK_Z = -30, YAK_RISE = 34;

    /** Terraço da Academia, cume da Casa da Paz e mirante de Nahy, relativos ao centro. */
    public static final int ACADEMY_RISE = 12, PEAK_X = 185, PEAK_Z = -235, PEAK_RISE = 64,
            NAHY_X = -215, NAHY_Z = -215;

    private static double terrace(double s, double level, double dx, double dz, double halfX, double halfZ) {
        double outside = Math.hypot(Math.max(0, Math.abs(dx) - halfX), Math.max(0, Math.abs(dz) - halfZ));
        return s + (level - s) * (1 - smooth(outside / 16));
    }

    /** Distância do centro onde a praia de um povoado costeiro começa. */
    public static final int SHORE = 130;

    /**
     * Praia e enseada de Okse e Villaes: {@code d} cresce em direção à água e {@code side} corre ao
     * longo da costa. O terreno desce do casario até o fundo raso, com contorno irregular.
     */
    private static double bay(double side, double d, double h) {
        double edge = SHORE + 9 * Math.sin(side / 47.0) + 5 * Math.sin(side / 19.0);
        double down = smooth((d - edge) / 44);
        double along = 1 - smooth((Math.abs(side) - 110) / 90);
        double far = 1 - smooth((d - 330) / 90);
        double k = down * along * far;
        return h + (57 - h) * k;
    }

    /** Sobe {@code rise} fração de 0 a 1 ao longo de {@code along}, e volta a zero longe do povoado. */
    private static double uphill(double along, double from, double length, double r, double far) {
        return smooth((along - from) / length) * (1 - smooth((r - far) / 170));
    }

    /** Colina redonda: topo de raio {@code top} e encosta de largura {@code slope}. */
    private static double knoll(double dx, double dz, double top, double slope, double rise) {
        return rise * (1 - smooth((Math.hypot(dx, dz) - top) / slope));
    }

    private static double ramp(double distance, double top, double foot) {
        return 1 - smooth((distance - top) / (foot - top));
    }

    /** Zero junto ao castelo e fora da cidade, um no casario. */
    private static double fade(double distance, double from, double to) {
        return smooth((distance - from) / 70) * (1 - smooth((distance - to) / 120));
    }

    private static double wave(double x, double z, double length) {
        double k = 2 * Math.PI / length;
        return 0.6 * Math.sin(x * k * 0.83 + z * k * 0.31) * Math.cos(z * k * 0.74 - x * k * 0.22)
                + 0.4 * Math.sin((x + z) * k * 0.57 + 1.7);
    }

    private static double smooth(double v) {
        v = v < 0 ? 0 : v > 1 ? 1 : v;
        return v * v * (3 - 2 * v);
    }
}
