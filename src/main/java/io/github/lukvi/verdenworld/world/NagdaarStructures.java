package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

/**
 * Composição inicial da capital de Nagdaar, baseada no Prelúdio:
 * cidade baixa de pedra, ruas estreitas e escuras, telhados com musgo/fuligem
 * e um distrito rico de mansões e vias mais cuidadas.
 * A posição relativa dos bairros e o traçado urbano são adaptações de gameplay.
 */
public final class NagdaarStructures {
    private NagdaarStructures() { }
    private static final int HALF_X = 300, HALF_Z = 235;

    public static void render(VerdenTerrain t,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        Location loc=t.byId.get("nagdaar");
        if(loc==null||maxX<loc.x-HALF_X-8||minX>loc.x+HALF_X+8||maxZ<loc.z-HALF_Z-8||minZ>loc.z+HALF_Z+8) return;
        lowerCity(t,loc.x-95,loc.z+20,minX,minZ,maxX,maxZ,out);
        wealthyDistrict(t,loc.x+160,loc.z-30,minX,minZ,maxX,maxZ,out);
        streets(t,loc.x,loc.z,minX,minZ,maxX,maxZ,out);
    }

    private static void lowerCity(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        for(int gx=-3;gx<=3;gx++) for(int gz=-3;gz<=3;gz++) {
            int h=mix(gx,gz);
            if(Math.floorMod(h,8)==0) continue;
            int x=cx+gx*47+Math.floorMod(h>>>4,13)-6;
            int z=cz+gz*43+Math.floorMod(h>>>9,13)-6;
            int w=17+Math.floorMod(h>>>13,8),d=15+Math.floorMod(h>>>18,8);
            poorHouse(t,x,z,w,d,h,minX,minZ,maxX,maxZ,out);
        }
    }

    private static void poorHouse(VerdenTerrain t,int cx,int cz,int w,int d,int h,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        Column c=t.sample(cx,cz); if(c.sea||c.hasWater()) return;
        int base=c.surface+1,x0=cx-w/2,x1=x0+w-1,z0=cz-d/2,z1=z0+d-1;
        String wall=(h&1)==0?"minecraft:stone_bricks":"minecraft:cobblestone";
        for(int x=Math.max(minX,x0);x<=Math.min(maxX,x1);x++) for(int z=Math.max(minZ,z0);z<=Math.min(maxZ,z1);z++) {
            put(out,x,base,z,"minecraft:stone",minX,minZ,maxX,maxZ);
            boolean edge=x==x0||x==x1||z==z0||z==z1;
            if(edge) for(int y=1;y<=6;y++) {
                boolean door=z==z1&&Math.abs(x-cx)<=1&&y<=2;
                boolean window=y==3&&((z==z0||z==z1)&&Math.abs(x-cx)<=1);
                if(!door) put(out,x,base+y,z,window?"minecraft:iron_bars":wall,minX,minZ,maxX,maxZ);
            }
            int dist=Math.min(Math.min(x-x0,x1-x),Math.min(z-z0,z1-z));
            if(dist<=1) put(out,x,base+7,z,"minecraft:deepslate_tiles",minX,minZ,maxX,maxZ);
            else put(out,x,base+8,z,"minecraft:deepslate_tiles",minX,minZ,maxX,maxZ);
        }
        // Musgo e fuligem ficam sobre a cobertura, em manchas descontínuas,
        // sem transformar todos os telhados numa camada uniforme.
        for(int dx=-w/2+2;dx<=w/2-2;dx++) {
            for(int dz=-d/2+2;dz<=d/2-2;dz++) {
                int patch=mix(h+dx*13,dz*17-h);
                if(Math.floorMod(patch,19)==0) {
                    int roofY=base+9;
                    String stain=Math.floorMod(patch>>>5,3)==0
                            ?"minecraft:moss_carpet":"minecraft:gray_carpet";
                    put(out,cx+dx,roofY,cz+dz,stain,minX,minZ,maxX,maxZ);
                    if(Math.floorMod(patch>>>9,3)==0)
                        put(out,cx+dx+1,roofY,cz+dz,stain,minX,minZ,maxX,maxZ);
                }
            }
        }
    }

