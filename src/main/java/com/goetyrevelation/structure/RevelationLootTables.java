package com.goetyrevelation.structure;

import com.goetyrevelation.GoetyRevelation;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootTable;

public final class RevelationLootTables {

    public static final ResourceKey<LootTable> CHURCH_FOOD = chest("church_food");
    public static final ResourceKey<LootTable> CHURCH_FOOD_2 = chest("church_food_2");
    public static final ResourceKey<LootTable> CHURCH_MATERIALS = chest("church_materials");
    public static final ResourceKey<LootTable> CHURCH_BASTION_BRIDGE = chest("church_bastion_bridge");
    public static final ResourceKey<LootTable> CHURCH_BASTION_OTHER = chest("church_bastion_other");
    public static final ResourceKey<LootTable> CHURCH_BASTION_TREASURE = chest("church_bastion_treasure");
    public static final ResourceKey<LootTable> CHURCH_ANCIENT_CITY = chest("church_ancient_city");
    public static final ResourceKey<LootTable> CHURCH_NETHER_BRIDGE = chest("church_nether_bridge");

    private static ResourceKey<LootTable> chest(String path) {
        return ResourceKey.create(Registries.LOOT_TABLE,
                ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "chests/" + path));
    }

    private RevelationLootTables() {
    }
}
