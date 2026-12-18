package com.goetyrevelation.structure;

import com.goetyrevelation.GoetyRevelation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

/**
 * 霜原（Frostyard）结构的布局常量与切片拼装。
 * 移植自原作 RevelationFix 4.8 的 {@code FrostyardLayout}：
 * 6x6 个 32x32 模板切片拼成 189x102x190 的冰霜竞技场。
 */
public final class FrostyardLayout {

    public static final int MIN_X = -94;
    public static final int MIN_Y = -51;
    public static final int MIN_Z = -95;
    public static final int SIZE_X = 189;
    public static final int SIZE_Y = 102;
    public static final int SIZE_Z = 190;
    public static final int SLICE_WIDTH = 32;
    /** 竞技场中心相对蓝图原点的 Y 偏移（-51 + 27）。 */
    public static final int CENTER_Y_OFFSET = 27;

    private FrostyardLayout() {
    }

    /** 以竞技场中心为基准，把蓝图坐标转换为世界坐标。 */
    public static BlockPos fromBlueprint(BlockPos arenaCenter, Rotation rotation, BlockPos blueprintPos) {
        return arenaCenter.offset(blueprintPos.offset(0, CENTER_Y_OFFSET, 0).rotate(rotation));
    }

    public static void addPieces(StructureTemplateManager manager, BlockPos center, Rotation rotation,
                                 StructurePiecesBuilder builder) {
        for (int x = 0; x < SIZE_X; x += SLICE_WIDTH) {
            for (int z = 0; z < SIZE_Z; z += SLICE_WIDTH) {
                ResourceLocation template = ResourceLocation.fromNamespaceAndPath(
                        GoetyRevelation.DATA_NAMESPACE,
                        "frostyard/slice_" + x / SLICE_WIDTH + "_" + z / SLICE_WIDTH);
                BlockPos position = fromBlueprint(center, rotation,
                        new BlockPos(MIN_X + x, MIN_Y, MIN_Z + z));
                boolean central = x <= 94 && 94 < x + SLICE_WIDTH && z <= 95 && 95 < z + SLICE_WIDTH;
                builder.addPiece(new FrostyardPiece(manager, template, position, rotation, center, central));
            }
        }
    }
}
