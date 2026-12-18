package com.goetyrevelation.loot;

import com.Polarice3.Goety.utils.CuriosFinder;
import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.RevelationLegacyItems;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.LootTableLoadEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

/**
 * 战利品表相关注入。
 * <p>
 * 1.21.1 的战利品表 JSON 解析发生在模组注册表快照之前，自定义掉落条目类型无法被 JSON 引用，
 * 因此在 {@link LootTableLoadEvent} 中直接替换表内容。
 * <p>
 * 同时还原原作的「战利品注入」：往蛛母/黑曜石巨碑/废弃矿井箱子等表中追加一个引用池。
 * 原作还会注入 {@code church_food}/{@code church_food_2}，但内容全部是 Farmer's Delight /
 * Nether's Delight 物品，本移植未依赖这些 mod，故跳过。
 */
@EventBusSubscriber(modid = GoetyRevelation.MOD_ID)
public final class LootEvents {

    private static final ResourceKey<LootTable> GOETY_DELIGHT_FOOD = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "chests/church_goety_delight_food"));

    /** 目标表 → 注入表（与原作 ModLootInject 等价）。 */
    private static final Map<ResourceKey<LootTable>, ResourceKey<LootTable>> INJECTIONS = Map.of(
            tableKey("minecraft", "chests/abandoned_mineshaft"),
            tableKey(GoetyRevelation.DATA_NAMESPACE, "inject/chests/minecraft/abandoned_mineshaft"),
            tableKey("goety", "entities/brood_mother"),
            tableKey(GoetyRevelation.DATA_NAMESPACE, "inject/entities/goety/brood_mother"),
            tableKey("goety", "entities/obsidian_monolith"),
            tableKey(GoetyRevelation.DATA_NAMESPACE, "inject/entities/goety/obsidian_monolith"));

    private static final List<ResourceLocation> GOETY_DELIGHT_ITEMS = List.of(
            ResourceLocation.fromNamespaceAndPath("goetydelight", "rejected_dark_meat_soup"),
            ResourceLocation.fromNamespaceAndPath("goetydelight", "poached_nether_wart_egg"),
            ResourceLocation.fromNamespaceAndPath("goetydelight", "spider_egg_bubble_tea"),
            ResourceLocation.fromNamespaceAndPath("goetydelight", "nether_style_fried_egg_sandwich"),
            ResourceLocation.fromNamespaceAndPath("goetydelight", "cooked_shark_fin"),
            ResourceLocation.fromNamespaceAndPath("goetydelight", "cooked_bream"),
            ResourceLocation.fromNamespaceAndPath("goetydelight", "obsidian_thick_soup"),
            ResourceLocation.fromNamespaceAndPath("goetydelight", "frenzied_fungus_pop_rocks"),
            ResourceLocation.fromNamespaceAndPath("goetydelight", "poached_spider_egg"),
            ResourceLocation.fromNamespaceAndPath("goetydelight", "roast_laowang_block"),
            ResourceLocation.fromNamespaceAndPath("goetydelight", "possible_holy_representative"),
            ResourceLocation.fromNamespaceAndPath("goetydelight", "boiling_blood_brew"));

    private LootEvents() {
    }

    @SubscribeEvent
    public static void onLootTableLoad(LootTableLoadEvent event) {
        if (!event.getKey().equals(GOETY_DELIGHT_FOOD)) {
            return;
        }
        event.setTable(LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(new DistinctItemsEntry.Builder(GOETY_DELIGHT_ITEMS, 1, 4, "goetydelight")))
                .build());
    }

    /** 往原版/Goety 战利品表追加引用池（等价于原作 ModLootInject）。 */
    @SubscribeEvent
    public static void onLootTableLoadInject(LootTableLoadEvent event) {
        ResourceKey<LootTable> nested = INJECTIONS.get(event.getKey());
        if (nested == null) {
            return;
        }
        event.getTable().addPool(LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1.0F))
                .add(NestedLootTable.lootTableReference(nested))
                .name("gr_inject_pool")
                .build());
    }

    /**
     * 寂灭之星掉落：击杀凋灵时 2.5% 概率掉落；
     * 若击杀者同时佩戴亚波伦之帽与长袍，则概率提升至 6.66%。
     */
    @SubscribeEvent
    public static void onWitherDeath(LivingDeathEvent event) {
        if (event.isCanceled()) {
            return;
        }
        if (!(event.getEntity() instanceof WitherBoss wither) || wither.level().isClientSide()) {
            return;
        }
        float chance = 0.025F;
        if (event.getSource().getEntity() instanceof LivingEntity killer
                && CuriosFinder.hasCurio(killer, RevelationLegacyItems.APOLLYON_HAT.get())
                && CuriosFinder.hasCurio(killer, RevelationLegacyItems.APOLLYON_ROBE.get())) {
            chance = 0.0666F;
        }
        if (wither.getRandom().nextFloat() < chance) {
            wither.spawnAtLocation(new ItemStack(RevelationLegacyItems.QUIETUS_STAR.get()));
        }
    }

    private static ResourceKey<LootTable> tableKey(String namespace, String path) {
        return ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath(namespace, path));
    }
}
