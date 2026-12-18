package com.goetyrevelation.structure;

import com.goetyrevelation.entity.IceHermitEntity;
import com.goetyrevelation.entity.ModEntityTypes;
import com.goetyrevelation.mixin.StructureTemplatePalettesAccessor;
import com.goetyrevelation.structure.protection.FrostyardGenerationProtection;
import java.util.BitSet;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * 霜原结构切片（原作 {@code FrostyardPiece}）。
 * <p>
 * 中央切片在区块生成完成时于竞技场中心生成冰霜隐士 BOSS。
 */
public class FrostyardPiece extends TemplateStructurePiece {

    private BlockPos arenaCenter;
    private final boolean central;
    private boolean bossSpawned;
    @Nullable
    private UUID bossUuid;
    private volatile BitSet protectedBlocks;

    public FrostyardPiece(StructureTemplateManager manager, ResourceLocation template, BlockPos position,
                          Rotation rotation, BlockPos center, boolean central) {
        super(ModStructurePieceTypes.FROSTYARD.get(), 0, manager, template, template.toString(),
                makeSettings(rotation), position);
        this.arenaCenter = center.immutable();
        this.central = central;
    }

    public FrostyardPiece(StructureTemplateManager manager, CompoundTag tag) {
        super(ModStructurePieceTypes.FROSTYARD.get(), tag, manager,
                location -> makeSettings(parseRotation(tag.getString("Rotation"))));
        this.arenaCenter = BlockPos.of(tag.getLong("ArenaCenter"));
        this.central = tag.getBoolean("Central");
        this.bossUuid = tag.hasUUID("BossUUID") ? tag.getUUID("BossUUID") : null;
        this.bossSpawned = tag.getBoolean("BossSpawned") || this.bossUuid != null;
    }

    /** 非法旋转名回退 NONE，避免损坏存档导致结构加载抛异常。 */
    private static Rotation parseRotation(String name) {
        for (Rotation rotation : Rotation.values()) {
            if (rotation.name().equals(name)) {
                return rotation;
            }
        }
        return Rotation.NONE;
    }

    private static StructurePlaceSettings makeSettings(Rotation rotation) {
        return new StructurePlaceSettings()
                .setRotation(rotation)
                .addProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK);
    }

    @Override
    protected void addAdditionalSaveData(@NotNull StructurePieceSerializationContext context, @NotNull CompoundTag tag) {
        tag.putString("Rotation", this.placeSettings.getRotation().name());
        super.addAdditionalSaveData(context, tag);
        tag.putLong("ArenaCenter", this.arenaCenter.asLong());
        tag.putBoolean("Central", this.central);
        tag.putBoolean("BossSpawned", this.bossSpawned);
        if (this.bossUuid != null) {
            tag.putUUID("BossUUID", this.bossUuid);
        }
    }

    @Override
    public void postProcess(@NotNull WorldGenLevel level, @NotNull StructureManager structureManager,
                            @NotNull ChunkGenerator generator, @NotNull RandomSource random,
                            @NotNull BoundingBox bounds, @NotNull ChunkPos chunkPos, @NotNull BlockPos pivot) {
        try (FrostyardGenerationProtection.Scope ignored = FrostyardGenerationProtection.allowFrostyardWrites(level)) {
            super.postProcess(level, structureManager, generator, random, bounds, chunkPos, pivot);
            if (this.central && bounds.isInside(this.arenaCenter)) {
                this.spawnBossOnce(level);
            }
        }
    }

    private synchronized void spawnBossOnce(WorldGenLevel level) {
        if (this.bossSpawned) {
            return;
        }
        if (this.template.getSize().getY() != FrostyardLayout.SIZE_Y) {
            return;
        }
        BlockPos spawnPos = this.arenaCenter;
        if (!hasBossSpawnSpace(level, spawnPos)) {
            return;
        }
        IceHermitEntity boss = ModEntityTypes.ICE_HERMIT.get().create(level.getLevel());
        if (boss == null) {
            return;
        }
        boss.setPersistenceRequired();
        boss.moveTo(spawnPos.getX() + 0.5D, spawnPos.getY(),
                spawnPos.getZ() + 0.5D, 0.0F, 0.0F);
        boss.finalizeSpawn(level, level.getCurrentDifficultyAt(spawnPos),
                MobSpawnType.STRUCTURE, null);
        boss.setArenaCenter(this.arenaCenter);
        boss.setArenaRotation(this.placeSettings.getRotation());
        this.bossUuid = boss.getUUID();
        this.bossSpawned = true;
        level.addFreshEntity(boss);
    }

    /** 原作判定：脚下一格非空气、脚位与头位两格空气。 */
    static boolean hasBossSpawnSpace(BlockGetter level, BlockPos pos) {
        return !level.getBlockState(pos.below()).isAir()
                && level.getBlockState(pos).isAir()
                && level.getBlockState(pos.above()).isAir();
    }

    @Override
    protected void handleDataMarker(@NotNull String marker, @NotNull BlockPos position,
                                    @NotNull ServerLevelAccessor level, @NotNull RandomSource random,
                                    @NotNull BoundingBox bounds) {
    }

    /** 原作 {@code move}：结构片段整体平移时同步竞技场中心。 */
    @Override
    public void move(int x, int y, int z) {
        super.move(x, y, z);
        this.arenaCenter = this.arenaCenter.offset(x, y, z);
    }

    /** 原作 {@code protectsGenerationAt}：该位置是否被本切片的模板方块占用。 */
    public boolean protectsGenerationAt(BlockPos pos) {
        BoundingBox box = this.getBoundingBox();
        if (!box.isInside(pos)) {
            return false;
        }
        BitSet occupied = this.protectedBlocks;
        if (occupied == null) {
            occupied = this.initializeProtectedBlocks();
        }
        return occupied.get(protectionIndex(pos, box));
    }

    private synchronized BitSet initializeProtectedBlocks() {
        if (this.protectedBlocks != null) {
            return this.protectedBlocks;
        }
        BoundingBox box = this.getBoundingBox();
        BitSet occupied = new BitSet(box.getXSpan() * box.getYSpan() * box.getZSpan());
        for (StructureTemplate.Palette palette : ((StructureTemplatePalettesAccessor) this.template).revelation$palettes()) {
            for (StructureTemplate.StructureBlockInfo block : palette.blocks()) {
                if (block.state().is(Blocks.STRUCTURE_VOID) || block.state().is(Blocks.JIGSAW)) {
                    continue;
                }
                BlockPos worldPos = StructureTemplate.calculateRelativePosition(this.placeSettings, block.pos())
                        .offset(this.templatePosition);
                if (!box.isInside(worldPos)) {
                    continue;
                }
                occupied.set(protectionIndex(worldPos, box));
            }
        }
        this.protectedBlocks = occupied;
        return occupied;
    }

    private static int protectionIndex(BlockPos pos, BoundingBox box) {
        return ((pos.getY() - box.minY()) * box.getZSpan() + pos.getZ() - box.minZ()) * box.getXSpan()
                + pos.getX() - box.minX();
    }
}

