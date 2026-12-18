package com.goetyrevelation.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * 谜题展示物品（原作 {@code RandomDisplayItem} / {@code PuzzleDisplayItem}）。
 * <p>
 * 仅用于展示与配方占位，附带一行灰色说明，不做任何交互。
 */
public class DisplayItem extends Item {

    private final String descKey;

    public DisplayItem(String descKey) {
        super(new Item.Properties().stacksTo(1).fireResistant());
        this.descKey = descKey;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(this.descKey).withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
