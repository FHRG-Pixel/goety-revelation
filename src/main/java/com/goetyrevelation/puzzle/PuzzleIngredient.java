package com.goetyrevelation.puzzle;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.stream.Stream;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;

/**
 * 天启七印的封印物品原料（原作 revelationfix 的 {@code PuzzleIngredient}）。
 * <p>
 * 仪式配方里写作 {@code {"type": "goety_revelation:puzzle", "puzzle": N}}，
 * 只接受本世界为第 N 枚封印抽取到的物品（即 {@link PuzzleContext} 中记录的四件谜题物品），
 * 与谜面提示一一对应。因此四个神秘碎片配方虽然都用 {@code te_magic} 仪式，
 * 但各自只匹配自己的封印物品。
 */
public class PuzzleIngredient implements ICustomIngredient {

    public static final MapCodec<PuzzleIngredient> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.INT.fieldOf("puzzle").forGetter(PuzzleIngredient::getIndex)
            ).apply(instance, PuzzleIngredient::new));

    public static final IngredientType<PuzzleIngredient> TYPE = new IngredientType<>(CODEC);

    private final int index;

    public PuzzleIngredient(int index) {
        this.index = index;
    }

    public int getIndex() {
        return this.index;
    }

    @Override
    public boolean test(ItemStack stack) {
        Item seal = PuzzleContext.get(this.index);
        return seal != null && !stack.isEmpty() && stack.is(seal);
    }

    @Override
    public Stream<ItemStack> getItems() {
        Item seal = PuzzleContext.get(this.index);
        return seal == null ? Stream.empty() : Stream.of(new ItemStack(seal));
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

    /** 判断某个原料是否为封印原料（供仪式保留逻辑使用）。 */
    public static boolean isPuzzleIngredient(Ingredient ingredient) {
        return ingredient.isCustom() && ingredient.getCustomIngredient() instanceof PuzzleIngredient;
    }
}
