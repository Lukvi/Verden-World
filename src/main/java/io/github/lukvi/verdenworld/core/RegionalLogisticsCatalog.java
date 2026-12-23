package io.github.lukvi.verdenworld.core;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Catálogo de 100 componentes logísticos de Verden.
 * Valores e contratos são conteúdo de gameplay, não afirmações de cânone.
 */
public final class RegionalLogisticsCatalog {
    public enum Category { CARGO, ROAD_STATION, PORT_FACILITY, SHIP_UPGRADE, CARRIAGE_UPGRADE, TRADE_CONTRACT, ROUTE_EVENT, MARKET_STALL, CREW_ROLE, PASSENGER_SERVICE }
    public enum Mode { ROAD, RIVER, SEA }
    public record Feature(String id, Category category, String name, Mode mode,
                          String itemId, int value, String description) { }

    private static final List<Feature> FEATURES = List.of(
        new Feature("grain_sack", Category.CARGO, "Sacos de grãos", Mode.ROAD, "minecraft:wheat", 2, "Trigo seco em sacos resistentes."),
        new Feature("flour_barrel", Category.CARGO, "Barril de farinha", Mode.ROAD, "minecraft:wheat", 3, "Farinha moída para padarias e cozinhas."),
        new Feature("bread_crate", Category.CARGO, "Caixa de pães", Mode.ROAD, "minecraft:bread", 2, "Pães embalados para estalagens."),
        new Feature("root_vegetable_crate", Category.CARGO, "Caixa de raízes", Mode.ROAD, "minecraft:carrot", 2, "Cenouras e raízes de longa conservação."),
        new Feature("fresh_fish_barrel", Category.CARGO, "Barril de peixe fresco", Mode.ROAD, "minecraft:cod", 4, "Peixe fresco que exige viagem curta."),
        new Feature("smoked_fish_crate", Category.CARGO, "Caixa de peixe defumado", Mode.ROAD, "minecraft:cod", 2, "Peixe conservado para viagens longas."),
        new Feature("timber_bundle", Category.CARGO, "Feixe de madeira", Mode.ROAD, "minecraft:oak_log", 5, "Toras e tábuas para oficinas."),
        new Feature("leather_roll", Category.CARGO, "Rolo de couro", Mode.ROAD, "minecraft:leather", 2, "Couro tratado para selaria e armaduras."),
        new Feature("cooked_rations", Category.CARGO, "Engradado de rações", Mode.ROAD, "minecraft:cooked_chicken", 2, "Refeições prontas para tripulações."),
        new Feature("stew_cask", Category.CARGO, "Barril de ensopado", Mode.ROAD, "verden_world:travel_stew", 3, "Refeição preparada para caravanas."),
        new Feature("waystation_inn", Category.ROAD_STATION, "Estalagem de estrada", Mode.ROAD, "", 1, "Descanso, refeições e troca de notícias."),
        new Feature("horse_relay", Category.ROAD_STATION, "Posto de muda", Mode.ROAD, "", 2, "Troca de cavalos para viagens longas."),
        new Feature("wheelwright_yard", Category.ROAD_STATION, "Oficina de rodas", Mode.ROAD, "", 1, "Conserto de eixos, rodas e carrocerias."),
        new Feature("roadside_forge", Category.ROAD_STATION, "Forja de caminho", Mode.ROAD, "", 1, "Reparo de ferraduras e ferragens."),
        new Feature("covered_warehouse", Category.ROAD_STATION, "Armazém coberto", Mode.ROAD, "", 2, "Protege carga da chuva e do desgaste."),
        new Feature("toll_gate", Category.ROAD_STATION, "Portão de pedágio", Mode.ROAD, "", 1, "Registra tráfego e recolhe taxas."),
        new Feature("guard_watchpost", Category.ROAD_STATION, "Posto de guarda", Mode.ROAD, "", 1, "Patrulha e escolta de caravanas."),
        new Feature("stable_yard", Category.ROAD_STATION, "Pátio de estábulos", Mode.ROAD, "", 2, "Abrigo e alimentação de montarias."),
        new Feature("roadside_shrine", Category.ROAD_STATION, "Oratório de viajantes", Mode.ROAD, "", 1, "Ponto de descanso e pequenas doações."),
        new Feature("caravan_market", Category.ROAD_STATION, "Feira de estrada", Mode.ROAD, "", 2, "Compra e venda de mercadorias de passagem."),
        new Feature("deepwater_quay", Category.PORT_FACILITY, "Cais de águas profundas", Mode.SEA, "", 2, "Recebe embarcações mercantes maiores."),
        new Feature("fishing_pier", Category.PORT_FACILITY, "Píer de pesca", Mode.SEA, "", 1, "Desembarque de pescado e redes."),
        new Feature("shipyard_slipway", Category.PORT_FACILITY, "Carreira naval", Mode.SEA, "", 2, "Reparo de casco e construção naval."),
        new Feature("harbor_crane", Category.PORT_FACILITY, "Guindaste portuário", Mode.SEA, "", 2, "Movimentação de caixas e barris."),
        new Feature("customs_house", Category.PORT_FACILITY, "Alfândega", Mode.SEA, "", 1, "Inspeção, tributos e registros de carga."),
        new Feature("sailmaker_loft", Category.PORT_FACILITY, "Ateliê de velas", Mode.SEA, "", 1, "Costura e reparo de velas."),
        new Feature("ropewalk", Category.PORT_FACILITY, "Cordoaria", Mode.SEA, "", 1, "Produção de cordas e cabos."),
        new Feature("pilot_station", Category.PORT_FACILITY, "Casa de práticos", Mode.SEA, "", 2, "Guias locais para entrada e saída do porto."),
        new Feature("dry_dock", Category.PORT_FACILITY, "Doca seca", Mode.SEA, "", 2, "Manutenção profunda de embarcações."),
        new Feature("lighthouse", Category.PORT_FACILITY, "Farol costeiro", Mode.SEA, "", 1, "Referência visual e segurança da navegação."),
        new Feature("reinforced_keel", Category.SHIP_UPGRADE, "Quilha reforçada", Mode.SEA, "", 1, "Melhora a resistência do casco."),
        new Feature("expanded_hold", Category.SHIP_UPGRADE, "Porão ampliado", Mode.SEA, "", 2, "Aumenta o espaço de carga útil."),
        new Feature("spare_sail", Category.SHIP_UPGRADE, "Vela sobressalente", Mode.SEA, "", 1, "Reduz o tempo de reparo em viagem."),
        new Feature("storm_rigging", Category.SHIP_UPGRADE, "Cordame de tempestade", Mode.SEA, "", 1, "Permite recolher velas com segurança."),
        new Feature("navigation_charts", Category.SHIP_UPGRADE, "Cartas náuticas", Mode.SEA, "", 1, "Ajuda a planejar rotas entre ilhas."),
        new Feature("ship_compass", Category.SHIP_UPGRADE, "Bússola de bordo", Mode.SEA, "", 1, "Mantém orientação em mar aberto."),
        new Feature("bilge_pump", Category.SHIP_UPGRADE, "Bomba de porão", Mode.SEA, "", 1, "Remove água acumulada no casco."),
        new Feature("deck_crane", Category.SHIP_UPGRADE, "Guincho de convés", Mode.SEA, "", 2, "Facilita içar carga pesada."),
        new Feature("cold_storage", Category.SHIP_UPGRADE, "Compartimento fresco", Mode.SEA, "", 1, "Conserva alimentos perecíveis."),
        new Feature("signal_lanterns", Category.SHIP_UPGRADE, "Lanternas de sinalização", Mode.SEA, "", 1, "Melhora comunicação entre embarcações."),
        new Feature("padded_bench", Category.CARRIAGE_UPGRADE, "Banco acolchoado", Mode.ROAD, "", 1, "Aumenta o conforto dos passageiros."),
        new Feature("weather_canopy", Category.CARRIAGE_UPGRADE, "Capota impermeável", Mode.ROAD, "", 1, "Protege passageiros da chuva."),
        new Feature("reinforced_axle", Category.CARRIAGE_UPGRADE, "Eixo reforçado", Mode.ROAD, "", 1, "Suporta viagens com carga maior."),
        new Feature("iron_rim_wheels", Category.CARRIAGE_UPGRADE, "Aros de ferro", Mode.ROAD, "", 1, "Reduz desgaste das rodas."),
        new Feature("suspension_springs", Category.CARRIAGE_UPGRADE, "Molas de suspensão", Mode.ROAD, "", 1, "Suaviza trajetos irregulares."),
        new Feature("luggage_rack", Category.CARRIAGE_UPGRADE, "Bagageiro externo", Mode.ROAD, "", 2, "Leva malas sem ocupar assentos."),
        new Feature("lantern_mounts", Category.CARRIAGE_UPGRADE, "Suportes de lampião", Mode.ROAD, "", 1, "Ilumina viagens noturnas."),
        new Feature("winter_blankets", Category.CARRIAGE_UPGRADE, "Mantas de viagem", Mode.ROAD, "", 1, "Protege passageiros do frio."),
        new Feature("lockable_luggage", Category.CARRIAGE_UPGRADE, "Baú trancado", Mode.ROAD, "", 1, "Protege objetos pessoais."),
        new Feature("medical_compartment", Category.CARRIAGE_UPGRADE, "Compartimento médico", Mode.ROAD, "", 1, "Transporta primeiros socorros."),
        new Feature("flerin_grain_contract", Category.TRADE_CONTRACT, "Contrato de grãos Flerin–Veroogh", Mode.ROAD, "minecraft:wheat", 12, "Abastecimento de padarias e cozinhas."),
        new Feature("veroogh_timber_contract", Category.TRADE_CONTRACT, "Contrato de madeira Veroogh–Montainezz", Mode.ROAD, "minecraft:oak_log", 10, "Madeira para oficinas e reparos."),
        new Feature("okse_fish_contract", Category.TRADE_CONTRACT, "Contrato de pescado Okse–Flerin", Mode.ROAD, "minecraft:cod", 8, "Pescado para mercados costeiros."),
        new Feature("jord_leather_contract", Category.TRADE_CONTRACT, "Contrato de couro Jord–Grandeza", Mode.ROAD, "minecraft:leather", 8, "Couro para selaria e guarnições."),
        new Feature("juttok_ration_contract", Category.TRADE_CONTRACT, "Contrato de rações Juttok–Okse", Mode.ROAD, "minecraft:cooked_chicken", 8, "Provisões para marinheiros."),
        new Feature("maariz_supply_contract", Category.TRADE_CONTRACT, "Contrato de provisões Maariz–Ost Sirener", Mode.ROAD, "verden_world:travel_stew", 6, "Abastecimento de entrepostos insulares."),
        new Feature("geerd_bread_contract", Category.TRADE_CONTRACT, "Contrato de pão Geerd–Hejury", Mode.ROAD, "minecraft:bread", 8, "Abastecimento de vilas próximas."),
        new Feature("hjam_root_contract", Category.TRADE_CONTRACT, "Contrato de raízes Hjam–Rodi", Mode.ROAD, "minecraft:carrot", 10, "Comércio de hortaliças."),
        new Feature("minas_iron_contract", Category.TRADE_CONTRACT, "Contrato de minério Minas de Yettus–Rodi", Mode.ROAD, "minecraft:iron_ingot", 6, "Materiais para ferreiros."),
        new Feature("porto_jord_cargo_contract", Category.TRADE_CONTRACT, "Contrato portuário Porto de Jord–Jord", Mode.ROAD, "minecraft:oak_log", 10, "Movimentação de carga entre cais e capital."),
        new Feature("calm_winds", Category.ROUTE_EVENT, "Ventos favoráveis", Mode.SEA, "", 1, "Reduz a demora de uma travessia."),
        new Feature("cross_current", Category.ROUTE_EVENT, "Corrente transversal", Mode.SEA, "", 2, "Exige correção de rota."),
        new Feature("dense_fog", Category.ROUTE_EVENT, "Nevoeiro costeiro", Mode.SEA, "", 3, "Reduz visibilidade perto de ilhas."),
        new Feature("storm_front", Category.ROUTE_EVENT, "Frente de tempestade", Mode.SEA, "", 4, "Pode atrasar a partida."),
        new Feature("floating_debris", Category.ROUTE_EVENT, "Detritos flutuantes", Mode.SEA, "", 2, "Exige vigia reforçada."),
        new Feature("pirate_sighting", Category.ROUTE_EVENT, "Velas suspeitas no horizonte", Mode.SEA, "", 4, "Pode exigir escolta ou desvio."),
        new Feature("lighthouse_signal", Category.ROUTE_EVENT, "Sinal de farol", Mode.SEA, "", 1, "Ajuda a localizar entrada segura."),
        new Feature("favorable_tide", Category.ROUTE_EVENT, "Maré favorável", Mode.SEA, "", 1, "Facilita atracação."),
        new Feature("damaged_rigging", Category.ROUTE_EVENT, "Cordame danificado", Mode.SEA, "", 3, "Exige reparo antes de seguir."),
        new Feature("resupply_island", Category.ROUTE_EVENT, "Parada de reabastecimento", Mode.SEA, "", 2, "Permite renovar provisões em viagem."),
        new Feature("bakers_stall", Category.MARKET_STALL, "Banca do padeiro", Mode.ROAD, "minecraft:bread", 3, "Pães, tortas e farinha."),
        new Feature("greengrocer_stall", Category.MARKET_STALL, "Banca de hortaliças", Mode.ROAD, "minecraft:carrot", 3, "Raízes e produtos de horta."),
        new Feature("fishmongers_stall", Category.MARKET_STALL, "Banca do peixeiro", Mode.ROAD, "minecraft:cod", 3, "Peixe fresco e conservado."),
        new Feature("timber_merchants_stall", Category.MARKET_STALL, "Banca de madeira", Mode.ROAD, "minecraft:oak_log", 3, "Toras, tábuas e carvão."),
        new Feature("tanners_stall", Category.MARKET_STALL, "Banca do curtidor", Mode.ROAD, "minecraft:leather", 3, "Couro, tiras e bolsas."),
        new Feature("cooks_stall", Category.MARKET_STALL, "Banca de refeições", Mode.ROAD, "verden_world:travel_stew", 3, "Ensopados e rações."),
        new Feature("herbalists_stall", Category.MARKET_STALL, "Banca de ervas", Mode.ROAD, "minecraft:azure_bluet", 2, "Ervas e preparados simples."),
        new Feature("potters_stall", Category.MARKET_STALL, "Banca do oleiro", Mode.ROAD, "minecraft:flower_pot", 2, "Potes, vasos e recipientes."),
        new Feature("clothiers_stall", Category.MARKET_STALL, "Banca do alfaiate", Mode.ROAD, "minecraft:white_wool", 2, "Tecidos, mantas e roupas."),
        new Feature("bookbinders_stall", Category.MARKET_STALL, "Banca do encadernador", Mode.ROAD, "minecraft:book", 2, "Livros, mapas e cadernos."),
        new Feature("helmsman", Category.CREW_ROLE, "Timoneiro", Mode.SEA, "", 1, "Mantém o rumo e ajusta o leme."),
        new Feature("lookout", Category.CREW_ROLE, "Vigia do mastro", Mode.SEA, "", 1, "Observa costa, clima e embarcações."),
        new Feature("boatswain", Category.CREW_ROLE, "Contramestre", Mode.SEA, "", 1, "Organiza tarefas do convés."),
        new Feature("cargo_master", Category.CREW_ROLE, "Mestre de carga", Mode.SEA, "", 2, "Registra e distribui mercadorias."),
        new Feature("sail_handler", Category.CREW_ROLE, "Marinheiro de velas", Mode.SEA, "", 1, "Ajusta velas conforme o vento."),
        new Feature("ship_cook", Category.CREW_ROLE, "Cozinheiro de bordo", Mode.SEA, "", 1, "Prepara refeições para a tripulação."),
        new Feature("shipwright", Category.CREW_ROLE, "Carpinteiro naval", Mode.SEA, "", 1, "Repara tábuas e partes do casco."),
        new Feature("navigator", Category.CREW_ROLE, "Navegador", Mode.SEA, "", 1, "Consulta mapas e escolhe a rota."),
        new Feature("harbor_pilot", Category.CREW_ROLE, "Prático do porto", Mode.SEA, "", 1, "Conduz embarcação em águas difíceis."),
        new Feature("deckhand", Category.CREW_ROLE, "Grumete", Mode.SEA, "", 1, "Auxilia em tarefas gerais do navio."),
        new Feature("scheduled_departure", Category.PASSENGER_SERVICE, "Partida em horário marcado", Mode.ROAD, "", 1, "Organiza embarque e horários."),
        new Feature("ticket_counter", Category.PASSENGER_SERVICE, "Guichê de passagens", Mode.ROAD, "", 1, "Registra passageiros e destinos."),
        new Feature("luggage_check", Category.PASSENGER_SERVICE, "Conferência de bagagens", Mode.ROAD, "", 1, "Evita perda de volumes."),
        new Feature("family_compartment", Category.PASSENGER_SERVICE, "Compartimento familiar", Mode.ROAD, "", 2, "Permite viajar com acompanhantes."),
        new Feature("priority_seat", Category.PASSENGER_SERVICE, "Assento prioritário", Mode.ROAD, "", 1, "Reserva assento para quem precisa."),
        new Feature("night_coach", Category.PASSENGER_SERVICE, "Carruagem noturna", Mode.ROAD, "", 1, "Viagem com lanternas e mantas."),
        new Feature("rest_stop", Category.PASSENGER_SERVICE, "Parada de descanso", Mode.ROAD, "", 1, "Pausa para água e alimentação."),
        new Feature("escort_service", Category.PASSENGER_SERVICE, "Escolta de estrada", Mode.ROAD, "", 1, "Guarda acompanha trechos perigosos."),
        new Feature("parcel_delivery", Category.PASSENGER_SERVICE, "Entrega de encomendas", Mode.ROAD, "", 2, "Leva pacotes junto aos passageiros."),
        new Feature("lost_property_office", Category.PASSENGER_SERVICE, "Achados e perdidos", Mode.ROAD, "", 1, "Registra e devolve pertences esquecidos.")
    );

