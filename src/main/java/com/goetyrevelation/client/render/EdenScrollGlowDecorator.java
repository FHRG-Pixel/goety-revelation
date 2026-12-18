package com.goetyrevelation.client.render;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.IItemDecorator;

/**
 * 伊甸卷轴的发光渲染层（原作 endinglib 龙光渲染的近似实现）。
 * <p>
 * 通过 {@code IItemDecorator} 在物品槽位之上叠加一圈洋红光环；
 * 光环透明度按正弦规律脉动，形成缓慢呼吸的发光效果。
 * 覆盖所有调用 {@code GuiGraphics#renderItemDecorations} 的界面：
 * 背包、箱子、创造模式物品栏与快捷栏。
 */
public final class EdenScrollGlowDecorator implements IItemDecorator {

    /** 光环贴图（32x32，中心透明，外圈洋红渐隐）。 */
    private static final ResourceLocation GLOW = ResourceLocation.fromNamespaceAndPath(
            "goety_revelation", "textures/item/research/eden_scroll_glow.png");

    /** 一次完整脉动周期的时长（毫秒）。 */
    private static final long PULSE_PERIOD = 2200L;

    /** 光环相对 16x16 物品图标的向外扩张像素数。 */
    private static final int GLOW_MARGIN = 8;

    @Override
    public boolean render(GuiGraphics graphics, Font font, ItemStack stack, int x, int y) {
        long time = System.currentTimeMillis();
        float phase = (time % PULSE_PERIOD) / (float) PULSE_PERIOD;
        // 0.32 ~ 0.92 之间脉动，避免过亮盖住图标本身
        float alpha = 0.62F + 0.30F * (float) Math.sin(phase * (float) (Math.PI * 2.0D));

        graphics.setColor(1.0F, 1.0F, 1.0F, alpha);
        graphics.blit(GLOW,
                x - GLOW_MARGIN, y - GLOW_MARGIN,
                0.0F, 0.0F,
                16 + GLOW_MARGIN * 2, 16 + GLOW_MARGIN * 2,
                32, 32);
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        return false;
    }
}
