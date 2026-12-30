import io.github.lukvi.verdenworld.core.CrimeUi;
import io.github.lukvi.verdenworld.core.PartyUi;

import java.awt.Color;
import java.io.File;
import java.util.List;

/** Imagem da voz de prisão com dados de exemplo (a fonte é aproximada). */
public final class PreviaCrime {
    public static void main(String[] args) throws Exception {
        new File(args[0]).mkdirs();
        var screen = new PreviaMagia.Canvas(PartyUi.SCREEN_W + 20, PartyUi.SCREEN_H + 20, new Color(0x3B4A5C));
        CrimeUi.screen(screen, 10, 10, new CrimeUi.Arrest("Jord", 9,
                List.of("Invasão de castelo", "Roubo", "Agressão"), 23), 0, 0);
        screen.save(args[0] + "/prisao.png");
    }
}
