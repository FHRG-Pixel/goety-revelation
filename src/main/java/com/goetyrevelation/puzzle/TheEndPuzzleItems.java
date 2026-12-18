package com.goetyrevelation.puzzle;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/**
 * 天启七印的全部谜题条目（原作 {@code TheEndPuzzleItems}）。
 * <p>
 * 原作共有 60 条跨模组条目；本移植版保留完整列表，未安装模组的条目在 {@link #bake()} 时自动禁用，
 * 因此实际参与抽取的条目取决于整合包安装的模组。
 */
public final class TheEndPuzzleItems {

    /** 全部谜题条目（索引即 hint 的 lang key 编号）。 */
    public static final List<Puzzle> ALL = new ArrayList<>();
    /** 可用谜题条目：物品 → 条目。 */
    public static final Map<Item, Puzzle> puzzleItems = new LinkedHashMap<>();
    /** 可用谜题条目：物品 → 索引。 */
    public static final Map<Item, Integer> puzzleItems2 = new LinkedHashMap<>();
    /** 索引 → 条目（包含 unavailable 项，供 hint 查询）。 */
    public static final Map<Integer, Puzzle> index2Puzzles = new LinkedHashMap<>();
    /** 原版物品池（用于抽取「终末合成物」）。 */
    public static List<Item> vanillaItems;

    private static boolean baked;

    static {
        add("minecraft:chorus_flower", 0);
        add("goety:blazing_horn", 1);
        add("goety:shadow_essence", 2);
        add("goety:withered_manuscript", 3);
        add("minecraft:sniffer_egg", 4);
        add("minecraft:totem_of_undying", 5);
        add("goety:philosophers_stone", 6);
        add("minecraft:end_stone", 7);
        add("goety:night_beacon", 8);
        add("goety:pithos", 9);
        add("minecraft:echo_shard", 10);
        add("minecraft:bed", 11);
        add("goety:arca", 12);
        add("goety:animation_core", 13);
        add("minecraft:glow_lichen", 14);
        add("goety:totem_of_souls", 15);
        add("minecraft:beacon", 16);
        add("goety:howling_soul", 17);
        add("goety:forbidden_piece", 18);
        add("minecraft:end_crystal", 19);
        add("minecraft:bone", 20);
        add("minecraft:iron_ingot", 21);
        add("minecraft:red_flower", 22);
        add("goety:shriek_obelisk", 23);
        add("goety:animator", 24);
        add("goety:ectoplasm", 25);
        add("minecraft:deepslate_emerald_ore", 26);
        add("goety:tunnel_focus", 27);
        add("goety:black_book", 28);
        add("goety:infernal_tome", 29);
        add("goety:raging_matter", 30);
        add("minecraft:deadbush", 31);
        add("minecraft:recovery_compass", 32);
        add("irons_spellbooks:tarnished_helmet", 33);
        add("irons_spellbooks:gold_crown", 34);
        add("irons_spellbooks:permafrost_shard", 35);
        add("irons_spellbooks:invisibility_ring", 36);
        add("irons_spellbooks:arcane_debris", 37);
        add("irons_spellbooks:ruined_book", 38);
        add("cataclysm:ignitium_block", 39);
        add("cataclysm:aptrgangr_head", 40);
        add("cataclysm:void_lantern_block", 41);
        add("alexsmobs:bear_dust", 42);
        add("alexscaves:ominous_catalyst", 43);
        add("ars_nouveau:wilden_tribute", 44);
        add("aquamirae:rune_of_the_storm", 45);
        add("enigmaticlegacyplus:the_infinitum", 46);
        add("enigmaticlegacyplus:the_cube", 47);
        add("enigmaticlegacyplus:cosmic_cake", 48);
        add("enigmaticlegacyplus:evil_ingot", 49);
        add("enigmaticaddons:evil_dagger", 50);
        add("twilightforest:twilight_sapling", 51);
        add("twilightforest:magic_beans", 52);
        add("iceandfire:cannoli", 53);
        add("jerotesvillage:bright_land_heart", 54);
        add("fantasy_ending:uom_spawn_egg", 55);
        add("l2complements:void_eye", 56);
        add("alexsmobs:novelty_hat", 57);
        add("alexscaves:game_controller", 58);
        add("create:schematicannon", 59);
    }

    private TheEndPuzzleItems() {
    }

    private static void add(String id, int index) {
        ALL.add(new Puzzle(id, index));
    }

    /**
     * 重新构建可用物品索引。服务端启动与客户端收到同步包时各调用一次。
     */
    public static void bake() {
        puzzleItems.clear();
        puzzleItems2.clear();
        for (Puzzle puzzle : ALL) {
            Item item = puzzle.item();
            if (item == null || item == Items.AIR) {
                continue;
            }
            puzzleItems.put(item, puzzle);
            puzzleItems2.put(item, puzzle.index());
        }
        vanillaItems = null;
        baked = true;
    }

    public static boolean isBaked() {
        return baked;
    }

    /**
     * 原版物品池：排除空气与谜题物品自身。
     */
    public static List<Item> vanillaItems() {
        if (vanillaItems == null) {
            List<Item> items = new ArrayList<>();
            for (ResourceLocation id : BuiltInRegistries.ITEM.keySet()) {
                if (!id.getNamespace().equals("minecraft")) {
                    continue;
                }
                Item item = BuiltInRegistries.ITEM.get(id);
                if (item == null || item == Items.AIR || item.getDefaultInstance().isEmpty()) {
                    continue;
                }
                items.add(item);
            }
            vanillaItems = items;
        }
        return vanillaItems;
    }

    public static int indexOf(Item item) {
        Integer index = puzzleItems2.get(item);
        return index == null ? -1 : index;
    }

    public static Puzzle byIndex(int index) {
        return index2Puzzles.get(index);
    }
}
