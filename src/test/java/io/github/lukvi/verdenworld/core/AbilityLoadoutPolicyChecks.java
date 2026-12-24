package io.github.lukvi.verdenworld.core;

import java.util.List;

public final class AbilityLoadoutPolicyChecks {
    public static void main(String[] args) {
        var initial = AbilityLoadoutPolicy.equip(List.of("fire", "", "heal", ""), "ice", 1, 4);
        require(initial.valid(), "habilidade conhecida deve ocupar espaço válido");
        require(initial.slots().equals(List.of("fire", "ice", "heal", "")),
                "equipar habilidade nova deve preservar os outros espaços");

        var moved = AbilityLoadoutPolicy.equip(initial.slots(), "fire", 3, 4);
        require(moved.valid(), "habilidade equipada deve poder ser movida");
        require(moved.slots().equals(List.of("", "ice", "heal", "fire")),
                "mover habilidade deve liberar o espaço anterior e evitar duplicação");

        var repeated = AbilityLoadoutPolicy.equip(moved.slots(), "fire", 3, 4);
        require(repeated.valid() && repeated.slots().equals(moved.slots()),
                "reequipar no mesmo espaço não deve alterar a configuração");

        var legacyDuplicates = AbilityLoadoutPolicy.equip(List.of("fire", "fire", "heal", "heal"),
                "wind", 3, 4);
        require(legacyDuplicates.slots().equals(List.of("fire", "", "heal", "wind")),
                "barras antigas devem remover duplicatas sem perder a primeira ocorrência");

        var padded = AbilityLoadoutPolicy.equip(List.of("fire"), "heal", 2, 4);
        require(padded.slots().equals(List.of("fire", "", "heal", "")),
                "listas curtas devem ser completadas até o número de espaços");

        var truncated = AbilityLoadoutPolicy.equip(List.of("fire", "ice", "heal", "wind", "extra"),
                "wind", 0, 4);
        require(truncated.slots().equals(List.of("wind", "ice", "heal", "")),
                "espaços além do limite não devem ser persistidos");

        require(!AbilityLoadoutPolicy.equip(List.of(), "fire", -1, 4).valid(),
                "índice negativo deve ser rejeitado");
        require(!AbilityLoadoutPolicy.equip(List.of(), "fire", 4, 4).valid(),
                "índice fora da barra deve ser rejeitado");
        require(!AbilityLoadoutPolicy.equip(List.of(), " ", 0, 4).valid(),
                "identificador vazio deve ser rejeitado");
        require(!AbilityLoadoutPolicy.equip(List.of(), "fire", 0, 0).valid(),
                "barra sem espaços deve ser rejeitada");
        System.out.println("AbilityLoadoutPolicyChecks: OK");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
