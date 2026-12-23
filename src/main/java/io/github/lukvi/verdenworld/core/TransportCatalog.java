package io.github.lukvi.verdenworld.core;

import java.util.List;
import java.util.Locale;

/** Veículos identificados nos livros, separados das adaptações implementadas no Minecraft. */
public final class TransportCatalog {
    public enum Kind { MOUNT, CARGO_CART, CARRIAGE, SMALL_SAILBOAT, MERCHANT_SHIP }
    public record Vehicle(String id, Kind kind, String name, String bookBasis,
                          boolean implemented, boolean gameplayAdaptation) { }

    private static final List<Vehicle> VEHICLES = List.of(
            new Vehicle("horse", Kind.MOUNT, "Cavalo de montaria",
                    "Prelúdio e Agouro: mensageira montada, bolsa de sela e estábulo; verden.txt: cavalos em viagens.",
                    true, false),
            new Vehicle("cargo_cart", Kind.CARGO_CART, "Carroça de carga",
                    "verden.txt: carroças nas ruas e estradas, cargas, suprimentos e comboios.",
                    true, true),
            new Vehicle("carriage", Kind.CARRIAGE, "Carruagem de passageiros",
                    "verden.txt: carruagem entre localidades, madeira escura, detalhes dourados e parelha de cavalos brancos.",
                    true, true),
            new Vehicle("small_sailing_boat", Kind.SMALL_SAILBOAT, "Pequeno barco à vela",
                    "Prelúdio e Agouro: barco robusto, velas, leme, mapa de rota, navegador e viagem de vários dias.",
                    true, true),
            new Vehicle("merchant_ship", Kind.MERCHANT_SHIP, "Navio mercante",
                    "verden.txt: navios atracados, convés, marinheiros, caixas, barris, redes e suprimentos.",
                    true, true)
    );

    private TransportCatalog() { }
    public static List<Vehicle> vehicles() { return VEHICLES; }
    public static Vehicle byId(String id) {
        return VEHICLES.stream().filter(vehicle -> vehicle.id().equals(id)).findFirst().orElse(null);
    }

    /** Associa os ofícios portuários e terrestres já existentes aos veículos apropriados. */
    public static Kind forOccupation(String occupation) {
        if (occupation == null) return null;
        String normalized = occupation.toLowerCase(Locale.ROOT);
        if (normalized.contains("mensageiro")) return Kind.MOUNT;
        if (normalized.contains("cocheiro") || normalized.contains("condutor de carruagem"))
            return Kind.CARRIAGE;
        if (normalized.contains("capitão mercante")) return Kind.MERCHANT_SHIP;
        if (normalized.contains("marinheiro") || normalized.contains("barqueiro"))
            return Kind.SMALL_SAILBOAT;
        if (normalized.contains("carroceiro") || normalized.contains("mercador")
                || normalized.contains("comerciante")) return Kind.CARGO_CART;
        return null;
    }
}
