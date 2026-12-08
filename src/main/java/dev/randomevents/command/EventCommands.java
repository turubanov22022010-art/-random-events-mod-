package dev.randomevents.command;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import dev.randomevents.core.EventManager;
import dev.randomevents.core.EventRegistry;
import dev.randomevents.core.RandomEvent;
import dev.randomevents.config.EventConfig;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

public final class EventCommands {
    private EventCommands() {}

    private static boolean allowed(CommandSourceStack source) {
        if (source.hasPermission(2)) return true;
        if (EventConfig.COMMANDS_NEED_CHEATS.get()) return false;
        var player = source.getPlayer();
        return player != null && source.getServer().isSingleplayerOwner(player.getGameProfile());
    }

    private static long parseInterval(String input) {
        String value = input.trim().toLowerCase(java.util.Locale.ROOT);
        if (value.isEmpty()) throw new IllegalArgumentException("Interval cannot be empty.");
        long multiplier = value.endsWith("h") ? 72000L : value.endsWith("m") ? 1200L : 20L;
        String number = (value.endsWith("s") || value.endsWith("m") || value.endsWith("h")) ? value.substring(0, value.length() - 1) : value;
        try {
            long ticks = Math.multiplyExact(Long.parseLong(number), multiplier);
            if (ticks < 20L || ticks > 720000L) throw new IllegalArgumentException("Interval must be between 1 second and 10 hours.");
            return ticks;
        } catch (NumberFormatException | ArithmeticException ex) {
            throw new IllegalArgumentException("Use a duration such as 30s, 5m or 1h.");
        }
    }

