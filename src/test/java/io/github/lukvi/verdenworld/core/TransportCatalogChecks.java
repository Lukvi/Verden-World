package io.github.lukvi.verdenworld.core;

public final class TransportCatalogChecks {
    public static void main(String[] args) {
        check(TransportCatalog.vehicles().size() == 5, "cinco referências de transporte devem estar catalogadas");
        check(TransportCatalog.byId("horse") != null && TransportCatalog.byId("horse").implemented(),
                "montaria deve estar implementada");
        check(TransportCatalog.byId("cargo_cart") != null && TransportCatalog.byId("cargo_cart").implemented(),
                "carroça deve estar implementada");
        check(TransportCatalog.byId("carriage") != null && !TransportCatalog.byId("carriage").implemented(),
                "carruagem de passageiros deve permanecer pendente");
        check(TransportCatalog.byId("small_sailing_boat") != null
                        && !TransportCatalog.byId("small_sailing_boat").implemented(),
                "barco à vela deve permanecer pendente");
        check(TransportCatalog.byId("merchant_ship") != null
                        && !TransportCatalog.byId("merchant_ship").implemented(),
                "navio mercante deve permanecer pendente");
        check(TransportCatalog.forOccupation("Mensageiro") == TransportCatalog.Kind.MOUNT,
                "mensageiro deve receber montaria");
        check(TransportCatalog.forOccupation("Carroceiro") == TransportCatalog.Kind.CARGO_CART,
                "carroceiro deve receber carroça");
        check(TransportCatalog.forOccupation("Mercador") == TransportCatalog.Kind.CARGO_CART,
                "mercador deve receber carroça");
        check(TransportCatalog.forOccupation("Marinheiro") == null,
                "marinheiro não deve receber transporte terrestre automaticamente");
        System.out.println("TransportCatalogChecks: OK");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new IllegalStateException(message);
    }
}
