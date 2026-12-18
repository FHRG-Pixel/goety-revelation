package com.goetyrevelation.mixin;

import com.Polarice3.Goety.common.blocks.entities.DarkAltarBlockEntity;
import com.Polarice3.Goety.common.crafting.RitualRecipe;
import com.Polarice3.Goety.common.ritual.CraftItemRitual;
import com.Polarice3.Goety.common.ritual.Ritual;
import com.goetyrevelation.RevelationLegacyItems;
import com.goetyrevelation.puzzle.PuzzleContext;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 仪式产物标记与 NBT 保留（原作 {@code CraftRitualMixin}）：
 * <ul>
 *   <li>te_magic 的 anchor_ritual 产出当前世界的「终末合成物」；</li>
 *   <li>四类 craftType 的谜题仪式产出带 {@code isTERitualPuzzleN} 标记的「终末启示之语」；</li>
 *   <li>原作 {@code keepingNBT} 的 9 个仪式在产物上保留激活物的实例数据
 *       （Goety 3.2.1 的 {@code RitualRecipe} 已移除该字段，这里在 finish 阶段补回）。</li>
 * </ul>
 */
@Mixin(CraftItemRitual.class)
public abstract class CraftItemRitualMixin extends Ritual {

    private static final ResourceLocation ANCHOR_RITUAL =
            ResourceLocation.fromNamespaceAndPath("goety_revelation", "anchor_ritual");
    private static final ResourceLocation CRAFT_RITUAL =
            ResourceLocation.fromNamespaceAndPath("goety", "craft");

    /** 原版 recipe JSON 中标记 {@code keepingNBT: true} 的仪式。 */
    private static final Set<ResourceLocation> KEEPING_NBT = Set.of(
            id("eternal_waystone"),
            id("spectre_boots"), id("spectre_chestplate"), id("spectre_helmet"), id("spectre_leggings"),
            id("spider_boots"), id("spider_chestplate"), id("spider_helmet"), id("spider_leggings"),
            id("spectre_darkmage_boots"), id("spectre_darkmage_chestplate"),
            id("spectre_darkmage_helmet"), id("spectre_darkmage_leggings"),
            id("spider_darkmage_boots"), id("spider_darkmage_chestplate"),
            id("spider_darkmage_helmet"), id("spider_darkmage_leggings"),
            id("irons_spellbooks/spectre_darkmage_boots"), id("irons_spellbooks/spectre_darkmage_chestplate"),
            id("irons_spellbooks/spectre_darkmage_helmet"), id("irons_spellbooks/spectre_darkmage_legging"),
            id("irons_spellbooks/spider_darkmage_boots"), id("irons_spellbooks/spider_darkmage_chestplate"),
            id("irons_spellbooks/spider_darkmage_helmet"), id("irons_spellbooks/spider_darkmage_legging"));

    protected CraftItemRitualMixin(RitualRecipe recipe) {
        super(recipe);
    }

    @Redirect(method = "finish",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;copy()Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack revelation$modifyResult(ItemStack original, Level level, BlockPos pos,
            DarkAltarBlockEntity altar, Player player, ItemStack activation) {
        RitualRecipe recipe = this.recipe;
        String craftType = recipe.getCraftType() == null ? "" : recipe.getCraftType();
        // 1.21.1 的配方 id 已移到 RecipeHolder，Goety 的 RitualRecipe.Serializer 在
        // JSON 解码与网络同步时都用 new RitualRecipe(null, ...) 构造，所以 getId() 恒为 null。
        // 唯一可靠的 id 来源是暗祭坛启动仪式时从 RecipeHolder 存下的 currentRitualRecipeId。
        ResourceLocation recipeId = altar.currentRitualRecipeId != null
                ? altar.currentRitualRecipeId : recipe.getId();
        if (ANCHOR_RITUAL.equals(recipeId) && craftType.contains("te_magic")
                && CRAFT_RITUAL.equals(recipe.getRitualType())) {
            Item craft = PuzzleContext.THE_END_CRAFT;
            if (craft != null) {
                ItemStack stack = new ItemStack(craft);
                PuzzleContext.setCraftTag(stack);
                return stack;
            }
        }
        ItemStack stack = original.copy();
        if (CRAFT_RITUAL.equals(recipe.getRitualType())
                && stack.is(RevelationLegacyItems.PUZZLE_ITEM.get())) {
            int seal = sealIndex(craftType);
            PuzzleContext.setTag(stack, seal);
        }
        if (recipeId != null && KEEPING_NBT.contains(recipeId)) {
            revelation$copyComponents(activation, stack);
        }
        return stack;
    }

    /** 把激活物的实例数据复制到仪式产物（对应原版 NBT 整体保留）。 */
    private static void revelation$copyComponents(ItemStack from, ItemStack to) {
        copyComponent(from, to, DataComponents.CUSTOM_DATA);
        copyComponent(from, to, DataComponents.CUSTOM_NAME);
        copyComponent(from, to, DataComponents.LORE);
        copyComponent(from, to, DataComponents.ENCHANTMENTS);
        copyComponent(from, to, DataComponents.REPAIR_COST);
        copyComponent(from, to, DataComponents.TRIM);
        copyComponent(from, to, DataComponents.ENCHANTMENT_GLINT_OVERRIDE);
        Integer damage = from.get(DataComponents.DAMAGE);
        if (damage != null && to.isDamageableItem()) {
            to.set(DataComponents.DAMAGE, Math.min(damage, Math.max(0, to.getMaxDamage() - 1)));
        }
    }

    private static <T> void copyComponent(ItemStack from, ItemStack to, DataComponentType<T> type) {
        T value = from.get(type);
        if (value != null) {
            to.set(type, value);
        }
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("goety_revelation", path);
    }

    private static int sealIndex(String craftType) {
        if (craftType.contains("sky")) {
            return 0;
        }
        if (craftType.contains("expert_nether")) {
            return 1;
        }
        if (craftType.contains("necroturgy")) {
            return 2;
        }
        return 3;
    }
}
