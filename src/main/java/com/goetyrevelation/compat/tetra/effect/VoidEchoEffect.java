package com.goetyrevelation.compat.tetra.effect;

import com.Polarice3.Goety.common.effects.GoetyEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.items.modular.ModularItem;

/**
 * 虚空回响（goety_revelation.void_echo）：命中时按 efficiency% 概率给目标附加虚空之触，
 * 时长 100 tick，等级为效果等级。
 * <p>
 * 对应原作 1.20.1 {@code VoidEchoEffect#onLivingHurt}（LOWEST 优先级）。
 * <p>
 * 必须使用 {@link LivingDamageEvent.Pre} 且在 LOWEST 优先级：Goety 自己会在该事件
 * （默认优先级）里消耗并移除目标身上的 VOID_TOUCHED。若在更早的
 * {@code LivingIncomingDamageEvent} 里施加，同一次命中会立刻被移除，表现为"从未附加"。
 */
public final class VoidEchoEffect {

    public static final ItemEffect ITEM_EFFECT = ItemEffect.get("goety_revelation.void_echo");

    private VoidEchoEffect() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingHurt(LivingDamageEvent.Pre event) {
        if (com.goetyrevelation.util.ExtraDamageGuard.isActive()) {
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
        float efficiency = modularItem.getEffectEfficiency(stack, ITEM_EFFECT);
        if (level >= 1 && attacker.getRandom().nextFloat() < efficiency / 100.0F) {
            event.getEntity().addEffect(new MobEffectInstance(GoetyEffects.VOID_TOUCHED, 100, level - 1));
        }
    }
}
