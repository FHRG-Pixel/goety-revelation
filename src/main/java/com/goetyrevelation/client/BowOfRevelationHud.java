package com.goetyrevelation.client;

import com.goetyrevelation.GoetyRevelation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.minecraft.util.Mth;

/**
 * 启示录之弓的弹幕/冷却 HUD（替换经验条位置的横向进度条）。
 */
@EventBusSubscriber(modid = GoetyRevelation.MOD_ID, value = Dist.CLIENT)
public final class BowOfRevelationHud {

    private static final int BAR_WIDTH = 182;
    private static final int BAR_HEIGHT = 5;

    private BowOfRevelationHud() {
    }

    @SubscribeEvent
    public static void render(RenderGuiEvent.Post event) {
        if (!BowHudState.isVisible()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.options.hideGui || minecraft.getDebugOverlay().showDebugScreen()) {
            return;
        }
        GuiGraphics graphics = event.getGuiGraphics();
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        int x = width / 2 - BAR_WIDTH / 2;
        int y = height - 29;
        int phase = BowHudState.getPhase();
        boolean barrage = phase == 2;
        float ratio = BowHudState.getDuration() <= 0 ? 0.0F
                : Mth.clamp((float) BowHudState.getRemaining() / BowHudState.getDuration(), 0.0F, 1.0F);
        int filled = Math.round(BAR_WIDTH * (barrage ? 1.0F - ratio : ratio));
        int color = barrage ? 0xFFB33A1E : 0xFF2E6FA8;
        graphics.fill(x - 1, y - 1, x + BAR_WIDTH + 1, y + BAR_HEIGHT + 1, 0x90000000);
        graphics.fill(x, y, x + BAR_WIDTH, y + BAR_HEIGHT, 0x60000000);
        if (filled > 0) {
            graphics.fill(x, y, x + filled, y + BAR_HEIGHT, color);
        }
        Component label = Component.translatable(
                barrage ? "hud.goety_revelation.bow.barrage" : "hud.goety_revelation.bow.cooldown");
        graphics.drawCenteredString(minecraft.font, label, width / 2, y - 11,
                barrage ? 0xFFD08A5A : 0xFF9CC8E8);
    }
}
