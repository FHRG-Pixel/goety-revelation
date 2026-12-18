package com.goetyrevelation.item;

import com.Polarice3.Goety.common.items.curios.UnholyHatItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.NotNull;
import top.theillusivec4.curios.api.SlotContext;

import java.util.List;

/**
 * 阿波利昂之帽。
 * <p>
 * 移植自原作 RevelationFix 的 {@code ApollyonHat}：复用 Goety 的
 * {@link UnholyHatItem}（猪灵中立 + 下界抗性），并追加专属说明。
 */
public class ApollyonHatItem extends UnholyHatItem {

    /** 装备时播放灵魂逸散音效与紫色粒子，强化“戴上阿波利昂之帽”的仪式感。 */
    @Override
    public void onEquip(SlotContext slotContext, ItemStack newStack, ItemStack oldStack) {
        if (slotContext.entity() instanceof Player player && !player.level().isClientSide) {
            RevelationCurios.playApollyonEquipEffect(player);
        }
        super.onEquip(slotContext, newStack, oldStack);
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull Item.TooltipContext context,
                                @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        tooltip.add(Component.translatable("item.goety_revelation.apollyon_hat.desc")
                .withStyle(ChatFormatting.DARK_PURPLE));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
