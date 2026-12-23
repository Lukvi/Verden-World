package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

/**
 * Primeira composição de Okse, baseada na descrição do Prelúdio:
 * vilarejo praiano movimentado, casas rústicas de madeira, jardins floridos,
 * ruas adornadas com vasos/guirlandas e palmeiras na costa.
 *
 * A malha exata de ruas e lotes é adaptação de gameplay, não geografia canônica.
 */
public final class OkseStructures {
    private OkseStructures() { }
    private static final int HALF = 230;

    public static void render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Location loc = t.byId.get("okse");
        if (loc == null || maxX < loc.x - HALF - 12 || minX > loc.x + HALF + 12
                || maxZ < loc.z - HALF - 12 || minZ > loc.z + HALF + 12) return;

        streets(t, loc.x, loc.z, minX, minZ, maxX, maxZ, out);
        houses(t, loc.x, loc.z, minX, minZ, maxX, maxZ, out);
        gardens(t, loc.x, loc.z, minX, minZ, maxX, maxZ, out);
        waterfront(t, loc.x, loc.z, minX, minZ, maxX, maxZ, out);
        tradeSquare(t, loc.x, loc.z, minX, minZ, maxX, maxZ, out);
        warehouses(t, loc.x, loc.z, minX, minZ, maxX, maxZ, out);
        flowerArches(t, loc.x, loc.z, minX, minZ, maxX, maxZ, out);
        cartYard(t, loc.x, loc.z, minX, minZ, maxX, maxZ, out);
    }

    private static void streets(VerdenTerrain t, int cx, int cz, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        // Duas ruas costeiras sinuosas e becos curtos substituem a grade ortogonal.
        curvedStreet(t,cx-158,cz-24,cx+158,cz-24,true,22,minX,minZ,maxX,maxZ,out);
        // A malha acompanha os agrupamentos residenciais e converge para o largo,
        // sem o antigo cruzamento em quatro braços que cortava a vila ao meio.
        curvedStreet(t,cx-158,cz+74,cx-18,cz-24,false,18,minX,minZ,maxX,maxZ,out);
        curvedStreet(t,cx-18,cz-24,cx+118,cz+104,true,17,minX,minZ,maxX,maxZ,out);
        curvedStreet(t,cx+54,cz-24,cx+142,cz+82,false,12,minX,minZ,maxX,maxZ,out);
    }

    private static void curvedStreet(VerdenTerrain t,int x0,int z0,int x1,int z1,boolean horizontal,
                                     double bend,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        int steps=Math.max(Math.abs(x1-x0),Math.abs(z1-z0));
        for(int i=0;i<=steps;i++) {
            double u=i/(double)Math.max(1,steps);
            double curve=Math.sin(u*Math.PI*2.0)*bend+Math.sin(u*Math.PI*4.0)*bend*0.16;
            int x=(int)Math.round(x0+(x1-x0)*u+(horizontal?0:curve));
            int z=(int)Math.round(z0+(z1-z0)*u+(horizontal?curve:0));
            for(int w=-1;w<=1;w++) {
                int px=x+(horizontal?0:w),pz=z+(horizontal?w:0);
                Column c=t.sample(px,pz);
                if(c.sea||c.hasWater()||c.beach) continue;
                String block=Math.floorMod(mix(px,pz),13)==0?"minecraft:mossy_cobblestone":"minecraft:cobblestone";
                put(out,px,c.surface+1,pz,block,minX,minZ,maxX,maxZ);
            }
        }
    }

    private static void houses(VerdenTerrain t, int cx, int cz, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        // Lotes agrupados em pequenas vizinhanças, com quintais e intervalos irregulares.
        // A distribuição evita a leitura de tabuleiro sem inventar um traçado costeiro.
        int[][] lots={
            {-132,-62},{-94,-104},{-42,-116},{18,-102},{76,-112},{128,-72},
            {-146,-8},{-104,-22},{-58,-48},{42,-46},{96,-16},{144,18},
            {-126,58},{-82,96},{-22,78},{34,104},{88,82},{132,112},
            {-28,22},{54,24},{-166,92}
        };
        for(int i=0;i<lots.length;i++) {
            int h=mix(lots[i][0]+31,lots[i][1]-17);
            int x=cx+lots[i][0]+Math.floorMod(h,11)-5;
            int z=cz+lots[i][1]+Math.floorMod(h>>>7,11)-5;
            int w=9+Math.floorMod(h>>>9,6);
            int d=8+Math.floorMod(h>>>13,6);
            house(t,x,z,w,d,h,minX,minZ,maxX,maxZ,out);
        }
    }

    private static void house(VerdenTerrain t, int cx, int cz, int w, int d, int h,
                              int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Column c = t.sample(cx, cz);
        if (c.sea || c.hasWater() || c.beach) return;
        int base = c.surface + 1, x0 = cx - w / 2, x1 = x0 + w - 1, z0 = cz - d / 2, z1 = z0 + d - 1;
        String[] woods = {"minecraft:oak_planks", "minecraft:spruce_planks", "minecraft:birch_planks"};
        String wall = woods[Math.floorMod(h >>> 3, woods.length)];
        String roof = (h & 1) == 0 ? "minecraft:spruce_stairs" : "minecraft:oak_stairs";
        for (int x = Math.max(minX, x0); x <= Math.min(maxX, x1); x++) for (int z = Math.max(minZ, z0); z <= Math.min(maxZ, z1); z++) {
            put(out, x, base, z, "minecraft:oak_planks", minX, minZ, maxX, maxZ);
            boolean edge = x == x0 || x == x1 || z == z0 || z == z1;
            if (edge) for (int dy = 1; dy <= 5; dy++) {
                boolean door = z == z1 && Math.abs(x - cx) <= 1 && dy <= 2;
                boolean window = dy == 3 && ((z == z0 || z == z1) && Math.abs(x - cx) <= 2
                        || (x == x0 || x == x1) && Math.abs(z - cz) <= 2);
                if (!door) put(out, x, base + dy, z, window ? "minecraft:glass_pane" : wall, minX, minZ, maxX, maxZ);
            }
            // Telhado inclinado simples, em madeira e sem volume excessivo.
            int edgeDist = Math.min(Math.min(x - x0, x1 - x), Math.min(z - z0, z1 - z));
            if (edgeDist == 0) put(out, x, base + 6, z, roof, minX, minZ, maxX, maxZ);
            else if (edgeDist == 1) put(out, x, base + 7, z, roof, minX, minZ, maxX, maxZ);
            else if (edgeDist == 2) put(out, x, base + 8, z, "minecraft:oak_planks", minX, minZ, maxX, maxZ);
            else put(out, x, base + 8, z, "minecraft:oak_planks", minX, minZ, maxX, maxZ);
        }
        // Varanda pequena e barris de apoio à atividade de pesca/comércio.
        for (int dx = -2; dx <= 2; dx++) put(out, cx + dx, base + 1, z1 + 2, "minecraft:oak_slab", minX, minZ, maxX, maxZ);
        put(out, cx + w / 2 + 1, base + 1, cz, "minecraft:barrel", minX, minZ, maxX, maxZ);
    }

    private static void gardens(VerdenTerrain t, int cx, int cz, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        String[] flowers = {"minecraft:cornflower", "minecraft:oxeye_daisy", "minecraft:allium",
                "minecraft:pink_tulip", "minecraft:azure_bluet", "minecraft:orange_tulip"};
        for (int gx = -2; gx <= 2; gx++) for (int gz = -2; gz <= 2; gz++) {
            int h = mix(gx + 41, gz - 13);
            if (Math.floorMod(h, 3) == 0) continue;
            int x = cx + gx * 58 + Math.floorMod(h >>> 7, 17) - 8;
            int z = cz + gz * 58 + Math.floorMod(h >>> 12, 17) - 8;
            Column c = t.sample(x, z);
            if (c.sea || c.hasWater() || c.beach || c.flat > 0.9) continue;
            for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
                boolean edge = Math.abs(dx) == 3 || Math.abs(dz) == 3;
                int px = x + dx, pz = z + dz;
                Column p = t.sample(px, pz);
                if (p.sea || p.hasWater()) continue;
                if (edge) put(out, px, p.surface + 1, pz, "minecraft:oak_fence", minX, minZ, maxX, maxZ);
                else if ((mix(px, pz) & 3) == 0)
                    put(out, px, p.surface + 1, pz, flowers[Math.floorMod(mix(px, pz) >>> 4, flowers.length)],
                            minX, minZ, maxX, maxZ);
            }
            // Vasos nos acessos e junto às fachadas.
            for (int dx : new int[]{-4, 4}) {
                put(out, x + dx, c.surface + 1, z, "minecraft:flower_pot", minX, minZ, maxX, maxZ);
                put(out, x + dx, c.surface + 2, z, flowers[Math.floorMod(h >>> (dx < 0 ? 20 : 24), flowers.length)],
                        minX, minZ, maxX, maxZ);
            }
        }
    }

    private static void waterfront(VerdenTerrain t, int cx, int cz, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        // Procura água próxima em quatro direções; não presume qual lado da vila é a costa.
        int bestX = 0, bestZ = 0, best = Integer.MAX_VALUE;
        for (int r = 80; r <= 320; r += 20) for (int[] dir : new int[][]{{1,0},{-1,0},{0,1},{0,-1}}) {
            int x = cx + dir[0] * r, z = cz + dir[1] * r;
            Column c = t.sample(x, z);
            if ((c.sea || c.hasWater()) && r < best) { best = r; bestX = x; bestZ = z; }
        }
        if (best == Integer.MAX_VALUE) return;
        int dx = Integer.compare(bestX, cx), dz = Integer.compare(bestZ, cz);
        int endX = cx + dx * (best + 35), endZ = cz + dz * (best + 35);
        // Cais principal largo o bastante para circulação de carga e pessoas.
        int length = best + 35;
        for (int i = 0; i <= length; i++) {
            int x = cx + dx * i, z = cz + dz * i;
            for (int side = -2; side <= 2; side++) {
                int px = x + (dx == 0 ? side : 0), pz = z + (dz == 0 ? side : 0);
                if (px < minX || px > maxX || pz < minZ || pz > maxZ) continue;
                Column c = t.sample(px, pz);
                int y = c.sea ? VerdenTerrain.SEA + 1 : c.surface + 1;
                put(out, px, y, pz, "minecraft:oak_planks", minX, minZ, maxX, maxZ);
                if (Math.abs(side) == 2 && i % 7 == 0) {
                    put(out, px, y + 1, pz, "minecraft:oak_fence", minX, minZ, maxX, maxZ);
                    put(out, px, y + 2, pz, "minecraft:oak_fence", minX, minZ, maxX, maxZ);
                }
            }
            if (i % 18 == 0) {
                int px = x + (dx == 0 ? 3 : 0), pz = z + (dz == 0 ? 3 : 0);
                Column post = t.sample(px, pz);
                int y = post.sea ? VerdenTerrain.SEA + 1 : post.surface + 1;
                put(out, px, y, pz, "minecraft:oak_log", minX, minZ, maxX, maxZ);
                put(out, px, y + 1, pz, "minecraft:oak_log", minX, minZ, maxX, maxZ);
                put(out, px, y + 2, pz, "minecraft:lantern", minX, minZ, maxX, maxZ);
            }
        }
        // Plataforma de carga transversal na ponta do cais.
        for (int along = -8; along <= 8; along++) for (int across = -6; across <= 6; across++) {
            int px = endX + (dx == 0 ? across : along);
            int pz = endZ + (dz == 0 ? across : along);
            if (px < minX || px > maxX || pz < minZ || pz > maxZ) continue;
            Column c = t.sample(px, pz);
            int y = c.sea ? VerdenTerrain.SEA + 1 : c.surface + 1;
            put(out, px, y, pz, "minecraft:oak_planks", minX, minZ, maxX, maxZ);
            if ((Math.abs(along) == 8 || Math.abs(across) == 6)
                    && Math.floorMod(along + across, 3) == 0)
                put(out, px, y + 1, pz, "minecraft:oak_fence", minX, minZ, maxX, maxZ);
        }
        for (int side : new int[]{-5,5}) {
            int px = endX + (dx == 0 ? side : 0), pz = endZ + (dz == 0 ? side : 0);
            Column c = t.sample(px,pz);
            int y = c.sea ? VerdenTerrain.SEA + 1 : c.surface + 1;
            put(out,px,y,pz,"minecraft:oak_log",minX,minZ,maxX,maxZ);
            put(out,px,y+1,pz,"minecraft:oak_log",minX,minZ,maxX,maxZ);
        }
        // Palmeiras marcam a borda costeira sem introduzir uma espécie tropical no interior do vilarejo.
        for (int i = 0; i <= length; i += 34) {
            int x = cx + dx * Math.max(0, best - 18), z = cz + dz * Math.max(0, best - 18);
            x += (dz == 0 ? (i - length / 2) : 0);
            z += (dx == 0 ? (i - length / 2) : 0);
            Column c = t.sample(x, z);
            if (!c.sea && !c.hasWater()) palm(x, z, c.surface + 1, minX, minZ, maxX, maxZ, out);
        }
    }

    /** Praça de trocas para o fluxo de mercadores e marinheiros descrito no livro. */
    private static void tradeSquare(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        for(int x=Math.max(minX,cx-32);x<=Math.min(maxX,cx+32);x++)
            for(int z=Math.max(minZ,cz-26);z<=Math.min(maxZ,cz+26);z++) {
                Column col=t.sample(x,z);
                if(col.sea||col.hasWater()||col.beach) continue;
                int dx=x-cx,dz=z-cz;
                if(dx*dx+dz*dz<1050) {
                    String paving=Math.floorMod(x*3+z,11)==0?"minecraft:mossy_cobblestone":"minecraft:cobblestone";
                    put(out,x,col.surface + 1,z,paving,minX,minZ,maxX,maxZ);
                }
            }
        // Bancas baixas e abertas, com produtos de viagem e carga.
        for(int i=0;i<5;i++) {
            int sx=cx-22+i*11,sz=cz-8;
            Column col=t.sample(sx,sz); if(col.sea||col.hasWater()||col.beach) continue;
            int y=col.surface+1;
            for(int dx=-3;dx<=3;dx++) {
                put(out,sx+dx,y,sz,"minecraft:oak_slab",minX,minZ,maxX,maxZ);
                if(dx%2==0) {
                    put(out,sx+dx,y+1,sz-2,"minecraft:oak_fence",minX,minZ,maxX,maxZ);
                    put(out,sx+dx,y+1,sz+2,"minecraft:oak_fence",minX,minZ,maxX,maxZ);
                    put(out,sx+dx,y+3,sz,"minecraft:white_wool",minX,minZ,maxX,maxZ);
                }
            }
            for(int dx:new int[]{-2,0,2}) put(out,sx+dx,y+1,sz,"minecraft:barrel",minX,minZ,maxX,maxZ);
            put(out,sx,y+1,sz+2,"minecraft:hay_block",minX,minZ,maxX,maxZ);
        }
        // Um marco central de amarração e encontro, sem monumento ou estátua inventada.
        Column center=t.sample(cx,cz);
        if(!center.sea&&!center.hasWater()&&!center.beach) {
            put(out,cx,center.surface+1,cz,"minecraft:barrel",minX,minZ,maxX,maxZ);
            put(out,cx+1,center.surface+1,cz,"minecraft:barrel",minX,minZ,maxX,maxZ);
            put(out,cx,center.surface+2,cz,"minecraft:lantern",minX,minZ,maxX,maxZ);
        }
    }

    /** Armazéns baixos de madeira para representar a circulação de mercadorias do porto. */
    private static void warehouses(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        int[][] sites={{138,66},{-138,68},{138,-68}};
        for(int i=0;i<sites.length;i++) {
            int x=cx+sites[i][0],z=cz+sites[i][1];
            Column col=t.sample(x,z); if(col.sea||col.hasWater()||col.beach) continue;
            int w=17+(i%2)*4,d=13,base=col.surface+1,x0=x-w/2,x1=x0+w-1,z0=z-d/2,z1=z0+d-1;
            String wall=i==0?"minecraft:oak_planks":"minecraft:spruce_planks";
            for(int px=Math.max(minX,x0);px<=Math.min(maxX,x1);px++)
                for(int pz=Math.max(minZ,z0);pz<=Math.min(maxZ,z1);pz++) {
                    put(out,px,base,pz,"minecraft:stone_bricks",minX,minZ,maxX,maxZ);
                    boolean edge=px==x0||px==x1||pz==z0||pz==z1;
                    if(edge) for(int y=1;y<=5;y++) {
                        boolean loadingDoor=pz==z1&&Math.abs(px-x)<=3&&y<=4;
                        if(!loadingDoor) put(out,px,base+y,pz,wall,minX,minZ,maxX,maxZ);
                    }
                    int e=Math.min(Math.min(px-x0,x1-px),Math.min(pz-z0,z1-pz));
                    if(e==0) put(out,px,base+6,pz,"minecraft:spruce_stairs",minX,minZ,maxX,maxZ);
                    else if(e<=2) put(out,px,base+7,pz,"minecraft:spruce_planks",minX,minZ,maxX,maxZ);
                    else put(out,px,base+7,pz,"minecraft:oak_slab",minX,minZ,maxX,maxZ);
                }
            for(int dx:new int[]{-w/2-2,w/2+2}) for(int dz:new int[]{-4,0,4})
                put(out,x+dx,base+1,z+dz,"minecraft:barrel",minX,minZ,maxX,maxZ);
            put(out,x,base+1,z+d/2+2,"minecraft:hay_block",minX,minZ,maxX,maxZ);
            put(out,x+2,base+1,z+d/2+2,"minecraft:chest",minX,minZ,maxX,maxZ);
        }
    }

    /** Pórticos floridos sobre algumas ruas: a identidade de Okse não fica restrita aos jardins privados. */
    private static void flowerArches(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        int[][] gates={{-70,-62},{70,-62},{-70,62},{70,62},{0,-118},{0,118}};
        for(int[] g:gates) {
            int x=cx+g[0],z=cz+g[1]; Column col=t.sample(x,z);
            if(col.sea||col.hasWater()||col.beach) continue;
            int y=col.surface+1;
            for(int dx:new int[]{-4,4}) {
                for(int dy=0;dy<4;dy++) put(out,x+dx,y+dy,z,"minecraft:oak_fence",minX,minZ,maxX,maxZ);
                put(out,x+dx,y+4,z,"minecraft:flowering_azalea_leaves",minX,minZ,maxX,maxZ);
                put(out,x+dx,y+3,z,"minecraft:flower_pot",minX,minZ,maxX,maxZ);
            }
            for(int dx=-4;dx<=4;dx++) {
                put(out,x+dx,y+4,z,"minecraft:flowering_azalea_leaves",minX,minZ,maxX,maxZ);
                if(Math.abs(dx)%2==0) put(out,x+dx,y+3,z,"minecraft:pink_petals",minX,minZ,maxX,maxZ);
            }
        }
    }

    /** Carroças paradas no pátio de carga; modelos estáticos, não entidades móveis. */
    private static void cartYard(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        Column col=t.sample(cx+80,cz+8);
        if(col.sea||col.hasWater()||col.beach) return;
        int[][] carts={{80,8},{94,20},{-84,13}};
        for(int[] p:carts) {
            int x=cx+p[0],z=cz+p[1]; Column c=t.sample(x,z);
            if(c.sea||c.hasWater()||c.beach) continue;
            int y=c.surface+1;
            for(int dx=-2;dx<=2;dx++) put(out,x+dx,y+1,z,"minecraft:oak_slab",minX,minZ,maxX,maxZ);
            for(int dx:new int[]{-2,2}) {
                put(out,x+dx,y,z,"minecraft:dark_oak_fence",minX,minZ,maxX,maxZ);
                put(out,x+dx,y+2,z,"minecraft:oak_fence",minX,minZ,maxX,maxZ);
            }
            put(out,x-1,y+2,z,"minecraft:hay_block",minX,minZ,maxX,maxZ);
            put(out,x,y+2,z,"minecraft:barrel",minX,minZ,maxX,maxZ);
            put(out,x+1,y+2,z,"minecraft:hay_block",minX,minZ,maxX,maxZ);
        }
    }

    private static void palm(int x, int z, int base, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        for (int y = 0; y < 7; y++) put(out, x, base + y, z, "minecraft:stripped_jungle_log", minX, minZ, maxX, maxZ);
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
            if (Math.abs(dx) + Math.abs(dz) > 3) continue;
            put(out, x + dx, base + 6, z + dz, "minecraft:jungle_leaves", minX, minZ, maxX, maxZ);
        }
        for (int[] d : new int[][]{{3,0},{-3,0},{0,3},{0,-3},{2,2},{-2,2},{2,-2},{-2,-2}})
            put(out, x + d[0], base + 5, z + d[1], "minecraft:jungle_leaves", minX, minZ, maxX, maxZ);
    }

    private static int mix(int x, int z) {
        int h = x * 0x45d9f3b + z * 0x119de1f3;
        h = (h ^ (h >>> 16)) * 0x45d9f3b;
        return h ^ (h >>> 16);
    }

    private static void put(Trees.Sink out, int x, int y, int z, String id, int minX, int minZ, int maxX, int maxZ) {
        if (x >= minX && x <= maxX && z >= minZ && z <= maxZ && y < VerdenTerrain.MAX_Y)
            out.set(x, y, z, id);
    }
}
