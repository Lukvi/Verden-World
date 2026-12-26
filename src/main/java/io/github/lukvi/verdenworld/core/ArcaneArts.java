package io.github.lukvi.verdenworld.core;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Efeito jogável de cada habilidade de classe do Tomo. O nome e a descrição são canônicos;
 * tipo de efeito, escola visual, Aura e recarga são adaptações de gameplay.
 */
public final class ArcaneArts {
    /** kind = como funciona; school = cor e som; arg = variante (quantidade, criatura, forma). */
    public record Art(String kind, String school, String arg, int auraCost, int cooldownSeconds) {
        public String effect() { return "art:" + kind + ":" + school + ":" + arg; }
    }

    private static final Map<String, Art> ARTS = new HashMap<>();

    private ArcaneArts() { }

    public static Optional<Art> find(String subclass, String ability) {
        return Optional.ofNullable(ARTS.get(subclass + "|" + ability));
    }

    public static int size() { return ARTS.size(); }

    /** Cor de cada escola, usada nos efeitos, na HUD e no Grimório. */
    public static int color(String school) {
        return switch (school) {
            case "fire" -> 0xFF8A35;
            case "frost" -> 0x8FD8FF;
            case "storm" -> 0xFFE45C;
            case "shadow" -> 0x9B5BD6;
            case "light" -> 0xFFF3C4;
            case "nature" -> 0x6FCB5A;
            case "blood" -> 0xD8394A;
            case "sound" -> 0x5FD6D0;
            case "wind" -> 0xD5F0E8;
            case "earth" -> 0xB98D58;
            case "steel" -> 0xC3CBD8;
            default -> 0xB89CFF;
        };
    }

    /** Escola e figura de qualquer efeito, inclusive os antigos e as magias do Grimório. */
    public static String[] look(String effect) {
        if (effect == null) return new String[] {"arcane", "bolt"};
        if (effect.startsWith("art:")) {
            String[] parts = effect.split(":");
            return new String[] {parts[2], parts[1]};
        }
        if (effect.startsWith("spell:")) return switch (effect.substring(6)) {
            case "pirocinese" -> new String[] {"fire", "bolt"};
            case "vento" -> new String[] {"wind", "push"};
            case "telecinese" -> new String[] {"arcane", "root"};
            case "gelo" -> new String[] {"frost", "bolt"};
            case "hidrocinese" -> new String[] {"frost", "push"};
            case "teletransporte" -> new String[] {"arcane", "blink"};
            case "geocinese" -> new String[] {"earth", "wall"};
            case "defesa" -> new String[] {"arcane", "shield"};
            case "areia" -> new String[] {"earth", "nova"};
            case "nevoa" -> new String[] {"blood", "invis"};
            case "hipnose" -> new String[] {"shadow", "stun"};
            case "invisibilidade" -> new String[] {"arcane", "invis"};
            case "luz" -> new String[] {"light", "nova"};
            case "metamorfose" -> new String[] {"shadow", "form"};
            case "aura_explosiva" -> new String[] {"fire", "nova"};
            case "pragas" -> new String[] {"nature", "venom"};
            case "crono" -> new String[] {"arcane", "stun"};
            case "cura" -> new String[] {"light", "heal"};
            case "magia_negra" -> new String[] {"shadow", "drain"};
            case "thuum" -> new String[] {"fire", "nova"};
            default -> new String[] {"arcane", "bolt"};
        };
        return switch (effect) {
            case "fireball" -> new String[] {"fire", "bolt"};
            case "light_ray" -> new String[] {"light", "bolt"};
            case "sonic_note" -> new String[] {"sound", "bolt"};
            case "soul_steal", "life_drain" -> new String[] {"blood", "drain"};
            case "healing_ally" -> new String[] {"light", "heal"};
            case "timed_invulnerability", "hit_shield" -> new String[] {"light", "shield"};
            case "invisibility", "night_invisibility" -> new String[] {"shadow", "invis"};
            case "blink" -> new String[] {"shadow", "blink"};
            default -> new String[] {"arcane", "bolt"};
        };
    }

