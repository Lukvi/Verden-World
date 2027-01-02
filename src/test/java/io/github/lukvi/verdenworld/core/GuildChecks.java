package io.github.lukvi.verdenworld.core;

/** As histórias das guildas estão completas e cabem na tela. */
public final class GuildChecks {
    public static void main(String[] args) {
        for (GuildPolicy.Guild guild : GuildPolicy.Guild.values()) {
            for (int i = 0; i < GuildPolicy.CHAPTERS; i++) {
                var chapter = GuildPolicy.chapter(guild, i);
                check(chapter.paths().size() == (i == GuildPolicy.DILEMMA ? 2 : 1), "caminhos " + guild + " " + i);
                for (var path : chapter.paths()) {
                    check(!path.goals().isEmpty() && path.reward() > 0, "capítulo com objetivo e paga");
                    check(path.favor() == null || path.favor() != path.grudge() && path.favor() != guild
                            && path.grudge() != guild, "o dilema mexe com as outras guildas");
                }
            }
            check(GuildPolicy.chapter(guild, 3).paths().get(0).goals().get(0).target().equals(GuildPolicy.BOSS),
                    "termina num chefe");
        }
        // O texto mais longo, com saudação e lema, cabe nas cinco linhas da caixa (letra de 6 px).
        for (String speech : GuildPolicy.speeches()) check(speech.length() <= 150, "fala curta: " + speech);
        for (int[] screen : new int[][] {{427, 240}, {320, 240}}) {
            int[] top = GuildUi.choiceAt(0, 3, screen[0], screen[1]);
            check(top[0] >= 0 && top[1] > 20 && top[0] + top[2] <= screen[0], "respostas na tela");
            check(GuildUi.hit(top[0] + 2, top[1] + 2, 3, screen[0], screen[1]) == 0, "clique na resposta");
        }
        var hunters = GuildPolicy.Guild.CACADORES;
        check(GuildPolicy.free("", false, hunters), "sem guilda pode entrar");
        check(GuildPolicy.free(hunters.name(), false, hunters), "entre capítulos pode seguir");
        check(!GuildPolicy.free(hunters.name(), true, hunters), "não troca de capítulo no meio");
        check(!GuildPolicy.free(GuildPolicy.Guild.VIGIAS.name(), false, hunters), "uma guilda por vez");
        System.out.println("GuildChecks: ok");
    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
    }
}
