package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.player.IntroductionProgressState;
import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.entity.ResidentProfile;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Rua urbana temporária do prólogo isekai; não acrescenta geografia ao cânone de Verden. */
final class IntroductionCitySceneBuilder {
    private static final Map<UUID, Long> START_TICKS = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> LAST_CAR_Z = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> LAST_TRAFFIC_Z = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> LAST_PEDESTRIAN_A_Z = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> LAST_PEDESTRIAN_B_Z = new ConcurrentHashMap<>();
    private static final int[][] INTRO_CROWD_OFFSETS = {
            {-13, -21}, {-13, -14}, {-13, -7}, {-13, 0}, {-13, 7}, {-13, 14}, {-13, 21},
            {13, -21}, {13, -14}, {13, -7}, {13, 0}, {13, 7}, {13, 14}, {13, 21}
    };
    private IntroductionCitySceneBuilder() { }
    static BlockPos base(ServerPlayerEntity player) {
        int hash = player.getUuid().hashCode();
        int cx = Math.floorMod(hash, 16), cz = Math.floorMod(Integer.rotateLeft(hash, 11), 16);
        BlockPos spawn = player.getServerWorld().getSpawnPos();
        return new BlockPos(spawn.getX() + 900 + cx * 72,
                player.getServerWorld().getTopY() - 42, spawn.getZ() + 900 + cz * 72);
    }
    static void prepare(ServerPlayerEntity player, int stage) {
        ServerWorld world = player.getServerWorld();
        IntroductionProgressState state = IntroductionProgressState.get(world);
        BlockPos base = base(player);
        UUID playerId = player.getUuid();
        // A região só pode ser reivindicada quando está vazia. A posse persistida
        // permite reconstruir a cena após reconexão sem confundir seus próprios blocos
        // com construções que já existiam antes da introdução.
        boolean newlyClaimed = !state.ownsCityScene(playerId);
        if (newlyClaimed) {
            // Migração segura de introduções iniciadas antes do marcador persistente:
            // só reconhece a cena antiga se houver blocos da paleta e nenhum bloco
            // alheio ou block entity na região previamente reservada.
            boolean legacyScene = state.returnPoint(playerId) != null && isExistingScene(world, base);
            if (legacyScene) newlyClaimed = false;
            else if (!isRegionEmpty(world, base)) {
                player.sendMessage(Text.literal("A área reservada à cena inicial está ocupada; ela não será sobrescrita."), false);
                return;
            }
        }
        if (newlyClaimed) state.setCitySceneOwned(playerId, true);
        else if (!state.ownsCityScene(playerId)) state.setCitySceneOwned(playerId, true);
        if (state.returnPoint(playerId) == null) state.setReturnPoint(playerId,
                new IntroductionProgressState.ReturnPoint(player.getX(), player.getY(), player.getZ(),
                        player.getYaw(), player.getPitch()));
        buildStreet(world, base, stage, newlyClaimed, playerId);
        if (stage == 0) {
            START_TICKS.put(player.getUuid(), world.getTime());
            LAST_CAR_Z.put(player.getUuid(), -12);
            LAST_TRAFFIC_Z.put(player.getUuid(), 20);
            LAST_PEDESTRIAN_A_Z.put(player.getUuid(), -6);
            LAST_PEDESTRIAN_B_Z.put(player.getUuid(), 6);
        }
        player.teleport(world, base.getX() + .5, base.getY() + 1.0, base.getZ() + 19.5, 180.0F, 4.0F);
        player.setVelocity(0, 0, 0);
        player.velocityModified = true;
    }
    static void tick(ServerPlayerEntity player) {
        UUID id = player.getUuid();
        Long start = START_TICKS.get(id);
        if (start == null || player.getServerWorld().getTime() % 3 != 0) return;
        long elapsed = Math.max(0, player.getServerWorld().getTime() - start);
        int nextZ = -12 + (int)Math.min(30, elapsed / 2);
        Integer previous = LAST_CAR_Z.get(id);
        if (previous != null && previous != nextZ) {
            clearCar(player.getServerWorld(), base(player), previous);
            buildCar(player.getServerWorld(), base(player), nextZ);
            LAST_CAR_Z.put(id, nextZ);
        }
        int nextTrafficZ = 20 - (int)Math.min(32, elapsed / 2);
        Integer previousTrafficZ = LAST_TRAFFIC_Z.get(id);
        if (previousTrafficZ != null && previousTrafficZ != nextTrafficZ) {
            clearCarAt(player.getServerWorld(), base(player), 4, previousTrafficZ);
            buildTrafficCar(player.getServerWorld(), base(player), nextTrafficZ);
            LAST_TRAFFIC_Z.put(id, nextTrafficZ);
        }
        // Pedestres percorrem as calçadas em ritmos diferentes. A atualização
        // discreta mantém a cena leve e determinística, sem entidades ou IA globais.
        if (elapsed % 9 == 0) {
            int nextA = -6 + (int)((elapsed / 9) % 13);
            int nextB = 6 - (int)((elapsed / 9) % 13);
            Integer oldA = LAST_PEDESTRIAN_A_Z.get(id);
            Integer oldB = LAST_PEDESTRIAN_B_Z.get(id);
            if (oldA != null && oldA != nextA) clearPedestrian(player.getServerWorld(), base(player), -10, oldA);
            if (oldB != null && oldB != nextB) clearPedestrian(player.getServerWorld(), base(player), 10, oldB);
            buildPedestrian(player.getServerWorld(), base(player), -10, nextA, (int)(elapsed / 9));
            buildPedestrian(player.getServerWorld(), base(player), 10, nextB, (int)(elapsed / 9) + 1);
            LAST_PEDESTRIAN_A_Z.put(id, nextA);
            LAST_PEDESTRIAN_B_Z.put(id, nextB);
        }
    }
    static void clear(ServerPlayerEntity player) {
        UUID playerId = player.getUuid();
        START_TICKS.remove(playerId);
        LAST_CAR_Z.remove(playerId);
        LAST_TRAFFIC_Z.remove(playerId);
        LAST_PEDESTRIAN_A_Z.remove(playerId);
        LAST_PEDESTRIAN_B_Z.remove(playerId);
        IntroductionProgressState state = IntroductionProgressState.get(player.getServerWorld());
        if (!state.ownsCityScene(playerId)) return;
        clearIntroductionCrowd(player.getServerWorld(), base(player), playerId);
        clear(player.getServerWorld(), base(player));
        state.setCitySceneOwned(playerId, false);
    }

