package com.goetyrevelation.compat.jei;

import com.Polarice3.Goety.api.ritual.IRitualType;
import com.Polarice3.Goety.api.ritual.RitualType;
import com.Polarice3.Goety.common.crafting.ModRecipeSerializer;
import com.Polarice3.Goety.common.crafting.RitualRecipe;
import com.Polarice3.Goety.compat.jei.JeiRecipeTypes;
import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.api.item.IJEIInvisibleRitualResult;
import com.goetyrevelation.util.ATAHelper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * JEI 集成：隐藏标记了 {@link IJEIInvisibleRitualResult} 的仪式产物。
 * <p>
 * 对应原作 revelationfix 的 {@code ModRitualCategoryMixin} 行为——终末之环只能通过终末仪式获得，
 * 不应出现在 JEI 的物品列表与仪式配方页中。原作在每次渲染配方时检查是否佩戴终末之环，
 * 因此这里是可逆的：佩戴终末之环时把物品与配方重新加回 JEI，摘下后再隐藏。
 * <p>
 * 该文件仅在构建时能找到 JEI jar 的情况下参与编译（见 build.gradle），未安装 JEI 时不会有任何影响。
 */
@JeiPlugin
public class RevelationJeiPlugin implements IModPlugin {

    private static final ResourceLocation UID =
            ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "jei_plugin");
    /** 黑暗锭锻造锤信息页；仅在 Tetra 存在时注册。 */
    private static final RecipeType<TetraDarkIngotHammerInfoRecipe> DARK_INGOT_HAMMER =
            RecipeType.create(GoetyRevelation.DATA_NAMESPACE, "dark_ingot_hammer",
                    TetraDarkIngotHammerInfoRecipe.class);
    private static final ResourceLocation HAMMER_ICON_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            "jei", "textures/jei/atlas/gui/icons/dark_ingot_hammer.png");

    private IJeiRuntime runtime;
    private ClientLevel trackedLevel;
    private boolean itemsHidden;
    private boolean recipesHidden;
    private final List<ItemStack> hiddenItems = new ArrayList<>();
    private final Map<RecipeType<RitualRecipe>, List<RitualRecipe>> hiddenRecipes = new HashMap<>();

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    /**
     * 黑暗锭锻造锤信息页只在 JEI + Tetra 同时存在时注册；
     * 未装 Tetra 时直接返回，不会加载引用 Tetra 的分类类。
     */
    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        if (!ModList.get().isLoaded("tetra")) {
            return;
        }
        IDrawable icon = registration.getJeiHelpers().getGuiHelper()
                .drawableBuilder(HAMMER_ICON_TEXTURE, 0, 0, 16, 16)
                .setTextureSize(16, 16)
                .build();
        registration.addRecipeCategories(new TetraDarkIngotHammerRecipeCategory(
                DARK_INGOT_HAMMER, icon, registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        if (!ModList.get().isLoaded("tetra")) {
            return;
        }
        Item hammer = tetraHammer();
        if (hammer != Items.AIR) {
            registration.addRecipeCatalyst(hammer, DARK_INGOT_HAMMER);
        }
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        if (!ModList.get().isLoaded("tetra")) {
            return;
        }
        registration.addRecipes(DARK_INGOT_HAMMER, List.of(new TetraDarkIngotHammerInfoRecipe()));
        Item hammer = tetraHammer();
        if (hammer != Items.AIR) {
            registration.addItemStackInfo(new ItemStack(hammer),
                    Component.translatable(hammer.getDescriptionId() + ".guide"));
        }
    }

    private static Item tetraHammer() {
        return BuiltInRegistries.ITEM.get(
                ResourceLocation.fromNamespaceAndPath("tetra", "hammer_base"));
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        this.runtime = runtime;
        this.hiddenItems.clear();
        for (ItemStack stack : runtime.getIngredientManager().getAllItemStacks()) {
            if (stack.getItem() instanceof IJEIInvisibleRitualResult) {
                this.hiddenItems.add(stack.copy());
            }
        }
        if (!this.hiddenItems.isEmpty()) {
            runtime.getIngredientManager().removeIngredientsAtRuntime(VanillaTypes.ITEM_STACK, this.hiddenItems);
            this.itemsHidden = true;
        }
        NeoForge.EVENT_BUS.addListener(this::onClientTick);
    }

    @Override
    public void onRuntimeUnavailable() {
        this.runtime = null;
        this.trackedLevel = null;
        this.itemsHidden = false;
        this.recipesHidden = false;
        this.hiddenItems.clear();
        this.hiddenRecipes.clear();
    }

    /**
     * 配方表在进入世界后才同步完成，因此每 20 tick 检查一次；切换世界时重置配方隐藏状态。
     */
    private void onClientTick(ClientTickEvent.Post event) {
        if (runtime == null) {
            return;
        }
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        if (level != trackedLevel) {
            trackedLevel = level;
            hiddenRecipes.clear();
            recipesHidden = false;
        }
        if (level.getGameTime() % 20L != 0L) {
            return;
        }
        // 原作：佩戴终末之环时不再隐藏，方便玩家查看终末仪式
        boolean shouldHide = !ATAHelper.hasOdamane(Minecraft.getInstance().player);
        // hiddenItems 只是 onRuntimeAvailable 时刻从 JEI 物品表里筛出的快照；目标物品若不在任何
        // 创造页（showHiddenIngredients 默认关闭），快照就是空表。JEI 的增删接口
        // （ErrorUtil.checkNotEmpty）不接受空集合，空表调用会直接把客户端 tick 抛崩，
        // 因此空表时既不删也不加。非空时靠 itemsHidden 标记保证每次状态翻转只调用一次。
        if (!hiddenItems.isEmpty()) {
            if (shouldHide && !itemsHidden) {
                runtime.getIngredientManager().removeIngredientsAtRuntime(VanillaTypes.ITEM_STACK, hiddenItems);
                itemsHidden = true;
            } else if (!shouldHide && itemsHidden) {
                runtime.getIngredientManager().addIngredientsAtRuntime(VanillaTypes.ITEM_STACK, hiddenItems);
                itemsHidden = false;
            }
        }
        if (shouldHide == recipesHidden) {
            return;
        }
        if (shouldHide) {
            hideRecipes(level);
        } else {
            unhideRecipes();
        }
    }

    private void hideRecipes(ClientLevel level) {
        List<RecipeHolder<RitualRecipe>> holders =
                level.getRecipeManager().getAllRecipesFor(ModRecipeSerializer.RITUAL_TYPE.get());
        if (holders.isEmpty()) {
            // 配方尚未同步，保持未隐藏状态，下次 tick 再试
            return;
        }
        List<RitualRecipe> rituals = holders.stream().map(RecipeHolder::value).toList();
        for (IRitualType type : RitualType.getAllRitualType()) {
            List<RitualRecipe> hidden = new ArrayList<>();
            for (RitualRecipe recipe : rituals) {
                if (!recipe.getCraftType().contains(type.getName())) {
                    continue;
                }
                if (recipe.getResultItem(level.registryAccess()).getItem() instanceof IJEIInvisibleRitualResult) {
                    hidden.add(recipe);
                }
            }
            if (!hidden.isEmpty()) {
                RecipeType<RitualRecipe> recipeType = JeiRecipeTypes.getRitual(type.getName());
                runtime.getRecipeManager().hideRecipes(recipeType, hidden);
                hiddenRecipes.put(recipeType, hidden);
            }
        }
        recipesHidden = true;
    }

    private void unhideRecipes() {
        hiddenRecipes.forEach((type, recipes) -> runtime.getRecipeManager().unhideRecipes(type, recipes));
        hiddenRecipes.clear();
        recipesHidden = false;
    }
}
