package io.github.lukvi.verdenworld.core;

public final class SettlementAmenityStructures {
    private static final double[] COS = {1,.866,.5,0,-.5,-.866,-1,-.866,-.5,0,.5,.866};
    private static final double[] SIN = {0,.5,.866,1,.866,.5,0,-.5,-.866,-1,-.866,-.5};
    private SettlementAmenityStructures() { }

    /** Até doze adereços de gameplay por assentamento; não define costumes canônicos. */
    public static void render(VerdenTerrain terrain, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Column c = new Column(), n = new Column();
        for (Location l : terrain.locations) {
            if (!l.isSettlement() || l.pending) continue;
            int radius = l.isCapital() ? 172 : "cidade-montanha".equals(l.kind) ? 126 : l.kind.startsWith("ilha") ? 48 : 62;
            for (int i=0;i<12;i++) {
                long h = Trees.mix(l.x+i*7919,l.z-i*3571,l.id.hashCode()*97L+0xA11E5L);
                int d=(int)Math.round(radius*(.48+((h>>>24)&7)*.012));
                int x=l.x+(int)Math.round(COS[i]*d)+Math.floorMod((int)(h>>>8),9)-4;
                int z=l.z+(int)Math.round(SIN[i]*d)+Math.floorMod((int)(h>>>16),9)-4;
                if(x<minX||x>maxX||z<minZ||z>maxZ) continue;
                terrain.sample(x,z,c);
                if(!suitable(c)) continue;
                boolean stable=true;
                for(int dx=-1;dx<=1&&stable;dx++) for(int dz=-1;dz<=1;dz++) {
                    terrain.sample(x+dx,z+dz,n);
                    if(!suitable(n)||Math.abs(n.surface-c.surface)>2){stable=false;break;}
                }
                if(!stable||c.surface+3>=VerdenTerrain.MAX_Y) continue;
                place(x,c.surface+1,z,h,c,out);
            }
        }
    }

    private static boolean suitable(Column c) {
        if(c.sea||c.hasWater()||c.river||c.lake||c.beach)return false;
        String t=c.topBlock==null?"":c.topBlock;
        return t.equals("minecraft:grass_block")||t.equals("minecraft:podzol")||t.equals("minecraft:coarse_dirt")
            ||t.equals("minecraft:moss_block")||t.equals("minecraft:sand")||t.equals("minecraft:red_sand")
            ||t.equals("minecraft:snow_block");
    }

    private static void place(int x,int y,int z,long h,Column c,Trees.Sink out) {
        int v=(int)Math.floorMod(h>>>32,12);
        boolean cold="minecraft:snow_block".equals(c.topBlock);
        boolean dry="minecraft:sand".equals(c.topBlock)||"minecraft:red_sand".equals(c.topBlock);
        switch(v) {
            case 0 -> {out.set(x,y,z,"minecraft:barrel");out.set(x,y+1,z,"minecraft:lantern");}
            case 1 -> {String log=cold?"minecraft:spruce_log":"minecraft:oak_log";out.set(x,y,z,log);out.set(x,y+1,z,log);}
            case 2 -> out.set(x,y,z,"minecraft:composter");
            case 3 -> out.set(x,y,z,dry?"minecraft:dead_bush":"minecraft:hay_block");
            case 4 -> {out.set(x,y,z,cold?"minecraft:spruce_fence":"minecraft:oak_fence");out.set(x,y+1,z,"minecraft:lantern");}
            case 5 -> out.set(x,y,z,"minecraft:flower_pot");
            case 6 -> out.set(x,y,z,"minecraft:hay_block");
            case 7 -> {out.set(x,y,z,"minecraft:stone_brick_wall");out.set(x,y+1,z,"minecraft:lantern");}
            case 8 -> out.set(x,y,z,"minecraft:barrel");
            case 9 -> out.set(x,y,z,"minecraft:oak_slab[type=bottom]");
            case 10 -> out.set(x,y,z,"minecraft:cauldron");
            default -> out.set(x,y,z,cold?"minecraft:spruce_planks":"minecraft:oak_planks");
        }
    }
}
