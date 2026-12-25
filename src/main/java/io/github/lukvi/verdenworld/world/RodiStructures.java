package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

/**
 * Rodi: assentamento sobre canais, fachadas coloridas, janelas antigas,
 * lamparinas em varais de ferro, gôndolas nos cais e uma pequena taverna.
 * A malha exata dos canais e dos lotes é adaptação de gameplay.
 */
public final class RodiStructures {
    private RodiStructures() { }
    private static final int HALF = 190;

    public static void render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Location loc = t.byId.get("rodi");
        if (loc == null || maxX < loc.x - HALF - 8 || minX > loc.x + HALF + 8
                || maxZ < loc.z - HALF - 8 || minZ > loc.z + HALF + 8) return;
        streets(t, loc.x, loc.z, minX, minZ, maxX, maxZ, out);
        canals(t, loc.x, loc.z, minX, minZ, maxX, maxZ, out);
        buildings(t, loc.x, loc.z, minX, minZ, maxX, maxZ, out);
        bridges(t, loc.x, loc.z, minX, minZ, maxX, maxZ, out);
        moorings(t, loc.x, loc.z, minX, minZ, maxX, maxZ, out);
    }

    private static int canalWaterY(VerdenTerrain t,int cx,int cz) {
        // A água fica um bloco abaixo do ponto mais baixo das margens do
        // assentamento. Assim o canal é escavado na cidade, sem parecer um rio
        // natural que simplesmente nasce no meio do terreno.
        int lowestBank = Integer.MAX_VALUE;
        for (int offset=-150; offset<=150; offset+=6) {
            for (int side : new int[]{-3,3}) {
                lowestBank = Math.min(lowestBank,t.sample(cx-58+side,cz+offset).surface);
                lowestBank = Math.min(lowestBank,t.sample(cx+58+side,cz+offset).surface);
                lowestBank = Math.min(lowestBank,t.sample(cx+offset,cz-58+side).surface);
                lowestBank = Math.min(lowestBank,t.sample(cx+offset,cz+58+side).surface);
            }
        }
        return lowestBank-1;
    }

    private static void canals(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        // Rede urbana de canais construída dentro de Rodi: dois eixos em cada
        // direção, interligados nos cruzamentos e fechados por comportas nas
        // extremidades. É infraestrutura da cidade, não um rio natural novo.
        int waterY=canalWaterY(t,cx,cz), bedY=waterY-3;
        for(int offset=-150;offset<=150;offset++) {
            for(int axis=-1;axis<=1;axis+=2) {
                for(int across=-2;across<=2;across++) {
                    carveCanalColumn(t,cx+axis*58,cz+offset,true,across,waterY,bedY,minX,minZ,maxX,maxZ,out);
                    carveCanalColumn(t,cx+offset,cz+axis*58,false,across,waterY,bedY,minX,minZ,maxX,maxZ,out);
                }
            }
        }
        // Comportas de pedra marcam o término de cada braço; a malha permanece
        // conectada entre si, sem pontas de água expostas no terreno.
        for(int axis=-1;axis<=1;axis+=2) {
            for(int side=-2;side<=2;side++) {
                for(int y=waterY-2;y<=waterY+2;y++) {
                    put(out,cx+axis*58+side,y,cz-150,"minecraft:stone_bricks",minX,minZ,maxX,maxZ);
                    put(out,cx+axis*58+side,y,cz+150,"minecraft:stone_bricks",minX,minZ,maxX,maxZ);
                    put(out,cx-150,y,cz+axis*58+side,"minecraft:stone_bricks",minX,minZ,maxX,maxZ);
                    put(out,cx+150,y,cz+axis*58+side,"minecraft:stone_bricks",minX,minZ,maxX,maxZ);
                }
            }
        }
    }

    private static void carveCanalColumn(VerdenTerrain t,int x,int z,boolean vertical,int across,int waterY,int bedY,
                                         int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        int px=vertical?x+across:x, pz=vertical?z:z+across;
        if(px<minX||px>maxX||pz<minZ||pz>maxZ) return;
        Column channel=t.sample(px,pz);
        for(int y=bedY;y<=waterY;y++)
            put(out,px,y,pz,y==bedY?"minecraft:stone_bricks":"minecraft:water",minX,minZ,maxX,maxZ);
        for(int y=waterY+1;y<=Math.max(waterY+2,channel.surface+1);y++)
            put(out,px,y,pz,"minecraft:air",minX,minZ,maxX,maxZ);

        if(Math.abs(across)==2) {
            int bankX=vertical?x+Integer.signum(across)*3:x;
            int bankZ=vertical?z:z+Integer.signum(across)*3;
            if(bankX>=minX&&bankX<=maxX&&bankZ>=minZ&&bankZ<=maxZ) {
                Column bank=t.sample(bankX,bankZ);
                for(int y=waterY+1;y<=Math.max(waterY+1,bank.surface+1);y++)
                    put(out,bankX,y,bankZ,"minecraft:stone_bricks",minX,minZ,maxX,maxZ);
                put(out,bankX,bank.surface+1,bankZ,"minecraft:stone_brick_slab[type=top]",minX,minZ,maxX,maxZ);
            }
        }
    }
    private static void streets(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        for(int k=-2;k<=2;k++) {
            int x=cx+k*58,z0=cz-170,z1=cz+170;
            for(int z=Math.max(minZ,z0);z<=Math.min(maxZ,z1);z++) for(int dx=-5;dx<=5;dx++) {
                if(Math.abs(k)==1&&Math.abs(dx)<=2) continue;
                Column c=t.sample(x+dx,z); if(c.sea||c.hasWater()) continue;
                put(out,x+dx,c.surface,z,"minecraft:stone_bricks",minX,minZ,maxX,maxZ);
            }
            int z=cz+k*58;
            for(int xx=Math.max(minX,cx-170);xx<=Math.min(maxX,cx+170);xx++) for(int dz=-5;dz<=5;dz++) {
                if(Math.abs(k)==1&&Math.abs(dz)<=2) continue;
                Column c=t.sample(xx,z+dz); if(c.sea||c.hasWater()) continue;
                put(out,xx,c.surface,z+dz,"minecraft:stone_bricks",minX,minZ,maxX,maxZ);
            }
        }
    }
    private static void buildings(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        String[] colors={"minecraft:terracotta","minecraft:orange_terracotta","minecraft:yellow_terracotta","minecraft:light_blue_terracotta","minecraft:lime_terracotta"};
        int index=0;
        // Nove quarteirões entre os canais. Cada um recebe quatro casas menores,
        // deixando vielas e um miolo livre em vez de um único bloco isolado.
        for(int gx=-1;gx<=1;gx++) for(int gz=-1;gz<=1;gz++) {
            int blockX=cx+gx*116, blockZ=cz+gz*116;
            for(int sx:new int[]{-1,1}) for(int sz:new int[]{-1,1}) {
                int x=blockX+sx*24+Math.floorMod(index*7,5)-2;
                int z=blockZ+sz*22+Math.floorMod(index*11,5)-2;
                house(t,x,z,colors[Math.floorMod(index++,colors.length)],minX,minZ,maxX,maxZ,out);
            }
        }
        // Taverna pequena junto ao canal oriental, visível do cais.
        house(t,cx+78,cz,"minecraft:dark_oak_planks",minX,minZ,maxX,maxZ,out);
        Column c=t.sample(cx+78,cz);
        if(!c.sea&&!c.hasWater()) {
            int y=c.surface+6;
            put(out,cx+78,y,cz,"minecraft:lantern",minX,minZ,maxX,maxZ);
            put(out,cx+76,c.surface+1,cz+7,"minecraft:barrel",minX,minZ,maxX,maxZ);
        }
    }
    private static void house(VerdenTerrain t,int cx,int cz,String wall,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        Column c=t.sample(cx,cz); if(c.sea||c.hasWater()) return;
        int base=c.surface+1;
        for(int dx=-7;dx<=7;dx++) for(int dz=-6;dz<=6;dz++) {
            boolean edge=Math.abs(dx)==7||Math.abs(dz)==6;
            put(out,cx+dx,base,cz+dz,"minecraft:oak_planks",minX,minZ,maxX,maxZ);
            if(edge) for(int dy=1;dy<=6;dy++) {
                boolean window=dy==3&&((Math.abs(dx)==7&&Math.abs(dz)==2)||(Math.abs(dz)==6&&Math.abs(dx)==3));
                boolean door=dz==6&&Math.abs(dx)<=1&&dy<=2;
                if(!door) put(out,cx+dx,base+dy,cz+dz,window?"minecraft:dark_oak_trapdoor[open=false]":wall,minX,minZ,maxX,maxZ);
            }
            // Telhado completo de duas águas: cada faixa cobre toda a profundidade,
            // subindo até a cumeeira central; não deixa o miolo da casa aberto.
            int roofY=base+7+(7-Math.abs(dx))/2;
            String roofBlock=Math.abs(dx)==7 ? "minecraft:dark_oak_stairs[facing="+(dx<0?"east":"west")+",half=bottom,shape=straight,waterlogged=false]" : "minecraft:dark_oak_planks";
            for(int rz=-6;rz<=6;rz++)
                put(out,cx+dx,roofY,cz+rz,roofBlock,minX,minZ,maxX,maxZ);
        }
        // Sacadas pequenas com floreiras: detalhe recorrente nas fachadas de Rodi.
        for(int bx:new int[]{-4,4}) {
            for(int dx=-2;dx<=2;dx++)
                put(out,cx+bx+dx,base+2,cz+7,"minecraft:oak_slab",minX,minZ,maxX,maxZ);
            for(int dx:new int[]{-2,2})
                put(out,cx+bx+dx,base+3,cz+7,"minecraft:oak_fence",minX,minZ,maxX,maxZ);
            put(out,cx+bx,base+3,cz+7,"minecraft:potted_poppy",minX,minZ,maxX,maxZ);
            put(out,cx+bx,base+1,cz+8,"minecraft:lantern",minX,minZ,maxX,maxZ);
        }
        // Rede decorativa entre duas janelas, representada por malha leve.
        for(int dx=-1;dx<=1;dx++)
            put(out,cx+dx,base+5,cz+7,"minecraft:cobweb",minX,minZ,maxX,maxZ);
    
        SettlementInteriorStructures.clearHomeInterior(t,cx,cz,15,13,6,minX,minZ,maxX,maxZ,out);
        SettlementInteriorStructures.furnishHome(t,cx,cz,15,13,cx^cz,minX,minZ,maxX,maxZ,out);
    }
    private static void bridges(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        // Travessias acompanham a malha viária e cruzam os canais exatamente
        // onde as ruas transversais chegam às margens.
        int deckY=canalWaterY(t,cx,cz)+1;
        for(int canalX:new int[]{-58,58}) for(int crossingZ:new int[]{-116,0,116})
            canalBridge(cx+canalX,cz+crossingZ,true,deckY,
                    Math.abs(canalX/58+crossingZ/116)%2==0,minX,minZ,maxX,maxZ,out);
        for(int canalZ:new int[]{-58,58}) for(int crossingX:new int[]{-116,0,116})
            canalBridge(cx+crossingX,cz+canalZ,false,deckY,
                    Math.abs(canalZ/58+crossingX/116)%2==0,minX,minZ,maxX,maxZ,out);
    }

    private static void canalBridge(int cx,int cz,boolean vertical,int deckY,boolean stone,
                                    int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        for(int across=-3;across<=3;across++) for(int along=-2;along<=2;along++) {
            int x=vertical?cx+across:cx+along;
            int z=vertical?cz+along:cz+across;
            String deck=stone?"minecraft:stone_bricks":"minecraft:oak_planks";
            put(out,x,deckY,z,deck,minX,minZ,maxX,maxZ);
            if(Math.abs(across)==3)
                put(out,x,deckY+1,z,stone?"minecraft:stone_brick_wall":"minecraft:oak_fence",
                        minX,minZ,maxX,maxZ);
        }
    }
    private static void moorings(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        for(int[] p:new int[][]{{-58,-58},{58,-58},{-58,58},{58,58}}) {
            int x=cx+p[0],z=cz+p[1]; int y=canalWaterY(t,cx,cz)+1;
            // Gôndola representada por casco estreito e bancos; não é entidade navegável ainda.
            for(int i=-4;i<=4;i++) {
                put(out,x+i,y,z,"minecraft:dark_oak_slab",minX,minZ,maxX,maxZ);
                if(Math.abs(i)==4) put(out,x+i,y+1,z,"minecraft:dark_oak_fence",minX,minZ,maxX,maxZ);
            }
            put(out,x,y+1,z,"minecraft:dark_oak_stairs[facing=north]",minX,minZ,maxX,maxZ);
            for(int dy=1;dy<=3;dy++) put(out,x-7,y+dy,z,"minecraft:iron_bars",minX,minZ,maxX,maxZ);
            put(out,x-7,y+4,z,"minecraft:lantern[hanging=true]",minX,minZ,maxX,maxZ);
        }
    }
    private static void put(Trees.Sink out,int x,int y,int z,String id,int minX,int minZ,int maxX,int maxZ) {
        if(x>=minX&&x<=maxX&&z>=minZ&&z<=maxZ&&y>=VerdenTerrain.MIN_Y&&y<=VerdenTerrain.MAX_Y) out.set(x,y,z,id);
    }
}
