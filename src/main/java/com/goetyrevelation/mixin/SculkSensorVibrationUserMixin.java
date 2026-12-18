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
 * 幽魂靴：穿戴者的震动不被幽匿感测体接收。
 */
@Mixin(targets = "net.minecraft.world.level.block.entity.SculkSensorBlockEntity$VibrationUser")
public class SculkSensorVibrationUserMixin {

    @Inject(method = "canReceiveVibration", at = @At("HEAD"), cancellable = true)
    private void goetyrevelation$spectreBootsSilence(ServerLevel level, BlockPos pos, Holder<GameEvent> event,
                                                     GameEvent.Context context, CallbackInfoReturnable<Boolean> cir) {
        if (context.sourceEntity() instanceof LivingEntity living && ArmorEvents.hasSpectreBoots(living)) {
            cir.setReturnValue(false);
        }
    }
}
