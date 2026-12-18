package com.goetyrevelation.time;

import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;

/**
 * 客户端时间停止状态（由 S2C 包写入）。
 */
public final class TimeStopState {

    public static boolean active;
    public static int remainingTicks;
    public static ResourceLocation dimension;
    public static UUID caster;

    private TimeStopState() {
    }

    public static void set(boolean active, int ticks, ResourceLocation dimension, UUID caster) {
        TimeStopState.active = active;
        TimeStopState.remainingTicks = ticks;
        TimeStopState.dimension = dimension;
        TimeStopState.caster = caster;
    }

    public static void reset() {
        active = false;
        remainingTicks = 0;
        dimension = null;
        caster = null;
    }

    /**
     * 客户端冻结判定必须与服务端 {@code TimeStopHandler#isFrozen} 对齐，
     * 否则创造玩家/施术者的仆从与投射物会在客户端被冻结、服务端却继续移动。
     */
    public static boolean isFrozen(Entity entity) {
        if (!active || remainingTicks <= 0 || dimension == null
                || !dimension.equals(entity.level().dimension().location())
                || entity.getUUID().equals(caster)) {
            return false;
        }
        if (entity instanceof Player player && player.isCreative()) {
            return false;
        }
        if (caster != null) {
            if (entity instanceof OwnableEntity ownable && caster.equals(ownable.getOwnerUUID())) {
                return false;
            }
            if (entity instanceof Projectile projectile && projectile.getOwner() != null
                    && caster.equals(projectile.getOwner().getUUID())) {
                return false;
            }
            if (entity.getFirstPassenger() != null
                    && caster.equals(entity.getFirstPassenger().getUUID())) {
                return false;
            }
        }
        return true;
    }
}
