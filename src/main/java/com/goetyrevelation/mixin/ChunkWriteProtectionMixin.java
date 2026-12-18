package com.goetyrevelation.mixin;

import com.goetyrevelation.structure.protection.ChurchGenerationProtection;
import com.goetyrevelation.structure.protection.FrostyardGenerationProtection;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.ProtoChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 原作 {@code ChurchChunkWriteMixin}：拦截区块级直接写入（不经 WorldGenRegion 的路径）。
 */
@Mixin({ProtoChunk.class, LevelChunk.class})
public abstract class ChunkWriteProtectionMixin {

    @Inject(method = "setBlockState(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Z)Lnet/minecraft/world/level/block/state/BlockState;",
            at = @At("HEAD"), cancellable = true)
    private void revelation$protectChunkWrite(BlockPos pos, BlockState state, boolean moving,
                                              CallbackInfoReturnable<BlockState> cir) {
        if (ChurchGenerationProtection.blocks((ChunkAccess) (Object) this, pos)
                || FrostyardGenerationProtection.blocks((ChunkAccess) (Object) this, pos)) {
            cir.setReturnValue(null);
        }
    }
}
