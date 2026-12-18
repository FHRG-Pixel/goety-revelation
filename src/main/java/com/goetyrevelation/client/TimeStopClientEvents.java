package com.goetyrevelation.client;

import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.network.TimeStopRequestPayload;
import com.goetyrevelation.time.TimeStopState;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 时间停止的客户端运行时逻辑。
 */
@EventBusSubscriber(modid = GoetyRevelation.MOD_ID, value = Dist.CLIENT)
public final class TimeStopClientEvents {

    private TimeStopClientEvents() {
    }

    @SubscribeEvent
    public static void clientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        while (TimeStopClient.TIME_STOP_KEY.consumeClick()) {
            if (minecraft.player != null) {
                PacketDistributor.sendToServer(new TimeStopRequestPayload());
            }
        }
        if (TimeStopState.active && TimeStopState.remainingTicks > 0) {
            TimeStopState.remainingTicks--;
            if (TimeStopState.remainingTicks <= 0) {
                TimeStopState.active = false;
            }
        }
    }

    /** 退出世界时清理静态时停状态，避免重连后残留冻结/灰屏。 */
    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        TimeStopState.reset();
    }

    @SubscribeEvent
    public static void freezeEntities(EntityTickEvent.Pre event) {
        var entity = event.getEntity();
        if (TimeStopState.isFrozen(entity)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void renderOverlay(RenderGuiEvent.Post event) {
        if (!TimeStopState.active) {
            return;
        }
        GuiGraphics graphics = event.getGuiGraphics();
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        // 灰化后处理生效时不再叠加平面蒙版；着色器被禁用或创建失败才回退
        if (!TimeStopGrayEffect.isEffectActive()) {
            graphics.fill(0, 0, width, height, 0x30606068);
        }
        Component text = Component.translatable("key.goety_revelation.time_stop")
                .withStyle(ChatFormatting.GRAY);
        // 画在快捷栏上方，避开顶部的 Boss 名称与血条
        graphics.drawCenteredString(Minecraft.getInstance().font, text, width / 2, height - 60, 0xFFFFFF);
    }
}
