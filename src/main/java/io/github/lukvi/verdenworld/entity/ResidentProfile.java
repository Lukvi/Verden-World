package io.github.lukvi.verdenworld.entity;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import net.minecraft.util.Identifier;

/**
 * Habitantes iniciais originais de gameplay (não personagens canônicos dos livros).
 * Os campos são dados de jogo, separados da entidade
 * e da renderização para permitir diálogos, preferências e rotinas sem refazer NPCs.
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

    /** Perfil neutro para figurantes gerados nas localidades; não define nome, origem ou história canônica. */
    public static final ResidentProfile LOCAL = new ResidentProfile(
            "local", "Habitante local", VerdenWorldMod.id("textures/entity/residents/local.png"),
            "Sem ocupação definida", "Personalidade variável", "Assuntos cotidianos da região",
            "Conversa de forma breve e cordial, sem afirmar fatos específicos sobre o cânone.",
            "Olá. É bom ver gente nova por aqui.",
            "Olá novamente. Espero que esteja aproveitando a região."
    );

    /** Arquétipo original de NPC viajante; não representa personagem ou rota canônica. */
    public static final ResidentProfile TRAVELER = new ResidentProfile(
            "traveler", "Viajante", VerdenWorldMod.id("textures/entity/residents/local.png"),
            "Em viagem", "Cauteloso e curioso", "Estradas, hospedagem e notícias",
            "Conversa sobre deslocamentos e pergunta pelas condições das rotas, sem afirmar fatos fixos do mundo.",
            "Saudações. Estou de passagem. Como estão as estradas por aqui?",
            "Você de novo! Encontrou alguma rota interessante desde a última vez?"
    );

    private static final ResidentProfile[] STARTING_RESIDENTS = {AMALIA, TOMAS, IVO};

    public static ResidentProfile byId(String id) {
        if (TRAVELER.id().equals(id)) return TRAVELER;
        if (LOCAL.id().equals(id) || (id != null && id.startsWith("local_"))) return LOCAL;
        for (ResidentProfile profile : STARTING_RESIDENTS) {
            if (profile.id().equals(id)) return profile;
        }
        return LOCAL;
    }

    public static ResidentProfile[] startingResidents() {
        return STARTING_RESIDENTS.clone();
    }
}
