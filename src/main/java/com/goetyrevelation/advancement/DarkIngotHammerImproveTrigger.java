package com.goetyrevelation.advancement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;

/**
 * 黑暗锭锻造锤强化进度触发器（原作 revelationfix 的 {@code DarkIngotHammerImproveTrigger}）。
 * <p>
 * 锻造锤完成第 7 次（暗金属块）强化时触发，用于解锁进度
 * {@code goety_revelation:dark_ingot_hammer_improved}。
 */
public class DarkIngotHammerImproveTrigger
        extends SimpleCriterionTrigger<DarkIngotHammerImproveTrigger.TriggerInstance> {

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