    private RegionalLogisticsCatalog() { }

    public static List<Feature> all() { return FEATURES; }
    public static List<Feature> inCategory(Category category) {
        return FEATURES.stream().filter(feature -> feature.category() == category).toList();
    }
    public static Feature find(String id) {
        return FEATURES.stream().filter(feature -> feature.id().equals(id)).findFirst().orElse(null);
    }

    /** Peso de uma unidade de carga; mercadorias não catalogadas usam peso padrão 1. */
    public static int unitWeight(String itemId) {
        return FEATURES.stream().filter(feature -> feature.category() == Category.CARGO
                        && feature.itemId().equals(itemId))
                .mapToInt(Feature::value).findFirst().orElse(1);
    }

    /** Capacidade de remessa ponderada por estações, instalações, melhorias e tripulação. */
    public static int shipmentCapacity(Mode mode) {
        int infrastructure = FEATURES.stream()
                .filter(feature -> feature.mode() == mode)
                .filter(feature -> feature.category() == Category.ROAD_STATION
                        || feature.category() == Category.PORT_FACILITY
                        || feature.category() == Category.SHIP_UPGRADE
                        || feature.category() == Category.CARRIAGE_UPGRADE
                        || feature.category() == Category.CREW_ROLE)
                .mapToInt(Feature::value).sum();
        return 8 + Math.min(8, infrastructure / 12);
    }

    /** Capacidade de peso aproximada por remessa, derivada da capacidade de transporte. */
    public static int weightCapacity(Mode mode) {
        return shipmentCapacity(mode) * 4;
    }

    /** Assentos extras que podem ser oferecidos por serviços de passageiros. */
    public static int passengerSeats(Mode mode) {
        int seats = FEATURES.stream().filter(feature -> feature.category() == Category.PASSENGER_SERVICE
                        && feature.mode() == mode).mapToInt(Feature::value).sum();
        return Math.min(12, 2 + seats);
    }

    /** Quantidade diária de demanda associada a uma banca específica. */
    public static int marketDemand(String itemId) {
        return FEATURES.stream().filter(feature -> feature.category() == Category.MARKET_STALL
                        && feature.itemId().equals(itemId)).mapToInt(Feature::value).sum();
    }

    public static Map<Category, Long> categoryCounts() {
        return FEATURES.stream().collect(Collectors.groupingBy(Feature::category, Collectors.counting()));
    }
}
