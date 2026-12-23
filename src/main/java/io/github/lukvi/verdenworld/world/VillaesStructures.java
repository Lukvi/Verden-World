package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

/**
 * Villaes: pequeno povoado costeiro com cabanas de madeira, praia,
 * porto de embarcações e uma taverna muito precária.
 * O posicionamento dos lotes e o traçado do cais são adaptações de gameplay.
 */
public final class VillaesStructures {
    private VillaesStructures() { }
    private static final int HALF=145;

    public static void render(VerdenTerrain t,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        Location loc=t.byId.get("villaes");
        if(loc==null||maxX<loc.x-HALF-12||minX>loc.x+HALF+12||maxZ<loc.z-HALF-12||minZ>loc.z+HALF+12)return;
        cabins(t,loc.x,loc.z,minX,minZ,maxX,maxZ,out);
        beachPath(t,loc.x,loc.z,minX,minZ,maxX,maxZ,out);
        pier(t,loc.x,loc.z,minX,minZ,maxX,maxZ,out);
        tavern(t,loc.x,loc.z,minX,minZ,maxX,maxZ,out);
    }
    private static void cabins(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        for(int gx=-2;gx<=2;gx++) for(int gz=-1;gz<=1;gz++) {
            int x=cx+gx*31+Math.floorMod(gx*13+gz*7,9)-4;
            int z=cz+gz*30+Math.floorMod(gz*19-gx*5,9)-4;
            Column c=t.sample(x,z); if(c.sea||c.hasWater()||c.beach)continue;
            int base=c.surface+1;
            for(int dx=-5;dx<=5;dx++) for(int dz=-4;dz<=4;dz++) {
                boolean edge=Math.abs(dx)==5||Math.abs(dz)==4;
                put(out,x+dx,base,z+dz,"minecraft:oak_planks",minX,minZ,maxX,maxZ);
                if(edge) for(int dy=1;dy<=4;dy++) {
                    boolean door=dz==4&&Math.abs(dx)<=1&&dy<=2;
                    boolean window=dy==3&&((Math.abs(dx)==5&&Math.abs(dz)==1)||(Math.abs(dz)==4&&Math.abs(dx)==3));
                    if(!door)put(out,x+dx,base+dy,z+dz,window?"minecraft:glass_pane":"minecraft:spruce_planks",minX,minZ,maxX,maxZ);
                }
                int e=Math.min(Math.abs(dx),Math.abs(dz));
                if(e==0)put(out,x+dx,base+5,z+dz,"minecraft:spruce_stairs",minX,minZ,maxX,maxZ);
                else if(e==1)put(out,x+dx,base+6,z+dz,"minecraft:spruce_planks",minX,minZ,maxX,maxZ);
            }
            furnishCabin(x, z, base, gx, gz, minX, minZ, maxX, maxZ, out);
            for(int dx:new int[]{-4,4})put(out,x+dx,base+1,z+6,"minecraft:barrel",minX,minZ,maxX,maxZ);
        }
    }
    /**
     * Interior doméstico funcional. A distribuição do mobiliário é uma adaptação
     * de gameplay; as cabanas de madeira e o caráter modesto do povoado vêm do livro.
     */
    private static void furnishCabin(int x,int z,int base,int gx,int gz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        int variant=Math.floorMod(gx*3+gz,3);
        String[] beds={"minecraft:light_blue_bed","minecraft:yellow_bed","minecraft:brown_bed"};
        String bed=beds[variant];
        put(out,x-3,base+1,z-2,bed+"[facing=south,part=foot,occupied=false]",minX,minZ,maxX,maxZ);
        put(out,x-3,base+1,z-1,bed+"[facing=south,part=head,occupied=false]",minX,minZ,maxX,maxZ);
        put(out,x+3,base+1,z-2,"minecraft:chest[facing=north,type=single,waterlogged=false]",minX,minZ,maxX,maxZ);
        put(out,x,base+4,z,"minecraft:lantern[hanging=true]",minX,minZ,maxX,maxZ);
        if(variant==0) {
            put(out,x+2,base+1,z+2,"minecraft:smoker[facing=north,lit=false]",minX,minZ,maxX,maxZ);
            put(out,x,base+1,z+2,"minecraft:crafting_table",minX,minZ,maxX,maxZ);
            put(out,x+1,base+1,z+2,"minecraft:barrel[facing=up,open=false]",minX,minZ,maxX,maxZ);
        } else if(variant==1) {
            put(out,x+2,base+1,z+2,"minecraft:barrel[facing=up,open=false]",minX,minZ,maxX,maxZ);
            put(out,x+1,base+1,z+2,"minecraft:loom",minX,minZ,maxX,maxZ);
        } else {
            put(out,x+2,base+1,z+2,"minecraft:barrel[facing=up,open=false]",minX,minZ,maxX,maxZ);
            put(out,x,base+1,z+2,"minecraft:crafting_table",minX,minZ,maxX,maxZ);
        }
        String rug=variant==0?"minecraft:light_blue_carpet":variant==1?"minecraft:yellow_carpet":"minecraft:brown_carpet";
        put(out,x-1,base+1,z+1,rug,minX,minZ,maxX,maxZ);
        put(out,x,base+1,z+1,rug,minX,minZ,maxX,maxZ);
    }
    private static void beachPath(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        // Caminhos de areia compactada entre cabanas e costa, sem impor uma orientação marítima fixa.
        for(int r=25;r<=150;r+=5) for(int[] d:new int[][]{{1,0},{-1,0},{0,1},{0,-1}}) {
            int x=cx+d[0]*r,z=cz+d[1]*r; Column c=t.sample(x,z);
            if(c.beach&&!c.sea) for(int i=-2;i<=2;i++) {
                int px=x+(d[0]==0?i:0),pz=z+(d[1]==0?i:0);
                put(out,px,c.surface+1,pz,"minecraft:sandstone",minX,minZ,maxX,maxZ);
            }
        }
    }
    private static void pier(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        int bx=0,bz=0,best=Integer.MAX_VALUE;
        for(int r=20;r<=500;r+=10)for(int[] d:new int[][]{{1,0},{-1,0},{0,1},{0,-1}}) {
            int x=cx+d[0]*r,z=cz+d[1]*r; Column c=t.sample(x,z);
            if((c.sea||c.hasWater())&&r<best){best=r;bx=x;bz=z;}
        }
        if(best==Integer.MAX_VALUE)return;
        int dx=Integer.compare(bx,cx),dz=Integer.compare(bz,cz),len=best+30;
        for(int i=0;i<=len;i++)for(int w=-3;w<=3;w++) {
            int x=cx+dx*i+(dx==0?w:0),z=cz+dz*i+(dz==0?w:0);
            Column c=t.sample(x,z);int y=c.sea?VerdenTerrain.SEA+1:c.surface+1;
            put(out,x,y,z,"minecraft:oak_planks",minX,minZ,maxX,maxZ);
            if(Math.abs(w)==3&&i%8==0)put(out,x,y+1,z,"minecraft:oak_fence",minX,minZ,maxX,maxZ);
            if(i%22==0&&w==0)for(int dy=1;dy<=4;dy++)put(out,x,y+dy,z,"minecraft:oak_log",minX,minZ,maxX,maxZ);
        }
        // Plataforma de embarque e carga no extremo do cais.
        for(int a=-10;a<=10;a++)for(int b=-8;b<=8;b++) {
            int x=bx+(dx==0?b:a),z=bz+(dz==0?b:a);Column c=t.sample(x,z);
            put(out,x,(c.sea?VerdenTerrain.SEA:c.surface)+1,z,"minecraft:oak_planks",minX,minZ,maxX,maxZ);
            if((Math.abs(a)==10||Math.abs(b)==8)&&Math.floorMod(a+b,3)==0)
                put(out,x,(c.sea?VerdenTerrain.SEA:c.surface)+2,z,"minecraft:oak_fence",minX,minZ,maxX,maxZ);
        }
        for(int i=-1;i<=1;i++) {
            int x=bx+(dx==0?i*5:0),z=bz+(dz==0?i*5:0);Column c=t.sample(x,z);
            put(out,x,(c.sea?VerdenTerrain.SEA:c.surface)+2,z,"minecraft:lantern",minX,minZ,maxX,maxZ);
        }
    }
    private static void tavern(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        int x=cx+58,z=cz+52;Column c=t.sample(x,z);if(c.sea||c.hasWater())return;
        int base=c.surface+1;
        for(int dx=-7;dx<=7;dx++)for(int dz=-6;dz<=6;dz++) {
            boolean edge=Math.abs(dx)==7||Math.abs(dz)==6;
            put(out,x+dx,base,z+dz,"minecraft:oak_planks",minX,minZ,maxX,maxZ);
            if(edge)for(int dy=1;dy<=4;dy++) {
                boolean opening=dz==6&&Math.abs(dx)<=1&&dy<=2;
                if(!opening)put(out,x+dx,base+dy,z+dz,"minecraft:spruce_planks",minX,minZ,maxX,maxZ);
            }
        }
        // Telhado inclinado de madeira; algumas peças faltam, como na taverna descrita.
        for(int dx=-7;dx<=7;dx++)for(int dz=-6;dz<=6;dz++) {
            if(dz==-6&&(dx==-5||dx==-1||dx==3||dx==6)) continue;
            int rise=(Math.abs(dx)<=3&&Math.abs(dz)<=3)?1:0;
            String roof=(rise==0)?"minecraft:spruce_stairs":"minecraft:oak_planks";
            put(out,x+dx,base+5+rise,z+dz,roof,minX,minZ,maxX,maxZ);
        }
        put(out,x+2,base+4,z-5,"minecraft:oak_planks",minX,minZ,maxX,maxZ);

        // Mobiliário simples para uma taverna precária: mesa comunitária,
        // bancos, armazenamento e uma pequena área de preparo de comida.
        put(out,x,base+1,z,"minecraft:oak_slab[type=top,waterlogged=false]",minX,minZ,maxX,maxZ);
        put(out,x-1,base+1,z,"minecraft:oak_slab[type=top,waterlogged=false]",minX,minZ,maxX,maxZ);
        put(out,x+1,base+1,z,"minecraft:oak_slab[type=top,waterlogged=false]",minX,minZ,maxX,maxZ);
        put(out,x-2,base+1,z,"minecraft:spruce_stairs[facing=east,half=bottom,shape=straight,waterlogged=false]",minX,minZ,maxX,maxZ);
        put(out,x+2,base+1,z,"minecraft:spruce_stairs[facing=west,half=bottom,shape=straight,waterlogged=false]",minX,minZ,maxX,maxZ);
        put(out,x-4,base+1,z-2,"minecraft:barrel[facing=up,open=false]",minX,minZ,maxX,maxZ);
        put(out,x+4,base+1,z-2,"minecraft:barrel[facing=up,open=false]",minX,minZ,maxX,maxZ);
        put(out,x+4,base+1,z+2,"minecraft:smoker[facing=west,lit=false]",minX,minZ,maxX,maxZ);
        put(out,x+3,base+4,z-4,"minecraft:lantern[hanging=true]",minX,minZ,maxX,maxZ);

        for(int dx:new int[]{-3,3})put(out,x+dx,base+1,z+8,"minecraft:barrel",minX,minZ,maxX,maxZ);
        put(out,x,base+1,z+8,"minecraft:campfire",minX,minZ,maxX,maxZ);
    }
    private static void put(Trees.Sink out,int x,int y,int z,String id,int minX,int minZ,int maxX,int maxZ) {
        if(x>=minX&&x<=maxX&&z>=minZ&&z<=maxZ&&y>=VerdenTerrain.MIN_Y&&y<=VerdenTerrain.MAX_Y)out.set(x,y,z,id);
    }
}
