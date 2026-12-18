package com.goetyrevelation.structure;

import com.goetyrevelation.GoetyRevelation;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModStructureTypes {

    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_TYPE, GoetyRevelation.DATA_NAMESPACE);

    public static final DeferredHolder<StructureType<?>, StructureType<ChurchStructure>> CHURCH =
            STRUCTURE_TYPES.register("church", () -> () -> ChurchStructure.CODEC);

    public static final DeferredHolder<StructureType<?>, StructureType<FrostyardStructure>> FROSTYARD =
            STRUCTURE_TYPES.register("frostyard", () -> () -> FrostyardStructure.CODEC);
}
