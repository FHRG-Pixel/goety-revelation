package com.goetyrevelation.structure.protection;

import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.structure.FrostyardPiece;
import com.goetyrevelation.structure.FrostyardStructure;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;

/**
 * 原作 {@code FrostyardGenerationProtection}：霜原竞技场的世界生成写保护。
 * <p>
 * 只保护模板真实占用的方块（{@link FrostyardPiece#protectsGenerationAt}），
 * 因此在竞技场内部仍允许生成地形与装饰，只拒绝覆盖结构本体。
 */
public final class FrostyardGenerationProtection {

    private static final ThreadLocal<Context> CURRENT = new ThreadLocal<>();
    private static final int BLOCK_RADIUS = 95;
    private static final int SEARCH_RADIUS = (BLOCK_RADIUS + 15) / 16 + 1;

    private FrostyardGenerationProtection() {
    }

    public static Scope decorate(WorldGenLevel level, ChunkAccess chunk, StructureManager manager) {
        Context previous = CURRENT.get();
        Context next = level instanceof WorldGenRegion region
                && Level.OVERWORLD.equals(region.getLevel().dimension())
                && manager.shouldGenerateStructures()
                ? new Context(region, chunk)
                : null;
        setCurrent(next);
        return () -> setCurrent(previous);
    }

    public static Scope allowFrostyardWrites(WorldGenLevel level) {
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
        if (context.generatingChunk != chunk) {
            return false;
        }
        return context.contains(pos);
    }

    private static final class Context {
        private final WorldGenRegion region;
        private final ChunkAccess generatingChunk;
        private final Long2ObjectOpenHashMap<List<FrostyardPiece>> byChunk = new Long2ObjectOpenHashMap<>();
        private int exemptions;
        private boolean blockedLogged;

        private Context(WorldGenRegion region, ChunkAccess generatingChunk) {
            this.region = region;
            this.generatingChunk = generatingChunk;
        }

        private boolean contains(BlockPos pos) {
            int x = Math.floorDiv(pos.getX(), 16);
            int z = Math.floorDiv(pos.getZ(), 16);
            if (!this.region.hasChunk(x, z)) {
                return false;
            }
            for (FrostyardPiece piece : this.byChunk.computeIfAbsent(ChunkPos.asLong(x, z),
                    ignored -> this.loadPieces(x, z))) {
                if (piece.protectsGenerationAt(pos)) {
                    if (!this.blockedLogged) {
                        this.blockedLogged = true;
                        GoetyRevelation.LOGGER.debug("Frostyard write protection blocked a write at {} while decorating {}",
                                pos, this.generatingChunk.getPos());
                    }
                    return true;
                }
            }
            return false;
        }

        private List<FrostyardPiece> loadPieces(int x, int z) {
            ObjectArrayList<FrostyardPiece> pieces = new ObjectArrayList<>();
            LongOpenHashSet visited = new LongOpenHashSet();
            ChunkAccess destination = this.chunkAt(new ChunkPos(x, z));
            if (destination != null) {
                for (Map.Entry<net.minecraft.world.level.levelgen.structure.Structure, LongSet> entry
                        : destination.getAllReferences().entrySet()) {
                    if (!(entry.getKey() instanceof FrostyardStructure)) {
                        continue;
                    }
                    LongIterator iterator = entry.getValue().iterator();
                    while (iterator.hasNext()) {
                        long origin = iterator.nextLong();
                        ChunkPos at = new ChunkPos(origin);
                        this.collect(pieces, visited, at.x, at.z, x, z);
                    }
                }
            }
            for (int sx = x - SEARCH_RADIUS; sx <= x + SEARCH_RADIUS; ++sx) {
                for (int sz = z - SEARCH_RADIUS; sz <= z + SEARCH_RADIUS; ++sz) {
                    this.collect(pieces, visited, sx, sz, x, z);
                }
            }
            return List.copyOf(pieces);
        }

        private ChunkAccess chunkAt(ChunkPos pos) {
            if (this.generatingChunk.getPos().equals(pos)) {
                return this.generatingChunk;
            }
            return ChurchStructureProtection.loadedChunk(this.region.getLevel(), pos);
        }

        private void collect(List<FrostyardPiece> pieces, LongSet visited, int originX, int originZ, int x, int z) {
            if (!visited.add(ChunkPos.asLong(originX, originZ))) {
                return;
            }
            ChunkAccess cached = this.chunkAt(new ChunkPos(originX, originZ));
            if (cached == null) {
                return;
            }
            for (Map.Entry<net.minecraft.world.level.levelgen.structure.Structure, StructureStart> entry
                    : cached.getAllStarts().entrySet()) {
                if (!(entry.getKey() instanceof FrostyardStructure)) {
                    continue;
                }
                StructureStart start = entry.getValue();
                if (start == null || !start.isValid()) {
                    continue;
                }
                for (StructurePiece piece : start.getPieces()) {
                    if (!(piece instanceof FrostyardPiece frostyard)) {
                        continue;
                    }
                    BoundingBox box = piece.getBoundingBox();
                    if (!box.intersects(x * 16, z * 16, x * 16 + 15, z * 16 + 15)) {
                        continue;
                    }
                    pieces.add(frostyard);
                }
            }
        }
    }

    @FunctionalInterface
    public interface Scope extends AutoCloseable {
        @Override
        void close();
    }
}
