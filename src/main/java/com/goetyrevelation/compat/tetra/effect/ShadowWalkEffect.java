package com.goetyrevelation.compat.tetra.effect;

import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.goetyrevelation.util.ExtraDamageGuard;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.items.modular.ModularItem;

/**
 * 融身入影（goety_revelation.shadow_walk）：命中时按 level% 概率给自己附加
 * 融身入影，时长 efficiency×3 秒，等级 1。
 * <p>
 * 对应原作 1.20.1 {@code ShadowWalkEffect#onHurtEntity}（LOWEST 优先级）。
 * 1.21.1 改用 {@link LivingDamageEvent.Post}：只有真正造成伤害后才触发，被格挡不生效。
 */
public final class ShadowWalkEffect {

    public static final ItemEffect ITEM_EFFECT = ItemEffect.get("goety_revelation.shadow_walk");

    private ShadowWalkEffect() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onHurtEntity(LivingDamageEvent.Post event) {
        if (ExtraDamageGuard.isActive()
                || event.getNewDamage() <= 0.0F
                || event.getEntity().isDamageSourceBlocked(event.getSource())) {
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
            int time = (int) (modularItem.getEffectEfficiency(stack, ITEM_EFFECT) * 20.0F * 3.0F);
            attacker.addEffect(new MobEffectInstance(GoetyEffects.SHADOW_WALK, time, 1));
        }
    }
}
