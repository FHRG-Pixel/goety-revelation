package com.goetyrevelation.mixin;

import com.goetyrevelation.event.ArmorEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.WebBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 蜘蛛胸甲：穿戴者不受蛛网减速影响。
 */
@Mixin(WebBlock.class)
public class WebBlockMixin {

    @Inject(method = "entityInside", at = @At("HEAD"), cancellable = true)
    private void goetyrevelation$spiderChestplateFreeMovement(BlockState state, Level level, BlockPos pos,
                                                             Entity entity, CallbackInfo ci) {
        if (entity instanceof LivingEntity living && ArmorEvents.hasSpiderChestplate(living)) {
            ci.cancel();
        }
    }
}
