package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.MedievalContent;
import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.BlockadePolicy;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.entity.VerdenRaiderEntity;
import io.github.lukvi.verdenworld.player.BlockadeState;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.SpawnReason;
import net.minecraft.item.ItemStack;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;

/**
 * A travessia tomada por soldados de Nagdaar, com carroças destruídas e uma carruagem escura
 * no meio da ponte, como no Prelúdio. Vencer os soldados libera a passagem.
 */
public final class BlockadeService {
    private static final String TAG = "verden_blockade";
    private static final int NEAR = 160, FIGHT = 110, REWARD = 12;

    private BlockadeService() { }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(BlockadeService::tick);
        CommandRegistrationCallback.EVENT.register((dispatcher, access, environment) ->
                dispatcher.register(CommandManager.literal("verden").then(CommandManager.literal("bloqueio")
                        .requires(source -> source.hasPermissionLevel(2))
                        .executes(context -> {
                            ServerWorld world = context.getSource().getServer().getOverworld();
                            BlockadeState state = BlockadeState.get(world);
                            state.forcedDay = BlockadePolicy.day(world.getTimeOfDay());
                            state.defeated = false;
                            state.day = -1;
                            clear(world, state);
                            context.getSource().sendFeedback(() -> Text.literal(
                                    "Bloqueio marcado para hoje. Vá até a Interseção dos Rios (/tp @s -56 77 5)."),
                                    false);
                            return 1;
                        }))));
    }

    private static void tick(ServerWorld world) {
        if (world.getTime() % 40L != 11L || world.getRegistryKey() != World.OVERWORLD
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)
                || world.getPlayers().stream().noneMatch(p -> near(p, NEAR))) return;
        BlockadeState state = BlockadeState.get(world);
        long today = BlockadePolicy.day(world.getTimeOfDay());
        boolean active = BlockadePolicy.active(today, state.forcedDay)
                && world.getDifficulty() != Difficulty.PEACEFUL;
        if (state.day >= 0 && (state.day != today || !active)) {
            clear(world, state);
            state.day = -1;
            state.defeated = false;
            state.markDirty();
        }
        if (!active) {
            // Soldados que estavam descarregados quando o bloqueio acabou.
            soldiers(world).forEach(VerdenRaiderEntity::discard);
            return;
        }
        if (state.day < 0) {
            setUp(world, state, today);
        } else if (!state.defeated && soldiers(world).isEmpty()
                && world.getPlayers().stream().anyMatch(p -> near(p, 48))) {
            // Só conta a vitória com um jogador perto, para não confundir com soldados descarregados.
            state.defeated = true;
            state.markDirty();
            reward(world);
        }
    }

    private static boolean near(ServerPlayerEntity player, int distance) {
        return Math.abs(player.getX()) < distance && Math.abs(player.getZ()) < distance;
    }

    private static java.util.List<? extends VerdenRaiderEntity> soldiers(ServerWorld world) {
        return world.getEntitiesByClass(VerdenRaiderEntity.class,
                new Box(-FIGHT, world.getBottomY(), -FIGHT, FIGHT, world.getTopY(), FIGHT),
                soldier -> soldier.isAlive() && soldier.getCommandTags().contains(TAG));
    }

    private static void setUp(ServerWorld world, BlockadeState state, long today) {
        for (int x = -32; x <= 32; x += 16) {
            if (!world.getChunkManager().isChunkLoaded(x >> 4, 0)) return;
        }
        // A carruagem escura, intacta, no centro da ponte.
        for (int x = -2; x <= 2; x++) {
            prop(world, state, x, 0, 0, Blocks.DARK_OAK_PLANKS);
            if (Math.abs(x) < 2) prop(world, state, x, 1, 0, Blocks.DARK_OAK_PLANKS);
        }
        prop(world, state, -2, 1, 0, Blocks.GOLD_BLOCK);
        prop(world, state, 0, 2, 0, Blocks.LANTERN);
        // Carroças destruídas e mercadorias espalhadas pelo caminho.
        for (int x : new int[]{-24, -13, 14, 25}) {
            int z = (x & 1) == 0 ? -2 : 2;
            prop(world, state, x, 0, z, Blocks.SPRUCE_SLAB);
            prop(world, state, x + 1, 0, z, Blocks.BARREL);
            prop(world, state, x - 1, 0, z, Blocks.SPRUCE_FENCE);
            prop(world, state, x, 0, z - Integer.signum(z), Blocks.HAY_BLOCK);
        }
        prop(world, state, -18, 0, 3, Blocks.BLUE_BANNER);
        prop(world, state, 19, 0, -3, Blocks.WHITE_BANNER);

        int[][] posts = {{-7, -1}, {-7, 2}, {7, 1}, {7, -2}, {-18, 0}, {20, 0}};
        for (int i = 0; i < posts.length; i++) {
            VerdenRaiderEntity soldier = MedievalContent.RENEGADE_KNIGHT.create(world);
            if (soldier == null) continue;
            BlockPos feet = new BlockPos(posts[i][0], top(world, posts[i][0], posts[i][1]), posts[i][1]);
            soldier.refreshPositionAndAngles(feet.getX() + 0.5, feet.getY(), feet.getZ() + 0.5,
                    posts[i][0] < 0 ? 90.0F : -90.0F, 0.0F);
            soldier.initialize(world, world.getLocalDifficulty(feet), SpawnReason.EVENT, null);
            soldier.setCustomName(Text.literal(i == 0 ? "Capitão de Nagdaar" : "Soldado de Nagdaar"));
            soldier.addCommandTag(TAG);
            soldier.setPersistent();
            world.spawnEntity(soldier);
        }
        state.day = today;
        state.defeated = false;
        state.markDirty();
        announce(world, "Soldados de Nagdaar tomaram a ponte da Interseção dos Rios.", Formatting.RED);
    }

    /** Primeiro espaço livre acima do que houver naquela coluna. */
    private static int top(ServerWorld world, int x, int z) {
        for (int y = 95; y > 60; y--) {
            if (!world.getBlockState(new BlockPos(x, y, z)).isAir()) return y + 1;
        }
        return 81;
    }

    private static void prop(ServerWorld world, BlockadeState state, int x, int height, int z, Block block) {
        // A altura é relativa ao piso da ponte no eixo, para as peças não se empilharem umas nas outras.
        BlockPos.Mutable floor = new BlockPos.Mutable(x, 95, z);
        while (floor.getY() > 60 && (world.getBlockState(floor).isAir()
                || state.placed.contains(floor.asLong()))) floor.move(0, -1, 0);
        BlockPos target = floor.toImmutable().up(1 + height);
        if (!world.getBlockState(target).isAir()) return;
        world.setBlockState(target, block.getDefaultState());
        state.placed.add(target.asLong());
    }

    private static void clear(ServerWorld world, BlockadeState state) {
        // De cima para baixo, para estandartes e lampiões não caírem como itens.
        for (int i = state.placed.size() - 1; i >= 0; i--) {
            BlockPos position = BlockPos.fromLong(state.placed.get(i));
            world.setBlockState(position, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS | Block.SKIP_DROPS);
        }
        state.placed.clear();
        soldiers(world).forEach(VerdenRaiderEntity::discard);
        state.markDirty();
    }

    private static void reward(ServerWorld world) {
        Location place = VerdenWorldMod.terrain().byId.get("intersecao_rios");
        PlayerProgressState progress = PlayerProgressState.get(world);
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (!near(player, FIGHT) || player.isSpectator()) continue;
            var titles = io.github.lukvi.verdenworld.core.FamePolicy.unlocked(FameService.deeds(player));
            player.getInventory().offerOrDrop(new ItemStack(VerdenWorldMod.MONTER, REWARD));
            progress.earnCharacterExperience(player.getUuid(), 150);
            if (place != null) progress.earnRegionalReputation(player.getUuid(), place.region, 5);
            io.github.lukvi.verdenworld.player.FameState.get(world).record(player.getUuid(), "blockades");
            FameService.announceNew(player, titles);
            player.sendMessage(Text.literal("Os mercadores agradecem: " + REWARD + " Mønters e fama na região."), false);
        }
        announce(world, "A passagem da Interseção dos Rios está livre outra vez.", Formatting.GREEN);
    }

    private static void announce(ServerWorld world, String line, Formatting color) {
        for (ServerPlayerEntity player : world.getPlayers()) {
            player.sendMessage(Text.literal(line).formatted(color), false);
        }
    }
}
