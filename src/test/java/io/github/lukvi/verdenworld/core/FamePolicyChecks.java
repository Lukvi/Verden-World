package io.github.lukvi.verdenworld.core;

public final class FamePolicyChecks {
    public static void main(String[] args) {
        require(FamePolicy.unlocked(new FamePolicy.Deeds(0, 0, 0, 0, 0, 0, 0, 0, 0)).isEmpty(), "começa sem títulos");
        require(FamePolicy.unlocked(new FamePolicy.Deeds(9, 9, 9, 9, 9, 9, 9, 9, 100)).equals(FamePolicy.TITLES), "todos");
        for (String title : FamePolicy.TITLES) require(!FamePolicy.howToEarn(title).isEmpty(), "como ganhar");
        require(FamePolicy.rank(9).equals("Desconhecido") && FamePolicy.rank(75).equals("Herói"), "patamares");
        require(FamePolicy.reward(20, 0) == 20 && FamePolicy.reward(20, 30) == 24, "bônus de recompensa");
        require(FamePolicy.greeting(0, "Caçador", false).isEmpty(), "desconhecido não é reconhecido");
        require(FamePolicy.greeting(60, "Caçador", true).contains("Caçador"), "guarda usa o título");
        require(!FamePolicy.greeting(30, "", false).isBlank(), "sem título escolhido");
        System.out.println("FamePolicyChecks: OK");
    }

    private static void require(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
