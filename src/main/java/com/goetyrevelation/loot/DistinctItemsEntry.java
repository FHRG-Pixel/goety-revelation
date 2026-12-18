package com.goetyrevelation.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryType;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.fml.ModList;

/**
 * 从列表中随机挑选 {@code min_count}~{@code max_count} 个<b>不重复</b>的物品。
 * <p>
 * 可选 {@code required_mod}：该 mod 未加载时本条目不产出任何物品（原作用于 goetydelight）。
 */
public class DistinctItemsEntry extends LootPoolSingletonContainer {

    public static final MapCodec<DistinctItemsEntry> CODEC = RecordCodecBuilder.mapCodec(instance ->
            singletonFields(instance).and(instance.group(
                    ResourceLocation.CODEC.listOf().fieldOf("items").forGetter(e -> e.items),
                    Codec.INT.optionalFieldOf("min_count", 1).forGetter(e -> e.minCount),
                    Codec.INT.optionalFieldOf("max_count", 1).forGetter(e -> e.maxCount),
                    Codec.STRING.optionalFieldOf("required_mod", "").forGetter(e -> e.requiredMod)
            )).apply(instance, DistinctItemsEntry::new));

    private final List<ResourceLocation> items;
    private final int minCount;
    private final int maxCount;
    private final String requiredMod;

    private DistinctItemsEntry(int weight, int quality, List<LootItemCondition> conditions,
                               List<LootItemFunction> functions, List<ResourceLocation> items,
                               int minCount, int maxCount, String requiredMod) {
        super(weight, quality, conditions, functions);
        this.items = items;
        this.minCount = minCount;
        this.maxCount = Math.max(minCount, maxCount);
        this.requiredMod = requiredMod;
    }

    @Override
    public LootPoolEntryType getType() {
        return ModLootEntries.DISTINCT_ITEMS.get();
    }

    /** 供 Java 代码构建战利品条目（绕开 JSON 的注册表快照限制）。 */
    public static class Builder extends LootPoolSingletonContainer.Builder<Builder> {

        private final List<ResourceLocation> items;
        private final int minCount;
        private final int maxCount;
        private final String requiredMod;

        public Builder(List<ResourceLocation> items, int minCount, int maxCount, String requiredMod) {
            this.items = items;
            this.minCount = minCount;
            this.maxCount = maxCount;
            this.requiredMod = requiredMod;
        }

        @Override
        protected Builder getThis() {
            return this;
        }

        @Override
        public LootPoolEntryContainer build() {
            return new DistinctItemsEntry(this.weight, this.quality, this.getConditions(), this.getFunctions(),
                    this.items, this.minCount, this.maxCount, this.requiredMod);
        }
    }

    @Override
    protected void createItemStack(Consumer<ItemStack> output, LootContext context) {
        if (!requiredMod.isEmpty() && !ModList.get().isLoaded(requiredMod)) {
            return;
        }
        List<Item> available = new ArrayList<>();
        for (ResourceLocation id : items) {
            Item item = BuiltInRegistries.ITEM.get(id);
            if (item != Items.AIR) {
                available.add(item);
            }
        }
        if (available.isEmpty()) {
            return;
        }
        int count = Math.min(available.size(),
                minCount + context.getRandom().nextInt(Math.max(1, maxCount - minCount + 1)));
        for (int i = 0; i < count; i++) {
            int pick = i + context.getRandom().nextInt(available.size() - i);
            Collections.swap(available, i, pick);
            output.accept(new ItemStack(available.get(i)));
        }
    }
}
