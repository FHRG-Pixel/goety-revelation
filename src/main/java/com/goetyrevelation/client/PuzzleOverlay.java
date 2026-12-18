package com.goetyrevelation.client;

import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.RevelationLegacyItems;
import com.goetyrevelation.client.post.PostEffect;
import com.goetyrevelation.client.post.PostEffectManager;
import com.goetyrevelation.puzzle.PuzzleContext;
import com.goetyrevelation.puzzle.TheEndPuzzleItems;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * 拉弓显示谜面（原作 {@code PuzzleEffect} 的简化实现）。
 * <p>
 * 手持带印章标记的「终末启示之语」拉弓时隐藏快捷栏并在屏幕中央显示谜面；
 * 谜面随着拉弓时间逐渐从混淆状态显形。
 */
@EventBusSubscriber(modid = GoetyRevelation.MOD_ID, value = Dist.CLIENT)
public final class PuzzleOverlay {

    private static final int MAX_TICKS = 95;
    private static int tickCount;

    /** overwhelming 后处理链（工单 P1）：拉弓越久，全屏饱和度越低。 */
    private static final ResourceLocation OVERWHELMING = ResourceLocation.fromNamespaceAndPath(
            GoetyRevelation.DATA_NAMESPACE, "shaders/post/overwhelming.json");
    private static PostEffect overwhelmingEffect;

    private PuzzleOverlay() {
    }

    @SubscribeEvent
    public static void clientTick(ClientTickEvent.Post event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            tickCount = 0;
            tickOverwhelming();
            return;
        }
        if (player.isUsingItem() && player.getUseItem().is(RevelationLegacyItems.PUZZLE_ITEM.get())) {
            if (tickCount < MAX_TICKS) {
                tickCount++;
            }
        } else if (tickCount > 0) {
            tickCount--;
        }
        tickOverwhelming();
    }

    /**
     * 驱动 overwhelming 后处理：总开关关闭时直接返回，不注册、不触碰任何 GL 状态。
     * Saturation 与原作一致，从 1.0 随拉弓时间每 tick 降低 0.01，下限 0.05。
     */
    private static void tickOverwhelming() {
        if (!PostEffectManager.isEnabled()) {
            return;
        }
        if (overwhelmingEffect == null) {
            overwhelmingEffect = PostEffectManager.register(OVERWHELMING);
        }
        boolean active = tickCount > 1;
        overwhelmingEffect.setEnabled(active);
        if (active) {
            overwhelmingEffect.setUniform("Saturation",
                    Math.max(0.05F, 1.0F - (tickCount - 1) * 0.01F));
        }
    }

    @SubscribeEvent
    public static void onRenderGuiLayer(RenderGuiLayerEvent.Pre event) {
        if (!event.getName().equals(VanillaGuiLayers.HOTBAR) || tickCount <= 1) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null) {
            return;
        }
        ItemStack stack = player.getMainHandItem();
        if (!stack.is(RevelationLegacyItems.PUZZLE_ITEM.get())) {
            return;
        }
        int seal = PuzzleContext.tagIndex(stack);
        if (seal < 0) {
            return;
        }
        Item target = PuzzleContext.get(seal);
        int index = TheEndPuzzleItems.indexOf(target);
        if (index < 0) {
            return;
        }
        event.setCanceled(true);

        GuiGraphics graphics = event.getGuiGraphics();
        Font font = minecraft.font;
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();

        graphics.drawCenteredString(font,
                Component.translatable("info.goety_revelation.puzzle.title").getString(),
                width / 2, height / 2, 0xAA0000);

        String hint = Component.translatable("item.goety_revelation.puzzle." + index).getString();
        String revealed = renderHint(hint, tickCount);
        graphics.drawCenteredString(font,
                Component.literal(revealed).withStyle(ChatFormatting.ITALIC, ChatFormatting.DARK_GRAY),
                width / 2, height / 2 + 10, 0xFFFFFF);
    }

    /**
     * 按拉弓进度把谜面前段显形、后段保持混淆。
     */
    private static String renderHint(String hint, int ticks) {
        int visible = Math.min(hint.length(), (int) ((float) hint.length() * Math.min(1.0F, ticks / 90.0F)));
        if (visible >= hint.length()) {
            return hint;
        }
        StringBuilder builder = new StringBuilder(hint.substring(0, visible));
        builder.append("\u00a7k").append(hint.substring(visible)).append("\u00a7r");
        return builder.toString();
    }
}
