package com.goetyrevelation.mixin;

import com.Polarice3.Goety.common.blocks.entities.DarkAltarBlockEntity;
import com.goetyrevelation.api.event.DarkAltarEvent;
import com.goetyrevelation.api.event.GoetyEventHooks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * 对应原作 RevelationFix 的 {@code DarkAltarBlockEntityMixin}：
 * 按 {@code tick()} 中 stopRitual 的调用顺序，为每个停止原因补发
 * {@link DarkAltarEvent.StopRitualEvent}（before 可取消 / after 通知）。
 */
@Mixin(value = DarkAltarBlockEntity.class, remap = false)
public abstract class DarkAltarBlockEntityMixin {

    @Shadow
    public int currentTime;

    private void goetyrevelation$run(DarkAltarBlockEntity instance, boolean finished,
            DarkAltarEvent.StopRitualEvent.Reason reason, Operation<Void> original) {
        boolean canceled = GoetyEventHooks.postStopRitualEvent(instance.getLevel(), instance.getBlockPos(),
                instance.getBlockState(), instance, true, finished, reason);
        if (!canceled) {
            original.call(instance, finished);
        }
        GoetyEventHooks.postStopRitualEvent(instance.getLevel(), instance.getBlockPos(),
                instance.getBlockState(), instance, false, finished, reason);
    }

    /** 原作在 currentTime <= 0 时直接跳过 stopRitual，避免空转时刷事件。 */
    private void goetyrevelation$runGuarded(DarkAltarBlockEntity instance, boolean finished,
            DarkAltarEvent.StopRitualEvent.Reason reason, Operation<Void> original) {
        if (instance.currentTime > 0) {
            this.goetyrevelation$run(instance, finished, reason, original);
        }
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", remap = false,
            target = "Lcom/Polarice3/Goety/common/blocks/entities/DarkAltarBlockEntity;stopRitual(Z)V", ordinal = 0), remap = false)
    private void goetyrevelation$invalidRecipe(DarkAltarBlockEntity instance, boolean finished, Operation<Void> original) {
        this.goetyrevelation$run(instance, finished, DarkAltarEvent.StopRitualEvent.Reason.INVALID_RITUAL_RECIPE, original);
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", remap = false,
            target = "Lcom/Polarice3/Goety/common/blocks/entities/DarkAltarBlockEntity;stopRitual(Z)V", ordinal = 1), remap = false)
    private void goetyrevelation$noSoulsWithMsg(DarkAltarBlockEntity instance, boolean finished, Operation<Void> original) {
        this.goetyrevelation$run(instance, finished, DarkAltarEvent.StopRitualEvent.Reason.NOT_ENOUGH_SOULS_WITH_MSG, original);
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", remap = false,
            target = "Lcom/Polarice3/Goety/common/blocks/entities/DarkAltarBlockEntity;stopRitual(Z)V", ordinal = 2), remap = false)
    private void goetyrevelation$noXp(DarkAltarBlockEntity instance, boolean finished, Operation<Void> original) {
        this.goetyrevelation$run(instance, finished, DarkAltarEvent.StopRitualEvent.Reason.ENCHANTMENT_RITUAL_NOT_ENOUGH_EXP, original);
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", remap = false,
            target = "Lcom/Polarice3/Goety/common/blocks/entities/DarkAltarBlockEntity;stopRitual(Z)V", ordinal = 3), remap = false)
    private void goetyrevelation$cannotConsume(DarkAltarBlockEntity instance, boolean finished, Operation<Void> original) {
        this.goetyrevelation$run(instance, finished, DarkAltarEvent.StopRitualEvent.Reason.CANNOT_CONSUME_INGREDIENTS, original);
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", remap = false,
            target = "Lcom/Polarice3/Goety/common/blocks/entities/DarkAltarBlockEntity;stopRitual(Z)V", ordinal = 4), remap = false)
    private void goetyrevelation$finishedEnchantment(DarkAltarBlockEntity instance, boolean finished, Operation<Void> original) {
        this.goetyrevelation$run(instance, finished, DarkAltarEvent.StopRitualEvent.Reason.FINISHED_ENCHANTMENT, original);
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", remap = false,
            target = "Lcom/Polarice3/Goety/common/blocks/entities/DarkAltarBlockEntity;stopRitual(Z)V", ordinal = 5), remap = false)
    private void goetyrevelation$finishedNormal(DarkAltarBlockEntity instance, boolean finished, Operation<Void> original) {
        this.goetyrevelation$run(instance, finished, DarkAltarEvent.StopRitualEvent.Reason.FINISHED_NORMAL, original);
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", remap = false,
            target = "Lcom/Polarice3/Goety/common/blocks/entities/DarkAltarBlockEntity;stopRitual(Z)V", ordinal = 6), remap = false)
    private void goetyrevelation$finishedConversion(DarkAltarBlockEntity instance, boolean finished, Operation<Void> original) {
        this.goetyrevelation$run(instance, finished, DarkAltarEvent.StopRitualEvent.Reason.FINISHED_CONVERSION, original);
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", remap = false,
            target = "Lcom/Polarice3/Goety/common/blocks/entities/DarkAltarBlockEntity;stopRitual(Z)V", ordinal = 7), remap = false)
    private void goetyrevelation$conversionOutOfRangeFinish(DarkAltarBlockEntity instance, boolean finished, Operation<Void> original) {
        this.goetyrevelation$run(instance, finished, DarkAltarEvent.StopRitualEvent.Reason.CONVERSION_NOT_IN_RANGE_WHEN_WILL_FINISHED, original);
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", remap = false,
            target = "Lcom/Polarice3/Goety/common/blocks/entities/DarkAltarBlockEntity;stopRitual(Z)V", ordinal = 8), remap = false)
    private void goetyrevelation$invalidStructure(DarkAltarBlockEntity instance, boolean finished, Operation<Void> original) {
        this.goetyrevelation$run(instance, finished, DarkAltarEvent.StopRitualEvent.Reason.INVALID_STRUCTURE, original);
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", remap = false,
            target = "Lcom/Polarice3/Goety/common/blocks/entities/DarkAltarBlockEntity;stopRitual(Z)V", ordinal = 9), remap = false)
    private void goetyrevelation$conversionOutOfRange(DarkAltarBlockEntity instance, boolean finished, Operation<Void> original) {
        this.goetyrevelation$run(instance, finished, DarkAltarEvent.StopRitualEvent.Reason.CONVERSION_NOT_IN_RANGE, original);
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", remap = false,
            target = "Lcom/Polarice3/Goety/common/blocks/entities/DarkAltarBlockEntity;stopRitual(Z)V", ordinal = 10), remap = false)
    private void goetyrevelation$noSoulsWithoutMsg(DarkAltarBlockEntity instance, boolean finished, Operation<Void> original) {
        this.goetyrevelation$runGuarded(instance, finished, DarkAltarEvent.StopRitualEvent.Reason.NOT_ENOUGH_SOULS_WITHOUT_MSG, original);
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", remap = false,
            target = "Lcom/Polarice3/Goety/common/blocks/entities/DarkAltarBlockEntity;stopRitual(Z)V", ordinal = 11), remap = false)
    private void goetyrevelation$noSoulsWithoutMsgNoCage(DarkAltarBlockEntity instance, boolean finished, Operation<Void> original) {
        this.goetyrevelation$runGuarded(instance, finished, DarkAltarEvent.StopRitualEvent.Reason.NOT_ENOUGH_SOULS_WITHOUT_MSG, original);
    }
}
