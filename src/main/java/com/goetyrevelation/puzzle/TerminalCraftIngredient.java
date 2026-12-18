package com.goetyrevelation.puzzle;

import com.goetyrevelation.item.DisplayItem;
import com.mojang.serialization.MapCodec;
import java.util.stream.Stream;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;

/**
 * 终末合成物原料（原作 revelationfix 的 {@code TheEndCraftingIngredient}）。
 * <p>
 * 仪式配方里写作 {@code {"type": "goety_revelation:te_craft"}}，
 * 只接受本世界的终末合成物（带 {@code isTERitualCraft} 标记的随机原版物品），
 * 或任意谜题展示物品。用于 {@code eternal_watch} 的激活物。
 */
public class TerminalCraftIngredient implements ICustomIngredient {

    public static final MapCodec<TerminalCraftIngredient> CODEC =
            MapCodec.unit(new TerminalCraftIngredient());

    public static final IngredientType<TerminalCraftIngredient> TYPE = new IngredientType<>(CODEC);

    @Override
    public boolean test(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        Item craft = PuzzleContext.THE_END_CRAFT;
        if (craft != null && stack.is(craft) && PuzzleContext.isCraftTagged(stack)) {
            return true;
        }
        return stack.getItem() instanceof DisplayItem;
    }

    @Override
    public Stream<ItemStack> getItems() {
        Item craft = PuzzleContext.THE_END_CRAFT;
        return craft == null ? Stream.empty() : Stream.of(new ItemStack(craft));
    }

    @Override
    public boolean isSimple() {
        // 依赖世界上下文，不能作为普通原料参与合成优化
        return false;
    }

    @Override
    public IngredientType<?> getType() {
        return TYPE;
    }

    /** 判断某个原料是否为终末合成物原料（供仪式保留逻辑使用）。 */
    public static boolean isTerminalCraftIngredient(Ingredient ingredient) {
        return ingredient.isCustom() && ingredient.getCustomIngredient() instanceof TerminalCraftIngredient;
    }
}
