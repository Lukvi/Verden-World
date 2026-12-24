package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

/**
 * Hjam: construções simples entre dunas e comerciantes itinerantes; a planta e os materiais são adaptações de gameplay.
 * A planta e os materiais são adaptações de worldgen; o texto não fixa quantidades.
 */
public final class HjamStructures {
    private HjamStructures() { }
    private static final int HALF = 155;

    public static void render(VerdenTerrain t,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        Location loc=t.byId.get("hjam");
        if(loc==null||maxX<loc.x-HALF-8||minX>loc.x+HALF+8||maxZ<loc.z-HALF-8||minZ>loc.z+HALF+8) return;
        lanes(t,loc.x,loc.z,minX,minZ,maxX,maxZ,out);
        square(t,loc.x,loc.z,minX,minZ,maxX,maxZ,out);
        int[][] homes={
            {-78,-62},{-24,-82},{42,-72},{82,-20},
            {-82,8},{-55,70},{18,88},{78,62},
            {-112,82},{-115,-55},{112,-90},{125,105}
        };
        for(int i=0;i<homes.length;i++) {
            int hx=loc.x+homes[i][0]*3/4, hz=loc.z+homes[i][1]*3/4;
            branch(t,loc.x,loc.z,hx,hz,minX,minZ,maxX,maxZ,out);
            house(t,hx,hz,11+(i%3)*2,10+(i%2)*2,i,minX,minZ,maxX,maxZ,out);
        }
        // O texto mostra comerciantes chegando em montarias com cestos e sacolas.
        // A área de troca é representada por tendas temporárias, não por um mercado permanente canônico.
        caravanStall(t,loc.x-43,loc.z-5,0,minX,minZ,maxX,maxZ,out);
        caravanStall(t,loc.x+43,loc.z-5,1,minX,minZ,maxX,maxZ,out);
        caravanStall(t,loc.x-42,loc.z+47,2,minX,minZ,maxX,maxZ,out);
        caravanStall(t,loc.x+44,loc.z+48,3,minX,minZ,maxX,maxZ,out);
        // Pequenos pátios e depósitos são adaptações para dar suporte às casas simples do vilarejo.
        shed(t,loc.x-125,loc.z+115,minX,minZ,maxX,maxZ,out);
        shed(t,loc.x+120,loc.z-110,minX,minZ,maxX,maxZ,out);
    }

    private static void lanes(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        branch(t,cx,cz,cx-205,cz-130,minX,minZ,maxX,maxZ,out);
        branch(t,cx,cz,cx+205,cz-120,minX,minZ,maxX,maxZ,out);
        branch(t,cx,cz,cx-190,cz+165,minX,minZ,maxX,maxZ,out);
        branch(t,cx,cz,cx+190,cz+160,minX,minZ,maxX,maxZ,out);
        branch(t,cx-65,cz-15,cx+75,cz-15,minX,minZ,maxX,maxZ,out);
        branch(t,cx-65,cz+55,cx+75,cz+55,minX,minZ,maxX,maxZ,out);
    }

    private static void branch(VerdenTerrain t,int x0,int z0,int x1,int z1,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        int steps=Math.max(Math.abs(x1-x0),Math.abs(z1-z0));
        for(int i=0;i<=steps;i++) {
            int x=x0+(x1-x0)*i/steps,z=z0+(z1-z0)*i/steps;
            Column c=t.sample(x,z);
            if(!c.sea&&!c.hasWater()) put(out,x,c.surface,z,"minecraft:coarse_dirt",minX,minZ,maxX,maxZ);
        }
    }

    private static void square(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        for(int x=Math.max(minX,cx-28);x<=Math.min(maxX,cx+28);x++)
            for(int z=Math.max(minZ,cz-24);z<=Math.min(maxZ,cz+24);z++) {
                if(Math.abs(x-cx)+Math.abs(z-cz)<43) {
                    Column c=t.sample(x,z);
                    if(!c.sea&&!c.hasWater()) put(out,x,c.surface,z,"minecraft:sandstone",minX,minZ,maxX,maxZ);
                }
            }
        for(int dx : new int[]{-20,20}) {
            Column c=t.sample(cx+dx,cz+16);
            if(!c.sea&&!c.hasWater()) {
                put(out,cx+dx,c.surface,cz+16,"minecraft:cut_sandstone_slab",minX,minZ,maxX,maxZ);
                put(out,cx+dx,c.surface+2,cz+16,"minecraft:cut_sandstone_slab",minX,minZ,maxX,maxZ);
            }
        }
    }

