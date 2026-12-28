package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.RelationshipMilestonePolicy;
import io.github.lukvi.verdenworld.core.VerdenCalendar;
import io.github.lukvi.verdenworld.entity.ResidentProfile;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

/** Primeira camada de diálogo: respostas vêm do perfil e do vínculo individual jogador-morador. */
public final class ResidentConversationService {
    private ResidentConversationService() { }


    /**
     * Registra qualquer interação com um residente próprio e concede XP social
     * uma única vez no primeiro encontro ou em cada novo dia de convivência.
     * A callback de aldeões vanilla não cobre esta entidade customizada.
     */
    static PlayerProgressState.VillagerBond recordInteraction(
            ServerPlayerEntity player, VerdenResidentEntity resident,
            PlayerProgressState state, long day) {
        PlayerProgressState.VillagerBond previous =
                state.villagerBond(player.getUuid(), resident.getUuid());
        int charismaBonus = io.github.lukvi.verdenworld.core.CharacterAttributePolicy.charismaAffinityBonus(
                state.characterProgress(player.getUuid()).attribute(
                        io.github.lukvi.verdenworld.core.CharacterProgress.Attribute.CHARISMA));
        boolean firstMeeting = state.interactWithVillager(player.getUuid(), resident.getUuid(),
                resident.getGivenName(), day, 1 + charismaBonus);
        int experience = io.github.lukvi.verdenworld.core.ResidentSocialRewardPolicy.experience(
                firstMeeting, previous == null ? day : previous.lastInteractionDay(), day);
        if (experience > 0) {
            PlayerSkillEvents.award(player.getServerWorld(), player,
                    io.github.lukvi.verdenworld.core.PlayerProgress.Skill.SOCIAL, experience);
        }
        return previous;
    }

    /** Notifica marcos após qualquer interação, preservando a ordem natural do diálogo. */
    static void announceMilestone(ServerPlayerEntity player, VerdenResidentEntity resident,
                                  PlayerProgressState.VillagerBond previous) {
        PlayerProgressState state = PlayerProgressState.get(player.getServerWorld());
        PlayerProgressState.VillagerBond current =
                state.villagerBond(player.getUuid(), resident.getUuid());
        int previousAffinity = previous == null ? 0 : previous.affinity();
        int currentAffinity = current == null ? 0 : current.affinity();
        int crossedMilestone = RelationshipMilestonePolicy
                .highestCrossedMilestone(previousAffinity, currentAffinity);
        if (crossedMilestone < 0) return;

        String milestone = relationshipMilestone(resident.getResidentProfile().id(), crossedMilestone);
        if (!milestone.isEmpty()) {
            player.sendMessage(Text.translatable(milestone), false);
        }

        // Um vínculo duradouro também fortalece a confiança na região do próprio
        // residente. O prêmio só acontece quando o vínculo cruza um marco novo.
        int reputationReward = RelationshipMilestonePolicy.reputationReward(crossedMilestone);
        if (reputationReward > 0) {
            Location local = VerdenWorldMod.terrain().nearestLocation(
                    resident.getBlockX(), resident.getBlockZ());
            if (local != null) {
                int before = state.regionalReputation(player.getUuid(), local.region);
                int after = state.earnRegionalReputation(
                        player.getUuid(), local.region, reputationReward);
                if (after > before) {
                    player.sendMessage(Text.translatable(
                            "message.verden_world.resident.relationship.reputation",
                            local.region, after - before, after), false);
                }
            }
        }
    }

