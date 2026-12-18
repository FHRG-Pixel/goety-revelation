package com.goetyrevelation.compat.tetra.effect;

import com.Polarice3.Goety.api.entities.IOwned;
import com.goetyrevelation.GoetyRevelation;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.items.modular.ModularItem;

/**
 * 流逝（goety_revelation.fading）：命中后持续削减目标的生命、攻击、护甲与移速，1200 tick 后复原。
 * <p>
 * 对应原作 1.20.1 {@code FadingEffect#onPlayerAttack} 与 {@code EntityExpandedContext} 的计时逻辑：
 * <ul>
 *   <li>首次命中挂 {@code -level/100} 的 MULTIPLY_TOTAL 修饰符；</li>
 *   <li>后续命中把剩余乘区再削 10%，下限 {@code -0.99999}；</li>
 *   <li>计时归零后移除全部修饰符。</li>
 * </ul>
 * 1.21.1 无 EntityExpandedContext，计时写入实体的 persistentData，由实体 tick 递减。
 */
public final class FadingEffect {

    public static final ItemEffect ITEM_EFFECT = ItemEffect.get("goety_revelation.fading");

    private static final String TICKS_KEY = "goety_revelation:tetra_fading_ticks";
    private static final int DURATION = 1200;
    /** 原作 ServerConfig.tetra_maxFadingEffectDecrease 默认值（该配置项未迁移为可配置）。 */
    private static final double MAX_DECREASE = 0.99999;

    private static final Map<Holder<Attribute>, ResourceLocation> ATTRIBUTES = Map.of(
            Attributes.MAX_HEALTH, id("tetra_fading_max_health"),
            Attributes.ATTACK_DAMAGE, id("tetra_fading_attack_damage"),
            Attributes.ATTACK_SPEED, id("tetra_fading_attack_speed"),
            Attributes.ARMOR, id("tetra_fading_armor"),
            Attributes.ARMOR_TOUGHNESS, id("tetra_fading_armor_toughness"),
            Attributes.MOVEMENT_SPEED, id("tetra_fading_movement_speed"));

    private FadingEffect() {
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, path);
    }

    @SubscribeEvent
    public static void onPlayerAttack(AttackEntityEvent event) {
        // AttackEntityEvent 两端都会派发；属性修饰符与 persistentData 只能在服务端改。
        if (event.getEntity().level().isClientSide()) {
            return;
        }
        Entity target = event.getTarget();
        if (!(target instanceof LivingEntity beHurt)) {
            return;
        }
        if (beHurt.isDeadOrDying()) {
            return;
        }
        Player attacker = event.getEntity();
        // AttackEntityEvent 在护盾判定前触发，完全格挡时不触发流逝。
        if (beHurt.isDamageSourceBlocked(attacker.damageSources().playerAttack(attacker))) {
            return;
        }
        if (beHurt instanceof IOwned owned && owned.getTrueOwner() != null
                && owned.getTrueOwner().getUUID().equals(attacker.getUUID())) {
            return;
        }
        if (beHurt instanceof OwnableEntity ownable && ownable.getOwnerUUID() != null
                && ownable.getOwnerUUID().equals(attacker.getUUID())) {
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

        beHurt.getPersistentData().putInt(TICKS_KEY, DURATION);
        for (Map.Entry<Holder<Attribute>, ResourceLocation> entry : ATTRIBUTES.entrySet()) {
            AttributeInstance instance = beHurt.getAttribute(entry.getKey());
            if (instance == null) {
                continue;
            }
            AttributeModifier modifier = instance.getModifier(entry.getValue());
            if (modifier != null) {
                if (modifier.amount() > -MAX_DECREASE) {
                    double remaining = 1.0 + modifier.amount();
                    double reduced = remaining - remaining * 0.1;
                    double amount = Math.max(-MAX_DECREASE, reduced - 1.0);
                    instance.removeModifier(modifier);
                    instance.addTransientModifier(new AttributeModifier(
                            entry.getValue(), amount, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
                }
                continue;
            }
            instance.addTransientModifier(new AttributeModifier(
                    entry.getValue(), (double) -level / 100.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity living) || living.level().isClientSide) {
            return;
        }
        CompoundTag data = living.getPersistentData();
        int ticks = data.getInt(TICKS_KEY);
        if (ticks <= 0) {
            return;
        }
        if (ticks > 1) {
            data.putInt(TICKS_KEY, ticks - 1);
            return;
        }
        data.remove(TICKS_KEY);
        removeModifiers(living);
    }

    public static void removeModifiers(LivingEntity entity) {
        for (Map.Entry<Holder<Attribute>, ResourceLocation> entry : ATTRIBUTES.entrySet()) {
            AttributeInstance instance = entity.getAttribute(entry.getKey());
            if (instance != null) {
                instance.removeModifier(entry.getValue());
            }
        }
    }
}