    private static void house(VerdenTerrain t,int cx,int cz,int w,int d,int v,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        Column c=t.sample(cx,cz); if(c.sea||c.hasWater()) return;
        int base=c.surface+1,x0=cx-w/2,x1=x0+w-1,z0=cz-d/2,z1=z0+d-1;
        String wall=v%3==0?"minecraft:sandstone":(v%3==1?"minecraft:smooth_sandstone":"minecraft:cut_sandstone");
        for(int x=Math.max(minX,x0);x<=Math.min(maxX,x1);x++) for(int z=Math.max(minZ,z0);z<=Math.min(maxZ,z1);z++) {
            put(out,x,base,z,"minecraft:sandstone",minX,minZ,maxX,maxZ);
            boolean edge=x==x0||x==x1||z==z0||z==z1;
            if(edge) for(int y=1;y<=4;y++) {
                boolean door=z==z1&&Math.abs(x-cx)<=1&&y<=2;
                boolean window=y==3&&((z==z0||z==z1)&&Math.abs(x-cx)<=1);
                if(!door) put(out,x,base+y,z,window?"minecraft:glass_pane":wall,minX,minZ,maxX,maxZ);
            }
            int e=Math.min(Math.min(x-x0,x1-x),Math.min(z-z0,z1-z));
            if(e==0) put(out,x,base+5,z,"minecraft:sandstone_stairs",minX,minZ,maxX,maxZ);
            else if(e<=2) put(out,x,base+6,z,"minecraft:smooth_sandstone",minX,minZ,maxX,maxZ);
            else put(out,x,base+6,z,"minecraft:sandstone_slab",minX,minZ,maxX,maxZ);
        }
        // Pequeno conjunto doméstico, mantendo espaço livre para circulação.
        put(out,cx+w/2-2,base+1,cz-d/2+2,"minecraft:barrel",minX,minZ,maxX,maxZ);
        put(out,cx-w/2-1,base+1,cz+2,"minecraft:composter",minX,minZ,maxX,maxZ);
        put(out,cx-2,base+1,cz-1,"minecraft:chest",minX,minZ,maxX,maxZ);
        put(out,cx+2,base+1,cz-1,"minecraft:crafting_table",minX,minZ,maxX,maxZ);
        put(out,cx+2,base+1,cz+2,"minecraft:furnace",minX,minZ,maxX,maxZ);
    
        SettlementInteriorStructures.clearHomeInterior(t,cx,cz,w,d,4,minX,minZ,maxX,maxZ,out);
        SettlementInteriorStructures.furnishHome(t,cx,cz,w,d,v,minX,minZ,maxX,maxZ,out);
    }

    private static void caravanStall(VerdenTerrain t,int cx,int cz,int type,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        Column c=t.sample(cx,cz); if(c.sea||c.hasWater()) return;
        int base=c.surface+1;
        String[] cloth={"minecraft:yellow_wool","minecraft:orange_wool","minecraft:red_wool","minecraft:lime_wool"};
        for(int dx:new int[]{-4,4}) for(int dz:new int[]{-3,3})
            put(out,cx+dx,base+3,cz+dz,"minecraft:oak_fence",minX,minZ,maxX,maxZ);
        for(int dx=-4;dx<=4;dx++) for(int dz=-3;dz<=3;dz++)
            if(Math.abs(dx)==4||Math.abs(dz)==3)
                put(out,cx+dx,base+4,cz+dz,cloth[Math.floorMod(type+dx+dz,cloth.length)],minX,minZ,maxX,maxZ);
        for(int dx=-2;dx<=2;dx++) put(out,cx+dx,base+1,cz,"minecraft:barrel",minX,minZ,maxX,maxZ);
        put(out,cx,base+1,cz+1,"minecraft:hay_block",minX,minZ,maxX,maxZ);
        put(out,cx+1,base+1,cz-1,"minecraft:chest",minX,minZ,maxX,maxZ);
    }

    private static void shop(VerdenTerrain t,int cx,int cz,int type,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        building(t,cx,cz,15,11,type,minX,minZ,maxX,maxZ,out);
        Column c=t.sample(cx,cz); if(c.sea||c.hasWater()) return;
        int y=c.surface+2;
        for(int dx=-3;dx<=3;dx+=2) put(out,cx+dx,y,cz+4,"minecraft:barrel",minX,minZ,maxX,maxZ);
        put(out,cx,y,cz+2,type==1?"minecraft:loom":"minecraft:crafting_table",minX,minZ,maxX,maxZ);
        put(out,cx-5,y,cz+4,"minecraft:hay_block",minX,minZ,maxX,maxZ);
        put(out,cx+5,y,cz+4,"minecraft:chest",minX,minZ,maxX,maxZ);
        put(out,cx,y+2,cz+6,"minecraft:lantern",minX,minZ,maxX,maxZ);
    
        SettlementInteriorStructures.furnishWorkplace(t,cx,cz,12,10,type,minX,minZ,maxX,maxZ,out);
    }

