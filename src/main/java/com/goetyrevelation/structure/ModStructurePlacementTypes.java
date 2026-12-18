package com.goetyrevelation.structure;

import com.goetyrevelation.GoetyRevelation;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModStructurePlacementTypes {

    public static final DeferredRegister<StructurePlacementType<?>> STRUCTURE_PLACEMENT_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_PLACEMENT, GoetyRevelation.DATA_NAMESPACE);

    public static final DeferredHolder<StructurePlacementType<?>, StructurePlacementType<ChurchPlacement>> CHURCH =
            STRUCTURE_PLACEMENT_TYPES.register("church_placement", () -> () -> ChurchPlacement.CODEC);
}
