package io.github.lukvi.verdenworld.world;

/**
 * Mobília das casas com os mods Handcrafted e Another Furniture. A madeira e a cor seguem o
 * estilo do povoado e a disposição varia conforme a posição da casa. O corredor entre a porta
 * e o fundo fica livre. Os nomes e propriedades vêm dos blocos das versões 4.0.3 e 4.0.2.
 */
final class FurnitureStructures {
    private FurnitureStructures() { }

    private static String wood(KingdomStructures.Style s) {
        String hint = s.floor() + " " + s.frame() + " " + s.wall();
        for (String wood : new String[]{"dark_oak", "spruce", "acacia", "birch"})
            if (hint.contains(wood)) return wood;
        return "oak";
    }

    private static String color(KingdomStructures.Style s) {
        return s.cloth().replace("minecraft:", "").replace("_wool", "");
    }

    private static int variant(Canvas c, int x, int z) {
        return Math.floorMod((c.cx + x) * 31 + (c.cz + z) * 17, 7919);
    }

    /** Térreo de uma casa simples; (x, z) é o centro e a porta fica ao sul. */
    static void house(Canvas c, int x, int z, int base, int halfX, int halfZ, KingdomStructures.Style s) {
        String wood = wood(s), color = color(s);
        String hc = "handcrafted:" + wood + "_", af = "another_furniture:" + wood + "_";
        int west = x - halfX + 1, east = x + halfX - 1, north = z - halfZ + 1, south = z + halfZ - 1;
        int y = base + 1, v = variant(c, x, z);

        // Prateleira sobre o barril e canto de estar junto à porta.
        c.set(west, y + 1, north, af + "shelf[facing=east]");
        c.set(west, y, south, v % 2 == 0 ? af + "drawer[facing=east]" : hc + "nightstand[facing=east]");
        if (halfX < 3) {
            c.set(west, y, z, hc + "chair[facing=east]");
            return;
        }
        // Cozinha: bancada ao lado da fornalha, louça em cima e armário.
        c.set(east, y, north + 1, hc + "counter[facing=west,counter=" + wood + "_planks,type=" + (1 + v % 3) + "]");
        c.set(east, y + 1, north + 1, "handcrafted:" + (v % 2 == 0 ? "wood" : "white") + "_crockery_combo[facing=west]");
        c.set(x + 1, y, north, hc + "cupboard[facing=south,type=" + (1 + v % 2) + "]");
        // Canto de trabalho ou de leitura no fundo.
        switch (v % 3) {
            case 0 -> {
                c.set(x - 1, y, north, hc + "desk[facing=south]");
                c.set(x - 1, y, north + 1, hc + "chair[facing=north]");
            }
            case 1 -> {
                c.set(x - 1, y, north, "minecraft:bookshelf");
                c.set(x - 1, y + 1, north, "handcrafted:stackable_book[facing=south,books=" + (2 + v % 3) + "]");
            }
            default -> c.set(x - 1, y, north, hc + "side_table[facing=south]");
        }
        c.set(x, y, z, "minecraft:" + color + "_carpet");
        if (halfX < 4) {
            c.set(east, y, z, hc + "chair[facing=west]");
            return;
        }
        // Mesa de refeição com dois lugares.
        c.set(x + 2, y, z + 1, af + "table");
        c.set(x + 3, y, z + 1, hc + "chair[facing=west]");
        c.set(x + 2, y, z, af + "chair[facing=south]");
        // Sofá ou banco encostado na parede da frente.
        String seat = v % 2 == 0 ? hc + "couch[facing=north,color=" + color + "]" : hc + "bench[facing=north]";
        c.set(x - 2, y, south, seat);
        c.set(x - 3, y, south, seat);
        c.set(x + 1, y, z, "minecraft:" + color + "_carpet");
        if (halfX >= 5) {
            c.set(west, y, z + 1, "minecraft:bookshelf");
            c.set(west, y, z - 2, hc + "nightstand[facing=east]");
            c.set(east, y, south - 1, af + "drawer[facing=west]");
        }
    }

    /** Sobrado dos bairros nobres: sala e cozinha embaixo, quarto em cima. */
    static void townhouse(Canvas c, int x, int z, int base, KingdomStructures.Style s) {
        String wood = wood(s), color = color(s);
        String hc = "handcrafted:" + wood + "_", af = "another_furniture:" + wood + "_";
        int v = variant(c, x, z), y = base + 1, up = base + 6;
        c.set(x - 2, y, z - 4, hc + "counter[facing=south,counter=" + wood + "_planks,type=" + (1 + v % 3) + "]");
        c.set(x - 2, y + 1, z - 4, "handcrafted:white_crockery_combo[facing=south]");
        c.set(x + 1, y, z - 4, hc + "cupboard[facing=south,type=" + (1 + v % 2) + "]");
        c.set(x + 2, y, z - 4, af + "drawer[facing=south]");
        for (int dz = 1; dz <= 2; dz++)
            c.set(x - 4, y, z + dz, hc + "couch[facing=east,color=" + color + "]");
        c.set(x - 3, y, z + 2, hc + "side_table[facing=east]");
        c.set(x - 4, y + 1, z - 2, af + "shelf[facing=east]");

        c.set(x - 3, up, z - 4, hc + "nightstand[facing=south]");
        c.set(x - 4, up, z + 3, af + "drawer[facing=east]");
        c.set(x + 2, up, z + 3, hc + "desk[facing=north]");
        c.set(x + 2, up, z + 2, hc + "chair[facing=south]");
        c.set(x - 4, up, z + 1, hc + "shelf[facing=east,type=" + (1 + v % 5) + "]");
        c.set(x - 1, up, z, "minecraft:" + color + "_carpet");
        c.set(x, up, z, "minecraft:" + color + "_carpet");
    }
}
