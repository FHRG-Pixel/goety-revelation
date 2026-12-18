package com.goetyrevelation.mixin;

import com.goetyrevelation.client.DisplayItemClientState;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * 展示物品随机图标（原作 {@code ItemRendererMixin}）：
 * 渲染或取模型前把 random_display / puzzle_display 替换成随机的展示物品。
 */
@Mixin(ItemRenderer.class)
public abstract class DisplayItemRendererMixin {

    @ModifyVariable(method = "render", at = @At("HEAD"), argsOnly = true, index = 1)
    private ItemStack revelation$replaceRenderStack(ItemStack stack) {
        return DisplayItemClientState.replaceForRender(stack);
    }

    @ModifyVariable(method = "getModel", at = @At("HEAD"), argsOnly = true, index = 1)
    private ItemStack revelation$replaceModelStack(ItemStack stack) {
        return DisplayItemClientState.replaceForRender(stack);
    }
}
