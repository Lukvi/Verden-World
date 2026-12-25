package io.github.lukvi.verdenworld.core;

public final class DialogueTextPolicyChecks {
    public static void main(String[] args) {
        var lines = DialogueTextPolicy.wrap("um dois tres quatro", 8, String::length);
        expect(lines.equals(java.util.List.of("um dois", "tres", "quatro")), "quebra");
        expect(DialogueTextPolicy.length(lines, 2) == 11, "limite de linhas");
        expect(DialogueTextPolicy.reveal(lines, 8, 9).equals(java.util.List.of("um dois", "tr")), "parcial");
        expect(DialogueTextPolicy.reveal(lines, 8, 0).isEmpty(), "vazio");
        System.out.println("DialogueTextPolicyChecks: OK");
    }

    private static void expect(boolean ok, String label) {
        if (!ok) throw new AssertionError(label);
    }
}
