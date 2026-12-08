package dev.randomevents.client;

import dev.randomevents.RandomEvents;
import dev.randomevents.config.EventConfig;
import dev.randomevents.network.ClientTimerState;
import dev.randomevents.network.TimerSyncPayload;
import dev.randomevents.network.ClientEventIntroState;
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

        if (ClientTimerState.visible()) drawTimerBar(event.getGuiGraphics(), minecraft);
        if (EventConfig.HUD_INTRO_ENABLED.get() && ClientEventIntroState.visible()) drawEventIntro(event.getGuiGraphics(), minecraft);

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


    private static void drawTimerBar(net.minecraft.client.gui.GuiGraphics graphics, Minecraft minecraft) {
        final int width=182, height=5;
        int x=(minecraft.getWindow().getGuiScaledWidth()-width)/2, y=3;
        int mode=ClientTimerState.mode();
        String time=ClientTimerState.format(ClientTimerState.remainingTicks());
        Component label; int color;
        if(mode==TimerSyncPayload.ACTIVE){
            label=Component.translatable("hud.random_events.active",Component.translatable("event.random_events."+ClientTimerState.eventId()),time);
            color=0xFFB04DFF;
        }else if(mode==TimerSyncPayload.PAUSED){label=Component.translatable("hud.random_events.paused",time);color=0xFF9A9A9A;}
        else{label=Component.translatable("hud.random_events.next",time);color=0xFF80FF20;}
        int filled=Math.round(width*ClientTimerState.fraction());
        graphics.fill(x-1,y-1,x+width+1,y+height+1,0xFF000000);
        graphics.fill(x,y,x+width,y+height,0xFF3A3A3A);
        if(filled>0)graphics.fill(x,y,x+filled,y+height,color);
        int textWidth=minecraft.font.width(label);
        graphics.drawString(minecraft.font,label,(minecraft.getWindow().getGuiScaledWidth()-textWidth)/2,y+height+3,0xFFFFFF,true);
    }

    private static void drawEventIntro(net.minecraft.client.gui.GuiGraphics graphics, Minecraft minecraft) {
        String id = ClientEventIntroState.eventId();
        if (id.isEmpty()) return;
        int alpha = Math.max(0, Math.min(255, Math.round(255.0F * ClientEventIntroState.alpha())));
        int color = (alpha << 24) | 0x00FFFFFF;
        Component title = Component.translatable("event.random_events." + id);
        Component hint = Component.translatable("event.random_events." + id + ".hint");
        int center = minecraft.getWindow().getGuiScaledWidth() / 2;
        int y = ClientTimerState.visible() ? 25 : 8;
        graphics.drawString(minecraft.font, title, center - minecraft.font.width(title) / 2, y, color, true);
        graphics.drawString(minecraft.font, hint, center - minecraft.font.width(hint) / 2, y + 12, color, true);
    }
}
