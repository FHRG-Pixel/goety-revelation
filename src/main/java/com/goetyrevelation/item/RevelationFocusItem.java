package com.goetyrevelation.item;

import com.Polarice3.Goety.common.items.magic.MagicFocus;
import com.goetyrevelation.item.spell.RevelationSpell;

/**
 * 末影启示法器（原作 revelation_focus）：下界专家级法术聚晶，
 * 持续施法生成炼狱结界，灼烧禁锢周围敌人并大幅减伤。
 */
public class RevelationFocusItem extends MagicFocus {

    public RevelationFocusItem() {
        super(new RevelationSpell());
    }
}
