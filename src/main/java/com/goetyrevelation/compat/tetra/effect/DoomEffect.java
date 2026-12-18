package com.goetyrevelation.compat.tetra.effect;

import com.goetyrevelation.util.ExtraDamageGuard;
import com.goetyrevelation.util.RevelationDamageSources;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.items.modular.ModularItem;

/**
 * 末日（goety_revelation.doom）：命中结算后，若目标存活且剩余生命不高于最大生命的
 * level%，则造成 2 倍当前生命的处决伤害。
 * <p>
 * 对应原作 1.20.1 {@code DoomEffect#doPostHurt}（由 LivingEntity 的受伤流程调用）。
 * 原作使用自定义伤害类型 {@code FE_POWER}；1.21.1 使用同一类型
 * {@code goety_revelation:fe_power}，它已在数据标签中穿透护甲、抗性、盾牌与无敌帧，
 * 因此处决伤害不会被减伤吞掉，并且会正常触发 {@code die()}。
 */
public final class DoomEffect {

    public static final ItemEffect ITEM_EFFECT = ItemEffect.get("goety_revelation.doom");

    /** 处决伤害会再次触发受伤事件，用重入标记避免无限递归。 */
    private static boolean executing;

    private DoomEffect() {
    }

    @SubscribeEvent
    public static void onPostHurt(LivingDamageEvent.Post event) {
        if (executing || ExtraDamageGuard.isActive()) {
            return;
        }
        if (event.getNewDamage() <= 0.0F
                || event.getEntity().isDamageSourceBlocked(event.getSource())) {
            return;
        }
        if (!(event.getSource().getEntity() instanceof LivingEntity attacker)) {
            return;
        }
        LivingEntity target = event.getEntity();
        ItemStack stack = attacker.getMainHandItem();
        if (!(stack.getItem() instanceof ModularItem modularItem)) {
            return;
        }
        int level = modularItem.getEffectLevel(stack, ITEM_EFFECT);
        if (level <= 0 || !target.isAlive()) {
            return;
        }
        if (target.getHealth() > target.getMaxHealth() * ((float) level / 100.0F)) {
            return;
        }
        try {
            executing = true;
            ExtraDamageGuard.push();
            target.hurt(RevelationDamageSources.fePower(target.level(), attacker, attacker),
                    target.getHealth() * 2.0F);
        } finally {
            ExtraDamageGuard.pop();
            executing = false;
        }
    }
}
