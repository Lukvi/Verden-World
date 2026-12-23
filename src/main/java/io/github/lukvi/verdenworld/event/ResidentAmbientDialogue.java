package io.github.lukvi.verdenworld.event;

import net.minecraft.server.network.ServerPlayerEntity;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Cem assuntos cotidianos da adaptação Minecraft; não são fatos canônicos. */
public final class ResidentAmbientDialogue {
    private record Topic(String residentId, String line) { }
    private static final List<Topic> TOPICS = List.of(
            new Topic("amalia", "Uma fornada boa começa antes de a vila acordar."),
            new Topic("amalia", "Farinha guardada em lugar úmido estraga mais rápido do que parece."),
            new Topic("amalia", "Gosto de trocar receitas com quem vem de outras localidades."),
            new Topic("amalia", "Uma mesa farta faz desconhecidos conversarem como velhos amigos."),
            new Topic("amalia", "Uma erva discreta pode mudar completamente o sabor de uma sopa."),
            new Topic("amalia", "Quero aprender uma receita diferente de cada região de Verden."),
            new Topic("amalia", "Pães pequenos são mais fáceis de levar em viagens longas."),
            new Topic("amalia", "Quando o mercado enche, sempre aparece alguém procurando lembranças de casa."),
            new Topic("amalia", "Mel, frutas e aveia combinam melhor do que muita gente imagina."),
            new Topic("amalia", "Um viajante comentou que os mercados de Jord começam cedo."),
            new Topic("amalia", "Dizem que em Veroogh as conversas nas praças duram uma tarde inteira."),
            new Topic("amalia", "Recebi temperos de longe e ainda quero descobrir sua origem."),
            new Topic("amalia", "Não desperdice caldo: ele pode virar a base de outra refeição."),
            new Topic("amalia", "Uma torta simples ainda melhora um dia difícil."),
            new Topic("amalia", "Os pescadores costumam prever a mudança do tempo antes dos outros."),
            new Topic("amalia", "Peixe defumado é uma boa provisão para regiões frias."),
            new Topic("amalia", "Uma cozinheira me ensinou a secar frutas sem perder todo o sabor."),
            new Topic("amalia", "As pessoas conversam mais quando têm uma caneca quente nas mãos."),
            new Topic("amalia", "Seria bom organizar uma feira de pratos caseiros na praça."),
            new Topic("amalia", "Nem todo visitante procura luxo; muitos querem uma refeição honesta."),
            new Topic("amalia", "Ouvi histórias sobre as mercadorias que passam pelo porto de Okse."),
            new Topic("amalia", "Quem trabalha numa cozinha reconhece passos apressados pelo corredor."),
            new Topic("amalia", "Uma massa precisa descansar; apressar o pão raramente compensa."),
            new Topic("amalia", "Quero montar um caderno com receitas compartilhadas por viajantes."),
            new Topic("amalia", "Bagas silvestres ficam melhores quando colhidas no ponto certo."),
            new Topic("amalia", "Há quem prefira sopa no verão; cada pessoa tem seus costumes."),
            new Topic("amalia", "Uma encomenda grande ocupa a cozinha, mas também anima o dia."),
            new Topic("amalia", "Quando uma caravana chega, a procura por comida aumenta de repente."),
            new Topic("amalia", "Já ouvi elogios aos doces servidos nas tavernas de outras cidades."),
            new Topic("amalia", "Uma despensa organizada evita que bons ingredientes sejam esquecidos."),
            new Topic("amalia", "Gosto de separar uma porção extra para quem chega sem ter comido."),
            new Topic("amalia", "Se encontrar uma erva desconhecida, não a coloque na panela."),
            new Topic("amalia", "Uma receita passada de mão em mão ganha diferenças em cada cozinha."),
            new Topic("amalia", "Viajantes costumam pedir comida simples que aguente bem a estrada."),
            new Topic("tomas", "A terra precisa descansar entre algumas colheitas."),
            new Topic("tomas", "Galinhas ficam mais tranquilas quando o galinheiro está protegido do vento."),
            new Topic("tomas", "Um cercado bem cuidado evita trabalho dobrado depois."),
            new Topic("tomas", "A chuva ajuda a plantação, mas pode estragar caminhos de terra."),
            new Topic("tomas", "Observo as nuvens antes de decidir o que fazer no campo."),
            new Topic("tomas", "Um viajante disse que os campos perto de Nagdaar são bem diferentes."),
            new Topic("tomas", "Guardar sementes das melhores plantas é um hábito que vale a pena."),
            new Topic("tomas", "Animais reconhecem quem cuida deles com frequência."),
            new Topic("tomas", "O feno precisa ficar seco para continuar útil."),
            new Topic("tomas", "Gosto de visitar feiras para ver as ferramentas de outros agricultores."),
            new Topic("tomas", "Carroças passam melhor quando alguém limpa as valetas da estrada."),
            new Topic("tomas", "Criadores sempre têm histórias sobre animais que escaparam."),
            new Topic("tomas", "Uma horta pequena pode abastecer uma casa por bastante tempo."),
            new Topic("tomas", "Não colha tudo de uma vez se quiser encontrar frutos depois."),
            new Topic("tomas", "O cheiro de terra molhada lembra que ainda há trabalho pela frente."),
            new Topic("tomas", "Já ouvi falar de plantações em terraços nas regiões altas."),
            new Topic("tomas", "Uma carroça precisa de rodas firmes e carga bem distribuída."),
            new Topic("tomas", "O caminho até a feira parece menor quando se vai acompanhado."),
            new Topic("tomas", "Se o poço baixar, é hora de conversar sobre economia de água."),
            new Topic("tomas", "Abelhas são pequenas trabalhadoras; não perturbe uma colmeia sem motivo."),
            new Topic("tomas", "Quero testar uma rotação de culturas diferente na próxima estação."),
            new Topic("tomas", "Um pastor contou que o frio muda a rotina do rebanho."),
            new Topic("tomas", "Os campos precisam de cercas e de passagens para trabalhadores."),
            new Topic("tomas", "Uma ferramenta simples bem afiada resolve muita coisa."),
            new Topic("tomas", "A colheita fica mais leve quando os vizinhos se ajudam."),
            new Topic("tomas", "Pescadores e agricultores dependem do tempo, cada um à sua maneira."),
            new Topic("tomas", "Quero trocar sementes com alguém de uma região distante."),
            new Topic("tomas", "Um campo abandonado não fica vazio por muito tempo."),
            new Topic("tomas", "Recolher ferramentas antes da tempestade evita perdê-las."),
            new Topic("tomas", "Cuidar dos animais é perceber quando algum deles está diferente."),
            new Topic("tomas", "A feira fica melhor quando cada produtor traz algo próprio."),
            new Topic("tomas", "Já vi viajantes usando mapas cheios de anotações nas margens."),
            new Topic("tomas", "Um celeiro precisa de ventilação e de um telhado sem goteiras."),
            new Topic("ivo", "Uma dobradiça bem colocada faz uma porta durar muito mais."),
            new Topic("ivo", "Madeira recém-cortada precisa secar antes de virar móvel."),
            new Topic("ivo", "Cada tipo de madeira responde de um jeito ao corte."),
            new Topic("ivo", "Prefiro consertar uma cadeira antiga a jogar fora algo útil."),
            new Topic("ivo", "Um telhado firme começa por uma estrutura bem medida."),
            new Topic("ivo", "Pedreiros e carpinteiros precisam conversar antes de erguer uma parede."),
            new Topic("ivo", "Ouvi falar das construções de pedra clara de Veroogh."),
            new Topic("ivo", "Em Jord, dizem que os telhados inclinados acompanham o clima local."),
            new Topic("ivo", "Uma oficina organizada economiza mais tempo do que parece."),
            new Topic("ivo", "Ferramentas emprestadas devem voltar limpas e no lugar."),
            new Topic("ivo", "Uma carroça range por muitos motivos; nem sempre é a roda."),
            new Topic("ivo", "Gosto de observar pontes antigas para entender como distribuem peso."),
            new Topic("ivo", "Uma bancada precisa de espaço para medir, cortar e montar."),
            new Topic("ivo", "Viajantes costumam precisar de pequenos reparos antes de seguir."),
            new Topic("ivo", "Um banco simples pode acabar sendo o lugar mais usado da praça."),
            new Topic("ivo", "Não use madeira verde numa peça que precisa manter a forma."),
            new Topic("ivo", "As casas contam histórias por meio das reformas que receberam."),
            new Topic("ivo", "Um portão pesado precisa de ferragens fortes e manutenção."),
            new Topic("ivo", "Quero montar uma caixa de ferramentas para levar em viagens."),
            new Topic("ivo", "O melhor encaixe continua firme depois de muitos invernos."),
            new Topic("ivo", "Já consertei mesas que passaram por mais refeições do que conto."),
            new Topic("ivo", "Uma oficina aberta a aprendizes ensina mais do que parece."),
            new Topic("ivo", "Ouvi dizer que em Montainezz há construções adaptadas às encostas."),
            new Topic("ivo", "Uma ponte de madeira exige inspeção, mesmo quando parece perfeita."),
            new Topic("ivo", "Às vezes, uma tábua reaproveitada tem o tamanho que faltava."),
            new Topic("ivo", "A ferrugem começa em lugares que ninguém costuma olhar."),
            new Topic("ivo", "Gosto de ver como cada cidade guarda água e protege suas portas."),
            new Topic("ivo", "Uma estante precisa ficar nivelada para não deformar com livros."),
            new Topic("ivo", "O silêncio da oficina ajuda a perceber quando uma peça não encaixa."),
            new Topic("ivo", "Se uma dobradiça range, algumas gotas de óleo podem ajudar."),
            new Topic("ivo", "Um abrigo de estrada deve proteger da chuva e deixar a fumaça sair."),
            new Topic("ivo", "Quero aprender técnicas de construção das regiões costeiras."),
            new Topic("ivo", "Reparar antes que quebre costuma ser mais barato para todos.")
    );
    static {
        Set<String> unique = new HashSet<>();
        for (Topic topic : TOPICS) {
            if (!unique.add(topic.residentId() + ":" + topic.line()))
                throw new IllegalStateException("Assunto duplicado: " + topic.line());
        }
        if (TOPICS.size() != 100)
            throw new IllegalStateException("O catálogo precisa conter 100 assuntos.");
    }
    private ResidentAmbientDialogue() { }
    public static int topicCount() { return TOPICS.size(); }
    public static String forDay(String residentId, ServerPlayerEntity player, long day) {
        List<Topic> available = TOPICS.stream()
                .filter(topic -> topic.residentId().equals(residentId)).toList();
        if (available.isEmpty()) return "O dia está tranquilo por aqui.";
        long seed = day * 31L + player.getUuid().getMostSignificantBits()
                + player.getUuid().getLeastSignificantBits() + residentId.hashCode();
        return available.get(Math.floorMod(Long.hashCode(seed), available.size())).line();
    }
}
