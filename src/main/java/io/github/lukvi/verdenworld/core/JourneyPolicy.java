package io.github.lukvi.verdenworld.core;

import java.util.List;

/** O começo de quem chega sem nada: onde nascer e os primeiros objetivos. */
public final class JourneyPolicy {
    private JourneyPolicy() { }

    public record Birthplace(String id, String name, String region, String line, int color) { }

    public static final List<Birthplace> BIRTHPLACES = List.of(
            new Birthplace("jord", "Jord", "Capital do Sul", "Porto grande e noites movimentadas.", 0xFF6FA8DC),
            new Birthplace("flerin", "Flerin", "Capital do Leste", "Areia, caravanas e mercadores.", 0xFFE8B45C),
            new Birthplace("veroogh", "Veroogh", "Capital do Norte", "Soldados, estandartes e frio.", 0xFFB9D6E8),
            new Birthplace("montainezz", "Montainezz", "Montanhas do Norte", "Cidade alta, de sol o ano todo.", 0xFFF2E3A0),
            new Birthplace("geerd", "Geerd", "Vila do Norte", "Vida pequena e sossegada.", 0xFF8FC98A),
            new Birthplace("villaes", "Villaes", "Vila do Leste", "Um começo simples, longe da corte.", 0xFFD99BC4));

    public static Birthplace birthplace(String id) {
        for (Birthplace place : BIRTHPLACES) if (place.id().equals(id)) return place;
        return null;
    }

    /** Aonde a seta leva em cada passo. */
    public enum Place { NOBODY, COUNTER, LODGING, SMITH, BOARD }

    public record Step(String title, String hint, Place place, int reward) { }

    public static final List<Step> STEPS = List.of(
            new Step("Rosto novo na cidade", "Converse com um morador (botão direito).", Place.NOBODY, 5),
            new Step("O primeiro trabalho",
                    "Num balcão, abra \"Trabalho\", aceite um e entregue.", Place.COUNTER, 10),
            new Step("Um teto para a noite",
                    "Alugue um quarto numa estalagem ou taverna (" + InnPolicy.PRICE + " Monters).", Place.LODGING, 6),
            new Step("Não ande desarmado", "Consiga uma arma ou uma peça de armadura.", Place.SMITH, 8),
            new Step("Faça um nome", "Conclua 3 trabalhos no comércio.", Place.COUNTER, 25),
            new Step("Tenha um ofício", "Assine uma vaga num quadro de avisos (há um em cada taverna).",
                    Place.BOARD, 20));

    /** O que o jogador já fez, visto de uma vez. */
    public record Facts(boolean talked, int jobs, boolean lodged, boolean armed, boolean hired) { }

    public static boolean done(int step, Facts facts) {
        return switch (step) {
            case 0 -> facts.talked();
            case 1 -> facts.jobs() >= 1;
            case 2 -> facts.lodged();
            case 3 -> facts.armed();
            case 4 -> facts.jobs() >= 3;
            case 5 -> facts.hired();
            default -> false;
        };
    }
}
