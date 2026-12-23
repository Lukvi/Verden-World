package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.player.IntroductionProgressState;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

/** Rua urbana temporária do prólogo isekai; não acrescenta geografia ao cânone de Verden. */
final class IntroductionCitySceneBuilder {
    private IntroductionCitySceneBuilder() { }
    private static BlockPos base(ServerPlayerEntity player) {
        int hash = player.getUuid().hashCode();
        int cx = Math.floorMod(hash, 16), cz = Math.floorMod(Integer.rotateLeft(hash, 11), 16);
        BlockPos spawn = player.getServerWorld().getSpawnPos();
        return new BlockPos(spawn.getX() + 900 + cx * 72,
                player.getServerWorld().getTopY() - 42, spawn.getZ() + 900 + cz * 72);
    }
    static void prepare(ServerPlayerEntity player, int stage) {
        ServerWorld world = player.getServerWorld();
        IntroductionProgressState state = IntroductionProgressState.get(world);
        if (state.returnPoint(player.getUuid()) == null) state.setReturnPoint(player.getUuid(),
                new IntroductionProgressState.ReturnPoint(player.getX(), player.getY(), player.getZ(),
                        player.getYaw(), player.getPitch()));
        BlockPos base = base(player);
        buildStreet(world, base, stage);
        player.teleport(world, base.getX() + .5, base.getY() + 2.0, base.getZ() + 19.5, 180.0F, 4.0F);
        player.setVelocity(0, 0, 0);
        player.velocityModified = true;
    }
    static void clear(ServerPlayerEntity player) { clear(player.getServerWorld(), base(player)); }
    private static void put(ServerWorld w, BlockPos b, int x, int y, int z, BlockState s) {
        w.setBlockState(b.add(x,y,z), s, Block.NOTIFY_ALL);
    }
    private static void fill(ServerWorld w, BlockPos b, int x1, int x2, int y, int z1, int z2, BlockState s) {
        for (int x=x1;x<=x2;x++) for (int z=z1;z<=z2;z++) put(w,b,x,y,z,s);
    }
    private static void building(ServerWorld w, BlockPos b, int x1, int x2, int z1, int z2,
                                 int h, BlockState facade, BlockState glass) {
        for (int y=1;y<=h;y++) {
            for(int x=x1;x<=x2;x++){ put(w,b,x,y,z1,facade); put(w,b,x,y,z2,facade); }
            for(int z=z1;z<=z2;z++){ put(w,b,x1,y,z,facade); put(w,b,x2,y,z,facade); }
        }
        fill(w,b,x1+1,x2-1,h,z1+1,z2-1,Blocks.SMOOTH_STONE);
        for(int y=2;y<h-1;y+=3) {
            for(int x=x1+2;x<x2;x+=3){ put(w,b,x,y,z1,glass); put(w,b,x,y,z2,glass); }
            for(int z=z1+2;z<z2;z+=3){ put(w,b,x1,y,z,glass); put(w,b,x2,y,z,glass); }
        }
    }
    private static void buildStreet(ServerWorld w, BlockPos b, int stage) {
        clear(w,b);
        fill(w,b,-25,25,0,-24,24,Blocks.GRAY_CONCRETE);
        fill(w,b,-25,-8,1,-24,24,Blocks.LIGHT_GRAY_CONCRETE);
        fill(w,b,8,25,1,-24,24,Blocks.LIGHT_GRAY_CONCRETE);
        fill(w,b,-8,-7,1,-24,24,Blocks.STONE);
        fill(w,b,7,8,1,-24,24,Blocks.STONE);
        for(int x=-6;x<=6;x+=2) fill(w,b,x,x+1,1,2,5,Blocks.WHITE_CONCRETE);
        for(int z=-22;z<=22;z+=7) fill(w,b,-1,1,1,z,z+3,Blocks.WHITE_CONCRETE);
        building(w,b,-23,-12,-22,-7,13,Blocks.GRAY_CONCRETE,Blocks.CYAN_STAINED_GLASS);
        building(w,b,-23,-12,3,18,9,Blocks.BRICKS,Blocks.LIGHT_BLUE_STAINED_GLASS);
        building(w,b,12,23,-20,-5,16,Blocks.WHITE_CONCRETE,Blocks.BLUE_STAINED_GLASS);
        building(w,b,12,23,2,20,11,Blocks.TERRACOTTA,Blocks.ORANGE_STAINED_GLASS);
        fill(w,b,-20,-15,2,-7,-7,Blocks.GLASS);
        fill(w,b,15,20,2,-5,-5,Blocks.GLASS);
        for(int x:new int[]{-10,10}) for(int z:new int[]{-15,12}) {
            fill(w,b,x-1,x+1,1,z-1,z+1,Blocks.SMOOTH_STONE);
            put(w,b,x,2,z,Blocks.OAK_LOG); put(w,b,x,3,z,Blocks.OAK_LOG);
            fill(w,b,x-2,x+2,4,z-2,z+2,Blocks.OAK_LEAVES);
            fill(w,b,x-1,x+1,5,z-1,z+1,Blocks.OAK_LEAVES);
        }
        for(int x:new int[]{-9,9}) for(int z:new int[]{-19,-1,17}) {
            put(w,b,x,2,z,Blocks.IRON_BLOCK); put(w,b,x,3,z,Blocks.IRON_BARS);
            put(w,b,x,4,z,Blocks.IRON_BARS); put(w,b,x,5,z,Blocks.SEA_LANTERN);
        }
        int carZ = stage == 0 ? -12 : 4;
        fill(w,b,-2,2,2,carZ-3,carZ+3,Blocks.BLACK_CONCRETE);
        fill(w,b,-2,2,3,carZ-2,carZ+2,Blocks.RED_CONCRETE);
        fill(w,b,-1,1,4,carZ-1,carZ+1,Blocks.RED_STAINED_GLASS);
        for(int x:new int[]{-2,2}) for(int z:new int[]{carZ-2,carZ+2}) put(w,b,x,2,z,Blocks.BLACK_CONCRETE);
        fill(w,b,-1,1,3,carZ+3,carZ+3,Blocks.YELLOW_CONCRETE);
        fill(w,b,-1,1,3,carZ-3,carZ-3,Blocks.REDSTONE_BLOCK);
        // Figura anônima em escala Minecraft. No segundo quadro, aparece caída
        // após o impacto, sem ferimentos gráficos nem identidade pré-definida.
        if(stage==0) {
            put(w,b,-4,3,2,Blocks.TERRACOTTA);
            put(w,b,-4,2,2,Blocks.BLUE_CONCRETE);
            put(w,b,-4,1,2,Blocks.BLACK_CONCRETE);
            put(w,b,-5,2,2,Blocks.BLUE_CONCRETE);
            put(w,b,-3,2,2,Blocks.BLUE_CONCRETE);
        } else {
            put(w,b,-5,1,5,Blocks.TERRACOTTA);
            put(w,b,-4,1,5,Blocks.BLUE_CONCRETE);
            put(w,b,-3,1,5,Blocks.BLUE_CONCRETE);
            put(w,b,-2,1,5,Blocks.BLACK_CONCRETE);
            put(w,b,-1,1,5,Blocks.BLACK_CONCRETE);
        }
        if(stage==1) {
            fill(w,b,-6,6,2,6,6,Blocks.BLACK_CONCRETE);
            fill(w,b,-4,4,3,7,7,Blocks.GRAY_CONCRETE);
        }
    }
    private static void clear(ServerWorld w, BlockPos b) {
        for(int x=-27;x<=27;x++) for(int z=-26;z<=26;z++) for(int y=0;y<=22;y++)
            w.setBlockState(b.add(x,y,z),Blocks.AIR.getDefaultState(),Block.NOTIFY_ALL);
    }
}