package io.github.lukvi.verdenworld.core;

public final class WorkshopSearchPolicyChecks {
    public static void main(String[] args) {
        require(WorkshopSearchPolicy.shouldSearch(0L, Long.MIN_VALUE, 100L),
                "a primeira busca deve ocorrer imediatamente");
        require(!WorkshopSearchPolicy.shouldSearch(99L, 0L, 100L),
                "a busca negativa deve respeitar o intervalo");
        require(WorkshopSearchPolicy.shouldSearch(100L, 0L, 100L),
                "a busca deve ser liberada no limite exato");
        require(WorkshopSearchPolicy.shouldSearch(50L, 100L, 100L),
                "retrocesso do relógio deve liberar nova busca");
        require(!WorkshopSearchPolicy.shouldSearch(100L, 0L, 0L),
                "intervalo zero deve ser rejeitado");
        require(!WorkshopSearchPolicy.shouldSearch(100L, 0L, -1L),
                "intervalo negativo deve ser rejeitado");
        require(!WorkshopSearchPolicy.shouldSearch(Long.MAX_VALUE, Long.MAX_VALUE - 5L, 10L),
                "soma do intervalo não pode sofrer overflow");
        System.out.println("WorkshopSearchPolicyChecks: OK");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
