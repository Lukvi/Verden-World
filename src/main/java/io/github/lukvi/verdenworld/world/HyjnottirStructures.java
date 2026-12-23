package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

/**
 * Hyjnottir: vila de construções em rochas desgastadas, com pequeno mercado improvisado
 * e atmosfera tensa sob o controle repressivo de Nagdaar. A distribuição exata é adaptação
 * de worldgen; não acrescenta muralhas, instituições ou marcos que o texto não estabelece.
 */
public final class HyjnottirStructures {
    private HyjnottirStructures() { }

    private static final int HALF = 260;

    public static void render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Location loc = t.byId.get("hyjnottir");
        if (loc == null || maxX < loc.x - HALF - 8 || minX > loc.x + HALF + 8
                || maxZ < loc.z - HALF - 8 || minZ > loc.z + HALF + 8) return;

        market(t, loc.x + 8, loc.z + 4, minX, minZ, maxX, maxZ, out);
        int[][] homes = {
            {-58,-42},{63,-48},{-72,48},{68,58},{-5,-112},
            {-128,-96},{-154,-28},{-132,62},{-98,128},{-35,158},
            {45,148},{118,112},{158,48},{142,-38},{112,-112},
            {28,-166},{-62,-188},{-168,-158},{205,-88},{218,12},
            {204,112},{-212,108},{-218,22},{-202,-72},{-108,208},
            {8,222},{116,205}
        };
        for (int i=0;i<homes.length;i++) {
            int x=loc.x+homes[i][0], z=loc.z+homes[i][1];
            house(t,x,z,16+(i%4)*2,14+(i%3)*2,i,minX,minZ,maxX,maxZ,out);
        }
        // Pequenos anexos de armazenamento e oficinas junto às casas periféricas.
        outbuilding(t,loc.x-176,loc.z-120,minX,minZ,maxX,maxZ,out);
        outbuilding(t,loc.x+176,loc.z+142,minX,minZ,maxX,maxZ,out);
        lane(t, loc.x, loc.z, minX, minZ, maxX, maxZ, out);
    }

    private static void lane(VerdenTerrain t, int cx, int cz, int minX, int minZ,
                             int maxX, int maxZ, Trees.Sink out) {
        for (int x = Math.max(minX, cx - 5); x <= Math.min(maxX, cx + 5); x++) {
            Column c = t.sample(x, cz);
            if (!c.sea && !c.hasWater())
                put(out, x, c.surface + 1, cz, "minecraft:gravel", minX, minZ, maxX, maxZ);
        }
        for (int z = Math.max(minZ, cz - 5); z <= Math.min(maxZ, cz + 5); z++) {
            Column c = t.sample(cx, z);
            if (!c.sea && !c.hasWater())
                put(out, cx, c.surface + 1, z, "minecraft:gravel", minX, minZ, maxX, maxZ);
        }
        branch(t,cx,cz,cx-190,cz-125,minX,minZ,maxX,maxZ,out);
        branch(t,cx,cz,cx+190,cz-120,minX,minZ,maxX,maxZ,out);
        branch(t,cx,cz,cx-195,cz+145,minX,minZ,maxX,maxZ,out);
        branch(t,cx,cz,cx+205,cz+150,minX,minZ,maxX,maxZ,out);
    }

    private static void branch(VerdenTerrain t,int x0,int z0,int x1,int z1,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        int steps=Math.max(Math.abs(x1-x0),Math.abs(z1-z0));
        for(int i=0;i<=steps;i++) {
            int x=x0+(x1-x0)*i/steps, z=z0+(z1-z0)*i/steps;
            Column c=t.sample(x,z);
            if(!c.sea&&!c.hasWater()) put(out,x,c.surface+1,z,"minecraft:gravel",minX,minZ,maxX,maxZ);
        }
    }

    private static void house(VerdenTerrain t, int cx, int cz, int w, int d, int variant,
                              int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Column c = t.sample(cx, cz);
        if (c.sea || c.hasWater()) return;
        int base = c.surface + 1, x0 = cx - w / 2, x1 = x0 + w - 1;
        int z0 = cz - d / 2, z1 = z0 + d - 1;
        String stone = variant % 2 == 0 ? "minecraft:cobblestone" : "minecraft:stone_bricks";
        for (int x = Math.max(minX, x0); x <= Math.min(maxX, x1); x++) {
            for (int z = Math.max(minZ, z0); z <= Math.min(maxZ, z1); z++) {
                put(out, x, base, z, "minecraft:stone", minX, minZ, maxX, maxZ);
                boolean edge = x == x0 || x == x1 || z == z0 || z == z1;
                if (edge) {
                    for (int y = 1; y <= 4; y++) {
                        boolean doorway = z == z1 && Math.abs(x - cx) <= 1 && y <= 2;
                        boolean window = y == 3 && ((x == x0 || x == x1) && Math.abs(z - cz) <= 1);
                        if (!doorway && !window)
                            put(out, x, base + y, z, stone, minX, minZ, maxX, maxZ);
                    }
                }
                int roofEdge = Math.min(Math.min(x - x0, x1 - x), Math.min(z - z0, z1 - z));
                if (roofEdge == 0) put(out, x, base + 5, z, "minecraft:spruce_stairs", minX, minZ, maxX, maxZ);
                else if (roofEdge <= 2) put(out, x, base + 6, z, "minecraft:spruce_planks", minX, minZ, maxX, maxZ);
                else put(out, x, base + 7, z, "minecraft:spruce_slab", minX, minZ, maxX, maxZ);
            }
        }
        // Chaminé simples, com fogo visível acima do telhado.
        for (int y = 1; y <= 6; y++)
            put(out, cx + w / 2 - 3, base + y, cz - d / 2 + 3,
                    "minecraft:stone_bricks", minX, minZ, maxX, maxZ);
        put(out, cx + w / 2 - 3, base + 7, cz - d / 2 + 3,
                "minecraft:campfire", minX, minZ, maxX, maxZ);
    }

    private static void market(VerdenTerrain t, int cx, int cz, int minX, int minZ,
                               int maxX, int maxZ, Trees.Sink out) {
        Column c = t.sample(cx, cz);
        if (c.sea || c.hasWater()) return;
        int base = c.surface + 1;
        // Praça pequena e irregular, sem pavimentação monumental.
        for (int x = Math.max(minX, cx - 27); x <= Math.min(maxX, cx + 27); x++) {
            for (int z = Math.max(minZ, cz - 20); z <= Math.min(maxZ, cz + 20); z++) {
                if (Math.abs(x - cx) + Math.abs(z - cz) < 38 && ((x + z) & 3) != 0)
                    put(out, x, base, z, "minecraft:gravel", minX, minZ, maxX, maxZ);
            }
        }
        // Bancas de madeira montadas de forma simples, com cobertura de tecido.
        stall(t, cx - 17, cz - 7, base, minX, minZ, maxX, maxZ, out, "minecraft:gray_wool");
        stall(t, cx + 17, cz - 7, base, minX, minZ, maxX, maxZ, out, "minecraft:brown_wool");
        stall(t, cx - 17, cz + 11, base, minX, minZ, maxX, maxZ, out, "minecraft:gray_wool");
        for (int dx = -3; dx <= 3; dx++)
            put(out, cx + dx, base + 1, cz + 17, "minecraft:barrel", minX, minZ, maxX, maxZ);
    }

    private static void outbuilding(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        Column c=t.sample(cx,cz); if(c.sea||c.hasWater()) return;
        int y=c.surface+1;
        for(int x=-4;x<=4;x++) for(int z=-3;z<=3;z++) {
            if(Math.abs(x)==4||Math.abs(z)==3)
                put(out,cx+x,y+1,cz+z,"minecraft:cobblestone",minX,minZ,maxX,maxZ);
            if(Math.abs(x)==4||Math.abs(z)==3)
                put(out,cx+x,y+4,cz+z,"minecraft:spruce_stairs",minX,minZ,maxX,maxZ);
        }
        for(int x=-3;x<=3;x++) for(int z=-2;z<=2;z++)
            put(out,cx+x,y+5,cz+z,"minecraft:spruce_planks",minX,minZ,maxX,maxZ);
        put(out,cx,y+1,cz,"minecraft:barrel",minX,minZ,maxX,maxZ);
        put(out,cx+1,y+1,cz,"minecraft:crafting_table",minX,minZ,maxX,maxZ);
    }

    private static void stall(VerdenTerrain t, int cx, int cz, int base, int minX, int minZ,
                              int maxX, int maxZ, Trees.Sink out, String canopy) {
        for (int dx : new int[]{-4, 4}) for (int dz : new int[]{-3, 3})
            put(out, cx + dx, base + 3, cz + dz, "minecraft:oak_fence", minX, minZ, maxX, maxZ);
        for (int x = cx - 4; x <= cx + 4; x++) {
            for (int z = cz - 3; z <= cz + 3; z++) {
                if (Math.abs(x - cx) == 4 || Math.abs(z - cz) == 3)
                    put(out, x, base + 4, z, canopy, minX, minZ, maxX, maxZ);
            }
        }
        for (int x = cx - 3; x <= cx + 3; x++)
            put(out, x, base + 1, cz, "minecraft:dark_oak_slab", minX, minZ, maxX, maxZ);
        put(out, cx, base + 2, cz, "minecraft:barrel", minX, minZ, maxX, maxZ);
    }

    private static void put(Trees.Sink out, int x, int y, int z, String id,
                            int minX, int minZ, int maxX, int maxZ) {
        if (x >= minX && x <= maxX && z >= minZ && z <= maxZ
                && y > VerdenTerrain.MIN_Y && y < VerdenTerrain.MAX_Y)
            out.set(x, y, z, id);
    }
}
