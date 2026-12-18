package com.goetyrevelation.entity;

import com.Polarice3.Goety.common.entities.projectiles.Hellfire;
import com.Polarice3.Goety.utils.MobUtil;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * 终末狱火（原作 {@code TheEndHellfire}）：终末之环持有者打出的狱火。
 * <p>
 * 与普通狱火的区别：命中时额外压缩目标 2 tick 的无敌时间，
 * 让连续多段狱火都能完整判定（原作在 {@code dealDamageTo} 前后各减 1）。
 */
public class TheEndHellfire extends Hellfire {

    public TheEndHellfire(EntityType<? extends Hellfire> type, Level level) {
        super(type, level);
    }

    public TheEndHellfire(Level level, Vec3 pos, @Nullable LivingEntity owner) {
        this(ModEntityTypes.THE_END_HELLFIRE.get(), level);
        this.setOwner(owner);
        this.setPos(pos.x, pos.y, pos.z);
    }

    public TheEndHellfire(Level level, BlockPos pos, @Nullable LivingEntity owner) {
        this(level, Vec3.atCenterOf(pos), owner);
    }

    @Override
    public void dealDamageTo(LivingEntity target) {
        Entity owner = this.getOwner();
        if (target == owner) {
            return;
        }
        // 基类 Hellfire 会排除友军与关闭 PvP 的玩家；覆写时不能丢失该保护。
        if (owner != null && MobUtil.areAllies(owner, target)) {
            return;
        }
        if (owner instanceof Player player && target instanceof Player other
                && !player.canHarmPlayer(other)) {
            return;
        }
        if (target.invulnerableTime > 0) {
            target.invulnerableTime--;
        }
        super.dealDamageTo(target);
        if (target.invulnerableTime > 0) {
            target.invulnerableTime--;
        }
    }
}