    private static void add(String subclass, String ability, String kind, String school, String arg, int cost, int seconds) {
        if (ARTS.put(subclass + "|" + ability, new Art(kind, school, arg, cost, seconds)) != null)
            throw new IllegalStateException("habilidade repetida: " + subclass + "|" + ability);
    }

    static {
        String s = "Assassino Salafrário";
        add(s, "Mãos Leves", "pickpocket", "steel", "-", 8, 45);
        add(s, "Clones Ilusórios", "summon", "arcane", "illusion", 22, 45);
        add(s, "Parkour Exímio", "leap", "wind", "-", 10, 20);
        s = "Assassino Venenoso";
        add(s, "Veneno Mortal", "imbue", "nature", "poison", 18, 40);
        add(s, "Cheiro Imobilizador", "root", "nature", "area", 26, 60);
        add(s, "Parkour Exímio", "leap", "wind", "-", 10, 20);
        s = "Assassino das Sombras";
        add(s, "Velocidade Alta", "speed", "shadow", "-", 12, 40);
        add(s, "Parkour Exímio", "leap", "wind", "-", 10, 20);
        add(s, "Sussurros de Matador", "bolt", "shadow", "stun", 20, 30);

        s = "Bardo Banjista";
        add(s, "Música Dançante", "dance", "sound", "-", 24, 60);
        add(s, "Caminho Sonoro", "leap", "sound", "water", 14, 40);
        add(s, "Encanto de Multidões", "charm", "sound", "-", 20, 60);
        s = "Bardo Flautista";
        add(s, "Encantador de Animais", "summon", "sound", "wolf", 30, 90);
        add(s, "Encanto de Multidões", "charm", "sound", "-", 20, 60);
        add(s, "Visão Noturna", "vision", "sound", "-", 8, 20);
        s = "Bardo Tamborista";
        add(s, "Ritmos de Ruína", "nova", "earth", "-", 34, 45);
        add(s, "Tambores Tempestuosos", "tempest", "storm", "-", 30, 30);
        add(s, "Ritmo Purificador", "cleanse", "sound", "-", 18, 30);
        add(s, "Cura Melódica", "heal", "sound", "full", 40, 60);

        s = "Bruxo Necromante";
        add(s, "Dreno Vital", "drain", "blood", "-", 22, 20);
        add(s, "Evocação Demoníaca", "summon", "shadow", "demon", 40, 120);
        add(s, "Pragas Malditas", "curse", "nature", "-", 28, 45);
        add(s, "Túmulos de Guerra", "summon", "shadow", "bones", 40, 120);
        s = "Bruxo Controlador";
        add(s, "Marcação Abissal", "charm", "shadow", "-", 26, 60);
        add(s, "Evocação da Succubus", "summon", "blood", "succubus", 34, 120);
        s = "Bruxo Ceifador";
        add(s, "Roubo de Alma", "drain", "shadow", "-", 22, 20);
        add(s, "Evocação do Espírito Troll", "summon", "frost", "troll", 45, 180);
        add(s, "Terror Psíquico", "fear", "shadow", "-", 24, 60);

        s = "Cartomante Baralhista";
        add(s, "Carta do Medo", "fear", "arcane", "-", 20, 45);
        add(s, "Leque de Cartas Flutuantes", "barrage", "arcane", "6", 30, 25);
        add(s, "Carta Cósmica", "swap", "arcane", "-", 18, 30);
        add(s, "Carta Móvel", "flight", "arcane", "-", 30, 120);
        add(s, "Carta Elementar", "ward", "arcane", "element", 24, 60);
        s = "Cartomante Enganador";
        add(s, "Reflexos Falsos", "summon", "arcane", "illusion", 28, 60);
        add(s, "Carta de Travessia", "blink", "shadow", "-", 18, 20);
        add(s, "Face Secreta", "invis", "arcane", "-", 20, 60);
        add(s, "Mentira do Destino", "root", "light", "single", 18, 45);
        s = "Cartomante Festeiro";
        add(s, "Cartas Rítmicas", "dance", "sound", "-", 24, 60);
        add(s, "Cartas Harmonizadas", "barrage", "sound", "8", 32, 30);

        s = "Caçador Ágil";
        add(s, "Velocidade Altíssima", "speed", "wind", "-", 14, 40);
        add(s, "Visão de Águia", "vision", "light", "far", 8, 20);
        add(s, "Suspiro de Foco", "imbue", "wind", "focus", 16, 30);
        add(s, "Ilusões Táticas", "summon", "arcane", "illusion", 20, 45);
        s = "Caçador Rastreador";
        add(s, "Rastreador Instintivo", "vision", "nature", "far", 10, 30);
        add(s, "Parkour Exímio", "leap", "wind", "-", 10, 20);
        add(s, "Camuflagem Natural", "invis", "nature", "-", 18, 60);
        add(s, "Passos Leves", "stealth", "nature", "-", 10, 40);
        add(s, "Armadilhas de Pé", "trap", "earth", "-", 16, 30);
        s = "Caçador de Feras";
        add(s, "Domínio Animal", "summon", "nature", "wolf", 30, 90);
        add(s, "Velocidade Extrema", "speed", "storm", "extreme", 22, 60);
        add(s, "Assobios Atordoantes", "stunburst", "sound", "-", 26, 45);

        s = "Druida Pele de Árvore";
        add(s, "Forma de Urso Pardo", "form", "earth", "bear", 30, 90);
        add(s, "Rugido Ensurdecedor", "stunburst", "earth", "-", 20, 45);
        add(s, "Garras Cortantes", "cleave", "nature", "-", 16, 10);
        add(s, "Forma de Pássaro", "flight", "wind", "-", 30, 120);
        add(s, "Lento e Pesado", "brace", "earth", "-", 8, 30);
        s = "Druida Feral";
        add(s, "Forma de Pantera", "form", "shadow", "panther", 26, 90);
        add(s, "Garras Afiadas", "cleave", "blood", "-", 16, 10);
        add(s, "Camuflagem Natural", "invis", "nature", "-", 18, 60);
        add(s, "Visão Noturna", "vision", "nature", "-", 8, 20);
        add(s, "Olfato Aguçado", "vision", "earth", "far", 10, 30);
        add(s, "Forma de Pássaro", "flight", "wind", "-", 30, 120);
        s = "Druida Verdeal";
        add(s, "Cura Verdeal", "heal", "nature", "group", 24, 45);
        add(s, "Natureza Ofensiva", "bolt", "nature", "root", 20, 12);
        add(s, "Enredamento", "root", "nature", "area", 26, 45);
        add(s, "Controle da Terra", "wall", "earth", "-", 20, 30);
        add(s, "Ressurreição em Massa", "revive", "nature", "group", 50, 600);
        add(s, "Forma de Pássaro", "flight", "wind", "-", 30, 120);
        add(s, "Personalidade", "drink", "earth", "-", 0, 120);

        s = "Feiticeiro Rúnico";
        add(s, "Assalto Vital", "drain", "arcane", "-", 22, 20);
        add(s, "Runa do Teleporte", "blink", "arcane", "-", 16, 15);
        add(s, "Canalização Mágica", "bolt", "arcane", "-", 18, 8);
        add(s, "Runa da Vida", "revive", "light", "self", 45, 600);
        s = "Feiticeiro Impuro";
        add(s, "Sacrifício Animal", "sacrifice", "blood", "-", 10, 120);
        add(s, "Sangue Ardente", "ward", "fire", "blood", 14, 45);
        add(s, "Fogo Interior", "breath", "fire", "blood", 14, 15);
        s = "Feiticeiro Evocador";
        add(s, "Comando Elemental", "nova", "frost", "-", 28, 30);
        add(s, "Teleporte Sombrio", "recall", "shadow", "-", 30, 60);
        add(s, "Evocação Demoníaca", "summon", "shadow", "demon3", 45, 150);
        add(s, "Fantasma de Guerra", "summon", "frost", "spectre", 50, 180);

        s = "Forfatter Son";
        add(s, "Big Daddy", "summon", "arcane", "golem", 35, 120);
        add(s, "Constelações Vivas", "vision", "light", "-", 8, 30);
        add(s, "Frutos do Papel", "meal", "nature", "-", 10, 300);
        add(s, "Ressurreição Escrita", "revive", "light", "group", 45, 600);
        add(s, "Fonte Curativa", "heal", "light", "full", 30, 40);
        add(s, "Golem de Montaria", "speed", "earth", "mount", 24, 90);
        add(s, "Morte Prevenida", "revive", "shadow", "self", 40, 600);
        add(s, "Barreiras de Pedra", "wall", "earth", "-", 20, 30);
        add(s, "Destino Escrito", "recall", "arcane", "-", 30, 60);
        add(s, "Barreira de Luz", "ward", "light", "dome", 45, 180);

        s = "Golemante Artesão";
        add(s, "Golem Companheiro", "summon", "steel", "golem", 30, 60);
        add(s, "Golem Titânico", "summon", "earth", "titan", 60, 600);
        s = "Golemante Elemental";
        add(s, "Golems Elementais", "summon", "frost", "icegolem", 34, 90);
        add(s, "Golems de Lava", "summon", "fire", "magma2", 48, 180);
        add(s, "Exército de Golemitas", "summon", "earth", "golemites", 40, 150);
        s = "Golemante Criador";
        add(s, "Golem Vivo", "summon", "arcane", "golem", 30, 60);
        add(s, "Golem de Minério", "summon", "steel", "golem", 36, 90);
        add(s, "Golem de Pedra/Terra", "summon", "earth", "golemites", 34, 90);

        s = "Ladino Mercenário";
        add(s, "Adagas Arremessadas", "bolt", "steel", "-", 14, 5);
        add(s, "Granadas de Fumaça", "blind", "shadow", "-", 20, 30);
        add(s, "Desarme e Arrombamento", "unlock", "steel", "-", 8, 10);
        add(s, "Ilusões Táticas", "summon", "arcane", "illusion", 24, 60);
        add(s, "Algemas Especiais", "root", "steel", "single", 18, 45);

        s = "Paladino Divino";
        add(s, "Modo Santo", "form", "light", "holy", 30, 300);
        add(s, "Escudo de Cura", "ward", "light", "heal", 24, 60);
        s = "Paladino Sombrio";
        add(s, "Modo Brutal", "form", "blood", "brutal", 30, 300);
        add(s, "Ressurreição Negra", "revive", "shadow", "self", 40, 600);

        s = "Pirata Pistoleiro";
        add(s, "Reflexos Rápidos", "speed", "steel", "-", 10, 40);
        add(s, "Jogo de Moedas", "bolt", "storm", "-", 14, 5);
        add(s, "Papagaio Real", "vision", "wind", "-", 6, 30);
        add(s, "Parkour Avançado", "leap", "wind", "-", 10, 20);
        add(s, "Intimidação Natural", "fear", "steel", "area", 22, 45);
        s = "Pirata Duelista";
        add(s, "Moedas Cortantes", "barrage", "storm", "3", 18, 10);
        add(s, "Rato de Navio", "curse", "nature", "-", 20, 45);
        add(s, "Riqueza Crescente", "coin", "storm", "-", 0, 1200);
        s = "Pirata Caçador de Tesouros";
        add(s, "Perito em Parkour", "leap", "wind", "-", 10, 20);
        add(s, "Instinto de Tesouro", "treasure", "storm", "-", 14, 60);
        add(s, "Movimentos Rápidos", "speed", "wind", "-", 12, 40);

        s = "Monge Alcoólatra";
        add(s, "Bafo de Fogo", "breath", "fire", "-", 16, 12);
        add(s, "Barrigada do Monge", "push", "earth", "strong", 18, 20);
        s = "Monge Espiritual";
        add(s, "Jejum de Corpo e Alma", "meal", "light", "fast", 10, 300);
        add(s, "Punho Ventoso", "bolt", "wind", "push", 16, 8);
        add(s, "Golpes Contínuos", "flurry", "wind", "-", 18, 15);
        add(s, "Agilidade Espiritual", "ward", "wind", "dodge", 16, 45);
        s = "Monge da Névoa";
        add(s, "Passo da Névoa", "blink", "wind", "-", 14, 12);
        add(s, "Transe Curativo", "heal", "frost", "group", 22, 40);
        add(s, "Bolinhos Espirituais", "barrage", "light", "3", 20, 12);

        s = "Xamã Elemental";
        add(s, "Magia Elemental", "bolt", "storm", "-", 18, 8);
        add(s, "Golem de Gelo", "summon", "frost", "icegolem", 34, 90);
        add(s, "Controle Elemental", "nova", "fire", "-", 28, 30);
        add(s, "Totem Flamejante", "totem", "fire", "-", 30, 90);
        s = "Xamã Espiritual";
        add(s, "Forma Espiritual", "form", "frost", "spirit", 24, 90);
        add(s, "Magia Espiritual", "bolt", "frost", "-", 18, 8);
        add(s, "Possessão Espiritual", "charm", "frost", "-", 30, 90);
        add(s, "Totem de Evocação", "summon", "nature", "wolf", 30, 90);
        add(s, "Vigília Ancestral", "vision", "light", "-", 6, 30);

        s = "Mago Arcano";
        add(s, "Teleporte", "blink", "arcane", "-", 16, 10);
        add(s, "Golem Arcano", "summon", "arcane", "golem", 35, 90);
        add(s, "Dimensão Alternativa", "invis", "arcane", "-", 24, 60);
        add(s, "Livro Voador", "totem", "arcane", "book", 30, 90);
        s = "Mago Vulcânico";
        add(s, "Teleporte", "blink", "fire", "-", 16, 10);
        add(s, "Golem de Lava", "summon", "fire", "magma", 36, 90);
        s = "Mago de Gelo";
        add(s, "Chuva de Gelo", "tempest", "frost", "-", 30, 25);
        add(s, "Teleporte", "blink", "frost", "-", 16, 10);
        add(s, "Golem de Gelo", "summon", "frost", "icegolem", 36, 90);
        add(s, "Congelamento Total", "ward", "frost", "iceblock", 35, 120);

        s = "Guerreiro de Ferro";
        add(s, "Escudo Defletor", "ward", "steel", "reflect", 18, 30);
        s = "Guerreiro Sanguinário";
        add(s, "Força Brutal", "cleave", "blood", "heavy", 20, 12);
        add(s, "Sede de Sangue", "brace", "blood", "lifesteal", 18, 60);
        s = "Guerreiro Assassino";
        add(s, "Golpes Fatais", "imbue", "blood", "fatal", 24, 60);

        s = "Sacerdote Sombrio";
        add(s, "Invocações", "summon", "shadow", "spectre1", 36, 120);
        add(s, "Magia", "drain", "shadow", "-", 22, 20);
        add(s, "Sacrifício", "sacrifice", "blood", "ally", 10, 120);
        add(s, "Ressurreição", "revive", "shadow", "self", 45, 600);
        s = "Sacerdote da Luz";
        add(s, "Invocações", "summon", "light", "spectre1", 36, 120);
        add(s, "Cura em Massa", "heal", "light", "group", 30, 40);
        add(s, "Proteção", "totem", "light", "heal", 28, 60);
        add(s, "Ataques", "bolt", "light", "-", 18, 8);
        add(s, "Ressurreição", "revive", "light", "group", 50, 600);
        s = "Sacerdote Purificante";
        add(s, "Cura", "cleanse", "light", "-", 18, 30);
        add(s, "Mobilidade", "blink", "light", "-", 16, 10);
        add(s, "Ataques", "bolt", "light", "-", 18, 8);
        add(s, "Imunidade", "cleanse", "nature", "immune", 16, 120);
        add(s, "Ressurreição", "revive", "light", "group", 50, 600);
    }
}
