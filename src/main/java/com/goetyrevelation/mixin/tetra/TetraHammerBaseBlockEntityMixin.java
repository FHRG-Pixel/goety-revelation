package com.goetyrevelation.mixin.tetra;

import com.goetyrevelation.compat.tetra.DarkIngotHammerContext;
import com.goetyrevelation.compat.tetra.HammerBaseEntityAccess;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import se.mickelus.tetra.blocks.forged.hammer.HammerBaseBlockEntity;

/**
 * 给 Tetra 锻造锤方块实体增加「黑暗锭强化次数」状态（原作 HammerBaseBlockEntityMixin）。
 * <p>
 * 强化次数随方块实体保存/读取；强化完成后锻造锤不再卡壳（{@code getJamChance} 返回 -1）。
 * 仅在安装 Tetra 时由 {@code GoetyRevelationMixinPlugin} 应用。
 */
@Mixin(HammerBaseBlockEntity.class)
public abstract class TetraHammerBaseBlockEntityMixin implements HammerBaseEntityAccess {

    @Unique
    private int goetyRevelation$improved;

    @Override
    public boolean goetyRevelation$isDarkIngot() {
        return goetyRevelation$improved >= DarkIngotHammerContext.DARK_INGOT_THRESHOLD;
    }

    @Override
    public int goetyRevelation$getImproved() {
        return goetyRevelation$improved;
    }

    @Override
    public void goetyRevelation$setImproved(int improved) {
        goetyRevelation$improved = improved;
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"), remap = false)
    private void goetyRevelation$saveImproved(CompoundTag tag, HolderLookup.Provider registries, CallbackInfo ci) {
        tag.putInt("goetyRevelationDarkIngotImproved", goetyRevelation$improved);
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"), remap = false)
    private void goetyRevelation$loadImproved(CompoundTag tag, HolderLookup.Provider registries, CallbackInfo ci) {
        goetyRevelation$improved = tag.getInt("goetyRevelationDarkIngotImproved");
    }

    @Inject(method = "getJamChance", at = @At("HEAD"), cancellable = true, remap = false)
    private void goetyRevelation$neverJam(CallbackInfoReturnable<Float> cir) {
        if (goetyRevelation$isDarkIngot()) {
            cir.setReturnValue(-1.0F);
        }
    }
}
