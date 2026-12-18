package com.goetyrevelation.compat.jei;

import com.goetyrevelation.RevelationLegacyItems;
import java.util.ArrayList;
import java.util.List;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import se.mickelus.tetra.items.modular.impl.ModularDoubleHeadedItem;

/**
 * 黑暗锭锻造锤 JEI 信息页。
 * <p>
 * 移植自原作 revelationfix 的 {@code TetraDarkIngotHammerRecipeCategory}：
 * 右侧从上到下展示七种强化材料，左侧是可滚动的使用说明。
 * 该分类只在 JEI 与 Tetra 同时存在时注册，未装 Tetra 时不会被加载。
 */
public class TetraDarkIngotHammerRecipeCategory
        extends AbstractRecipeCategory<TetraDarkIngotHammerInfoRecipe> {

    private static final int RECIPE_WIDTH = 170;
    private static final int RECIPE_HEIGHT = 155;

    private final IGuiHelper guiHelper;

    public TetraDarkIngotHammerRecipeCategory(RecipeType<TetraDarkIngotHammerInfoRecipe> recipeType,
                                              IDrawable icon, IGuiHelper guiHelper) {
        super(recipeType,
                Component.translatable("gui.jei.category.itemInformation")
                        .append(": ")
                        .append(Component.translatable("jei.goety_revelation.dark_ingot_hammer.title")),
                icon, RECIPE_WIDTH, RECIPE_HEIGHT);
        this.guiHelper = guiHelper;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, TetraDarkIngotHammerInfoRecipe recipe,
                          IFocusGroup focuses) {
        int xPos = 77;
        Item hammer = item("tetra", "hammer_base");
        IRecipeSlotBuilder inputSlotBuilder = builder.addInputSlot(xPos, 1).setStandardSlotBackground();
        var outputSlotBuilder = builder.addInvisibleIngredients(RecipeIngredientRole.OUTPUT);
        inputSlotBuilder.addItemLike(hammer);
        outputSlotBuilder.addItemLike(hammer);

        xPos = 146;
        int yPos = 24;
        addOutInSlot(builder, item("tetra", "pristine_lapis"), xPos, yPos);
        addOutInSlot(builder, item("tetra", "pristine_emerald"), xPos, yPos += 18);
        addOutInSlot(builder, item("tetra", "pristine_diamond"), xPos, yPos += 18);
        addOutInSlot(builder, item("tetra", "pristine_amethyst"), xPos, yPos += 18);
        addOutInSlot(builder, new ArrayList<>(ModularDoubleHeadedItem.getCreativeTabItemStacks()),
                xPos - 16 - 2 - 8, yPos - 9);
        addOutInSlot(builder, Items.NETHER_STAR, xPos, yPos += 18);
        addOutInSlot(builder, RevelationLegacyItems.QUIETUS_STAR.get(), xPos, yPos += 18);
        addOutInSlot(builder, item("goety", "dark_metal_block"), xPos, yPos += 18);
    }

    private void addOutInSlot(IRecipeLayoutBuilder builder, ItemLike item, int xPos, int yPos) {
        IRecipeSlotBuilder inputSlotBuilder = builder.addInputSlot(xPos, yPos).setStandardSlotBackground();
        var outputSlotBuilder = builder.addInvisibleIngredients(RecipeIngredientRole.OUTPUT);
        inputSlotBuilder.addItemLike(item);
        outputSlotBuilder.addItemLike(item);
    }

    private void addOutInSlot(IRecipeLayoutBuilder builder, List<ItemStack> stacks, int xPos, int yPos) {
        IRecipeSlotBuilder inputSlotBuilder = builder.addInputSlot(xPos, yPos).setStandardSlotBackground();
        var outputSlotBuilder = builder.addInvisibleIngredients(RecipeIngredientRole.OUTPUT);
        inputSlotBuilder.addItemStacks(stacks);
        outputSlotBuilder.addItemStacks(stacks);
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, TetraDarkIngotHammerInfoRecipe recipe,
                                   IFocusGroup focuses) {
        int yPos = 22;
        int height = RECIPE_HEIGHT - yPos;
        builder.addScrollBoxWidget(112, height, 0, yPos)
                .setContents(expand(Component.translatable("block.tetra.hammer_base.guide")));
        IDrawable arrow = this.guiHelper.createDrawable(
                ResourceLocation.fromNamespaceAndPath("goety", "textures/gui/jei/down_arrow.png"),
                0, 0, 13, 14);
        builder.addDrawable(arrow, 120, (int) ((yPos + 2) * 2.5D + yPos + 8.0D));
    }

    /** 按换行符拆成多行文本，避免依赖 JEI 内部工具类。 */
    private static List<FormattedText> expand(Component component) {
        List<FormattedText> lines = new ArrayList<>();
        for (String line : component.getString().split("\n")) {
            lines.add(Component.literal(line));
        }
        return lines;
    }

    private static Item item(String namespace, String path) {
        return BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(namespace, path));
    }
}
