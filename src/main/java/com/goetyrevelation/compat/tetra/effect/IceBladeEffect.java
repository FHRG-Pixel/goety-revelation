package com.goetyrevelation.compat.tetra.effect;

import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.goetyrevelation.util.ExtraDamageGuard;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.items.modular.ModularItem;

/**
 * 寒芒（goety_revelation.ice_blade）：命中时按 level% 概率附加冰冻，
 * 另有 level×0.05% 概率附加震撼；时长均为 efficiency 秒。
 * <p>
 * 对应原作 1.20.1 {@code IceBladeEffect#onLivingHurt}。
 * 1.21.1 改用 {@link LivingDamageEvent.Pre}：护甲/盾牌/无敌帧判定之后才触发。
 */
public final class IceBladeEffect {

    public static final ItemEffect ITEM_EFFECT = ItemEffect.get("goety_revelation.ice_blade");

    private IceBladeEffect() {
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingDamageEvent.Pre event) {
        if (ExtraDamageGuard.isActive()) {
            return;
        }
        if (event.getEntity().isDamageSourceBlocked(event.getSource())
                || event.getNewDamage() <= 0.0F) {
            return;
        }
        if (!(event.getSource().getEntity() instanceof LivingEntity attacker)) {
            return;
        }
        ItemStack stack = attacker.getMainHandItem();
        if (!(stack.getItem() instanceof ModularItem modularItem)) {
            return;
        }
        int level = modularItem.getEffectLevel(stack, ITEM_EFFECT);
        if (level <= 0) {
            return;
        }
        int time;
        if (attacker.getRandom().nextFloat() * 100.0F <= (float) level) {
            time = (int) (modularItem.getEffectEfficiency(stack, ITEM_EFFECT) * 20.0F);
            event.getEntity().addEffect(new MobEffectInstance(GoetyEffects.FREEZING, time, 0));
        }
        if (attacker.getRandom().nextFloat() * 100.0F <= (float) level * 0.05F) {
            time = (int) (modularItem.getEffectEfficiency(stack, ITEM_EFFECT) * 20.0F);
            event.getEntity().addEffect(new MobEffectInstance(GoetyEffects.STUNNED, time, 0));
        }
    }
}
