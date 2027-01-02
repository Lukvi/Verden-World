import io.github.lukvi.verdenworld.core.VoyageUi;

import java.awt.Color;
import java.io.File;
import java.util.List;

/** Imagem das interfaces de viagem com dados de exemplo (a fonte é aproximada). */
public final class PreviaViagem {
    public static void main(String[] args) throws Exception {
        new File(args[0]).mkdirs();
        int w = VoyageUi.SCREEN_W + 20, h = VoyageUi.SCREEN_H + 20;
        var lines = List.of(new VoyageUi.Line("a", "Verfaeg", "38 min", 5, false),
                new VoyageUi.Line("b", "Villaes", "1 h 5 min", 7, false),
                new VoyageUi.Line("c", "Interseção dos Rios", "2 h 21 min", 8, false),
                new VoyageUi.Line("d", "Rodi", "2 h 40 min", 9, false),
                new VoyageUi.Line("e", "Suttbahr", "3 h 2 min", 11, false),
                new VoyageUi.Line("f", "Hjam", "3 h 30 min", 12, false),
                new VoyageUi.Line("g", "Passeio de ida e volta", "3 min", 2, true));
        var counter = new PreviaMagia.Canvas(w, h, new Color(0x3B4A5C));
        VoyageUi.counter(counter, 10, 10, "Viagens de Flerin", 10, "Para onde vamos?", lines, false, 0, 60, 105);
        counter.save(args[0] + "/condutor.png");
        var trip = new PreviaMagia.Canvas(w, h, new Color(0x3B4A5C));
        VoyageUi.trip(trip, 10, 10, "Interseção dos Rios", 0.35, "Faltam 1 h 32 min", false, List.of(
                new VoyageUi.Line("p1", "Dan", "", 0, false), new VoyageUi.Line("p2", "Músico", "", 0, false),
                new VoyageUi.Line("p3", "Cocheiro", "", 0, false)), false, 0, 0);
        trip.save(args[0] + "/painel.png");
        var event = new PreviaMagia.Canvas(w, h, new Color(0x3B4A5C));
        VoyageUi.event(event, 10, 10, "Emboscada!", "Salteadores fecham a estrada e exigem pagamento.", List.of(
                new VoyageUi.Line("x:lutar", "Descer e lutar", "", 0, false),
                new VoyageUi.Line("x:pagar", "Pagar 3 Mønters", "", 0, false),
                new VoyageUi.Line("x:fugir", "Chicotear e fugir", "", 0, false)), 0, 0);
        event.save(args[0] + "/evento.png");
        var hud = new PreviaMagia.Canvas(VoyageUi.HUD_W + 16, VoyageUi.HUD_H + 16, new Color(0x3B4A5C));
        VoyageUi.hud(hud, 8, 8, "Interseção dos Rios", 0.35, "1 h 32 min", false, false, "Y", "Shift");
        hud.save(args[0] + "/barra.png");
    }
}
