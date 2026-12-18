package com.goetyrevelation.mixin;

import com.Polarice3.Goety.common.entities.ally.Summoned;
import com.Polarice3.Goety.common.entities.ally.undead.zombie.ZombieServant;
import com.Polarice3.Goety.common.entities.neutral.ZPiglinServant;
import com.goetyrevelation.goal.MoveToApollyonGoal;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 僵尸猪灵仆从在阿波利昂召唤后主动靠近（原作 ZPiglinServantMixin）。
 */
@Mixin(ZPiglinServant.class)
public abstract class ZPiglinServantMixin extends ZombieServant {

    public ZPiglinServantMixin(EntityType<? extends Summoned> type, Level level) {
        super(type, level);
    }

    @Inject(method = "registerGoals", at = @At("HEAD"))
    private void revelation$addGoal(CallbackInfo ci) {
        this.goalSelector.addGoal(0, new MoveToApollyonGoal<ZPiglinServant>(
                (ZPiglinServant) (Object) this,
                this.getAttributeValue(Attributes.MOVEMENT_SPEED), 64.0F, 0.0F));
    }
}
