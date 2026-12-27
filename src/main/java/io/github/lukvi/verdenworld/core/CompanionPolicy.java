package io.github.lukvi.verdenworld.core;

import java.util.List;

/**
 * Quem pode acompanhar o jogador e o que diz. São personagens originais do mod, não dos livros;
 * o que sabem de cada lugar vem de {@link SettlementLore}.
 */
public final class CompanionPolicy {
    public static final int HIRE_PRICE = 30;

    public record Companion(String name, String trade, String pitch, String greeting, String arrival, String unknown,
                            List<String> day, List<String> night, List<String> rain, String stay, String follow,
                            String farewell) { }

    public static final List<Companion> ALL = List.of(
            new Companion("Tavi", "batedor", "Anda leve, fala muito e conhece atalho até onde não tem.",
                    "Fechado. Eu vou na frente... ou logo atrás, o que der menos trabalho.",
                    "Olha só onde viemos parar.", "Deste lugar eu só sei o que os meus olhos mostram. Ainda.",
                    List.of("Se as botas falassem, as minhas pediam aumento.", "Estrada boa é a que tem taverna no fim.",
                            "Você sempre anda assim, sem parar para comer?"),
                    List.of("Escuro assim, eu dormiria perto de um muro.", "Ouviu isso? Não? Melhor."),
                    List.of("Chuva. Meu cabelo agradece, eu não.", "Molhado até a alma."),
                    "Vou esperar bem aqui. Não demore, eu me distraio.", "Atrás de você.",
                    "Sem ressentimentos. Se precisar, estarei perto de um quadro."),
            new Companion("Morna", "veterana", "Já escoltou caravanas e não desperdiça palavra.",
                    "Aceito. Fique à minha vista.", "Chegamos.", "Não conheço. Ande com atenção.",
                    List.of("Confira a comida antes de sair.", "Estrada vazia demais nunca é bom sinal.",
                            "Guarde alguns Mønters para a volta."),
                    List.of("De noite os bandidos ficam corajosos.", "Acampe cedo, parta cedo."),
                    List.of("A chuva esconde passos. Olhos abertos.", "Corda molhada arrebenta. Cuide do arco."),
                    "Guardo a posição.", "Em marcha.", "Foi um bom serviço. Cuide-se."),
            new Companion("Ilo", "estudioso", "Quer ver de perto tudo o que só leu a respeito.",
                    "Que sorte a minha! Prometo anotar só o necessário.",
                    "Finalmente vejo este lugar.", "Curioso: não li nada sobre aqui. Vale investigar.",
                    List.of("Repare nas construções. Cada povo ergue a casa do seu jeito.",
                            "Se virmos uma ruína, podemos parar um instante?", "Anotei três plantas que não sei nomear."),
                    List.of("As estrelas estão nítidas hoje.", "Com esta luz não dá para ler nada."),
                    List.of("Minhas anotações! Proteja as anotações!", "A chuva sempre chega na melhor página."),
                    "Aproveito para escrever.", "Já vou, só mais uma linha... pronto.",
                    "Foi instrutivo. Escreverei sobre você."));

    private CompanionPolicy() { }

    /** Uma fala solta conforme o tempo e a hora. */
    public static String idle(Companion companion, long timeOfDay, boolean rain, int pick) {
        long time = Math.floorMod(timeOfDay, 24000L);
        List<String> lines = rain ? companion.rain() : time >= 13000 && time < 23000 ? companion.night() : companion.day();
        return lines.get(Math.floorMod(pick, lines.size()));
    }
}
