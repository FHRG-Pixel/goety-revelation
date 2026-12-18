package com.goetyrevelation.item;

import com.Polarice3.Goety.api.items.ISoulRepair;
import com.Polarice3.Goety.utils.SEHelper;
import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.event.ArmorEvents;
import com.goetyrevelation.effect.ModEffects;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import org.jetbrains.annotations.NotNull;

/**
 * 幽魂长鞭。
 * <p>
 * 命中获得 1 点灵魂；25%（幽魂套装时必定）追加 5 点无视无敌帧的魔法伤害，冷却 10 tick。
 */
public class SpectreWhipItem extends SwordItem implements ISoulRepair {

    public SpectreWhipItem() {
        // 原作 BaseWhipItem：钻石底 + 2.0 额外伤害，并额外提供 +1.0 实体交互距离。
        super(Tiers.DIAMOND, new Item.Properties()
                .rarity(RevelationRarities.spectre())
                .attributes(SwordItem.createAttributes(Tiers.DIAMOND, 2.0F, -2.2F)
                        .withModifierAdded(Attributes.ENTITY_INTERACTION_RANGE,
                                new AttributeModifier(
                                        ResourceLocation.fromNamespaceAndPath(
                                                GoetyRevelation.DATA_NAMESPACE, "spectre_whip_reach"),
                                        1.0D, AttributeModifier.Operation.ADD_VALUE),
                                EquipmentSlotGroup.MAINHAND)));
    }

    /** 与 1.20.1 的 {@code Item#getName} 一致：名称颜色由稀有度的 Style 修饰器决定。 */
    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable(this.getDescriptionId(stack))
                .withStyle(stack.getRarity().getStyleModifier());
    }

    @Override
    public boolean hurtEnemy(@NotNull ItemStack stack, @NotNull LivingEntity target, @NotNull LivingEntity attacker) {
        if (attacker instanceof Player player) {
            SEHelper.increaseSouls(player, 1);
            boolean fullSet = ArmorEvents.hasFullSet(player, ModArmorMaterials.SPECTRE);
            if ((target.getRandom().nextFloat() < 0.25F || fullSet)
                    && !player.getCooldowns().isOnCooldown(this)) {
                int invulnerable = target.invulnerableTime;
                target.invulnerableTime = 0;
                if (target.hurt(player.damageSources().indirectMagic(target, player), 5.0F)) {
                    player.level().levelEvent(232424314, target.blockPosition(), 7);
                }
                target.invulnerableTime = invulnerable;
                player.getCooldowns().addCooldown(this, 10);
            }
            if (target.getRandom().nextFloat() < 0.25F) {
                target.addEffect(new MobEffectInstance(ModEffects.COUNTERSPELL, 60, 3));
            }
        }
        return super.hurtEnemy(stack, target, attacker);
    }
}
