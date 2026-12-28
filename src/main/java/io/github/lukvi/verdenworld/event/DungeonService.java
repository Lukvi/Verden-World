package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.MedievalContent;
import io.github.lukvi.verdenworld.core.SpellCombos;
import io.github.lukvi.verdenworld.entity.VerdenBossEntity;
import io.github.lukvi.verdenworld.world.DungeonStructures;
import io.github.lukvi.verdenworld.world.DungeonStructures.Seal;
import io.github.lukvi.verdenworld.world.DungeonStructures.Site;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CampfireBlock;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.MobEntity;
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

/** Enigma, porta e chefe das masmorras. Todo o progresso fica nos próprios blocos. */
public final class DungeonService {
    private DungeonService() { }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(DungeonService::tick);
        // Quem não tem a magia certa acende o selo com a oferenda do baú (o fogo usa o isqueiro normal).
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.getRegistryKey() != World.OVERWORLD || player.isSpectator()) return ActionResult.PASS;
            ItemStack stack = player.getStackInHand(hand);
            for (Site site : Site.values()) for (Seal seal : site.seals) {
                BlockPos pos = sealPos(site, seal);
                if (!hit.getBlockPos().equals(pos)) continue;
                boolean offering = switch (seal.element()) {
                    case "ice" -> stack.isOf(Items.SNOWBALL) && world.getBlockState(pos).isOf(Blocks.CAULDRON);
                    case "storm" -> stack.isOf(Items.COPPER_INGOT) && world.getBlockState(pos).isOf(Blocks.LIGHTNING_ROD);
                    case "light" -> stack.isOf(Items.GLOWSTONE_DUST) && world.getBlockState(pos).isOf(Blocks.TINTED_GLASS);
                    default -> false;
                };
                if (!offering) continue;
                if (world instanceof ServerWorld server) {
                    light(server, site, seal);
                    if (!player.getAbilities().creativeMode) stack.decrement(1);
                }
                return ActionResult.success(world.isClient);
            }
            return ActionResult.PASS;
        });
    }

    private static BlockPos sealPos(Site site, Seal seal) {
        return new BlockPos(site.x + seal.dx(), site.floor() + 1, site.z + seal.dz());
    }

    private static boolean built(ServerWorld world, Site site) {
        return world.getChunkManager().isChunkLoaded(site.x >> 4, (site.z + DungeonStructures.ALTAR_Z) >> 4);
    }

    private static boolean verden(ServerWorld world) {
        return world.getRegistryKey() == World.OVERWORLD
                && world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator;
    }

    /** Magia lançada perto de um selo do mesmo elemento o acende. */
    static void onCast(ServerPlayerEntity player, String school) {
        ServerWorld world = player.getServerWorld();
        if (!verden(world)) return;
        String element = SpellCombos.element(school);
        for (Site site : Site.values()) {
            if (!built(world, site)) continue;
            for (Seal seal : site.seals) {
                if (!seal.element().equals(element) || lit(world, site, seal)) continue;
                BlockPos pos = sealPos(site, seal);
                if (player.getPos().squaredDistanceTo(Vec3d.ofCenter(pos)) <= 64.0D
                        && world.getBlockState(pos.down().south()).isSolidBlock(world, pos.down().south()))
                    light(world, site, seal);
            }
        }
    }

    private static boolean lit(ServerWorld world, Site site, Seal seal) {
        BlockState state = world.getBlockState(sealPos(site, seal));
        return switch (seal.element()) {
            case "fire" -> state.isOf(Blocks.CAMPFIRE) && state.get(CampfireBlock.LIT);
            case "ice" -> state.isOf(Blocks.BLUE_ICE);
            case "light" -> state.isOf(Blocks.GLOWSTONE);
            default -> state.isOf(Blocks.SEA_LANTERN);
        };
    }

    private static BlockState unlit(Seal seal) {
        return switch (seal.element()) {
            case "fire" -> Blocks.CAMPFIRE.getDefaultState().with(CampfireBlock.LIT, false);
            case "ice" -> Blocks.CAULDRON.getDefaultState();
            case "light" -> Blocks.TINTED_GLASS.getDefaultState();
            default -> Blocks.LIGHTNING_ROD.getDefaultState();
        };
    }

    private static void light(ServerWorld world, Site site, Seal seal) {
        BlockPos pos = sealPos(site, seal);
        String school = seal.element().equals("ice") ? "frost" : seal.element();
        world.setBlockState(pos, switch (seal.element()) {
            case "fire" -> Blocks.CAMPFIRE.getDefaultState();
            case "ice" -> Blocks.BLUE_ICE.getDefaultState();
            case "light" -> Blocks.GLOWSTONE.getDefaultState();
            default -> Blocks.SEA_LANTERN.getDefaultState();
        });
        MagicVfx.construct(world, Vec3d.ofBottomCenter(pos), "pillar", school, 0.8F, 40);
        MagicVfx.sound(world, Vec3d.ofCenter(pos), school, 1.0F);
    }

    private static void tick(ServerWorld world) {
        if (world.getTime() % 20L != 0L || !verden(world)) return;
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.isSpectator()) continue;
            for (Site site : Site.values()) {
                int dx = player.getBlockX() - site.x, y = player.getBlockY() - site.floor(), dz = player.getBlockZ() - site.z;
                if (y < -1 || y > 9 || Math.abs(dx) > 12 || dz > 9 || dz < -35 || !built(world, site)) continue;
                if (dz >= -4) antechamber(world, site, player);
                else if (dz <= -12) hall(world, site);
            }
        }
    }

    private static void antechamber(ServerWorld world, Site site, ServerPlayerEntity player) {
        BlockPos door = new BlockPos(site.x, site.floor(), site.z + DungeonStructures.DOOR_Z);
        if (!world.getBlockState(door).isOf(Blocks.REINFORCED_DEEPSLATE)) return;
        int lit = 0;
        for (Seal seal : site.seals) {
            BlockPos pos = sealPos(site, seal);
            if (lit(world, site, seal)) lit++;
            // Um selo quebrado se refaz, para a porta nunca ficar presa para sempre.
            else if (world.getBlockState(pos).isAir()) world.setBlockState(pos, unlit(seal));
        }
        if (lit < site.seals.size()) {
            player.sendMessage(Text.translatable("message.verden_world.dungeon.seals." + site.id, lit,
                    site.seals.size()).formatted(Formatting.AQUA), true);
            return;
        }
        for (int x = -1; x <= 1; x++) for (int y = 0; y < 3; y++) world.removeBlock(door.add(x, y, 0), false);
        world.playSound(null, door, SoundEvents.BLOCK_END_PORTAL_SPAWN, SoundCategory.BLOCKS, 0.6F, 1.4F);
        player.sendMessage(Text.translatable("message.verden_world.dungeon.opened").formatted(Formatting.GOLD), false);
        if (world.getDifficulty() == Difficulty.PEACEFUL) return;
        EntityType<? extends MobEntity> guards = switch (site) {
            case AMALGAM -> MedievalContent.TENTACLE;
            case RAZOR -> MedievalContent.BANDIT;
            default -> MedievalContent.RENEGADE_KNIGHT;
        };
        for (int x = -4; x <= 4; x += 8) {
            MobEntity guard = guards.create(world);
            if (guard == null) continue;
            BlockPos at = new BlockPos(site.x + x, site.floor(), site.z - 14);
            guard.refreshPositionAndAngles(at, 0.0F, 0.0F);
            guard.initialize(world, world.getLocalDifficulty(at), SpawnReason.EVENT, null);
            guard.setPersistent();
            world.spawnEntity(guard);
        }
    }

    private static void hall(ServerWorld world, Site site) {
        BlockPos altar = new BlockPos(site.x, site.floor(), site.z + DungeonStructures.ALTAR_Z);
        if (world.getDifficulty() == Difficulty.PEACEFUL || !world.getBlockState(altar).isOf(Blocks.LODESTONE)
                || !world.getEntitiesByClass(VerdenBossEntity.class, new Box(altar).expand(64.0D),
                boss -> boss.isAlive()).isEmpty()) return;
        EntityType<? extends VerdenBossEntity> type = switch (site) {
            case RUIN -> MedievalContent.SEALED_GUARDIAN;
            case AMALGAM -> MedievalContent.AMALGAM;
            case RAZOR -> MedievalContent.RAZOR;
            case CASTHIEL -> MedievalContent.SEAL_SENTINEL;
        };
        VerdenBossEntity boss = type.create(world);
        if (boss == null) return;
        boss.refreshPositionAndAngles(altar.up(), 0.0F, 0.0F);
        boss.initialize(world, world.getLocalDifficulty(altar), SpawnReason.EVENT, null);
        boss.setHome(altar);
        world.spawnEntity(boss);
        MagicVfx.construct(world, Vec3d.ofBottomCenter(altar.up()), "pillar", "shadow", 2.0F, 50);
        world.playSound(null, altar, SoundEvents.ENTITY_WARDEN_EMERGE, SoundCategory.HOSTILE, 1.5F, 0.8F);
        if (site == Site.RAZOR) {
            for (ServerPlayerEntity player : world.getPlayers()) {
                if (player.getBlockPos().isWithinDistance(altar, 32.0D))
                    player.sendMessage(Text.translatable("message.verden_world.razor.greeting").formatted(Formatting.DARK_RED), false);
            }
        }
    }
}
