package com.goetyrevelation.item;

import com.Polarice3.Goety.api.items.ISoulRepair;
import com.Polarice3.Goety.api.items.armor.ISoulDiscount;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * 幽魂护甲。
 * <p>
 * 套装效果：+3.5 攻击伤害（见 {@link com.goetyrevelation.event.ArmorEvents}）。
 * 头盔免疫失明与黑暗；胸甲免疫音波伤害；靴子附带灵魂折扣。
 */
public class SpectreArmorItem extends ArmorItem implements ISoulRepair, ISoulDiscount {

    public SpectreArmorItem(ArmorItem.Type type) {
        super(ModArmorMaterials.SPECTRE, type,
                new Item.Properties().durability(type.getDurability(ModArmorMaterials.SPECTRE_DURABILITY)));
    }

    @Override
    public int getSoulDiscount(EquipmentSlot slot, ItemStack stack) {
        return 3;
    }
}
