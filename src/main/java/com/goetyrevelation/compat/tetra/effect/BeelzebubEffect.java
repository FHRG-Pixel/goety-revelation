package com.goetyrevelation.compat.tetra.effect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.items.modular.ModularItem;

/**
 * 别西卜（goety_revelation.beelzebub）：命中后按 level% 概率回复 efficiency 点生命，
 * 玩家额外回复等量饱和度与饥饿值，并播放饮用药水音效。
 * <p>
 * 对应原作 1.20.1 {@code BeelzebubEffect#onLivingAttackEvent}。
 * 原作的吸血粒子由自定义网络包广播；1.21.1 改为服务端直接在目标处生成心形粒子。
 */
public final class BeelzebubEffect {

    public static final ItemEffect ITEM_EFFECT = ItemEffect.get("goety_revelation.beelzebub");

    private BeelzebubEffect() {
    }

    @SubscribeEvent
    public static void onLivingAttack(LivingDamageEvent.Post event) {
        // 追加伤害结算期间不再重复吸血（MysteriousBlade 的附加魔法伤害会再派发一次本事件）
        if (com.goetyrevelation.util.ExtraDamageGuard.isActive()) {
            return;
        }
        if (event.getNewDamage() <= 0.0F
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
        float level = modularItem.getEffectLevel(stack, ITEM_EFFECT);
        float efficiency = modularItem.getEffectEfficiency(stack, ITEM_EFFECT);
        LivingEntity target = event.getEntity();
        if (level <= 0.0F || level <= target.getRandom().nextFloat() * 100.0F) {
            return;
        }
        attacker.heal(efficiency);
        if (attacker instanceof Player player) {
            FoodData data = player.getFoodData();
            if (data.getSaturationLevel() < 20.0F) {
                data.setSaturation(data.getSaturationLevel() + efficiency);
            }
            if (data.getFoodLevel() < 20) {
                data.setFoodLevel(data.getFoodLevel() + (int) efficiency);
            }
        }
        target.playSound(SoundEvents.GENERIC_DRINK, 0.2F, 1.0F);
        if (target.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(net.minecraft.core.particles.ParticleTypes.HEART,
                    target.getX(), target.getY(0.5D), target.getZ(),
                    4, 0.3D, 0.3D, 0.3D, 0.02D);
        }
    }
}
