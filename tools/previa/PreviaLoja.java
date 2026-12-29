import io.github.lukvi.verdenworld.core.PartyUi;
import io.github.lukvi.verdenworld.core.ShopUi;

import java.awt.Color;
import java.io.File;
import java.util.List;

/** Imagem da tela de loja com dados de exemplo (a fonte é aproximada; os ícones só aparecem no jogo). */
public final class PreviaLoja {
    public static void main(String[] args) throws Exception {
        new File(args[0]).mkdirs();
        var screen = new PreviaMagia.Canvas(PartyUi.SCREEN_W + 20, PartyUi.SCREEN_H + 20, new Color(0x3B4A5C));
        ShopUi.screen(screen, 10, 10, new ShopUi.Counter("Peixaria", "Berta, vendedora", 23, "", List.of("balcao", "trabalho"), "balcao",
                List.of(new ShopUi.Offer("Bacalhau cru", 4, 4, 2, 9, ""), new ShopUi.Offer("Salmão cru", 4, 5, 2, 0, ""),
                        new ShopUi.Offer("Bacalhau assado", 3, 6, 3, 0, ""), new ShopUi.Offer("Truta defumada", 2, 7, 3, 0, ""),
                        new ShopUi.Offer("Vara de pescar", 1, 8, 4, 0, ""), new ShopUi.Offer("Isca de pesca", 4, 4, 2, 0, ""),
                        new ShopUi.Offer("Rede de pesca", 1, 30, 15, 0, "")), List.of(), List.of(), null), 0, 0, 0);
        screen.save(args[0] + "/loja.png");
        var dice = new PreviaMagia.Canvas(PartyUi.SCREEN_W + 20, PartyUi.SCREEN_H + 20, new Color(0x3B4A5C));
        ShopUi.screen(dice, 10, 10, new ShopUi.Counter("Taverna do Corvo", "Ciro · joga dados", 28,
                "Você ganhou 5 Monters!", List.of(), "dados", List.of(),
                List.of("Dois dados para cada um. Maior soma leva; empate é da casa. Quanto vai apostar?"),
                List.of(new ShopUi.Action("apostar:2", "Apostar 2"), new ShopUi.Action("apostar:5", "Apostar 5"),
                        new ShopUi.Action("apostar:10", "Apostar 10")), new int[] {6, 4, 2, 5}), 0, 0, 0);
        dice.save(args[0] + "/dados.png");
        var shady = new PreviaMagia.Canvas(PartyUi.SCREEN_W + 20, PartyUi.SCREEN_H + 20, new Color(0x3B4A5C));
        ShopUi.screen(shady, 10, 10, new ShopUi.Counter(ShopUi.SHADY_TITLE, "Encapuzado · sussurra", 28,
                "Fale baixo. Nada disso esteve aqui.", List.of(), "balcao",
                List.of(new ShopUi.Offer("Fragmento arcano", 2, 11, 0, 0, ""), new ShopUi.Offer("Essência de aura", 1, 14, 0, 0, ""),
                        new ShopUi.Offer("Poção de cura", 1, 11, 0, 1, ""), new ShopUi.Offer("Pérola do Ender", 1, 18, 0, 0, "")),
                List.of(), List.of(), null), 0, 0, 0);
        shady.save(args[0] + "/contrabando.png");
    }
}
