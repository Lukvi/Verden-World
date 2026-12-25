package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.core.PlayerProgress;
import io.github.lukvi.verdenworld.core.CharacterProgress;
import io.github.lukvi.verdenworld.core.CharacterAttributePolicy;
import io.github.lukvi.verdenworld.core.DailyCooldownPolicy;
import io.github.lukvi.verdenworld.core.SkillProgress;
import io.github.lukvi.verdenworld.core.VerdenCalendar;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.block.BlockState;
import net.minecraft.block.CropBlock;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;


/** Concede experiência discreta por atividades cotidianas realizadas pelo jogador. */
public final class PlayerSkillEvents {
    private PlayerSkillEvents() { }

    public static void register() {
        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
            if (!(world instanceof ServerWorld serverWorld) || !(player instanceof ServerPlayerEntity serverPlayer)
                    || player.isCreative() || player.isSpectator()) return;
            PlayerProgress.Skill skill = skillFor(state, player);
            if (skill != null) award(serverWorld, serverPlayer, skill, experienceFor(skill));
        });

        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (!(world instanceof ServerWorld serverWorld)
                    || !(player instanceof ServerPlayerEntity serverPlayer)
                    || player.isCreative() || player.isSpectator()) return ActionResult.PASS;

            PlayerProgressState saved = PlayerProgressState.get(serverWorld);
            long worldTick = PlayerProgressState.persistentWorldTime(serverWorld);
            if (entity instanceof AnimalEntity animal
                    && animal.getBreedingAge() <= 0
                    && !animal.isInLove()
                    && animal.isBreedingItem(player.getStackInHand(hand))) {
                // Cada animal pode render XP de cuidado uma vez por jogador, por dia de Verden.
                String careKey = "animal-care:" + animal.getUuid();
                if (!saved.isAbilityOnCooldown(player.getUuid(), careKey, worldTick)) {
                    award(serverWorld, serverPlayer, PlayerProgress.Skill.ANIMAL_CARE, 3);
                    saved.setAbilityCooldown(player.getUuid(), careKey,
                            DailyCooldownPolicy.untilNextDay(worldTick,
                                    VerdenCalendar.TICKS_PER_DAY));
                }
            } else if (entity instanceof VillagerEntity villager) {
                long day = VerdenCalendar.atWorldTicks(worldTick).dayOfWorld();
                PlayerProgressState.VillagerBond previous =
                        saved.villagerBond(player.getUuid(), villager.getUuid());
                int affinityGain = 1 + CharacterAttributePolicy.charismaAffinityBonus(
                        saved.characterProgress(player.getUuid()).attribute(CharacterProgress.Attribute.CHARISMA));
                boolean firstMeeting = saved.interactWithVillager(player.getUuid(), villager.getUuid(),
                        (villager.getCustomName() != null ? villager.getCustomName().getString()
                                : "Morador (" + villager.getBlockX() + ", " + villager.getBlockZ() + ")"),
                        day, affinityGain);
                // O primeiro encontro vale mais; um novo dia de convivência concede uma pequena recompensa.
                if (firstMeeting) {
                    award(serverWorld, serverPlayer, PlayerProgress.Skill.SOCIAL, 8);
                } else if (previous != null && day > previous.lastInteractionDay()) {
                    award(serverWorld, serverPlayer, PlayerProgress.Skill.SOCIAL, 2);
                }
            }
            return ActionResult.PASS;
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
        CharacterProgress previousCharacter = saved.characterProgress(player.getUuid());
        CharacterProgress updatedCharacter = saved.earnCharacterExperience(
                player.getUuid(), Math.max(1, amount / 2));
        if (updatedCharacter.level().compareTo(previousCharacter.level()) > 0) {
            player.sendMessage(Text.literal("Sua jornada avançou para o nível "
                    + updatedCharacter.level() + " · +1 ponto de atributo.")
                    .formatted(Formatting.GOLD), false);
            CharacterHealthService.apply(player);
        }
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

    private static PlayerProgress.Skill skillFor(BlockState state, net.minecraft.entity.player.PlayerEntity player) {
        if (state.getBlock() instanceof CropBlock crop && crop.isMature(state))
            return PlayerProgress.Skill.FARMING;
        if (state.isIn(BlockTags.LOGS)) return PlayerProgress.Skill.WOODCUTTING;
        if (io.github.lukvi.verdenworld.core.MiningToolPolicy.awardsMiningExperience(
                state.isIn(BlockTags.PICKAXE_MINEABLE),
                player.getMainHandStack().isIn(ItemTags.PICKAXES))) return PlayerProgress.Skill.MINING;
        if (state.isIn(BlockTags.LEAVES) || state.isIn(BlockTags.FLOWERS))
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
