package com.goetyrevelation.mixin;

import com.goetyrevelation.structure.protection.ChurchGenerationProtection;
import com.goetyrevelation.structure.protection.FrostyardGenerationProtection;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 原作 {@code ChurchWorldGenRegionMixin}：世界生成期间拒绝覆盖教堂/霜原本体。
 */
@Mixin(WorldGenRegion.class)
public abstract class WorldGenRegionProtectionMixin {

    @Inject(method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z",
            at = @At("HEAD"), cancellable = true)
    private void revelation$protectPlacement(BlockPos pos, BlockState state, int flags, int recursion,
                                             CallbackInfoReturnable<Boolean> cir) {
        if (ChurchGenerationProtection.blocks((WorldGenRegion) (Object) this, pos)
                || FrostyardGenerationProtection.blocks((WorldGenRegion) (Object) this, pos)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "removeBlock(Lnet/minecraft/core/BlockPos;Z)Z", at = @At("HEAD"), cancellable = true)
    private void revelation$protectRemoval(BlockPos pos, boolean moving, CallbackInfoReturnable<Boolean> cir) {
        if (ChurchGenerationProtection.blocks((WorldGenRegion) (Object) this, pos)
                || FrostyardGenerationProtection.blocks((WorldGenRegion) (Object) this, pos)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "destroyBlock(Lnet/minecraft/core/BlockPos;ZLnet/minecraft/world/entity/Entity;I)Z",
            at = @At("HEAD"), cancellable = true)
    private void revelation$protectDestruction(BlockPos pos, boolean drops, Entity entity, int recursion,
                                               CallbackInfoReturnable<Boolean> cir) {
        if (ChurchGenerationProtection.blocks((WorldGenRegion) (Object) this, pos)
                || FrostyardGenerationProtection.blocks((WorldGenRegion) (Object) this, pos)) {
            cir.setReturnValue(false);
        }
    }
}