    private static String formatInterval(long ticks) {
        if (ticks % 72000L == 0) return (ticks / 72000L) + "h";
        if (ticks % 1200L == 0) return (ticks / 1200L) + "m";
        return (ticks / 20L) + "s";
    }

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("rev")
            .then(Commands.literal("start").requires(EventCommands::allowed).executes(c -> {
                var player = c.getSource().getPlayerOrException();
                var data = EventManager.data(player.serverLevel());
                data.setRunning(true);
                data.setPaused(false);
                c.getSource().sendSuccess(() -> Component.translatable("command.random_events.started"), false);
                return 1;
            }))
            .then(Commands.literal("stop").requires(EventCommands::allowed).executes(c -> {
                var player = c.getSource().getPlayerOrException();
                var data = EventManager.data(player.serverLevel());
                EventManager.cancelActive(player, data);
                data.setRunning(false);
                c.getSource().sendSuccess(() -> Component.translatable("command.random_events.stopped"), false);
                return 1;
            }))
            .then(Commands.literal("pause").requires(EventCommands::allowed).executes(c -> {
                var player = c.getSource().getPlayerOrException();
                var data = EventManager.data(player.serverLevel());
                data.setPaused(!data.paused());
                c.getSource().sendSuccess(() -> Component.translatable("command.random_events.paused"), false);
                return 1;
            }))
            .then(Commands.literal("skip").requires(EventCommands::allowed).executes(c -> {
                var player = c.getSource().getPlayerOrException();
                var data = EventManager.data(player.serverLevel());
                EventManager.endActive(player, data);
                data.setRemaining(0);
                return EventManager.triggerRandom(player, data) ? 1 : 0;
            }))
            .then(Commands.literal("interval").requires(EventCommands::allowed)
                .then(Commands.argument("duration", StringArgumentType.word()).executes(c -> {
                    try {
                        long ticks = parseInterval(StringArgumentType.getString(c, "duration"));
                        var data = EventManager.data(c.getSource().getPlayerOrException().serverLevel());
                        data.setInterval(ticks); EventManager.resetTimer(data);
                        c.getSource().sendSuccess(() -> Component.translatable("command.random_events.interval_set", formatInterval(ticks)), false);
                        return 1;
                    } catch (IllegalArgumentException ex) { c.getSource().sendFailure(Component.literal(ex.getMessage())); return 0; }
                }))
                .then(Commands.literal("random").then(Commands.argument("min", StringArgumentType.word())
                    .then(Commands.argument("max", StringArgumentType.word()).executes(c -> {
                        try {
                            long min = parseInterval(StringArgumentType.getString(c, "min"));
                            long max = parseInterval(StringArgumentType.getString(c, "max"));
                            if (min > max) throw new IllegalArgumentException("Minimum interval must not exceed maximum.");
                            var data = EventManager.data(c.getSource().getPlayerOrException().serverLevel());
                            data.setRandomRange(min, max); EventManager.resetTimer(data);
                            c.getSource().sendSuccess(() -> Component.translatable("command.random_events.random_interval", formatInterval(min), formatInterval(max)), false);
                            return 1;
                        } catch (IllegalArgumentException ex) { c.getSource().sendFailure(Component.literal(ex.getMessage())); return 0; }
                    })))))
            .then(Commands.literal("enable").requires(EventCommands::allowed)
                .then(Commands.argument("id", StringArgumentType.word())
                    .suggests((ctx,builder) -> net.minecraft.commands.SharedSuggestionProvider.suggest(EventRegistry.all().stream().map(RandomEvent::id),builder))
                    .executes(c -> {
                        String id=StringArgumentType.getString(c,"id");
                        if(EventRegistry.get(id)==null){c.getSource().sendFailure(Component.translatable("command.random_events.unknown_event"));return 0;}
                        EventManager.data(c.getSource().getPlayerOrException().serverLevel()).setEventEnabled(id,true);
                        c.getSource().sendSuccess(() -> Component.translatable("command.random_events.enabled",id),false);return 1;
                    })))
            .then(Commands.literal("disable").requires(EventCommands::allowed)
                .then(Commands.argument("id", StringArgumentType.word())
                    .suggests((ctx,builder) -> net.minecraft.commands.SharedSuggestionProvider.suggest(EventRegistry.all().stream().map(RandomEvent::id),builder))
                    .executes(c -> {
                        String id=StringArgumentType.getString(c,"id");
                        if(EventRegistry.get(id)==null){c.getSource().sendFailure(Component.translatable("command.random_events.unknown_event"));return 0;}
                        var player=c.getSource().getPlayerOrException();var data=EventManager.data(player.serverLevel());
                        if(id.equals(data.activeId()))EventManager.cancelActive(player,data);
                        data.setEventEnabled(id,false);
                        c.getSource().sendSuccess(() -> Component.translatable("command.random_events.disabled",id),false);return 1;
                    })))
            .then(Commands.literal("weight").requires(EventCommands::allowed)
                .then(Commands.argument("id", StringArgumentType.word())
                    .suggests((ctx,builder) -> net.minecraft.commands.SharedSuggestionProvider.suggest(EventRegistry.all().stream().map(RandomEvent::id),builder))
                    .then(Commands.argument("weight", IntegerArgumentType.integer(0,1000000)).executes(c -> {
                        String id=StringArgumentType.getString(c,"id");
                        if(EventRegistry.get(id)==null){c.getSource().sendFailure(Component.translatable("command.random_events.unknown_event"));return 0;}
                        int weight=IntegerArgumentType.getInteger(c,"weight");
                        EventManager.data(c.getSource().getPlayerOrException().serverLevel()).setEventWeight(id,weight);
                        c.getSource().sendSuccess(() -> Component.translatable("command.random_events.weight_set",id,weight),false);return 1;
                    }))))
            .then(Commands.literal("trigger").then(Commands.argument("id", StringArgumentType.word())
                .suggests((context, builder) -> net.minecraft.commands.SharedSuggestionProvider.suggest(
                    EventRegistry.all().stream().map(RandomEvent::id), builder))
                .requires(EventCommands::allowed).executes(c -> {
                    var player = c.getSource().getPlayerOrException();
                    return EventManager.trigger(player, EventManager.data(player.serverLevel()),
                        StringArgumentType.getString(c, "id")) ? 1 : 0;
                })))
            .then(Commands.literal("list").executes(c -> {
                for (RandomEvent registeredEvent : EventRegistry.all()) {
                    c.getSource().sendSuccess(() -> Component.literal(registeredEvent.id()), false);
                }
                return EventRegistry.size();
            }))
            .then(Commands.literal("status").executes(c -> {
                var player = c.getSource().getPlayerOrException();
                var data = EventManager.data(player.serverLevel());
                c.getSource().sendSuccess(() -> Component.literal(
                    "running=" + data.running() + ", paused=" + data.paused()
                    + ", remaining=" + data.remaining() + ", active=" + data.activeId()), false);
                return 1;
            }))
        );
    }
}