    public static void begin(ServerPlayerEntity player, VerdenResidentEntity resident) {
        ResidentProfile profile = resident.getResidentProfile();
        PlayerProgressState state = PlayerProgressState.get(player.getServerWorld());
        long day = VerdenCalendar.atWorldTicks(PlayerProgressState.persistentWorldTime(player.getServerWorld())).dayOfWorld();

        // Conversa e ajuda usam o mesmo registro: primeiro encontro (+8 XP)
        // ou retorno em novo dia (+2 XP), sempre uma única vez por dia.
        PlayerProgressState.VillagerBond previousBond = recordInteraction(player, resident, state, day);
        PlayerProgressState.VillagerBond bond = state.villagerBond(player.getUuid(), resident.getUuid());
        int affinity = bond == null ? 0 : bond.affinity();
        String greetingKey = greetingKey(profile.id(), affinity >= 3);
        player.sendMessage(Text.translatable(greetingKey, profile.displayName()), false);
        announceMilestone(player, resident, previousBond);
        // Personagens da corte não recebem raça nem classe sorteadas.
        if (!ResidentProfile.isCourt(profile.id())) {
            var identity = resident.getIdentity();
            player.sendMessage(Text.translatable("message.verden_world.resident.identity",
                    identity.race(), identity.characterClass(), identity.subclass())
                    .formatted(net.minecraft.util.Formatting.GRAY), false);
        }
        String observation = localObservation(player.getServerWorld().isThundering(),
                player.getServerWorld().isRaining(),
                player.getServerWorld().getTimeOfDay());
        if (!observation.isEmpty()) {
            player.sendMessage(Text.translatable(observation, profile.displayName()), false);
        }
        if (resident.getMaxHealth() - resident.getHealth() >= 2.0F) {
            player.sendMessage(Text.translatable("message.verden_world.resident.injured",
                    profile.displayName()), false);
        }

        // Rumores e acontecimentos pertencem à região do residente que os transmite,
        // não à região em que o jogador está parado (que pode ser outra, na fronteira).
        Location nearest = VerdenWorldMod.terrain().nearestLocation(
                resident.getBlockX(), resident.getBlockZ());
        // Mundos ainda sem localidades carregadas não devem interromper a conversa.
        if (nearest != null) {
            var travelEvent = ResidentProfile.TRAVELER.id().equals(profile.id())
                    ? io.github.lukvi.verdenworld.core.TravelerEventDialoguePolicy.activeTravelEvent(
                            state.worldEvents().activeOn(
                                    day, nearest.region.toLowerCase(java.util.Locale.ROOT)), day)
                    : null;
            if (travelEvent != null) {
                player.sendMessage(Text.translatable("message.verden_world.resident.travel_event",
                        profile.displayName(), travelEvent.title()), false);
            }
            var regionalNews = state.regionalNews(nearest.region, day, 1);
            if (!regionalNews.isEmpty()) {
                PlayerProgressState.RegionalNews news = regionalNews.get(0);
                boolean alreadyMentioned = travelEvent != null
                        && travelEvent.id().equals(news.event().id());
                if (!alreadyMentioned) {
                    String rumorKey = "moradores locais".equals(news.carrier())
                            ? "message.verden_world.resident.local_rumor"
                            : "message.verden_world.resident.carried_rumor";
                    player.sendMessage(Text.translatable(rumorKey, profile.displayName(),
                            news.carrier(), news.event().title()), false);
                }
            }
        }
    }


    /** Chaves de diálogo dos perfis de gameplay; não atribuem falas a personagens canônicos. */
    static String greetingKey(String profileId, boolean familiar) {
        String profileKey = switch (profileId) {
            case "amalia", "tomas", "ivo", "villaes_tavern_host",
                    "local_warm", "local_brief", "local_curious", "local_cautious",
                    "local", "nagdaar_patrol", "market_vendor", "traveler",
                    "river_fisher", "spice_vendor" -> profileId;
            default -> ResidentProfile.isCourt(profileId) ? profileId : "local";
        };
        return "dialogue.verden_world.resident." + profileKey + (familiar ? ".familiar" : ".first");
    }

    /**
     * Marcos de afinidade são conteúdo original de gameplay dos perfis iniciais.
     * Não representam relações ou falas de personagens canônicos dos livros.
     */
    private static String relationshipMilestone(String profileId, int affinity) {
        if (affinity == 5) return switch (profileId) {
                case "amalia" -> "message.verden_world.resident.relationship.amalia.5";
                case "tomas" -> "message.verden_world.resident.relationship.tomas.5";
                case "ivo" -> "message.verden_world.resident.relationship.ivo.5";
                default -> "message.verden_world.resident.relationship.generic.5";
            };
        if (affinity == 10) return switch (profileId) {
                case "amalia" -> "message.verden_world.resident.relationship.amalia.10";
                case "tomas" -> "message.verden_world.resident.relationship.tomas.10";
                case "ivo" -> "message.verden_world.resident.relationship.ivo.10";
                default -> "message.verden_world.resident.relationship.generic.10";
            };
        if (affinity == 25) return switch (profileId) {
                case "amalia" -> "message.verden_world.resident.relationship.amalia.25";
                case "tomas" -> "message.verden_world.resident.relationship.tomas.25";
                case "ivo" -> "message.verden_world.resident.relationship.ivo.25";
                default -> "message.verden_world.resident.relationship.generic.25";
            };
        if (affinity == 50) return switch (profileId) {
                case "amalia" -> "message.verden_world.resident.relationship.amalia.50";
                case "tomas" -> "message.verden_world.resident.relationship.tomas.50";
                case "ivo" -> "message.verden_world.resident.relationship.ivo.50";
                default -> "message.verden_world.resident.relationship.generic.50";
            };
        if (affinity == 100) return switch (profileId) {
                case "amalia" -> "message.verden_world.resident.relationship.amalia.100";
                case "tomas" -> "message.verden_world.resident.relationship.tomas.100";
                case "ivo" -> "message.verden_world.resident.relationship.ivo.100";
                default -> "message.verden_world.resident.relationship.generic.100";
            };
        return "";
    }

    /**
     * Comentários contextuais são variações de gameplay: não afirmam clima,
     * costumes ou acontecimentos fixos do cânone.
     */
    private static String localObservation(boolean thunder, boolean rain, long timeOfDay) {
        if (thunder) return "message.verden_world.resident.weather.thunder";
        if (rain) return "message.verden_world.resident.weather.rain";
        long hour = Math.floorMod(timeOfDay, 24000L);
        if (hour >= 13000L && hour < 23000L) {
            return "message.verden_world.resident.weather.night";
        }
        if (hour >= 6000L && hour < 12000L) {
            return "message.verden_world.resident.weather.day";
        }
        return "";
    }
}
