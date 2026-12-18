package com.goetyrevelation.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/**
 * 升天光环：阿波利昂掉落的核心饰品（原作 AscensionHalo）。
 */
public class AscensionHaloItem extends Item implements ICurioItem {

    public AscensionHaloItem() {
        super(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC));
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        if (Screen.hasShiftDown()) {
            for (int i = 1; i <= 12; i++) {
                tooltip.add(Component.translatable("tooltip.goety_revelation.tip" + i));
            }
        } else if (Screen.hasControlDown()) {
            for (int i = 1; i <= 19; i++) {
                tooltip.add(Component.translatable("tooltip.goety_revelation.tip" + i + ".ability"));
            }
        } else {
            tooltip.add(Component.translatable("tooltip.goety_revelation.tip").withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("tooltip.goety_revelation.tip0").withStyle(ChatFormatting.GRAY));
        }
    }
}
