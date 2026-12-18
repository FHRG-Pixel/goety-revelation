package com.goetyrevelation.loot;

import com.goetyrevelation.GoetyRevelation;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryType;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 自定义战利品条目与函数类型注册。
 */
public final class ModLootEntries {

    public static final DeferredRegister<LootPoolEntryType> ENTRIES =
            DeferredRegister.create(Registries.LOOT_POOL_ENTRY_TYPE, GoetyRevelation.DATA_NAMESPACE);

    public static final DeferredRegister<LootItemFunctionType<?>> FUNCTIONS =
            DeferredRegister.create(Registries.LOOT_FUNCTION_TYPE, GoetyRevelation.DATA_NAMESPACE);

    /** 从给定物品列表中随机挑选若干个不重复的物品（等价于原作 revelationfix:distinct_items）。 */
    public static final DeferredHolder<LootPoolEntryType, LootPoolEntryType> DISTINCT_ITEMS =
            ENTRIES.register("distinct_items", () -> new LootPoolEntryType(DistinctItemsEntry.CODEC));

    /** 从方块标签中随机挑一种方块产出（等价于原作 revelationfix:random_block_tag_item）。 */
    public static final DeferredHolder<LootPoolEntryType, LootPoolEntryType> RANDOM_BLOCK_TAG_ITEM =
            ENTRIES.register("random_block_tag_item",
                    () -> new LootPoolEntryType(RandomBlockTagItemEntry.CODEC));

    /** 把书替换成单附魔附魔书（等价于原作 revelationfix:single_enchanted_book）。 */
    public static final DeferredHolder<LootItemFunctionType<?>, LootItemFunctionType<SingleEnchantedBookFunction>> SINGLE_ENCHANTED_BOOK =
            FUNCTIONS.register("single_enchanted_book",
                    () -> new LootItemFunctionType<>(SingleEnchantedBookFunction.CODEC));

    private ModLootEntries() {
    }
}
