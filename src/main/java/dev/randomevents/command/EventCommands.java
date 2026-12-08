package dev.randomevents.command;

import com.mojang.brigadier.arguments.StringArgumentType;
import dev.randomevents.core.EventManager;
import dev.randomevents.core.EventRegistry;
import dev.randomevents.core.RandomEvent;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

public final class EventCommands {
    private EventCommands() {}

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("rev")
            .then(Commands.literal("start").requires(s -> s.hasPermission(2)).executes(c -> {
                var player = c.getSource().getPlayerOrException();
                var data = EventManager.data(player.serverLevel());
                data.setRunning(true);
                data.setPaused(false);
                return 1;
            }))
            .then(Commands.literal("stop").requires(s -> s.hasPermission(2)).executes(c -> {
                var player = c.getSource().getPlayerOrException();
                var data = EventManager.data(player.serverLevel());
                EventManager.endActive(player, data);
                data.setRunning(false);
                return 1;
            }))
            .then(Commands.literal("pause").requires(s -> s.hasPermission(2)).executes(c -> {
                var player = c.getSource().getPlayerOrException();
                var data = EventManager.data(player.serverLevel());
                data.setPaused(!data.paused());
                c.getSource().sendSuccess(() -> Component.translatable("command.random_events.paused"), false);
                return 1;
            }))
            .then(Commands.literal("skip").requires(s -> s.hasPermission(2)).executes(c -> {
                var player = c.getSource().getPlayerOrException();
                var data = EventManager.data(player.serverLevel());
                EventManager.endActive(player, data);
                data.setRemaining(0);
                return EventManager.triggerRandom(player, data) ? 1 : 0;
            }))
            .then(Commands.literal("trigger").then(Commands.argument("id", StringArgumentType.word())
                .suggests((c, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(
                    EventRegistry.all().stream().map(RandomEvent::id), b))
                .requires(s -> s.hasPermission(2)).executes(c -> {
                    var player = c.getSource().getPlayerOrException();
                    return EventManager.trigger(player, EventManager.data(player.serverLevel()),
                        StringArgumentType.getString(c, "id")) ? 1 : 0;
                })))
            .then(Commands.literal("list").executes(c -> {
                for (RandomEvent event : EventRegistry.all())
                    c.getSource().sendSuccess(() -> Component.literal(event.id()), false);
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
