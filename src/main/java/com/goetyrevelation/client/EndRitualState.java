package com.goetyrevelation.client;

import net.minecraft.core.BlockPos;
import org.jetbrains.annotations.Nullable;

/**
 * 客户端终末仪式状态（由 {@code EndRitualStatePayload} 写入）。
 * <p>
 * G1 / G2 都以它作为门控：“终末维度 + 仪式进行中 + 距离祭坛 400 格以内”。
 * 任何一次登入、断线、死亡重生、切维度都应该清空，避免残留状态把效果永久打开。
 */
public final class EndRitualState {

    @Nullable
    private static BlockPos pos;
    private static boolean running;

    private EndRitualState() {
    }

    public static void set(BlockPos pos, boolean running) {
        EndRitualState.pos = pos;
        EndRitualState.running = running;
    }

    public static void clear() {
        pos = null;
        running = false;
    }

    @Nullable
    public static BlockPos pos() {
        return pos;
    }

    public static boolean isRunning() {
        return running && pos != null;
    }
}
