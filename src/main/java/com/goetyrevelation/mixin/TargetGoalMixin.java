package com.goetyrevelation.mixin;

import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.goetyrevelation.util.ATAHelper;

/**
 * 亡灵类敌对生物不再追击持有光环的玩家（原作 TargetGoalMixin，1.21 用实体标签判定亡灵）。
 */
@Mixin(TargetGoal.class)
public class TargetGoalMixin {

    @Shadow
    @Final
    protected Mob mob;

    @Inject(method = "canContinueToUse", at = @At("HEAD"), cancellable = true)
    private void revelation$canUseToPlayer(CallbackInfoReturnable<Boolean> cir) {
        if (this.mob.getType().is(EntityTypeTags.UNDEAD)
                && this.mob.getTarget() != null
                && ATAHelper.hasHalo(this.mob.getTarget())) {
            cir.setReturnValue(false);
        }
    }
}
