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
        check(RelationshipMilestonePolicy.shouldAnnounce(24, 26),
                "deve anunciar um marco ultrapassado por ganho de afinidade");
        check(RelationshipMilestonePolicy.shouldAnnounce(4, 6),
                "deve anunciar mesmo quando um ganho atravessa um marco");
        check(RelationshipMilestonePolicy.highestCrossedMilestone(9, 26) == 25,
                "um ganho que cruza vários marcos deve anunciar o maior estágio alcançado");
        check(RelationshipMilestonePolicy.highestCrossedMilestone(49, 100) == 100,
                "um ganho grande deve anunciar o maior marco alcançado");
        check(RelationshipMilestonePolicy.highestCrossedMilestone(10, 10) == -1,
                "afinidade estável não cruza marcos");
        check(!RelationshipMilestonePolicy.shouldAnnounce(0, 1),
                "a primeira apresentação não é um marco");
        check(!RelationshipMilestonePolicy.shouldAnnounce(6, 5),
                "redução de afinidade não anuncia marco");
        check(RelationshipMilestonePolicy.reputationReward(5) == 1,
                "o primeiro vínculo deve conceder reputação local modesta");
        check(RelationshipMilestonePolicy.reputationReward(10) == 1,
                "o segundo marco deve conceder reputação local");
        check(RelationshipMilestonePolicy.reputationReward(25) == 2,
                "a amizade próxima deve conceder reputação maior");
        check(RelationshipMilestonePolicy.reputationReward(50) == 2,
                "a amizade profunda mantém recompensa controlada");
        check(RelationshipMilestonePolicy.reputationReward(100) == 3,
                "o vínculo máximo concede a maior recompensa prevista");
        check(RelationshipMilestonePolicy.reputationReward(0) == 0
                        && RelationshipMilestonePolicy.reputationReward(15) == 0,
                "marcos inexistentes não concedem reputação");
                System.out.println("RelationshipMilestonePolicyChecks: OK");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
