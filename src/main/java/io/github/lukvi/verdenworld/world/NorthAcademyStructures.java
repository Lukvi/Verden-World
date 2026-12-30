package io.github.lukvi.verdenworld.world;

/**
 * Academia de Discípulos do Norte. Dos livros: construção imponente de pedra e mármore, corredores de
 * mármore esbranquiçado que se cruzam, paredes altas com símbolos místicos, janelas altas sobre o
 * pátio, um campo onde crianças treinam erguendo pedras, portões, alas internas, quartos de alunos,
 * postes de chama pálida, bandeiras e torres. A planta e as medidas são adaptações de gameplay.
 *
 * <p>Na geração o primeiro bloco sólido prevalece: detalhes vêm antes das paredes.</p>
 */
final class NorthAcademyStructures {
    private NorthAcademyStructures() { }

    private static final String WALL = "minecraft:calcite", MARBLE = "minecraft:smooth_quartz",
            PILLAR = "minecraft:quartz_pillar", FLOOR = "minecraft:polished_diorite",
            SYMBOL = "minecraft:chiseled_quartz_block", CRYSTAL = "minecraft:pearlescent_froglight", PANE = "minecraft:light_blue_stained_glass_pane";

    /** Coordenadas relativas ao centro da cidade; o terraço fica em volta de z = -175. */
    static void render(Canvas c) {
        int b = c.ground(0, -150);
        if (b == Integer.MIN_VALUE) return;
        gate(c, b);
        mainBlock(c, b);
        // As torres vêm antes das alas: a porta delas é aberta na parede que as duas dividem.
        for (int z : new int[]{-214, -192}) {
            tower(c, WX0 - 8, z, b, true);
            tower(c, EX1, z, b, false);
        }
        classWing(c, b);
        greatHall(c, b);
        westWing(c, b);
        courtyard(c, b);
        dawnHall(c);
    }

    private static void leaf(Canvas c, int x, int y, int z, String facing, String hinge) {
        String id = "minecraft:dark_oak_door[facing=" + facing + ",hinge=" + hinge + ",open=false,powered=false,half=";
        c.set(x, y, z, id + "lower]");
        c.set(x, y + 1, z, id + "upper]");
    }

    /**
     * Porta com moldura de pedra: batentes e verga de quartzo. {@code width} 2 faz uma porta dupla,
     * com as folhas abrindo para lados opostos. A posição dada é a da primeira folha (menor x ou z).
     */
    private static void doorway(Canvas c, int x, int y, int z, String facing, int width) {
        boolean alongX = facing.equals("north") || facing.equals("south");
        // A dobradiça "esquerda" fica no lado menor quando a porta olha para o norte ou para o leste.
        boolean leftIsLow = facing.equals("north") || facing.equals("east");
        for (int i = 0; i < width; i++)
            leaf(c, alongX ? x + i : x, y, alongX ? z : z + i, facing, (i == 0) == leftIsLow ? "left" : "right");
        for (int i : new int[]{-1, width})
            for (int dy = 0; dy <= 1; dy++) c.set(alongX ? x + i : x, y + dy, alongX ? z : z + i, PILLAR);
        for (int i = -1; i <= width; i++)
            c.set(alongX ? x + i : x, y + 2, alongX ? z : z + i, "minecraft:chiseled_quartz_block");
    }

    private static void bed(Canvas c, int x, int y, int head, int foot) {
        String facing = head < foot ? "north" : "south";
        c.set(x, y, foot, "minecraft:blue_bed[facing=" + facing + ",part=foot]");
        c.set(x, y, head, "minecraft:blue_bed[facing=" + facing + ",part=head]");
    }

