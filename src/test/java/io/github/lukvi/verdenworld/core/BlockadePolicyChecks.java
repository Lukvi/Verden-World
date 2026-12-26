package io.github.lukvi.verdenworld.core;

public final class BlockadePolicyChecks {
    public static void main(String[] args) {
        require(!BlockadePolicy.active(0, -1), "o mundo não começa bloqueado");
        require(BlockadePolicy.active(3, -1) && BlockadePolicy.active(10, -1), "um dia por semana");
        require(!BlockadePolicy.active(4, -1), "a ponte reabre no dia seguinte");
        require(BlockadePolicy.active(5, 5), "dia forçado por comando");
        require(BlockadePolicy.day(23999) == 0 && BlockadePolicy.day(24000) == 1, "contagem de dias");
        System.out.println("BlockadePolicyChecks: OK");
    }

    private static void require(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
