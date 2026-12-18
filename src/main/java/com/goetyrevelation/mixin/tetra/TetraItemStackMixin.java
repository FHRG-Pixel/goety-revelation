package com.goetyrevelation.mixin.tetra;

import com.goetyrevelation.compat.tetra.effect.FadingEffect;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import se.mickelus.tetra.items.modular.impl.ModularBladedItem;

/**
 * 流逝效果期间武器不掉耐久（原作 1.20.1 {@code ModularSwordItemMixin#canBeDepleted}）。
 * <p>
 * 1.21.1 已移除 {@code Item.canBeDepleted()}，耐久判定统一走 {@code ItemStack#isDamageableItem()}。
 * 这里对带 fading 的 ModularBladedItem 返回 false，等价于原作的“不可损耗”。
 */
@Mixin(ItemStack.class)
public abstract class TetraItemStackMixin {

    @Inject(method = "isDamageableItem", at = @At("HEAD"), cancellable = true)
    private void goetyRevelation$fadingMakesUnbreakable(CallbackInfoReturnable<Boolean> cir) {
        ItemStack stack = (ItemStack) (Object) this;
        if (stack.getItem() instanceof ModularBladedItem blade
                && blade.getEffectLevel(stack, FadingEffect.ITEM_EFFECT) > 0) {
            cir.setReturnValue(false);
        }
    }
}
