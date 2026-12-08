package dev.randomevents.core;

import net.minecraft.nbt.CompoundTag;

public final class EventState {
    private final String eventId;
    private int elapsedTicks;
    private final int durationTicks;
    private final CompoundTag data;

    public EventState(String eventId, int durationTicks) {
        this(eventId, 0, durationTicks, new CompoundTag());
    }

    private EventState(String eventId, int elapsed, int duration, CompoundTag data) {
        this.eventId = eventId;
        this.elapsedTicks = Math.max(0, elapsed);
        this.durationTicks = Math.max(1, duration);
        this.data = data.copy();
    }

    public String eventId() { return eventId; }
    public int elapsedTicks() { return elapsedTicks; }
    public int durationTicks() { return durationTicks; }
    public boolean finished() { return elapsedTicks >= durationTicks; }
    public void advance() { elapsedTicks++; }
    public CompoundTag data() { return data; }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("Id", eventId);
        tag.putInt("Elapsed", elapsedTicks);
        tag.putInt("Duration", durationTicks);
        tag.put("Data", data.copy());
        return tag;
    }

    public static EventState load(CompoundTag tag) {
        return new EventState(tag.getString("Id"), tag.getInt("Elapsed"),
                tag.getInt("Duration"), tag.getCompound("Data"));
    }
}
