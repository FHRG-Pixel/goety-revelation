package com.goetyrevelation.event;

import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.server.TreeKillerTask;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 怪异斧连锁伐木任务的服务器 tick 驱动。
 * <p>
 * 原作由 EndingLibrary 的 {@code ServerTaskManager} 统一 tick；1.21.1 移植版没有该框架，
 * 这里用 {@link ServerTickEvent.Post} 推进静态任务列表，任务自身负责阶段数、上限与结束。
 */
@EventBusSubscriber(modid = GoetyRevelation.MOD_ID)
public final class EerieAxeEvents {

    private EerieAxeEvents() {
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        TreeKillerTask.tickAll(event.getServer());
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        TreeKillerTask.clear();
    }
}
