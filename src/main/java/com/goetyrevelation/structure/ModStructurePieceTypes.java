package com.goetyrevelation.structure;

import com.goetyrevelation.GoetyRevelation;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModStructurePieceTypes {

    public static final DeferredRegister<StructurePieceType> STRUCTURE_PIECE_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_PIECE, GoetyRevelation.DATA_NAMESPACE);

    public static final DeferredHolder<StructurePieceType, StructurePieceType> CHURCH =
            registerPieceType("church", ChurchPieces.ChurchPiece::new);

    public static final DeferredHolder<StructurePieceType, StructurePieceType> FROSTYARD =
            registerPieceType("frostyard", FrostyardPiece::new);

    private static DeferredHolder<StructurePieceType, StructurePieceType> registerPieceType(
            String name, StructurePieceType.StructureTemplateType pieceType) {
        return STRUCTURE_PIECE_TYPES.register(name, () -> pieceType);
    }
}
