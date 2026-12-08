package dev.randomevents.network;

public final class ClientEventIntroState {
    private static final long DURATION_NANOS = 5_000_000_000L;
    private static volatile String eventId = "";
    private static volatile long startedAt;
    private ClientEventIntroState() {}
    public static void show(String id) { eventId = id == null ? "" : id; startedAt = System.nanoTime(); }
    public static String eventId() { return eventId; }
    public static boolean visible() { return !eventId.isEmpty() && System.nanoTime() - startedAt < DURATION_NANOS; }
    public static float alpha() {
        long elapsed = Math.max(0L, System.nanoTime() - startedAt);
        if (elapsed >= DURATION_NANOS) return 0.0F;
        float fadeIn = Math.min(1.0F, elapsed / 350_000_000.0F);
        float fadeOut = Math.min(1.0F, (DURATION_NANOS - elapsed) / 700_000_000.0F);
        return Math.min(fadeIn, fadeOut);
    }
}
