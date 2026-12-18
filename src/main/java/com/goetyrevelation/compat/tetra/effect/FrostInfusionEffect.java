package com.goetyrevelation.compat.tetra.effect;

import com.goetyrevelation.mechanic.FrostbiteHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.items.modular.ModularItem;

/**
 * 沁冰（goety_revelation.frost_infusion）：攻击蓄力达到 85% 以上时，
 * 给目标附加 level 点霜蚀值。
 * <p>
 * 对应原作 1.20.1 {@code FrostInfusionEffect#onLivingHurt}，
 * 复用移植版的 {@link FrostbiteHelper} 累加霜蚀。
 */
public final class FrostInfusionEffect {

    public static final ItemEffect ITEM_EFFECT = ItemEffect.get("goety_revelation.frost_infusion");

    private FrostInfusionEffect() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingHurt(AttackEntityEvent event) {
        Player attacker = event.getEntity();
        if (attacker.level().isClientSide() || !(event.getTarget() instanceof LivingEntity target)) {
            return;
        }
        // AttackEntityEvent 在护盾判定前触发，必须自己检查目标是否完全格挡。
        if (target.isDamageSourceBlocked(attacker.damageSources().playerAttack(attacker))) {
            return;
        }
        if (attacker.getAttackStrengthScale(0.5F) < 0.85F) {
            return;
        }
        ItemStack stack = attacker.getMainHandItem();
        if (!(stack.getItem() instanceof ModularItem modularItem)) {
            return;
        }
        int level = modularItem.getEffectLevel(stack, ITEM_EFFECT);
        if (level > 0) {
            FrostbiteHelper.add(target, level, attacker);
        }
    }
}
