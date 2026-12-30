package io.github.lukvi.verdenworld.core;

/** Quarto de estalagem: diária, prazo e limite. Valores são adaptações de gameplay. */
public final class InnPolicy {
    private InnPolicy() { }

    public static final int PRICE = 8;
    public static final long DAY = 24_000L;
    public static final int MAX_DAYS = 7;
    public static final int SLOTS = 27;

    /** Até quando fica pago depois de mais uma diária; devolve {@code paidUntil} se já atingiu o limite. */
    public static long extend(long paidUntil, long now) {
        long from = Math.max(paidUntil, now);
        return from - now > (MAX_DAYS - 1) * DAY ? paidUntil : from + DAY;
    }

    public static boolean active(long paidUntil, long now) {
        return paidUntil > now;
    }

    /** Diárias que ainda restam, a começada conta como uma. */
    public static int daysLeft(long paidUntil, long now) {
        return active(paidUntil, now) ? (int) ((paidUntil - now + DAY - 1) / DAY) : 0;
    }
}
