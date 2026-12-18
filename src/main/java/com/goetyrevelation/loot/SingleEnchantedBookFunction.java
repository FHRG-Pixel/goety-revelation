package com.goetyrevelation.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/**
 * 把一本普通书替换成只附带一条随机附魔的附魔书。
 * <p>
 * 等价于原作 revelationfix 的 {@code single_enchanted_book}：等概率抽一个附魔，
 * 等级在 1 到该附魔的最大等级之间随机。1.21 的附魔改为数据驱动，
 * 候选列表从 {@link Registries#ENCHANTMENT} 动态读取。
 */
public class SingleEnchantedBookFunction extends LootItemConditionalFunction {

    public static final MapCodec<SingleEnchantedBookFunction> CODEC =
            RecordCodecBuilder.mapCodec(instance ->
                    commonFields(instance).apply(instance, SingleEnchantedBookFunction::new));

    private SingleEnchantedBookFunction(List<LootItemCondition> conditions) {
        super(conditions);
    }

    @Override
    public LootItemFunctionType<SingleEnchantedBookFunction> getType() {
        return ModLootEntries.SINGLE_ENCHANTED_BOOK.get();
    }

    @Override
    protected ItemStack run(ItemStack stack, LootContext context) {
        if (!stack.is(Items.BOOK)) {
            return stack;
        }
        HolderLookup.RegistryLookup<Enchantment> registry = context.getLevel().registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT);
        List<Holder.Reference<Enchantment>> candidates = registry.listElements()
                .filter(holder -> holder.value().getMaxLevel() >= 1)
                .toList();
        if (candidates.isEmpty()) {
            return ItemStack.EMPTY;
        }
        Holder<Enchantment> selected = candidates.get(context.getRandom().nextInt(candidates.size()));
        int level = Mth.nextInt(context.getRandom(), 1,
                Math.max(1, selected.value().getMaxLevel()));
        ItemStack book = new ItemStack(Items.ENCHANTED_BOOK);
        EnchantmentHelper.updateEnchantments(book, mutable -> mutable.set(selected, level));
        return book;
    }
}