    private static void service(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        building(t,cx,cz,15,11,3,minX,minZ,maxX,maxZ,out);
        Column c=t.sample(cx,cz); if(c.sea||c.hasWater()) return;
        int y=c.surface+2;
        put(out,cx-3,y,cz,"minecraft:campfire",minX,minZ,maxX,maxZ);
        put(out,cx+2,y,cz-1,"minecraft:oak_fence",minX,minZ,maxX,maxZ);
        put(out,cx+2,y+1,cz-1,"minecraft:oak_slab",minX,minZ,maxX,maxZ);
        put(out,cx-2,y,cz+2,"minecraft:barrel",minX,minZ,maxX,maxZ);
    }

    private static void building(VerdenTerrain t,int cx,int cz,int w,int d,int role,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        Column c=t.sample(cx,cz); if(c.sea||c.hasWater()) return;
        int base=c.surface+1,x0=cx-w/2,x1=x0+w-1,z0=cz-d/2,z1=z0+d-1;
        String wall=role==2?"minecraft:cut_sandstone":"minecraft:smooth_sandstone";
        for(int x=Math.max(minX,x0);x<=Math.min(maxX,x1);x++) for(int z=Math.max(minZ,z0);z<=Math.min(maxZ,z1);z++) {
            put(out,x,base,z,"minecraft:sandstone",minX,minZ,maxX,maxZ);
            boolean edge=x==x0||x==x1||z==z0||z==z1;
            if(edge) for(int yy=1;yy<=4;yy++) {
                boolean door=z==z1&&Math.abs(x-cx)<=1&&yy<=2;
                boolean window=yy==3&&((z==z0||z==z1)&&Math.abs(x-cx)<=1);
                if(!door) put(out,x,base+yy,z,window?"minecraft:glass_pane":wall,minX,minZ,maxX,maxZ);
            }
            int e=Math.min(Math.min(x-x0,x1-x),Math.min(z-z0,z1-z));
            if(e==0) put(out,x,base+5,z,"minecraft:sandstone_stairs",minX,minZ,maxX,maxZ);
            else if(e<=2) put(out,x,base+6,z,"minecraft:smooth_sandstone",minX,minZ,maxX,maxZ);
            else put(out,x,base+6,z,"minecraft:sandstone_slab",minX,minZ,maxX,maxZ);
        }
    
        SettlementInteriorStructures.furnishWorkplace(t,cx,cz,w,d,role,minX,minZ,maxX,maxZ,out);
    }

    private static void well(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        Column c=t.sample(cx,cz); if(c.sea||c.hasWater()) return;
        int y=c.surface+1;
        for(int dx=-2;dx<=2;dx++) for(int dz=-2;dz<=2;dz++)
            if(Math.abs(dx)==2||Math.abs(dz)==2) put(out,cx+dx,y,cz+dz,"minecraft:sandstone",minX,minZ,maxX,maxZ);
        put(out,cx-2,y+1,cz,"minecraft:oak_fence",minX,minZ,maxX,maxZ);
        put(out,cx+2,y+1,cz,"minecraft:oak_fence",minX,minZ,maxX,maxZ);
        put(out,cx,y+2,cz,"minecraft:oak_fence",minX,minZ,maxX,maxZ);
        put(out,cx,y+3,cz,"minecraft:oak_slab",minX,minZ,maxX,maxZ);
    }

    private static void shed(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        Column c=t.sample(cx,cz); if(c.sea||c.hasWater()) return;
        int y=c.surface+1;
        for(int x=-3;x<=3;x++) for(int z=-3;z<=3;z++)
            if(Math.abs(x)==3||Math.abs(z)==3) put(out,cx+x,y+1,cz+z,"minecraft:cut_sandstone",minX,minZ,maxX,maxZ);
        for(int x=-2;x<=2;x++) for(int z=-2;z<=2;z++) put(out,cx+x,y+3,cz+z,"minecraft:sandstone",minX,minZ,maxX,maxZ);
        put(out,cx,y+1,cz,"minecraft:barrel",minX,minZ,maxX,maxZ);
        put(out,cx+1,y+1,cz,"minecraft:hay_block",minX,minZ,maxX,maxZ);
    }

    private static void put(Trees.Sink out,int x,int y,int z,String id,int minX,int minZ,int maxX,int maxZ) {
        if(x>=minX&&x<=maxX&&z>=minZ&&z<=maxZ&&y>VerdenTerrain.MIN_Y&&y<VerdenTerrain.MAX_Y) out.set(x,y,z,id);
    }
}
