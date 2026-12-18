package com.goetyrevelation.mixin;

import net.minecraft.client.renderer.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * 只读访问 {@code RenderType.CompositeRenderType.state}，供 C7 在绘制 Boss 名称时
 * 读取字体 RenderType 所用的图集贴图并替换成 dissolve_text 材质。
 * <p>
 * 目标类在 1.21.1 中是包私有的，因此用字符串 target；本接口不改动字体自身的
 * RenderType，也不会影响其它文字的绘制。
 */
@Mixin(targets = "net.minecraft.client.renderer.RenderType$CompositeRenderType")
public interface CompositeRenderTypeStateAccessor {

    @Accessor("state")
    RenderType.CompositeState goetyrevelation$state();
}
