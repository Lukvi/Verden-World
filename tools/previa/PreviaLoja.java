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
        ShopUi.screen(screen, 10, 10, "Peixaria", "Berta, vendedora", 23, "", List.of(
                new ShopUi.Offer("Bacalhau cru", 4, 4, 2, 9), new ShopUi.Offer("Salmão cru", 4, 5, 2, 0),
                new ShopUi.Offer("Bacalhau assado", 3, 6, 3, 0), new ShopUi.Offer("Truta defumada", 2, 7, 3, 0),
                new ShopUi.Offer("Vara de pescar", 1, 8, 4, 0), new ShopUi.Offer("Isca de pesca", 4, 4, 2, 0),
                new ShopUi.Offer("Rede de pesca", 1, 30, 15, 0)), 0, 0, 0);
        screen.save(args[0] + "/loja.png");
    }
}
