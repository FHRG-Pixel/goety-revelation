package com.goetyrevelation.item;

import com.Polarice3.Goety.common.items.magic.MagicFocus;
import com.goetyrevelation.item.spell.HereticSpell;

/**
 * 教团聚晶：向下界教团寻呼，召唤异端仆从。
 */
public class HereticFocusItem extends MagicFocus {

    public HereticFocusItem() {
        super(new HereticSpell());
    }
}
