package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

/**
 * Marcos físicos para pontos naturais, históricos e assentamentos menores do atlas.
 * São composições de gameplay; não acrescentam fatos canônicos aos livros.
 */
public final class RegionalLandmarkStructures {
    private RegionalLandmarkStructures() { }

    private static final String[] IDS = {
        "juttok","oerr","suttbahr","grandeza","cambehy","torre_merlim","minas_yettus",
        "maariz","karamarraw","xasof","barvyl","lolity","aslogy","motry","chronyth",
        "ost_sirener","runes","belins","pilares_maariz","muros_terror",
        "floresta_brottus","floresta_morke","floresta_gron","floresta_kartoffel","floresta_verlaaf",
        "pantano_kapenge","pantano_palusfor","pantano_nadder","deserto_yettus","koold",
        "lago_ged","lago_ois","campos_malditos","campos_sussurrantes","campos_verderinos",
        "caverna_gelada","caverna_orme","caverna_fulys","caverna_frajorn","andens_spids","ilha_frajorn"
    };

    private enum Theme { HAMLET, MILITARY, RESERVE, TOWER, MINE, PORT, RUIN, GOBLIN,
        PRISON, ARENA, PILLARS, FORTRESS, FOREST, SWAMP, DESERT, TUNDRA, LAKE, FIELD, CAVE, MOUNTAIN, ISLAND, ISLAND_CAVE }

    private record Site(int x, int z, int dx, int dz) { }

    public static int featureCount() { return IDS.length; }
    public static String[] landmarkIds() { return IDS.clone(); }

