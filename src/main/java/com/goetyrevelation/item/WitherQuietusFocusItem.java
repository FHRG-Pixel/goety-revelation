package com.goetyrevelation.item;

import com.Polarice3.Goety.common.items.magic.MagicFocus;
import com.goetyrevelation.item.spell.WitherQuietusSpell;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Item;

/**
 * 凋灵静默法器：配合法杖施放寂灭光束。
 */
public class WitherQuietusFocusItem extends MagicFocus {

    public WitherQuietusFocusItem() {
        super(new WitherQuietusSpell());
    }
}
