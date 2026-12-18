package com.goetyrevelation.mixin;

import com.Polarice3.Goety.api.magic.ISpell;
import com.goetyrevelation.attribute.ModAttributes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 把启示录自定义属性接入 Goety 的法术计算：
 * <ul>
 *   <li>{@code spell_power} + 学派强度 + {@code spell_power_multiplier} → 法术强度；</li>
 *   <li>{@code spell_cooldown} → 法术冷却倍率；</li>
 *   <li>{@code cast_duration} → 吟唱时长倍率。</li>
 * </ul>
 * 目标方法内部直接读取 Goety 自身属性，无法通过事件扩展，故用 Mixin 在返回值上叠加。
 */
@Mixin(value = com.Polarice3.Goety.init.ModAttributes.class, remap = false)
public class GoetyModAttributesMixin {

    @Inject(method = "getPotency(Lnet/minecraft/world/entity/LivingEntity;Lcom/Polarice3/Goety/api/magic/ISpell;)I",
            at = @At("RETURN"), cancellable = true)
    private static void goetyrevelation$applySpellPower(LivingEntity entity, ISpell spell,
                                                        CallbackInfoReturnable<Integer> cir) {
        AttributeInstance multiplier = entity.getAttribute(ModAttributes.SPELL_POWER_MULTIPLIER);
        if (multiplier == null) {
            return;
        }
        double potency = cir.getReturnValueI();
        potency += entity.getAttributeValue(ModAttributes.SPELL_POWER);
        potency += ModAttributes.schoolPower(entity, spell.getSpellTypes());
        cir.setReturnValue((int) Math.round(potency * multiplier.getValue()));
    }

    @Inject(method = "getCooldownDiscount(Lnet/minecraft/world/entity/LivingEntity;)D",
            at = @At("RETURN"), cancellable = true)
    private static void goetyrevelation$applySpellCooldown(LivingEntity entity,
                                                           CallbackInfoReturnable<Double> cir) {
        AttributeInstance cooldown = entity.getAttribute(ModAttributes.SPELL_COOLDOWN);
        if (cooldown == null) {
            return;
        }
        double factor = Math.max(0.0D, 2.0D - cooldown.getValue());
        cir.setReturnValue(cir.getReturnValueD() * factor);
    }

    @Inject(method = "getCastingSpeed(Lnet/minecraft/world/entity/LivingEntity;)D",
            at = @At("RETURN"), cancellable = true)
    private static void goetyrevelation$applyCastDuration(LivingEntity entity,
                                                          CallbackInfoReturnable<Double> cir) {
        AttributeInstance castDuration = entity.getAttribute(ModAttributes.CAST_DURATION);
        if (castDuration == null) {
            return;
        }
        double factor = Math.max(0.1D, 2.0D - castDuration.getValue());
        cir.setReturnValue(cir.getReturnValueD() * factor);
    }
}
