package com.goetyrevelation.potion;

import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.effect.ModEffects;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.Potion;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 反制法术药水（等价于原作 revelationfix 的 counterspell/long/strong 三种药水）。
 */
public final class ModPotions {

    public static final DeferredRegister<Potion> POTIONS =
            DeferredRegister.create(Registries.POTION, GoetyRevelation.DATA_NAMESPACE);

    /** 反制法术（45 秒） */
    public static final DeferredHolder<Potion, Potion> COUNTERSPELL = POTIONS.register(
            "counterspell", () -> new Potion(new MobEffectInstance(ModEffects.COUNTERSPELL, 900)));
    /** 长效反制法术（2 分钟） */
    public static final DeferredHolder<Potion, Potion> LONG_COUNTERSPELL = POTIONS.register(
            "long_counterspell", () -> new Potion(new MobEffectInstance(ModEffects.COUNTERSPELL, 2400)));
    /** 强效反制法术（22.5 秒，III 级） */
    public static final DeferredHolder<Potion, Potion> STRONG_COUNTERSPELL = POTIONS.register(
            "strong_counterspell", () -> new Potion(new MobEffectInstance(ModEffects.COUNTERSPELL, 450, 2)));

    private ModPotions() {
    }
}
