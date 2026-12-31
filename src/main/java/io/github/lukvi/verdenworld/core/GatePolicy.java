package io.github.lukvi.verdenworld.core;

/** Controle de entrada das cidades: onde fica o posto e quando alguém passou por ele. Java puro. */
public final class GatePolicy {
    /** Passagem: quem entrou na cidade, quem saiu dela, ou ninguém. */
    public enum Crossing { NONE, IN, OUT }

    /** A que distância do posto os porteiros aparecem, e quão perto da linha a passagem é vista. */
    public static final double POSTED = 56.0, WATCHED = 14.0;

    private GatePolicy() { }

    /**
     * Compara duas posições seguidas. O posto marca o raio da cidade naquela estrada:
     * passar dele para dentro é entrar, para fora é sair. Longe do posto ninguém vê.
     */
    public static Crossing crossing(double cityX, double cityZ, double gateX, double gateZ,
                                    double fromX, double fromZ, double toX, double toZ) {
        if (Math.hypot(toX - gateX, toZ - gateZ) > WATCHED) return Crossing.NONE;
        double line = Math.hypot(gateX - cityX, gateZ - cityZ);
        double before = Math.hypot(fromX - cityX, fromZ - cityZ), after = Math.hypot(toX - cityX, toZ - cityZ);
        if (before > line && after <= line) return Crossing.IN;
        if (before <= line && after > line) return Crossing.OUT;
        return Crossing.NONE;
    }

    /** O que o porteiro diz a quem entra, conforme a ficha e a hora (0 a 23999). */
    public static String greeting(String city, boolean wanted, long time, int visits) {
        if (wanted) return "É a cara do cartaz! Guardas!";
        long hour = Math.floorMod(time, 24000L);
        if (hour >= 13000 && hour < 23000) return "Chegando a esta hora? Sem arruaça em " + city + ".";
        return visits > 1 ? "De volta a " + city + ". Pode passar." : "Bem-vindo a " + city + ". Anotado no registro.";
    }
}
