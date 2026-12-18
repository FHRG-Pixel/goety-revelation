package com.goetyrevelation.item;

import com.Polarice3.Goety.common.items.research.Scroll;
import com.Polarice3.Goety.common.research.Research;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

/**
 * 伊甸卷轴（原作 {@code EdenResearchScrollItem}）。
 * <p>
 * 继承 Goety 的研究卷轴，使用后会解锁 {@code eden} 研究（{@link com.Polarice3.Goety.utils.SEHelper#addResearch}）。
 * 研究名与解锁提示由 Goety 的 {@code Scroll} 基类按 {@code info.goety.research.eden} 自动生成。
 * 原作依赖 endinglib 的龙光渲染与不可破坏标记，这里以 {@code fireResistant} 与 {@code setNoRepair} 近似。
 */
public class EdenScrollItem extends Scroll {

    /** 原作 {@code ModResearches.EDEN = new Research("eden")}。 */
    public static final Research EDEN = new Research("eden");

    public EdenScrollItem() {
        super(new Item.Properties()
                .fireResistant()
                .rarity(Rarity.EPIC)
                .setNoRepair()
                .stacksTo(1), EDEN);
    }
}

