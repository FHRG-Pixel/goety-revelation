package com.goetyrevelation.item;

import com.Polarice3.Goety.common.items.research.Scroll;
import com.Polarice3.Goety.common.research.Research;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

/**
 * 神锻卷轴（原作 {@code GodForgingResearchScrollItem}）。
 * <p>
 * 使用后解锁 {@code lord} 研究（原作 {@code ModResearches.GOD_FORGING = new Research("lord")}）。
 * 原作还实现"使用后返还自身"，1.21.1 的物品剩余物改为数据组件，未移植该行为，物品正常消耗。
 */
public class GodForgingScrollItem extends Scroll {

    public static final Research GOD_FORGING = new Research("lord");

    public GodForgingScrollItem() {
        super(new Item.Properties()
                .fireResistant()
                .rarity(Rarity.UNCOMMON)
                .setNoRepair()
                .stacksTo(1), GOD_FORGING);
    }
}
