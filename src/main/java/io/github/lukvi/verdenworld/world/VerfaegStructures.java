package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

/**
 * Verfaeg: pequeno vilarejo no deserto, com construções escuras de pedra,
 * campo arenoso próximo às primeiras casas, cerca delimitadora e praça central.
 * Elementos descritos no Prelúdio; planta e lotes são adaptação de gameplay.
 */
public final class VerfaegStructures {
    private VerfaegStructures() { }
    private static final int HALF = 150;

    public static void render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Location loc = t.byId.get("verfaeg");
        if (loc == null || maxX < loc.x - HALF - 8 || minX > loc.x + HALF + 8
                || maxZ < loc.z - HALF - 8 || minZ > loc.z + HALF + 8) return;
        perimeter(loc.x, loc.z, minX, minZ, maxX, maxZ, out);
        square(t, loc.x, loc.z, minX, minZ, maxX, maxZ, out);
        sandyField(t, loc.x - 94, loc.z + 88, minX, minZ, maxX, maxZ, out);
        houses(t, loc.x, loc.z, minX, minZ, maxX, maxZ, out);
    }

    private static void perimeter(int cx, int cz, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        int r = 132;
        for (int x = Math.max(minX, cx-r); x <= Math.min(maxX, cx+r); x++) {
            put(out, x, 0, cz-r, "minecraft:air", minX, minZ, maxX, maxZ);
            put(out, x, 0, cz+r, "minecraft:air", minX, minZ, maxX, maxZ);
        }
        for (int z = Math.max(minZ, cz-r); z <= Math.min(maxZ, cz+r); z++) {
            put(out, cx-r, 0, z, "minecraft:air", minX, minZ, maxX, maxZ);
            put(out, cx+r, 0, z, "minecraft:air", minX, minZ, maxX, maxZ);
        }
        // Cerca baixa, com acesso principal voltado para a área aberta.
        for (int x = Math.max(minX, cx-r); x <= Math.min(maxX, cx+r); x++) {
            if (Math.abs(x-cx) > 7) {
                put(out, x, 1, cz+r, "minecraft:dark_oak_fence", minX, minZ, maxX, maxZ);
            }
            put(out, x, 1, cz-r, "minecraft:dark_oak_fence", minX, minZ, maxX, maxZ);
        }
        for (int z = Math.max(minZ, cz-r); z <= Math.min(maxZ, cz+r); z++) {
            put(out, cx-r, 1, z, "minecraft:dark_oak_fence", minX, minZ, maxX, maxZ);
            put(out, cx+r, 1, z, "minecraft:dark_oak_fence", minX, minZ, maxX, maxZ);
        }
    }

    private static void square(VerdenTerrain t, int cx, int cz, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        for (int x = Math.max(minX,cx-20); x <= Math.min(maxX,cx+20); x++)
            for (int z = Math.max(minZ,cz-20); z <= Math.min(maxZ,cz+20); z++) {
                Column c = t.sample(x,z);
                if (c.sea || c.hasWater()) continue;
                String block = Math.floorMod(x+z,9)==0 ? "minecraft:polished_blackstone" : "minecraft:deepslate_bricks";
                put(out,x,c.surface+1,z,block,minX,minZ,maxX,maxZ);
            }
        // Pequenos postes de iluminação nas entradas da praça.
        for (int[] p : new int[][]{{-17,-17},{17,-17},{-17,17},{17,17}}) {
            Column c=t.sample(cx+p[0],cz+p[1]);
            if (c.sea || c.hasWater()) continue;
            for(int y=1;y<=4;y++) put(out,cx+p[0],c.surface+y,cz+p[1],"minecraft:polished_blackstone_bricks",minX,minZ,maxX,maxZ);
            put(out,cx+p[0],c.surface+5,cz+p[1],"minecraft:lantern",minX,minZ,maxX,maxZ);
        }
    }

    private static void sandyField(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        for(int x=Math.max(minX,cx-25);x<=Math.min(maxX,cx+25);x++)
            for(int z=Math.max(minZ,cz-20);z<=Math.min(maxZ,cz+20);z++) {
                Column c=t.sample(x,z);
                if(!c.sea&&!c.hasWater()) put(out,x,c.surface+1,z,"minecraft:sand",minX,minZ,maxX,maxZ);
            }
    }

    private static void houses(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        int[][] lots={{-68,-62},{0,-76},{68,-60},{-78,8},{78,10},{-60,76},{12,78},{70,72}};
        for(int i=0;i<lots.length;i++) {
            int x=cx+lots[i][0],z=cz+lots[i][1];
            house(t,x,z,18+(i%3)*2,15+(i%2)*2,i,minX,minZ,maxX,maxZ,out);
        }
    }

    private static void house(VerdenTerrain t,int cx,int cz,int w,int d,int variant,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        Column c=t.sample(cx,cz);
        if(c.sea||c.hasWater()) return;
        int base=c.surface+1,x0=cx-w/2,x1=x0+w-1,z0=cz-d/2,z1=z0+d-1;
        String wall=(variant%2==0)?"minecraft:deepslate_bricks":"minecraft:polished_blackstone_bricks";
        String roof="minecraft:deepslate_tiles";
        for(int x=Math.max(minX,x0);x<=Math.min(maxX,x1);x++)
            for(int z=Math.max(minZ,z0);z<=Math.min(maxZ,z1);z++) {
                put(out,x,base,z,"minecraft:polished_blackstone",minX,minZ,maxX,maxZ);
                boolean edge=x==x0||x==x1||z==z0||z==z1;
                if(edge) for(int y=1;y<=5;y++) {
                    boolean door=z==z1&&Math.abs(x-cx)<=1&&y<=2;
                    if(!door) put(out,x,base+y,z,wall,minX,minZ,maxX,maxZ);
                }
                int dist=Math.min(Math.min(x-x0,x1-x),Math.min(z-z0,z1-z));
                if(dist==0) put(out,x,base+6,z,"minecraft:deepslate_brick_stairs",minX,minZ,maxX,maxZ);
                else if(dist<=2) put(out,x,base+7,z,roof,minX,minZ,maxX,maxZ);
                else put(out,x,base+8,z,roof,minX,minZ,maxX,maxZ);
            }
    }

    private static void put(Trees.Sink out,int x,int y,int z,String id,int minX,int minZ,int maxX,int maxZ) {
        if(x>=minX&&x<=maxX&&z>=minZ&&z<=maxZ&&y<VerdenTerrain.MAX_Y) out.set(x,y,z,id);
    }
}
