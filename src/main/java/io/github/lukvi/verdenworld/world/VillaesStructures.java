package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Villaes: pequeno povoado costeiro com cabanas de madeira, praia,
 * porto de embarcações e uma taverna muito precária.
 * O posicionamento dos lotes e o traçado do cais são adaptações de gameplay.
 */
public final class VillaesStructures {
    private VillaesStructures() { }
    private static final int HALF=160;
    private static final Map<VerdenTerrain, Coast> COAST_CACHE = Collections.synchronizedMap(new WeakHashMap<>());
    private record Coast(int dx, int dz, int distance, boolean beach) {
        double ux() { return dx / Math.sqrt(dx * dx + dz * dz); }
        double uz() { return dz / Math.sqrt(dx * dx + dz * dz); }
    }

    public static void render(VerdenTerrain t,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        Location loc=t.byId.get("villaes");
        if(loc==null)return;
        Coast coast=coastFor(t,loc);
        int ex=loc.x+(int)Math.round(coast.ux()*coast.distance);
        int ez=loc.z+(int)Math.round(coast.uz()*coast.distance);
        boolean nearTown=intersects(minX,minZ,maxX,maxZ,loc.x-HALF-12,loc.z-HALF-12,loc.x+HALF+12,loc.z+HALF+12);
        boolean nearPath=coast.beach&&intersects(minX,minZ,maxX,maxZ,Math.min(loc.x,ex)-6,Math.min(loc.z,ez)-6,Math.max(loc.x,ex)+6,Math.max(loc.z,ez)+6);
        if(!nearTown&&!nearPath)return;
        if(nearTown){
            plaza(t,loc.x,loc.z,minX,minZ,maxX,maxZ,out);
            cabins(t,loc.x,loc.z,coast,minX,minZ,maxX,maxZ,out);
            pier(t,loc.x,loc.z,minX,minZ,maxX,maxZ,out);
            tavern(t,loc.x,loc.z,coast,minX,minZ,maxX,maxZ,out);
        }
        if(nearPath)beachPath(t,loc.x,loc.z,coast,minX,minZ,maxX,maxZ,out);
    }
    private static void cabins(VerdenTerrain t,int cx,int cz,Coast coast,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        int sx=-coast.dz, sz=coast.dx;
        for(int side:new int[]{-1,1}) for(int along:new int[]{-42,0,42}) {
            int x=cx+sx*side*31+(int)Math.round(coast.ux()*along);
            int z=cz+sz*side*31+(int)Math.round(coast.uz()*along);
            int gx=side,gz=along/42;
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
                // Telhado completo em duas águas: cumeeira no eixo X, caimento para norte e sul.
                // A versão anterior só preenchia duas linhas e deixava grandes buracos no telhado.
                int slope = (4 - Math.abs(dz) + 1) / 2;
                int roofY = base + 5 + slope;
                String roof = dz == 0 ? "minecraft:spruce_planks"
                        : dz < 0 ? "minecraft:spruce_stairs[facing=north,half=bottom,shape=straight,waterlogged=false]"
                        : "minecraft:spruce_stairs[facing=south,half=bottom,shape=straight,waterlogged=false]";
                put(out,x+dx,roofY,z+dz,roof,minX,minZ,maxX,maxZ);
            }
            // Entrada legível, porta funcional e pequeno alpendre para quebrar o volume cúbico da fachada.
            put(out,x,base+1,z+4,"minecraft:oak_door[facing=south,half=lower,hinge=left,open=false,powered=false]",minX,minZ,maxX,maxZ);
            put(out,x,base+2,z+4,"minecraft:oak_door[facing=south,half=upper,hinge=left,open=false,powered=false]",minX,minZ,maxX,maxZ);
            for(int porch=-2;porch<=2;porch++)
                put(out,x+porch,base+1,z+5,"minecraft:spruce_slab[type=bottom,waterlogged=false]",minX,minZ,maxX,maxZ);
            put(out,x,base+1,z+6,"minecraft:spruce_stairs[facing=north,half=bottom,shape=straight,waterlogged=false]",minX,minZ,maxX,maxZ);
            for(int post:new int[]{-3,3}) {
                put(out,x+post,base+1,z+5,"minecraft:spruce_fence",minX,minZ,maxX,maxZ);
                put(out,x+post,base+2,z+5,"minecraft:spruce_fence",minX,minZ,maxX,maxZ);
            }
            // Remove árvores e vegetação que possam ter sido geradas dentro da cabana.
            for(int ix=-4;ix<=4;ix++) for(int iz=-3;iz<=3;iz++)
                for(int y=base+1;y<=base+4;y++)
                    put(out,x+ix,y,z+iz,"minecraft:air",minX,minZ,maxX,maxZ);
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
        // Pequenos móveis dos mods de decoração: criados como peças úteis, não só blocos vazios.
        put(out,x-2,base+1,z-2,"handcrafted:oak_nightstand",minX,minZ,maxX,maxZ);
        put(out,x+2,base+1,z-3,"another_furniture:oak_drawer",minX,minZ,maxX,maxZ);
        put(out,x-2,base+1,z+2,"another_furniture:oak_chair",minX,minZ,maxX,maxZ);
        put(out,x+1,base+1,z-3,"handcrafted:oak_shelf",minX,minZ,maxX,maxZ);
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
    private static void beachPath(VerdenTerrain t,int cx,int cz,Coast coast,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        double ux=coast.ux(),uz=coast.uz();
        double[] projections=new double[4];int k=0;
        for(int x:new int[]{minX-5,maxX+5})for(int z:new int[]{minZ-5,maxZ+5})
            projections[k++]=(x-cx)*ux+(z-cz)*uz;
        int start=Math.max(0,(int)Math.floor(java.util.Arrays.stream(projections).min().orElse(0))-5);
        int end=Math.min(coast.distance,(int)Math.ceil(java.util.Arrays.stream(projections).max().orElse(0))+5);
        Column c=new Column();
        for(int r=start;r<=end;r+=2){
            int x=cx+(int)Math.round(ux*r),z=cz+(int)Math.round(uz*r);
            for(int w=-2;w<=2;w++){
                int px=x+(int)Math.round(-uz*w),pz=z+(int)Math.round(ux*w);
                if(px<minX||px>maxX||pz<minZ||pz>maxZ)continue;
                t.sample(px,pz,c);if(c.sea||c.hasWater()||c.river)continue;
                put(out,px,c.surface+1,pz,r>coast.distance-100?"minecraft:sandstone":"minecraft:coarse_dirt",minX,minZ,maxX,maxZ);
            }
        }
    }
    private static Coast coastFor(VerdenTerrain t,Location loc){
        synchronized(COAST_CACHE){return COAST_CACHE.computeIfAbsent(t,key->findCoast(key,loc));}
    }
    private static Coast findCoast(VerdenTerrain t,Location loc){
        int[][] dirs={{1,0},{-1,0},{0,1},{0,-1},{1,1},{1,-1},{-1,1},{-1,-1}};
        Coast bestBeach=null;Column c=new Column();
        for(int[] d:dirs){
            double len=Math.sqrt(d[0]*d[0]+d[1]*d[1]),ux=d[0]/len,uz=d[1]/len;
            for(int r=12;r<=8000;r+=12){
                t.sample(loc.x+(int)Math.round(ux*r),loc.z+(int)Math.round(uz*r),c);
                if(c.beach&&!c.sea){if(bestBeach==null||r<bestBeach.distance)bestBeach=new Coast(d[0],d[1],r,true);break;}
            }
        }
        return bestBeach==null?new Coast(1,0,0,false):bestBeach;
    }
    private static boolean intersects(int minX,int minZ,int maxX,int maxZ,int ax,int az,int bx,int bz){
        return maxX>=ax&&minX<=bx&&maxZ>=az&&minZ<=bz;
    }
    private static void plaza(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out){
        Column c=new Column();
        for(int x=-8;x<=8;x++)for(int z=-8;z<=8;z++){
            int px=cx+x,pz=cz+z;if(px<minX||px>maxX||pz<minZ||pz>maxZ)continue;
            t.sample(px,pz,c);if(c.sea||c.hasWater()||c.river)continue;
            put(out,px,c.surface+1,pz,px==cx||pz==cz?"minecraft:cobblestone":"minecraft:gravel",minX,minZ,maxX,maxZ);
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
    private static void tavern(VerdenTerrain t,int cx,int cz,Coast coast,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        int x=cx-(int)Math.round(coast.uz()*62)-(int)Math.round(coast.ux()*18);
        int z=cz+(int)Math.round(coast.ux()*62)-(int)Math.round(coast.uz()*18);
        Column c=t.sample(x,z);if(c.sea||c.hasWater()||c.beach)return;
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
        put(out,x,base+1,z,"verden_world:tavern_table",minX,minZ,maxX,maxZ);
        put(out,x-1,base+1,z,"verden_world:tavern_table",minX,minZ,maxX,maxZ);
        put(out,x+1,base+1,z,"verden_world:tavern_table",minX,minZ,maxX,maxZ);
        put(out,x-2,base+1,z,"verden_world:tavern_stool",minX,minZ,maxX,maxZ);
        put(out,x+2,base+1,z,"verden_world:tavern_stool",minX,minZ,maxX,maxZ);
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
