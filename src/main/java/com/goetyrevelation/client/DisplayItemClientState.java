package com.goetyrevelation.client;

import com.goetyrevelation.RevelationLegacyItems;
import com.goetyrevelation.puzzle.TheEndPuzzleItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * 展示物品的随机图标状态（原作 {@code ClientEventsHandler.randomDisplayItem}）。
 * <p>
 * {@code random_display} 每隔一段时间随机显示一件原版物品，
 * {@code puzzle_display} 随机显示一件谜题物品；实际替换发生在客户端渲染器 Mixin 中。
 */
public final class DisplayItemClientState {

    private static ItemStack randomDisplay = ItemStack.EMPTY;
    private static ItemStack randomPuzzle = ItemStack.EMPTY;
    private static long lastPickTick = -1L;

    private DisplayItemClientState() {
    }

    /** 每 20 tick 刷新一次随机图标。 */
    public static void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        long gameTime = minecraft.level.getGameTime();
        if (gameTime == lastPickTick || gameTime % 20L != 0L) {
            return;
        }
        lastPickTick = gameTime;
        List<Item> vanilla = TheEndPuzzleItems.vanillaItems();
        if (!vanilla.isEmpty()) {
            randomDisplay = new ItemStack(vanilla.get(minecraft.level.random.nextInt(vanilla.size())));
        }
        if (!TheEndPuzzleItems.isBaked()) {
            TheEndPuzzleItems.bake();
        }
        List<Item> puzzles = new ArrayList<>(TheEndPuzzleItems.puzzleItems.keySet());
        if (!puzzles.isEmpty()) {
            randomPuzzle = new ItemStack(puzzles.get(minecraft.level.random.nextInt(puzzles.size())));
        }
    }

    /** 渲染前替换展示物品的 ItemStack。 */
    public static ItemStack replaceForRender(ItemStack stack) {
        if (stack.isEmpty()) {
            return stack;
        }
        if (stack.is(RevelationLegacyItems.RANDOM_DISPLAY.get()) && !randomDisplay.isEmpty()) {
            return randomDisplay;
        }
        if (stack.is(RevelationLegacyItems.PUZZLE_DISPLAY.get()) && !randomPuzzle.isEmpty()) {
            return randomPuzzle;
        }
        return stack;
    }
}
