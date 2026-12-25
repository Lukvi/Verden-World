package io.github.lukvi.verdenworld.core;

import java.util.List;
import java.util.Map;

/**
 * O que um morador sabe sobre a própria localidade.
 *
 * Os FATOS (materiais, paisagem, edifícios, ofícios) vêm das descrições em
 * "Prelúdio e Agouro" e "verden". As FRASES são redação original de gameplay:
 * não são falas dos livros. Acontecimentos da trama ficam de fora, para não dar
 * spoiler nem prender o mundo a um momento da história.
 */
public final class SettlementLore {
    /** @param about respostas sobre o lugar; @param day e night falas soltas de quem passa. */
    public record Lore(List<String> about, List<String> day, List<String> night, String rumor) { }

    private static final Map<String, Lore> LORE = Map.ofEntries(
            Map.entry("jord", lore(
                    List.of("Os muros de Jord são a primeira coisa que se vê nas planícies. O portão tem duas torres, e os soldados de ferro trazem a fênix vermelha no peito.",
                            "As ruas são estreitas e tortas, de pedra escura. À noite só as lamparinas a óleo ajudam, e o ar cheira a fuligem, óleo e ferrugem.",
                            "No Distrito Real fica o Castelo Crepuscular. Dá para se orientar por ele de quase qualquer canto."),
                    List.of("Essa fuligem não sai da roupa.", "Abra caminho, hoje o portão está cheio.", "O porto não para um instante."),
                    List.of("Acenderam as lamparinas.", "Não ande pelas vielas apagadas.", "O castelo parece maior no escuro."),
                    "Dizem que no porto se ouve notícia antes de chegar ao castelo.")),
            Map.entry("flerin", lore(
                    List.of("Quase tudo aqui é de adobe: argila, areia, palha e água. Casas, mercados, escolas e igrejas.",
                            "Lóros é o distrito do extremo oeste, o mais longe da entrada. Ruas de paralelepípedo, casas e lojas amontoadas umas sobre as outras.",
                            "As grandes muralhas cercam a cidade. Do lado oeste há um portão que dá direto no Deserto Yettus."),
                    List.of("Que calor. Beba água antes de sair.", "Adobe bom segura o frescor.", "Os portões receberam uma caravana."),
                    List.of("À noite o deserto gela, leve uma capa.", "Os sinos já vão tocar.", "Os guardas estão atentos nas muralhas."),
                    "Quem vem do deserto sempre traz alguma história sobre Yettus.")),
            Map.entry("nagdaar", lore(
                    List.of("As ruas são um labirinto entre prédios de pedra gasta. Lama, poças e telhado de palha onde o dinheiro não chega.",
                            "A fortaleza de pedra escura é onde o rei governa. O povo a chama de Muros do Horror, e quase nunca vê o monarca.",
                            "A muralha tem guardas, torres de vigia e um portão de metal. Entrar é difícil. Sair também."),
                    List.of("Não olhe demais para a fortaleza.", "Choveu, e a lama voltou.", "Lá vem a patrulha."),
                    List.of("Vá para dentro, estranho.", "Esses relâmpagos não dão sossego.", "De noite, até as sombras escutam."),
                    "Aqui não se fala alto. Quem ouve pode não ser amigo.")),
            Map.entry("veroogh", lore(
                    List.of("Mármore e pedra clara, ruas calçadas e neve. É a capital do Norte.",
                            "O Partenon, o Palácio Branco, parece talhado na própria montanha. As bandeiras são roxas.",
                            "No mercado há peles, joias de gelo cristalizado e ervas da tundra. Algumas lojas brilham com runas."),
                    List.of("Peles quentes! Alguém precisa.", "O frio aperta, mas o mercado não fecha.", "Cuidado com o gelo na calçada."),
                    List.of("As barracas estão fechando.", "Uma caneca quente cairia bem.", "Nem de madrugada Veroogh dorme de todo."),
                    "Os viajantes de manto pesado sempre trazem algo estranho da tundra.")),
            Map.entry("montainezz", lore(
                    List.of("Montanhas ao noroeste, neve que derrete de dia e volta de noite.",
                            "Há tendas ao redor dos pequenos templos e ipês rosas entre a neblina.",
                            "O Templo Yak é sagrado. Tem pedra esculpida, vitrais, runas nas paredes e muito silêncio."),
                    List.of("Sinta o cheiro dos ipês.", "A neblina demora a subir.", "Fale baixo perto dos templos."),
                    List.of("Olhe as estrelas daqui.", "A pousada tem cama quente.", "A neve voltou a cair."),
                    "Quem sobe a montanha com pressa costuma voltar sem resposta.")),
            Map.entry("geerd", lore(
                    List.of("Casas de pedra, telhados inclinados cheios de neve e ruas estreitas. É pequena, mas o comércio não para.",
                            "Geerd é parada quase obrigatória. Quem chega cansado ou perdido é acolhido sem muitas perguntas.",
                            "Há estábulo para os cavalos, loja de armas e a hospedaria do Porco Dourado."),
                    List.of("Tem sopa quente e pão fresco.", "Entre, o frio não perdoa.", "Mais viajantes na estrada hoje."),
                    List.of("O fogo da taverna está aceso.", "Deixe o cavalo no estábulo.", "Noite para ficar perto da lareira."),
                    "Muita gente que mora aqui veio fugindo de alguma coisa. Não se pergunta.")),
            Map.entry("villaes", lore(
                    List.of("Somos um vilarejo pequeno à beira-mar, ao norte de Flerin.",
                            "Caravanas de mercadores chegam com caixas e barris, e da praia saem os barcos.",
                            "De madrugada o mar fica alaranjado. Vale acordar cedo."),
                    List.of("O mar está calmo hoje.", "Chegou caravana de Flerin.", "Cheiro de peixe e sal."),
                    List.of("Puxem os barcos para cima.", "Não vá longe da vila à noite.", "Dá para ouvir as ondas."),
                    "Os pescadores juram que sabem o tempo pela cor do amanhecer.")),
            Map.entry("hejury", lore(
                    List.of("Vila pequena: casas, chaminés fumegando e carroças logo cedo.",
                            "Há uma torre de vigilância na fronteira, para os lados da Floresta Morke e de Nagdaar.",
                            "Aqui a rotina é simples. Quanto mais sossegada, melhor."),
                    List.of("Bom dia. A carroça já passou?", "A lareira precisa de lenha.", "Tudo calmo, por ora."),
                    List.of("Feche bem a porta.", "A torre está vigiando.", "Nagdaar é perto demais para o meu gosto."),
                    "Quando os vigias da torre ficam agitados, a vila inteira percebe.")),
            Map.entry("okse", lore(
                    List.of("Okse vive do mar. É o terceiro maior porto mercante de Verden, atrás só de Flerin e Jord.",
                            "Casas de madeira rústica com jardins floridos, e ruas de paralelepípedo cheias de flores.",
                            "As carroças entram e os barcos saem o dia inteiro."),
                    List.of("Mais um navio no porto.", "Olhe as flores, sem pisar.", "Descarreguem antes da maré."),
                    List.of("A brisa esfriou.", "As pedras da costa estão batidas de onda.", "O porto ainda tem luz."),
                    "Jord olha muito para o nosso porto. Nem todo mundo gosta disso.")),
            Map.entry("verfaeg", lore(
                    List.of("Construções de madeira e pedra escura no meio do deserto dourado, com telhado de palha.",
                            "As ruas são estreitas e de terra batida. Muita gente tece tapetes na porta, em cadeira de balanço.",
                            "De longe somos o único sinal de gente nas dunas."),
                    List.of("Esse tapete leva semanas.", "A poeira entra por toda fresta.", "Sente um pouco, forasteiro."),
                    List.of("As lâmpadas vão até de madrugada.", "O vento seco faz as tábuas rangerem.", "Recolham as cadeiras."),
                    "Vizinho que some de noite é coisa que ninguém aqui trata como boato.")),
            Map.entry("rodi", lore(
                    List.of("Rodi foi construída sobre canais. As ruas são de água, com fachadas coloridas e janelas antigas.",
                            "De noite, as luzes parecem vaga-lumes boiando.",
                            "Dizem que somos supersticiosos. Eu chamo de cuidado."),
                    List.of("Não assobie sobre a água.", "Isso aí é mau sinal, anote.", "A ponte está escorregadia."),
                    List.of("Feche a janela por causa dos agouros.", "Não olhe o reflexo por muito tempo.", "Os canais ficam quietos a esta hora."),
                    "Galinha botou ovo de duas gemas. Não me diga que é normal.")),
            Map.entry("hjam", lore(
                    List.of("Hjam é cabana, tenda e cerca baixa no Deserto Yettus.",
                            "O dia queima e a noite gela. As fogueiras resolvem a segunda parte.",
                            "Comerciantes param na taverna antes de seguir pela areia."),
                    List.of("Cubra a cabeça, o sol está forte.", "Chegaram especiarias.", "Areia até na comida."),
                    List.of("Cheguem para perto do fogo.", "O vento bate nas tendas.", "A taverna está cheia."),
                    "Quem atravessa o deserto sem parar aqui costuma se arrepender.")),
            Map.entry("hyjnottir", lore(
                    List.of("Casas de pedra, muralhas em volta da aldeia e névoa de manhã.",
                            "A praça central é onde ficam as barracas do mercado.",
                            "Mais ao norte o pântano é gelado e silencioso. Não vá sozinho."),
                    List.of("A névoa já se dissipou.", "O mercado anda fraco.", "Fique na trilha."),
                    List.of("O pântano está quieto demais.", "Vigiem as muralhas.", "Noite fria."),
                    "Há quem jure ouvir gente andando no pântano. Eu não vou conferir.")));

