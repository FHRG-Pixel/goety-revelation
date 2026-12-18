package com.goetyrevelation.mixin;

import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * 只读访问 {@code RenderType.CompositeState.textureState}，供 C7 解析字体图集路径。
 */
@Mixin(RenderType.CompositeState.class)
public interface CompositeStateTextureAccessor {

    @Accessor("textureState")
    RenderStateShard.EmptyTextureStateShard goetyrevelation$textureState();
}
