package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

/**
 * Hejury: pequeno vilarejo rural, com lareiras acesas, carroças e rotina cotidiana.
 * O texto descreve uma comunidade vulnerável e casas com chaminés; não define
 * material arquitetônico nem planta. Madeira, pedra e distribuição são tradução
 * visual deliberadamente simples, não afirmações de cânone.
 */
public final class HejuryStructures {
    private HejuryStructures() { }
    private static final int HALF = 185;

    public static void render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Location loc = t.byId.get("hejury");
        if (loc == null || maxX < loc.x - HALF - 8 || minX > loc.x + HALF + 8
                || maxZ < loc.z - HALF - 8 || minZ > loc.z + HALF + 8) return;
        paths(t, loc.x, loc.z, minX, minZ, maxX, maxZ, out);
        // Núcleo e bairros rurais periféricos: a vila ocupa uma área de algumas centenas de metros.
        // Os lotes são irregulares para evitar uma malha urbana artificial.
        int[][] lots = {
            {-76,-54},{-42,-78},{8,-76},{52,-58},{82,-18},{-78,2},{-42,28},
            {8,38},{58,42},{-62,76},{-8,86},{38,82},{-108,-42},{104,62}
        };
        for (int i=0;i<lots.length;i++) {
            int x=loc.x+lots[i][0], z=loc.z+lots[i][1];
            house(t,x,z,11+(i%3)*2,10+(i%2)*2,i,minX,minZ,maxX,maxZ,out);
        }
        cart(t,loc.x+43,loc.z+10,minX,minZ,maxX,maxZ,out);
        cart(t,loc.x-48,loc.z+92,minX,minZ,maxX,maxZ,out);
        cart(t,loc.x+120,loc.z-88,minX,minZ,maxX,maxZ,out);
        cart(t,loc.x-125,loc.z+110,minX,minZ,maxX,maxZ,out);
        well(t,loc.x+8,loc.z+9,minX,minZ,maxX,maxZ,out);
        well(t,loc.x-95,loc.z+92,minX,minZ,maxX,maxZ,out);
        villageGreen(t,loc.x,loc.z,minX,minZ,maxX,maxZ,out);
        serviceBuilding(t,loc.x+38,loc.z-18,0,minX,minZ,maxX,maxZ,out); // hospedaria
        serviceBuilding(t,loc.x-38,loc.z-18,1,minX,minZ,maxX,maxZ,out); // armazém/loja
        serviceBuilding(t,loc.x+5,loc.z+48,2,minX,minZ,maxX,maxZ,out); // oficina
        // Pequenos anexos de trabalho espalhados junto às moradias.
        shed(t,loc.x+85,loc.z+88,minX,minZ,maxX,maxZ,out);
        shed(t,loc.x-130,loc.z-78,minX,minZ,maxX,maxZ,out);
    }

    private static void paths(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        // Caminho de aldeia em circuito aberto: acompanha os quintais e conecta
        // os grupos de casas sem produzir cinco raios convergentes no centro.
        branch(t,cx-88,cz-62,cx-48,cz-104,minX,minZ,maxX,maxZ,out);
        branch(t,cx-48,cz-104,cx+38,cz-98,minX,minZ,maxX,maxZ,out);
        branch(t,cx+38,cz-98,cx+96,cz-48,minX,minZ,maxX,maxZ,out);
        branch(t,cx+96,cz-48,cx+104,cz+42,minX,minZ,maxX,maxZ,out);
        branch(t,cx+104,cz+42,cx+48,cz+104,minX,minZ,maxX,maxZ,out);
        branch(t,cx+48,cz+104,cx-48,cz+112,minX,minZ,maxX,maxZ,out);
        branch(t,cx-48,cz+112,cx-104,cz+52,minX,minZ,maxX,maxZ,out);
        branch(t,cx-104,cz+52,cx-88,cz-62,minX,minZ,maxX,maxZ,out);
        branch(t,cx-8,cz+8,cx-42,cz-42,minX,minZ,maxX,maxZ,out);
        branch(t,cx+8,cz+12,cx+48,cz+62,minX,minZ,maxX,maxZ,out);
    }

    private static void branch(VerdenTerrain t,int x0,int z0,int x1,int z1,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        int steps=Math.max(Math.abs(x1-x0),Math.abs(z1-z0));
        double dx=x1-x0,dz=z1-z0,length=Math.hypot(dx,dz);
        double px=-dz/Math.max(1,length),pz=dx/Math.max(1,length);
        double bend=Math.min(12.0,length*0.10)*(((x0+z0+x1+z1)&1)==0?1:-1);
        for(int i=0;i<=steps;i++) {
            double u=i/(double)Math.max(1,steps);
            double drift=Math.sin(Math.PI*u)*bend;
            int x=(int)Math.round(x0+dx*u+px*drift),z=(int)Math.round(z0+dz*u+pz*drift);
            for(int w=-1;w<=1;w++) {
                int rx=x+(int)Math.round(px*w),rz=z+(int)Math.round(pz*w);
                Column c=t.sample(rx,rz);
                if(!c.sea&&!c.hasWater()) put(out,rx,c.surface+1,rz,"minecraft:dirt_path",minX,minZ,maxX,maxZ);
            }
        }
    }

    private static void house(VerdenTerrain t,int cx,int cz,int w,int d,int v,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        Column c=t.sample(cx,cz); if(c.sea||c.hasWater()) return;
        int base=c.surface+1,x0=cx-w/2,x1=x0+w-1,z0=cz-d/2,z1=z0+d-1;
        String wall=(v%3==0)?"minecraft:cobblestone":(v%3==1?"minecraft:oak_planks":"minecraft:spruce_planks");
        for(int x=Math.max(minX,x0);x<=Math.min(maxX,x1);x++) for(int z=Math.max(minZ,z0);z<=Math.min(maxZ,z1);z++) {
            put(out,x,base,z,"minecraft:oak_planks",minX,minZ,maxX,maxZ);
            boolean edge=x==x0||x==x1||z==z0||z==z1;
            if(edge) for(int y=1;y<=4;y++) {
                boolean door=z==z1&&Math.abs(x-cx)<=1&&y<=2;
                boolean window=y==3&&((z==z0||z==z1)&&Math.abs(x-cx)<=1);
                if(!door) put(out,x,base+y,z,window?"minecraft:glass_pane":wall,minX,minZ,maxX,maxZ);
            }
            int edgeDist=Math.min(Math.min(x-x0,x1-x),Math.min(z-z0,z1-z));
            if(edgeDist==0) put(out,x,base+5,z,"minecraft:spruce_stairs",minX,minZ,maxX,maxZ);
            else if(edgeDist<=2) put(out,x,base+6,z,"minecraft:spruce_planks",minX,minZ,maxX,maxZ);
            else put(out,x,base+6,z,"minecraft:spruce_slab",minX,minZ,maxX,maxZ);
        }
        // Interior simples, funcional e proporcional à moradia rural.
        put(out,cx,base+1,cz,"minecraft:barrel",minX,minZ,maxX,maxZ);
        put(out,cx+2,base+1,cz,"minecraft:furnace",minX,minZ,maxX,maxZ);
        put(out,cx-2,base+1,cz,"minecraft:crafting_table",minX,minZ,maxX,maxZ);
        put(out,cx,base+1,cz+2,"minecraft:chest",minX,minZ,maxX,maxZ);
        // Chaminé baixa e discreta, com fumaça sugerida pelo fogo da lareira.
        int chimneyX=cx+w/2-2, chimneyZ=cz-d/2+2;
        for(int y=1;y<=7;y++) put(out,chimneyX,base+y,chimneyZ,"minecraft:bricks",minX,minZ,maxX,maxZ);
        put(out,chimneyX,base+8,chimneyZ,"minecraft:campfire",minX,minZ,maxX,maxZ);
        put(out,cx-w/2-1,base+1,cz+2,"minecraft:composter",minX,minZ,maxX,maxZ);
        put(out,cx+w/2+1,base+1,cz+2,"minecraft:barrel",minX,minZ,maxX,maxZ);
    }

    private static void villageGreen(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        // Largo simples de terra batida, não uma praça monumental.
        for(int x=Math.max(minX,cx-18);x<=Math.min(maxX,cx+18);x++)
            for(int z=Math.max(minZ,cz-15);z<=Math.min(maxZ,cz+15);z++) {
                if(Math.abs(x-cx)+Math.abs(z-cz)<27) {
                    Column c=t.sample(x,z);
                    if(!c.sea&&!c.hasWater()) put(out,x,c.surface + 1,z,"minecraft:coarse_dirt",minX,minZ,maxX,maxZ);
                }
            }
        for(int dx : new int[]{-12,12}) {
            Column c=t.sample(cx+dx,cz+9);
            if(!c.sea&&!c.hasWater()) put(out,cx+dx,c.surface+1,cz+9,"minecraft:oak_slab",minX,minZ,maxX,maxZ);
        }
        put(out,cx-12,t.sample(cx-12,cz+8).surface+2,cz+9,"minecraft:oak_fence",minX,minZ,maxX,maxZ);
        put(out,cx+12,t.sample(cx+12,cz+8).surface+2,cz+9,"minecraft:oak_fence",minX,minZ,maxX,maxZ);
    }

    /** Serviços comunitários são uma interpretação de gameplay, não edifícios nomeados no livro. */
    private static void serviceBuilding(VerdenTerrain t,int cx,int cz,int role,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        Column c=t.sample(cx,cz); if(c.sea||c.hasWater()) return;
        int base=c.surface+1, w=role==2?13:15, d=11, x0=cx-w/2, x1=x0+w-1, z0=cz-d/2, z1=z0+d-1;
        String wall=role==1?"minecraft:oak_planks":(role==2?"minecraft:stone_bricks":"minecraft:spruce_planks");
        String roof=role==1?"minecraft:oak_planks":"minecraft:spruce_planks";
        for(int x=Math.max(minX,x0);x<=Math.min(maxX,x1);x++) for(int z=Math.max(minZ,z0);z<=Math.min(maxZ,z1);z++) {
            put(out,x,base,z,wall,minX,minZ,maxX,maxZ);
            boolean edge=x==x0||x==x1||z==z0||z==z1;
            if(edge) for(int yy=1;yy<=4;yy++) {
                boolean door=z==z1&&Math.abs(x-cx)<=1&&yy<=2;
                boolean window=yy==3&&((z==z0||z==z1)&&Math.abs(x-cx)<=1);
                if(!door) put(out,x,base+yy,z,window?"minecraft:glass_pane":wall,minX,minZ,maxX,maxZ);
            }
            int edgeDist=Math.min(Math.min(x-x0,x1-x),Math.min(z-z0,z1-z));
            if(edgeDist==0) put(out,x,base+5,z,"minecraft:spruce_stairs",minX,minZ,maxX,maxZ);
            else if(edgeDist<=2) put(out,x,base+6,z,roof,minX,minZ,maxX,maxZ);
            else put(out,x,base+6,z,"minecraft:spruce_slab",minX,minZ,maxX,maxZ);
        }
        if(role==0) {
            put(out,cx-3,base+1,cz,"minecraft:campfire",minX,minZ,maxX,maxZ);
            put(out,cx+2,base+1,cz-1,"minecraft:oak_fence",minX,minZ,maxX,maxZ);
            put(out,cx+2,base+2,cz-1,"minecraft:oak_slab",minX,minZ,maxX,maxZ);
            put(out,cx-2,base+1,cz+2,"minecraft:barrel",minX,minZ,maxX,maxZ);
        } else if(role==1) {
            for(int dx=-3;dx<=3;dx+=2) put(out,cx+dx,base+1,cz-1,"minecraft:barrel",minX,minZ,maxX,maxZ);
            put(out,cx,base+1,cz+2,"minecraft:chest",minX,minZ,maxX,maxZ);
        } else {
            put(out,cx,base+1,cz,"minecraft:crafting_table",minX,minZ,maxX,maxZ);
            put(out,cx+2,base+1,cz,"minecraft:anvil",minX,minZ,maxX,maxZ);
            put(out,cx-2,base+1,cz,"minecraft:stonecutter",minX,minZ,maxX,maxZ);
        }
        int chimneyX=cx+w/2-2, chimneyZ=cz-d/2+2;
        for(int yy=1;yy<=6;yy++) put(out,chimneyX,base+yy,chimneyZ,"minecraft:bricks",minX,minZ,maxX,maxZ);
        put(out,chimneyX,base+7,chimneyZ,"minecraft:campfire",minX,minZ,maxX,maxZ);
    }

    private static void shed(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        Column c=t.sample(cx,cz); if(c.sea||c.hasWater()) return;
        int y=c.surface+1;
        for(int x=-3;x<=3;x++) for(int z=-3;z<=3;z++) {
            if(Math.abs(x)==3||Math.abs(z)==3) put(out,cx+x,y+1,cz+z,"minecraft:spruce_planks",minX,minZ,maxX,maxZ);
            if(Math.abs(x)==3||Math.abs(z)==3) put(out,cx+x,y+3,cz+z,"minecraft:spruce_stairs",minX,minZ,maxX,maxZ);
        }
        for(int x=-2;x<=2;x++) for(int z=-2;z<=2;z++) put(out,cx+x,y+4,cz+z,"minecraft:spruce_planks",minX,minZ,maxX,maxZ);
        put(out,cx,y+1,cz,"minecraft:barrel",minX,minZ,maxX,maxZ);
        put(out,cx+1,y+1,cz,"minecraft:hay_block",minX,minZ,maxX,maxZ);
    }

    private static void cart(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        Column c=t.sample(cx,cz); if(c.sea||c.hasWater()) return;
        int y=c.surface+1;
        for(int x=-2;x<=2;x++) put(out,cx+x,y,cz,"minecraft:oak_slab",minX,minZ,maxX,maxZ);
        for(int x : new int[]{-2,2}) {
            put(out,cx+x,y-1,cz-1,"minecraft:oak_fence",minX,minZ,maxX,maxZ);
            put(out,cx+x,y-1,cz+1,"minecraft:oak_fence",minX,minZ,maxX,maxZ);
        }
        for(int x=-1;x<=1;x++) put(out,cx+x,y+1,cz,"minecraft:hay_block",minX,minZ,maxX,maxZ);
        put(out,cx-3,y,cz,"minecraft:oak_fence",minX,minZ,maxX,maxZ);
        put(out,cx+3,y,cz,"minecraft:oak_fence",minX,minZ,maxX,maxZ);
    }

    private static void well(VerdenTerrain t,int x,int z,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        Column c=t.sample(x,z); if(c.sea||c.hasWater()) return;
        int y=c.surface+1;
        for(int dx=-1;dx<=1;dx++) for(int dz=-1;dz<=1;dz++)
            if(Math.abs(dx)+Math.abs(dz)==2) put(out,x+dx,y,z+dz,"minecraft:cobblestone",minX,minZ,maxX,maxZ);
        put(out,x,y+1,z,"minecraft:oak_fence",minX,minZ,maxX,maxZ);
        put(out,x,y+2,z,"minecraft:oak_fence",minX,minZ,maxX,maxZ);
        put(out,x,y+3,z,"minecraft:oak_slab",minX,minZ,maxX,maxZ);
    }

    private static void put(Trees.Sink out,int x,int y,int z,String id,int minX,int minZ,int maxX,int maxZ) {
        if(x>=minX&&x<=maxX&&z>=minZ&&z<=maxZ&&y>VerdenTerrain.MIN_Y&&y<VerdenTerrain.MAX_Y)
            out.set(x,y,z,id);
    }
}
