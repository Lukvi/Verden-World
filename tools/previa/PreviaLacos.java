import io.github.lukvi.verdenworld.core.BondPolicy;
import io.github.lukvi.verdenworld.core.BondUi;
import io.github.lukvi.verdenworld.core.PartyUi;
import io.github.lukvi.verdenworld.core.PlayersUi;
import io.github.lukvi.verdenworld.core.SocialPolicy;

import java.awt.Color;
import java.io.File;
import java.util.List;

/** Imagens da conversa e da tela de laços, com dados de exemplo (a fonte é aproximada). */
public final class PreviaLacos {
    public static void main(String[] args) throws Exception {
        String out = args[0];
        new File(out).mkdirs();
        var talk = new PreviaMagia.Canvas(420, 190, new Color(0x3B5C3A));
        var layout = BondUi.dialogue(talk, 420, 215, List.of(
                "Que bom que perguntou. Pouca gente pergunta, e eu gosto de contar."), List.of(
                new String[] {"historia", "Contar uma história"}, new String[] {"piada", "Fazer uma piada"},
                new String[] {"elogio", "Elogiar"}, new String[] {"vida", "Perguntar da vida"},
                new String[] {"conselho", "Pedir conselho"}, new String[] {"flerte", "Flertar"},
                new String[] {"voltar", "Voltar"}));
        BondUi.dialogue(talk, layout, new BondUi.Card("Elandra", "Elfo Noturno · Mago · Vale das Sereias", "Namorando",
                38, "DATING", "Gentil", 2), 0, 0);
        talk.text("(retrato)", layout.portraitX() + 10, layout.portraitY() + 34, 0xFF6E6480);
        talk.save(out + "/conversa.png");

        var screen = new PreviaMagia.Canvas(PartyUi.SCREEN_W + 20, PartyUi.SCREEN_H + 20, new Color(0x223422));
        BondUi.ties(screen, 10, 10, List.of(
                new BondUi.Tie("Elandra", "Namorando", 38, "DATING", "Gentil", "Moradora · Vale das Sereias",
                        "Perguntar da vida, Contar uma história", "", "flores e mel",
                        "Noivado: amizade 38/45 · dias juntos 2/3"),
                new BondUi.Tie("Borin", "Amigo", 17, "NONE", "Corajoso", "Viajante", "Contar uma história",
                        "", "ferro, espada, flechas e escudo", "Namoro: amizade 17/30 · flertes 0/3"),
                new BondUi.Tie("Nhia", "Colega", 6, "NONE", "Ranzinza", "Vendedora", "Pedir conselho",
                        "Fazer uma piada", "", "Converse e dê presentes para virarem amigos.")), 0, 0, 0, 0);
        screen.save(out + "/lacos.png");
        var players = new PreviaMagia.Canvas(PartyUi.SCREEN_W + 20, PartyUi.SCREEN_H + 20, new Color(0x223422));
        var actions = SocialPolicy.actions(new SocialPolicy.Pair(true, BondPolicy.Status.DATING, true, false, false,
                false));
        PlayersUi.screen(players, 10, 10, List.of(
                new PlayersUi.Other("1", "Marina_BR", "Fada · Curandeiro", "Namorando", "DATING", true, false,
                        "convidou você para o grupo", actions),
                new PlayersUi.Other("2", "Kael", "Troll · Guerreiro", "Amigos", "NONE", true, true, "", actions),
                new PlayersUi.Other("3", "DudaCraft", "Ainda sem ficha", "Conhecidos", "NONE", false,
                        false, "", actions)), 0, 0, 0, 0);
        players.save(out + "/jogadores.png");
    }
}