    private static void wealthyDistrict(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        // Vias largas e lotes espaçados distinguem a zona abastada da cidade baixa.
        for(int gx=-1;gx<=1;gx++) for(int gz=-1;gz<=1;gz++) {
            int h=mix(gx+29,gz-47);
            int x=cx+gx*76+Math.floorMod(h,17)-8,z=cz+gz*72+Math.floorMod(h>>>6,17)-8;
            mansion(t,x,z,34+Math.floorMod(h>>>12,9),28+Math.floorMod(h>>>17,9),h,minX,minZ,maxX,maxZ,out);
        }
        for(int z=Math.max(minZ,cz-145);z<=Math.min(maxZ,cz+145);z++) {
            Column c=t.sample(cx,z); if(!c.sea&&!c.hasWater()) put(out,cx,c.surface+1,z,"minecraft:stone_bricks",minX,minZ,maxX,maxZ);
        }
        for(int x=Math.max(minX,cx-145);x<=Math.min(maxX,cx+145);x++) {
            Column c=t.sample(x,cz); if(!c.sea&&!c.hasWater()) put(out,x,c.surface+1,cz,"minecraft:stone_bricks",minX,minZ,maxX,maxZ);
        }
    }

    private static void mansion(VerdenTerrain t,int cx,int cz,int w,int d,int h,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        Column c=t.sample(cx,cz); if(c.sea||c.hasWater()) return;
        int base=c.surface+1,x0=cx-w/2,x1=x0+w-1,z0=cz-d/2,z1=z0+d-1;
        for(int x=Math.max(minX,x0);x<=Math.min(maxX,x1);x++) for(int z=Math.max(minZ,z0);z<=Math.min(maxZ,z1);z++) {
            put(out,x,base,z,"minecraft:polished_deepslate",minX,minZ,maxX,maxZ);
            boolean edge=x==x0||x==x1||z==z0||z==z1;
            if(edge) for(int y=1;y<=10;y++) {
                boolean door=z==z1&&Math.abs(x-cx)<=2&&y<=4;
                if(!door) put(out,x,base+y,z,y==10?"minecraft:chiseled_stone_bricks":"minecraft:stone_bricks",minX,minZ,maxX,maxZ);
            }
            int dist=Math.min(Math.min(x-x0,x1-x),Math.min(z-z0,z1-z));
            if(dist<=2) put(out,x,base+11,z,"minecraft:deepslate_tiles",minX,minZ,maxX,maxZ);
            else put(out,x,base+12,z,"minecraft:deepslate_tiles",minX,minZ,maxX,maxZ);
        }
        for(int dx:new int[]{-w/2+3,w/2-3}) for(int dz:new int[]{-d/2+3,d/2-3}) {
            put(out,cx+dx,base+1,cz+dz,"minecraft:lantern",minX,minZ,maxX,maxZ);
        }
    }

    private static void streets(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        // Becos estreitos na cidade baixa; pavimento irregular e pouco iluminado.
        for(int k=-3;k<=3;k++) {
            int x=cx-95+k*47;
            for(int z=Math.max(minZ,cz-180);z<=Math.min(maxZ,cz+180);z++) {
                Column c=t.sample(x,z); if(c.sea||c.hasWater()) continue;
                put(out,x,c.surface+1,z,Math.floorMod(x+z,7)==0?"minecraft:mossy_cobblestone":"minecraft:cobblestone",minX,minZ,maxX,maxZ);
            }
        }
    }

    private static int mix(int x,int z) { int h=x*0x45d9f3b+z*0x119de1f3; h=(h^(h>>>16))*0x45d9f3b; return h^(h>>>16); }
    private static void put(Trees.Sink out,int x,int y,int z,String id,int minX,int minZ,int maxX,int maxZ) {
        if(x>=minX&&x<=maxX&&z>=minZ&&z<=maxZ&&y<VerdenTerrain.MAX_Y) out.set(x,y,z,id);
    }
}
