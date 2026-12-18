package com.goetyrevelation.structure;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;

public class ChurchPlacement extends StructurePlacement {

    private static final List<ChunkPos> CANDIDATES = List.of(
            new ChunkPos(41, 41),
            new ChunkPos(416, 416), new ChunkPos(416, -417), new ChunkPos(-417, 416), new ChunkPos(-417, -417),
            new ChunkPos(4162, 4162), new ChunkPos(4162, -4163), new ChunkPos(-4163, 4162), new ChunkPos(-4163, -4163),
            new ChunkPos(41625, 41625), new ChunkPos(41625, -41625),
            new ChunkPos(-41625, 41625), new ChunkPos(-41625, -41625));

    public static final MapCodec<ChurchPlacement> CODEC = RecordCodecBuilder.mapCodec(
            instance -> placementCodec(instance).apply(instance, ChurchPlacement::new));

    public ChurchPlacement(Vec3i locateOffset, StructurePlacement.FrequencyReductionMethod frequencyReductionMethod,
                           float frequency, int salt, Optional<StructurePlacement.ExclusionZone> exclusionZone) {
        super(locateOffset, frequencyReductionMethod, frequency, salt, exclusionZone);
    }

    public ChurchPlacement(int salt) {
        this(Vec3i.ZERO, StructurePlacement.FrequencyReductionMethod.DEFAULT, 1.0F, salt, Optional.empty());
    }

    @Override
    public BlockPos getLocatePos(ChunkPos chunkPos) {
        return super.getLocatePos(chunkPos).offset(0, ChurchLayout.BOTTOM_Y, 0);
    }

    @Override
    protected boolean isPlacementChunk(ChunkGeneratorStructureState state, int x, int z) {
        for (ChunkPos candidate : CANDIDATES) {
            if (candidate.x == x && candidate.z == z) {
                return true;
            }
        }
        return false;
    }

    @Override
    public StructurePlacementType<?> type() {
        return ModStructurePlacementTypes.CHURCH.get();
    }

    public static List<ChunkPos> candidates() {
        return CANDIDATES;
    }
}
