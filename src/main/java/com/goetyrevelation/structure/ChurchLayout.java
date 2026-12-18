package com.goetyrevelation.structure;

import com.goetyrevelation.GoetyRevelation;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Rotation;

public final class ChurchLayout {

    public static final int MIN_X = -45;
    public static final int MIN_Z = -50;
    public static final int WIDTH = 91;
    public static final int HEIGHT = 111;
    public static final int DEPTH = 101;
    public static final int SLICE = 32;
    public static final int BOTTOM_Y = 90;

    private static final BlockPos[] FOOD_NORTH = {
            new BlockPos(1, 40, 21), new BlockPos(2, 40, 21), new BlockPos(3, 40, 21), new BlockPos(2, 40, 22),
            new BlockPos(3, 40, 22), new BlockPos(3, 40, 23), new BlockPos(3, 40, 24), new BlockPos(2, 41, 21),
            new BlockPos(3, 41, 21), new BlockPos(3, 41, 22)};

    private static final BlockPos[] FOOD_SOUTH = {
            new BlockPos(3, 40, 1), new BlockPos(2, 40, 2), new BlockPos(3, 40, 2), new BlockPos(1, 40, 3),
            new BlockPos(2, 40, 3), new BlockPos(3, 40, 3), new BlockPos(3, 41, 2), new BlockPos(2, 41, 3),
            new BlockPos(3, 41, 3)};

    public static boolean isFoodBarrel(ResourceLocation template, BlockPos position, BlockPos templateOrigin, Rotation rotation) {
        if (!template.getNamespace().equals(GoetyRevelation.DATA_NAMESPACE)) {
            return false;
        }
        BlockPos[] positions = switch (template.getPath()) {
            case "church/slice_2_0" -> FOOD_NORTH;
            case "church/slice_2_1" -> FOOD_SOUTH;
            default -> null;
        };
        if (positions == null) {
            return false;
        }
        BlockPos relative = position.subtract(templateOrigin);
        for (BlockPos local : positions) {
            if (local.rotate(rotation).equals(relative)) {
                return true;
            }
        }
        return false;
    }

    private ChurchLayout() {
    }
}
