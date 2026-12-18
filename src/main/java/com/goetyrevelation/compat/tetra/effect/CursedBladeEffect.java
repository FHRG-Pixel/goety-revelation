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
 * 诅咒利刃（goety_revelation.cursed_blade）：命中时按 level% 概率给目标附加诅咒，
 * 时长 efficiency 秒，等级 0。
 * <p>
 * 对应原作 1.20.1 {@code CursedBladeEffect#onLivingHurt}。
 * 1.21.1 改用 {@link LivingDamageEvent.Pre}：此时护甲/盾牌/无敌帧判定已完成，被格挡不会触发。
 */
public final class CursedBladeEffect {

    public static final ItemEffect ITEM_EFFECT = ItemEffect.get("goety_revelation.cursed_blade");

    private CursedBladeEffect() {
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
        if (attacker.getRandom().nextFloat() * 100.0F <= (float) level) {
            int time = (int) (modularItem.getEffectEfficiency(stack, ITEM_EFFECT) * 20.0F);
            event.getEntity().addEffect(new MobEffectInstance(GoetyEffects.CURSED, time, 0));
        }
    }
}
