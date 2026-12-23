package io.github.lukvi.verdenworld.core.sim;

/** Lugar registrado dentro de uma localidade. dx/dz são deslocamentos em blocos a partir do centro dela. */
public record Place(String id, String name, Type type, String locality, String district, int dx, int dz,
                    boolean canon, boolean provisionalPosition, String note) {
    public enum Type { DISTRITO, RESIDENCIA, ESTABELECIMENTO, COMERCIO, PONTO_DE_INTERESSE, ACESSO, ESTRADA }
}
