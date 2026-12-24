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
        canals(t, loc.x, loc.z, minX, minZ, maxX, maxZ, out);
        streets(t, loc.x, loc.z, minX, minZ, maxX, maxZ, out);
        buildings(t, loc.x, loc.z, minX, minZ, maxX, maxZ, out);
        bridges(t, loc.x, loc.z, minX, minZ, maxX, maxZ, out);
        moorings(t, loc.x, loc.z, minX, minZ, maxX, maxZ, out);
    }

    private static void canals(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        // Rodi não cria cursos d'água artificiais em linhas retas. A água e o leito
        // vêm exclusivamente da hidrografia do mapa; aqui só marcamos margens existentes.
        int x0=Math.max(minX,cx-HALF), x1=Math.min(maxX,cx+HALF);
        int z0=Math.max(minZ,cz-HALF), z1=Math.min(maxZ,cz+HALF);
        for(int x=x0;x<=x1;x++) for(int z=z0;z<=z1;z++) {
            Column c=t.sample(x,z);
            if(!c.river || !c.hasWater()) continue;
            // Reemite a água exatamente no leito já definido por rivers.txt e
            // VerdenTerrain. Isso mantém a estrutura autocontida nos previews e
            // nos testes sem desenhar canais novos nem deslocar a hidrografia.
            for(int y=c.surface+1;y<=c.water;y++)
                put(out,x,y,z,"minecraft:water",minX,minZ,maxX,maxZ);
            boolean edge=false;
            for(int[] d:new int[][]{{1,0},{-1,0},{0,1},{0,-1}}) {
                Column n=t.sample(x+d[0],z+d[1]);
                if(!n.river || !n.hasWater()) { edge=true; break; }
            }
            if(edge) put(out,x,c.surface+1,z,"minecraft:mossy_stone_bricks",minX,minZ,maxX,maxZ);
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
    
        SettlementInteriorStructures.furnishHome(t,cx,cz,15,13,cx^cz,minX,minZ,maxX,maxZ,out);
    }
    private static void bridges(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        // Pontes são derivadas das linhas cartografadas em rivers.txt. Não se
        // presume que um canal reto exista em coordenadas escolhidas à mão.
        for (VerdenTerrain.RiverInfo river : t.riverInfos()) {
            if (river.pending || river.xs.length < 2) continue;
            int lastX = Integer.MIN_VALUE, lastZ = Integer.MIN_VALUE;
            for (int i = 0; i + 1 < river.xs.length; i++) {
                double ax = river.xs[i], az = river.zs[i];
                double bx = river.xs[i + 1], bz = river.zs[i + 1];
                double dx = bx - ax, dz = bz - az;
                double length = Math.hypot(dx, dz);
                if (length < 24) continue;
                int x = (int)Math.round((ax + bx) * 0.5);
                int z = (int)Math.round((az + bz) * 0.5);
                if (Math.abs(x - cx) > HALF - 12 || Math.abs(z - cz) > HALF - 12) continue;
                if (x < minX - 12 || x > maxX + 12 || z < minZ - 12 || z > maxZ + 12) continue;
                if (lastX != Integer.MIN_VALUE && Math.hypot(x - lastX, z - lastZ) < 88) continue;

                Column channel = t.sample(x, z);
                if (!channel.river || !channel.hasWater()) continue;
                double nx = -dz / length, nz = dx / length;
                int span = Math.max(8, (int)Math.ceil(river.width * 0.5) + 5);
                int bankAX = (int)Math.round(x - nx * span), bankAZ = (int)Math.round(z - nz * span);
                int bankBX = (int)Math.round(x + nx * span), bankBZ = (int)Math.round(z + nz * span);
                Column bankA = t.sample(bankAX, bankAZ), bankB = t.sample(bankBX, bankBZ);
                if (bankA.sea || bankB.sea || bankA.hasWater() || bankB.hasWater()
                        || bankA.river || bankB.river || bankA.lake || bankB.lake) continue;

                int deckY = Math.max(bankA.surface, bankB.surface) + 1;
                if (deckY < channel.water + 1 || deckY - Math.min(bankA.surface, bankB.surface) > 3
                        || deckY - channel.water > 8) continue;
                int halfDeck = 2;
                for (int across = -span; across <= span; across++) {
                    int px = (int)Math.round(x + nx * across);
                    int pz = (int)Math.round(z + nz * across);
                    if (px < minX || px > maxX || pz < minZ || pz > maxZ) continue;
                    Column ground = t.sample(px, pz);
                    if (ground.sea || ground.lake) continue;
                    for (int along = -halfDeck; along <= halfDeck; along++) {
                        int tx = (int)Math.round(px + dx / length * along);
                        int tz = (int)Math.round(pz + dz / length * along);
                        if (tx < minX || tx > maxX || tz < minZ || tz > maxZ) continue;
                        put(out, tx, deckY, tz, "minecraft:dark_oak_planks", minX,minZ,maxX,maxZ);
                        if (Math.abs(along) == halfDeck)
                            put(out, tx, deckY + 1, tz, "minecraft:dark_oak_fence", minX,minZ,maxX,maxZ);
                    }
                    // Pilares apenas sob o tabuleiro e dentro do leito: nunca
                    // transformam as margens em palafitas nem bloqueiam o canal.
                    if (ground.river && ground.hasWater() && across % 6 == 0)
                        for (int y = deckY - 1; y > ground.water - 1; y--)
                            put(out, px, y, pz, "minecraft:dark_oak_log", minX,minZ,maxX,maxZ);
                }
                lastX = x;
                lastZ = z;
            }
        }
    }
    private static void moorings(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        for(int[] p:new int[][]{{-58,-58},{58,-58},{-58,58},{58,58}}) {
            int x=cx+p[0],z=cz+p[1]; Column c=t.sample(x,z); int y=c.surface+1;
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
