package com.goetyrevelation.item;

import com.Polarice3.Goety.api.items.ISoulRepair;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.event.ArmorEvents;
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
 * 毒蛛长鞭。
 * <p>
 * 命中时 25%（蜘蛛套装时 35%）概率使目标中毒，套装下毒效更强更久。
 */
public class VenomousSpiderWhipItem extends SwordItem implements ISoulRepair {

    public VenomousSpiderWhipItem() {
        // 原作 BaseWhipItem：钻石底 + 1.5 额外伤害，并额外提供 +1.0 实体交互距离。
        super(Tiers.DIAMOND, new Item.Properties()
                .rarity(RevelationRarities.spider())
                .attributes(SwordItem.createAttributes(Tiers.DIAMOND, 1.5F, -2.2F)
                        .withModifierAdded(Attributes.ENTITY_INTERACTION_RANGE,
                                new AttributeModifier(
                                        ResourceLocation.fromNamespaceAndPath(
                                                GoetyRevelation.DATA_NAMESPACE, "venomous_spider_whip_reach"),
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
            boolean fullSet = ArmorEvents.hasFullSet(player, ModArmorMaterials.SPIDER);
            float chance = fullSet ? 0.35F : 0.25F;
            if (target.getRandom().nextFloat() < chance) {
                target.addEffect(new MobEffectInstance(GoetyEffects.ACID_VENOM, fullSet ? 80 : 60, fullSet ? 4 : 3));
            }
        }
        return super.hurtEnemy(stack, target, attacker);
    }
}
