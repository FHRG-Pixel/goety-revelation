package com.goetyrevelation.mixin;

import com.Polarice3.Goety.api.magic.ISpell;
import com.goetyrevelation.util.ATAHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 终末之环的法术强化（原作 desc18 / desc19）：
 * <ul>
 *   <li>所有法术的灵魂消耗降为 1</li>
 *   <li>吟唱速度提升到原来的 5 倍（引导时长压缩为 1/5）</li>
 * </ul>
 * 注入 {@link ISpell} 的两个 default 方法，覆盖面为全部 Goety 法术。
 */
@Mixin(value = ISpell.class, remap = false)
public interface ISpellOdamaneMixin {

    @Inject(method = "soulCost", at = @At("RETURN"), cancellable = true)
    private void goetyrevelation$odamaneSoulCost(LivingEntity caster, ItemStack staff,
                                                 CallbackInfoReturnable<Integer> cir) {
        if (caster instanceof Player player && ATAHelper.hasOdamane(player)) {
            cir.setReturnValue(1);
        }
    }

    @Inject(method = "castDuration", at = @At("RETURN"), cancellable = true)
    private void goetyrevelation$odamaneCastDuration(LivingEntity caster, ItemStack staff,
                                                     CallbackInfoReturnable<Integer> cir) {
        if (caster instanceof Player player && ATAHelper.hasOdamane(player)) {
            int original = cir.getReturnValueI();
            if (original > 1) {
                cir.setReturnValue(Math.max(1, original / 5));
            }
        }
    }
}
