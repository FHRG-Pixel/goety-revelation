package com.goetyrevelation.mixin;

import com.Polarice3.Goety.utils.SEHelper;
import com.goetyrevelation.attribute.ModAttributes;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * 让黑曜石之魂（以及其它来源）的夺魂 / 减耗属性真正生效（原作 SEHelperMixin /
 * GoetyClassNodeProcessor）。
 * <ul>
 *   <li>{@code soul_stealing}：击杀获得的灵魂 = 原值 × 属性值 + |属性值-1| × 100</li>
 *   <li>{@code soul_decrease_reduction}：消耗 = (2 - 属性值) × 原值，即属性 1.1 时消耗 ×0.9</li>
 * </ul>
 * 原作由 ASM 在 {@code decreaseSouls} / {@code decreaseSESouls} 方法头改写实参，
 * 此处用 {@link ModifyVariable} 等价实现：前者仅在非 SE 激活时生效，后者无条件生效。
 */
@Mixin(SEHelper.class)
public class SEHelperMixin {

    @WrapOperation(method = "rawHandleKill",
            at = @At(value = "INVOKE",
                    target = "Lcom/Polarice3/Goety/utils/SEHelper;increaseSouls(Lnet/minecraft/world/entity/player/Player;I)V"))
    private static void revelation$scaleSoulGain(Player player, int souls, Operation<Void> original) {
        AttributeInstance instance = player.getAttribute(ModAttributes.SOUL_STEALING);
        float scaled = souls;
        if (instance != null) {
            double value = instance.getValue();
            scaled = (float) (scaled * value);
            scaled = (float) (scaled + Math.abs(value - 1.0D) * 100.0D);
        }
        original.call(player, (int) scaled);
    }

    @ModifyVariable(method = "decreaseSouls", at = @At("HEAD"), argsOnly = true, index = 1)
    private static int revelation$reduceSoulCost(int souls, @Local(argsOnly = true) Player player) {
        if (SEHelper.getSEActive(player)) {
            return souls;
        }
        return revelation$applyDecrease(player, souls);
    }

    @ModifyVariable(method = "decreaseSESouls", at = @At("HEAD"), argsOnly = true, index = 1)
    private static int revelation$reduceSESoulCost(int souls, @Local(argsOnly = true) Player player) {
        return revelation$applyDecrease(player, souls);
    }

    private static int revelation$applyDecrease(Player player, int souls) {
        AttributeInstance instance = player.getAttribute(ModAttributes.SOUL_DECREASE_REDUCTION);
        if (instance == null) {
            return souls;
        }
        double value = instance.getValue();
        if (Math.abs(value - 1.0D) <= 0.0D) {
            return souls;
        }
        return Math.max(0, (int) ((2.0D - value) * souls));
    }
}
