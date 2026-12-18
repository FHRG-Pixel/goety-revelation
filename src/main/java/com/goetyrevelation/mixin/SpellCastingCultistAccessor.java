package com.goetyrevelation.mixin;

import com.Polarice3.Goety.common.entities.hostile.cultists.SpellCastingCultist;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** 写入 Goety 施法者的 spellTicks 字段（原作 SpellCastingCultistAccessor）。 */
@Mixin(SpellCastingCultist.class)
public interface SpellCastingCultistAccessor {

    @Accessor("spellTicks")
    void setSpellTick(int value);
}
