package com.goetyrevelation.client.model.armor;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.entity.LivingEntity;

/**
 * 每个实体共享的披风状态。
 * <p>
 * 原作把状态挂在 EndingLibrary 的 {@code EntityExpandedContext} 上；移植版改用弱引用表，
 * 让原版渲染路径与 EpicFight 兼容路径拿到同一个 {@link ApocalyptiumCapeState} 实例。
 * 仅客户端渲染/客户端 tick 线程访问。
 */
public final class ApocalyptiumCapeStore {

    private static final Map<LivingEntity, Entry> ENTRIES = new WeakHashMap<>();

    private ApocalyptiumCapeStore() {
    }

    public static Entry entry(LivingEntity entity) {
        return ENTRIES.computeIfAbsent(entity, ignored -> new Entry());
    }

    public static final class Entry {
        public ApocalyptiumCapeState cape;
        public ApocalyptiumCapeState epicFightCape;
        public boolean epicFightActive;
        public int epicFightRenderTick = Integer.MIN_VALUE;
    }
}
