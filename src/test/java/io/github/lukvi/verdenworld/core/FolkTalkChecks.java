package io.github.lukvi.verdenworld.core;

public final class FolkTalkChecks {
    public static void main(String[] args) {
        for (FolkTalk.Persona persona : FolkTalk.all()) {
            check(persona.greetings().size() >= 2 && persona.place().size() >= 2 && persona.life().size() >= 2,
                    persona.path() + " precisa de variedade");
            check(FolkTalk.of(persona.path()) == persona, "identificador repetido: " + persona.path());
        }
        check(FolkTalk.of("zombie") == null, "bicho não conversa");
        check(CrowdPolicy.size(12000, false) > CrowdPolicy.size(20000, false), "de noite a rua esvazia");
        check(CrowdPolicy.size(6000, true) < CrowdPolicy.size(6000, false), "chuva esvazia a rua");
        for (int roll = 0; roll < 100; roll++) {
            check(CrowdPolicy.errand(20000, roll) == CrowdPolicy.Errand.HOME
                    || CrowdPolicy.errand(20000, roll) == CrowdPolicy.Errand.TAVERN, "de noite: casa ou taverna");
            check(CrowdPolicy.errand(1000, roll) != CrowdPolicy.Errand.TAVERN, "taverna de manhã não");
        }
        System.out.println("FolkTalkChecks ok");
    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
    }
}
