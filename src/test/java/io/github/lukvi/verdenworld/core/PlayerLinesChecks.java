package io.github.lukvi.verdenworld.core;

public final class PlayerLinesChecks {
    public static void main(String[] args) {
        for (BondPolicy.Topic topic : BondPolicy.Topic.values())
            for (int roll = 0; roll < 4; roll++)
                if (PlayerLines.of(topic.id, roll).isEmpty()) throw new AssertionError("sem fala: " + topic.id);
        if (!PlayerLines.of("voltar", 0).isEmpty()) throw new AssertionError("voltar não é fala");
        System.out.println("PlayerLinesChecks ok");
    }
}
