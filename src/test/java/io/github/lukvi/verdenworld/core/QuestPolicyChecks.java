package io.github.lukvi.verdenworld.core;

import java.util.HashSet;
import java.util.List;
import java.util.UUID;

public final class QuestPolicyChecks {
    public static void main(String[] args) {
        var places = List.of(new QuestPolicy.Destination("okse", "Okse", 20000));
        var kinds = new HashSet<String>();
        for (int i = 0; i < 60; i++) {
            UUID giver = new UUID(i * 977L, i);
            var quest = QuestPolicy.offer("flerin", giver, 4, places);
            require(quest.equals(QuestPolicy.offer("flerin", giver, 4, places)), "pedido estável no dia");
            require(quest.amount() > 0 && quest.monters() > 0 && !quest.request().isBlank(), "pedido completo");
            if (quest.kind().equals(QuestPolicy.DELIVERY))
                require(quest.monters() > 2 * FastTravelPolicy.price(20000, false), "a entrega paga a viagem");
            kinds.add(quest.kind());
            require(!QuestPolicy.offer("flerin", giver, 4, List.of()).kind().equals(QuestPolicy.DELIVERY),
                    "sem destino não há entrega");
        }
        require(kinds.size() == 3, "os três tipos aparecem");
        require(QuestPolicy.countsAsPrey("verden_world:bandit", "verden_world:bandit_archer"), "arqueiro é bandido");
        require(!QuestPolicy.countsAsPrey("minecraft:zombie", "minecraft:zombie_villager"), "alvo exato");
        System.out.println("QuestPolicyChecks: OK");
    }

    private static void require(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
