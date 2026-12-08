package dev.randomevents.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class EventConfig {

    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.BooleanValue ENABLED;
    public static final ModConfigSpec.BooleanValue HUD_ENABLED;
    public static final ModConfigSpec.LongValue INTERVAL_TICKS;
    public static final ModConfigSpec.BooleanValue WORLD_DAMAGE_REVERSIBLE;
    public static final ModConfigSpec.BooleanValue COMMANDS_NEED_CHEATS;
    public static final ModConfigSpec.BooleanValue HUD_INTRO_ENABLED;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.push("general");
        ENABLED = builder.define("enabled", true);
        HUD_ENABLED = builder.define("hudEnabled", true);
        HUD_INTRO_ENABLED = builder.define("hudIntroEnabled", true);
        COMMANDS_NEED_CHEATS = builder.define("commandsNeedCheats", false);
        INTERVAL_TICKS = builder.defineInRange("intervalTicks", 6000L, 20L, 720000L);
        builder.pop();

        builder.push("world");
        WORLD_DAMAGE_REVERSIBLE = builder.define("worldDamageReversible", true);
        builder.pop();

        SPEC = builder.build();
    }

    private EventConfig() {
    }
}
