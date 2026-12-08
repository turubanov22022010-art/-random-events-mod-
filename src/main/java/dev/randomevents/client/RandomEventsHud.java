package dev.randomevents.client;

import dev.randomevents.RandomEvents;
import dev.randomevents.config.EventConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

/** Lightweight local HUD. It deliberately performs no per-frame world scans. */
@EventBusSubscriber(modid = RandomEvents.MOD_ID, value = Dist.CLIENT)
public final class RandomEventsHud {
    private RandomEventsHud() {}

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        if (!EventConfig.HUD_ENABLED.get()) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui) return;

        int x = 8;
        int y = 8;
        var graphics = event.getGuiGraphics();
        graphics.drawString(minecraft.font,
                Component.translatable("hud.random_events.fps", minecraft.getFps()), x, y, 0xFFFFFF, true);
        y += 11;
        var pos = minecraft.player.blockPosition();
        graphics.drawString(minecraft.font,
                Component.translatable("hud.random_events.coordinates", pos.getX(), pos.getY(), pos.getZ()),
                x, y, 0xFFFFFF, true);
    }
}
