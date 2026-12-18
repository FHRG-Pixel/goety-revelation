package com.goetyrevelation.structure.protection;

import com.goetyrevelation.structure.ChurchPlacement;
import com.goetyrevelation.structure.ChurchStructure;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

/**
 * 原作 {@code ChurchStructureProtection}：教堂结构的包围盒查询与预测。
 * <p>
 * 教堂只在固定的 {@link ChurchPlacement#candidates()} 区块生成；本类既读取已生成区块里的
 * {@link StructureStart}，也能在区块尚未生成时按同样的随机数预测出包围盒，供写保护判断使用。
 */
public final class ChurchStructureProtection {

    /** 原作 {@code RADIUS = max(max(45,50), max(45,50))}。 */
    private static final int RADIUS = 50;

    private ChurchStructureProtection() {
    }

    public static boolean overlapsChurch(StructureStart start, ChunkGeneratorStructureState state,
                                         RegistryAccess registries, ChunkGenerator generator, BiomeSource biomes,
                                         RandomState randomState, StructureTemplateManager templates, long seed,
                                         LevelHeightAccessor heights, LevelAccessor level, ChunkAccess generatingChunk) {
        for (StructurePiece piece : start.getPieces()) {
            if (!boxesNear(piece.getBoundingBox(), state, registries, generator, biomes, randomState, templates,
                    seed, heights, candidate -> cachedChunk(level, generatingChunk, candidate)).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    public static List<BoundingBox> boxesNear(BoundingBox query, ChunkGeneratorStructureState state,
                                              RegistryAccess registries, ChunkGenerator generator, BiomeSource biomes,
                                              RandomState randomState, StructureTemplateManager templates, long seed,
                                              LevelHeightAccessor heights, Function<ChunkPos, ChunkAccess> knownChunks) {
        List<BoundingBox> result = new ArrayList<>();
        for (Holder<StructureSet> holder : state.possibleStructureSets()) {
            StructureSet set = holder.value();
            if (set.structures().size() != 1
                    || !(set.structures().get(0).structure().value() instanceof ChurchStructure church)) {
                continue;
            }
            if (!(set.placement() instanceof ChurchPlacement placement)) {
                continue;
            }
            for (ChunkPos candidate : ChurchPlacement.candidates()) {
                int x = candidate.getMinBlockX();
                int z = candidate.getMinBlockZ();
                if (query.maxY() < 90 || query.minY() >= 201
                        || !query.intersects(x - RADIUS, z - RADIUS, x + RADIUS, z + RADIUS)
                        || !placement.isStructureChunk(state, candidate.x, candidate.z)) {
                    continue;
                }
                ChunkAccess known = knownChunks.apply(candidate);
                StructureStart saved = known == null ? null : known.getStartForStructure(church);
                List<BoundingBox> boxes;
                if (saved != null && saved.isValid()
                        || known != null && known.getHighestGeneratedStatus().isOrAfter(ChunkStatus.STRUCTURE_STARTS)) {
                    boxes = rawBoxes(saved);
                } else {
                    StructureStart predicted = church.generate(registries, generator, biomes, randomState, templates,
                            seed, candidate, 0, heights,
                            biome -> ((HolderSet<Biome>) church.biomes()).contains(biome));
                    boxes = rawBoxes(predicted);
                }
                for (BoundingBox box : boxes) {
                    if (box.intersects(query)) {
                        result.add(box);
                    }
                }
            }
        }
        return result;
    }

    private static ChunkAccess cachedChunk(LevelAccessor level, ChunkAccess generatingChunk, ChunkPos candidate) {
        if (generatingChunk.getPos().equals(candidate)) {
            return generatingChunk;
        }
        if (level instanceof ServerLevelAccessor accessor) {
            return loadedChunk(accessor.getLevel(), candidate);
        }
        return null;
    }

    /**
     * 只读取此刻已经处于 {@link ChunkStatus#STRUCTURE_STARTS} 的区块，绝不等待、也不触发加载。
     * <p>
     * 世界生成线程上同步 {@code getChunk(...).join()} 会与主线程的区块加载互相等待，把整条区块流水线
     * 卡死（见 church_diag 根因报告）。这里改为纯读取：区块没到该状态时返回 {@code null}，调用方会退回
     * 按 seed 预测包围盒，因此保护判定不会因为「读不到」而放宽。
     */
    static ChunkAccess loadedChunk(ServerLevel level, ChunkPos pos) {
        ChunkHolder holder = level.getChunkSource().chunkMap.getVisibleChunkIfPresent(pos.toLong());
        return holder == null ? null : holder.getChunkIfPresent(ChunkStatus.STRUCTURE_STARTS);
    }

    static List<BoundingBox> rawBoxes(StructureStart start) {
        if (start == null || !start.isValid()) {
            return List.of();
        }
        List<BoundingBox> boxes = new ArrayList<>();
        for (StructurePiece piece : start.getPieces()) {
            BoundingBox b = piece.getBoundingBox();
            boxes.add(new BoundingBox(b.minX(), b.minY(), b.minZ(), b.maxX(), b.maxY(), b.maxZ()));
        }
        return List.copyOf(boxes);
    }
}
