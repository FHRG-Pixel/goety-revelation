package com.goetyrevelation.mixin;

import java.util.List;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** 原作 {@code FrostyardTemplateAccessor}：读取模板调色板，用于计算霜原占用方块。 */
@Mixin(StructureTemplate.class)
public interface StructureTemplatePalettesAccessor {
    @Accessor("palettes")
    List<StructureTemplate.Palette> revelation$palettes();
}
