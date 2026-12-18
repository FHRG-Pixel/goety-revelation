package com.goetyrevelation.client;

import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.network.ToggleSpiderClimbPayload;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 蜘蛛攀爬开关的客户端按键处理。
 */
@EventBusSubscriber(modid = GoetyRevelation.MOD_ID, value = Dist.CLIENT)
public final class SpiderClimbClientEvents {

    private SpiderClimbClientEvents() {
    }

    @SubscribeEvent
    public static void clientTick(ClientTickEvent.Post event) {
        while (SpiderClimbClient.SPIDER_CLIMB_KEY.consumeClick()) {
            if (Minecraft.getInstance().player != null) {
                PacketDistributor.sendToServer(new ToggleSpiderClimbPayload());
            }
        }
    }
}
