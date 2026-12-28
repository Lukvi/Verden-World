package io.github.lukvi.verdenworld.core;

/** Quando o céu se enfeita. A aurora é adaptação: os livros não a descrevem. */
public final class NightSkyPolicy {
    /** Distância, em blocos, em que um lugar do Norte ainda vê a aurora. */
    public static final int NORTH_RANGE = 700;

    private NightSkyPolicy() { }

    public static boolean night(long timeOfDay) {
        long time = Math.floorMod(timeOfDay, 24000L);
        return time >= 13500L && time < 22500L;
    }

    /** Surge e some devagar nas pontas da noite, de 0 a 1. */
    public static float auroraStrength(long timeOfDay) {
        if (!night(timeOfDay)) return 0F;
        long time = Math.floorMod(timeOfDay, 24000L);
        return Math.min(1F, Math.min(time - 13500L, 22500L - time) / 1200F);
    }

    public static boolean northern(String locationId) {
        return locationId.equals("geerd") || locationId.equals("koold") || locationId.equals("veroogh");
    }
}
