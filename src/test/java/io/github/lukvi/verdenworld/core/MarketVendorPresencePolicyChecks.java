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
        System.out.println("MarketVendorPresencePolicyChecks: OK");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
