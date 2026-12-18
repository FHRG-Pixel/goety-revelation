package com.goetyrevelation.util;

/**
 * 访问 {@code LivingEntity.dead} 的桥接，用于阿波利昂演出复活后复位死亡标记。
 * <p>
 * 原版 {@code dead} 置位后 {@code die()} 会直接返回，导致复活后的 BOSS 再次被打到 0 血也不会死亡。
 */
public interface ApostleDeathStateAccess {

    void revelation$setDead(boolean dead);
}
