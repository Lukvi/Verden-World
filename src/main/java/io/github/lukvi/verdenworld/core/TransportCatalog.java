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
                    "Prelúdio e Agouro: mensageira montada, bolsa de sela e estábulo; Verden: cavalos em viagens.",
                    true, false),
            new Vehicle("cargo_cart", Kind.CARGO_CART, "Carroça de carga",
                    "Verden: carroças nas ruas e estradas, cargas cobertas e animais de carga.",
                    true, true),
            new Vehicle("carriage", Kind.CARRIAGE, "Carruagem de passageiros",
                    "Verden: carruagens entre localidades; uma carruagem escura com ornamentos dourados.",
                    false, false),
            new Vehicle("small_sailing_boat", Kind.SMALL_SAILBOAT, "Pequeno barco à vela",
                    "Prelúdio e Agouro: embarcação robusta, velas, leme, mapa de rota e viagem marítima.",
                    false, false),
            new Vehicle("merchant_ship", Kind.MERCHANT_SHIP, "Navio mercante",
                    "Verden: navios com convés, tripulação e carga; Prelúdio e Agouro: navios no porto.",
                    false, false)
    );

    private TransportCatalog() { }
    public static List<Vehicle> vehicles() { return VEHICLES; }
    public static Vehicle byId(String id) {
        return VEHICLES.stream().filter(vehicle -> vehicle.id().equals(id)).findFirst().orElse(null);
    }

    /** Associa ofícios já existentes a transportes terrestres adequados. */
    public static Kind forOccupation(String occupation) {
        if (occupation == null) return null;
        String normalized = occupation.toLowerCase(Locale.ROOT);
        if (normalized.contains("mensageiro")) return Kind.MOUNT;
        if (normalized.contains("carroceiro") || normalized.contains("mercador")
                || normalized.contains("comerciante")) return Kind.CARGO_CART;
        return null;
    }
}
