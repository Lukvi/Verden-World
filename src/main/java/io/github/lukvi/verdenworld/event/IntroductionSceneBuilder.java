package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.entity.LysCinematicEntity;
import io.github.lukvi.verdenworld.player.IntroductionProgressState;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

/**
 * Monta a sala branca como cenário real de blocos Minecraft e posiciona a atriz 3D.
 * O cenário fica numa área elevada e reservada, fora da exploração normal do continente.
 */
final class IntroductionSceneBuilder {
    private IntroductionSceneBuilder() { }

    private static String tag(ServerPlayerEntity player) {
        return "verden_intro_lys_" + player.getUuid().toString().replace("-", "");
    }

    static BlockPos base(ServerPlayerEntity player) {
        int hash = player.getUuid().hashCode();
        int cellX = Math.floorMod(hash, 16);
        int cellZ = Math.floorMod(Integer.rotateLeft(hash, 11), 16);
        BlockPos spawn = player.getServerWorld().getSpawnPos();
        return new BlockPos(spawn.getX() + 256 + cellX * 24,
                player.getServerWorld().getTopY() - 42,
                spawn.getZ() + 256 + cellZ * 24);
    }

    static void prepare(ServerPlayerEntity player, int stage) {
        ServerWorld world = player.getServerWorld();
        IntroductionProgressState state = IntroductionProgressState.get(world);
        BlockPos base = base(player);
        java.util.UUID playerId = player.getUuid();
        // A sala só reivindica um volume vazio. Saves antigos são migrados
        // apenas quando o ponto de retorno existe e o volume contém exclusivamente
        // a paleta do salão, sem block entities ou blocos alheios.
        if (!state.ownsHallScene(playerId)) {
            boolean legacyScene = state.returnPoint(playerId) != null && isExistingHallScene(world, base);
            if (!legacyScene && !isHallRegionEmpty(world, base)) {
                player.sendMessage(Text.literal("A área reservada ao salão inicial está ocupada; ela não será sobrescrita."), false);
                return;
            }
            state.setHallSceneOwned(playerId, true);
        }
        if (state.returnPoint(playerId) == null) {
            state.setReturnPoint(playerId, new IntroductionProgressState.ReturnPoint(
                    player.getX(), player.getY(), player.getZ(), player.getYaw(), player.getPitch()));
        }

        buildHall(world, base);
        Box bounds = new Box(base.getX() - 12, base.getY() - 4, base.getZ() - 12,
                base.getX() + 12, base.getY() + 18, base.getZ() + 12);
        LysCinematicEntity lys = world.getEntitiesByClass(LysCinematicEntity.class, bounds,
                entity -> entity.getCommandTags().contains(tag(player))).stream().findFirst().orElse(null);
        if (lys == null) {
            lys = new LysCinematicEntity(VerdenWorldMod.LYS_CINEMATIC, world);
            lys.addCommandTag(tag(player));
            lys.refreshPositionAndAngles(base.getX() + 0.5, base.getY() + 1,
                    base.getZ() - 0.5, 0.0F, 0.0F);
            world.spawnEntity(lys);
        }
        player.teleport(world, base.getX() + 0.5, base.getY() + 1.0,
                base.getZ() + 3.0, 180.0F, -7.0F);
        player.setVelocity(0, 0, 0);
        player.velocityModified = true;
        act(lys, stage);
    }

    static void finish(ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        IntroductionProgressState state = IntroductionProgressState.get(world);
        IntroductionProgressState.ReturnPoint point = state.returnPoint(player.getUuid());

        // A limpeza do set não pode depender do ponto de retorno: esse dado pode
        // faltar após uma recuperação administrativa ou um save antigo/incompleto.
        // A área é reservada à introdução e deve ser liberada mesmo nesse caso.
        BlockPos base = base(player);
        Box bounds = new Box(base.getX() - 12, base.getY() - 4, base.getZ() - 12,
                base.getX() + 12, base.getY() + 18, base.getZ() + 12);
        world.getEntitiesByClass(LysCinematicEntity.class, bounds,
                entity -> entity.getCommandTags().contains(tag(player))).forEach(LysCinematicEntity::discard);
        if (state.ownsHallScene(player.getUuid())) {
            clearHall(world, base);
            state.setHallSceneOwned(player.getUuid(), false);
        }

        if (point != null) {
            player.teleport(world, point.x(), point.y(), point.z(), point.yaw(), point.pitch());
            state.setReturnPoint(player.getUuid(), null);
        }
    }

    private static void act(LysCinematicEntity lys, int stage) {
        switch (stage) {
            case 2 -> lys.playWelcome();
            case 3 -> lys.playSpeaking();
            case 4 -> lys.playExplanation();
            case 5 -> lys.playEmpathy();
            case 6 -> lys.playFarewell();
            default -> { }
        }
    }

    private static void set(ServerWorld world, BlockPos pos, net.minecraft.block.BlockState block) {
        if (world.getBlockEntity(pos) != null) return;
        var current = world.getBlockState(pos).getBlock();
        if (current != Blocks.AIR && current != Blocks.SMOOTH_QUARTZ && current != Blocks.QUARTZ_BLOCK
                && current != Blocks.QUARTZ_PILLAR && current != Blocks.WHITE_STAINED_GLASS
                && current != Blocks.SEA_LANTERN) return;
        world.setBlockState(pos, block, Block.NOTIFY_ALL);
    }

