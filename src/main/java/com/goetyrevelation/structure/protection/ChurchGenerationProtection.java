package com.goetyrevelation.structure.protection;

import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.structure.ChurchStructure;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;

/**
 * 原作 {@code ChurchGenerationProtection}：下界教堂的世界生成写保护。
 * <p>
 * 在原版 {@code applyBiomeDecoration} 期间，任何落进教堂已放置包围盒的方块写入都会被拒绝，
 * 防止洞穴、树木、矿石等地物覆盖教堂本体；教堂自身放置时通过 {@link #allowChurchWrites} 临时放行。
 */
public final class ChurchGenerationProtection {

    private static final ThreadLocal<Context> CURRENT = new ThreadLocal<>();

    private ChurchGenerationProtection() {
    }

    public static Scope decorate(WorldGenLevel level, ChunkAccess chunk, ChunkGenerator generator,
                                 StructureManager manager) {
        Context previous = CURRENT.get();
        Context next = level instanceof WorldGenRegion region
                && Level.NETHER.equals(region.getLevel().dimension())
                && manager.shouldGenerateStructures()
                ? new Context(region, chunk, generator)
                : null;
        setCurrent(next);
        return () -> setCurrent(previous);
    }

    public static Scope allowChurchWrites(WorldGenLevel level) {
        Context context = CURRENT.get();
        if (context == null || context.region != level) {
            return () -> {
            };
        }
        int previous = context.exemptions++;
        return () -> context.exemptions = previous;
    }

    private static void setCurrent(Context context) {
        if (context == null) {
            CURRENT.remove();
        } else {
            CURRENT.set(context);
        }
    }

    public static boolean blocks(WorldGenRegion region, BlockPos pos) {
        Context context = CURRENT.get();
        if (context == null || context.region != region || context.exemptions != 0) {
            return false;
        }
        return context.contains(pos);
    }

    public static boolean blocks(ChunkAccess chunk, BlockPos pos) {
        Context context = CURRENT.get();
        if (context == null || context.exemptions != 0) {
            return false;
        }
        ChunkPos at = chunk.getPos();
        if (context.generatingChunk != chunk) {
            return false;
        }
        return context.contains(pos);
    }

    private static final class Context {
        private final WorldGenRegion region;
        private final ChunkAccess generatingChunk;
        private final ChunkGenerator generator;
        private final Map<Long, List<BoundingBox>> byChunk = new HashMap<>();
        private int exemptions;
        private boolean blockedLogged;

        private Context(WorldGenRegion region, ChunkAccess generatingChunk, ChunkGenerator generator) {
            this.region = region;
            this.generatingChunk = generatingChunk;
            this.generator = generator;
        }

        private boolean contains(BlockPos pos) {
            int x = Math.floorDiv(pos.getX(), 16);
            int z = Math.floorDiv(pos.getZ(), 16);
            if (!this.region.hasChunk(x, z)) {
                return false;
            }
            for (BoundingBox box : this.byChunk.computeIfAbsent(ChunkPos.asLong(x, z), ignored -> this.loadBoxes(x, z))) {
                if (box.isInside(pos)) {
                    if (!this.blockedLogged) {
                        this.blockedLogged = true;
                        GoetyRevelation.LOGGER.debug("Church write protection blocked a write at {} while decorating {}",
                                pos, this.generatingChunk.getPos());
                    }
                    return true;
                }
            }
            return false;
        }

        private List<BoundingBox> loadBoxes(int x, int z) {
            ServerLevel server = this.region.getLevel();
            ServerChunkCache source = server.getChunkSource();
            BoundingBox query = new BoundingBox(x * 16, this.region.getMinBuildHeight(), z * 16,
                    x * 16 + 15, this.region.getMaxBuildHeight() - 1, z * 16 + 15);
            List<BoundingBox> boxes = new ArrayList<>(ChurchStructureProtection.boxesNear(query,
                    source.getGeneratorState(), this.region.registryAccess(), this.generator,
                    this.generator.getBiomeSource(), source.randomState(), server.getStructureManager(),
                    this.region.getSeed(), this.region, this::chunkAt));
            ChunkAccess destination = this.chunkAt(new ChunkPos(x, z));
            if (destination != null) {
                for (Map.Entry<Structure, LongSet> entry : destination.getAllReferences().entrySet()) {
                    if (!(entry.getKey() instanceof ChurchStructure)) {
                        continue;
                    }
                    LongIterator iterator = entry.getValue().iterator();
                    while (iterator.hasNext()) {
                        long origin = iterator.nextLong();
                        ChunkPos startChunk = new ChunkPos(origin);
                        ChunkAccess cached = this.chunkAt(startChunk);
                        if (cached == null) {
                            continue;
                        }
                        addStart(boxes, cached.getStartForStructure(entry.getKey()));
                    }
                }
                for (Map.Entry<Structure, StructureStart> entry : destination.getAllStarts().entrySet()) {
                    if (!(entry.getKey() instanceof ChurchStructure)) {
                        continue;
                    }
                    addStart(boxes, entry.getValue());
                }
            }
            return List.copyOf(boxes);
        }

        private ChunkAccess chunkAt(ChunkPos pos) {
            if (this.generatingChunk.getPos().equals(pos)) {
                return this.generatingChunk;
            }
            return ChurchStructureProtection.loadedChunk(this.region.getLevel(), pos);
        }

        private static void addStart(List<BoundingBox> boxes, StructureStart start) {
            if (start != null) {
                boxes.addAll(ChurchStructureProtection.rawBoxes(start));
            }
        }
    }

    @FunctionalInterface
    public interface Scope extends AutoCloseable {
        @Override
        void close();
    }
}
