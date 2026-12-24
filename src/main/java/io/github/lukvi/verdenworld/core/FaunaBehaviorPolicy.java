package io.github.lukvi.verdenworld.core;

/** Como a fauna própria reage a uma pessoa. Distâncias são adaptações de gameplay. */
public final class FaunaBehaviorPolicy {
    public static final double DEER_ALERT_DISTANCE = 12.0;
    public static final double DEER_SNEAK_DISTANCE = 4.0;
    public static final double BOAR_WARNING_DISTANCE = 4.0;
    public static final double BOAR_GIVE_UP_DISTANCE = 14.0;

    private FaunaBehaviorPolicy() { }

    /** O cervo foge de longe; agachado chega-se perto, e quem oferece comida não assusta. */
    public static boolean deerShouldFlee(double squaredDistance, boolean sneaking, boolean offeringFood) {
        if (offeringFood) return false;
        double radius = sneaking ? DEER_SNEAK_DISTANCE : DEER_ALERT_DISTANCE;
        return squaredDistance <= radius * radius;
    }

    /** O javali só investe contra quem invade seu espaço de pé e sem comida na mão. */
    public static boolean boarShouldCharge(double squaredDistance, boolean sneaking, boolean offeringFood) {
        return !sneaking && !offeringFood
                && squaredDistance <= BOAR_WARNING_DISTANCE * BOAR_WARNING_DISTANCE;
    }

    public static boolean boarShouldGiveUp(double squaredDistance) {
        return squaredDistance > BOAR_GIVE_UP_DISTANCE * BOAR_GIVE_UP_DISTANCE;
    }
}
