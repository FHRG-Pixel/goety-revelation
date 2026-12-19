package com.goetyrevelation.item;

import com.Polarice3.Goety.api.items.ISoulRepair;
import com.Polarice3.Goety.api.items.armor.ISoulDiscount;
import com.goetyrevelation.GoetyRevelation;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 暗法师护甲（蜘蛛 / 幽魂两套共用）。
 * <p>
 * 比基础套装更高的护甲值与耐久，并提供额外的灵魂折扣。
 * 套装效果见 {@link com.goetyrevelation.event.ArmorEvents}：
 * 全套免疫爆炸与火焰伤害；蜘蛛暗法师攻击时有概率回血并重置攻击冷却，
 * 幽魂暗法师可消耗灵魂生成魔法护盾。
 */
public class DarkmageArmorItem extends ArmorItem implements ISoulRepair, ISoulDiscount {

    private final int soulDiscount;

    public DarkmageArmorItem(Holder<ArmorMaterial> material, ArmorItem.Type type,
                             int durabilityMultiplier, int soulDiscount) {
        super(material, type, new Item.Properties()
                .durability(type.getDurability(durabilityMultiplier))
                .rarity(Rarity.RARE));
        this.soulDiscount = soulDiscount;
    }

    @Override
    public int getSoulDiscount(EquipmentSlot slot, ItemStack stack) {
        return soulDiscount;
    }

    /**
     * 蜘蛛暗法师使用原作单张 128×128 贴图；幽魂暗法师的头盔使用原作 64×64 帽子贴图
     * （由 {@code SpectreDarkmageHatModel} 绘制），其余槽位仍走原版分层贴图。
     */
    @Override
    public @Nullable ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot,
                                                      ArmorMaterial.Layer layer, boolean innerModel) {
        if (this.material.value() == ModArmorMaterials.SPIDER_DARKMAGE.value()) {
            return ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE,
                    "textures/models/armor/spider_darkmage_armor_layer.png");
        }
        if (this.material.value() == ModArmorMaterials.SPECTRE_DARKMAGE.value() && slot == EquipmentSlot.HEAD) {
            return ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE,
                    "textures/models/armor/spectre_darkmage_hat.png");
        }
        return null;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        boolean spider = material.value() == ModArmorMaterials.SPIDER_DARKMAGE.value();
        tooltip.add(Component.translatable(spider
                        ? "tooltip.goety_revelation.spider_darkmage_set"
                        : "tooltip.goety_revelation.spectre_darkmage_set")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.goety_revelation.darkmage_set_immunity")
                .withStyle(ChatFormatting.DARK_PURPLE));
        tooltip.add(Component.translatable("tooltip.goety_revelation.damage_limit", 20)
                .withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