    private static boolean isExistingScene(ServerWorld world, BlockPos base) {
        boolean foundSceneBlock = false;
        for (int x = -27; x <= 27; x++) for (int z = -26; z <= 26; z++)
            for (int y = 0; y <= 22; y++) {
                BlockPos pos = base.add(x, y, z);
                if (world.getBlockEntity(pos) != null) return false;
                var block = world.getBlockState(pos).getBlock();
                if (block == Blocks.AIR) continue;
                if (!isSceneBlock(block)) return false;
                foundSceneBlock = true;
            }
        return foundSceneBlock;
    }

    private static boolean isRegionEmpty(ServerWorld world, BlockPos base) {
        for (int x = -27; x <= 27; x++) for (int z = -26; z <= 26; z++)
            for (int y = 0; y <= 22; y++) {
                BlockPos pos = base.add(x, y, z);
                if (!world.getBlockState(pos).isAir() || world.getBlockEntity(pos) != null) return false;
            }
        return true;
    }
    private static void put(ServerWorld w, BlockPos b, int x, int y, int z, Block s) {
        BlockPos pos = b.add(x,y,z);
        if (w.getBlockEntity(pos) != null) return;
        Block current = w.getBlockState(pos).getBlock();
        if (current != Blocks.AIR && !isSceneBlock(current)) return;
        w.setBlockState(pos, s.getDefaultState(), Block.NOTIFY_ALL);
    }
    private static void fill(ServerWorld w, BlockPos b, int x1, int x2, int y, int z1, int z2, Block s) {
        for (int x=x1;x<=x2;x++) for (int z=z1;z<=z2;z++) put(w,b,x,y,z,s);
    }
    private static void building(ServerWorld w, BlockPos b, int x1, int x2, int z1, int z2,
                                 int h, Block facade, Block glass) {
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
    private static void buildStreet(ServerWorld w, BlockPos b, int stage, boolean newlyClaimed, UUID owner) {
        if (newlyClaimed) clear(w,b);
        else clearDynamicElements(w,b);
        fill(w,b,-25,25,0,-24,24,Blocks.GRAY_CONCRETE);
        fill(w,b,-25,-8,1,-24,24,Blocks.LIGHT_GRAY_CONCRETE);
        fill(w,b,8,25,1,-24,24,Blocks.LIGHT_GRAY_CONCRETE);
        fill(w,b,-8,-7,1,-24,24,Blocks.STONE);
        fill(w,b,7,8,1,-24,24,Blocks.STONE);
        for(int x=-6;x<=6;x+=2) fill(w,b,x,x+1,1,2,5,Blocks.WHITE_CONCRETE);
        for(int z=-22;z<=22;z+=7) fill(w,b,-1,1,1,z,z+3,Blocks.WHITE_CONCRETE);
        building(w,b,-25,-16,-22,-7,13,Blocks.GRAY_CONCRETE,Blocks.CYAN_STAINED_GLASS);
        building(w,b,-25,-16,3,18,9,Blocks.BRICKS,Blocks.LIGHT_BLUE_STAINED_GLASS);
        building(w,b,16,25,-20,-5,16,Blocks.WHITE_CONCRETE,Blocks.BLUE_STAINED_GLASS);
        building(w,b,16,25,2,20,11,Blocks.TERRACOTTA,Blocks.ORANGE_STAINED_GLASS);
        fill(w,b,-20,-15,2,-7,-7,Blocks.GLASS);
        fill(w,b,15,20,2,-5,-5,Blocks.GLASS);
        for(int x:new int[]{-10,10}) for(int z:new int[]{-18,18}) {
            fill(w,b,x-1,x+1,1,z-1,z+1,Blocks.SMOOTH_STONE);
            put(w,b,x,2,z,Blocks.OAK_LOG); put(w,b,x,3,z,Blocks.OAK_LOG);
            fill(w,b,x-2,x+2,4,z-2,z+2,Blocks.OAK_LEAVES);
            fill(w,b,x-1,x+1,5,z-1,z+1,Blocks.OAK_LEAVES);
        }
        for(int x:new int[]{-9,9}) for(int z:new int[]{-19,-1,17}) {
            put(w,b,x,2,z,Blocks.IRON_BLOCK); put(w,b,x,3,z,Blocks.IRON_BARS);
            put(w,b,x,4,z,Blocks.IRON_BARS); put(w,b,x,5,z,Blocks.SEA_LANTERN);
        }
        buildCar(w,b,stage == 0 ? -12 : 16);
        // Tráfego secundário em faixa paralela, seguindo no sentido oposto.
        // A separação lateral evita cruzar o veículo principal durante a cena.
        buildTrafficCar(w,b,stage == 0 ? 20 : -14);
        if (stage == 0) {
            // Figurantes distribuidos pelas duas calçadas deixam a rua movimentada,
            // sem bloquear as faixas dos veículos nem o trajeto dos atores.
            buildStreetCrowd(w, b);
            buildPedestrian(w, b, -10, -6, 0);
            buildPedestrian(w, b, 10, 6, 1);
        }
        // Figura anônima em escala Minecraft. No segundo quadro, aparece caída
        // após o impacto, sem ferimentos gráficos nem identidade pré-definida.
        if(stage==0) {
            put(w,b,-4,3,2,Blocks.TERRACOTTA);
            put(w,b,-4,2,2,Blocks.BLUE_CONCRETE);
            put(w,b,-4,1,1,Blocks.BLACK_CONCRETE);
            put(w,b,-4,1,3,Blocks.BLACK_CONCRETE);
            put(w,b,-5,2,2,Blocks.BLUE_CONCRETE);
            put(w,b,-3,2,2,Blocks.BLUE_CONCRETE);
        } else {
            put(w,b,-7,1,5,Blocks.TERRACOTTA);
            put(w,b,-6,1,5,Blocks.BLUE_CONCRETE);
            put(w,b,-5,1,5,Blocks.BLUE_CONCRETE);
            put(w,b,-4,1,5,Blocks.BLACK_CONCRETE);
            put(w,b,-3,1,5,Blocks.BLACK_CONCRETE);
        }
        // A composição permanece limpa e legível: o veículo e a figura contam a ação.
    }
    private static void clearDynamicElements(ServerWorld w, BlockPos b) {
        // Não apaga a rua inteira ao reconectar ou trocar de estágio: remove
        // apenas a faixa possível do veículo e a figura usada nos dois quadros.
        for (int carZ = -12; carZ <= 18; carZ++) clearCar(w, b, carZ);
        for (int carZ = -12; carZ <= 20; carZ++) clearCarAt(w, b, 5, carZ);
        clearStreetCrowd(w, b);
        for (int x = -7; x <= -3; x++) for (int y = 1; y <= 3; y++)
            for (int z = 1; z <= 5; z++) {
                BlockPos pos = b.add(x, y, z);
                if (w.getBlockEntity(pos) != null) continue;
                Block block = w.getBlockState(pos).getBlock();
                if (block == Blocks.TERRACOTTA || block == Blocks.BLUE_CONCRETE
                        || block == Blocks.BLACK_CONCRETE) put(w, b, x, y, z, Blocks.AIR);
            }
    }
    private static Box introductionCrowdBounds(BlockPos base) {
        return new Box(base.getX() - 27, base.getY(), base.getZ() - 26,
                base.getX() + 28, base.getY() + 23, base.getZ() + 27);
    }

    private static void spawnIntroductionCrowd(ServerWorld world, BlockPos base, UUID owner) {
        boolean[] present = new boolean[INTRO_CROWD_OFFSETS.length];
        for (VerdenResidentEntity resident : world.getEntitiesByType(VerdenWorldMod.RESIDENT,
                introductionCrowdBounds(base),
                candidate -> owner.equals(candidate.getIntroductionCrowdOwner()))) {
            int slot = resident.getIntroductionCrowdSlot();
            if (slot >= 0 && slot < present.length) present[slot] = true;
        }

        for (int slot = 0; slot < INTRO_CROWD_OFFSETS.length; slot++) {
            if (present[slot]) continue;
            int x = INTRO_CROWD_OFFSETS[slot][0];
            int z = INTRO_CROWD_OFFSETS[slot][1];
            int worldX = base.getX() + x;
            int worldZ = base.getZ() + z;
            if (!world.getChunkManager().isChunkLoaded(worldX >> 4, worldZ >> 4)) continue;

            BlockPos feet = base.add(x, 2, z);
            BlockPos head = feet.up();
            BlockPos floor = feet.down();
            if (!world.getBlockState(feet).isAir() || !world.getBlockState(head).isAir()) continue;
            if (!ResidentPopulationService.isSafeResidentGround(world, floor)) continue;
            if (!world.getFluidState(feet).isEmpty() || !world.getFluidState(head).isEmpty()) continue;

            VerdenResidentEntity resident = VerdenWorldMod.RESIDENT.create(world);
            if (resident == null) continue;
            resident.assignIntroductionCrowd(owner, feet, slot,
                    ResidentProfile.ambientLocal("introduction-city", slot));
            resident.refreshPositionAndAngles(worldX + 0.5, feet.getY(), worldZ + 0.5,
                    (slot * 47.0F) % 360.0F, 0.0F);
            if (!world.isSpaceEmpty(resident) || !world.spawnEntity(resident)) resident.discard();
        }
    }

    private static void clearIntroductionCrowd(ServerWorld world, BlockPos base, UUID owner) {
        for (VerdenResidentEntity resident : world.getEntitiesByType(VerdenWorldMod.RESIDENT,
                introductionCrowdBounds(base),
                candidate -> owner.equals(candidate.getIntroductionCrowdOwner()))) {
            resident.discard();
        }
    }

    private static void buildStreetCrowd(ServerWorld w, BlockPos b) {
        int[][] people = {
                {-10, -22}, {-10, -13}, {-10, 13}, {-10, 22},
                {10, -22}, {10, -13}, {10, 13}, {10, 22},
                {-14, -22}, {-14, -13}, {-14, 13}, {-14, 22},
                {14, -22}, {14, -13}, {14, 13}, {14, 22}
        };
        for (int i = 0; i < people.length; i++)
            buildPedestrian(w, b, people[i][0], people[i][1], i + 2);
    }

    private static void clearStreetCrowd(ServerWorld w, BlockPos b) {
        int[][] people = {
                {-10, -22}, {-10, -13}, {-10, 13}, {-10, 22},
                {10, -22}, {10, -13}, {10, 13}, {10, 22},
                {-14, -22}, {-14, -13}, {-14, 13}, {-14, 22},
                {14, -22}, {14, -13}, {14, 13}, {14, 22}
        };
        for (int[] person : people) clearPedestrian(w, b, person[0], person[1]);
    }

    private static void buildPedestrian(ServerWorld w, BlockPos b, int x, int z, int gait) {
        Block[] shirts = {Blocks.CYAN_CONCRETE, Blocks.LIME_CONCRETE, Blocks.YELLOW_CONCRETE,
                Blocks.ORANGE_CONCRETE, Blocks.PURPLE_CONCRETE};
        Block shirt = shirts[Math.floorMod(gait, shirts.length)];
        Block head = Blocks.TERRACOTTA;
        Block trousers = Blocks.GRAY_CONCRETE;
        int armSwing = (gait & 1) == 0 ? 1 : -1;
        put(w, b, x, 4, z, head);
        put(w, b, x, 3, z, shirt);
        put(w, b, x - 1, 3, z, shirt);
        put(w, b, x + 1, 3, z, shirt);
        put(w, b, x - 1, 2, z + armSwing, trousers);
        put(w, b, x + 1, 2, z - armSwing, trousers);
        put(w, b, x - 1, 1, z - armSwing, Blocks.BLACK_CONCRETE);
        put(w, b, x + 1, 1, z + armSwing, Blocks.BLACK_CONCRETE);
    }

    private static void clearPedestrian(ServerWorld w, BlockPos b, int x, int z) {
        for (int dx = -1; dx <= 1; dx++) for (int y = 1; y <= 4; y++)
            for (int dz = -1; dz <= 1; dz++) {
                BlockPos pos = b.add(x + dx, y, z + dz);
                if (w.getBlockEntity(pos) != null) continue;
                Block block = w.getBlockState(pos).getBlock();
                if (block == Blocks.TERRACOTTA || block == Blocks.CYAN_CONCRETE
                        || block == Blocks.LIME_CONCRETE || block == Blocks.YELLOW_CONCRETE
                        || block == Blocks.ORANGE_CONCRETE || block == Blocks.PURPLE_CONCRETE
                        || block == Blocks.GRAY_CONCRETE || block == Blocks.BLACK_CONCRETE) {
                    w.setBlockState(pos, Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL);
                }
            }
    }

    private static void buildCar(ServerWorld w, BlockPos b, int carZ) {
        buildCarAt(w, b, 0, carZ, Blocks.RED_CONCRETE,
                Blocks.RED_STAINED_GLASS, Blocks.YELLOW_CONCRETE);
    }
    private static void buildTrafficCar(ServerWorld w, BlockPos b, int carZ) {
        buildCarAt(w, b, 5, carZ, Blocks.LIGHT_GRAY_CONCRETE,
                Blocks.BLUE_STAINED_GLASS, Blocks.SEA_LANTERN);
    }
    private static void buildCarAt(ServerWorld w, BlockPos b, int centerX, int carZ,
                                   Block body, Block windows, Block headlights) {
        fill(w,b,centerX-2,centerX+2,1,carZ-3,carZ+3,Blocks.BLACK_CONCRETE);
        fill(w,b,centerX-2,centerX+2,2,carZ-2,carZ+2,body);
        fill(w,b,centerX-1,centerX+1,3,carZ-1,carZ+1,windows);
        for(int x:new int[]{centerX-2,centerX+2})
            for(int z:new int[]{carZ-2,carZ+2}) put(w,b,x,1,z,Blocks.BLACK_CONCRETE);
        fill(w,b,centerX-1,centerX+1,2,carZ+3,carZ+3,headlights);
        fill(w,b,centerX-1,centerX+1,2,carZ-3,carZ-3,Blocks.REDSTONE_BLOCK);
    }
    private static void clearCar(ServerWorld w, BlockPos b, int carZ) {
        clearCarAt(w, b, 0, carZ);
    }
    private static void clearCarAt(ServerWorld w, BlockPos b, int centerX, int carZ) {
        // Remove apenas os blocos pertencentes ao veículo. Faixas da rua,
        // block entities e construções de terceiros permanecem intactas.
        for (int x = centerX - 2; x <= centerX + 2; x++)
            for (int z = carZ - 3; z <= carZ + 3; z++)
                for (int y = 1; y <= 3; y++) {
                    BlockPos pos = b.add(x, y, z);
                    if (w.getBlockEntity(pos) != null) continue;
                    Block block = w.getBlockState(pos).getBlock();
                    if (block == Blocks.BLACK_CONCRETE || block == Blocks.RED_CONCRETE
                            || block == Blocks.RED_STAINED_GLASS || block == Blocks.YELLOW_CONCRETE
                            || block == Blocks.REDSTONE_BLOCK || block == Blocks.LIGHT_GRAY_CONCRETE
                            || block == Blocks.BLUE_STAINED_GLASS || block == Blocks.SEA_LANTERN) {
                        w.setBlockState(pos, Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL);
                    }
                }
    }
    private static void clear(ServerWorld w, BlockPos b) {
        for(int x=-27;x<=27;x++) for(int z=-26;z<=26;z++) for(int y=0;y<=22;y++) {
            BlockPos pos = b.add(x,y,z);
            if (w.getBlockEntity(pos) != null) continue;
            var current = w.getBlockState(pos);
            if (isSceneBlock(current.getBlock())) {
                w.setBlockState(pos,Blocks.AIR.getDefaultState(),Block.NOTIFY_ALL);
            }
        }
    }

    private static boolean isSceneBlock(Block block) {
        return block == Blocks.GRAY_CONCRETE || block == Blocks.LIGHT_GRAY_CONCRETE
                || block == Blocks.STONE || block == Blocks.WHITE_CONCRETE
                || block == Blocks.BRICKS || block == Blocks.CYAN_STAINED_GLASS
                || block == Blocks.LIGHT_BLUE_STAINED_GLASS || block == Blocks.SMOOTH_STONE
                || block == Blocks.GLASS || block == Blocks.OAK_LOG || block == Blocks.OAK_LEAVES
                || block == Blocks.IRON_BLOCK || block == Blocks.IRON_BARS || block == Blocks.SEA_LANTERN
                || block == Blocks.TERRACOTTA || block == Blocks.BLUE_CONCRETE
                || block == Blocks.BLACK_CONCRETE || block == Blocks.RED_CONCRETE
                || block == Blocks.RED_STAINED_GLASS || block == Blocks.YELLOW_CONCRETE
                || block == Blocks.REDSTONE_BLOCK || block == Blocks.LIME_CONCRETE
                || block == Blocks.CYAN_CONCRETE || block == Blocks.ORANGE_CONCRETE
                || block == Blocks.PURPLE_CONCRETE || block == Blocks.YELLOW_CONCRETE;
    }
}