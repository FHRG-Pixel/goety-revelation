package com.goetyrevelation.util;

/**
 * 额外伤害结算期的重入保护。
 * <p>
 * 当某个武器效果通过 {@code hurt} 追加一段伤害时，这段伤害会再次派发
 * {@code LivingIncomingDamageEvent} / {@code LivingDamageEvent}。若不屏蔽，
 * 吸血、虚空回响、处决等同类效果会对同一段追加伤害重复触发。
 * <p>
 * 使用 ThreadLocal 而不是静态布尔值：服务端多线程/多实体同帧结算时互不影响。
 */
public final class ExtraDamageGuard {

    private static final ThreadLocal<Integer> DEPTH = new ThreadLocal<>();

    private ExtraDamageGuard() {
    }

    public static boolean isActive() {
        Integer depth = DEPTH.get();
        return depth != null && depth > 0;
    }

    public static void push() {
        Integer depth = DEPTH.get();
        DEPTH.set(depth == null ? 1 : depth + 1);
    }

    public static void pop() {
        Integer depth = DEPTH.get();
        int next = (depth == null ? 0 : depth) - 1;
        if (next <= 0) {
            DEPTH.remove();
        } else {
            DEPTH.set(next);
        }
    }
}
