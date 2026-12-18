package com.goetyrevelation.compat.tetra.effect;

import com.goetyrevelation.util.ExtraDamageGuard;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.items.modular.ModularItem;

/**
 * 弑神（goety_revelation.deicide）：对玩家或 Boss 目标的近战伤害按 level 放大。
 * <p>
 * 对应原作 1.20.1 {@code DeicideEffect#livingHurtEvent}：
 * {@code amount *= 1 + level / 10}。
 * <p>
 * 1.21.1 改用 {@link LivingDamageEvent.Pre}：倍率在护甲/抗性结算之后应用，不会在护甲前被放大。
 */
public final class DeicideEffect {

    public static final ItemEffect ITEM_EFFECT = ItemEffect.get("goety_revelation.deicide");

    private DeicideEffect() {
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
        LivingEntity beHurt = event.getEntity();
        if (!(beHurt instanceof Player) && !beHurt.getType().is(Tags.EntityTypes.BOSSES)) {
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
        event.setNewDamage(event.getNewDamage() * (1.0F + (float) level / 10.0F));
    }
}
