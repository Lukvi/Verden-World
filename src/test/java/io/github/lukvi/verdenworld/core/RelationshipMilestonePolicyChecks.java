package io.github.lukvi.verdenworld.core;

public final class RelationshipMilestonePolicyChecks {
    private RelationshipMilestonePolicyChecks() { }

    public static void main(String[] args) {
        check(RelationshipMilestonePolicy.shouldAnnounce(4, 5),
                "deve anunciar ao alcançar o primeiro marco");
        check(!RelationshipMilestonePolicy.shouldAnnounce(5, 5),
                "não deve repetir o marco na mesma afinidade");
        check(RelationshipMilestonePolicy.shouldAnnounce(9, 10),
                "deve anunciar ao alcançar o segundo marco");
        check(!RelationshipMilestonePolicy.shouldAnnounce(10, 10),
                "não deve repetir o segundo marco");
        check(RelationshipMilestonePolicy.shouldAnnounce(24, 25),
                "deve anunciar o marco de amizade próxima");
        check(RelationshipMilestonePolicy.shouldAnnounce(49, 50),
                "deve anunciar o marco de amizade profunda");
        check(RelationshipMilestonePolicy.shouldAnnounce(99, 100),
                "deve anunciar o marco máximo de afinidade");
        check(!RelationshipMilestonePolicy.shouldAnnounce(24, 26),
                "não deve anunciar marco ultrapassado por alteração de afinidade");
        check(!RelationshipMilestonePolicy.shouldAnnounce(4, 6),
                "não deve anunciar um marco que não foi alcançado exatamente");
        check(!RelationshipMilestonePolicy.shouldAnnounce(0, 1),
                "a primeira apresentação não é um marco");
        check(!RelationshipMilestonePolicy.shouldAnnounce(6, 5),
                "redução de afinidade não anuncia marco");
        System.out.println("RelationshipMilestonePolicyChecks: OK");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
