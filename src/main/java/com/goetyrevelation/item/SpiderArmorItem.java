package com.goetyrevelation.item;

import com.Polarice3.Goety.api.items.ISoulRepair;
import com.Polarice3.Goety.api.items.armor.ISoulDiscount;
import com.goetyrevelation.GoetyRevelation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * 蜘蛛护甲。
 * <p>
 * 头盔提供夜视并免疫失明；靴子免疫摔落伤害；套装在受伤时有 30% 概率在攻击者脚下生成蛛网
 * （见 {@link com.goetyrevelation.event.ArmorEvents}）。
 */
public class SpiderArmorItem extends ArmorItem implements ISoulRepair, ISoulDiscount {

    public SpiderArmorItem(ArmorItem.Type type) {
        super(ModArmorMaterials.SPIDER, type,
                new Item.Properties().durability(type.getDurability(ModArmorMaterials.SPIDER_DURABILITY)));
    }

    @Override
    public int getSoulDiscount(EquipmentSlot slot, ItemStack stack) {
        return 4;
    }

    /**
     * 原作使用单张 128×128 贴图供内外两层模型共用（不走原版 {@code _layer_1/_layer_2} 拆分）。
     */
    @Override
    public @Nullable ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot,
                                                      ArmorMaterial.Layer layer, boolean innerModel) {
        return ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE,
                "textures/models/armor/spider_armor_layer.png");
    }
}
