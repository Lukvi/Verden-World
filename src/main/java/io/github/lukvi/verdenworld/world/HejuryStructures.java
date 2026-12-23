package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

/**
 * Hejury: pequeno vilarejo rural, com lareiras acesas, carroças e rotina cotidiana.
 * O texto descreve uma comunidade vulnerável e casas com chaminés; não define
 * material arquitetônico nem planta. Madeira, pedra e distribuição são tradução
 * visual deliberadamente simples, não afirmações de cânone.
 */
public final class HejuryStructures {
    private HejuryStructures() { }
    private static final int HALF = 155;

    public static void render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Location loc = t.byId.get("hejury");
        if (loc == null || maxX < loc.x - HALF - 8 || minX > loc.x + HALF + 8
                || maxZ < loc.z - HALF - 8 || minZ > loc.z + HALF + 8) return;
        paths(t, loc.x, loc.z, minX, minZ, maxX, maxZ, out);
        int[][] lots = {{-75,-72},{-10,-91},{68,-63},{-91,28},{-18,64},{72,55},{26,112}};
        for (int i=0;i<lots.length;i++) {
            int x=loc.x+lots[i][0], z=loc.z+lots[i][1];
            house(t,x,z,15+(i%3)*2,13+(i%2)*2,i,minX,minZ,maxX,maxZ,out);
        }
        cart(t,loc.x+43,loc.z+10,minX,minZ,maxX,maxZ,out);
        cart(t,loc.x-48,loc.z+92,minX,minZ,maxX,maxZ,out);
        well(t,loc.x+8,loc.z+9,minX,minZ,maxX,maxZ,out);
    }

    private static void paths(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        for(int x=Math.max(minX,cx-HALF);x<=Math.min(maxX,cx+HALF);x++) {
            Column c=t.sample(x,cz);
            if(!c.sea&&!c.hasWater()) put(out,x,c.surface+1,cz,"minecraft:dirt_path",minX,minZ,maxX,maxZ);
        }
        for(int z=Math.max(minZ,cz-HALF);z<=Math.min(maxZ,cz+HALF);z++) {
            Column c=t.sample(cx,z);
            if(!c.sea&&!c.hasWater()) put(out,cx,c.surface+1,z,"minecraft:dirt_path",minX,minZ,maxX,maxZ);
        }
    }

    private static void house(VerdenTerrain t,int cx,int cz,int w,int d,int v,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        Column c=t.sample(cx,cz); if(c.sea||c.hasWater()) return;
        int base=c.surface+1,x0=cx-w/2,x1=x0+w-1,z0=cz-d/2,z1=z0+d-1;
        String wall=(v%3==0)?"minecraft:cobblestone":(v%3==1?"minecraft:oak_planks":"minecraft:spruce_planks");
        for(int x=Math.max(minX,x0);x<=Math.min(maxX,x1);x++) for(int z=Math.max(minZ,z0);z<=Math.min(maxZ,z1);z++) {
            put(out,x,base,z,"minecraft:oak_planks",minX,minZ,maxX,maxZ);
            boolean edge=x==x0||x==x1||z==z0||z==z1;
            if(edge) for(int y=1;y<=4;y++) {
                boolean door=z==z1&&Math.abs(x-cx)<=1&&y<=2;
                boolean window=y==3&&((z==z0||z==z1)&&Math.abs(x-cx)<=1);
                if(!door) put(out,x,base+y,z,window?"minecraft:glass_pane":wall,minX,minZ,maxX,maxZ);
            }
            int edgeDist=Math.min(Math.min(x-x0,x1-x),Math.min(z-z0,z1-z));
            if(edgeDist==0) put(out,x,base+5,z,"minecraft:spruce_stairs",minX,minZ,maxX,maxZ);
            else if(edgeDist<=2) put(out,x,base+6,z,"minecraft:spruce_planks",minX,minZ,maxX,maxZ);
            else put(out,x,base+6,z,"minecraft:spruce_slab",minX,minZ,maxX,maxZ);
        }
        // Chaminé baixa e discreta, com fumaça sugerida pelo fogo da lareira.
        int chimneyX=cx+w/2-2, chimneyZ=cz-d/2+2;
        for(int y=1;y<=7;y++) put(out,chimneyX,base+y,chimneyZ,"minecraft:bricks",minX,minZ,maxX,maxZ);
        put(out,chimneyX,base+8,chimneyZ,"minecraft:campfire",minX,minZ,maxX,maxZ);
        put(out,cx-w/2-1,base+1,cz+2,"minecraft:composter",minX,minZ,maxX,maxZ);
        put(out,cx+w/2+1,base+1,cz+2,"minecraft:barrel",minX,minZ,maxX,maxZ);
    }

    private static void cart(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        Column c=t.sample(cx,cz); if(c.sea||c.hasWater()) return;
        int y=c.surface+1;
        for(int x=-2;x<=2;x++) put(out,cx+x,y,cz,"minecraft:oak_slab",minX,minZ,maxX,maxZ);
        for(int x : new int[]{-2,2}) {
            put(out,cx+x,y-1,cz-1,"minecraft:oak_fence",minX,minZ,maxX,maxZ);
            put(out,cx+x,y-1,cz+1,"minecraft:oak_fence",minX,minZ,maxX,maxZ);
        }
        for(int x=-1;x<=1;x++) put(out,cx+x,y+1,cz,"minecraft:hay_block",minX,minZ,maxX,maxZ);
        put(out,cx-3,y,cz,"minecraft:oak_fence",minX,minZ,maxX,maxZ);
        put(out,cx+3,y,cz,"minecraft:oak_fence",minX,minZ,maxX,maxZ);
    }

    private static void well(VerdenTerrain t,int x,int z,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        Column c=t.sample(x,z); if(c.sea||c.hasWater()) return;
        int y=c.surface+1;
        for(int dx=-1;dx<=1;dx++) for(int dz=-1;dz<=1;dz++)
            if(Math.abs(dx)+Math.abs(dz)==2) put(out,x+dx,y,z+dz,"minecraft:cobblestone",minX,minZ,maxX,maxZ);
        put(out,x,y+1,z,"minecraft:oak_fence",minX,minZ,maxX,maxZ);
        put(out,x,y+2,z,"minecraft:oak_fence",minX,minZ,maxX,maxZ);
        put(out,x,y+3,z,"minecraft:oak_slab",minX,minZ,maxX,maxZ);
    }

    private static void put(Trees.Sink out,int x,int y,int z,String id,int minX,int minZ,int maxX,int maxZ) {
        if(x>=minX&&x<=maxX&&z>=minZ&&z<=maxZ&&y>VerdenTerrain.MIN_Y&&y<VerdenTerrain.MAX_Y)
            out.set(x,y,z,id);
    }
}
