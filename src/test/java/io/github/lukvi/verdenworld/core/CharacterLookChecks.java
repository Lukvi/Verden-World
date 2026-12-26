package io.github.lukvi.verdenworld.core;

public final class CharacterLookChecks {
    public static void main(String[] args) {
        Appearance look = Appearance.NONE;
        for (int field = 0; field < Appearance.FIELDS.length; field++) {
            require(Appearance.count(field) <= 16, "cada campo cabe em 4 bits");
            look = look.step(field, -1);
            require(look.get(field) == Appearance.count(field) - 1, "voltar dá a volta");
        }
        require(Appearance.unpack(look.pack()).equals(look), "ida e volta pelo inteiro");
        require(Appearance.unpack(-1).equals(Appearance.unpack(Appearance.unpack(-1).pack())),
                "valores inválidos vindos da rede são corrigidos");

        Appearance off = look.toggleHidden();
        require(off.hidden() && Appearance.unpack(off.pack()).equals(off), "só a skin é salva");
        require(off.step(0, 1).hidden() && off.toggleHidden().equals(look), "as escolhas são mantidas");

        require(!FastTravelPolicy.allowed(false, false, false), "lugar desconhecido");
        require(FastTravelPolicy.allowed(false, true, false) && FastTravelPolicy.allowed(true, false, false),
                "capitais e lugares descobertos");
        require(!FastTravelPolicy.allowed(true, true, true), "lugar pendente");
        require(FastTravelPolicy.price(2000, false) == 0 && FastTravelPolicy.price(25000, false) == 3, "preço");
        require(FastTravelPolicy.price(1_000_000, false) == FastTravelPolicy.MAX_PRICE
                && FastTravelPolicy.price(1_000_000, true) == 0, "teto e criativo");

        // Olhando para o sul (0): o sul fica no centro, o oeste à direita, o leste à esquerda.
        require(Math.abs(CompassPolicy.relative(0, 10, 0)) < 0.01F, "sul no centro");
        require(Math.abs(CompassPolicy.relative(-10, 0, 0) - 90F) < 0.01F, "oeste à direita");
        require(Math.abs(CompassPolicy.relative(10, 0, 0) + 90F) < 0.01F, "leste à esquerda");
        require(Math.abs(CompassPolicy.relative(0, -10, 180)) < 0.01F, "norte no centro olhando para o norte");
        require(Math.abs(CompassPolicy.relative(0, 10, 720)) < 0.01F, "ângulos acumulados");
        require(CompassPolicy.offset(90F, 100) == 100 && CompassPolicy.offset(-170F, 100) == -100, "limites");
        System.out.println("CharacterLookChecks: OK");
    }

    private static void require(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
