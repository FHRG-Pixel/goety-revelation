package com.goetyrevelation.mixin;

import com.Polarice3.Goety.common.entities.projectiles.AbstractBeam;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 统一收窄法术光束宽度（原作 AbstractBeamMixin）。
 */
@Mixin(AbstractBeam.class)
public class AbstractBeamMixin {

    @Inject(method = "getBeamWidth", at = @At("RETURN"), cancellable = true, remap = false)
    private void revelation$setWidth(CallbackInfoReturnable<Float> cir) {
        cir.setReturnValue(0.25F);
    }
}
