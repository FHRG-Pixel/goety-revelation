package com.goetyrevelation.puzzle;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/**
 * 当前世界抽取到的四个谜题物品与「终末合成物」（原作 {@code TheEndRitualItemContext}）。
 * <p>
 * 服务端在世界启动时写入，并通过 {@code TheEndPuzzlePayload} 同步到客户端，
 * 供 tooltip 与拉弓演出读取。
 */
public final class PuzzleContext {

    public static final String TAG_1 = "isTERitualPuzzle1";
    public static final String TAG_2 = "isTERitualPuzzle2";
    public static final String TAG_3 = "isTERitualPuzzle3";
    public static final String TAG_4 = "isTERitualPuzzle4";
    public static final String TAG_CRAFT = "isTERitualCraft";

    public static Item PUZZLE1;
    public static Item PUZZLE2;
    public static Item PUZZLE3;
    public static Item PUZZLE4;
    public static Item THE_END_CRAFT;

    private PuzzleContext() {
    }

    public static void set(Item puzzle1, Item puzzle2, Item puzzle3, Item puzzle4, Item craft) {
        PUZZLE1 = puzzle1;
        PUZZLE2 = puzzle2;
        PUZZLE3 = puzzle3;
        PUZZLE4 = puzzle4;
        THE_END_CRAFT = craft;
    }

    public static void reset() {
        PUZZLE1 = null;
        PUZZLE2 = null;
        PUZZLE3 = null;
        PUZZLE4 = null;
        THE_END_CRAFT = null;
    }

    public static Item get(int index) {
        return switch (index) {
            case 0 -> PUZZLE1;
            case 1 -> PUZZLE2;
            case 2 -> PUZZLE3;
            case 3 -> PUZZLE4;
            default -> null;
        };
    }

    public static boolean isReady() {
        return PUZZLE1 != null && PUZZLE2 != null && PUZZLE3 != null && PUZZLE4 != null;
    }

    /** 谜题物品堆上是否带有第 {@code index} 枚印章的标记。 */
    public static boolean hasTag(ItemStack stack, int index) {
        if (stack.isEmpty()) {
            return false;
        }
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) {
            return false;
        }
        CompoundTag tag = data.copyTag();
        return tag.getBoolean(tagName(index));
    }

    /** 为谜题物品堆写入第 {@code index} 枚印章的标记。 */
    public static void setTag(ItemStack stack, int index) {
        CustomData data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        CompoundTag tag = data.copyTag();
        tag.putBoolean(tagName(index), true);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    /** 是否为带有「终末合成物」标记的物品堆。 */
    public static boolean isCraftTagged(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) {
            return false;
        }
        return data.copyTag().getBoolean(TAG_CRAFT);
    }

    /** 为物品堆写入「终末合成物」标记。 */
    public static void setCraftTag(ItemStack stack) {
        CustomData data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        CompoundTag tag = data.copyTag();
        tag.putBoolean(TAG_CRAFT, true);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    /** 读取物品堆上的印章序号（0-3），没有则返回 -1。 */
    public static int tagIndex(ItemStack stack) {
        for (int i = 0; i < 4; i++) {
            if (hasTag(stack, i)) {
                return i;
            }
        }
        return -1;
    }

    public static String tagName(int index) {
        return switch (index) {
            case 0 -> TAG_1;
            case 1 -> TAG_2;
            case 2 -> TAG_3;
            case 3 -> TAG_4;
            default -> "";
        };
    }
}
