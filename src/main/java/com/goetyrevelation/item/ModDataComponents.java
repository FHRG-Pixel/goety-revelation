package com.goetyrevelation.item;

import com.goetyrevelation.GoetyRevelation;
import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 本模组的自定义数据组件。
 */
public final class ModDataComponents {

    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, GoetyRevelation.DATA_NAMESPACE);

    /**
     * 神秘碎片的外观变体（0~3），对应原作 NBT 的 {@code fragment} 字段。
     * <p>
     * 与 {@code custom_model_data} 分离：前者是被配方校验的真实数据，
     * 后者只负责让客户端切到对应贴图。
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> MYSTERY_FRAGMENT_VARIANT =
            DATA_COMPONENTS.register("mystery_fragment_variant", () ->
                    DataComponentType.<Integer>builder()
                            .persistent(Codec.INT)
                            .networkSynchronized(ByteBufCodecs.VAR_INT)
                            .build());

    /**
     * 装备外观的转化状态（原作 NBT {@code revelationfix:transformed}）。
     * <p>
     * 诅咒灌注机通过 {@code equipment_appearance} 配方在同一个物品上切换该组件，
     * 客户端据此选择转化形态的模型。
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> TRANSFORMED =
            DATA_COMPONENTS.register("transformed", () ->
                    DataComponentType.<Boolean>builder()
                            .persistent(Codec.BOOL)
                            .networkSynchronized(ByteBufCodecs.BOOL)
                            .build());

    private ModDataComponents() {
    }
}
