package com.goetyrevelation.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryType;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctions;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/**
 * 从指定方块标签里等概率挑选一种方块，产出它的物品形态。
 * <p>
 * 等价于原作 revelationfix 的 {@code random_block_tag_item}，
 * 用于教会宝箱随机给出一种幽影系方块。标签内的方块会先按物品去重，
 * 再用水塘抽样（reservoir sampling）选一个，保证每种物品概率相同。
 */
public class RandomBlockTagItemEntry extends LootPoolSingletonContainer {

    public static final MapCodec<RandomBlockTagItemEntry> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.INT.optionalFieldOf("weight", LootPoolSingletonContainer.DEFAULT_WEIGHT)
                            .forGetter((RandomBlockTagItemEntry entry) -> entry.weight),
                    Codec.INT.optionalFieldOf("quality", LootPoolSingletonContainer.DEFAULT_QUALITY)
                            .forGetter((RandomBlockTagItemEntry entry) -> entry.quality),
                    LootItemCondition.DIRECT_CODEC.listOf().optionalFieldOf("conditions", List.of())
                            .forGetter((RandomBlockTagItemEntry entry) -> entry.conditions),
                    LootItemFunctions.ROOT_CODEC.listOf().optionalFieldOf("functions", List.of())
                            .forGetter((RandomBlockTagItemEntry entry) -> entry.functions),
                    ResourceLocation.CODEC.fieldOf("tag")
                            .forGetter((RandomBlockTagItemEntry entry) -> entry.tag.location())
            ).apply(instance, RandomBlockTagItemEntry::new));

    private final TagKey<Block> tag;

    private RandomBlockTagItemEntry(int weight, int quality, List<LootItemCondition> conditions,
            List<LootItemFunction> functions, ResourceLocation tag) {
        super(weight, quality, conditions, functions);
        this.tag = TagKey.create(Registries.BLOCK, tag);
    }

    @Override
    public LootPoolEntryType getType() {
        return ModLootEntries.RANDOM_BLOCK_TAG_ITEM.get();
    }

    @Override
    protected void createItemStack(Consumer<ItemStack> output, LootContext context) {
        HolderSet.Named<Block> blocks = context.getLevel().registryAccess()
                .lookupOrThrow(Registries.BLOCK)
                .get(this.tag)
                .orElse(null);
        if (blocks == null) {
            return;
        }
        java.util.Set<Item> seen = new java.util.HashSet<>();
        Item selected = null;
        for (Holder<Block> holder : blocks) {
            Item item = holder.value().asItem();
            if (item == Items.AIR || !seen.add(item)
                    || context.getRandom().nextInt(seen.size()) != 0) {
                continue;
            }
            selected = item;
        }
        if (selected != null) {
            output.accept(new ItemStack(selected));
        }
    }
}
