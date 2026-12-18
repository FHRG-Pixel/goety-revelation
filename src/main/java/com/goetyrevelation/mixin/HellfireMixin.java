package com.goetyrevelation.mixin;

import com.Polarice3.Goety.common.entities.projectiles.Hellfire;
import com.goetyrevelation.config.ApollyonConfig;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 狱火按目标最大生命百分比结算（原作 HellfireMixin）。 */
@Mixin(Hellfire.class)
public class HellfireMixin {

    @Unique
    private LivingEntity revelation$target;

    @Inject(method = "dealDamageTo", at = @At("HEAD"), remap = false)
    private void revelation$captureTarget(LivingEntity target, CallbackInfo ci) {
        this.revelation$target = target;
    }

    @ModifyVariable(method = "dealDamageTo", at = @At("STORE"), remap = false)
    private float revelation$damageAmount(float value) {
        return (float) (this.revelation$target.getMaxHealth() * ApollyonConfig.HELLFIRE_DAMAGE_AMOUNT.get());
    }
}
