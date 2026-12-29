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

    /** Só os prédios nomeados: ruas, casas, muralhas e castelo vêm de {@link CityStructures} e {@link CastleStructures}. */
    public static void landmarks(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Location city = t.byId.get("nagdaar");
        if (city == null || maxX < city.x - 320 || minX > city.x + 320
                || maxZ < city.z - 280 || minZ > city.z + 280) return;
        poorTavern(t, city.x - 20, city.z + 112, minX, minZ, maxX, maxZ, out);
    }

    public static void render(VerdenTerrain t,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        Location loc=t.byId.get("nagdaar");
        if(loc==null||maxX<loc.x-HALF_X-8||minX>loc.x+HALF_X+8||maxZ<loc.z-HALF_Z-8||minZ>loc.z+HALF_Z+8) return;
        // A malha de ruas vem primeiro: nenhum piso pode ser gravado por cima
        // das casas, tavernas ou pátios que ocupam os lotes.
        streets(t,loc.x,loc.z,minX,minZ,maxX,maxZ,out);
        lowerCity(t,loc.x-95,loc.z+20,minX,minZ,maxX,maxZ,out);
        // Outros bairros populares ocupam os quadrantes vazios da muralha,
        // mantendo vielas próprias em vez de uma única fileira de casas.
        poorQuarter(t,loc.x-160,loc.z-120,17,minX,minZ,maxX,maxZ,out);
        poorQuarter(t,loc.x+155,loc.z+115,31,minX,minZ,maxX,maxZ,out);
        poorQuarter(t,loc.x+170,loc.z-165,53,minX,minZ,maxX,maxZ,out);
        poorTavern(t,loc.x-20,loc.z+112,minX,minZ,maxX,maxZ,out);
        alleyLink(t,loc.x-113,loc.z-120,loc.x-26,loc.z-60,minX,minZ,maxX,maxZ,out);
        alleyLink(t,loc.x+109,loc.z+115,loc.x-26,loc.z+75,minX,minZ,maxX,maxZ,out);
        alleyLink(t,loc.x+124,loc.z-165,loc.x-26,loc.z-75,minX,minZ,maxX,maxZ,out);
        alleyLink(t,loc.x-20,loc.z+120,loc.x-26,loc.z+75,minX,minZ,maxX,maxZ,out);
        wealthyDistrict(t,loc.x+160,loc.z-30,minX,minZ,maxX,maxZ,out);
        citadel(t,loc.x+45,loc.z-28,minX,minZ,maxX,maxZ,out);
        outerWall(t,loc.x,loc.z,minX,minZ,maxX,maxZ,out);
    }

    private static void lowerCity(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        // Bairro baixo mais amplo: casas próximas, mas com vielas legíveis entre os lotes.
        for(int gx=-4;gx<=4;gx++) for(int gz=-3;gz<=3;gz++) {
            int h=mix(gx,gz);
            if(Math.floorMod(h,11)==0) continue;
            int x=cx+gx*17+Math.floorMod(h>>>4,5)-2;
            int z=cz+gz*17+Math.floorMod(h>>>9,5)-2;
            int w=8+Math.floorMod(h>>>13,2),d=8+Math.floorMod(h>>>18,2);
            poorHouse(t,x,z,w,d,h,minX,minZ,maxX,maxZ,out);
        }
    }

    /** Quarteirão popular de 5x5 lotes, com becos de três blocos entre fachadas. */
    /** Quarteirão popular de 5x5 lotes, com becos de três blocos entre fachadas. */
    private static void poorQuarter(VerdenTerrain t,int cx,int cz,int seed,int minX,int minZ,
                                    int maxX,int maxZ,Trees.Sink out) {
        // Primeiro abre os becos. As fachadas são colocadas depois e nunca
        // recebem piso de rua por cima, mesmo quando um lote é irregular.
        for(int gx=-2;gx<2;gx++) {
            int baseX=cx+gx*17+8;
            for(int z=cz-44;z<=cz+44;z++) {
                int x=baseX+Math.floorMod(mix(Math.floorDiv(z,11),gx+seed),3)-1;
                for(int lane=-1;lane<=1;lane++) laneTile(t,x+lane,z,minX,minZ,maxX,maxZ,out);
            }
        }
        for(int gz=-2;gz<2;gz++) {
            int baseZ=cz+gz*17+8;
            for(int x=cx-44;x<=cx+44;x++) {
                int z=baseZ+Math.floorMod(mix(Math.floorDiv(x,13),gz+seed),3)-1;
                for(int lane=-1;lane<=1;lane++) laneTile(t,x,z+lane,minX,minZ,maxX,maxZ,out);
            }
        }
        // Lotes escalonados em pequenos deslocamentos; vielas continuam estreitas.
        for(int gx=-2;gx<=2;gx++) for(int gz=-2;gz<=2;gz++) {
            int h=mix(gx+seed,gz-seed);
            if(Math.floorMod(h,8)==0) continue;
            int rowShift=Math.floorMod(gz,2)==0?-2:2;
            int x=cx+gx*17+rowShift+Math.floorMod(h>>>4,5)-2;
            int z=cz+gz*17+Math.floorMod(h>>>9,5)-2;
            int w=8+Math.floorMod(h>>>13,2),d=8+Math.floorMod(h>>>18,2);
            poorHouse(t,x,z,w,d,h,minX,minZ,maxX,maxZ,out);
        }
        for(int gx=-2;gx<2;gx++) for(int gz=-2;gz<2;gz++)
            if(Math.floorMod(gx+gz+seed,3)==0)
                alleyLamp(t,cx+gx*17+8,cz+gz*17+8,minX,minZ,maxX,maxZ,out);
    }

    /** Liga cada bairro às vias centrais sem atravessar os lotes residenciais. */
    private static void alleyLink(VerdenTerrain t,int x1,int z1,int x2,int z2,
                                  int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        int steps=Math.max(Math.abs(x2-x1),Math.abs(z2-z1));
        for(int i=0;i<=steps;i++) {
            int x=x1+(x2-x1)*i/Math.max(1,steps);
            int z=z1+(z2-z1)*i/Math.max(1,steps);
            for(int lane=-1;lane<=1;lane++) laneTile(t,x+lane,z,minX,minZ,maxX,maxZ,out);
        }
    }

    private static void alleyLamp(VerdenTerrain t,int x,int z,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        Column c=t.sample(x,z);
        if(c.sea||c.hasWater()||c.river||c.lake) return;
        for(int y=1;y<=3;y++) put(out,x,c.surface+y,z,"minecraft:cobblestone_wall",minX,minZ,maxX,maxZ);
        put(out,x,c.surface+4,z,"minecraft:lantern",minX,minZ,maxX,maxZ);
    }

    /** Taverna popular com salão aquecido, balcão, cozinha e móveis dos mods. */
    private static void poorTavern(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        Column c=t.sample(cx,cz);
        if(c.sea||c.hasWater()) return;
        int base=c.surface+1,w=15,d=13,x0=cx-w/2,x1=x0+w-1,z0=cz-d/2,z1=z0+d-1;
        for(int x=Math.max(minX,x0);x<=Math.min(maxX,x1);x++)
            for(int z=Math.max(minZ,z0);z<=Math.min(maxZ,z1);z++) {
                put(out,x,base,z,"minecraft:dark_oak_planks",minX,minZ,maxX,maxZ);
                boolean edge=x==x0||x==x1||z==z0||z==z1;
                if(edge) for(int y=1;y<=5;y++) {
                    boolean door=z==z1&&x==cx&&y<=2;
                    boolean window=y>=2&&y<=3&&((z==z0||z==z1)&&Math.abs(x-cx)==3
                            ||(x==x0||x==x1)&&Math.abs(z-cz)==3);
                    if(!door) put(out,x,base+y,z,window?"minecraft:gray_stained_glass_pane":"minecraft:cobblestone",
                            minX,minZ,maxX,maxZ);
                }
            }
        for(int x=x0+1;x<x1;x++) for(int z=z0+1;z<z1;z++)
            for(int y=base+1;y<=base+5;y++) put(out,x,y,z,"minecraft:air",minX,minZ,maxX,maxZ);
        put(out,cx,base+1,z1,"minecraft:spruce_door[facing=south,half=lower,hinge=left,open=false,powered=false]",minX,minZ,maxX,maxZ);
        put(out,cx,base+2,z1,"minecraft:spruce_door[facing=south,half=upper,hinge=left,open=false,powered=false]",minX,minZ,maxX,maxZ);
        int roofX0=x0-1,roofX1=x1+1,roofZ0=z0-1,roofZ1=z1+1,half=(roofX1-roofX0)/2;
        for(int dx=-half;dx<=half;dx++) {
            int x=cx+dx,rise=(half-Math.abs(dx)+1)/2,roofY=base+6+rise;
            String stair=dx<0?"minecraft:deepslate_tile_stairs[facing=west]"
                    :dx>0?"minecraft:deepslate_tile_stairs[facing=east]":"minecraft:deepslate_tiles";
            for(int z=roofZ0;z<=roofZ1;z++) put(out,x,roofY,z,stair,minX,minZ,maxX,maxZ);
            int gable=(half-Math.abs(dx)+1)/2;
            for(int dy=0;dy<gable;dy++) {
                put(out,x,base+6+dy,roofZ0,"minecraft:deepslate_bricks",minX,minZ,maxX,maxZ);
                put(out,x,base+6+dy,roofZ1,"minecraft:deepslate_bricks",minX,minZ,maxX,maxZ);
            }
        }
        for(int z=roofZ0;z<=roofZ1;z++) put(out,cx,base+6+(half+1)/2,z,"minecraft:deepslate_tiles",minX,minZ,maxX,maxZ);
        // Salão e mesas.
        put(out,cx,base+1,cz+2,"verden_world:tavern_table",minX,minZ,maxX,maxZ);
        put(out,cx-2,base+1,cz+2,"another_furniture:oak_chair",minX,minZ,maxX,maxZ);
        put(out,cx+2,base+1,cz+2,"handcrafted:oak_chair",minX,minZ,maxX,maxZ);
        put(out,cx,base+1,cz-2,"verden_world:tavern_table",minX,minZ,maxX,maxZ);
        put(out,cx-2,base+1,cz-2,"verden_world:tavern_stool",minX,minZ,maxX,maxZ);
        put(out,cx+2,base+1,cz-2,"verden_world:tavern_stool",minX,minZ,maxX,maxZ);
        // Cozinha, balcão e armazenamento.
        put(out,cx-5,base+1,cz-4,"minecraft:smoker",minX,minZ,maxX,maxZ);
        put(out,cx-3,base+1,cz-5,"verden_world:lareira_pedra[facing=south]",minX,minZ,maxX,maxZ);
        put(out,cx+5,base+2,cz-4,"verden_world:canecas",minX,minZ,maxX,maxZ);
        put(out,cx+5,base+1,cz-4,"minecraft:barrel",minX,minZ,maxX,maxZ);
        put(out,cx+5,base+1,cz-2,"minecraft:chest",minX,minZ,maxX,maxZ);
        put(out,cx+5,base+1,cz+3,"handcrafted:oak_shelf",minX,minZ,maxX,maxZ);
        put(out,cx-5,base+1,cz+3,"another_furniture:oak_drawer",minX,minZ,maxX,maxZ);
        for(int y=base+4;y<=base+9;y++) put(out,x0+1,y,z0+1,"minecraft:cobblestone_wall",minX,minZ,maxX,maxZ);
        put(out,x0+1,base+10,z0+1,"minecraft:campfire[lit=true]",minX,minZ,maxX,maxZ);
        put(out,cx,base+4,cz,"minecraft:lantern[hanging=true]",minX,minZ,maxX,maxZ);
        alleyLamp(t,cx+11,cz+10,minX,minZ,maxX,maxZ,out);
    }

    private static void poorHouse(VerdenTerrain t,int cx,int cz,int w,int d,int h,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        Column c=t.sample(cx,cz); if(c.sea||c.hasWater()) return;
        int base=c.surface+1,x0=cx-w/2,x1=x0+w-1,z0=cz-d/2,z1=z0+d-1;
        prepareHouseGround(t,x0,z0,x1,z1,base,7,minX,minZ,maxX,maxZ,out);
        prepareHouseGround(t,x0,z0,x1,z1,base,5,minX,minZ,maxX,maxZ,out);
        String[] walls={"minecraft:stone_bricks","minecraft:cobblestone","minecraft:deepslate_bricks","minecraft:mud_bricks"};
        String wall=walls[Math.floorMod(h, walls.length)];
        String windowBlock=Math.floorMod(h>>>3,3)==0?"minecraft:iron_bars"
                :Math.floorMod(h>>>3,3)==1?"minecraft:gray_stained_glass_pane":"minecraft:glass_pane";
        String[] doors={"minecraft:spruce_door","minecraft:dark_oak_door","minecraft:oak_door","minecraft:birch_door"};
        String door=doors[Math.floorMod(h>>>6,doors.length)];
        for(int x=Math.max(minX,x0);x<=Math.min(maxX,x1);x++) for(int z=Math.max(minZ,z0);z<=Math.min(maxZ,z1);z++) {
            put(out,x,base,z,"minecraft:stone",minX,minZ,maxX,maxZ);
            boolean edge=x==x0||x==x1||z==z0||z==z1;
            if(edge) for(int y=1;y<=4;y++) {
                boolean doorway=z==z1&&x==cx&&y<=2;
                boolean window=y==3&&((z==z0||z==z1)&&Math.abs(x-cx)<=1);
                if(!doorway) put(out,x,base+y,z,window?windowBlock:wall,minX,minZ,maxX,maxZ);
            }
        }
        // Cobertura inclinada de ardósia: substitui o antigo teto plano que deixava
        // a cidade baixa com silhuetas de caixas.
        gabledRoof(cx,cz,w,d,base+5,h,minX,minZ,maxX,maxZ,out);
        // Porta de uma folha e pequeno alpendre; cada fachada recebe uma madeira distinta.
        put(out,cx,base+1,z1,door+"[facing=south,half=lower,hinge=left,open=false,powered=false]",minX,minZ,maxX,maxZ);
        put(out,cx,base+2,z1,door+"[facing=south,half=upper,hinge=left,open=false,powered=false]",minX,minZ,maxX,maxZ);
        for(int dx:new int[]{-1,1}) put(out,cx+dx,base+1,z1+1,"minecraft:stone_brick_slab[type=bottom]",minX,minZ,maxX,maxZ);
        // Chaminé curta e irregular, com fumaça visual de uma lareira doméstica.
        int chimneyX=(h&1)==0?x0+1:x1-1, chimneyZ=(h&2)==0?z0+1:z1-1;
        for(int y=base+4;y<=base+7;y++)
            put(out,chimneyX,y,chimneyZ,"minecraft:cobblestone_wall",minX,minZ,maxX,maxZ);
        put(out,chimneyX,base+8,chimneyZ,"minecraft:campfire[lit=true]",minX,minZ,maxX,maxZ);
        // O layout compacto de SettlementInteriorStructures posiciona cama,
        // assentos, armazenamento e móveis de decoração sem sobreposição.
        // Musgo e fuligem ficam sobre a cobertura, em manchas descontínuas,
        // sem transformar todos os telhados numa camada uniforme.
        for(int dx=-w/2+2;dx<=w/2-2;dx++) {
            for(int dz=-d/2+2;dz<=d/2-2;dz++) {
                int patch=mix(h+dx*13,dz*17-h);
                if(Math.floorMod(patch,19)==0) {
                    int roofY=base+6+(w/2+2-Math.abs(dx))/2;
                    String stain=Math.floorMod(patch>>>5,3)==0
                            ?"minecraft:moss_carpet":"minecraft:gray_carpet";
                    put(out,cx+dx,roofY,cz+dz,stain,minX,minZ,maxX,maxZ);
                    if(Math.floorMod(patch>>>9,3)==0)
                        put(out,cx+dx+1,roofY,cz+dz,stain,minX,minZ,maxX,maxZ);
                }
            }
        }
    
        SettlementInteriorStructures.furnishHome(t,cx,cz,w,d,h,minX,minZ,maxX,maxZ,out);
    }

    /** Fundação e limpeza do lote: o piso fica nivelado e não herda grama do terreno. */
    private static void prepareHouseGround(VerdenTerrain t,int x0,int z0,int x1,int z1,int floor,int wallHeight,
                                            int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        for(int x=Math.max(minX,x0);x<=Math.min(maxX,x1);x++) for(int z=Math.max(minZ,z0);z<=Math.min(maxZ,z1);z++) {
            Column c=t.sample(x,z); if(c.sea||c.hasWater()) continue;
            for(int y=c.surface+1;y<floor;y++) put(out,x,y,z,"minecraft:stone",minX,minZ,maxX,maxZ);
            if(c.surface>=floor) for(int y=floor;y<=c.surface;y++) put(out,x,y,z,"minecraft:air",minX,minZ,maxX,maxZ);
            if(x>x0&&x<x1&&z>z0&&z<z1)
                for(int y=floor+1;y<floor+wallHeight;y++) put(out,x,y,z,"minecraft:air",minX,minZ,maxX,maxZ);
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
                Column c=t.sample(roadX,z); if(!c.sea&&!c.hasWater()) put(out,roadX,c.surface,z,"minecraft:stone_bricks",minX,minZ,maxX,maxZ);
            }
        }
        for(int roadZ : new int[]{cz}) {
            for(int x=Math.max(minX,cx-40);x<=Math.min(maxX,cx+40);x++) {
                Column c=t.sample(x,roadZ); if(!c.sea&&!c.hasWater()) put(out,x,c.surface,roadZ,"minecraft:stone_bricks",minX,minZ,maxX,maxZ);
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
        }
        gabledRoof(cx,cz,w,d,base+7,h,minX,minZ,maxX,maxZ,out);
        for(int dx:new int[]{-w/2+3,w/2-3}) for(int dz:new int[]{-d/2+3,d/2-3}) {
            put(out,cx+dx,base+1,cz+dz,"minecraft:lantern",minX,minZ,maxX,maxZ);
        }
        // Limpa a vegetação do lote e equipa a mansão com mobiliário de leitura,
        // armazenamento, refeição e descanso dos mods instalados.
        SettlementInteriorStructures.clearHomeInterior(t,cx,cz,w,d,6,minX,minZ,maxX,maxZ,out);
        SettlementInteriorStructures.furnishHome(t,cx,cz,w,d,h+2,minX,minZ,maxX,maxZ,out);
    }

    /** Telhado de duas águas com beirais e frontões fechados. */
    private static void gabledRoof(int cx,int cz,int w,int d,int roofY,int variant,
                                   int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        int x0=cx-w/2-1, x1=cx+w/2+1;
        int z0=cz-d/2-1, z1=cz+d/2+1;
        int half=(x1-x0)/2, palette=Math.floorMod(variant>>>10,4);
        String[] stairs={"minecraft:deepslate_tile_stairs","minecraft:stone_brick_stairs",
                "minecraft:spruce_stairs","minecraft:dark_oak_stairs"};
        String[] tops={"minecraft:deepslate_tiles","minecraft:stone_bricks",
                "minecraft:spruce_planks","minecraft:dark_oak_planks"};
        String[] gables={"minecraft:deepslate_bricks","minecraft:stone_bricks",
                "minecraft:spruce_planks","minecraft:dark_oak_planks"};
        for(int dx=-half;dx<=half;dx++) {
            int x=cx+dx, rise=(half-Math.abs(dx)+1)/2, y=roofY+rise;
            String stair=dx<0?stairs[palette]+"[facing=west]"
                    :dx>0?stairs[palette]+"[facing=east]":tops[palette];
            for(int z=z0;z<=z1;z++) put(out,x,y,z,stair,minX,minZ,maxX,maxZ);
            int gableHeight=Math.max(0,half-Math.abs(dx))/2;
            for(int dy=0;dy<gableHeight;dy++) {
                put(out,x,roofY+dy,z0,gables[palette],minX,minZ,maxX,maxZ);
                put(out,x,roofY+dy,z1,gables[palette],minX,minZ,maxX,maxZ);
            }
        }
        for(int z=z0;z<=z1;z++) put(out,cx,roofY+(half+1)/2,z,tops[palette],minX,minZ,maxX,maxZ);
    }

    private static void streets(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        // Vielas passam entre os lotes, nunca pelo centro das casas. Pequenas
        // mudanças de eixo e largura variável quebram o padrão de fileiras.
        for(int k=-4;k<=3;k++) {
            int baseX=cx-103+8+k*17;
            for(int z=Math.max(minZ,cz-75);z<=Math.min(maxZ,cz+85);z++) {
                int segment=Math.floorDiv(z,12);
                int x=baseX+Math.floorMod(mix(segment,k+71),5)-2;
                for(int lane=-1;lane<=1;lane++) laneTile(t,x+lane,z,minX,minZ,maxX,maxZ,out);
            }
        }
        for(int k=-3;k<=2;k++) {
            int baseZ=cz-51+8+k*17;
            for(int x=Math.max(minX,cx-110);x<=Math.min(maxX,cx+110);x++) {
                int segment=Math.floorDiv(x,14);
                int z=baseZ+Math.floorMod(mix(segment,k+113),5)-2;
                for(int lane=-1;lane<=1;lane++) laneTile(t,x,z+lane,minX,minZ,maxX,maxZ,out);
            }
        }
    }

    private static void laneTile(VerdenTerrain t,int x,int z,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        Column c=t.sample(x,z); if(c.sea||c.hasWater()) return;
        int h=mix(x,z);
        String paving=Math.floorMod(h,11)==0?"minecraft:mossy_cobblestone"
                :Math.floorMod(h,17)==0?"minecraft:gravel":"minecraft:cobblestone";
        put(out,x,c.surface,z,paving,minX,minZ,maxX,maxZ);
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
                put(out,x,col.surface,z,paving,minX,minZ,maxX,maxZ);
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
                if(dz==2) for(int y=1;y<=12;y++)
                    put(out,cx+dx,base+y,cz+dz,y<=9?"verden_world:portao_nagdaar[open=false]":"minecraft:stone_bricks",minX,minZ,maxX,maxZ);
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


    /**
     * Fortaleza central de Nagdaar: adaptação visual de gameplay à linguagem medieval
     * já usada pela muralha. Pátio, torreões, salão principal e cômodos interiores.
     */
    private static void citadel(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        Column c=t.sample(cx,cz); if(c.sea||c.hasWater()) return;
        int base=c.surface+1;
        // Pátio pavimentado, com juntas e uma praça central aberta.
        for(int dx=-43;dx<=43;dx++) for(int dz=-37;dz<=37;dz++) {
            String floor=Math.floorMod(dx*3+dz*5,13)==0?"minecraft:polished_andesite":"minecraft:stone_bricks";
            put(out,cx+dx,base,cz+dz,floor,minX,minZ,maxX,maxZ);
        }
        // Muralha interna da fortaleza, com passagens e ameias espaçadas.
        for(int dx=-43;dx<=43;dx++) for(int dz=-37;dz<=37;dz++) {
            if(Math.abs(dx)!=43&&Math.abs(dz)!=37) continue;
            boolean gate=dz==37&&Math.abs(dx)<=4;
            if(gate) continue;
            for(int y=1;y<=10;y++) {
                String block=(y==1||y==10)?"minecraft:chiseled_stone_bricks":"minecraft:stone_bricks";
                put(out,cx+dx,base+y,cz+dz,block,minX,minZ,maxX,maxZ);
            }
            if((dx+dz)%3!=0) put(out,cx+dx,base+11,cz+dz,"minecraft:stone_brick_wall",minX,minZ,maxX,maxZ);
        }
        // Quatro torreões ocos, com janelas, parapeito e cobertura escalonada.
        for(int sx:new int[]{-34,34}) for(int sz:new int[]{-28,28}) {
            for(int dx=-6;dx<=6;dx++) for(int dz=-6;dz<=6;dz++) {
                int edge=Math.max(Math.abs(dx),Math.abs(dz));
                if(edge<5) continue;
                for(int y=1;y<=22;y++) {
                    boolean slit=edge==6&&y>=8&&y<=14&&((dx==0)||(dz==0));
                    if(!slit) put(out,cx+sx+dx,base+y,cz+sz+dz,
                            y==22?"minecraft:chiseled_stone_bricks":"minecraft:stone_bricks",minX,minZ,maxX,maxZ);
                }
                if(edge==6) {
                    put(out,cx+sx+dx,base+23,cz+sz+dz,"minecraft:stone_brick_slab",minX,minZ,maxX,maxZ);
                    if((dx+dz)%2==0) put(out,cx+sx+dx,base+24,cz+sz+dz,"minecraft:stone_brick_wall",minX,minZ,maxX,maxZ);
                }
            }
            put(out,cx+sx,base+20,cz+sz,"minecraft:lantern",minX,minZ,maxX,maxZ);
        }
        // Torre de menagem: volume alto, contrafortes, janelas e coroamento.
        for(int dx=-16;dx<=16;dx++) for(int dz=-14;dz<=14;dz++) {
            boolean edge=Math.abs(dx)==16||Math.abs(dz)==14;
            if(edge) for(int y=1;y<=27;y++) {
                boolean window=y>=10&&y<=16&&((Math.abs(dx)==16&&dz==0)||(Math.abs(dz)==14&&dx==0));
                if(!window) put(out,cx+dx,base+y,cz+dz,
                        y==27?"minecraft:chiseled_stone_bricks":"minecraft:stone_bricks",minX,minZ,maxX,maxZ);
            }
            if((Math.abs(dx)==16||Math.abs(dz)==14)&&Math.max(Math.abs(dx),Math.abs(dz))>12)
                put(out,cx+dx,base+28,cz+dz,"minecraft:stone_brick_slab",minX,minZ,maxX,maxZ);
        }
        for(int dx=-18;dx<=18;dx+=6) for(int dz=-16;dz<=16;dz+=8)
            put(out,cx+dx,base+1,cz+dz,"minecraft:stone_brick_stairs[facing=north]",minX,minZ,maxX,maxZ);
        // Cobertura da torre de menagem: telhado alto em camadas, visível acima da muralha.
        for(int layer=0;layer<=6;layer++) {
            int rx=16-layer*2, rz=14-layer*2, roofY=base+28+layer;
            for(int dx=-rx;dx<=rx;dx++) for(int dz=-rz;dz<=rz;dz++) {
                if(Math.abs(dx)!=rx && Math.abs(dz)!=rz) continue;
                String stair=Math.abs(dx)==rx
                        ? (dx<0?"minecraft:deepslate_tile_stairs[facing=west]":"minecraft:deepslate_tile_stairs[facing=east]")
                        : (dz<0?"minecraft:deepslate_tile_stairs[facing=north]":"minecraft:deepslate_tile_stairs[facing=south]");
                put(out,cx+dx,roofY,cz+dz,stair,minX,minZ,maxX,maxZ);
            }
        }
        put(out,cx,base+35,cz,"minecraft:deepslate_tiles",minX,minZ,maxX,maxZ);
        // Salão térreo: piso de madeira, corredor central e divisórias internas.
        for(int dx=-14;dx<=14;dx++) for(int dz=-12;dz<=12;dz++) {
            String floor=Math.abs(dx)<=2?"minecraft:dark_oak_planks":"minecraft:spruce_planks";
            put(out,cx+dx,base+1,cz+dz,floor,minX,minZ,maxX,maxZ);
        }
        for(int dx=-13;dx<=13;dx++) {
            put(out,cx+dx,base+2,cz-10,"minecraft:stone_bricks",minX,minZ,maxX,maxZ);
            put(out,cx+dx,base+2,cz+10,"minecraft:stone_bricks",minX,minZ,maxX,maxZ);
        }
        for(int dz=-9;dz<=9;dz+=18) for(int dx=-13;dx<=13;dx+=26)
            put(out,cx+dx,base+2,cz+dz,"minecraft:lantern",minX,minZ,maxX,maxZ);
        // Estrado e assento na extremidade norte do salão.
        for(int dx=-4;dx<=4;dx++) for(int dz=-3;dz<=1;dz++)
            put(out,cx+dx,base+2,cz-8+dz,"minecraft:polished_deepslate",minX,minZ,maxX,maxZ);
        put(out,cx,base+3,cz-9,"minecraft:dark_oak_stairs[facing=south]",minX,minZ,maxX,maxZ);
        put(out,cx,base+4,cz-11,"minecraft:dark_oak_stairs[facing=south]",minX,minZ,maxX,maxZ);
        // Ala de conselho, biblioteca e arsenal; interiores com funções reconhecíveis.
        for(int dz=-5;dz<=5;dz++) {
            put(out,cx-7,base+2,cz+dz,"minecraft:bookshelf",minX,minZ,maxX,maxZ);
            put(out,cx+7,base+2,cz+dz,"minecraft:barrel",minX,minZ,maxX,maxZ);
        }
        put(out,cx-10,base+2,cz+5,"minecraft:lectern",minX,minZ,maxX,maxZ);
        put(out,cx+10,base+2,cz+5,"minecraft:anvil",minX,minZ,maxX,maxZ);
        put(out,cx-10,base+2,cz-5,"minecraft:chest",minX,minZ,maxX,maxZ);
        put(out,cx+10,base+2,cz-5,"minecraft:crafting_table",minX,minZ,maxX,maxZ);
        // Fonte baixa no pátio e luminárias junto à entrada.
        for(int dx=-3;dx<=3;dx++) for(int dz=-3;dz<=3;dz++)
            if(Math.max(Math.abs(dx),Math.abs(dz))==3)
                put(out,cx+dx,base+1,cz+18+dz,"minecraft:stone_bricks",minX,minZ,maxX,maxZ);
        put(out,cx,base+1,cz+18,"minecraft:water",minX,minZ,maxX,maxZ);
        for(int x:new int[]{-7,7}) {
            put(out,cx+x,base+1,cz+37,"minecraft:stone_brick_wall",minX,minZ,maxX,maxZ);
            put(out,cx+x,base+2,cz+37,"minecraft:lantern",minX,minZ,maxX,maxZ);
        }
        // Alojamento, sala de conselho e mesa de refeições do corpo da fortaleza.
        put(out,cx-10,base+2,cz+5,"minecraft:black_bed[facing=east,part=foot,occupied=false]",minX,minZ,maxX,maxZ);
        put(out,cx-9,base+2,cz+5,"minecraft:black_bed[facing=east,part=head,occupied=false]",minX,minZ,maxX,maxZ);
        put(out,cx+10,base+2,cz+5,"minecraft:gray_bed[facing=west,part=foot,occupied=false]",minX,minZ,maxX,maxZ);
        put(out,cx+9,base+2,cz+5,"minecraft:gray_bed[facing=west,part=head,occupied=false]",minX,minZ,maxX,maxZ);
        put(out,cx-9,base+2,cz-4,"minecraft:enchanting_table",minX,minZ,maxX,maxZ);
        put(out,cx-8,base+2,cz-4,"minecraft:bookshelf",minX,minZ,maxX,maxZ);
        put(out,cx-7,base+2,cz-4,"minecraft:bookshelf",minX,minZ,maxX,maxZ);
        put(out,cx+9,base+2,cz-4,"minecraft:brewing_stand",minX,minZ,maxX,maxZ);
        put(out,cx+8,base+2,cz-4,"minecraft:barrel",minX,minZ,maxX,maxZ);
        put(out,cx+7,base+2,cz-4,"minecraft:chest",minX,minZ,maxX,maxZ);
        put(out,cx,base+2,cz+2,"verden_world:tavern_table",minX,minZ,maxX,maxZ);
        put(out,cx-2,base+2,cz+2,"another_furniture:oak_chair",minX,minZ,maxX,maxZ);
        put(out,cx+2,base+2,cz+2,"handcrafted:oak_chair",minX,minZ,maxX,maxZ);
        put(out,cx,base+7,cz,"minecraft:lantern[hanging=true]",minX,minZ,maxX,maxZ);
    }

    private static int mix(int x,int z) { int h=x*0x45d9f3b+z*0x119de1f3; h=(h^(h>>>16))*0x45d9f3b; return h^(h>>>16); }
    private static void put(Trees.Sink out,int x,int y,int z,String id,int minX,int minZ,int maxX,int maxZ) {
        if(x>=minX&&x<=maxX&&z>=minZ&&z<=maxZ&&y<VerdenTerrain.MAX_Y) out.set(x,y,z,id);
    }
}