    public static void render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        for (String id : IDS) {
            Location loc = t.byId.get(id);
            if (loc == null || maxX < loc.x - 150 || minX > loc.x + 150
                    || maxZ < loc.z - 150 || minZ > loc.z + 150) continue;
            // Estes ganharam construção própria (StrongholdStructures e VillageLayouts).
            if (id.equals("motry") || id.equals("maariz")) continue;
            if (id.equals("deserto_yettus")) continue; // YettusDesert
            if (id.equals("campos_sussurrantes")) continue; // WhisperFields
            if (id.equals("campos_malditos")) continue; // CursedFields
            if (id.equals("lago_ged")) continue; // LakeShore
            if (id.startsWith("caverna_") || id.equals("andens_spids") || id.equals("campos_verderinos")) continue; // Grottos, Homesteads
            switch (theme(id)) {
                case HAMLET -> hamlet(t, loc, minX, minZ, maxX, maxZ, out);
                case MILITARY -> military(t, loc, minX, minZ, maxX, maxZ, out);
                case RESERVE -> reserve(t, loc, minX, minZ, maxX, maxZ, out);
                case TOWER -> tower(t, loc, minX, minZ, maxX, maxZ, out);
                case MINE -> mine(t, loc, minX, minZ, maxX, maxZ, out);
                case PORT -> port(t, loc, minX, minZ, maxX, maxZ, out);
                case RUIN -> ruin(t, loc, minX, minZ, maxX, maxZ, out);
                case GOBLIN -> goblinCamp(t, loc, minX, minZ, maxX, maxZ, out);
                case PRISON -> prison(t, loc, minX, minZ, maxX, maxZ, out);
                case ARENA -> arena(t, loc, minX, minZ, maxX, maxZ, out);
                case PILLARS -> pillars(t, loc, minX, minZ, maxX, maxZ, out);
                case FORTRESS -> fortress(t, loc, minX, minZ, maxX, maxZ, out);
                case FOREST -> forest(t, loc, minX, minZ, maxX, maxZ, out);
                case SWAMP -> swamp(t, loc, minX, minZ, maxX, maxZ, out);
                case DESERT -> desert(t, loc, minX, minZ, maxX, maxZ, out);
                case TUNDRA -> tundra(t, loc, minX, minZ, maxX, maxZ, out);
                case LAKE -> lake(t, loc, minX, minZ, maxX, maxZ, out);
                case FIELD -> field(t, loc, minX, minZ, maxX, maxZ, out);
                case CAVE -> cave(t, loc, minX, minZ, maxX, maxZ, out);
                case MOUNTAIN -> mountain(t, loc, minX, minZ, maxX, maxZ, out);
                case ISLAND -> island(t, loc, minX, minZ, maxX, maxZ, out);
                case ISLAND_CAVE -> islandCave(t, loc, minX, minZ, maxX, maxZ, out);
            }
        }
    }

    private static Theme theme(String id) {
        if (id.equals("juttok") || id.equals("oerr") || id.equals("suttbahr")) return Theme.HAMLET;
        if (id.equals("grandeza")) return Theme.MILITARY;
        if (id.equals("cambehy")) return Theme.RESERVE;
        if (id.equals("torre_merlim")) return Theme.TOWER;
        if (id.equals("minas_yettus")) return Theme.MINE;
        if (id.equals("maariz") || id.equals("ost_sirener")) return Theme.PORT;
        if (id.equals("karamarraw")) return Theme.RUIN;
        if (id.equals("xasof")) return Theme.GOBLIN;
        if (id.equals("motry")) return Theme.PRISON;
        if (id.equals("chronyth")) return Theme.ARENA;
        if (id.equals("pilares_maariz")) return Theme.PILLARS;
        if (id.equals("muros_terror")) return Theme.FORTRESS;
        if (id.startsWith("floresta_")) return Theme.FOREST;
        if (id.startsWith("pantano_")) return Theme.SWAMP;
        if (id.equals("deserto_yettus")) return Theme.DESERT;
        if (id.equals("koold")) return Theme.TUNDRA;
        if (id.startsWith("lago_")) return Theme.LAKE;
        if (id.startsWith("campos_")) return Theme.FIELD;
        if (id.startsWith("caverna_")) return Theme.CAVE;
        if (id.equals("andens_spids")) return Theme.MOUNTAIN;
        if (id.equals("ilha_frajorn")) return Theme.ISLAND_CAVE;
        return Theme.ISLAND;
    }

    private static Site land(VerdenTerrain t, Location loc, int radius, int slopeLimit) {
        int seed = Math.floorMod(loc.id.hashCode(), 97);
        for (int r = 0; r <= radius; r += 6) {
            for (int i = 0; i < 12; i++) {
                double a = (i + seed * 0.013) * Math.PI / 6.0;
                int x = loc.x + (int)Math.round(Math.cos(a) * r);
                int z = loc.z + (int)Math.round(Math.sin(a) * r);
                Column c = t.sample(x, z);
                if (c.sea || c.hasWater() || c.surface <= VerdenTerrain.MIN_Y + 8) continue;
                int sx = Math.abs(t.sample(x + 5, z).surface - c.surface);
                int sz = Math.abs(t.sample(x, z + 5).surface - c.surface);
                if (sx <= slopeLimit && sz <= slopeLimit) return new Site(x, z, 0, 0);
            }
        }
        return null;
    }

    private static Site shore(VerdenTerrain t, Location loc, int radius) {
        int seed = Math.floorMod(loc.id.hashCode(), 19);
        int[][] dirs = {{1,0},{-1,0},{0,1},{0,-1}};
        for (int r = 0; r <= radius; r += 6) {
            for (int i = 0; i < 16; i++) {
                double a = (i + seed * 0.07) * Math.PI / 8.0;
                int x = loc.x + (int)Math.round(Math.cos(a) * r);
                int z = loc.z + (int)Math.round(Math.sin(a) * r);
                Column c = t.sample(x, z);
                if (c.sea || c.hasWater()) continue;
                for (int[] d : dirs) {
                    Column w = t.sample(x + d[0] * 8, z + d[1] * 8);
                    if (w.sea || w.hasWater() || w.river || w.lake) return new Site(x, z, d[0], d[1]);
                }
            }
        }
        return null;
    }

    private static Site water(VerdenTerrain t, Location loc, int radius) {
        for (int r = 0; r <= radius; r += 5) {
            for (int i = 0; i < 16; i++) {
                double a = i * Math.PI / 8.0;
                int x = loc.x + (int)Math.round(Math.cos(a) * r);
                int z = loc.z + (int)Math.round(Math.sin(a) * r);
                Column c = t.sample(x, z);
                if (c.sea || c.hasWater()) return new Site(x, z, 0, 0);
            }
        }
        return null;
    }

    private static void cabin(VerdenTerrain t, int cx, int cz, int width, int depth,
                              String wood, String log, String door, int variant, boolean workplace,
                              int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        int hw = width / 2, hd = depth / 2;
        for (int x = Math.max(minX, cx - hw); x <= Math.min(maxX, cx + hw); x++) {
            for (int z = Math.max(minZ, cz - hd); z <= Math.min(maxZ, cz + hd); z++) {
                Column c = t.sample(x, z);
                if (c.sea || c.hasWater()) continue;
                int floor = c.surface + 1;
                int dx = x - cx, dz = z - cz;
                boolean edge = Math.abs(dx) == hw || Math.abs(dz) == hd;
                put(out, x, floor, z, wood, minX, minZ, maxX, maxZ);
                if (edge) {
                    for (int h = 1; h <= 3; h++) {
                        boolean doorway = dx == 0 && dz == hd && h <= 2;
                        boolean window = h == 2 && ((Math.abs(dx) == hw && dz == 0)
                                || (Math.abs(dz) == hd && dx == -hw + 1));
                        if (doorway) continue;
                        String wall = window ? "minecraft:glass_pane"
                                : (Math.abs(dx) == hw && Math.abs(dz) == hd ? log : wood);
                        put(out, x, floor + h, z, wall, minX, minZ, maxX, maxZ);
                    }
                }
                put(out, x, floor + 5, z, wood, minX, minZ, maxX, maxZ);
            }
        }
        Column center = t.sample(cx, cz);
        int base = center.surface + 1;
        put(out, cx, base + 1, cz + hd, door + "[facing=south,half=lower,hinge=left,open=false,powered=false]", minX, minZ, maxX, maxZ);
        put(out, cx, base + 2, cz + hd, door + "[facing=south,half=upper,hinge=left,open=false,powered=false]", minX, minZ, maxX, maxZ);
        put(out, cx, base + 1, cz + hd + 1, "minecraft:oak_stairs[facing=south,half=bottom,shape=straight,waterlogged=false]", minX, minZ, maxX, maxZ);
        if (workplace) SettlementInteriorStructures.furnishWorkplace(t, cx, cz, width, depth, variant, minX, minZ, maxX, maxZ, out);
        else SettlementInteriorStructures.furnishHome(t, cx, cz, width, depth, variant, minX, minZ, maxX, maxZ, out);
    }

    private static void path(VerdenTerrain t, int ax, int az, int bx, int bz,
                             int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        int steps = Math.max(Math.abs(bx - ax), Math.abs(bz - az));
        for (int i = 0; i <= steps; i++) {
            double q = steps == 0 ? 0 : i / (double)steps;
            int x = (int)Math.round(ax + (bx - ax) * q);
            int z = (int)Math.round(az + (bz - az) * q);
            Column c = t.sample(x, z);
            if (!c.sea && !c.hasWater()) put(out, x, c.surface, z, "minecraft:dirt_path", minX, minZ, maxX, maxZ);
        }
    }

    private static void dock(VerdenTerrain t, Site s, int length, String plank,
                             int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        for (int i = 0; i <= length; i++) {
            for (int w = -1; w <= 1; w++) {
                int x = s.x + s.dx * i - s.dz * w;
                int z = s.z + s.dz * i + s.dx * w;
                Column c = t.sample(x, z);
                int deck = c.sea || c.hasWater() ? c.water + 1 : c.surface + 1;
                put(out, x, deck, z, plank, minX, minZ, maxX, maxZ);
                if ((w == -1 || w == 1) && i % 3 == 0)
                    put(out, x, deck + 1, z, "minecraft:spruce_fence", minX, minZ, maxX, maxZ);
            }
            if (i % 4 == 0) {
                int x = s.x + s.dx * i, z = s.z + s.dz * i;
                Column c = t.sample(x, z);
                int deck = c.sea || c.hasWater() ? c.water + 1 : c.surface + 1;
                put(out, x, deck + 1, z, "minecraft:spruce_log", minX, minZ, maxX, maxZ);
                put(out, x, deck + 3, z, "minecraft:lantern", minX, minZ, maxX, maxZ);
            }
        }
    }

    private static void well(VerdenTerrain t, int x, int z, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Column c = t.sample(x, z);
        int y = c.surface + 1;
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
            if (Math.abs(dx) == 2 || Math.abs(dz) == 2)
                put(out, x + dx, y, z + dz, "minecraft:stone_bricks", minX, minZ, maxX, maxZ);
        }
        put(out, x, y, z, "minecraft:water", minX, minZ, maxX, maxZ);
        put(out, x - 2, y + 1, z - 2, "minecraft:oak_fence", minX, minZ, maxX, maxZ);
        put(out, x + 2, y + 1, z - 2, "minecraft:oak_fence", minX, minZ, maxX, maxZ);
        put(out, x, y + 3, z - 2, "minecraft:oak_log", minX, minZ, maxX, maxZ);
        put(out, x, y + 2, z - 2, "minecraft:lantern", minX, minZ, maxX, maxZ);
    }

    private static void hamlet(VerdenTerrain t, Location l, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Site s = land(t, l, 64, 5); if (s == null) return;
        cabin(t,s.x-11,s.z-7,7,7,"minecraft:spruce_planks","minecraft:spruce_log","minecraft:spruce_door",1,false,minX,minZ,maxX,maxZ,out);
        cabin(t,s.x+11,s.z-7,7,7,"minecraft:oak_planks","minecraft:oak_log","minecraft:oak_door",2,false,minX,minZ,maxX,maxZ,out);
        cabin(t,s.x,s.z+11,7,7,"minecraft:birch_planks","minecraft:birch_log","minecraft:birch_door",3,false,minX,minZ,maxX,maxZ,out);
        well(t,s.x,s.z,minX,minZ,maxX,maxZ,out);
        path(t,s.x,s.z,s.x-11,s.z-7,minX,minZ,maxX,maxZ,out);
        path(t,s.x,s.z,s.x+11,s.z-7,minX,minZ,maxX,maxZ,out);
        path(t,s.x,s.z,s.x,s.z+11,minX,minZ,maxX,maxZ,out);
        for(int x=-18;x<=18;x+=6) put(out,s.x+x,t.sample(s.x+x,s.z+19).surface+1,s.z+19,"minecraft:oak_fence",minX,minZ,maxX,maxZ);
    }

    private static void military(VerdenTerrain t, Location l, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Site s=land(t,l,64,5); if(s==null)return;
        cabin(t,s.x,s.z-8,11,9,"minecraft:dark_oak_planks","minecraft:dark_oak_log","minecraft:dark_oak_door",3,true,minX,minZ,maxX,maxZ,out);
        for(int x=-6;x<=6;x+=3){
            put(out,s.x+x,t.sample(s.x+x,s.z+7).surface+1,s.z+7,"minecraft:oak_fence",minX,minZ,maxX,maxZ);
            put(out,s.x+x,t.sample(s.x+x,s.z+7).surface+2,s.z+7,"minecraft:hay_block",minX,minZ,maxX,maxZ);
        }
        for(int z=5;z<=15;z+=5) put(out,s.x+10,t.sample(s.x+10,s.z+z).surface+1,s.z+z,"minecraft:target",minX,minZ,maxX,maxZ);
        path(t,s.x,s.z+3,s.x,s.z+17,minX,minZ,maxX,maxZ,out);
    }

    private static void reserve(VerdenTerrain t, Location l, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Site s=land(t,l,64,6); if(s==null)return;
        cabin(t,s.x-8,s.z-5,9,7,"minecraft:spruce_planks","minecraft:spruce_log","minecraft:spruce_door",1,true,minX,minZ,maxX,maxZ,out);
        Site wet=shore(t,l,80);
        if(wet!=null) dock(t,wet,12,"minecraft:spruce_planks",minX,minZ,maxX,maxZ,out);
        for(int dx=-2;dx<=2;dx++) put(out,s.x+dx,t.sample(s.x+dx,s.z+10).surface+1,s.z+10,"minecraft:oak_fence",minX,minZ,maxX,maxZ);
        put(out,s.x,surface(t,s.x,s.z+10)+2,s.z+10,"minecraft:lantern",minX,minZ,maxX,maxZ);
    }

    private static void tower(VerdenTerrain t, Location l, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Site s=land(t,l,64,8); if(s==null)return;
        int base=t.sample(s.x,s.z).surface+1;
        for(int x=Math.max(minX,s.x-3);x<=Math.min(maxX,s.x+3);x++)for(int z=Math.max(minZ,s.z-3);z<=Math.min(maxZ,s.z+3);z++){
            int dx=x-s.x,dz=z-s.z;
            for(int h=0;h<=15;h++){
                if(h==0){put(out,x,base+h,z,"minecraft:stone_bricks",minX,minZ,maxX,maxZ);continue;}
                if(Math.abs(dx)==3||Math.abs(dz)==3){
                    boolean doorway=dx==0&&dz==3&&h<=2;
                    boolean window=(h==5||h==10)&&((dx==0&&Math.abs(dz)==3)||(dz==0&&Math.abs(dx)==3));
                    if(doorway) continue;
                    if(window)put(out,x,base+h,z,"minecraft:glass_pane",minX,minZ,maxX,maxZ);
                    else put(out,x,base+h,z,"minecraft:stone_bricks",minX,minZ,maxX,maxZ);
                }else if(h==15)put(out,x,base+h,z,"minecraft:dark_oak_planks",minX,minZ,maxX,maxZ);
            }
        }
        for(int h=1;h<14;h++)put(out,s.x,base+h,s.z,"minecraft:ladder[facing=north]",minX,minZ,maxX,maxZ);
        put(out,s.x,base+16,s.z,"minecraft:lantern",minX,minZ,maxX,maxZ);
        put(out,s.x,base+1,s.z+3,"minecraft:oak_door[facing=south,half=lower,hinge=left,open=false,powered=false]",minX,minZ,maxX,maxZ);
        put(out,s.x,base+2,s.z+3,"minecraft:oak_door[facing=south,half=upper,hinge=left,open=false,powered=false]",minX,minZ,maxX,maxZ);
    }

    private static void mine(VerdenTerrain t, Location l, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Site s=land(t,l,72,9); if(s==null)return;
        int base=t.sample(s.x,s.z).surface+1;
        for(int z=Math.max(minZ,s.z-2);z<=Math.min(maxZ,s.z+18);z++){
            for(int dx=-3;dx<=3;dx++){
                int x=s.x+dx;
                if(Math.abs(dx)==3||z==s.z-2||z==s.z+18)put(out,x,base+1,z,"minecraft:stone_bricks",minX,minZ,maxX,maxZ);
                if(Math.abs(dx)==3){put(out,x,base+2,z,"minecraft:spruce_log",minX,minZ,maxX,maxZ);put(out,x,base+3,z,"minecraft:spruce_log",minX,minZ,maxX,maxZ);}
                if(dx==0)put(out,x,base,z,"minecraft:rail",minX,minZ,maxX,maxZ);
            }
            if((z-s.z)%4==0){put(out,s.x-2,base+4,z,"minecraft:spruce_log",minX,minZ,maxX,maxZ);put(out,s.x+2,base+4,z,"minecraft:spruce_log",minX,minZ,maxX,maxZ);}
        }
        put(out,s.x-5,base+1,s.z+3,"minecraft:chest",minX,minZ,maxX,maxZ);
        put(out,s.x+5,base+1,s.z+3,"minecraft:barrel",minX,minZ,maxX,maxZ);
        put(out,s.x,base+2,s.z-2,"minecraft:lantern",minX,minZ,maxX,maxZ);
    }

    private static void port(VerdenTerrain t, Location l, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Site s=shore(t,l,96); if(s==null)return;
        dock(t,s,16,"minecraft:dark_oak_planks",minX,minZ,maxX,maxZ,out);
        int bx=s.x-s.dx*9-s.dz*7,bz=s.z-s.dz*9+s.dx*7;
        cabin(t,bx,bz,9,7,"minecraft:dark_oak_planks","minecraft:dark_oak_log","minecraft:dark_oak_door",2,true,minX,minZ,maxX,maxZ,out);
        for(int i=-2;i<=2;i+=2){
            Column c=t.sample(s.x-s.dx*3-s.dz*i,s.z-s.dz*3+s.dx*i);
            put(out,s.x-s.dx*3-s.dz*i,c.surface+1,s.z-s.dz*3+s.dx*i,"minecraft:barrel",minX,minZ,maxX,maxZ);
        }
    }

    private static void ruin(VerdenTerrain t, Location l, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Site s=land(t,l,64,7); if(s==null)return;
        for(int side=-1;side<=1;side+=2)for(int i=-5;i<=5;i++){
            int x=s.x+i,z=s.z+side*5;
            int h=2+Math.floorMod(i*i+side*7,4);
            for(int y=1;y<=h;y++)if(Math.abs(i)>1||y!=1)put(out,x,surface(t,x,z)+y,z,(i%2==0)?"minecraft:cracked_stone_bricks":"minecraft:mossy_stone_bricks",minX,minZ,maxX,maxZ);
        }
        for(int y=1;y<=7;y++)put(out,s.x,surface(t,s.x,s.z)+y,s.z,"minecraft:chiseled_stone_bricks",minX,minZ,maxX,maxZ);
        put(out,s.x+2,surface(t,s.x+2,s.z)+1,s.z,"minecraft:lantern",minX,minZ,maxX,maxZ);
        put(out,s.x-2,surface(t,s.x-2,s.z)+1,s.z,"minecraft:dead_bush",minX,minZ,maxX,maxZ);
    }

    private static void goblinCamp(VerdenTerrain t, Location l, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Site s=land(t,l,64,7); if(s==null)return;
        hut(t,s.x-7,s.z-4,"minecraft:dark_oak_planks","minecraft:mushroom_stem",minX,minZ,maxX,maxZ,out);
        hut(t,s.x+7,s.z-4,"minecraft:dark_oak_planks","minecraft:red_mushroom_block",minX,minZ,maxX,maxZ,out);
        hut(t,s.x,s.z+8,"minecraft:jungle_planks","minecraft:brown_mushroom_block",minX,minZ,maxX,maxZ,out);
        put(out,s.x,surface(t,s.x,s.z)+1,s.z,"minecraft:campfire",minX,minZ,maxX,maxZ);
        put(out,s.x+3,surface(t,s.x+3,s.z)+1,s.z,"minecraft:lantern",minX,minZ,maxX,maxZ);
    }

    private static void hut(VerdenTerrain t,int cx,int cz,String wood,String roof,int minX,int minZ,int maxX,int maxZ,Trees.Sink out){
        for(int dx=-2;dx<=2;dx++)for(int dz=-2;dz<=2;dz++){
            int x=cx+dx,z=cz+dz,y=surface(t,x,z)+1;
            put(out,x,y,z,wood,minX,minZ,maxX,maxZ);
            if(Math.abs(dx)==2||Math.abs(dz)==2)put(out,x,y+1,z,wood,minX,minZ,maxX,maxZ);
            put(out,x,y+3,z,roof,minX,minZ,maxX,maxZ);
        }
    }

    private static void prison(VerdenTerrain t, Location l, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Site s=land(t,l,72,6); if(s==null)return;
        int base=t.sample(s.x,s.z).surface+1;
        for(int x=Math.max(minX,s.x-9);x<=Math.min(maxX,s.x+9);x++)for(int z=Math.max(minZ,s.z-9);z<=Math.min(maxZ,s.z+9);z++){
            if(Math.abs(x-s.x)==9||Math.abs(z-s.z)==9){
                for(int y=1;y<=4;y++)put(out,x,base+y,z,"minecraft:stone_bricks",minX,minZ,maxX,maxZ);
                if((x-s.x)%4==0&&(z-s.z)%4==0)put(out,x,base+5,z,"minecraft:stone_brick_wall",minX,minZ,maxX,maxZ);
            }
        }
        for(int dx=-7;dx<=7;dx+=14)for(int dz=-7;dz<=7;dz+=14){
            for(int y=1;y<=8;y++)put(out,s.x+dx,base+y,s.z+dz,"minecraft:deepslate_bricks",minX,minZ,maxX,maxZ);
            put(out,s.x+dx,base+9,s.z+dz,"minecraft:lantern",minX,minZ,maxX,maxZ);
        }
        for(int x=-2;x<=2;x++)for(int y=1;y<=3;y++)put(out,s.x+x,base+y,s.z-9,"minecraft:iron_bars",minX,minZ,maxX,maxZ);
    }

    private static void arena(VerdenTerrain t, Location l, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Site s=land(t,l,72,5); if(s==null)return;
        int base=t.sample(s.x,s.z).surface+1;
        for(int x=Math.max(minX,s.x-11);x<=Math.min(maxX,s.x+11);x++)for(int z=Math.max(minZ,s.z-11);z<=Math.min(maxZ,s.z+11);z++){
            double d=Math.hypot(x-s.x,z-s.z);
            if(d>=9&&d<=10.5){
                put(out,x,base,z,"minecraft:stone_bricks",minX,minZ,maxX,maxZ);
                put(out,x,base+1,z,"minecraft:stone_brick_wall",minX,minZ,maxX,maxZ);
                if(d>9.8)put(out,x,base+2,z,"minecraft:oak_stairs[facing=north,half=bottom,shape=straight,waterlogged=false]",minX,minZ,maxX,maxZ);
            }
        }
        for(int a=0;a<4;a++){
            int x=s.x+(a==0?0:a==1?10:a==2?0:-10);
            int z=s.z+(a==0?-10:a==1?0:a==2?10:0);
            put(out,x,base+1,z,"minecraft:lantern",minX,minZ,maxX,maxZ);
            put(out,x,base+2,z,"minecraft:oak_fence",minX,minZ,maxX,maxZ);
        }
    }

    private static void pillars(VerdenTerrain t, Location l, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Site s=water(t,l,64); if(s==null)return;
        for(int dx=-12;dx<=12;dx+=12){
            int x=s.x+dx,z=s.z+(dx==0?8:0);
            Column c=t.sample(x,z); if(!c.sea&&!c.hasWater())continue;
            int y=c.water+1;
            for(int h=0;h<8;h++)put(out,x,y+h,z,h==7?"minecraft:sea_lantern":"minecraft:prismarine_bricks",minX,minZ,maxX,maxZ);
            put(out,x+1,y+2,z,"minecraft:tube_coral_block",minX,minZ,maxX,maxZ);
        }
    }

    private static void fortress(VerdenTerrain t, Location l, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Site s=land(t,l,72,7); if(s==null)return;
        int base=t.sample(s.x,s.z).surface+1;
        for(int x=Math.max(minX,s.x-14);x<=Math.min(maxX,s.x+14);x++){
            boolean gate=Math.abs(x-s.x)<=2;
            for(int y=1;y<=5;y++)if(!gate||y>=4)put(out,x,base+y,s.z+7,"minecraft:stone_bricks",minX,minZ,maxX,maxZ);
            if(x%3==0)put(out,x,base+6,s.z+7,"minecraft:stone_brick_wall",minX,minZ,maxX,maxZ);
        }
        towerAt(t,s.x-14,s.z+7,8,"minecraft:stone_bricks",minX,minZ,maxX,maxZ,out);
        towerAt(t,s.x+14,s.z+7,8,"minecraft:stone_bricks",minX,minZ,maxX,maxZ,out);
        path(t,s.x,s.z+10,s.x,s.z+22,minX,minZ,maxX,maxZ,out);
    }

    private static void towerAt(VerdenTerrain t,int x,int z,int height,String block,int minX,int minZ,int maxX,int maxZ,Trees.Sink out){
        Column site=t.sample(x,z); if(site.sea||site.hasWater()) return;
        int base=site.surface+1;
        for(int dx=-2;dx<=2;dx++)for(int dz=-2;dz<=2;dz++)for(int y=1;y<=height;y++)
            if(Math.abs(dx)==2||Math.abs(dz)==2)put(out,x+dx,base+y,z+dz,block,minX,minZ,maxX,maxZ);
        put(out,x,base+height+1,z,"minecraft:lantern",minX,minZ,maxX,maxZ);
    }

    private static void forest(VerdenTerrain t, Location l, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Site s=land(t,l,56,6); if(s==null)return;
        int y=surface(t,s.x,s.z)+1;
        put(out,s.x,y,s.z,"minecraft:campfire",minX,minZ,maxX,maxZ);
        for(int dx=-3;dx<=3;dx+=6){
            put(out,s.x+dx,y,s.z+2,"minecraft:oak_log[axis=x]",minX,minZ,maxX,maxZ);
            put(out,s.x+dx,y+2,s.z-3,"minecraft:lantern",minX,minZ,maxX,maxZ);
            put(out,s.x+dx,y+1,s.z-3,"minecraft:spruce_fence",minX,minZ,maxX,maxZ);
        }
        for(int dx=-2;dx<=2;dx++)for(int dz=-2;dz<=2;dz++)
            if(Math.abs(dx)+Math.abs(dz)<=3)put(out,s.x+dx,y+3,s.z+dz,"minecraft:brown_wool",minX,minZ,maxX,maxZ);
        // Núcleo habitado de manejo florestal: adaptação de gameplay, não uma nova cidade canônica.
        cabin(t,s.x-12,s.z+13,7,7,"minecraft:spruce_planks","minecraft:spruce_log","minecraft:spruce_door",1,false,minX,minZ,maxX,maxZ,out);
        cabin(t,s.x+12,s.z+13,7,7,"minecraft:oak_planks","minecraft:oak_log","minecraft:oak_door",2,false,minX,minZ,maxX,maxZ,out);
        path(t,s.x,s.z+5,s.x-12,s.z+13,minX,minZ,maxX,maxZ,out);
        path(t,s.x,s.z+5,s.x+12,s.z+13,minX,minZ,maxX,maxZ,out);
        put(out,s.x+4,surface(t,s.x+4,s.z)+1,s.z,"minecraft:oak_sign",minX,minZ,maxX,maxZ);
    }

    private static void swamp(VerdenTerrain t, Location l, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Site s=land(t,l,64,9); if(s==null)return;
        int y=surface(t,s.x,s.z)+1;
        for(int i=0;i<=16;i++)for(int w=-1;w<=1;w++){
            int x=s.x+i,z=s.z+w;
            Column c=t.sample(x,z); int deck=c.hasWater()?c.water+1:c.surface+1;
            put(out,x,deck,z,"minecraft:mangrove_planks",minX,minZ,maxX,maxZ);
            if(w!=0&&i%3==0)put(out,x,deck+1,z,"minecraft:mangrove_fence",minX,minZ,maxX,maxZ);
        }
        for(int dx=-2;dx<=2;dx+=4)for(int dz=-2;dz<=2;dz+=4){
            put(out,s.x+dx,y+1,s.z+dz,"minecraft:mangrove_log",minX,minZ,maxX,maxZ);
            put(out,s.x+dx,y+2,s.z+dz,"minecraft:mangrove_log",minX,minZ,maxX,maxZ);
        }
        for(int dx=-3;dx<=3;dx++)for(int dz=-3;dz<=3;dz++)
            if(Math.abs(dx)==3||Math.abs(dz)==3)put(out,s.x+dx,y+3,s.z+dz,"minecraft:mangrove_planks",minX,minZ,maxX,maxZ);
        put(out,s.x,y+3,s.z,"minecraft:lantern",minX,minZ,maxX,maxZ);
    }

    private static void desert(VerdenTerrain t, Location l, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Site s=land(t,l,72,5); if(s==null)return;
        well(t,s.x,s.z,minX,minZ,maxX,maxZ,out);
        int y=surface(t,s.x+10,s.z)+1;
        for(int dx=-3;dx<=3;dx++)for(int dz=-3;dz<=3;dz++){
            if(Math.abs(dx)==3||Math.abs(dz)==3)put(out,s.x+10+dx,y+1,s.z+dz,"minecraft:oak_fence",minX,minZ,maxX,maxZ);
            if(Math.abs(dx)+Math.abs(dz)<=4)put(out,s.x+10+dx,y+3,s.z+dz,"minecraft:orange_wool",minX,minZ,maxX,maxZ);
        }
        put(out,s.x+10,y,s.z,"minecraft:campfire",minX,minZ,maxX,maxZ);
        put(out,s.x-8,surface(t,s.x-8,s.z)+1,s.z,"minecraft:barrel",minX,minZ,maxX,maxZ);
        put(out,s.x-12,surface(t,s.x-12,s.z)+1,s.z+4,"minecraft:cactus",minX,minZ,maxX,maxZ);
    }

    private static void tundra(VerdenTerrain t, Location l, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Site s=land(t,l,72,8); if(s==null)return;
        cabin(t,s.x,s.z,9,7,"minecraft:spruce_planks","minecraft:spruce_log","minecraft:spruce_door",0,false,minX,minZ,maxX,maxZ,out);
        for(int dx=-12;dx<=12;dx+=12){
            int x=s.x+dx,z=s.z+8;
            put(out,x,surface(t,x,z)+1,z,"minecraft:stone_bricks",minX,minZ,maxX,maxZ);
            put(out,x,surface(t,x,z)+2,z,"minecraft:snow_block",minX,minZ,maxX,maxZ);
            put(out,x,surface(t,x,z)+3,z,"minecraft:lantern",minX,minZ,maxX,maxZ);
        }
    }

    private static void lake(VerdenTerrain t, Location l, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Site s=shore(t,l,96); if(s==null)return;
        dock(t,s,13,"minecraft:oak_planks",minX,minZ,maxX,maxZ,out);
        int bx=s.x-s.dx*8-s.dz*6,bz=s.z-s.dz*8+s.dx*6;
        cabin(t,bx,bz,7,7,"minecraft:oak_planks","minecraft:oak_log","minecraft:oak_door",1,true,minX,minZ,maxX,maxZ,out);
        put(out,bx+3,surface(t,bx+3,bz)+1,bz,"minecraft:barrel",minX,minZ,maxX,maxZ);
    }

    private static void field(VerdenTerrain t, Location l, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Site s=land(t,l,64,4); if(s==null)return;
        cabin(t,s.x-9,s.z+4,9,7,"minecraft:oak_planks","minecraft:oak_log","minecraft:oak_door",2,true,minX,minZ,maxX,maxZ,out);
        int base=surface(t,s.x+10,s.z)+1;
        for(int y=1;y<=10;y++){
            put(out,s.x+10,base+y,s.z,"minecraft:spruce_log[axis=y]",minX,minZ,maxX,maxZ);
            if(y<=7){put(out,s.x+9,base+y,s.z,"minecraft:spruce_planks",minX,minZ,maxX,maxZ);put(out,s.x+11,base+y,s.z,"minecraft:spruce_planks",minX,minZ,maxX,maxZ);}
        }
        for(int d=-4;d<=4;d+=4){
            put(out,s.x+10+d,base+8,s.z,"minecraft:white_wool",minX,minZ,maxX,maxZ);
            put(out,s.x+10,base+8,s.z+d,"minecraft:white_wool",minX,minZ,maxX,maxZ);
        }
        for(int x=-7;x<=7;x++)put(out,s.x+x,surface(t,s.x+x,s.z+12)+1,s.z+12,"minecraft:oak_fence",minX,minZ,maxX,maxZ);
    }

    private static void cave(VerdenTerrain t, Location l, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Site s=land(t,l,72,9); if(s==null)return;
        int base=surface(t,s.x,s.z)+1;
        for(int dx=-3;dx<=3;dx++){
            put(out,s.x+dx,base,s.z,"minecraft:cobblestone",minX,minZ,maxX,maxZ);
            put(out,s.x+dx,base+4,s.z,"minecraft:stone_bricks",minX,minZ,maxX,maxZ);
        }
        for(int y=1;y<=4;y++){
            put(out,s.x-3,base+y,s.z,"minecraft:spruce_log[axis=y]",minX,minZ,maxX,maxZ);
            put(out,s.x+3,base+y,s.z,"minecraft:spruce_log[axis=y]",minX,minZ,maxX,maxZ);
        }
        for(int z=1;z<=14;z++)put(out,s.x,base+1,s.z+z,"minecraft:rail",minX,minZ,maxX,maxZ);
        put(out,s.x-5,base+1,s.z+2,"minecraft:lantern",minX,minZ,maxX,maxZ);
        put(out,s.x+5,base+1,s.z+2,"minecraft:chest",minX,minZ,maxX,maxZ);
    }

    private static void mountain(VerdenTerrain t, Location l, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Site s=land(t,l,96,12); if(s==null)return;
        int base=surface(t,s.x,s.z)+1;
        for(int dx=-4;dx<=4;dx++)for(int dz=-4;dz<=4;dz++)
            if(Math.abs(dx)==4||Math.abs(dz)==4)put(out,s.x+dx,base,s.z+dz,"minecraft:stone_bricks",minX,minZ,maxX,maxZ);
        for(int dx=-4;dx<=4;dx++)put(out,s.x+dx,base+1,s.z-4,"minecraft:stone_brick_wall",minX,minZ,maxX,maxZ);
        put(out,s.x,base+1,s.z,"minecraft:campfire",minX,minZ,maxX,maxZ);
        for(int i=0;i<3;i++){
            int x=s.x+(i-1)*9,z=s.z+12+i*4;
            for(int y=1;y<=3+i;y++)put(out,x,surface(t,x,z)+y,z,"minecraft:cobblestone",minX,minZ,maxX,maxZ);
            put(out,x,surface(t,x,z)+4+i,z,"minecraft:lantern",minX,minZ,maxX,maxZ);
        }
    }

    private static void island(VerdenTerrain t, Location l, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Site s=shore(t,l,96); if(s==null)s=land(t,l,72,8); if(s==null)return;
        if(s.dx!=0||s.dz!=0)dock(t,s,10,"minecraft:jungle_planks",minX,minZ,maxX,maxZ,out);
        ruin(t,l,minX,minZ,maxX,maxZ,out);
        towerAt(t,s.x+10,s.z+5,7,"minecraft:stone_bricks",minX,minZ,maxX,maxZ,out);
    }

    private static void islandCave(VerdenTerrain t, Location l, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Site s=shore(t,l,96); if(s==null)return;
        dock(t,s,9,"minecraft:spruce_planks",minX,minZ,maxX,maxZ,out);
        cave(t,l,minX,minZ,maxX,maxZ,out);
    }

    private static int surface(VerdenTerrain t,int x,int z){return t.sample(x,z).surface;}

    private static void put(Trees.Sink out,int x,int y,int z,String block,int minX,int minZ,int maxX,int maxZ){
        if(x>=minX&&x<=maxX&&z>=minZ&&z<=maxZ&&y>VerdenTerrain.MIN_Y&&y<VerdenTerrain.MAX_Y)out.set(x,y,z,block);
    }
}
