package com.goetyrevelation.mixin;

import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.entity.PotDecorations;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * 允许教堂生成时写入装饰陶罐的随机纹饰。
 */
@Mixin(DecoratedPotBlockEntity.class)
public interface DecoratedPotBlockEntityAccessor {

    @Accessor("decorations")
    void setDecorations(PotDecorations decorations);
}
