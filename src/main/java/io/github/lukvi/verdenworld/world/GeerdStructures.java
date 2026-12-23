package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

/**
 * Geerd: vila fria e acolhedora, casas de pedra com telhados inclinados cobertos de neve,
 * pequenas estalagens, viajantes e estrebaria. O Porco Dourado é uma hospedaria citada no Prelúdio.
 * O arranjo exato das construções é adaptação de gameplay.
 */
public final class GeerdStructures {
    private GeerdStructures() { }
    private static final int HALF=170;

    public static void render(VerdenTerrain t,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        Location loc=t.byId.get("geerd");
        if(loc==null||maxX<loc.x-HALF-8||minX>loc.x+HALF+8||maxZ<loc.z-HALF-8||minZ>loc.z+HALF+8) return;
        road(t,loc.x,loc.z,minX,minZ,maxX,maxZ,out);
        inn(t,loc.x-28,loc.z-24,minX,minZ,maxX,maxZ,out);
        stable(t,loc.x+88,loc.z+8,minX,minZ,maxX,maxZ,out);
        houses(t,loc.x,loc.z,minX,minZ,maxX,maxZ,out);
    }

    private static void road(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        for(int x=Math.max(minX,cx-HALF);x<=Math.min(maxX,cx+HALF);x++) {
            Column c=t.sample(x,cz);
            if(!c.sea&&!c.hasWater()) put(out,x,c.surface+1,cz,"minecraft:stone_bricks",minX,minZ,maxX,maxZ);
        }
    }

    private static void houses(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        int[][] lots={{-92,-86},{12,-100},{102,-75},{-104,55},{-8,88},{100,82}};
        for(int i=0;i<lots.length;i++) house(t,cx+lots[i][0],cz+lots[i][1],17+(i%2)*4,15+(i%3)*2,i,minX,minZ,maxX,maxZ,out);
    }

    private static void house(VerdenTerrain t,int cx,int cz,int w,int d,int v,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        Column c=t.sample(cx,cz); if(c.sea||c.hasWater()) return;
        int base=c.surface+1,x0=cx-w/2,x1=x0+w-1,z0=cz-d/2,z1=z0+d-1;
        String wall=v%2==0?"minecraft:stone_bricks":"minecraft:cobblestone";
        for(int x=Math.max(minX,x0);x<=Math.min(maxX,x1);x++) for(int z=Math.max(minZ,z0);z<=Math.min(maxZ,z1);z++) {
            put(out,x,base,z,"minecraft:polished_andesite",minX,minZ,maxX,maxZ);
            boolean edge=x==x0||x==x1||z==z0||z==z1;
            if(edge) for(int y=1;y<=5;y++) {
                boolean door=z==z1&&Math.abs(x-cx)<=1&&y<=2;
                if(!door) put(out,x,base+y,z,wall,minX,minZ,maxX,maxZ);
            }
            int dist=Math.min(Math.min(x-x0,x1-x),Math.min(z-z0,z1-z));
            if(dist==0) put(out,x,base+6,z,"minecraft:spruce_stairs",minX,minZ,maxX,maxZ);
            else if(dist<=2) put(out,x,base+7,z,"minecraft:spruce_planks",minX,minZ,maxX,maxZ);
            else put(out,x,base+8,z,"minecraft:snow_block",minX,minZ,maxX,maxZ);
        }
    }

    private static void inn(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        Column c=t.sample(cx,cz); if(c.sea||c.hasWater()) return;
        int base=c.surface+1,hx=20,hz=15;
        for(int x=Math.max(minX,cx-hx);x<=Math.min(maxX,cx+hx);x++) for(int z=Math.max(minZ,cz-hz);z<=Math.min(maxZ,cz+hz);z++) {
            boolean edge=x==cx-hx||x==cx+hx||z==cz-hz||z==cz+hz;
            put(out,x,base,z,"minecraft:spruce_planks",minX,minZ,maxX,maxZ);
            if(edge) for(int y=1;y<=7;y++) {
                boolean door=z==cz+hz&&Math.abs(x-cx)<=2&&y<=3;
                if(!door) put(out,x,base+y,z,y==7?"minecraft:dark_oak_planks":"minecraft:stone_bricks",minX,minZ,maxX,maxZ);
            }
            int dist=Math.min(Math.min(x-(cx-hx),(cx+hx)-x),Math.min(z-(cz-hz),(cz+hz)-z));
            if(dist<=1) put(out,x,base+8,z,"minecraft:spruce_stairs",minX,minZ,maxX,maxZ);
            else put(out,x,base+9,z,"minecraft:snow_block",minX,minZ,maxX,maxZ);
        }
        // Lareira e salão aquecido; mobiliário simples de estalagem.
        for(int y=1;y<=5;y++) put(out,cx-13,base+y,cz-8,"minecraft:stone_bricks",minX,minZ,maxX,maxZ);
        put(out,cx-13,base+1,cz-7,"minecraft:campfire",minX,minZ,maxX,maxZ);
        for(int dx:new int[]{-7,0,7}) {
            put(out,cx+dx,base+1,cz+3,"minecraft:dark_oak_planks",minX,minZ,maxX,maxZ);
            put(out,cx+dx,base+2,cz+4,"minecraft:dark_oak_stairs",minX,minZ,maxX,maxZ);
        }
        for(int x=cx+8;x<=cx+15;x++) put(out,x,base+1,cz-10,"minecraft:barrel",minX,minZ,maxX,maxZ);
        put(out,cx,base+5,cz,"minecraft:lantern",minX,minZ,maxX,maxZ);
    }

    private static void stable(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        Column c=t.sample(cx,cz); if(c.sea||c.hasWater()) return;
        int base=c.surface+1;
        for(int x=Math.max(minX,cx-13);x<=Math.min(maxX,cx+13);x++) for(int z=Math.max(minZ,cz-9);z<=Math.min(maxZ,cz+9);z++) {
            boolean edge=x==cx-13||x==cx+13||z==cz-9||z==cz+9;
            if(edge) for(int y=1;y<=4;y++) put(out,x,base+y,z,"minecraft:spruce_fence",minX,minZ,maxX,maxZ);
            if(z==cz-9||z==cz+9) put(out,x,base+5,z,"minecraft:spruce_planks",minX,minZ,maxX,maxZ);
        }
        for(int dx:new int[]{-7,0,7}) put(out,cx+dx,base+1,cz,"minecraft:hay_block",minX,minZ,maxX,maxZ);
    }

    private static void put(Trees.Sink out,int x,int y,int z,String id,int minX,int minZ,int maxX,int maxZ) {
        if(x>=minX&&x<=maxX&&z>=minZ&&z<=maxZ&&y<VerdenTerrain.MAX_Y) out.set(x,y,z,id);
    }
}
