package com.goetyrevelation.item;

import com.Polarice3.Goety.common.items.WaystoneItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * 永恒指路石：指路石变体，传送仪式不再消耗且支持跨维度（原作 EternalWaystoneItem，
 * 实际传送逻辑见 {@code TeleportRitualMixin}）。
 */
public class EternalWaystoneItem extends WaystoneItem {

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.goety_revelation.eternal_waystone.desc")
                .withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
