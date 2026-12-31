package io.github.lukvi.verdenworld.core;

import java.util.List;

/**
 * A gente das outras regiões que também conversa: quem é, como cumprimenta e o que conta.
 * São falas da adaptação, não fatos dos livros.
 */
public final class FolkTalk {
    /** @param path identificador da entidade, sem o nome do mod */
    public record Persona(String path, String role, List<String> greetings, List<String> place, List<String> life) { }

    private static final List<Persona> PEOPLE = List.of(
            new Persona("caravan_merchant", "Mercador de caravana",
                    List.of("Sombra e água primeiro, negócios depois.", "Chegou perto da minha carga, chegou perto de mim."),
                    List.of("Flerin compra de tudo, desde que você aceite esperar o sol baixar.",
                            "A areia muda os caminhos. Quem confia só na memória some."),
                    List.of("Durmo mais em cima de camelo do que em cama.",
                            "Cada caravana que chega inteira é uma festa.")),
            new Persona("guard_sword", "Guarda de caravana",
                    List.of("Fale de onde eu possa ver suas mãos.", "Calmo hoje. Não gosto quando está calmo."),
                    List.of("Nas dunas, quem chega de dia quer comércio. De noite, quer outra coisa.",
                            "Siga as marcas de pedra e não se perde."),
                    List.of("Lâmina limpa e odre cheio: é o que eu peço.", "Minha mãe acha que sou padeiro. Não conte.")),
            new Persona("guard_spear", "Lanceiro de caravana",
                    List.of("Parado. ...Pronto, é só um viajante.", "O calor cansa mais que a marcha."),
                    List.of("Depois da terceira duna o vento apaga qualquer rastro.",
                            "Poço bom vale mais que ouro por aqui."),
                    List.of("Já fiz essa rota vinte vezes e nunca igual.", "Quando paro, sonho com neve.")),
            new Persona("jord_patrol", "Patrulha de Jord",
                    List.of("Noite é quando Jord acorda. Ande com cuidado.", "Se ouvir o sino, não pare para perguntar."),
                    List.of("De dia as ruas dormem; a gente vigia o que os outros não veem.",
                            "Lampião apagado é aviso. Eu reacendo e sigo."),
                    List.of("Troquei o dia pela noite há tanto tempo que o sol me ofende.",
                            "Minha ronda termina quando o primeiro galo desiste.")),
            new Persona("jord_musician", "Músico de Jord",
                    List.of("Uma música por um sorriso. Duas por um Mønter.", "Cuidado com o alaúde, ele morde."),
                    List.of("Aqui as melhores canções são tocadas depois que escurece.",
                            "O castelo gosta de silêncio. A praça, não."),
                    List.of("Aprendi de ouvido, e o ouvido ainda reclama.", "Já me pagaram com um peixe. Aceitei.")),
            new Persona("snake_charmer", "Encantador de serpentes",
                    List.of("Devagar. Ela não gosta de passos pesados.", "Sente-se. Ou não. Ela decide."),
                    List.of("Flerin ferve ao meio-dia e cochicha ao entardecer.",
                            "As lanternas acendem e a cidade vira outra."),
                    List.of("A serpente é velha. Às vezes toco para ela dormir.",
                            "Meu avô encantava duas. Eu me contento com uma.")),
            new Persona("maariz_child", "Criança de Sancarib",
                    List.of("Você é pirata? Pode dizer que é!", "Eu sei subir no mastro. Quase."),
                    List.of("O caranguejo grande mora embaixo do cais!", "Não pode mergulhar perto dos barcos."),
                    List.of("Quando eu crescer vou ter um navio e um papagaio.", "Minha mãe conserta redes o dia todo.")),
            new Persona("maariz_fisher", "Pescador de Sancarib",
                    List.of("Fale baixo, o peixe escuta.", "Maré boa. Para quem acordou cedo."),
                    List.of("Aqui o mar dá a comida e cobra o sono.",
                            "Os armeiros de Tortuga fazem barulho a noite inteira."),
                    List.of("Rede remendada pesca igual, eu garanto.", "Já fisguei uma bota. Guardei o par.")),
            new Persona("maariz_governor", "Governador de Sancarib",
                    List.of("Audiência curta. O porto não espera.", "Visitante. Espero que pague as taxas."),
                    List.of("Sancarib vive do que o mar traz, de um jeito ou de outro.",
                            "Mantenha a pólvora longe da taverna e nos daremos bem."),
                    List.of("Governar piratas é negociar todo santo dia.", "Ninguém inveja a minha cadeira. Por sorte.")),
            new Persona("north_soldier", "Soldado de Veroogh",
                    List.of("Chegue perto do fogo antes de falar.", "Frio de rachar. O que procura?"),
                    List.of("No Norte a fogueira é o salão de todo mundo.",
                            "Os pavões do palácio gritam antes da neve. Ou é o que dizemos."),
                    List.of("Guardo o posto e as cartas que ainda não mandei.", "Sopa quente resolve quase tudo.")),
            new Persona("north_soldier_woman", "Soldada de Veroogh",
                    List.of("De pé aí não. Aqueça-se.", "Se veio trazer lenha, é meu melhor amigo."),
                    List.of("O vento desce da serra sem pedir licença.", "Os estandartes rasgam todo inverno. Costuramos."),
                    List.of("Entrei para a guarda por causa do casaco. Fiquei pelo resto.",
                            "Treino ao amanhecer, quando ninguém olha.")));

    private FolkTalk() { }

    public static Persona of(String path) {
        for (Persona persona : PEOPLE) if (persona.path().equals(path)) return persona;
        return null;
    }

    public static List<Persona> all() {
        return PEOPLE;
    }
}
