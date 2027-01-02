import io.github.lukvi.verdenworld.core.ChronicleUi;
import io.github.lukvi.verdenworld.core.EventUi;

import java.awt.Color;
import java.util.List;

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
        var cup = new PreviaMagia.Canvas(427, 240, new Color(0x6E8AA8));
        EventUi.versus(cup, 427, 68, "Lukvi", "Ysa", "Final", -1, 0, 0.5F);
        EventUi.ladder(cup, 427, 124, new String[]{"Quartas", "Semifinal", "Final"}, 2);
        cup.save(args[0] + "/torneio.png");
        var book = new PreviaMagia.Canvas(427, 240, new Color(0x3A4A3A));
        ChronicleUi.book(book, 13, 10, new ChronicleUi.Data("Lukvi", "Pega-Ladrão", List.of(
                new ChronicleUi.Feat("Ladrões apanhados", 4), new ChronicleUi.Feat("Duelos vencidos", 3),
                new ChronicleUi.Feat("Crianças achadas", 1), new ChronicleUi.Feat("Encargos feitos", 6),
                new ChronicleUi.Feat("Caçadas", 0), new ChronicleUi.Feat("Entregas", 2)), List.of(
                new ChronicleUi.Person("Ysa", "Rival", 1, 2), new ChronicleUi.Person("Marek Vell", "Ladrão", 2, 1),
                new ChronicleUi.Person("Brann", "Amigo", 0, 0)), List.of(
                "Dia 9: Brann agora é seu amigo.", "Dia 8: Lukvi apanhou Marek Vell em plena rua.",
                "Dia 7: Ysa levou a melhor na praça.", "Dia 5: Lia veio agradecer, de presente na mão.",
                "Dia 4: Lukvi devolveu uma criança perdida à família.")));
        book.save(args[0] + "/cronica.png");
        var birth = new PreviaMagia.Canvas(427, 240, new Color(0x6E8AA8));
        io.github.lukvi.verdenworld.core.JourneyUi.birthplaces(birth, 427, 240, 1);
        birth.save(args[0] + "/nascimento.png");
        var goal = new PreviaMagia.Canvas(427, 240, new Color(0x6E8AA8));
        io.github.lukvi.verdenworld.core.JourneyUi.tracker(goal, 427 - 156, 60, 1, 0.7, 34, 0.0F);
        goal.save(args[0] + "/objetivo.png");
        var shift = new PreviaMagia.Canvas(427, 240, new Color(0x6E8AA8));
        io.github.lukvi.verdenworld.core.ShiftUi.card(shift, 427 - 156, 60, "Oficial Guarda", List.of(
                new io.github.lukvi.verdenworld.core.ShiftUi.Line("Ir: Padaria da Praça", "", true, false),
                new io.github.lukvi.verdenworld.core.ShiftUi.Line("Ir: Forja Velha", "", false, true),
                new io.github.lukvi.verdenworld.core.ShiftUi.Line("Abater monstros", "1/4", false, false)),
                "", -0.9, 52, 63, 0xFFB9B4E8);
        shift.save(args[0] + "/expediente.png");
        var talk = new PreviaMagia.Canvas(427, 240, new Color(0x5A7050));
        var guild = io.github.lukvi.verdenworld.core.GuildPolicy.Guild.CACADORES;
        String speech = io.github.lukvi.verdenworld.core.GuildPolicy.chapter(guild, 2).intro();
        io.github.lukvi.verdenworld.core.GuildUi.story(talk, 427, 240, guild.master, guild.role, "3. O preço da pele",
                speech, speech.length(), List.of("Vender à Liga", "Avisar os Vigias", "Agora não"), 1, guild.color);
        talk.save(args[0] + "/guilda.png");
        var heaven = new PreviaMagia.Canvas(427, 240, new Color(0x5A7050));
        var progress = io.github.lukvi.verdenworld.core.PlayerProgress.empty();
        for (var skill : io.github.lukvi.verdenworld.core.PlayerProgress.Skill.values())
            progress = progress.earning(skill, skill.ordinal() % 3 == 0 ? 700 : 300);
        io.github.lukvi.verdenworld.core.SkyUi.sky(heaven, 427, 240, progress,
                java.util.Set.of("braco", "couraca", "passo", "verde"), new int[] {0, 2}, 10);
        heaven.save(args[0] + "/ceu.png");
    }
}
