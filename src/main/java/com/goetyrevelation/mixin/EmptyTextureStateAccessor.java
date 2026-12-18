package com.goetyrevelation.mixin;

import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.Optional;

/**
 * 暴露受保护的 {@code EmptyTextureStateShard.cutoutTexture()}，供 C7 读取字体图集路径。
 */
@Mixin(RenderStateShard.EmptyTextureStateShard.class)
public interface EmptyTextureStateAccessor {

    @Invoker("cutoutTexture")
    Optional<ResourceLocation> goetyrevelation$cutoutTexture();
}