    private static boolean isExistingHallScene(ServerWorld world, BlockPos base) {
        boolean foundSceneBlock = false;
        for (int x = -8; x <= 8; x++) for (int z = -10; z <= 10; z++)
            for (int y = 0; y <= 12; y++) {
                BlockPos pos = base.add(x, y, z);
                if (world.getBlockEntity(pos) != null) return false;
                var block = world.getBlockState(pos).getBlock();
                if (block == Blocks.AIR) continue;
                if (block != Blocks.SMOOTH_QUARTZ && block != Blocks.QUARTZ_BLOCK
                        && block != Blocks.QUARTZ_PILLAR && block != Blocks.WHITE_STAINED_GLASS
                        && block != Blocks.SEA_LANTERN) return false;
                foundSceneBlock = true;
            }
        return foundSceneBlock;
    }

    private static boolean isHallRegionEmpty(ServerWorld world, BlockPos base) {
        for (int x = -8; x <= 8; x++) for (int z = -10; z <= 10; z++)
            for (int y = 0; y <= 12; y++) {
                BlockPos pos = base.add(x, y, z);
                if (!world.getBlockState(pos).isAir() || world.getBlockEntity(pos) != null) return false;
            }
        return true;
    }

    private static void clearHall(ServerWorld world, BlockPos base) {
        for (int x = -8; x <= 8; x++) for (int z = -10; z <= 10; z++) {
            for (int y = 0; y <= 12; y++) {
                BlockPos pos = base.add(x, y, z);
                // Preserva block entities e qualquer bloco que não pertença à
                // paleta construída pela cena, mesmo dentro da região reivindicada.
                if (world.getBlockEntity(pos) != null) continue;
                var current = world.getBlockState(pos);
                if (current.isOf(Blocks.SMOOTH_QUARTZ) || current.isOf(Blocks.QUARTZ_BLOCK)
                        || current.isOf(Blocks.QUARTZ_PILLAR) || current.isOf(Blocks.WHITE_STAINED_GLASS)
                        || current.isOf(Blocks.SEA_LANTERN)) {
                    world.setBlockState(pos, Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL);
                }
            }
        }
    }

    private static void buildHall(ServerWorld world, BlockPos base) {
        int bx = base.getX(), by = base.getY(), bz = base.getZ();
        var floor = Blocks.SMOOTH_QUARTZ.getDefaultState();
        var wall = Blocks.QUARTZ_BLOCK.getDefaultState();
        var pillar = Blocks.QUARTZ_PILLAR.getDefaultState();
        var glass = Blocks.WHITE_STAINED_GLASS.getDefaultState();
        var light = Blocks.SEA_LANTERN.getDefaultState();

        // Piso claro com moldura prateada e placas de luz embutidas.
        for (int x = -8; x <= 8; x++) for (int z = -10; z <= 10; z++) {
            set(world, new BlockPos(bx + x, by, bz + z),
                    Math.abs(x) == 8 || Math.abs(z) == 10 ? wall : floor);
        }
        for (int x : new int[]{-6, 6}) for (int z : new int[]{-8, -3, 2, 7}) {
            set(world, new BlockPos(bx + x, by, bz + z), light);
        }

        // Paredes laterais, fundo e frisos; a frente permanece aberta para a câmera.
        for (int y = 1; y <= 9; y++) {
            for (int z = -10; z <= 10; z++) {
                set(world, new BlockPos(bx - 8, by + y, bz + z), wall);
                set(world, new BlockPos(bx + 8, by + y, bz + z), wall);
            }
            for (int x = -8; x <= 8; x++) set(world, new BlockPos(bx + x, by + y, bz - 10), wall);
        }
        for (int x = -7; x <= 7; x++) {
            set(world, new BlockPos(bx + x, by + 9, bz - 10), glass);
            set(world, new BlockPos(bx + x, by + 10, bz - 10), wall);
        }

        // Colunas altas, bases escalonadas e capitéis em volumes cúbicos.
        for (int x : new int[]{-7, 7}) for (int z : new int[]{-8, -3, 2, 7}) {
            for (int y = 1; y <= 8; y++) set(world, new BlockPos(bx + x, by + y, bz + z), pillar);
            for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) {
                set(world, new BlockPos(bx + x + dx, by + 1, bz + z + dz), wall);
                set(world, new BlockPos(bx + x + dx, by + 9, bz + z + dz), wall);
            }
        }

        // Arcos retos e claraboia: tudo construído com blocos nativos.
        for (int x = -7; x <= 7; x++) {
            set(world, new BlockPos(bx + x, by + 10, bz - 8), wall);
            set(world, new BlockPos(bx + x, by + 10, bz - 3), wall);
            set(world, new BlockPos(bx + x, by + 10, bz + 2), wall);
        }
        for (int x = -5; x <= 5; x++) for (int z = -7; z <= 5; z++) {
            if (Math.abs(x) == 5 || z == -7 || z == 5) set(world, new BlockPos(bx + x, by + 12, bz + z), glass);
        }
        for (int x : new int[]{-5, 5}) for (int z : new int[]{-7, 5}) {
            set(world, new BlockPos(bx + x, by + 11, bz + z), light);
        }
        // Parede focal atrás de Lys, com painel central em vidro branco.
        for (int x = -3; x <= 3; x++) for (int y = 3; y <= 7; y++) {
            set(world, new BlockPos(bx + x, by + y, bz - 9), glass);
        }
        set(world, new BlockPos(bx, by + 8, bz - 9), light);
    }
}