    /** Para localidades sem descrição suficiente nos livros: nada de lore inventada. */
    private static final Lore GENERIC = lore(
            List.of("É um lugar simples. Cada um cuida do seu e ajuda quando precisa.",
                    "Não há muito o que contar. Ande por aí e veja com os próprios olhos."),
            List.of("Bom dia.", "Muito serviço hoje.", "Vai chover? Veremos."),
            List.of("Boa noite.", "Hora de recolher.", "Cuidado na estrada."),
            "Por aqui as notícias chegam devagar.");

    private SettlementLore() { }

    private static Lore lore(List<String> about, List<String> day, List<String> night, String rumor) {
        return new Lore(about, day, night, rumor);
    }

    public static boolean hasBookLore(String settlementId) {
        return settlementId != null && LORE.containsKey(settlementId);
    }

    public static Lore of(String settlementId) {
        return settlementId == null ? GENERIC : LORE.getOrDefault(settlementId, GENERIC);
    }

    public static String about(String settlementId, int turn) {
        List<String> lines = of(settlementId).about();
        return lines.get(Math.floorMod(turn, lines.size()));
    }

    public static String bark(String settlementId, long timeOfDay, boolean rain, int pick) {
        if (rain && Math.floorMod(pick, 2) == 0) return "Essa chuva... melhor procurar um teto.";
        long hour = Math.floorMod(timeOfDay, 24000L);
        List<String> lines = hour >= 13000L && hour < 23000L ? of(settlementId).night() : of(settlementId).day();
        return lines.get(Math.floorMod(pick, lines.size()));
    }
}
