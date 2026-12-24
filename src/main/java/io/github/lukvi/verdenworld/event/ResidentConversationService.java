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
        boolean firstMeeting = state.interactWithVillager(player.getUuid(), resident.getUuid(),
                resident.getResidentProfile().displayName(), day);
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
        PlayerProgressState.VillagerBond current = PlayerProgressState.get(player.getServerWorld())
                .villagerBond(player.getUuid(), resident.getUuid());
        int previousAffinity = previous == null ? 0 : previous.affinity();
        int currentAffinity = current == null ? 0 : current.affinity();
        int crossedMilestone = RelationshipMilestonePolicy
                .highestCrossedMilestone(previousAffinity, currentAffinity);
        if (crossedMilestone < 0) return;
        String milestone = relationshipMilestone(resident.getResidentProfile().id(), crossedMilestone);
        if (!milestone.isEmpty()) {
            player.sendMessage(Text.literal(
                    resident.getResidentProfile().displayName() + ": " + milestone), false);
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
        String line = affinity >= 3 ? profile.familiarGreeting() : profile.firstGreeting();
        player.sendMessage(Text.literal(profile.displayName() + ": " + line), false);
        announceMilestone(player, resident, previousBond);
        var identity = resident.getIdentity();
        player.sendMessage(Text.literal("Raça: " + identity.race() + "  ·  Classe: "
                + identity.characterClass() + "  ·  Subclasse: " + identity.subclass())
                .formatted(net.minecraft.util.Formatting.GRAY), false);
        String observation = localObservation(player.getServerWorld().isThundering(),
                player.getServerWorld().isRaining(),
                player.getServerWorld().getTimeOfDay());
        if (!observation.isEmpty()) {
            player.sendMessage(Text.literal(profile.displayName() + ": " + observation), false);
        }
        if (resident.getMaxHealth() - resident.getHealth() >= 2.0F) {
            player.sendMessage(Text.literal(profile.displayName()
                    + ": Levei um ferimento. Se puder compartilhar algo, pão, carnes ou peixes cozidos, coelho assado, torta de abóbora, batata assada, maçã, cenoura, ensopado de viagem ou ração militar ajudam."), false);
        }

        Location nearest = VerdenWorldMod.terrain().nearestLocation(player.getBlockX(), player.getBlockZ());
        // Mundos ainda sem localidades carregadas não devem interromper a conversa.
        if (nearest != null) {
            if (ResidentProfile.TRAVELER.id().equals(profile.id())) {
                var activeEvents = state.worldEvents().activeOn(
                        day, nearest.region.toLowerCase(java.util.Locale.ROOT));
                var travelEvent = io.github.lukvi.verdenworld.core.TravelerEventDialoguePolicy
                        .activeTravelEvent(activeEvents, day);
                if (travelEvent != null) {
                    String travelHint = "Ouvi dizer que há movimentação nas estradas por causa de "
                            + travelEvent.title() + ".";
                    player.sendMessage(Text.literal(profile.displayName() + ": " + travelHint), false);
                }
            }
            var regionalNews = state.regionalNews(nearest.region, day, 1);
            if (!regionalNews.isEmpty()) {
                PlayerProgressState.RegionalNews news = regionalNews.get(0);
                boolean alreadyMentioned = ResidentProfile.TRAVELER.id().equals(profile.id())
                        && io.github.lukvi.verdenworld.core.TravelerEventDialoguePolicy
                                .activeTravelEvent(state.worldEvents().activeOn(
                                        day, nearest.region.toLowerCase(java.util.Locale.ROOT)), day) != null
                        && io.github.lukvi.verdenworld.core.TravelerEventDialoguePolicy
                                .activeTravelEvent(state.worldEvents().activeOn(
                                        day, nearest.region.toLowerCase(java.util.Locale.ROOT)), day)
                                .id().equals(news.event().id());
                if (!alreadyMentioned) {
                    String rumor = "moradores locais".equals(news.carrier())
                            ? "Também ouvi falar de " + news.event().title() + "."
                            : "Chegou notícia por " + news.carrier() + ": " + news.event().title() + ".";
                    player.sendMessage(Text.literal(profile.displayName() + ": " + rumor), false);
                }
            }
        }
    }

    /**
     * Marcos de afinidade são conteúdo original de gameplay dos perfis iniciais.
     * Não representam relações ou falas de personagens canônicos dos livros.
     */
    private static String relationshipMilestone(String profileId, int affinity) {
        if (affinity == 5) {
            return switch (profileId) {
                case "amalia" -> "Já consigo reconhecer seus passos. É bom quando alguém conhecido aparece.";
                case "tomas" -> "Acho que já podemos nos considerar bons conhecidos! Sempre tenho uma história para contar.";
                case "ivo" -> "Você voltou algumas vezes. Gosto de quem valoriza um trabalho bem-feito.";
                default -> "É bom encontrar alguém conhecido por aqui.";
            };
        }
        if (affinity == 10) {
            return switch (profileId) {
                case "amalia" -> "Você já faz parte dos rostos que espero encontrar por aqui. Obrigada pela companhia.";
                case "tomas" -> "Se precisar de uma mão, pode falar comigo. Já nos conhecemos há um bom tempo!";
                case "ivo" -> "Não costumo dizer isso, mas confio em você. Obrigado por continuar voltando.";
                default -> "Nossa conversa já virou parte dos meus dias. Obrigado pela companhia.";
            };
        }
        if (affinity == 25) {
            return switch (profileId) {
                case "amalia" -> "Já passamos por muitas manhãs e conversas. Se algum dia precisar de um lugar acolhedor, minha porta estará aberta.";
                case "tomas" -> "Você já é quase parte da paisagem daqui! Quando quiser, posso compartilhar algumas dicas do campo.";
                case "ivo" -> "Poucas pessoas conquistam minha confiança com tanta constância. Se precisar de ajuda com algum projeto, conversaremos.";
                default -> "Nossa convivência já é importante para mim. Conte comigo quando precisar.";
            };
        }
        if (affinity == 50) {
            return switch (profileId) {
                case "amalia" -> "Sua amizade significa muito para mim. Guarde um pouco de tempo para descansar e conversar quando passar por aqui.";
                case "tomas" -> "É uma alegria poder chamar você de amigo. A próxima boa história que eu ouvir será sua!";
                case "ivo" -> "Considero você alguém em quem posso confiar. Não digo isso levianamente.";
                default -> "Você se tornou uma presença muito querida por aqui. Obrigado por estar por perto.";
            };
        }
        if (affinity == 100) {
            return switch (profileId) {
                case "amalia" -> "Não tenho palavras para agradecer por tantos momentos de amizade. Você sempre será bem-vindo.";
                case "tomas" -> "Se existe alguém que já conhece minhas histórias, é você! Nossa amizade é especial.";
                case "ivo" -> "Você conquistou minha confiança por completo. É bom saber que posso contar com você.";
                default -> "Nossa amizade chegou a um ponto raro. Obrigado por construir isso comigo.";
            };
        }
        return "";
    }

    /**
     * Comentários contextuais são variações de gameplay: não afirmam clima,
     * costumes ou acontecimentos fixos do cânone.
     */
    private static String localObservation(boolean thunder, boolean rain, long timeOfDay) {
        if (thunder) return "Esse temporal está forte. Melhor procurar abrigo.";
        if (rain) return "A chuva chegou. Espero que não atrapalhe seus planos.";
        long hour = Math.floorMod(timeOfDay, 24000L);
        if (hour >= 13000L && hour < 23000L) {
            return "A noite está tranquila por aqui. Tenha cuidado ao seguir viagem.";
        }
        if (hour >= 6000L && hour < 12000L) {
            return "O dia está bonito. É uma boa hora para cuidar das tarefas.";
        }
        return "";
    }
}
