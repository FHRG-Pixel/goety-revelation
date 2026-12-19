package com.goetyrevelation.mixin;

import java.util.List;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * 只读访问 {@code ModelPart.cubes}，供 {@code SpectreDarkmageHatModel#prepare}
 * 按原作 endinglib {@code AccessorModelPart} 的方式计算头部方块宽度。
 */
@Mixin(ModelPart.class)
public interface ModelPartAccessor {

    @Accessor("cubes")
    List<ModelPart.Cube> goetyrevelation$cubes();
}
