package com.goetyrevelation.compat.tetra.effect;

import com.goetyrevelation.util.ExtraDamageGuard;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.items.modular.ModularItem;

/**
 * 暗夜主宰（goety_revelation.ruler_of_nocturnal）：夜晚伤害 ×1.6666，白天伤害 ×0.6667。
 * <p>
 * 对应原作 1.20.1 {@code RulerOfNocturnalEffect#onHurtEntity}。原作以
 * {@code Level#getSkyDarken() > 0} 判断夜晚；服务端该值不可靠，改用
 * {@code getDayTime() % 24000 >= 12000} 的等价昼夜判定。
 * <p>
 * 1.21.1 改用 {@link LivingDamageEvent.Pre}：倍率在护甲/抗性结算之后应用，被格挡不会触发。
 */
public final class RulerOfNocturnalEffect {

    public static final ItemEffect ITEM_EFFECT = ItemEffect.get("goety_revelation.ruler_of_nocturnal");

    private RulerOfNocturnalEffect() {
    }

    @SubscribeEvent
    public static void onHurtEntity(LivingDamageEvent.Pre event) {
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
        if (modularItem.getEffectLevel(stack, ITEM_EFFECT) <= 0) {
            return;
        }
        boolean night = attacker.level().getDayTime() % 24000L >= 12000L;
        event.setNewDamage(event.getNewDamage() * (night ? 1.6666F : 0.6667F));
    }
}
