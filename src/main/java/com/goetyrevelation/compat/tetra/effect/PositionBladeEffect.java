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
 * 蛛毒侵蚀（goety_revelation.position_blade）：命中时按 level% 概率附加酸液剧毒，
 * 等级为 efficiency-1（最低 0），时长为 efficiency×3 秒。
 * <p>
 * 对应原作 1.20.1 {@code PositionBladeEffect#onLivingHurt}。
 * 1.21.1 改用 {@link LivingDamageEvent.Pre}：护甲/盾牌/无敌帧判定之后才触发。
 */
public final class PositionBladeEffect {

    public static final ItemEffect ITEM_EFFECT = ItemEffect.get("goety_revelation.position_blade");

    private PositionBladeEffect() {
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
            float efficiency = modularItem.getEffectEfficiency(stack, ITEM_EFFECT);
            int time = (int) (efficiency * 20.0F * 3.0F);
            int effectLevel = (int) efficiency;
            event.getEntity().addEffect(new MobEffectInstance(
                    GoetyEffects.ACID_VENOM, time, Math.max(0, effectLevel - 1)));
        }
    }
}
