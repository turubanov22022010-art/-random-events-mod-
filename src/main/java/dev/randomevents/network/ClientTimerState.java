package dev.randomevents.network;

public final class ClientTimerState {
    private static final long STALE_NANOS=3_000_000_000L;
    private static volatile TimerSyncPayload payload;
    private static volatile long receivedNanos;
    private ClientTimerState(){}
    static void update(TimerSyncPayload next){payload=next;receivedNanos=System.nanoTime();}
    public static boolean visible(){TimerSyncPayload p=payload;return p!=null&&p.mode()!=TimerSyncPayload.HIDDEN&&System.nanoTime()-receivedNanos<STALE_NANOS;}
    public static int mode(){TimerSyncPayload p=payload;return p==null?TimerSyncPayload.HIDDEN:p.mode();}
    public static String eventId(){TimerSyncPayload p=payload;return p==null?"":p.eventId();}
    private static long ticksSinceUpdate(TimerSyncPayload p){return p.frozen()?0L:Math.min(20L,(System.nanoTime()-receivedNanos)/50_000_000L);}
    public static long remainingTicks(){TimerSyncPayload p=payload;if(p==null)return 0L;long since=ticksSinceUpdate(p);if(p.mode()==TimerSyncPayload.ACTIVE)return Math.max(0L,p.duration()-p.elapsed()-since);return Math.max(0L,p.remaining()-since);}
    public static float fraction(){TimerSyncPayload p=payload;if(p==null)return 0F;if(p.mode()==TimerSyncPayload.ACTIVE)return Math.min(1F,Math.max(0F,remainingTicks()/(float)Math.max(1,p.duration())));float left=remainingTicks()/(float)Math.max(1L,p.total());return Math.min(1F,Math.max(0F,1F-left));}
    public static String format(long ticks){long seconds=(ticks+19L)/20L;return String.format("%d:%02d",seconds/60L,seconds%60L);}
}
