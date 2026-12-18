package com.goetyrevelation.structure;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Arrays;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import org.jetbrains.annotations.NotNull;

/**
 * 霜原（Frostyard）：原作 RevelationFix 的雪原巨型结构。
 * <p>
 * 选址逻辑移植自 {@code FrostyardStructure}：7x7 个采样点检查地形起伏与深水，
 * 再要求结构中心与至少两个角落位于寒冷生物群系，最后放置 6x6 个模板切片。
 */
public class FrostyardStructure extends Structure {

    public static final MapCodec<FrostyardStructure> CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(settingsCodec(instance)).apply(instance, FrostyardStructure::new));

    private static final int GENERATION_Y_OFFSET = 3;
    private static final int MAX_TERRAIN_RELIEF = 40;
    private static final int MAX_CENTRAL_RELIEF = 24;
    private static final int MAX_DEEP_WATER_SAMPLES = 10;
    private static final int FOUNDATION_DEPTH = 24;
    private static final int HEIGHT_ABOVE_CENTER = 77;
    private static final int[] SAMPLE_X = {-94, -64, -32, 0, 32, 64, 94};
    private static final int[] SAMPLE_Z = {-95, -64, -32, 0, 32, 64, 94};

    public FrostyardStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected @NotNull Optional<GenerationStub> findGenerationPoint(@NotNull GenerationContext context) {
        Rotation rotation = Rotation.getRandom(context.random());
        int centerX = context.chunkPos().getMinBlockX();
        int centerZ = context.chunkPos().getMinBlockZ();
        int[] heights = new int[SAMPLE_X.length * SAMPLE_Z.length];
        int index = 0;
        int deepWaterSamples = 0;
        int lowest = Integer.MAX_VALUE;
        int highest = Integer.MIN_VALUE;
        for (int x : SAMPLE_X) {
            for (int z : SAMPLE_Z) {
                BlockPos offset = new BlockPos(x, 0, z).rotate(rotation);
                int worldX = centerX + offset.getX();
                int worldZ = centerZ + offset.getZ();
                int ground = context.chunkGenerator().getBaseHeight(worldX, worldZ,
                        Heightmap.Types.OCEAN_FLOOR_WG, context.heightAccessor(), context.randomState());
                heights[index++] = ground;
                lowest = Math.min(lowest, ground);
                highest = Math.max(highest, ground);
                if (highest - lowest > MAX_TERRAIN_RELIEF) {
                    return Optional.empty();
                }
                int surface = context.chunkGenerator().getBaseHeight(worldX, worldZ,
                        Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
                if (surface - ground <= 2) {
                    continue;
                }
                if (x == 0 && z == 0) {
                    return Optional.empty();
                }
                if (++deepWaterSamples > MAX_DEEP_WATER_SAMPLES) {
                    return Optional.empty();
                }
            }
        }
        Arrays.sort(heights);
        int trim = (heights.length - 1) / 10;
        if (heights[heights.length - 1 - trim] - heights[trim] > MAX_CENTRAL_RELIEF) {
            return Optional.empty();
        }
        int feetY = Math.min(heights[heights.length / 2], lowest + FOUNDATION_DEPTH) + GENERATION_Y_OFFSET;
        if (feetY - FOUNDATION_DEPTH < context.heightAccessor().getMinBuildHeight()
                || feetY + HEIGHT_ABOVE_CENTER >= context.heightAccessor().getMaxBuildHeight()) {
            return Optional.empty();
        }
        if (!isValidBiome(context, centerX, feetY, centerZ)) {
            return Optional.empty();
        }
        int coldCorners = 0;
        for (int x : new int[]{-64, 64}) {
            for (int z : new int[]{-64, 64}) {
                BlockPos offset = new BlockPos(x, 0, z).rotate(rotation);
                if (isValidBiome(context, centerX + offset.getX(), feetY, centerZ + offset.getZ())) {
                    coldCorners++;
                }
            }
        }
        if (coldCorners < 2) {
            return Optional.empty();
        }
        BlockPos center = new BlockPos(centerX, feetY, centerZ);
        return Optional.of(new GenerationStub(center, builder ->
                FrostyardLayout.addPieces(context.structureTemplateManager(), center, rotation, builder)));
    }

    private static boolean isValidBiome(GenerationContext context, int x, int y, int z) {
        return context.validBiome().test(context.biomeSource().getNoiseBiome(
                QuartPos.fromBlock(x), QuartPos.fromBlock(y), QuartPos.fromBlock(z),
                context.randomState().sampler()));
    }

    @Override
    public @NotNull StructureType<?> type() {
        return ModStructureTypes.FROSTYARD.get();
    }
}
