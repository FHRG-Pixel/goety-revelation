package com.goetyrevelation.advancement;

import com.goetyrevelation.GoetyRevelation;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 本模组的自定义进度触发器注册（原作 {@code ModCriteriaTriggers}）。
 */
public final class ModCriteriaTriggers {

    public static final DeferredRegister<CriterionTrigger<?>> TRIGGER_TYPES =
            DeferredRegister.create(Registries.TRIGGER_TYPE, GoetyRevelation.DATA_NAMESPACE);

    /** 终末合成：{@code goety_revelation:te_craft}。 */
    public static final DeferredHolder<CriterionTrigger<?>, TeCraftTrigger> TE_CRAFT =
            TRIGGER_TYPES.register("te_craft", TeCraftTrigger::new);

    /** 黑暗锭锻造锤完成强化：{@code goety_revelation:dark_ingot_hammer_improve}。 */
    public static final DeferredHolder<CriterionTrigger<?>, DarkIngotHammerImproveTrigger> DARK_INGOT_HAMMER_IMPROVE =
            TRIGGER_TYPES.register("dark_ingot_hammer_improve", DarkIngotHammerImproveTrigger::new);

    private ModCriteriaTriggers() {
    }
}
