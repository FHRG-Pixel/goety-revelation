package com.goetyrevelation.advancement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;

/**
 * 终末合成进度触发器（原作 revelationfix 的 {@code TECraftTrigger}）。
 * <p>
 * 玩家背包中出现带有 {@code isTERitualCraft} 标记的终末合成物（或谜题展示物品）时触发，
 * 用于解锁隐藏进度 {@code goety_revelation:puzzle}。触发本身不带额外条件。
 */
public class TeCraftTrigger extends SimpleCriterionTrigger<TeCraftTrigger.TriggerInstance> {

    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }

    public void trigger(ServerPlayer player) {
        this.trigger(player, instance -> true);
    }

    public record TriggerInstance(Optional<ContextAwarePredicate> player)
            implements SimpleCriterionTrigger.SimpleInstance {

        public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(instance ->
                instance.group(
                        ContextAwarePredicate.CODEC.optionalFieldOf("player")
                                .forGetter(TriggerInstance::player)
                ).apply(instance, TriggerInstance::new));
    }
}
