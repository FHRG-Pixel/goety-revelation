package com.goetyrevelation.recipe;

import com.goetyrevelation.GoetyRevelation;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 本模组的配方序列化器注册。
 */
public final class ModRecipes {

    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, GoetyRevelation.DATA_NAMESPACE);

    /** 装备外观转化：{@code goety_revelation:equipment_appearance}。 */
    public static final DeferredHolder<RecipeSerializer<?>, EquipmentAppearanceRecipeSerializer> EQUIPMENT_APPEARANCE =
            SERIALIZERS.register("equipment_appearance", EquipmentAppearanceRecipeSerializer::new);

    private ModRecipes() {
    }
}
