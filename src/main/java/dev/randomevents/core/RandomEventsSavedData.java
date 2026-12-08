package dev.randomevents.core;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class RandomEventsSavedData extends SavedData {
    public static final Factory<RandomEventsSavedData> FACTORY =
            new Factory<>(RandomEventsSavedData::new, RandomEventsSavedData::load, DataFixTypes.LEVEL);

    private boolean running = true;
    private boolean paused;
    private long remainingTicks = 6000;
    private long timerTotal = 6000;
    private long intervalTicks = 6000;
    private long minTicks = 3000;
    private long maxTicks = 9000;
    private boolean randomInterval;
    private String activeId = "";
    private CompoundTag activeState = new CompoundTag();
    private final List<String> history = new ArrayList<>();
    private final Map<String, Integer> eventWeights = new HashMap<>();
    private final Set<String> disabledEvents = new HashSet<>();
    private long ticksSinceDirty;
    private boolean defaultsInitialized;

    private RandomEventsSavedData() {}

    public static RandomEventsSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        RandomEventsSavedData data = new RandomEventsSavedData();
        data.defaultsInitialized = tag.getBoolean("DefaultsInitialized");
        data.running = tag.getBoolean("Running");
        data.paused = tag.getBoolean("Paused");
        data.remainingTicks = Math.max(0, tag.getLong("Remaining"));
        data.timerTotal = tag.contains("Total") ? Math.max(1, tag.getLong("Total")) : Math.max(1, data.remainingTicks);
        data.intervalTicks = Math.max(20, tag.getLong("Interval"));
        data.minTicks = Math.max(20, tag.getLong("Min"));
        data.maxTicks = Math.max(data.minTicks, tag.getLong("Max"));
        data.randomInterval = tag.getBoolean("Random");
        data.activeId = tag.getString("ActiveId");
        data.activeState = tag.getCompound("ActiveState").copy();
        ListTag list = tag.getList("History", 8);
        for (int i = 0; i < Math.min(5, list.size()); i++) data.history.add(list.getString(i));
        CompoundTag weights = tag.getCompound("EventWeights");
        for (String id : weights.getAllKeys()) data.eventWeights.put(id, Math.max(0, weights.getInt(id)));
        ListTag disabled = tag.getList("DisabledEvents", 8);
        for (int i = 0; i < disabled.size(); i++) data.disabledEvents.add(disabled.getString(i));
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putBoolean("DefaultsInitialized", defaultsInitialized);
        tag.putBoolean("Running", running);
        tag.putBoolean("Paused", paused);
        tag.putLong("Remaining", remainingTicks);
        tag.putLong("Total", timerTotal);
        tag.putLong("Interval", intervalTicks);
        tag.putLong("Min", minTicks);
        tag.putLong("Max", maxTicks);
        tag.putBoolean("Random", randomInterval);
        tag.putString("ActiveId", activeId);
        tag.put("ActiveState", activeState.copy());
        ListTag list = new ListTag();
        history.forEach(id -> list.add(StringTag.valueOf(id)));
        tag.put("History", list);
        CompoundTag weights = new CompoundTag();
        eventWeights.forEach(weights::putInt);
        tag.put("EventWeights", weights);
        ListTag disabled = new ListTag();
        disabledEvents.forEach(id -> disabled.add(StringTag.valueOf(id)));
        tag.put("DisabledEvents", disabled);
        return tag;
    }

    public void initializeDefaults(long interval) {
        if (defaultsInitialized) return;
        intervalTicks = Math.max(20L, interval);
        remainingTicks = intervalTicks;
        timerTotal = intervalTicks;
        defaultsInitialized = true;
        setDirty();
    }

    public boolean running() { return running; }
    public void setRunning(boolean value) { running = value; setDirty(); }
    public boolean paused() { return paused; }
    public void setPaused(boolean value) { paused = value; setDirty(); }
    public long remaining() { return remainingTicks; }
    public long timerTotal() { return Math.max(1L, timerTotal); }
    public void startTimer(long ticks) { remainingTicks = Math.max(0L, ticks); timerTotal = Math.max(1L, ticks); setDirty(); }
    public void setRemaining(long value) { remainingTicks = Math.max(0, value); setDirty(); }
    public void tickTimer() {
        if (remainingTicks > 0) {
            remainingTicks--;
            if (++ticksSinceDirty >= 20) {
                ticksSinceDirty = 0;
                setDirty();
            }
        }
    }
    public long interval() { return intervalTicks; }
    public void setInterval(long value) { intervalTicks = Math.max(20, value); randomInterval = false; setDirty(); }
    public void setRandomRange(long min, long max) { minTicks = Math.max(20, min); maxTicks = Math.max(minTicks, max); randomInterval = true; setDirty(); }
    public boolean randomInterval() { return randomInterval; }
    public long minTicks() { return minTicks; }
    public long maxTicks() { return maxTicks; }
    public String activeId() { return activeId; }
    public CompoundTag activeState() { return activeState.copy(); }
    public void setActive(String id, CompoundTag state) {
        activeId = id == null ? "" : id;
        activeState = state == null ? new CompoundTag() : state.copy();
        setDirty();
    }
    public void clearActive() { setActive("", new CompoundTag()); }
    public List<String> history() { return List.copyOf(history); }
    public void addHistory(String id) { history.remove(id); history.add(0, id); while (history.size() > 5) history.remove(5); setDirty(); }
    public boolean eventEnabled(String id) { return !disabledEvents.contains(id); }
    public void setEventEnabled(String id, boolean enabled) { if (enabled) disabledEvents.remove(id); else disabledEvents.add(id); setDirty(); }
    public int eventWeight(String id) { return eventWeights.getOrDefault(id, 1); }
    public void setEventWeight(String id, int weight) { eventWeights.put(id, Math.max(0, weight)); setDirty(); }
}
