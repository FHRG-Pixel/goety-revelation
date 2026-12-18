package com.goetyrevelation.mixin;

import com.goetyrevelation.event.ArmorEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.gameevent.GameEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 幽魂靴：校准幽匿感测体同样忽略穿戴者的震动。
 */
@Mixin(targets = "net.minecraft.world.level.block.entity.CalibratedSculkSensorBlockEntity$VibrationUser")
public class CalibratedSculkSensorVibrationUserMixin {

    @Inject(method = "canReceiveVibration", at = @At("HEAD"), cancellable = true)
    private void goetyrevelation$spectreBootsSilence(ServerLevel level, BlockPos pos, Holder<GameEvent> event,
                                                     GameEvent.Context context, CallbackInfoReturnable<Boolean> cir) {
        if (context.sourceEntity() instanceof LivingEntity living && ArmorEvents.hasSpectreBoots(living)) {
            cir.setReturnValue(false);
        }
    }
}
