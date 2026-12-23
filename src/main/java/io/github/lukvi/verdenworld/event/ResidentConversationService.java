package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.VerdenCalendar;
import io.github.lukvi.verdenworld.entity.ResidentProfile;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

/** Primeira camada de diálogo: respostas vêm do perfil e do vínculo individual jogador-morador. */
public final class ResidentConversationService {
    private ResidentConversationService() { }

    public static void begin(ServerPlayerEntity player, VerdenResidentEntity resident) {
        ResidentProfile profile = resident.getResidentProfile();
        PlayerProgressState state = PlayerProgressState.get(player.getServerWorld());
        long day = VerdenCalendar.atWorldTicks(player.getServerWorld().getTime()).dayOfWorld();

        // A interação social precisa ser registrada antes de consultar o vínculo.
        // O estado limita o ganho de afinidade a uma interação por morador, por dia.
        PlayerProgressState.VillagerBond previousBond =
                state.villagerBond(player.getUuid(), resident.getUuid());
        boolean dailyInteraction = previousBond == null || day > previousBond.lastInteractionDay();
        state.interactWithVillager(player.getUuid(), resident.getUuid(), profile.displayName(), day);
        if (dailyInteraction) {
            state.earn(player.getUuid(), io.github.lukvi.verdenworld.core.PlayerProgress.Skill.SOCIAL, 1);
        }
        PlayerProgressState.VillagerBond bond = state.villagerBond(player.getUuid(), resident.getUuid());
        int affinity = bond == null ? 0 : bond.affinity();
        String line = affinity >= 3 ? profile.familiarGreeting() : profile.firstGreeting();
        player.sendMessage(Text.literal(profile.displayName() + ": " + line), false);
        var identity = resident.getIdentity();
        player.sendMessage(Text.literal("Raça: " + identity.race() + "  ·  Classe: "
                + identity.characterClass() + "  ·  Subclasse: " + identity.subclass())
                .formatted(net.minecraft.util.Formatting.GRAY), false);
        if (affinity == 5 || affinity == 10) {
            String milestone = relationshipMilestone(profile.id(), affinity);
            if (!milestone.isEmpty()) {
                player.sendMessage(Text.literal(profile.displayName() + ": " + milestone), false);
            }
        }
        String observation = localObservation(player.getServerWorld().isThundering(),
                player.getServerWorld().isRaining(),
                player.getServerWorld().getTimeOfDay());
        if (!observation.isEmpty()) {
            player.sendMessage(Text.literal(profile.displayName() + ": " + observation), false);
        }
        if (resident.getMaxHealth() - resident.getHealth() >= 2.0F) {
            player.sendMessage(Text.literal(profile.displayName()
                    + ": Levei um ferimento. Se puder compartilhar algo, pão, carne ou peixe cozido, batata assada, maçã e cenoura ajudam."), false);
        }

        Location nearest = VerdenWorldMod.terrain().nearestLocation(player.getBlockX(), player.getBlockZ());
        var regionalNews = state.regionalNews(nearest.region, day, 1);
        if (!regionalNews.isEmpty()) {
            PlayerProgressState.RegionalNews news = regionalNews.get(0);
            String rumor = "moradores locais".equals(news.carrier())
                    ? "Também ouvi falar de " + news.event().title() + "."
                    : "Chegou notícia por " + news.carrier() + ": " + news.event().title() + ".";
            player.sendMessage(Text.literal(profile.displayName() + ": " + rumor), false);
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