    /** Parede com pilastras, janelas altas em cada pavimento e símbolos no friso. */
    private static void facade(Canvas c, int x0, int z0, int x1, int z1, int b, int top) {
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) {
            boolean side = x == x0 || x == x1, end = z == z0 || z == z1;
            if (!side && !end || !c.sees(x, z)) continue;
            int along = end ? x - x0 : z - z0;
            for (int y = b; y <= top; y++) {
                int level = (y - b) % 7;
                String id;
                if (side && end || along % 6 == 0) id = PILLAR;
                else if ((along % 6 == 2 || along % 6 == 3 || along % 6 == 4) && level >= 2 && level <= 5) id = PANE;
                else if (level == 6 && along % 3 == 0) id = SYMBOL;
                else id = WALL;
                c.set(x, y, z, id);
            }
        }
    }

    /** Telhado em degraus de telha de barro. */
    private static void roof(Canvas c, int x0, int z0, int x1, int z1, int y) {
        for (int x = x0 - 1; x <= x1 + 1; x++) for (int z = z0 - 1; z <= z1 + 1; z++) {
            if (!c.sees(x, z)) continue;
            int rise = Math.min(5, Math.min(Math.min(x - x0 + 1, x1 + 1 - x), Math.min(z - z0 + 1, z1 + 1 - z)) / 2);
            c.set(x, y + rise, z, rise == 0 ? "minecraft:smooth_quartz_slab" : "minecraft:bricks");
        }
    }

    private static void floor(Canvas c, int x0, int z0, int x1, int z1, int y, boolean opening) {
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) {
            // Vão da escada no pavimento de cima.
            if (opening && x >= -3 && x <= -2 && z >= -208 && z <= -201) continue;
            boolean lineX = Math.floorMod(x, 4) == 0, lineZ = Math.floorMod(z, 4) == 0;
            // Cristais de luz nos cruzamentos do mármore, para nenhum canto ficar no escuro.
            c.set(x, y, z, lineX && lineZ ? CRYSTAL : lineX || lineZ ? MARBLE : FLOOR);
        }
    }

    private static final int X0 = -44, X1 = 36, Z0 = -218, Z1 = -180;

    private static void mainBlock(Canvas c, int b) {
        int up = b + 7;
        // Portal sul: duas portas duplas com um pilar ao centro, colunata e placa.
        doorway(c, -2, b + 1, Z1, "south", 2);
        doorway(c, 1, b + 1, Z1, "south", 2);
        for (int x : new int[]{-9, -5, 5, 9}) c.fill(x, b, Z1 + 2, x, b + 8, Z1 + 2, PILLAR);
        c.fill(-10, b + 9, Z1 + 1, 10, b + 9, Z1 + 3, MARBLE);
        for (int x = -3; x <= 3; x++) c.set(x, b, Z1 + 1, "minecraft:quartz_stairs[facing=north]");
        c.set(4, b + 1, Z1 + 1, "minecraft:spruce_sign[rotation=0]#Academia|do Norte");

        // Passagens do corredor para as alas, nos dois pavimentos.
        for (int y : new int[]{b + 1, up + 1}) {
            doorway(c, X0, y, -199, "west", 2);
            doorway(c, X1, y, -199, "east", 2);
        }

        // Escada de mármore do corredor central ao pavimento dos dormitórios.
        for (int i = 0; i < 8; i++) for (int x = -3; x <= -2; x++) {
            int z = -201 - i;
            c.set(x, b + i, z, "minecraft:quartz_stairs[facing=north]");
            if (i > 0) c.fill(x, b, z, x, b + i - 1, z, MARBLE);
        }

        // Luz nos corredores que se cruzam.
        for (int x = X0 + 6; x <= X1 - 4; x += 10) for (int y : new int[]{b + 6, up + 6})
            c.set(x, y, -198, "minecraft:lantern[hanging=true]");
        for (int z = Z0 + 5; z <= Z1 - 4; z += 8) for (int y : new int[]{b + 6, up + 6})
            c.set(1, y, z, "minecraft:soul_lantern[hanging=true]");

        // Térreo: corredor leste-oeste (z -199..-197) e norte-sul (x -3..3); quatro salões.
        for (int x : new int[]{-24, 20}) {
            doorway(c, x, b + 1, -196, "south", 2);
            doorway(c, x, b + 1, -200, "north", 2);
        }
        for (int x = X0 + 1; x < X1; x++) for (int z : new int[]{-200, -196})
            if (x < -3 || x > 3) c.fill(x, b + 1, z, x, b + 6, z, x % 6 == 0 ? PILLAR : WALL);
        for (int z = Z0 + 1; z < Z1; z++) for (int x : new int[]{-4, 4})
            if (z < -200 || z > -196) c.fill(x, b + 1, z, x, b + 6, z, z % 6 == 0 ? PILLAR : WALL);

        // Arquivos (noroeste): estantes do chão quase ao teto, em fileiras, e mesas de leitura.
        for (int x = -36; x <= -11; x += 5) {
            c.set(x, b + 1, -215, "handcrafted:spruce_desk[facing=south]");
            c.set(x, b + 2, -215, "handcrafted:stackable_book[facing=south,books=" + (1 + Math.floorMod(x, 3)) + "]");
            c.set(x + 1, b + 1, -215, "handcrafted:spruce_chair[facing=west]");
        }
        for (int x = -40; x <= -8; x += 5) c.fill(x, b + 1, -214, x, b + 5, -204, "minecraft:bookshelf");
        c.set(-7, b + 1, -203, "minecraft:lectern[facing=west]");
        c.set(-42, b + 1, -203, "minecraft:chest[facing=east]" + CastleStructures.LOOT + "verden_world:chests/library");
        historyClass(c, b);
        // Refeitório (sudoeste).
        for (int z : new int[]{-191, -185}) {
            c.fill(-36, b + 1, z, -12, b + 1, z, "minecraft:spruce_slab[type=top]");
            for (int x = -36; x <= -12; x += 3) {
                c.set(x, b + 1, z - 1, "minecraft:spruce_stairs[facing=north]");
                c.set(x, b + 1, z + 1, "minecraft:spruce_stairs[facing=south]");
            }
        }
        c.set(-42, b + 1, -190, "minecraft:smoker[facing=east]");
        c.set(-42, b + 1, -188, "minecraft:barrel[facing=up]");
        // Salão dos mestres (sudeste): tapetes de meditação e as estátuas dos antigos.
        for (int x = 9; x <= 29; x += 5) for (int z = -192; z <= -186; z += 6)
            c.set(x, b + 1, z, "minecraft:blue_carpet");
        for (int z = -192; z <= -184; z += 8) {
            c.set(33, b + 1, z, SYMBOL);
            c.set(33, b + 2, z, "minecraft:diorite_wall");
            c.set(33, b + 3, z, "minecraft:polished_diorite");
        }

        meditationRoom(c, up);
        grandMasterOffice(c, up);

        // Pavimento de cima: quartos dos discípulos dos dois lados do corredor.
        for (int x = X0 + 1; x < X1; x++) for (int z : new int[]{-200, -196})
            if (x < -3 || x > 3) {
                boolean north = z == -200;
                boolean single = Math.floorMod(x - X0, 10) == 5 && (north ? x < 0 : x < 6 || x > 26);
                String facing = north ? "north" : "south";
                if (single) doorway(c, x, up + 1, z, facing, 1);
                // As salas grandes da ala leste têm porta dupla.
                if (x == (north ? 19 : 15)) doorway(c, x, up + 1, z, facing, 2);
                c.fill(x, up + 1, z, x, up + 6, z, WALL);
            }
        for (int x = X0 + 10; x < X1; x += 10) {
            if (x >= -4 && x <= 4) continue;
            // As duas salas grandes da ala leste não têm divisórias no meio.
            if (x < 0) c.fill(x, up + 1, Z0 + 1, x, up + 6, -201, WALL);
            if (x != 16) c.fill(x, up + 1, -195, x, up + 6, Z1 - 1, WALL);
        }
        for (int z = Z0 + 1; z < Z1; z++) for (int x : new int[]{-4, 4})
            if (z < -200 || z > -196) c.fill(x, up + 1, z, x, up + 6, z, WALL);
        for (int x = X0 + 2; x + 6 < X1; x += 10) {
            if (x >= -11 && x <= 3) continue;
            for (int[] room : new int[][]{{-216, -215}, {-182, -183}}) {
                boolean north = room[0] < -200;
                if (north ? x > 0 : x > 3 && x < 26) continue;
                bed(c, x, up + 1, room[0], room[1]);
                c.set(x + 2, up + 1, room[0],
                        "minecraft:chest[facing=" + (north ? "south" : "north") + "]"
                                + CastleStructures.LOOT + "verden_world:chests/bedroom");
                c.set(x + 5, up + 1, room[0], "minecraft:bookshelf");
                c.set(x + 5, up + 2, room[0], "minecraft:candle[candles=2,lit=true]");
                c.set(x + 3, up + 6, (room[0] + (north ? -200 : -196)) / 2, "minecraft:lantern[hanging=true]");
            }
        }

        for (int y : new int[]{b + 6, up + 6}) lights(c, X0, Z0, X1, Z1, y);
        floor(c, X0, Z0, X1, Z1, b, false);
        floor(c, X0 + 1, Z0 + 1, X1 - 1, Z1 - 1, up, true);
        facade(c, X0, Z0, X1, Z1, b, up + 6);
        roof(c, X0, Z0, X1, Z1, up + 7);
        // Forro sob o telhado: é nele que as lanternas se penduram.
        floor(c, X0 + 1, Z0 + 1, X1 - 1, Z1 - 1, up + 7, false);
    }

    /** Extremos das duas alas novas. */
    private static final int WX0 = -72, EX1 = 64, WING_Z0 = -214, WING_Z1 = -184;

    /** Lanternas penduradas em grade; só ocupam o que os móveis e as paredes deixaram livre. */
    private static void lights(Canvas c, int x0, int z0, int x1, int z1, int y) {
        for (int x = x0 + 3; x < x1; x += 5) for (int z = z0 + 3; z < z1; z += 5)
            c.set(x, y, z, "minecraft:lantern[hanging=true]");
    }

    /** Ala oeste: salas de aula embaixo (controle das forças e magia) e alojamento em cima. */
    private static void classWing(Canvas c, int b) {
        int x0 = WX0, x1 = X0, up = b + 7;
        // Sala do controle das forças (norte): círculos de pedra, pesos, alvos e almofadas.
        for (int x = -66; x <= -52; x += 7) for (int z = -210; z <= -204; z += 6) {
            c.set(x, b + 1, z, "minecraft:stone_slab[type=bottom]");
            c.set(x + 2, b + 1, z, "minecraft:blue_carpet");
        }
        for (int x = -68; x <= -50; x += 6) c.set(x, b + 2, WING_Z0 + 1, "minecraft:target");
        c.set(-58, b + 3, -201, sign("north", "Sala de aula|Controle|das forças"));
        // Sala de magia (sul): carteiras voltadas para o mestre.
        for (int x = -66; x <= -52; x += 4) for (int z = -193; z <= -187; z += 3) {
            c.set(x, b + 1, z, "handcrafted:spruce_desk[facing=east]");
            if (Math.floorMod(x + z, 2) == 0) c.set(x, b + 2, z, "handcrafted:stackable_book[facing=east,books=1]");
            c.set(x - 1, b + 1, z, "handcrafted:spruce_chair[facing=east]");
        }
        c.set(-47, b + 1, -190, "minecraft:lectern[facing=west]");
        c.set(-58, b + 3, -195, sign("south", "Sala de aula|Magia"));
        // Divisórias do corredor, com uma porta dupla para cada sala.
        for (int z : new int[]{-200, -196}) {
            doorway(c, -59, b + 1, z, z == -200 ? "north" : "south", 2);
            c.fill(x0 + 1, b + 1, z, x1 - 1, b + 6, z, WALL);
            for (int x = -68; x <= -48; x += 10) doorway(c, x, up + 1, z, z == -200 ? "north" : "south", 1);
            c.fill(x0 + 1, up + 1, z, x1 - 1, up + 6, z, WALL);
        }
        // Alojamento: quartos de dez em dez blocos.
        for (int x : new int[]{-62, -52}) {
            c.fill(x, up + 1, WING_Z0 + 1, x, up + 6, -201, WALL);
            c.fill(x, up + 1, -195, x, up + 6, WING_Z1 - 1, WALL);
        }
        for (int x = -70; x <= -50; x += 10) {
            bed(c, x + 2, up + 1, WING_Z0 + 1, WING_Z0 + 2);
            bed(c, x + 2, up + 1, WING_Z1 - 1, WING_Z1 - 2);
            c.set(x + 5, up + 1, WING_Z0 + 1, "minecraft:bookshelf");
            c.set(x + 5, up + 1, WING_Z1 - 1, "minecraft:bookshelf");
        }
        for (int y : new int[]{b + 6, up + 6}) lights(c, x0, WING_Z0, x1, WING_Z1, y);
        floor(c, x0, WING_Z0, x1 - 1, WING_Z1, b, false);
        floor(c, x0 + 1, WING_Z0 + 1, x1 - 1, WING_Z1 - 1, up, false);
        facade(c, x0, WING_Z0, x1, WING_Z1, b, up + 6);
        roof(c, x0, WING_Z0, x1, WING_Z1, up + 7);
        floor(c, x0 + 1, WING_Z0 + 1, x1 - 1, WING_Z1 - 1, up + 7, false);
    }

    /** Ala leste: o grande salão de pé-direito duplo, com colunata, mesas compridas e galeria. */
    private static void greatHall(Canvas c, int b) {
        int x0 = X1, x1 = EX1, up = b + 7;
        // Galeria do andar de cima, junto ao bloco principal, com parapeito.
        floor(c, x0 + 1, WING_Z0 + 1, x0 + 5, WING_Z1 - 1, up, false);
        c.fill(x0 + 5, up + 1, WING_Z0 + 1, x0 + 5, up + 1, WING_Z1 - 1, "minecraft:diorite_wall");
        for (int x = 44; x <= 58; x += 7) for (int z : new int[]{-208, -190}) c.fill(x, b + 1, z, x, up + 6, z, PILLAR);
        // Passadeira do corredor ao fundo do salão, onde ficam as estátuas dos antigos.
        for (int x = x0 + 1; x <= x1 - 4; x++) for (int z = -199; z <= -197; z++)
            c.set(x, b + 1, z, "minecraft:blue_carpet");
        for (int z = -210; z <= -186; z += 8) {
            c.set(x1 - 2, b + 1, z, SYMBOL);
            c.set(x1 - 2, b + 2, z, "minecraft:diorite_wall");
            c.set(x1 - 2, b + 3, z, "minecraft:polished_diorite");
            c.set(x1 - 2, b + 4, z, SYMBOL);
        }
        // Mesas compridas com bancos.
        for (int z : new int[]{-204, -194}) {
            c.fill(46, b + 1, z, 56, b + 1, z, "minecraft:spruce_slab[type=top]");
            for (int x = 46; x <= 56; x += 2) {
                c.set(x, b + 1, z - 1, "minecraft:spruce_stairs[facing=north]");
                c.set(x, b + 1, z + 1, "minecraft:spruce_stairs[facing=south]");
            }
        }
        // Lustres baixos em corrente, para o salão alto não ficar escuro no chão.
        for (int x = 45; x <= 60; x += 5) for (int z = -209; z <= -189; z += 5) {
            c.fill(x, b + 8, z, x, up + 6, z, "minecraft:chain[axis=y]");
            c.set(x, b + 7, z, "minecraft:lantern[hanging=true]");
        }
        lights(c, x0, WING_Z0, x0 + 6, WING_Z1, b + 6);
        for (int z = WING_Z0 + 4; z < WING_Z1; z += 6) c.set(x1 - 3, b + 1, z, "minecraft:lantern");
        floor(c, x0 + 1, WING_Z0, x1, WING_Z1, b, false);
        facade(c, x0, WING_Z0, x1, WING_Z1, b, up + 6);
        roof(c, x0, WING_Z0, x1, WING_Z1, up + 7);
        floor(c, x0 + 1, WING_Z0 + 1, x1 - 1, WING_Z1 - 1, up + 7, false);
    }

    /** Torre de 9 por 9 com quatro pavimentos, escada de mão e mirante; a porta dá para a ala. */
    private static void tower(Canvas c, int x0, int z0, int b, boolean west) {
        int x1 = x0 + 8, z1 = z0 + 8, mid = z0 + 4, top = b + 28;
        if (!c.near(x0 + 4, mid, 6)) return;
        doorway(c, west ? x1 : x0, b + 1, mid, west ? "east" : "west", 1);
        // Escada na parede oposta à porta, presa a uma coluna cheia.
        int wall = west ? x0 : x1, ladder = west ? x0 + 1 : x1 - 1;
        c.fill(wall, b, mid, wall, top, mid, PILLAR);
        c.fill(ladder, b + 1, mid, ladder, top + 1, mid, "minecraft:ladder[facing=" + (west ? "east" : "west") + "]");
        for (int y = b + 7; y <= top; y += 7) {
            floor(c, x0 + 1, z0 + 1, x1 - 1, z1 - 1, y, false);
            c.set(x0 + 4, y - 1, mid, "minecraft:lantern[hanging=true]");
        }
        floor(c, x0, z0, x1, z1, b, false);
        facade(c, x0, z0, x1, z1, b, top - 1);
        // Mirante: parapeito, quatro colunas e o telhado.
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) {
            boolean sx = x == x0 || x == x1, sz = z == z0 || z == z1;
            if (!sx && !sz) continue;
            c.set(x, top, z, MARBLE);
            c.set(x, top + 1, z, sx && sz ? PILLAR : "minecraft:diorite_wall");
            if (sx && sz) c.fill(x, top + 2, z, x, top + 4, z, PILLAR);
        }
        c.set(x0 + 4, top + 4, mid, "minecraft:soul_lantern[hanging=true]");
        roof(c, x0, z0, x1, z1, top + 5);
    }

    /** Galpão de prática a sudoeste, voltado para o pátio. */
    private static void westWing(Canvas c, int b) {
        int x0 = -58, x1 = -40, z0 = -174, z1 = -134;
        for (int z : new int[]{-164, -144}) {
            doorway(c, x1, b + 1, z, "east", 2);
            for (int i = 0; i < 2; i++) c.set(x1 + 1, b, z + i, "minecraft:quartz_stairs[facing=west]");
        }
        c.fill(x0 + 1, b + 1, -154, x1 - 1, b + 6, -154, WALL);
        // Defesa contra magias nocivas: círculo traçado no chão de pedra, onde o aprendiz é contido.
        for (int x = -56; x <= -42; x++) for (int z = -171; z <= -157; z++) {
            double d = Math.hypot(x + 49, z + 164);
            if (d > 4.5 && d < 5.6) c.set(x, b, z, "minecraft:calcite");
            else if (x % 2 == 0 && z % 2 == 0 && d < 1) c.set(x, b, z, SYMBOL);
            else c.set(x, b, z, "minecraft:smooth_stone");
        }
        for (int[] mark : new int[][]{{-49, -170}, {-49, -158}, {-55, -164}, {-43, -161}})
            c.set(mark[0], b + 1, mark[1], "minecraft:white_candle[candles=3,lit=true]");
        // Sala das forças: pesos de pedra e alvos; sala das ervas: caldeirões e vasos.
        for (int x = -54; x <= -46; x += 4) {
            c.set(x, b + 1, -168, "minecraft:cobblestone_wall");
            c.set(x, b + 1, -160, "minecraft:stone_slab[type=bottom]");
            c.set(x, b + 2, -172, "minecraft:target");
            c.set(x, b + 1, -140, "minecraft:water_cauldron[level=3]");
            c.set(x, b + 1, -148, "minecraft:spruce_slab[type=top]");
            c.set(x, b + 2, -148, "minecraft:potted_blue_orchid");
        }
        c.set(-56, b + 1, -137, "minecraft:brewing_stand");
        lights(c, x0, z0, x1, z1, b + 6);
        floor(c, x0, z0, x1, z1, b, false);
        facade(c, x0, z0, x1, z1, b, b + 6);
        roof(c, x0, z0, x1, z1, b + 7);
    }

    /** Pátio de treino: círculos de pedrinhas, colunata, postes de chama pálida e bandeiras. */
    private static void courtyard(Canvas c, int b) {
        for (int[] ring : new int[][]{{-18, -154}, {0, -148}, {18, -154}}) {
            for (int i = 0; i < 6; i++) {
                double a = i * Math.PI / 3;
                c.set(ring[0] + (int) Math.round(Math.cos(a) * 5), b, ring[1] + (int) Math.round(Math.sin(a) * 5),
                        i % 2 == 0 ? "minecraft:stone_button[face=floor,facing=north]" : "minecraft:cobblestone_slab[type=bottom]");
            }
            c.set(ring[0], b - 1, ring[1], SYMBOL);
        }
        for (int z = -172; z <= -134; z += 7) for (int x : new int[]{-34, 34}) {
            c.fill(x, b, z, x, b + 6, z, PILLAR);
            c.set(x, b + 7, z, MARBLE);
        }
        for (int z = -172; z <= -134; z++) for (int x : new int[]{-34, 34}) c.set(x, b + 8, z, "minecraft:smooth_quartz_slab");
        for (int x : new int[]{-28, -10, 10, 28}) for (int z : new int[]{-172, -134}) {
            c.fill(x, b, z, x, b + 2, z, "minecraft:diorite_wall");
            c.set(x, b + 3, z, "minecraft:soul_lantern");
        }
        // Mais postes de chama pálida em volta dos círculos de treino.
        for (int x = -28; x <= 28; x += 8) for (int z = -168; z <= -136; z += 8) {
            if (Math.abs(x) <= 2) continue;
            c.fill(x, b, z, x, b + 1, z, "minecraft:diorite_wall");
            c.set(x, b + 2, z, "minecraft:lantern");
        }
        for (int x : new int[]{-24, 24}) flag(c, x, b, -176);
        for (int x = -33; x <= 33; x++) for (int z = -175; z <= -129; z++)
            c.set(x, b - 1, z, Math.floorMod(x, 8) == 0 && Math.floorMod(z, 8) == 0 ? CRYSTAL
                    : Math.floorMod(x, 8) == 0 || Math.floorMod(z, 8) == 0 ? MARBLE : FLOOR);
    }

    static void flag(Canvas c, int x, int b, int z) {
        c.fill(x, b, z, x, b + 10, z, "minecraft:spruce_fence");
        c.fill(x + 1, b + 7, z, x + 2, b + 10, z, "minecraft:blue_wool");
        c.fill(x + 3, b + 7, z, x + 3, b + 10, z, "minecraft:yellow_wool");
    }

    private static String sign(String facing, String text) {
        return "minecraft:spruce_wall_sign[facing=" + facing + "]" + CityStructures.SIGN + text;
    }

    /** Aula de história: estrado do mestre, quadro de ardósia, carteiras com livros e um mapa. */
    private static void historyClass(Canvas c, int b) {
        for (int z = -214; z <= -203; z++) {
            if (z >= -212 && z <= -205)
                for (int y = b + 2; y <= b + 4; y++) c.set(34, y, z, "minecraft:polished_blackstone");
        }
        c.set(32, b + 2, -209, "minecraft:lectern[facing=west]");
        c.set(32, b + 2, -207, "handcrafted:stackable_book[facing=west,books=3]");
        c.fill(31, b + 1, -212, 33, b + 1, -205, "minecraft:spruce_slab[type=bottom]");
        for (int x = 10; x <= 26; x += 4) for (int z = -214; z <= -203; z += 3) {
            if (x >= 18 && x <= 21 && z > -206) continue;
            c.set(x, b + 1, z, "handcrafted:spruce_desk[facing=west]");
            if (Math.floorMod(x + z, 2) == 0) c.set(x, b + 2, z, "handcrafted:stackable_book[facing=west,books=1]");
            c.set(x - 1, b + 1, z, "handcrafted:spruce_chair[facing=east]");
        }
        c.set(33, b + 1, -216, "verden_world:mesa_mapas");
        c.fill(6, b + 1, -217, 29, b + 2, -217, "minecraft:bookshelf");
        c.set(18, b + 3, -199, sign("south", "Sala de aula|História"));
    }

    /** Sala de meditação: almofadas em fileiras voltadas para as janelas, velas e incenso. */
    private static void meditationRoom(Canvas c, int up) {
        for (int x = 9; x <= 31; x += 4) for (int z = -213; z <= -205; z += 4) {
            c.set(x, up + 1, z, "minecraft:" + (Math.floorMod(x + z, 8) == 0 ? "light_blue" : "blue") + "_carpet");
            c.set(x + 2, up + 1, z, "minecraft:candle[candles=" + (1 + Math.floorMod(x, 3)) + ",lit=true]");
        }
        for (int x : new int[]{7, 33}) {
            c.set(x, up + 1, -203, "minecraft:potted_allium");
            c.set(x, up + 1, -215, "minecraft:potted_fern");
        }
        for (int x = 11; x <= 29; x += 9) c.set(x, up + 6, -209, "minecraft:soul_lantern[hanging=true]");
        c.set(18, up + 3, -199, sign("south", "Sala de|meditação"));
    }

    /**
     * Aposentos do Grão-mestre, como em "Grande Caçada": simples e aconchegantes, estantes do chão ao
     * teto, incenso de lavanda e alecrim, a mesa de tampo escuro que nasce de um tronco cujas raízes
     * se espalham pelo mármore, a poltrona gasta, a lareira apagada com o retrato de Velyran e a
     * janela sobre o pátio.
     */
    private static void grandMasterOffice(Canvas c, int up) {
        int floor = up, y = up + 1;
        // Mesa que brota do chão: o tronco no meio, o tampo escuro em volta.
        for (int z = -190; z <= -186; z++)
            c.set(16, y, z, z == -188 ? "minecraft:dark_oak_wood" : "minecraft:dark_oak_slab[type=top]");
        c.set(16, y + 1, -189, "minecraft:candle[candles=2,lit=true]");
        c.set(16, y + 1, -187, "handcrafted:stackable_book[facing=west,books=2]");
        // Raízes pelo piso.
        int[][] roots = {{-1, -1}, {1, -1}, {-1, 1}, {1, 1}};
        for (int i = 0; i < 4; i++) {
            int x = 16, z = -188;
            for (int step = 0; step < 6 - i % 2; step++) {
                if ((step + i) % 2 == 0) x += roots[i][0];
                else z += roots[i][1];
                c.set(x, floor, z, "minecraft:stripped_dark_oak_wood");
            }
        }
        c.set(16, floor, -188, "minecraft:dark_oak_wood");
        // A poltrona gasta, voltada para o retrato, e duas cadeiras para as visitas.
        c.set(14, y, -188, "another_furniture:brown_sofa[facing=east]");
        for (int z : new int[]{-190, -186}) c.set(18, y, z, "handcrafted:spruce_chair[facing=west]");
        // Lareira apagada na parede leste e o retrato acima.
        for (int z = -191; z <= -185; z++) {
            boolean mouth = z >= -189 && z <= -187;
            c.set(25, y, z, mouth ? "minecraft:campfire[lit=false,facing=west]" : "minecraft:stone_bricks");
            c.set(25, y + 1, z, mouth ? "minecraft:air" : "minecraft:stone_bricks");
            c.set(25, y + 2, z, "minecraft:polished_andesite");
            if (mouth) for (int h = y + 3; h <= y + 4; h++)
                c.set(25, h, z, z == -188 ? "minecraft:stripped_spruce_wood" : "minecraft:dark_oak_planks");
        }
        c.set(25, y + 5, -188, "minecraft:dark_oak_slab[type=bottom]");
        c.set(24, y + 2, -188, sign("west", "Retrato do|Grão-mestre|Velyran"));
        // Estantes do chão ao teto, com grimórios e pergaminhos.
        for (int h = y; h <= up + 6; h++) {
            for (int x = 7; x <= 25; x++) if (x < 14 || x > 17)
                c.set(x, h, -195, h == y + 1 && x % 4 == 0 ? "minecraft:chiseled_bookshelf[facing=south]"
                        : "minecraft:bookshelf");
            for (int z = -194; z <= -182; z++) c.set(7, h, z, "minecraft:bookshelf");
        }
        c.set(9, y, -193, "verden_world:estante_grimorios");
        c.set(23, y, -193, "minecraft:lectern[facing=south]");
        // Incenso no suporte de bronze e os vasos de lavanda e alecrim junto à janela.
        c.set(21, y, -184, "minecraft:cut_copper_slab[type=bottom]");
        c.set(21, y + 1, -184, "minecraft:candle[candles=1,lit=true]");
        c.set(12, y, -181, "minecraft:potted_allium");
        c.set(20, y, -181, "minecraft:potted_fern");
        for (int x = 11; x <= 21; x++) for (int z = -192; z <= -184; z++)
            if (x == 11 || x == 21 || z == -192 || z == -184) c.set(x, y, z, "minecraft:brown_carpet");
        for (int x : new int[]{11, 21}) c.set(x, up + 6, -188, "minecraft:lantern[hanging=true]");
        c.set(14, up + 3, -197, sign("north", "Aposentos do|Grão-mestre"));
    }

    /**
     * Salão da Alvorada, a enfermaria: fileiras de leitos separados por cortinas finas, leitos junto
     * às janelas, lamparinas de cristal, frascos, bacias de cerâmica, panos e ervas secas.
     */
    private static void dawnHall(Canvas c) {
        int x0 = 45, x1 = 67, z0 = -176, z1 = -146;
        if (!c.near(56, -161, 20)) return;
        int b = c.ground(56, -161);
        if (b == Integer.MIN_VALUE) return;
        for (int z = -171; z <= -151; z += 5) for (int side : new int[]{-1, 1}) {
            int head = side < 0 ? x0 + 1 : x1 - 1, foot = head - side;
            String facing = side < 0 ? "west" : "east";
            c.set(foot, b + 1, z, "minecraft:white_bed[facing=" + facing + ",part=foot]");
            c.set(head, b + 1, z, "minecraft:white_bed[facing=" + facing + ",part=head]");
            // Mesinha com a lamparina de cristal à cabeceira.
            c.set(head, b + 1, z - 1, "minecraft:barrel[facing=up]");
            c.set(head, b + 2, z - 1, "minecraft:end_rod[facing=up]");
            // Cortina fina entre um leito e outro, presa à parede e sem esconder o leito por inteiro.
            for (int i = 0; i < 3; i++) for (int h = 1; h <= 2; h++)
                c.set(head - side * i, b + h, z + 2, "minecraft:white_stained_glass_pane[east=true,west=true]");
        }
        // Corredor do meio: bancadas com bacias de cerâmica, panos manchados e um banco para quem vela.
        for (int z : new int[]{-168, -158}) {
            c.set(56, b + 1, z, "minecraft:water_cauldron[level=3]");
            c.set(56, b + 1, z + 1, "handcrafted:terracotta_wide_pot");
            c.set(56, b + 1, z + 2, "minecraft:spruce_slab[type=top]");
            c.set(56, b + 2, z + 2, "minecraft:red_carpet");
            c.set(56, b + 1, z + 3, "minecraft:white_wool");
        }
        for (int z = -172; z <= -171; z++) c.set(50, b + 1, z, "minecraft:spruce_stairs[facing=east]");
        // Estantes com frascos ao fundo, fogareiro e ervas secando.
        for (int x = 48; x <= 64; x++) {
            c.set(x, b + 1, z0 + 1, x % 4 == 0 ? "minecraft:brewing_stand" : "minecraft:barrel[facing=up]");
            if (x % 4 != 0) c.set(x, b + 2, z0 + 1, "handcrafted:berry_jam_jar[facing=south,jars=" + (1 + x % 3) + "]");
            c.set(x, b + 3, z0 + 1, "minecraft:spruce_trapdoor[facing=south,half=bottom,open=false]");
            if (x % 2 == 0) c.set(x, b + 6, z0 + 3, "minecraft:hanging_roots");
        }
        doorway(c, 55, b + 1, z1, "south", 2);
        c.set(58, b + 2, z1 + 1, sign("south", "Salão da|Alvorada"));
        for (int z = -170; z <= -150; z += 5) c.set(56, b + 7, z, "minecraft:sea_lantern");
        lights(c, x0, z0, x1, z1, b + 6);
        floor(c, x0, z0, x1, z1, b, false);
        floor(c, x0 + 1, z0 + 1, x1 - 1, z1 - 1, b + 7, false);
        facade(c, x0, z0, x1, z1, b, b + 6);
        roof(c, x0, z0, x1, z1, b + 7);
        for (int y = b + 1; y <= b + 6; y++) c.fill(x0 + 1, y, z0 + 1, x1 - 1, y, z1 - 1, "minecraft:air");
    }

    /** Muro e portão da Academia no alto da escadaria. */
    private static void gate(Canvas c, int b) {
        int z = -127;
        for (int side : new int[]{-1, 1}) {
            for (int dx = 7; dx <= 11; dx++) for (int dz = -2; dz <= 2; dz++)
                c.fill(side * dx, b, z + dz, side * dx, b + 11, z + dz, dx % 4 == 3 && Math.abs(dz) == 2 ? PILLAR : WALL);
            c.set(side * 9, b + 12, z, "minecraft:soul_lantern");
            for (int dx = 12; dx <= 72; dx++) {
                int x = side * dx;
                c.fill(x, b, z, x, b + 4, z, dx % 8 == 0 ? PILLAR : WALL);
                if (dx % 8 == 0) c.set(x, b + 5, z, "minecraft:soul_lantern");
            }
        }
        for (int x = -6; x <= 6; x++) c.fill(x, b + 8, z, x, b + 9, z, x % 3 == 0 ? SYMBOL : MARBLE);
        c.set(0, b + 7, z, "minecraft:soul_lantern[hanging=true]");
    }
}
