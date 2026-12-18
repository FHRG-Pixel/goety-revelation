package com.goetyrevelation.recipe;

import com.Polarice3.Goety.common.crafting.CursedInfuserRecipes;
import com.goetyrevelation.item.EquipmentAppearance;
import java.util.Arrays;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * 装备外观转化配方（原作 {@code revelationfix:equipment_appearance}）。
 * <p>
 * 在诅咒灌注机中把受支持的装备（冈格尼尔、瓦莱汀、天启合金四件套）
 * 切换为转化外观或还原。配方本身不消耗物品，只改写
 * {@code goety_revelation:transformed} 组件。
 */
public final class EquipmentAppearanceRecipe extends CursedInfuserRecipes {

    public static final ResourceLocation DEFAULT_ID =
            ResourceLocation.fromNamespaceAndPath("goety_revelation", "equipment_appearance");

    private final Ingredient input;
    private final Ingredient displayIngredient;
    private final boolean transformed;
    private final int time;

    public EquipmentAppearanceRecipe(ResourceLocation id, Ingredient input, boolean transformed, int time) {
        super(id, "", input, displayResult(input, transformed), 0.0F, time, false);
        this.input = input;
        this.transformed = transformed;
        this.time = time;
        this.displayIngredient = Ingredient.of(Arrays.stream(input.getItems())
                .map(stack -> EquipmentAppearance.copyWithState(stack, !transformed)));
    }

    private static ItemStack displayResult(Ingredient input, boolean transformed) {
        ItemStack[] stacks = input.getItems();
        if (stacks.length != 1 || !EquipmentAppearance.supports(stacks[0])) {
            throw new IllegalArgumentException("Equipment appearance requires one supported equipment item");
        }
        return EquipmentAppearance.copyWithState(stacks[0], transformed);
    }

    public Ingredient input() {
        return this.input;
    }

    public boolean transformed() {
        return this.transformed;
    }

    public int cookingTime() {
        return this.time;
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        ItemStack stack = input.item();
        return this.input.test(stack)
                && EquipmentAppearance.supports(stack)
                && EquipmentAppearance.isTransformed(stack) != this.transformed;
    }

    @Override
    public ItemStack assemble(SingleRecipeInput input, HolderLookup.Provider provider) {
        return EquipmentAppearance.copyWithState(input.item(), this.transformed);
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return NonNullList.of(Ingredient.EMPTY, this.displayIngredient);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.EQUIPMENT_APPEARANCE.get();
    }
}
