package com.goetyrevelation.mixin;

import com.Polarice3.Goety.common.entities.hostile.cultists.SpellCastingCultist;
import net.minecraft.sounds.SoundEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** 调用 Goety 施法者的施法音效（原作 SpellCastingCultistInvoker）。 */
@Mixin(SpellCastingCultist.class)
public interface SpellCastingCultistInvoker {

    @Invoker("getCastingSoundEvent")
    SoundEvent getSound();
}
