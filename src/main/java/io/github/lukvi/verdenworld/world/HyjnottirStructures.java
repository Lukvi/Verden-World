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

    private static final int HALF = 190;

    public static void render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Location loc = t.byId.get("hyjnottir");
        if (loc == null || maxX < loc.x - HALF - 8 || minX > loc.x + HALF + 8
                || maxZ < loc.z - HALF - 8 || minZ > loc.z + HALF + 8) return;

        market(t, loc.x + 8, loc.z + 4, minX, minZ, maxX, maxZ, out);
        // Moradias agrupadas em pequenos núcleos irregulares, próximas ao mercado.
        // A distribuição é uma adaptação visual, não uma afirmação de cânone.
        int[][] homes = {
            {-96,-52},{-58,-88},{-8,-92},{48,-82},{92,-42},
            {-104,4},{-58,38},{-8,48},{48,52},{94,18},
            {-88,82},{-34,96},{34,92},{86,82}
        };
        for (int i=0;i<homes.length;i++) {
            int x=loc.x+homes[i][0], z=loc.z+homes[i][1];
            house(t,x,z,10+(i%3)*2,9+(i%3),i,minX,minZ,maxX,maxZ,out);
        }
        // Equipamentos coletivos em torno do mercado: serviços permanentes são
        // adaptações de gameplay, não estabelecimentos nomeados no texto.
        serviceBuilding(t,loc.x+47,loc.z+2,0,minX,minZ,maxX,maxZ,out); // casa de refeições/hospedaria
        serviceBuilding(t,loc.x-45,loc.z+2,1,minX,minZ,maxX,maxZ,out); // loja de mantimentos
        outbuilding(t,loc.x-126,loc.z-92,minX,minZ,maxX,maxZ,out);
        outbuilding(t,loc.x+128,loc.z+112,minX,minZ,maxX,maxZ,out);
        lane(t, loc.x, loc.z, minX, minZ, maxX, maxZ, out);
    }

    private static void lane(VerdenTerrain t, int cx, int cz, int minX, int minZ,
                             int maxX, int maxZ, Trees.Sink out) {
        // Pequeno circuito em torno do mercado, com ruas secundárias curtas.
        windingLane(t,cx-112,cz-62,cx-54,cz-112,true,9,minX,minZ,maxX,maxZ,out);
        windingLane(t,cx-54,cz-112,cx+58,cz-108,true,8,minX,minZ,maxX,maxZ,out);
        windingLane(t,cx+58,cz-108,cx+116,cz-48,false,8,minX,minZ,maxX,maxZ,out);
        windingLane(t,cx+116,cz-48,cx+108,cz+62,false,9,minX,minZ,maxX,maxZ,out);
        windingLane(t,cx+108,cz+62,cx+42,cz+112,true,8,minX,minZ,maxX,maxZ,out);
        windingLane(t,cx+42,cz+112,cx-72,cz+108,true,8,minX,minZ,maxX,maxZ,out);
        windingLane(t,cx-72,cz+108,cx-120,cz+38,false,8,minX,minZ,maxX,maxZ,out);
        windingLane(t,cx-120,cz+38,cx-112,cz-62,false,8,minX,minZ,maxX,maxZ,out);
        windingLane(t,cx-28,cz-8,cx-76,cz-56,true,5,minX,minZ,maxX,maxZ,out);
        windingLane(t,cx+28,cz+14,cx+72,cz+66,true,5,minX,minZ,maxX,maxZ,out);
    }

    private static void windingLane(VerdenTerrain t,int x0,int z0,int x1,int z1,boolean horizontal,
                                    double bend,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        int steps=Math.max(Math.abs(x1-x0),Math.abs(z1-z0));
        for(int i=0;i<=steps;i++) {
            double u=i/(double)Math.max(1,steps);
            double curve=Math.sin(u*Math.PI*2.0)*bend+Math.sin(u*Math.PI*4.0)*bend*0.22;
            int x=(int)Math.round(x0+(x1-x0)*u+(horizontal?0:curve));
            int z=(int)Math.round(z0+(z1-z0)*u+(horizontal?curve:0));
            for(int w=-1;w<=1;w++) {
                int px=x+(horizontal?0:w),pz=z+(horizontal?w:0);
                Column c=t.sample(px,pz);
                if(!c.sea&&!c.hasWater()) put(out,px,c.surface+1,pz,"minecraft:gravel",minX,minZ,maxX,maxZ);
            }
        }
    }

    private static void branch(VerdenTerrain t,int x0,int z0,int x1,int z1,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        int steps=Math.max(Math.abs(x1-x0),Math.abs(z1-z0));
        for(int i=0;i<=steps;i++) {
            int x=x0+(x1-x0)*i/steps, z=z0+(z1-z0)*i/steps;
            Column c=t.sample(x,z);
            if(!c.sea&&!c.hasWater()) put(out,x,c.surface + 1,z,"minecraft:gravel",minX,minZ,maxX,maxZ);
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
        // Interior compacto com armazenamento e postos de trabalho básicos.
        put(out,cx,base+1,cz,"minecraft:barrel",minX,minZ,maxX,maxZ);
        put(out,cx+2,base+1,cz,"minecraft:crafting_table",minX,minZ,maxX,maxZ);
        put(out,cx-2,base+1,cz,"minecraft:furnace",minX,minZ,maxX,maxZ);
        put(out,cx,base+1,cz+2,"minecraft:chest",minX,minZ,maxX,maxZ);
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

    /** Estabelecimentos fixos são adaptação para dar suporte ao cotidiano do mercado. */
    private static void serviceBuilding(VerdenTerrain t,int cx,int cz,int role,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        Column c=t.sample(cx,cz); if(c.sea||c.hasWater()) return;
        int base=c.surface+1,w=15,d=11,x0=cx-w/2,x1=x0+w-1,z0=cz-d/2,z1=z0+d-1;
        String wall=role==0?"minecraft:cobblestone":"minecraft:stone_bricks";
        for(int x=Math.max(minX,x0);x<=Math.min(maxX,x1);x++) for(int z=Math.max(minZ,z0);z<=Math.min(maxZ,z1);z++) {
            put(out,x,base,z,"minecraft:stone",minX,minZ,maxX,maxZ);
            boolean edge=x==x0||x==x1||z==z0||z==z1;
            if(edge) for(int yy=1;yy<=4;yy++) {
                boolean door=z==z1&&Math.abs(x-cx)<=1&&yy<=2;
                boolean window=yy==3&&((z==z0||z==z1)&&Math.abs(x-cx)<=1);
                if(!door) put(out,x,base+yy,z,window?"minecraft:glass_pane":wall,minX,minZ,maxX,maxZ);
            }
            int e=Math.min(Math.min(x-x0,x1-x),Math.min(z-z0,z1-z));
            if(e==0) put(out,x,base+5,z,"minecraft:spruce_stairs",minX,minZ,maxX,maxZ);
            else if(e<=2) put(out,x,base+6,z,"minecraft:spruce_planks",minX,minZ,maxX,maxZ);
            else put(out,x,base+6,z,"minecraft:spruce_slab",minX,minZ,maxX,maxZ);
        }
        if(role==0) {
            put(out,cx-3,base+1,cz,"minecraft:campfire",minX,minZ,maxX,maxZ);
            put(out,cx+2,base+1,cz-1,"minecraft:oak_fence",minX,minZ,maxX,maxZ);
            put(out,cx+2,base+2,cz-1,"minecraft:oak_slab",minX,minZ,maxX,maxZ);
            put(out,cx-2,base+1,cz+2,"minecraft:barrel",minX,minZ,maxX,maxZ);
        } else {
            for(int dx=-3;dx<=3;dx+=2) put(out,cx+dx,base+1,cz-1,"minecraft:barrel",minX,minZ,maxX,maxZ);
            put(out,cx,base+1,cz+2,"minecraft:chest",minX,minZ,maxX,maxZ);
        }
        int chimneyX=cx+w/2-2, chimneyZ=cz-d/2+2;
        for(int yy=1;yy<=6;yy++) put(out,chimneyX,base+yy,chimneyZ,"minecraft:stone_bricks",minX,minZ,maxX,maxZ);
        put(out,chimneyX,base+7,chimneyZ,"minecraft:campfire",minX,minZ,maxX,maxZ);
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
