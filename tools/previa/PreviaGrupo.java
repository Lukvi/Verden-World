import io.github.lukvi.verdenworld.core.PartyUi;

import java.awt.Color;
import java.io.File;
import java.util.List;

/** Imagens do painel e da tela do grupo, com dados de exemplo (a fonte é aproximada). */
public final class PreviaGrupo {
    public static void main(String[] args) throws Exception {
        String out = args[0];
        new File(out).mkdirs();
        List<PartyUi.Member> members = List.of(
                new PartyUi.Member("1", "Elandra", "Elfo Noturno", "Mago", "Elementalista", 9, "Curioso", "Amigo",
                        31, 38, "Lutando", "Atacar", "bolt", "frost",
                        List.of("Lança de Gelo", "Tempestade", "Barreira"), "Lança de Gelo", false, false),
                new PartyUi.Member("2", "Borin", "Anão", "Guerreiro", "Berserker", 14, "Corajoso",
                        "Amigo de confiança", 19, 48, "Seguindo", "Defender", "cleave", "steel",
                        List.of("Golpe Pesado", "Fúria"), "", false, false),
                new PartyUi.Member("3", "Nhia", "Pandarino", "Monge", "Curandeiro", 5, "Gentil", "Amigo",
                        0, 30, "Caído", "Defender", "heal", "light", List.of("Toque de Cura"), "", false, false),
                new PartyUi.Member("4", "Tavi", "Contratado", "batedor", "Companheiro", 1, "Falante", "Contrato",
                        20, 20, "Esperando", "", "leap", "wind", List.of(), "", true, true));
        var hud = new PreviaMagia.Canvas(200, 150, new Color(0x3B5C3A));
        PartyUi.hud(hud, 6, 8, members);
        hud.save(out + "/painel.png");
        var screen = new PreviaMagia.Canvas(PartyUi.SCREEN_W + 20, PartyUi.SCREEN_H + 20, new Color(0x223422));
        PartyUi.screen(screen, 10, 10, members, 0, 0, 0);
        screen.save(out + "/tela.png");
    }
}
