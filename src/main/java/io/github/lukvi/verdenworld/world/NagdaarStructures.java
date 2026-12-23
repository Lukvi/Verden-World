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
    private static final int HALF_X = 300, HALF_Z = 235; // a muralha canônica permanece monumental

    public static void render(VerdenTerrain t,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        Location loc=t.byId.get("nagdaar");
        if(loc==null||maxX<loc.x-HALF_X-8||minX>loc.x+HALF_X+8||maxZ<loc.z-HALF_Z-8||minZ>loc.z+HALF_Z+8) return;
        lowerCity(t,loc.x-95,loc.z+20,minX,minZ,maxX,maxZ,out);
        wealthyDistrict(t,loc.x+160,loc.z-30,minX,minZ,maxX,maxZ,out);
        streets(t,loc.x,loc.z,minX,minZ,maxX,maxZ,out);
        outerWall(t,loc.x,loc.z,minX,minZ,maxX,maxZ,out);
    }

    private static void lowerCity(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        // A cidade baixa ocupa o setor ocidental interno da muralha, não um pequeno quarteirão isolado.
        // Lotes irregulares formam pequenos grupos de casas e deixam becos estreitos entre eles.
        // Quatro agrupamentos compactos criam quarteirões pobres separados por becos.
        // A malha deixa de repetir uma única matriz de lotes em toda a cidade baixa.
        int[][] districts={{-58,-54},{54,-54},{-58,54},{54,54}};
        for(int district=0;district<districts.length;district++) {
            int[] center=districts[district];
            for(int gx=-2;gx<=2;gx++) for(int gz=-2;gz<=2;gz++) {
                int h=mix(gx*7+district*31+17,gz*11-district*19-29);
                if(Math.floorMod(h,5)==0) continue;
                int x=cx+center[0]+gx*15+Math.floorMod(h>>>4,11)-5;
                int z=cz+center[1]+gz*15+Math.floorMod(h>>>9,11)-5;
                int w=7+Math.floorMod(h>>>13,4),d=7+Math.floorMod(h>>>18,4);
                poorHouse(t,x,z,w,d,h,minX,minZ,maxX,maxZ,out);
            }
        }
    }

    private static void poorHouse(VerdenTerrain t,int cx,int cz,int w,int d,int h,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        Column c=t.sample(cx,cz); if(c.sea||c.hasWater()) return;
        int base=c.surface+1,x0=cx-w/2,x1=x0+w-1,z0=cz-d/2,z1=z0+d-1;
        String wall=(h&1)==0?"minecraft:stone_bricks":"minecraft:cobblestone";
        for(int x=Math.max(minX,x0);x<=Math.min(maxX,x1);x++) for(int z=Math.max(minZ,z0);z<=Math.min(maxZ,z1);z++) {
            put(out,x,base,z,"minecraft:stone",minX,minZ,maxX,maxZ);
            boolean edge=x==x0||x==x1||z==z0||z==z1;
            if(edge) for(int y=1;y<=4;y++) {
                boolean door=z==z1&&Math.abs(x-cx)<=1&&y<=2;
                boolean window=y==3&&((z==z0||z==z1)&&Math.abs(x-cx)<=1);
                if(!door) put(out,x,base+y,z,window?"minecraft:iron_bars":wall,minX,minZ,maxX,maxZ);
            }
            int dist=Math.min(Math.min(x-x0,x1-x),Math.min(z-z0,z1-z));
            put(out,x,base+5,z,dist<=1?"minecraft:deepslate_tiles":"minecraft:deepslate_tiles",minX,minZ,maxX,maxZ);
        }
        // Mobiliário mínimo: casas pequenas, mas habitáveis, sem interiores vazios.
        int insideX=cx, insideZ=cz;
        put(out,insideX,base+1,insideZ,"minecraft:crafting_table",minX,minZ,maxX,maxZ);
        put(out,insideX+1,base+1,insideZ,"minecraft:barrel",minX,minZ,maxX,maxZ);
        put(out,insideX-1,base+1,insideZ,"minecraft:furnace",minX,minZ,maxX,maxZ);
        put(out,insideX,base+1,insideZ+2,"minecraft:chest",minX,minZ,maxX,maxZ);
        put(out,insideX,base+1,insideZ-2,"minecraft:loom",minX,minZ,maxX,maxZ);
        // Musgo e fuligem ficam sobre a cobertura, em manchas descontínuas,
        // sem transformar todos os telhados numa camada uniforme.
        for(int dx=-w/2+2;dx<=w/2-2;dx++) {
            for(int dz=-d/2+2;dz<=d/2-2;dz++) {
                int patch=mix(h+dx*13,dz*17-h);
                if(Math.floorMod(patch,19)==0) {
                    int roofY=base+6;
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
        for(int gx=-1;gx<=1;gx+=2) for(int gz=-1;gz<=1;gz+=2) {
            int h=mix(gx+29,gz-47);
            int x=cx+gx*18+Math.floorMod(h,3)-1,z=cz+gz*18+Math.floorMod(h>>>6,3)-1;
            mansion(t,x,z,14+Math.floorMod(h>>>12,3),13+Math.floorMod(h>>>17,3),h,minX,minZ,maxX,maxZ,out);
        }
        // Duas ruas delimitam os lotes; não atravessam o interior das mansões.
        for(int roadX : new int[]{cx}) {
            for(int z=Math.max(minZ,cz-40);z<=Math.min(maxZ,cz+40);z++) {
                Column c=t.sample(roadX,z); if(!c.sea&&!c.hasWater()) put(out,roadX,c.surface + 1,z,"minecraft:stone_bricks",minX,minZ,maxX,maxZ);
            }
        }
        for(int roadZ : new int[]{cz}) {
            for(int x=Math.max(minX,cx-40);x<=Math.min(maxX,cx+40);x++) {
                Column c=t.sample(x,roadZ); if(!c.sea&&!c.hasWater()) put(out,x,c.surface + 1,roadZ,"minecraft:stone_bricks",minX,minZ,maxX,maxZ);
            }
        }
    }

    private static void mansion(VerdenTerrain t,int cx,int cz,int w,int d,int h,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        Column c=t.sample(cx,cz); if(c.sea||c.hasWater()) return;
        int base=c.surface+1,x0=cx-w/2,x1=x0+w-1,z0=cz-d/2,z1=z0+d-1;
        for(int x=Math.max(minX,x0);x<=Math.min(maxX,x1);x++) for(int z=Math.max(minZ,z0);z<=Math.min(maxZ,z1);z++) {
            put(out,x,base,z,"minecraft:polished_deepslate",minX,minZ,maxX,maxZ);
            boolean edge=x==x0||x==x1||z==z0||z==z1;
            if(edge) for(int y=1;y<=6;y++) {
                boolean door=z==z1&&Math.abs(x-cx)<=2&&y<=4;
                if(!door) put(out,x,base+y,z,y==6?"minecraft:chiseled_stone_bricks":"minecraft:stone_bricks",minX,minZ,maxX,maxZ);
            }
            int dist=Math.min(Math.min(x-x0,x1-x),Math.min(z-z0,z1-z));
            put(out,x,base+7,z,"minecraft:deepslate_tiles",minX,minZ,maxX,maxZ);
        }
        for(int dx:new int[]{-w/2+3,w/2-3}) for(int dz:new int[]{-d/2+3,d/2-3}) {
            put(out,cx+dx,base+1,cz+dz,"minecraft:lantern",minX,minZ,maxX,maxZ);
        }
        // Interiores das residências ricas: armazenamento, leitura e trabalho doméstico.
        put(out,cx-2,base+1,cz-2,"minecraft:bookshelf",minX,minZ,maxX,maxZ);
        put(out,cx+2,base+1,cz-2,"minecraft:chest",minX,minZ,maxX,maxZ);
        put(out,cx-2,base+1,cz+2,"minecraft:barrel",minX,minZ,maxX,maxZ);
        put(out,cx+2,base+1,cz+2,"minecraft:crafting_table",minX,minZ,maxX,maxZ);
    }

    private static void streets(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        // Becos sinuosos acompanham os agrupamentos de casas; as travessas são curtas e desencontradas.
        for(int k=-6;k<=4;k++) {
            int baseX=cx-118+k*22;
            for(int z=Math.max(minZ,cz-112);z<=Math.min(maxZ,cz+112);z++) {
                double f=(z-(cz-112))/224.0;
                int segment=Math.floorDiv(z,17);
                int x=baseX+(int)Math.round(Math.sin(f*Math.PI*2.0+k*0.43)*5.0)
                        +Math.floorMod(mix(segment,k+71),3)-1;
                laneTile(t,x,z,minX,minZ,maxX,maxZ,out);
            }
        }
        for(int k=-4;k<=4;k++) {
            int baseZ=cz-78+k*38;
            for(int x=Math.max(minX,cx-145);x<=Math.min(maxX,cx+30);x++) {
                double f=(x-(cx-145))/175.0;
                int segment=Math.floorDiv(x,16);
                int z=baseZ+(int)Math.round(Math.sin(f*Math.PI*2.0+k*0.31)*4.0)
                        +Math.floorMod(mix(segment,k+113),3)-1;
                laneTile(t,x,z,minX,minZ,maxX,maxZ,out);
            }
        }
    }

    private static void laneTile(VerdenTerrain t,int x,int z,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        Column c=t.sample(x,z); if(c.sea||c.hasWater()) return;
        int h=mix(x,z);
        String paving=Math.floorMod(h,11)==0?"minecraft:mossy_cobblestone"
                :Math.floorMod(h,17)==0?"minecraft:gravel":"minecraft:cobblestone";
        put(out,x,c.surface + 1,z,paving,minX,minZ,maxX,maxZ);
    }

    /** Muralha medieval monumental de pedra e ameias; traçado e portão são adaptações de gameplay. */
    private static void outerWall(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        int west=cx-282,east=cx+282,north=cz-218,south=cz+218;
        int gateX=cx-95;
        for(int x=west;x<=east;x++) {
            wallSection(t,x,north,true,minX,minZ,maxX,maxZ,out);
            if(Math.abs(x-gateX)>5) wallSection(t,x,south,false,minX,minZ,maxX,maxZ,out);
        }
        for(int z=north;z<=south;z++) {
            wallSection(t,west,z,false,minX,minZ,maxX,maxZ,out);
            wallSection(t,east,z,false,minX,minZ,maxX,maxZ,out);
        }
        for(int x=west+48;x<east;x+=64) {
            wallTower(t,x,north,minX,minZ,maxX,maxZ,out);
            if(Math.abs(x-gateX)>24) wallTower(t,x,south,minX,minZ,maxX,maxZ,out);
        }
        for(int z=north+48;z<south;z+=64) {
            wallTower(t,west,z,minX,minZ,maxX,maxZ,out);
            wallTower(t,east,z,minX,minZ,maxX,maxZ,out);
        }
        wallTower(t,west,north,minX,minZ,maxX,maxZ,out);
        wallTower(t,east,north,minX,minZ,maxX,maxZ,out);
        wallTower(t,west,south,minX,minZ,maxX,maxZ,out);
        wallTower(t,east,south,minX,minZ,maxX,maxZ,out);
        gatehouse(t,gateX,south,minX,minZ,maxX,maxZ,out);
        gateApproach(t,gateX,south,minX,minZ,maxX,maxZ,out);
        wallWalk(t,west,east,north,south,minX,minZ,maxX,maxZ,out);
    }

    /**
     * Pátio de acesso ao portão e estrada de ligação à cidade baixa.
     * A praça, a largura e a iluminação são adaptações de gameplay.
     */
    private static void gateApproach(VerdenTerrain t,int gateX,int south,
                                     int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        // Pátio exterior e interior, sem nivelar artificialmente o relevo.
        for(int x=gateX-15;x<=gateX+15;x++) {
            for(int z=south-24;z<=south+30;z++) {
                Column col=t.sample(x,z); if(col.sea||col.hasWater()) continue;
                int dx=Math.abs(x-gateX), dz=Math.abs(z-south);
                boolean court=dx<=15&&dz<=13;
                boolean road=dx<=4&&z<south-12&&z>=south-82;
                if(!court&&!road) continue;
                int h=mix(x,z);
                String paving=(Math.floorMod(h,13)==0)?"minecraft:mossy_stone_bricks"
                        :(Math.floorMod(h,9)==0?"minecraft:stone_bricks":"minecraft:cobblestone");
                put(out,x,col.surface+1,z,paving,minX,minZ,maxX,maxZ);
                if(court&&(dx==15||dz==13)&&Math.floorMod(dx+dz,3)==0)
                    put(out,x,col.surface+2,z,"minecraft:stone_brick_wall",minX,minZ,maxX,maxZ);
            }
        }
        // Lanternas em pares marcam a aproximação sem transformar a entrada em avenida moderna.
        for(int z=south-18;z>=south-78;z-=20) {
            gateLamp(t,gateX-7,z,minX,minZ,maxX,maxZ,out);
            gateLamp(t,gateX+7,z,minX,minZ,maxX,maxZ,out);
        }
    }

    private static void gateLamp(VerdenTerrain t,int x,int z,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        Column col=t.sample(x,z); if(col.sea||col.hasWater()) return;
        int y=col.surface+1;
        put(out,x,y,z,"minecraft:stone_brick_wall",minX,minZ,maxX,maxZ);
        put(out,x,y+1,z,"minecraft:stone_brick_wall",minX,minZ,maxX,maxZ);
        put(out,x,y+2,z,"minecraft:lantern",minX,minZ,maxX,maxZ);
    }

    /** Passarela contínua: adaptação funcional/visual da muralha medieval. */
    private static void wallWalk(VerdenTerrain t,int west,int east,int north,int south,
                                 int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        for(int x=west+8;x<east-7;x++) {
            walkTile(t,x,north+3,minX,minZ,maxX,maxZ,out);
            walkTile(t,x,south-3,minX,minZ,maxX,maxZ,out);
            if(Math.floorMod(x-west,48)==0) {
                walkLantern(t,x,north+4,minX,minZ,maxX,maxZ,out);
                walkLantern(t,x,south-4,minX,minZ,maxX,maxZ,out);
            }
        }
        for(int z=north+8;z<south-7;z++) {
            walkTile(t,west+3,z,minX,minZ,maxX,maxZ,out);
            walkTile(t,east-3,z,minX,minZ,maxX,maxZ,out);
            if(Math.floorMod(z-north,48)==0) {
                walkLantern(t,west+4,z,minX,minZ,maxX,maxZ,out);
                walkLantern(t,east-4,z,minX,minZ,maxX,maxZ,out);
            }
        }
    }

    private static void walkTile(VerdenTerrain t,int x,int z,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        Column c=t.sample(x,z); if(c.sea||c.hasWater()) return;
        put(out,x,c.surface+14,z,"minecraft:stone_brick_slab",minX,minZ,maxX,maxZ);
    }

    private static void walkLantern(VerdenTerrain t,int x,int z,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        Column c=t.sample(x,z); if(c.sea||c.hasWater()) return;
        put(out,x,c.surface+15,z,"minecraft:lantern",minX,minZ,maxX,maxZ);
    }

    private static void wallSection(VerdenTerrain t,int x,int z,boolean alongX,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        Column c=t.sample(x,z); if(c.sea||c.hasWater()) return;
        int base=c.surface+1;
        for(int a=-2;a<=2;a++) for(int y=0;y<=13;y++) {
            int px=alongX?x:x+a, pz=alongX?z+a:z;
            String block=(y==0||y==13)?"minecraft:stone_bricks"
                    :(Math.floorMod(x+z+a+y,11)==0?"minecraft:cracked_stone_bricks":"minecraft:stone_bricks");
            put(out,px,base+y,pz,block,minX,minZ,maxX,maxZ);
        }
        for(int a=-2;a<=2;a++) {
            int px=alongX?x:x+a, pz=alongX?z+a:z;
            put(out,px,base+14,pz,"minecraft:stone_brick_slab",minX,minZ,maxX,maxZ);
            if(Math.floorMod((alongX?x:z)+a,2)==0)
                for(int y=14;y<=16;y++) put(out,px,base+y,pz,"minecraft:stone_bricks",minX,minZ,maxX,maxZ);
        }
    }

    private static void wallTower(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        Column c=t.sample(cx,cz); if(c.sea||c.hasWater()) return;
        int base=c.surface+1;
        for(int dx=-7;dx<=7;dx++) for(int dz=-7;dz<=7;dz++) {
            if(Math.max(Math.abs(dx),Math.abs(dz))>=5) {
                for(int y=0;y<=19;y++) {
                    boolean slit=(Math.abs(dx)==7||Math.abs(dz)==7)&&y>=8&&y<=12
                            &&((Math.abs(dx)==7&&dz==0)||(Math.abs(dz)==7&&dx==0));
                    if(!slit) put(out,cx+dx,base+y,cz+dz,y==19?"minecraft:chiseled_stone_bricks":"minecraft:stone_bricks",minX,minZ,maxX,maxZ);
                }
            }
        }
        for(int dx=-7;dx<=7;dx++) for(int dz=-7;dz<=7;dz++) {
            if(Math.max(Math.abs(dx),Math.abs(dz))>=5) {
                put(out,cx+dx,base+20,cz+dz,"minecraft:stone_brick_slab",minX,minZ,maxX,maxZ);
                if((dx+dz)%2==0) for(int y=20;y<=22;y++)
                    put(out,cx+dx,base+y,cz+dz,"minecraft:stone_bricks",minX,minZ,maxX,maxZ);
            }
        }
        put(out,cx,base+18,cz,"minecraft:lantern",minX,minZ,maxX,maxZ);
    }

    private static void gatehouse(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        Column c=t.sample(cx,cz); if(c.sea||c.hasWater()) return;
        int base=c.surface+1;
        for(int dx=-9;dx<=9;dx++) for(int dz=-7;dz<=7;dz++) {
            if(Math.abs(dx)<=5&&Math.abs(dz)<=2) {
                if(Math.abs(dz)==2) for(int y=1;y<=10;y++)
                    put(out,cx+dx,base+y,cz+dz,"minecraft:iron_bars",minX,minZ,maxX,maxZ);
                continue;
            }
            if(Math.abs(dx)>=7||Math.abs(dz)>=6)
                for(int y=1;y<=12;y++) put(out,cx+dx,base+y,cz+dz,"minecraft:stone_bricks",minX,minZ,maxX,maxZ);
        }
        for(int dx=-9;dx<=9;dx++) for(int dz=-7;dz<=7;dz++) {
            put(out,cx+dx,base+13,cz+dz,"minecraft:stone_bricks",minX,minZ,maxX,maxZ);
            if(dx%2==0) put(out,cx+dx,base+14,cz+dz,"minecraft:stone_bricks",minX,minZ,maxX,maxZ);
        }
        wallTower(t,cx-13,cz,minX,minZ,maxX,maxZ,out);
        wallTower(t,cx+13,cz,minX,minZ,maxX,maxZ,out);
    }

    private static int mix(int x,int z) { int h=x*0x45d9f3b+z*0x119de1f3; h=(h^(h>>>16))*0x45d9f3b; return h^(h>>>16); }
    private static void put(Trees.Sink out,int x,int y,int z,String id,int minX,int minZ,int maxX,int maxZ) {
        if(x>=minX&&x<=maxX&&z>=minZ&&z<=maxZ&&y<VerdenTerrain.MAX_Y) out.set(x,y,z,id);
    }
}
