package com.goetyrevelation.compat.tetra;

import com.goetyrevelation.RevelationLegacyItems;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import se.mickelus.tetra.toolaction.ToolAction;

/**
 * 黑暗锭锻造锤的强化材料序列（原作 revelationfix 的 {@code DarkIngotHammerContext}）。
 * <p>
 * 玩家需要在副手按顺序放入下列物品，并用模块化双头锤敲击锻造锤底座：
 * 青金石原石 → 绿宝石原石 → 钻石原石 → 紫水晶原石 → 下界之星 → 寂静之星 → 暗金属块。
 * 第 7 次强化完成后锻造锤进入「黑暗锭」状态。
 */
public final class DarkIngotHammerContext {

    /** 完成黑暗锭强化所需的次数。 */
    public static final int DARK_INGOT_THRESHOLD = 7;

    /**
     * Tetra 6.x 中模块化锤头（basic_hammer）声明的工具动作名。
     * <p>
     * 原作 1.20.1 的 Tetra 3.x 把锤头动作注册为 {@code hammer}；移植到 1.21.1 的
     * Tetra 6.x 后改名为 {@code hammer_dig}，因此判定“手持锤子”时必须同时接受两者。
     */
    public static final ToolAction HAMMER_DIG = ToolAction.get("hammer_dig");

    private static List<Item> improveNeeds;

    private DarkIngotHammerContext() {
    }

    /**
     * 返回物品在强化序列中的下标；不在序列中时返回 {@code -1}。
     */
    public static int indexOf(Item item) {
        if (item == Items.AIR) {
            return -1;
        }
        return improveNeeds().indexOf(item);
    }

    private static List<Item> improveNeeds() {
        List<Item> cached = improveNeeds;
        if (cached == null) {
            cached = List.of(
                    item("tetra", "pristine_lapis"),
                    item("tetra", "pristine_emerald"),
                    item("tetra", "pristine_diamond"),
                    item("tetra", "pristine_amethyst"),
                    Items.NETHER_STAR,
                    RevelationLegacyItems.QUIETUS_STAR.get(),
                    item("goety", "dark_metal_block"));
            improveNeeds = cached;
        }
        return cached;
    }

    private static Item item(String namespace, String path) {
        return BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(namespace, path));
    }
}
