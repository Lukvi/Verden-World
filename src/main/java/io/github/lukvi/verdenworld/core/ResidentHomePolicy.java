package io.github.lukvi.verdenworld.core;

/**
 * Limites determinísticos para descobrir um endereço residencial em camas
 * existentes. Os limites são uma decisão de desempenho do gameplay.
 */
public final class ResidentHomePolicy {
    public static final int HORIZONTAL_RADIUS = 12;
    public static final int MIN_VERTICAL_OFFSET = -8;
    public static final int MAX_VERTICAL_OFFSET = 8;

    /** Raio de atribuição de uma casa existente ao morador, distinto do raio de busca noturna. */
    public static final int HOME_ASSIGNMENT_RADIUS = 48;
    public static final int HOME_ASSIGNMENT_MIN_VERTICAL_OFFSET = -16;
    public static final int HOME_ASSIGNMENT_MAX_VERTICAL_OFFSET = 16;

    /** Reserva espacial para que duas camas do mesmo edifício não virem duas casas. */
    public static final int HOME_BUILDING_EXCLUSION_RADIUS = 8;
    public static final int HOME_BUILDING_VERTICAL_EXCLUSION = 6;

    /** Intervalo de nova busca quando o morador ainda não encontrou uma cama construída. */
    public static final long HOME_DISCOVERY_RETRY_TICKS = 600L;

    public static boolean isDiscoveryCoolingDown(long currentTime, long retryAfter) {
        return currentTime < retryAfter;
    }

    public static long nextDiscoveryRetry(long currentTime) {
        return currentTime > Long.MAX_VALUE - HOME_DISCOVERY_RETRY_TICKS
                ? Long.MAX_VALUE : currentTime + HOME_DISCOVERY_RETRY_TICKS;
    }

    private ResidentHomePolicy() { }


    /** Impede que saves antigos reservem a mesma cama pela metade oposta. */
    public static boolean isSameBedReservation(int headX, int headY, int headZ,
                                               int footX, int footY, int footZ,
                                               int assignedX, int assignedY, int assignedZ) {
        boolean matchesHead = headX == assignedX && headY == assignedY && headZ == assignedZ;
        boolean matchesFoot = footX == assignedX && footY == assignedY && footZ == assignedZ;
        return matchesHead || matchesFoot;
    }

    public static boolean isSameHouseReservation(int homeX, int homeY, int homeZ,
                                                 int assignedX, int assignedY, int assignedZ) {
        long dx = (long) homeX - assignedX;
        long dy = (long) homeY - assignedY;
        long dz = (long) homeZ - assignedZ;
        return Math.abs(dx) <= HOME_BUILDING_EXCLUSION_RADIUS
                && Math.abs(dz) <= HOME_BUILDING_EXCLUSION_RADIUS
                && Math.abs(dy) <= HOME_BUILDING_VERTICAL_EXCLUSION;
    }

    public static boolean isWithinAssignmentBounds(int originX, int originY, int originZ,
                                                   int candidateX, int candidateY, int candidateZ) {
        long dx = (long) candidateX - originX;
        long dy = (long) candidateY - originY;
        long dz = (long) candidateZ - originZ;
        return Math.abs(dx) <= HOME_ASSIGNMENT_RADIUS
                && Math.abs(dz) <= HOME_ASSIGNMENT_RADIUS
                && dy >= HOME_ASSIGNMENT_MIN_VERTICAL_OFFSET
                && dy <= HOME_ASSIGNMENT_MAX_VERTICAL_OFFSET;
    }

    public static boolean isWithinDiscoveryBounds(int originX, int originY, int originZ,
                                                   int candidateX, int candidateY, int candidateZ) {
        long dx = (long) candidateX - originX;
        long dy = (long) candidateY - originY;
        long dz = (long) candidateZ - originZ;
        return Math.abs(dx) <= HORIZONTAL_RADIUS
                && Math.abs(dz) <= HORIZONTAL_RADIUS
                && dy >= MIN_VERTICAL_OFFSET && dy <= MAX_VERTICAL_OFFSET;
    }
}
