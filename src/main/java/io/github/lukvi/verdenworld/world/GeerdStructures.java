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
    private static final int HALF=190;

    public static void render(VerdenTerrain t,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        Location loc=t.byId.get("geerd");
        if(loc==null||maxX<loc.x-HALF-8||minX>loc.x+HALF+8||maxZ<loc.z-HALF-8||minZ>loc.z+HALF+8) return;
        road(t,loc.x,loc.z,minX,minZ,maxX,maxZ,out);
        square(t,loc.x,loc.z,minX,minZ,maxX,maxZ,out);
        inn(t,loc.x-40,loc.z-35,minX,minZ,maxX,maxZ,out);
        stable(t,loc.x+120,loc.z+90,minX,minZ,maxX,maxZ,out);
        houses(t,loc.x,loc.z,minX,minZ,maxX,maxZ,out);
        shop(t,loc.x+40,loc.z-38,0,minX,minZ,maxX,maxZ,out);
        shop(t,loc.x+50,loc.z+22,1,minX,minZ,maxX,maxZ,out);
        shop(t,loc.x-70,loc.z+28,2,minX,minZ,maxX,maxZ,out);
        marketStalls(t,loc.x,loc.z,minX,minZ,maxX,maxZ,out);
        lanterns(t,loc.x,loc.z,minX,minZ,maxX,maxZ,out);
        alleys(t,loc.x,loc.z,minX,minZ,maxX,maxZ,out);
    }

    private static void road(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        // Circuito de ruas em torno do largo: os caminhos passam pelos serviços e
        // pelas fachadas residenciais, sem criar dois eixos que cortam toda a vila.
        curvedRoad(t,cx-112,cz-76,cx+22,cz-92,true,10,"minecraft:stone_bricks",minX,minZ,maxX,maxZ,out);
        curvedRoad(t,cx+22,cz-92,cx+112,cz-34,false,9,"minecraft:stone_bricks",minX,minZ,maxX,maxZ,out);
        curvedRoad(t,cx+112,cz-34,cx+96,cz+82,true,9,"minecraft:stone_bricks",minX,minZ,maxX,maxZ,out);
        curvedRoad(t,cx+96,cz+82,cx-38,cz+104,true,8,"minecraft:stone_bricks",minX,minZ,maxX,maxZ,out);
        curvedRoad(t,cx-38,cz+104,cx-118,cz+42,false,9,"minecraft:stone_bricks",minX,minZ,maxX,maxZ,out);
        curvedRoad(t,cx-118,cz+42,cx-112,cz-76,false,8,"minecraft:stone_bricks",minX,minZ,maxX,maxZ,out);
        // Ramais curtos conectam a estalagem, o comércio e a estrebaria.
        curvedRoad(t,cx-78,cz-50,cx-40,cz-35,true,4,"minecraft:coarse_dirt",minX,minZ,maxX,maxZ,out);
        curvedRoad(t,cx+54,cz+55,cx+120,cz+90,true,5,"minecraft:coarse_dirt",minX,minZ,maxX,maxZ,out);
    }

    private static void curvedRoad(VerdenTerrain t,int x0,int z0,int x1,int z1,boolean horizontal,
                                   double bend,String block,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        int steps=Math.max(Math.abs(x1-x0),Math.abs(z1-z0));
        for(int i=0;i<=steps;i++) {
            double u=i/(double)Math.max(1,steps);
            double curve=Math.sin(u*Math.PI*2.0)*bend+Math.sin(u*Math.PI*4.0)*bend*0.18;
            int x=(int)Math.round(x0+(x1-x0)*u+(horizontal?0:curve));
            int z=(int)Math.round(z0+(z1-z0)*u+(horizontal?curve:0));
            for(int w=-1;w<=1;w++) {
                int px=x+(horizontal?0:w),pz=z+(horizontal?w:0);
                Column c=t.sample(px,pz);
                if(!c.sea&&!c.hasWater()) put(out,px,c.surface+1,pz,block,minX,minZ,maxX,maxZ);
            }
        }
    }

    /** Praça central pavimentada e irregular, ponto de encontro do comércio. */
    private static void square(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        for(int x=Math.max(minX,cx-34);x<=Math.min(maxX,cx+34);x++)
            for(int z=Math.max(minZ,cz-29);z<=Math.min(maxZ,cz+29);z++) {
                int dx=x-cx,dz=z-cz;
                if(dx*dx/2+dz*dz<900) {
                    Column col=t.sample(x,z);
                    if(!col.sea&&!col.hasWater()) put(out,x,col.surface + 1,z,"minecraft:stone_bricks",minX,minZ,maxX,maxZ);
                }
            }
        // bancos de madeira e um pequeno marco de pedra, sem monumentalidade.
        for(int dx:new int[]{-22,22}) {
            Column col=t.sample(cx+dx,cz+12);
            if(!col.sea&&!col.hasWater()) {
                put(out,cx+dx,col.surface+1,cz+12,"minecraft:spruce_slab",minX,minZ,maxX,maxZ);
                put(out,cx+dx,col.surface+2,cz+12,"minecraft:spruce_fence",minX,minZ,maxX,maxZ);
            }
        }
        Column center=t.sample(cx,cz);
        if(!center.sea&&!center.hasWater()) {
            for(int y=1;y<=2;y++) put(out,cx,center.surface+y,cz,"minecraft:stone_bricks",minX,minZ,maxX,maxZ);
            put(out,cx,center.surface+3,cz,"minecraft:lantern",minX,minZ,maxX,maxZ);
        }
    }

    private static void path(VerdenTerrain t,int x0,int z0,int x1,int z1,String block,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        int steps=Math.max(Math.abs(x1-x0),Math.abs(z1-z0));
        for(int i=0;i<=steps;i++) {
            int x=x0+(x1-x0)*i/Math.max(1,steps),z=z0+(z1-z0)*i/Math.max(1,steps);
            for(int w=-1;w<=1;w++) {
                int px=x+(Math.abs(x1-x0)>Math.abs(z1-z0)?0:w),pz=z+(Math.abs(x1-x0)>Math.abs(z1-z0)?w:0);
                Column col=t.sample(px,pz);
                if(!col.sea&&!col.hasWater()) put(out,px,col.surface + 1,pz,block,minX,minZ,maxX,maxZ);
            }
        }
    }

    private static void shop(VerdenTerrain t,int cx,int cz,int type,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        Column c=t.sample(cx,cz); if(c.sea||c.hasWater()) return;
        int base=c.surface+1,hx=8,hz=6;
        for(int x=Math.max(minX,cx-hx);x<=Math.min(maxX,cx+hx);x++) for(int z=Math.max(minZ,cz-hz);z<=Math.min(maxZ,cz+hz);z++) {
            boolean edge=x==cx-hx||x==cx+hx||z==cz-hz||z==cz+hz;
            put(out,x,base,z,"minecraft:stone_bricks",minX,minZ,maxX,maxZ);
            if(edge) for(int y=1;y<=4;y++) {
                boolean door=z==cz+hz&&Math.abs(x-cx)<=1&&y<=2;
                if(!door) put(out,x,base+y,z,"minecraft:dark_oak_planks",minX,minZ,maxX,maxZ);
            }
            int dist=Math.min(Math.min(x-(cx-hx),(cx+hx)-x),Math.min(z-(cz-hz),(cz+hz)-z));
            if(dist==0) put(out,x,base+5,z,"minecraft:spruce_stairs",minX,minZ,maxX,maxZ);
            else if(dist<=2) put(out,x,base+6,z,"minecraft:spruce_planks",minX,minZ,maxX,maxZ);
            else put(out,x,base+7,z,"minecraft:snow_block",minX,minZ,maxX,maxZ);
        }
        for(int dx:new int[]{-4,0,4}) put(out,cx+dx,base+1,cz+hz+1,"minecraft:barrel",minX,minZ,maxX,maxZ);
        put(out,cx,base+1,cz+hz+2,type==1?"minecraft:loom":"minecraft:crafting_table",minX,minZ,maxX,maxZ);
        put(out,cx,base+5,cz+hz+2,"minecraft:lantern",minX,minZ,maxX,maxZ);
    }

    private static void marketStalls(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        for(int i=0;i<4;i++) {
            int sx=cx-18+i*12,sz=cz-13;
            Column col=t.sample(sx,sz); if(col.sea||col.hasWater()) continue;
            int y=col.surface+1;
            for(int dx=-3;dx<=3;dx++) {
                put(out,sx+dx,y,sz,"minecraft:spruce_planks",minX,minZ,maxX,maxZ);
                if(dx%2==0) {
                    put(out,sx+dx,y+1,sz-2,"minecraft:spruce_fence",minX,minZ,maxX,maxZ);
                    put(out,sx+dx,y+1,sz+2,"minecraft:spruce_fence",minX,minZ,maxX,maxZ);
                    put(out,sx+dx,y+3,sz,"minecraft:white_wool",minX,minZ,maxX,maxZ);
                }
            }
            for(int dx:new int[]{-2,0,2}) put(out,sx+dx,y+1,sz,"minecraft:barrel",minX,minZ,maxX,maxZ);
        }
    }

    private static void lanterns(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        int[][] posts={{-80,-25},{-35,-75},{35,-75},{85,-20},{-95,65},{-35,105},{55,95},{125,85}};
        for(int[] p:posts) {
            int x=cx+p[0],z=cz+p[1]; Column col=t.sample(x,z); if(col.sea||col.hasWater()) continue;
            int y=col.surface+1;
            for(int dy=0;dy<5;dy++) put(out,x,y+dy,z,"minecraft:oak_fence",minX,minZ,maxX,maxZ);
            put(out,x,y+5,z,"minecraft:lantern",minX,minZ,maxX,maxZ);
        }
    }

    private static void alleys(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        // Paredes baixas e trechos estreitos criam becos, sem cercar a vila.
        int[][] walls={{-132,-75,-132,15},{72,-140,72,-48},{-150,110,-70,110},{118,95,198,95}};
        for(int[] w:walls) {
            int steps=Math.max(Math.abs(w[2]-w[0]),Math.abs(w[3]-w[1]));
            for(int i=0;i<=steps;i++) {
                int x=cx+w[0]+(w[2]-w[0])*i/Math.max(1,steps),z=cz+w[1]+(w[3]-w[1])*i/Math.max(1,steps);
                Column col=t.sample(x,z); if(col.sea||col.hasWater()) continue;
                put(out,x,col.surface+1,z,"minecraft:stone_bricks",minX,minZ,maxX,maxZ);
                put(out,x,col.surface+2,z,"minecraft:stone_bricks",minX,minZ,maxX,maxZ);
                put(out,x,col.surface+3,z,"minecraft:stone_bricks",minX,minZ,maxX,maxZ);
            }
        }
    }

    private static void houses(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        int[][] lots={
            {-116,-82},{-72,-108},{-18,-112},{48,-102},{100,-66},
            {-126,-22},{-82,-12},{-22,-72},{42,-58},{112,8},
            {-112,52},{-62,88},{-8,112},{54,104},{112,78},
            {-102,108},{18,68},{78,-118}
        };
        for(int i=0;i<lots.length;i++) house(t,cx+lots[i][0]*3/4,cz+lots[i][1]*3/4,13+(i%2)*3,12+(i%3)*2,i,minX,minZ,maxX,maxZ,out);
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
        // Interior doméstico compacto: armazenamento, preparo de alimentos e luz.
        put(out,cx-2,base+1,cz,"minecraft:barrel",minX,minZ,maxX,maxZ);
        put(out,cx+2,base+1,cz,"minecraft:furnace",minX,minZ,maxX,maxZ);
        put(out,cx,base+1,cz+2,"minecraft:crafting_table",minX,minZ,maxX,maxZ);
        put(out,cx,base+1,cz-2,"minecraft:chest",minX,minZ,maxX,maxZ);
        put(out,cx,base+4,cz,"minecraft:lantern",minX,minZ,maxX,maxZ);
    }

    private static void inn(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        Column c=t.sample(cx,cz); if(c.sea||c.hasWater()) return;
        int base=c.surface+1,hx=16,hz=12;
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
