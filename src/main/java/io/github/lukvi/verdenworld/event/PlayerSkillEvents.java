package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.core.PlayerProgress;
import io.github.lukvi.verdenworld.core.SkillProgress;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.CropBlock;
import net.minecraft.block.FlowerBlock;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Concede experiência discreta por atividades cotidianas realizadas pelo jogador. */
public final class PlayerSkillEvents {
    private static final Map<UUID, Vec3d> LAST_POSITIONS = new HashMap<>();

    private PlayerSkillEvents() { }

    public static void register() {
        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
            if (!(world instanceof ServerWorld serverWorld) || player.isCreative() || player.isSpectator()) return;
            PlayerProgress.Skill skill = skillFor(state);
            if (skill != null) award(serverWorld, player instanceof ServerPlayerEntity p ? p : null,
                    skill, experienceFor(skill));
        });

        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (!(world instanceof ServerWorld serverWorld)
                    || !(player instanceof ServerPlayerEntity serverPlayer)
                    || player.isCreative() || player.isSpectator()) return ActionResult.PASS;

            PlayerProgressState saved = PlayerProgressState.get(serverWorld);
            if (entity instanceof AnimalEntity animal
                    && !animal.isInLove()
                    && animal.isBreedingItem(player.getStackInHand(hand))) {
                // Só reconhece uma alimentação válida; a interação vanilla continua normalmente.
                award(serverWorld, serverPlayer, PlayerProgress.Skill.ANIMAL_CARE, 3);
            } else if (entity instanceof VillagerEntity villager) {
                boolean firstMeeting = saved.interactWithVillager(player.getUuid(), villager.getUuid(),
                        (villager.getCustomName() != null ? villager.getCustomName().getString()
                                : "Morador (" + villager.getBlockX() + ", " + villager.getBlockZ() + ")"),
                        serverWorld.getTime() / 24000L);
                // O primeiro encontro concede XP; encontros em dias diferentes fortalecem o vínculo.
                if (firstMeeting) award(serverWorld, serverPlayer, PlayerProgress.Skill.SOCIAL, 8);
            }
            return ActionResult.PASS;
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                LAST_POSITIONS.remove(handler.player.getUuid()));

        ServerTickEvents.END_WORLD_TICK.register(world -> {
            if (!world.getRegistryKey().equals(World.OVERWORLD)) return;
            PlayerProgressState saved = PlayerProgressState.get(world);
            for (ServerPlayerEntity player : world.getPlayers()) {
                if (player.isCreative() || player.isSpectator() || !player.isAlive()) continue;

                Vec3d current = player.getPos();
                Vec3d previous = LAST_POSITIONS.put(player.getUuid(), current);
                // Teleportes e comandos de viagem não contam como exploração a pé.
                if (previous != null && current.squaredDistanceTo(previous) > 128.0 * 128.0) {
                    // Marca o destino como conhecido sem conceder XP, evitando recompensa no tick seguinte.
                    saved.discoverArea(player.getUuid(), player.getBlockX(), player.getBlockZ());
                    continue;
                }

                if (previous != null && current.squaredDistanceTo(previous) > 0.01)
                    RegionalDiscoveryService.discoverNearby(world, player);

                if (saved.discoverArea(player.getUuid(), player.getBlockX(), player.getBlockZ())) {
                    award(world, player, PlayerProgress.Skill.EXPLORATION, 5);
                }
            }
        });
    }

    public static void award(ServerWorld world, ServerPlayerEntity player,
                              PlayerProgress.Skill skill, int amount) {
        if (player == null || amount <= 0) return;
        PlayerProgressState saved = PlayerProgressState.get(world);
        SkillProgress previous = saved.get(player.getUuid()).skill(skill);
        int previousLevel = previous.level();
        int previousMastery = previous.masteryBonus();
        SkillProgress updated = saved.earn(player.getUuid(), skill, amount + previousMastery);
        if (updated.level() > previousLevel || updated.masteryBonus() > previousMastery) {
            StringBuilder notice = new StringBuilder(displayName(skill));
            if (updated.level() > previousLevel) {
                notice.append(" evoluiu para o nível ").append(updated.level());
            }
            if (updated.masteryBonus() > previousMastery) {
                notice.append(" · Maestria ").append(updated.masteryBonus())
                        .append(" (+").append(updated.masteryBonus()).append(" XP por atividade)");
            }
            notice.append('!');
            player.sendMessage(Text.literal(notice.toString()).formatted(Formatting.GREEN), true);
        }
    }

    private static PlayerProgress.Skill skillFor(BlockState state) {
        if (state.getBlock() instanceof CropBlock crop && crop.isMature(state))
            return PlayerProgress.Skill.FARMING;
        if (state.isIn(BlockTags.LOGS)) return PlayerProgress.Skill.WOODCUTTING;
        if (state.isIn(BlockTags.PICKAXE_MINEABLE)) return PlayerProgress.Skill.MINING;
        if (state.isIn(BlockTags.LEAVES) || state.getBlock() instanceof FlowerBlock)
            return PlayerProgress.Skill.FORAGING;
        return null;
    }

    private static int experienceFor(PlayerProgress.Skill skill) {
        return switch (skill) {
            case FARMING -> 4;
            case WOODCUTTING -> 3;
            case MINING -> 2;
            case FORAGING -> 1;
            default -> 0;
        };
    }

    private static String displayName(PlayerProgress.Skill skill) {
        return switch (skill) {
            case FARMING -> "Agricultura";
            case FORAGING -> "Coleta";
            case FISHING -> "Pesca";
            case COOKING -> "Culinária";
            case CRAFTING -> "Artesanato";
            case MINING -> "Mineração";
            case WOODCUTTING -> "Silvicultura";
            case ANIMAL_CARE -> "Cuidado de animais";
            case EXPLORATION -> "Exploração";
            case SOCIAL -> "Socialização";
            case COMBAT -> "Combate";
            case DEFENSE -> "Defesa";
        };
    }
}
