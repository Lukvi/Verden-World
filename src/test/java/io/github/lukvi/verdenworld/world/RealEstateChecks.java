package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.PropertyPolicy;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

import java.util.HashSet;
import java.util.Set;

public final class RealEstateChecks {
    public static void main(String[] args) throws Exception {
        require(PropertyPolicy.price(PropertyPolicy.Kind.LOT, false, 0) == 30, "preço do lote");
        require(PropertyPolicy.price(PropertyPolicy.Kind.LOT, true, 0) == 60, "capital custa o dobro");
        require(PropertyPolicy.price(PropertyPolicy.Kind.MANOR, false, 100) < 200, "fama dá desconto");
        require(PropertyPolicy.direction(10, 0).equals("a leste"), "leste");
        require(PropertyPolicy.direction(0, -10).equals("ao norte"), "norte");
        require(PropertyPolicy.direction(-7, 7).equals("a sudoeste"), "sudoeste");

        VerdenTerrain terrain = VerdenTerrain.loadFromDir(java.nio.file.Path.of(args[0]));
        Set<String> ids = new HashSet<>();
        int places = 0, houses = 0, lots = 0;
        StringBuilder empty = new StringBuilder();
        for (Location at : terrain.locations) {
            if (at.pending || !at.isSettlement()) continue;
            var offers = RealEstate.offers(terrain, at);
            places++;
            if (offers.isEmpty()) empty.append(at.id).append(' ');
            for (RealEstate.Offer offer : offers) {
                require(ids.add(offer.id()), "identificador repetido: " + offer.id());
                require(offer.maxX() > offer.minX() && offer.maxZ() > offer.minZ(), "área: " + offer.id());
                if (offer.kind() == PropertyPolicy.Kind.LOT) lots++;
                else houses++;
            }
        }
        require(houses > 20 && lots > 15, "pouco à venda: " + houses + " casas, " + lots + " lotes");
        System.out.println("RealEstateChecks: OK (" + places + " lugares, " + houses + " casas, " + lots
                + " lotes; sem oferta: " + empty.toString().trim() + ")");
    }

    private static void require(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
