package io.github.lukvi.verdenworld.core;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

/** Os ofícios dos moradores comuns: ferramenta, onde trabalham e o que dizem. Adaptação de gameplay. */
public final class TradeLifePolicy {
    public enum Job {
        FARMER("Agricultor", "minecraft:iron_hoe", "A terra não espera.", "Essa leva vem boa.", "Falta chuva."),
        FISHER("Pescador", "minecraft:fishing_rod", "Hoje o peixe está manhoso.", "Rede remendada, vida nova.",
                "Maré boa!"),
        SMITH("Ferreiro", "minecraft:iron_pickaxe", "Ferro quente não se discute.", "Mais uma ferradura.",
                "Cuidado com a fagulha."),
        CARPENTER("Carpinteiro", "minecraft:iron_axe", "Madeira boa canta no corte.", "Meça duas vezes...",
                "Essa viga aguenta."),
        MINER("Minerador", "minecraft:iron_pickaxe", "Pedra teimosa.", "Ouviu o estalo? Recua.",
                "Mais um carrinho."),
        BAKER("Padeiro", "minecraft:bread", "Massa descansa, eu não.", "Fornada saindo!", "Cheiro bom, né?"),
        HEALER("Ervanário", "minecraft:poppy", "Essa folha baixa febre.", "Colher antes do sol forte.",
                "Essa aqui, nem toque."),
        SCRIBE("Escriba", "minecraft:writable_book", "Onde eu estava?", "Tinta borrou de novo.",
                "Tudo tem que ficar anotado."),
        WEAVER("Tecelão", "minecraft:string", "Ponto por ponto.", "Esse fio não embaraça.", "Falta tingir."),
        COOK("Cozinheiro", "minecraft:wooden_shovel", "Falta sal.", "Não destampe!", "Quase no ponto.");

        public final String title, tool;
        public final List<String> lines;

        Job(String title, String tool, String... lines) {
            this.title = title;
            this.tool = tool;
            this.lines = List.of(lines);
        }
    }

    private TradeLifePolicy() { }

    /** O mesmo morador tem sempre o mesmo ofício; minas puxam mineradores e o litoral de Maariz, pescadores. */
    public static Job job(UUID resident, String town, String region) {
        int mix = Math.floorMod(Long.hashCode(resident.getLeastSignificantBits() * 31
                + resident.getMostSignificantBits()), 1000);
        String place = town == null ? "" : town.toLowerCase(Locale.ROOT);
        String land = region == null ? "" : region.toLowerCase(Locale.ROOT);
        if (place.contains("minas") && mix < 500) return Job.MINER;
        if (land.contains("maariz") && mix < 400) return Job.FISHER;
        Job[] jobs = Job.values();
        return jobs[mix % jobs.length];
    }

    public static boolean working(int minute) {
        return minute >= 8 * 60 && minute < 12 * 60 || minute >= 13 * 60 && minute < 17 * 60;
    }
}
