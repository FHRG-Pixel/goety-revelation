package com.goetyrevelation.structure;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import org.jetbrains.annotations.NotNull;

public class ChurchStructure extends Structure {

    public static final MapCodec<ChurchStructure> CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(settingsCodec(instance)).apply(instance, ChurchStructure::new));

    public ChurchStructure(Structure.StructureSettings settings) {
        super(settings);
    }

    @Override
    protected @NotNull Optional<Structure.GenerationStub> findGenerationPoint(Structure.GenerationContext context) {
        if (90 < context.heightAccessor().getMinBuildHeight() || 201 > context.heightAccessor().getMaxBuildHeight()) {
            return Optional.empty();
        }
        ChunkPos chunkPos = context.chunkPos();
        BlockPos origin = new BlockPos(chunkPos.getMinBlockX(), ChurchLayout.BOTTOM_Y, chunkPos.getMinBlockZ());
        Rotation rotation = Rotation.getRandom(context.random());
        return Optional.of(new Structure.GenerationStub(origin, builder ->
                ChurchPieces.addPieces(context.structureTemplateManager(), origin, rotation, builder, context.random())));
    }

    @Override
    public @NotNull StructureType<?> type() {
        return ModStructureTypes.CHURCH.get();
    }
}
