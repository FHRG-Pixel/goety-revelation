package com.goetyrevelation.structure;

import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import org.jetbrains.annotations.Nullable;

/**
 * 原作 RevelationFix 4.9 {@code ChurchLocator} 的 1:1 移植。
 * <p>
 * 原版 {@code ChunkGenerator#findNearestMapStructure} 只处理 {@code RandomSpreadStructurePlacement}
 * 与 {@code ConcentricRingsStructurePlacement}，自定义的 {@link ChurchPlacement} 会被静默忽略。
 * 本类负责在原版返回之后，按固定候选区块补做一次教堂搜索；由
 * {@code ChunkGeneratorProtectionMixin} 注入 {@code findNearestMapStructure} 的 RETURN 调用。
 */
public final class ChurchLocator {

    private ChurchLocator() {
    }

    @Nullable
    public static Pair<BlockPos, Holder<Structure>> findNearest(
            ServerLevel level, HolderSet<Structure> targets, BlockPos origin, int radius,
            boolean skipReferenced, @Nullable Pair<BlockPos, Holder<Structure>> vanillaResult,
            StartLookup lookup) {
        if (skipReferenced && vanillaResult != null) {
            return vanillaResult;
        }
        if (radius < 0) {
            return vanillaResult;
        }

        ChunkGeneratorStructureState state = level.getChunkSource().getGeneratorState();
        Map<ChurchPlacement, Set<Holder<Structure>>> placements = new LinkedHashMap<>();
        for (Holder<Structure> target : targets) {
            for (StructurePlacement placement : state.getPlacementsForStructure(target)) {
                if (placement instanceof ChurchPlacement church) {
                    placements.computeIfAbsent(church, ignored -> new LinkedHashSet<>()).add(target);
                }
            }
        }
        if (placements.isEmpty()) {
            return vanillaResult;
        }

        int originX = SectionPos.blockToSectionCoord(origin.getX());
        int originZ = SectionPos.blockToSectionCoord(origin.getZ());
        double bestDistance = vanillaResult == null
                ? Double.POSITIVE_INFINITY
                : origin.distSqr(vanillaResult.getFirst());
        List<Candidate> candidates = new ArrayList<>();
        for (Map.Entry<ChurchPlacement, Set<Holder<Structure>>> entry : placements.entrySet()) {
            for (ChunkPos chunk : ChurchPlacement.candidates()) {
                if (Math.abs((long) chunk.x - originX) <= radius
                        && Math.abs((long) chunk.z - originZ) <= radius) {
                    double distance = origin.distSqr(entry.getKey().getLocatePos(chunk));
                    if (distance < bestDistance) {
                        candidates.add(new Candidate(entry.getKey(), entry.getValue(), chunk, distance));
                    }
                }
            }
        }
        candidates.sort(Comparator.comparingDouble(Candidate::distance));

        for (Candidate candidate : candidates) {
            if (candidate.distance() >= bestDistance) {
                break;
            }
            if (candidate.placement().isStructureChunk(state, candidate.chunk().x, candidate.chunk().z)) {
                Pair<BlockPos, Holder<Structure>> found = lookup.find(
                        candidate.targets(), level, level.structureManager(), skipReferenced,
                        candidate.placement(), candidate.chunk());
                if (found != null) {
                    return found;
                }
            }
        }
        return vanillaResult;
    }

    private record Candidate(ChurchPlacement placement, Set<Holder<Structure>> targets,
                             ChunkPos chunk, double distance) {
    }

    @FunctionalInterface
    public interface StartLookup {
        @Nullable
        Pair<BlockPos, Holder<Structure>> find(Set<Holder<Structure>> targets, LevelReader level,
                                               StructureManager manager, boolean skipReferenced,
                                               StructurePlacement placement, ChunkPos chunk);
    }
}
