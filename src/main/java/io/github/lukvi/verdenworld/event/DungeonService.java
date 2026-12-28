package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.MedievalContent;
import io.github.lukvi.verdenworld.core.SpellCombos;
import io.github.lukvi.verdenworld.entity.VerdenGuardianEntity;
import io.github.lukvi.verdenworld.entity.VerdenRaiderEntity;
import io.github.lukvi.verdenworld.world.DungeonStructures;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CampfireBlock;
import net.minecraft.entity.SpawnReason;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;

/** Enigma, porta e chefe da Ruína do Selo. Todo o progresso fica nos próprios blocos. */
public final class DungeonService {
    private static final int X = DungeonStructures.X, Z = DungeonStructures.Z, F = DungeonStructures.FLOOR;

    private DungeonService() { }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(DungeonService::tick);
        // Quem não tem a magia certa acende o selo com a oferenda do baú (o fogo usa o isqueiro normal).
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.getRegistryKey() != World.OVERWORLD || player.isSpectator()) return ActionResult.PASS;
            ItemStack stack = player.getStackInHand(hand);
            for (var seal : DungeonStructures.SEALS) {
                BlockPos pos = sealPos(seal);
                if (!hit.getBlockPos().equals(pos)) continue;
                boolean ice = seal.element().equals("ice") && stack.isOf(Items.SNOWBALL)
                        && world.getBlockState(pos).isOf(Blocks.CAULDRON);
                boolean storm = seal.element().equals("storm") && stack.isOf(Items.COPPER_INGOT)
                        && world.getBlockState(pos).isOf(Blocks.LIGHTNING_ROD);
                if (!ice && !storm) continue;
                if (world instanceof ServerWorld server) {
                    light(server, seal);
                    if (!player.getAbilities().creativeMode) stack.decrement(1);
                }
                return ActionResult.success(world.isClient);
            }
            return ActionResult.PASS;
        });
    }

    private static BlockPos sealPos(DungeonStructures.Seal seal) {
        return new BlockPos(X + seal.dx(), F + 1, Z + seal.dz());
    }

    private static boolean built(ServerWorld world) {
        if (!(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)
                || !world.getChunkManager().isChunkLoaded(X >> 4, (Z + DungeonStructures.ALTAR_Z) >> 4)) return false;
        return true;
    }

    /** Magia lançada perto de um selo do mesmo elemento o acende. */
    static void onCast(ServerPlayerEntity player, String school) {
        ServerWorld world = player.getServerWorld();
        if (world.getRegistryKey() != World.OVERWORLD || !built(world)) return;
        String element = SpellCombos.element(school);
        for (var seal : DungeonStructures.SEALS) {
            if (!seal.element().equals(element) || lit(world, seal)) continue;
            if (player.getPos().squaredDistanceTo(Vec3d.ofCenter(sealPos(seal))) > 64.0D
                    || !world.getBlockState(sealPos(seal).down()).isOf(Blocks.CHISELED_SANDSTONE)) continue;
            light(world, seal);
        }
    }

    private static boolean lit(ServerWorld world, DungeonStructures.Seal seal) {
        BlockState state = world.getBlockState(sealPos(seal));
        return switch (seal.element()) {
            case "fire" -> state.isOf(Blocks.CAMPFIRE) && state.get(CampfireBlock.LIT);
            case "ice" -> state.isOf(Blocks.BLUE_ICE);
            default -> state.isOf(Blocks.SEA_LANTERN);
        };
    }

    private static void light(ServerWorld world, DungeonStructures.Seal seal) {
        BlockPos pos = sealPos(seal);
        String school = seal.element().equals("ice") ? "frost" : seal.element();
        world.setBlockState(pos, switch (seal.element()) {
            case "fire" -> Blocks.CAMPFIRE.getDefaultState();
            case "ice" -> Blocks.BLUE_ICE.getDefaultState();
            default -> Blocks.SEA_LANTERN.getDefaultState();
        });
        MagicVfx.construct(world, Vec3d.ofBottomCenter(pos), "pillar", school, 0.8F, 40);
        MagicVfx.sound(world, Vec3d.ofCenter(pos), school, 1.0F);
    }

    private static void tick(ServerWorld world) {
        if (world.getTime() % 20L != 0L || world.getRegistryKey() != World.OVERWORLD || !built(world)) return;
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.isSpectator()) continue;
            int dx = player.getBlockX() - X, y = player.getBlockY(), dz = player.getBlockZ() - Z;
            if (y < F - 1 || y > F + 9 || Math.abs(dx) > 12 || dz > 9 || dz < -35) continue;
            if (dz >= -4) antechamber(world, player);
            else if (dz <= -12) hall(world);
        }
    }

    private static void antechamber(ServerWorld world, ServerPlayerEntity player) {
        BlockPos door = new BlockPos(X, F, Z + DungeonStructures.DOOR_Z);
        if (!world.getBlockState(door).isOf(Blocks.REINFORCED_DEEPSLATE)) return;
        int lit = 0;
        for (var seal : DungeonStructures.SEALS) {
            BlockPos pos = sealPos(seal);
            if (!world.getBlockState(pos.down()).isOf(Blocks.CHISELED_SANDSTONE)) continue;
            if (lit(world, seal)) lit++;
            else if (world.getBlockState(pos).isAir()) {
                // Um selo quebrado se refaz, para a porta nunca ficar presa para sempre.
                world.setBlockState(pos, switch (seal.element()) {
                    case "fire" -> Blocks.CAMPFIRE.getDefaultState().with(CampfireBlock.LIT, false);
                    case "ice" -> Blocks.CAULDRON.getDefaultState();
                    default -> Blocks.LIGHTNING_ROD.getDefaultState();
                });
            }
        }
        if (lit < DungeonStructures.SEALS.size()) {
            player.sendMessage(Text.translatable("message.verden_world.dungeon.seals", lit,
                    DungeonStructures.SEALS.size()).formatted(Formatting.AQUA), true);
            return;
        }
        for (int x = -1; x <= 1; x++) for (int y = 0; y < 3; y++) world.removeBlock(door.add(x, y, 0), false);
        world.playSound(null, door, SoundEvents.BLOCK_END_PORTAL_SPAWN, SoundCategory.BLOCKS, 0.6F, 1.4F);
        player.sendMessage(Text.translatable("message.verden_world.dungeon.opened").formatted(Formatting.GOLD), false);
        if (world.getDifficulty() == Difficulty.PEACEFUL) return;
        for (int x = -4; x <= 4; x += 8) {
            VerdenRaiderEntity guard = MedievalContent.RENEGADE_KNIGHT.create(world);
            if (guard == null) continue;
            BlockPos at = new BlockPos(X + x, F, Z - 14);
            guard.refreshPositionAndAngles(at, 0.0F, 0.0F);
            guard.initialize(world, world.getLocalDifficulty(at), SpawnReason.EVENT, null);
            guard.setPersistent();
            world.spawnEntity(guard);
        }
    }

    private static void hall(ServerWorld world) {
        BlockPos altar = new BlockPos(X, F, Z + DungeonStructures.ALTAR_Z);
        if (world.getDifficulty() == Difficulty.PEACEFUL || !world.getBlockState(altar).isOf(Blocks.LODESTONE)
                || !world.getEntitiesByClass(VerdenGuardianEntity.class, new Box(altar).expand(64.0D),
                guardian -> guardian.isAlive()).isEmpty()) return;
        VerdenGuardianEntity guardian = MedievalContent.SEALED_GUARDIAN.create(world);
        if (guardian == null) return;
        guardian.refreshPositionAndAngles(altar.up(), 0.0F, 0.0F);
        guardian.initialize(world, world.getLocalDifficulty(altar), SpawnReason.EVENT, null);
        guardian.setHome(altar);
        world.spawnEntity(guardian);
        MagicVfx.construct(world, Vec3d.ofBottomCenter(altar.up()), "pillar", "shadow", 2.0F, 50);
        world.playSound(null, altar, SoundEvents.ENTITY_WARDEN_EMERGE, SoundCategory.HOSTILE, 1.5F, 0.8F);
    }
}
