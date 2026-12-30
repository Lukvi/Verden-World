package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

/** Pincel de construção recortado ao chunk. Coordenadas relativas ao centro da localidade. */
final class Canvas {
    final VerdenTerrain terrain;
    final int cx, cz;
    private final int minX, minZ, maxX, maxZ;
    private final Trees.Sink out;

    Canvas(VerdenTerrain terrain, Location at, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        this.terrain = terrain;
        this.cx = at.x;
        this.cz = at.z;
        this.minX = minX;
        this.minZ = minZ;
        this.maxX = maxX;
        this.maxZ = maxZ;
        this.out = out;
    }

    /** Pincel centrado num ponto que não é uma localidade do mapa. */
    Canvas(VerdenTerrain terrain, int cx, int cz, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        this.terrain = terrain;
        this.cx = cx;
        this.cz = cz;
        this.minX = minX;
        this.minZ = minZ;
        this.maxX = maxX;
        this.maxZ = maxZ;
        this.out = out;
    }

    boolean outside(int reach) {
        return maxX < cx - reach || minX > cx + reach || maxZ < cz - reach || minZ > cz + reach;
    }

    /** Se um quadrado de raio {@code r} em volta do ponto toca a área pedida. */
    boolean near(int dx, int dz, int r) {
        int x = cx + dx, z = cz + dz;
        return x + r >= minX && x - r <= maxX && z + r >= minZ && z - r <= maxZ;
    }

    /** Se a coluna cai dentro da área pedida (evita calcular terreno à toa). */
    boolean sees(int dx, int dz) {
        int x = cx + dx, z = cz + dz;
        return x >= minX && x <= maxX && z >= minZ && z <= maxZ;
    }

    /** Se alguma coluna com este {@code dx} cai dentro da área pedida. */
    boolean seesColumn(int dx) {
        return cx + dx >= minX && cx + dx <= maxX;
    }

    /** Primeiro bloco livre sobre o terreno naquele ponto, ou Integer.MIN_VALUE sobre água. */
    int ground(int dx, int dz) {
        Column c = terrain.sample(cx + dx, cz + dz);
        return c.sea || c.hasWater() ? Integer.MIN_VALUE : c.surface + 1;
    }

    void set(int dx, int y, int dz, String id) {
        int x = cx + dx, z = cz + dz;
        if (x >= minX && x <= maxX && z >= minZ && z <= maxZ && y > VerdenTerrain.MIN_Y && y < VerdenTerrain.MAX_Y)
            out.set(x, y, z, id);
    }

    void fill(int x0, int y0, int z0, int x1, int y1, int z1, String id) {
        for (int x = Math.max(x0, minX - cx); x <= Math.min(x1, maxX - cx); x++)
            for (int z = Math.max(z0, minZ - cz); z <= Math.min(z1, maxZ - cz); z++)
                for (int y = y0; y <= y1; y++) set(x, y, z, id);
    }

    /** Pavimenta o bloco de cima do terreno, acompanhando o relevo. */
    void pave(int x0, int z0, int x1, int z1, String id) {
        for (int x = Math.max(x0, minX - cx); x <= Math.min(x1, maxX - cx); x++)
            for (int z = Math.max(z0, minZ - cz); z <= Math.min(z1, maxZ - cz); z++) {
                int g = ground(x, z);
                if (g != Integer.MIN_VALUE) set(x, g - 1, z, id);
            }
    }

    /** Fundação maciça sob um prédio, para não flutuar em encostas. */
    void footing(int x0, int z0, int x1, int z1, int base, String id) {
        for (int x = Math.max(x0, minX - cx); x <= Math.min(x1, maxX - cx); x++)
            for (int z = Math.max(z0, minZ - cz); z <= Math.min(z1, maxZ - cz); z++) {
                int g = terrain.sample(cx + x, cz + z).surface + 1;
                for (int y = Math.max(g, base - 24); y < base; y++) set(x, y, z, id);
            }
    }
}
