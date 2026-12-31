import io.github.lukvi.verdenworld.core.EventUi;

import java.awt.Color;

/** Imagem do painel de acontecimento e das faixas. Uso: bash tools/previa/eventos.sh PASTA */
public final class PreviaEventos {
    public static void main(String[] args) throws Exception {
        var screen = new PreviaMagia.Canvas(427, 240, new Color(0x6E8AA8));
        EventUi.card(screen, 72, "PEGA LADRÃO!", "Alcance o ladrão antes que ele suma", 0.7, 14, 0.6F, 1.0F,
                0xFFE8705C);
        EventUi.banner(screen, 427, 40, "LADRÃO APANHADO", "+11 Mønters   ·   +4 de fama", 0xFFF0C25C, 0.5F);
        screen.save(args[0] + "/acontecimento.png");
        var duel = new PreviaMagia.Canvas(427, 240, new Color(0x6E8AA8));
        EventUi.versus(duel, 427, 68, "Lukvi", "Brann, o Punho Torto", "Quer a revanche", 2, 1, 0.5F);
        duel.save(args[0] + "/confronto.png");
    }
}
