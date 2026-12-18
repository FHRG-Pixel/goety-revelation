package com.goetyrevelation.mixin;

import com.Polarice3.Goety.common.entities.projectiles.HellCloud;
import com.goetyrevelation.config.ApollyonConfig;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 狱云按目标最大生命百分比结算（原作 HellCloudMixin）。 */
@Mixin(HellCloud.class)
public class HellCloudMixin {

    @Unique
    private LivingEntity revelation$target;

    @Inject(method = "hurtEntities", at = @At("HEAD"), remap = false)
    private void revelation$captureTarget(LivingEntity target, CallbackInfo ci) {
        if (target != null) {
            this.revelation$target = target;
        }
    }

    @ModifyVariable(method = "hurtEntities", at = @At("STORE"), index = 2, remap = false)
    private float revelation$baseAmount(float value) {
        return (float) (this.revelation$target.getMaxHealth() * ApollyonConfig.HELLCLOUD_DAMAGE_AMOUNT.get() + 2.5D);
    }
}
