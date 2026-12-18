package com.goetyrevelation.client;

import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.puzzle.PuzzleContext;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/**
 * 带有「终末合成物」标记的物品提示。
 */
@EventBusSubscriber(modid = GoetyRevelation.MOD_ID, value = Dist.CLIENT)
public final class PuzzleTooltips {

    private PuzzleTooltips() {
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        if (PuzzleContext.isCraftTagged(event.getItemStack())) {
            event.getToolTip().add(Component.translatable("tooltip.goety_revelation.t_e_crafting")
                    .withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY));
        }
    }
}
