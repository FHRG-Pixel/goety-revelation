package com.goetyrevelation.puzzle;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.goetyrevelation.RevelationLegacyItems;
import com.goetyrevelation.item.MysteryFragmentItem;
import java.util.stream.Stream;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;

/**
 * 指定外观的神秘碎片原料（原作 revelationfix 的 {@code MysteryFragmentIngredient}）。
 * <p>
 * 仪式配方里写作 {@code {"type": "goety_revelation:mystery_fragment", "fragment": N}}，
 * 只接受外观变体为 N（0~3）的神秘碎片，用于终末之环仪式分别校验四枚封印碎片。
 */
public class MysteryFragmentIngredient implements ICustomIngredient {

    public static final MapCodec<MysteryFragmentIngredient> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.INT.fieldOf("fragment").forGetter(MysteryFragmentIngredient::getFragment)
            ).apply(instance, MysteryFragmentIngredient::new));

    public static final IngredientType<MysteryFragmentIngredient> TYPE = new IngredientType<>(CODEC);

    private final int fragment;

    public MysteryFragmentIngredient(int fragment) {
        this.fragment = fragment;
    }

    public int getFragment() {
        return this.fragment;
    }

    @Override
    public boolean test(ItemStack stack) {
        return !stack.isEmpty()
                && stack.is(RevelationLegacyItems.MYSTERY_FRAGMENT.get())
                && MysteryFragmentItem.getVariant(stack) == this.fragment;
    }

    @Override
    public Stream<ItemStack> getItems() {
        ItemStack stack = new ItemStack(RevelationLegacyItems.MYSTERY_FRAGMENT.get());
        MysteryFragmentItem.setVariant(stack, this.fragment);
        return Stream.of(stack);
    }

    @Override
    public boolean isSimple() {
        // 变体由数据组件区分，不能按物品种类合并
        return false;
    }

    @Override
    public IngredientType<?> getType() {
        return TYPE;
    }

    /** 判断某个原料是否为指定变体的神秘碎片原料。 */
    public static boolean isMysteryFragmentIngredient(Ingredient ingredient) {
        return ingredient.isCustom()
                && ingredient.getCustomIngredient() instanceof MysteryFragmentIngredient;
    }
}
