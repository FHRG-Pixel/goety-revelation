package com.goetyrevelation.mixin;

import com.Polarice3.Goety.common.entities.projectiles.HellBolt;
import com.goetyrevelation.entity.TheEndHellfire;
import com.goetyrevelation.util.ATAHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 终末之环持有者的狱火束命中时留下终末狱火（原作 {@code HellBoltMixin} 的简化版）。 */
@Mixin(HellBolt.class)
public class HellBoltMixin {

    @Unique
    private boolean revelation$spawnedEndHellfire;

    @Inject(method = "onHit", at = @At("HEAD"), remap = false)
    private void revelation$spawnEndHellfire(HitResult result, CallbackInfo ci) {
        if (this.revelation$spawnedEndHellfire) {
            return;
        }
        HellBolt self = (HellBolt) (Object) this;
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
        if (result instanceof EntityHitResult entityHit) {
            center = entityHit.getEntity().position();
        }
        level.addFreshEntity(new TheEndHellfire(level, center, player));
    }
}
