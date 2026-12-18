package com.goetyrevelation.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;

/**
 * 装备外观转化配方序列化器（1.21 的 MapCodec + StreamCodec 形式）。
 */
public final class EquipmentAppearanceRecipeSerializer implements RecipeSerializer<EquipmentAppearanceRecipe> {

    public static final MapCodec<EquipmentAppearanceRecipe> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    ResourceLocation.CODEC.optionalFieldOf("id", EquipmentAppearanceRecipe.DEFAULT_ID)
                            .forGetter(EquipmentAppearanceRecipe::getId),
                    Ingredient.CODEC_NONEMPTY.fieldOf("ingredient")
                            .forGetter(EquipmentAppearanceRecipe::input),
                    Codec.BOOL.fieldOf("transformed")
                            .forGetter(EquipmentAppearanceRecipe::transformed),
                    Codec.INT.optionalFieldOf("cookingTime", 60)
                            .forGetter(EquipmentAppearanceRecipe::cookingTime)
            ).apply(instance, EquipmentAppearanceRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, EquipmentAppearanceRecipe> STREAM_CODEC =
            StreamCodec.of(
                    (buffer, recipe) -> {
                        buffer.writeResourceLocation(recipe.getId());
                        Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, recipe.input());
                        buffer.writeBoolean(recipe.transformed());
                        buffer.writeVarInt(recipe.cookingTime());
                    },
                    buffer -> new EquipmentAppearanceRecipe(
                            buffer.readResourceLocation(),
                            Ingredient.CONTENTS_STREAM_CODEC.decode(buffer),
                            buffer.readBoolean(),
                            buffer.readVarInt()));

    @Override
    public MapCodec<EquipmentAppearanceRecipe> codec() {
        return CODEC;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, EquipmentAppearanceRecipe> streamCodec() {
        return STREAM_CODEC;
    }
}
