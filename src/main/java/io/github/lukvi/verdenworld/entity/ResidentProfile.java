package io.github.lukvi.verdenworld.entity;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import net.minecraft.util.Identifier;

/**
 * Habitantes iniciais originais de gameplay (não personagens canônicos dos livros).
 * Os campos são dados de jogo, separados da entidade e da renderização.
 */
public record ResidentProfile(
        String id,
        String displayName,
        Identifier skin,
        String occupation,
        String temperament,
        String interests,
        String conversationStyle,
        String firstGreeting,
        String familiarGreeting
) {
    public static final ResidentProfile AMALIA = new ResidentProfile(
            "amalia", "Amália", VerdenWorldMod.id("textures/entity/residents/amalia.png"),
            "Padeira", "Acolhedora e observadora", "Culinária, flores e histórias locais",
            "Fala com gentileza e costuma perguntar como foi o dia.",
            "Bom dia! Seja bem-vindo a Flerin. Se sentir o cheiro de pão, provavelmente vem da minha cozinha.",
            "Que bom ver você novamente! Espero que tenha encontrado algo bonito pelo caminho."
    );
    public static final ResidentProfile TOMAS = new ResidentProfile(
            "tomas", "Tomás", VerdenWorldMod.id("textures/entity/residents/tomas.png"),
            "Agricultor", "Sociável e bem-humorado", "Plantio, animais e clima",
            "Gosta de conversar sobre o trabalho e oferecer conselhos práticos.",
            "Oi! Está aproveitando a vila? As plantações ficam mais bonitas depois da chuva.",
            "Olha só quem apareceu! Como estão suas aventuras? Aqui a colheita segue crescendo."
    );
    public static final ResidentProfile IVO = new ResidentProfile(
            "ivo", "Ivo", VerdenWorldMod.id("textures/entity/residents/ivo.png"),
            "Carpinteiro", "Reservado e paciente", "Madeira, ferramentas e construções",
            "Prefere conversas tranquilas e responde depois de pensar.",
            "Hm... você é novo por aqui? Se precisar de algo em madeira, pode me procurar.",
            "Ah, é você. Estava terminando um trabalho. É bom ter alguém conhecido por perto."
    );

    /**
     * NPC original de gameplay para a taverna de Villaes.
     * Não é personagem, profissão ou biografia atribuída pelos livros.
     */
    public static final ResidentProfile VILLAES_TAVERN_HOST = new ResidentProfile(
            "villaes_tavern_host", "Lina", VerdenWorldMod.id("textures/entity/residents/lina_procedural"),
            "Responsável pela taverna", "Prática, hospitaleira e direta",
            "Hospedagem, comida simples e notícias de viajantes",
            "Recebe visitantes com cordialidade e prefere informações úteis a boatos.",
            "Olá! Pode entrar, se quiser descansar um pouco. A taverna não é grande, mas há lugar para quem chega.",
            "Você voltou! Espero que a estrada tenha sido gentil. Quer descansar ou só conversar?"
    );

    // Arquétipos de conversa para figurantes. Não criam nome, profissão, origem ou
    // história; só evitam que todos os moradores genéricos respondam da mesma forma.
    public static final ResidentProfile LOCAL_WARM = local(
            "local_warm", "Acolhedor", "Gosta de conversas cordiais e breves.",
            "Olá! Espero que esteja encontrando tudo de que precisa por aqui.",
            "Que bom encontrar você outra vez. Como tem passado?"
    );
    public static final ResidentProfile LOCAL_BRIEF = local(
            "local_brief", "Discreto", "É educado, mas prefere conversas curtas.",
            "Olá. Está tudo bem por aí?",
            "Olá novamente. Espero que sua viagem esteja correndo bem."
    );
    public static final ResidentProfile LOCAL_CURIOUS = local(
            "local_curious", "Curioso", "Faz perguntas simples e demonstra interesse pelo viajante.",
            "Oi! Você veio de longe ou está conhecendo a região?",
            "Você voltou! Descobriu alguma coisa interessante desde nossa última conversa?"
    );
    public static final ResidentProfile LOCAL_CAUTIOUS = local(
            "local_cautious", "Cauteloso", "Mantém certa reserva sem ser hostil.",
            "Saudações. Não nos conhecemos, certo? Espero que esteja tudo tranquilo.",
            "Já nos encontramos antes. Está tudo em ordem com você?"
    );

    /** Perfil neutro legado, mantido para compatibilidade com entidades já salvas. */
    public static final ResidentProfile LOCAL = local(
            "local", "Habitante local", "Conversa de forma breve e cordial.",
            "Olá. É bom ver gente nova por aqui.",
            "Olá novamente. Espero que esteja aproveitando a região."
    );

    /**
     * Arquétipo de gameplay para representar as patrulhas mencionadas em
     * Nagdaar. Não é personagem nomeado nem define uniforme ou hierarquia canônica.
     */
    public static final ResidentProfile NAGDAAR_PATROL = new ResidentProfile(
            "nagdaar_patrol", "Guarda da patrulha", VerdenWorldMod.id("textures/entity/residents/nagdaar_patrol_procedural"),
            "Patrulha local", "Atento e reservado", "Vigilância das ruas e do portão",
            "Responde de forma breve e mantém atenção ao entorno.",
            "Saudações. Estou em serviço. Mantenha-se atento ao circular pela cidade.",
            "Você novamente. A passagem segue tranquila por aqui."
    );

    /** Comerciante genérico de mercado; papel de gameplay, não profissão ou personagem canônico. */
    public static final ResidentProfile MARKET_VENDOR = new ResidentProfile(
            "market_vendor", "Mercador", VerdenWorldMod.id("textures/entity/residents/market_vendor_procedural"),
            "Comércio local", "Atencioso e prático", "Mercadorias disponíveis na região",
            "Apresenta os produtos do mercado e orienta o visitante ao painel comercial.",
            "Saudações! As bancas da cidade estão abertas. Posso mostrar os produtos disponíveis na região.",
            "Bem-vindo de volta. O estoque regional foi atualizado; veja o que há para negociar."
    );

    /** Pescadores da Interseção dos Rios, citados no Prelúdio; sem nome nem história próprios. */
    public static final ResidentProfile RIVER_FISHER = new ResidentProfile(
            "river_fisher", "Pescador", VerdenWorldMod.id("textures/entity/residents/local.png"),
            "Pescador", "Paciente e falante", "Peixes, o nível dos rios e o tempo",
            "Fala olhando para a água e gosta de contar o que pescou.",
            "Fale baixo, o peixe escuta. Aqui passam todos os rios, então passa de tudo.",
            "De volta à beira d'água? Hoje o lago está generoso."
    );
    /** Vendedores de especiarias da Interseção, também do Prelúdio. */
    public static final ResidentProfile SPICE_VENDOR = new ResidentProfile(
            "spice_vendor", "Vendedor de especiarias", VerdenWorldMod.id("textures/entity/residents/market_vendor_procedural"),
            "Mercador", "Animado e insistente", "Especiarias, caravanas e preços",
            "Anuncia o que tem na banca e pergunta de onde o viajante vem.",
            "Especiarias dos quatro reinos! Tudo passa pela Interseção antes de chegar à sua mesa.",
            "Meu freguês voltou! Sinta esse cheiro, chegou hoje pela água."
    );

    /** Arquétipo original de NPC viajante; não representa personagem ou rota canônica. */
    public static final ResidentProfile TRAVELER = new ResidentProfile(
            "traveler", "Viajante", VerdenWorldMod.id("textures/entity/residents/local.png"),
            "Em viagem", "Cauteloso e curioso", "Estradas, hospedagem e notícias",
            "Conversa sobre deslocamentos e pergunta pelas condições das rotas, sem afirmar fatos fixos do mundo.",
            "Saudações. Estou de passagem. Como estão as estradas por aqui?",
            "Você de novo! Encontrou alguma rota interessante desde a última vez?"
    );

    /*
     * A corte dos quatro reinos. Os governantes e o Cavaleiro Esmeralda são dos livros; os
     * guardas, o arauto e todas as falas abaixo são conteúdo de gameplay.
     */
    private static final java.util.Map<String, ResidentProfile> COURT = new java.util.LinkedHashMap<>();
    static {
        court("rainha_lena", "Rainha Lena", "Rainha de Flerin",
                "Bem-vindo à sala do trono. Flerin ouve quem chega com respeito.");
        court("rei_konge", "Rei Konge", "Rei de Jord",
                "Você está diante do rei de Jord. Seja breve.");
        court("rainha_harley", "Rainha Harley", "Rainha de Veroogh",
                "Uma visita? Espero que tenha algo que valha o meu tempo.");
        court("rei_kizaki", "Rei Kizaki", "Rei de Nagdaar",
                "Poucos entram aqui por vontade própria. Meça as palavras.");
        court("cavaleiro_esmeralda", "Cavaleiro Esmeralda", "Cavaleiro de Nagdaar",
                "Nem mais um passo na direção do trono.");
        court("arauto", "Arauto", "Arauto da corte",
                "Audiências são anunciadas no salão. Aguarde com compostura.");
        court("guard_flerin", "Cavaleiro de Flerin", "Guarda de Flerin",
                "Paz em Flerin. Circule à vontade, mas não toque no que é da coroa.");
        court("guard_jord", "Guarda Real de Jord", "Guarda de Jord",
                "Alto. A Guarda Real está de olho. Comporte-se e pode seguir.");
        court("guard_veroogh", "Guarda do Palácio", "Guarda de Veroogh",
                "Bem-vindo ao Palácio Branco. Os corredores são vigiados.");
        court("guard_nagdaar", "Guarda de Nagdaar", "Guarda de Nagdaar",
                "Siga o seu caminho e não faça perguntas.");
    }

    private static void court(String id, String name, String role, String greeting) {
        COURT.put(id, new ResidentProfile(id, name,
                VerdenWorldMod.id("textures/entity/residents/" + id + "_procedural"),
                role, "Formal", "a corte e os deveres do reino", "Fala pouco e com formalidade.",
                greeting, greeting));
    }

    public static boolean isCourt(String id) {
        return COURT.containsKey(id);
    }

    private static final ResidentProfile[] STARTING_RESIDENTS = {AMALIA, TOMAS, IVO};
    private static final ResidentProfile[] AMBIENT_LOCALS = {
            LOCAL_WARM, LOCAL_BRIEF, LOCAL_CURIOUS, LOCAL_CAUTIOUS
    };

    private static ResidentProfile local(String id, String temperament, String style,
                                         String first, String familiar) {
        return new ResidentProfile(id, "Habitante local",
                VerdenWorldMod.id("textures/entity/residents/local.png"),
                "Sem ocupação definida", temperament, "Assuntos cotidianos da região",
                style, first, familiar);
    }

    /** Escolha estável por localidade/ordem de surgimento, sem aleatoriedade a cada tick. */
    public static ResidentProfile ambientLocal(String settlementId, int residentIndex) {
        int hash = settlementId == null ? 0 : settlementId.hashCode();
        return AMBIENT_LOCALS[Math.floorMod(hash + residentIndex * 13, AMBIENT_LOCALS.length)];
    }

    public static ResidentProfile byId(String id) {
        if (id == null) return LOCAL;
        if (COURT.containsKey(id)) return COURT.get(id);
        if (MARKET_VENDOR.id().equals(id)) return MARKET_VENDOR;
        if (TRAVELER.id().equals(id)) return TRAVELER;
        if (RIVER_FISHER.id().equals(id)) return RIVER_FISHER;
        if (SPICE_VENDOR.id().equals(id)) return SPICE_VENDOR;
        if (NAGDAAR_PATROL.id().equals(id)) return NAGDAAR_PATROL;
        if (VILLAES_TAVERN_HOST.id().equals(id)) return VILLAES_TAVERN_HOST;
        if (LOCAL.id().equals(id)) return LOCAL;
        for (ResidentProfile profile : AMBIENT_LOCALS) {
            if (profile.id().equals(id)) return profile;
        }
        if (id.startsWith("local_")) return LOCAL;
        for (ResidentProfile profile : STARTING_RESIDENTS) {
            if (profile.id().equals(id)) return profile;
        }
        return LOCAL;
    }

    public static ResidentProfile[] startingResidents() {
        return STARTING_RESIDENTS.clone();
    }
}
