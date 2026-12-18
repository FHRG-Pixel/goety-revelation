package com.goetyrevelation.item;

import com.Polarice3.Goety.common.items.magic.MagicFocus;
import com.goetyrevelation.item.spell.IceSpell;

/**
 * 绝对零度聚晶（原作 {@code ice_focus}）：持续施法展开冬痕领域。
 */
public class IceFocusItem extends MagicFocus {

    public IceFocusItem() {
        super(new IceSpell());
    }
}
