package com.goetyrevelation.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/**
 * 客户端保存的弓阶段快照（由 {@code BowStatePayload} 写入）。
 */
public final class BowHudState {

    private static int phase;
    private static int remaining;
    private static int duration;
    private static float rate = 1.0F;
    private static boolean drawing;
    private static int lastTick = -1;

    private BowHudState() {
    }

    public static void set(int phase, int remaining, int duration, float rate, boolean drawing) {
        BowHudState.phase = phase;
        BowHudState.remaining = remaining;
        BowHudState.duration = duration;
        BowHudState.rate = rate;
        BowHudState.drawing = drawing;
        BowHudState.lastTick = Minecraft.getInstance().player == null
                ? -1 : Minecraft.getInstance().player.tickCount;
    }

    public static void clear() {
        BowHudState.phase = 0;
        BowHudState.remaining = 0;
        BowHudState.duration = 0;
        BowHudState.rate = 1.0F;
        BowHudState.drawing = false;
        BowHudState.lastTick = -1;
    }

    public static int getPhase() {
        return phase;
    }

    public static int getRemaining() {
        return remaining;
    }

    public static int getDuration() {
        return duration;
    }

    public static float getRate() {
        return rate;
    }

    public static boolean isDrawing() {
        return drawing;
    }

    public static int getLastTick() {
        return lastTick;
    }

    /** 当前是否应显示弹幕/冷却条。 */
    public static boolean isVisible() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || (phase != 2 && phase != 3) || lastTick < 0) {
            return false;
        }
        // 超过 40 tick 未收到同步视为过期（退出世界/切维度）
        return player.tickCount - lastTick < 40;
    }
}
