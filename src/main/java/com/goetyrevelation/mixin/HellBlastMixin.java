package com.goetyrevelation.mixin;

import com.Polarice3.Goety.common.entities.projectiles.HellBlast;
import com.goetyrevelation.entity.TheEndHellfire;
import com.goetyrevelation.util.ATAHelper;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 终末之环持有者的狱火弹在命中时留下终末狱火（原作 {@code HellBlastMixin} 的简化版）。
 * <p>
 * 在命中点及其四个水平相邻位置各生成一团 {@link TheEndHellfire}；
 * 原作的取消命中与自定义爆炸逻辑保留给 Goety 自身处理。
 */
@Mixin(HellBlast.class)
public class HellBlastMixin {

    @Unique
    private boolean revelation$spawnedEndHellfire;

    @Inject(method = "onHit", at = @At("HEAD"), remap = false)
    private void revelation$spawnEndHellfire(HitResult result, CallbackInfo ci) {
        if (this.revelation$spawnedEndHellfire) {
            return;
        }
        HellBlast self = (HellBlast) (Object) this;
        Level level = self.level();
        if (level.isClientSide) {
            return;
        }
        Entity owner = self.getOwner();
        if (!(owner instanceof Player player) || !ATAHelper.hasOdamane(player)) {
            return;
        }
        this.revelation$spawnedEndHellfire = true;
        Vec3 center = self.position();
        if (result instanceof BlockHitResult block) {
            center = Vec3.atCenterOf(block.getBlockPos().relative(block.getDirection()));
        } else if (result instanceof EntityHitResult entityHit) {
            center = entityHit.getEntity().position();
        }
        level.addFreshEntity(new TheEndHellfire(level, center, player));
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            level.addFreshEntity(new TheEndHellfire(level,
                    center.add(Vec3.atLowerCornerOf(direction.getNormal())), player));
        }
    }
}
