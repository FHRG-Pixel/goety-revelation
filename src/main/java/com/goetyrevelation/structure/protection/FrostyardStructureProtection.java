package com.goetyrevelation.structure.protection;

import com.goetyrevelation.structure.FrostyardStructure;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.placement.ConcentricRingsStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

/**
 * 原作 {@code FrostyardStructureProtection}：判断某个结构是否落进霜原竞技场范围。
 * <p>
 * 用于在生成别的结构之前预测霜原的包围盒；命中则把该结构作废，避免两座巨型结构互相穿插。
 */
public final class FrostyardStructureProtection {

    /** 原作 {@code RADIUS = max(max(94,95), max(94,94))}。 */
    private static final int RADIUS = 95;

    private FrostyardStructureProtection() {
    }

    public static boolean overlapsArena(StructureStart start, ChunkGeneratorStructureState state,
                                        RegistryAccess registries, ChunkGenerator generator, BiomeSource biomes,
                                        RandomState randomState, StructureTemplateManager templates, long seed,
                                        LevelHeightAccessor heights) {
        BoundingBox box = start.getBoundingBox();
        int minX = Math.floorDiv(box.minX() - RADIUS - 8, 16);
        int maxX = Math.floorDiv(box.maxX() + RADIUS - 8, 16);
        int minZ = Math.floorDiv(box.minZ() - RADIUS - 8, 16);
        int maxZ = Math.floorDiv(box.maxZ() + RADIUS - 8, 16);
        for (Holder<StructureSet> holder : state.possibleStructureSets()) {
            StructureSet set = holder.value();
            if (set.structures().size() != 1
                    || !(set.structures().get(0).structure().value() instanceof FrostyardStructure arena)) {
                continue;
            }
            StructurePlacement placement = set.placement();
            if (placement instanceof RandomSpreadStructurePlacement spread) {
                int spacing = spread.spacing();
                for (int regionX = Math.floorDiv(minX, spacing); regionX <= Math.floorDiv(maxX, spacing); ++regionX) {
                    for (int regionZ = Math.floorDiv(minZ, spacing); regionZ <= Math.floorDiv(maxZ, spacing); ++regionZ) {
                        ChunkPos candidate = spread.getPotentialStructureChunk(seed, regionX * spacing, regionZ * spacing);
                        if (candidate.x < minX || candidate.x > maxX || candidate.z < minZ || candidate.z > maxZ
                                || !intersects(arena, candidate, placement, state, box,
                                registries, generator, biomes, randomState, templates, seed, heights)) {
                            continue;
                        }
                        return true;
                    }
                }
                continue;
            }
            if (placement instanceof ConcentricRingsStructurePlacement rings) {
                List<ChunkPos> positions = state.getRingPositionsFor(rings);
                if (positions == null) {
                    continue;
                }
                for (ChunkPos candidate : positions) {
                    if (candidate.x < minX || candidate.x > maxX || candidate.z < minZ || candidate.z > maxZ
                            || !intersects(arena, candidate, placement, state, box,
                            registries, generator, biomes, randomState, templates, seed, heights)) {
                        continue;
                    }
                    return true;
                }
                continue;
            }
            for (int x = minX; x <= maxX; ++x) {
                for (int z = minZ; z <= maxZ; ++z) {
                    if (!intersects(arena, new ChunkPos(x, z), placement, state, box,
                            registries, generator, biomes, randomState, templates, seed, heights)) {
                        continue;
                    }
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean intersects(FrostyardStructure arena, ChunkPos candidate, StructurePlacement placement,
                                      ChunkGeneratorStructureState state, BoundingBox box, RegistryAccess registries,
                                      ChunkGenerator generator, BiomeSource biomes, RandomState randomState,
                                      StructureTemplateManager templates, long seed, LevelHeightAccessor heights) {
        if (!placement.isStructureChunk(state, candidate.x, candidate.z)) {
            return false;
        }
        StructureStart prediction = arena.generate(registries, generator, biomes, randomState, templates,
                seed, candidate, 0, heights,
                biome -> ((HolderSet<Biome>) arena.biomes()).contains(biome));
        if (!prediction.isValid()) {
            return false;
        }
        BoundingBox predicted = prediction.getBoundingBox();
        return predicted.intersects(box.minX(), box.minZ(), box.maxX(), box.maxZ());
    }
}
