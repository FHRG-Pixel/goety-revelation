package com.goetyrevelation.compat.tetra.effect;

import com.Polarice3.Goety.api.entities.IOwned;
import com.goetyrevelation.util.ExtraDamageGuard;
import com.goetyrevelation.util.RevelationDamageSources;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.items.modular.ModularItem;

/**
 * 神秘之刃（goety_revelation.mysterious_blade）：命中时按 level% 追加一段有源魔法伤害，
 * 并有 level% 概率治疗周围 8 格内属于攻击者的生物 2 点。
 * <p>
 * 对应原作 1.20.1 {@code MysteriousBladeEffect#onLivingAttackEvent}。
 * <p>
 * 1.21.1 修复：不再直接调用 {@code actuallyHurt} 裸伤害分支（会绕过图腾保护与 {@code die()}），
 * 改为在主伤害结算完成后（{@link LivingDamageEvent.Post}）通过 {@code hurt} 追加一段
 * {@code goety_revelation:spell_bonus} 伤害，并用 {@link ExtraDamageGuard} 阻止这段追加伤害
 * 再次触发吸血/虚空回响等同武器效果。
 */
public final class MysteriousBladeEffect {

    public static final ItemEffect ITEM_EFFECT = ItemEffect.get("goety_revelation.mysterious_blade");

    private MysteriousBladeEffect() {
    }

    @SubscribeEvent
    public static void onLivingDamaged(LivingDamageEvent.Post event) {
        if (ExtraDamageGuard.isActive()) {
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
        float level = modularItem.getEffectLevel(stack, ITEM_EFFECT);
        if (level <= 0.0F) {
            return;
        }
        // 与 1.20 的 LivingHurtEvent#getAmount 语义一致：取护甲/抗性结算后的实际伤害，
        // 而不是 raw 原始伤害，否则目标越肉追加伤害越高。
        float magicBonusDamage = event.getNewDamage() * level / 100.0F;

        if ((double) level > attacker.getRandom().nextDouble() * 100.0) {
            for (LivingEntity living : attacker.level().getEntitiesOfClass(LivingEntity.class,
                    attacker.getBoundingBox().inflate(8.0),
                    e -> e instanceof IOwned owned && owned.getTrueOwner() == attacker)) {
                living.heal(2.0F);
            }
        }

        if (magicBonusDamage <= 0.0F) {
            return;
        }
        ExtraDamageGuard.push();
        try {
            // 主伤害已结算完毕；清零无敌帧让追加伤害立即生效，hurt 内部会重新记账
            target.invulnerableTime = 0;
            target.hurt(RevelationDamageSources.spellBonus(target.level(), attacker, attacker),
                    magicBonusDamage);
        } finally {
            ExtraDamageGuard.pop();
        }
    }
}
