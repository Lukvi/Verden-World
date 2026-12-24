package io.github.lukvi.verdenworld.core;

/** Regressões para presença contextual de comerciantes nas bancas. */
public final class MarketVendorPresencePolicyChecks {
    public static void main(String[] args) {
        require(MarketVendorPresencePolicy.shouldKeepPresent(true, true),
                "mercador permanece quando a banca está aberta e há jogador próximo");
        require(!MarketVendorPresencePolicy.shouldKeepPresent(true, false),
                "mercador é removido quando a área fica vazia");
        require(!MarketVendorPresencePolicy.shouldKeepPresent(false, true),
                "mercador não permanece após o fechamento");
        require(!MarketVendorPresencePolicy.shouldKeepPresent(false, false),
                "mercador não permanece quando a banca está fechada e vazia");

        require(MarketVendorPresencePolicy.shouldKeepVendorEntity(true, true, false),
                "banca ativa mantém uma única entidade de comerciante");
        require(!MarketVendorPresencePolicy.shouldKeepVendorEntity(true, true, true),
                "entidades duplicadas da mesma banca são descartadas");
        require(!MarketVendorPresencePolicy.shouldKeepVendorEntity(false, true, false),
                "fechamento remove também a entidade principal");
        require(!MarketVendorPresencePolicy.shouldKeepVendorEntity(true, false, false),
                "área vazia remove também a entidade principal");

        require(MarketVendorPresencePolicy.compareKeeperPriority(4.0, "b", 9.0, "a") < 0,
                "entidade mais próxima da banca é a representante");
        require(MarketVendorPresencePolicy.compareKeeperPriority(9.0, "a", 4.0, "b") > 0,
                "entidade mais distante perde prioridade");
        require(MarketVendorPresencePolicy.compareKeeperPriority(4.0, "a", 4.0, "b") < 0,
                "UUID desempata posições igualmente próximas de forma estável");
        require(MarketVendorPresencePolicy.compareKeeperPriority(Double.NaN, "a", 4.0, "b") > 0,
                "distância inválida não substitui representante válida");
        require(MarketVendorPresencePolicy.compareKeeperPriority(-1.0, "a", Double.POSITIVE_INFINITY, "b") == 0,
                "distâncias inválidas têm prioridade equivalente e usam desempate estável");

        double radius = MarketVendorPresencePolicy.SERVICE_RADIUS_BLOCKS;
        require(MarketVendorPresencePolicy.countsAsNearbyCustomer(false, 0, 0),
                "jogador ativo junto à banca conta como cliente");
        require(MarketVendorPresencePolicy.countsAsNearbyCustomer(false, radius, 0),
                "limite horizontal do atendimento é inclusivo");
        require(MarketVendorPresencePolicy.countsAsNearbyCustomer(false, 0, -radius),
                "distância negativa usa o mesmo raio horizontal");
        require(!MarketVendorPresencePolicy.countsAsNearbyCustomer(false, radius + 0.01, 0),
                "jogador além do raio não mantém o comerciante");
        require(!MarketVendorPresencePolicy.countsAsNearbyCustomer(false, radius, radius),
                "raio de atendimento é circular, não um quadrado alinhado aos eixos");
        double diagonalInside = radius / Math.sqrt(2.0);
        require(MarketVendorPresencePolicy.countsAsNearbyCustomer(false, diagonalInside, diagonalInside),
                "distância diagonal dentro do raio circular mantém o comerciante");
        require(!MarketVendorPresencePolicy.countsAsNearbyCustomer(false, Double.MAX_VALUE, Double.MAX_VALUE),
                "coordenadas finitas extremas não podem transbordar e ativar a banca");
        require(!MarketVendorPresencePolicy.countsAsNearbyCustomer(true, 1, 1),
                "espectador não ativa nem mantém a banca");
        require(!MarketVendorPresencePolicy.countsAsNearbyCustomer(false, Double.NaN, 0),
                "coordenada inválida não ativa a banca");
        require(!MarketVendorPresencePolicy.countsAsNearbyCustomer(false, Double.POSITIVE_INFINITY, 0),
                "distância infinita não ativa a banca");
        System.out.println("MarketVendorPresencePolicyChecks: OK");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
