package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.QuestPolicy;
import io.github.lukvi.verdenworld.player.ErrandState;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Conta as caçadas e descreve cada encargo. */
public final class QuestProgressService {
    private QuestProgressService() { }

    public static void register() {
        ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register((world, killer, killed) -> {
            if (!(killer instanceof ServerPlayerEntity player)) return;
            String id = Registries.ENTITY_TYPE.getId(killed.getType()).toString();
            ErrandState state = ErrandState.get(world);
            for (ErrandState.Active errand : state.active(player.getUuid())) {
                if (!QuestPolicy.HUNT.equals(errand.kind()) || errand.progress() >= errand.amount()
                        || !QuestPolicy.countsAsPrey(errand.target(), id)) continue;
                ErrandState.Active next = errand.advanced();
                state.update(player.getUuid(), errand, next);
                player.sendMessage(Text.literal(next.progress() < next.amount()
                        ? "Caçada: " + next.progress() + " de " + next.amount() + " " + QuestPolicy.preyName(next.target())
                        : "Caçada concluída. Volte para receber."), true);
                break; // cada abate conta para um encargo só
            }
        });
    }

    static String describe(ErrandState.Active errand) {
        String home = placeName(errand.settlement());
        String reward = " (" + errand.monters() + " Mønters)";
        return switch (errand.kind()) {
            case QuestPolicy.HUNT -> "Caçar " + QuestPolicy.preyName(errand.target()) + ": " + errand.progress()
                    + "/" + errand.amount() + ", voltar a " + home + reward;
            case QuestPolicy.DELIVERY -> "Entregar encomenda de " + home + " em " + placeName(errand.target()) + reward;
            default -> "Levar " + errand.amount() + " × "
                    + Registries.ITEM.get(Identifier.of(errand.itemId())).getName().getString()
                    + " a " + home + reward;
        };
    }

    private static String placeName(String id) {
        Location location = id == null ? null : VerdenWorldMod.terrain().byId.get(id);
        return location == null ? "um povoado" : location.name;
    }
}
