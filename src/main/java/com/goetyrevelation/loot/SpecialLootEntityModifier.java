package com.goetyrevelation.loot;

import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.RevelationLegacyItems;
import com.goetyrevelation.item.RevelationCurios;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.jetbrains.annotations.NotNull;

/**
 * 灵魂黑曜石的特殊死亡掉落（原作 revelationfix 的 {@code SOOSpecialDeathLootModifier}）。
 * <p>
 * 佩戴灵魂黑曜石的玩家击杀凋灵骷髅、异教徒、术士或女巫时，
 * 有 25% 概率额外获得对应的特殊战利品（凋灵骷髅头、炼狱之书、术士腰带、女巫帽）。
 */
public class SpecialLootEntityModifier implements IGlobalLootModifier {

    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> SERIALIZERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS,
                    GoetyRevelation.DATA_NAMESPACE);

    public static final MapCodec<SpecialLootEntityModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.intRange(0, 8).fieldOf("flag").forGetter(modifier -> modifier.flag)
            ).apply(instance, SpecialLootEntityModifier::new));

    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<SpecialLootEntityModifier>> SERIALIZER =
            SERIALIZERS.register("special_loot_entity", () -> CODEC);

    /** 与原版 ItemConfig 默认值一致：25%。 */
    private static final float SPECIAL_LOOT_CHANCE = 0.25F;

    private final int flag;

    public SpecialLootEntityModifier(int flag) {
        this.flag = flag;
    }

    @Override
    public @NotNull ObjectArrayList<ItemStack> apply(@NotNull ObjectArrayList<ItemStack> generatedLoot,
            @NotNull LootContext context) {
        Entity entity = context.getParamOrNull(LootContextParams.THIS_ENTITY);
        Entity killer = context.getParamOrNull(LootContextParams.ATTACKING_ENTITY);
        if (entity == null || !(killer instanceof Player player)) {
            return generatedLoot;
        }
        if (!RevelationCurios.isEquipped(player, RevelationLegacyItems.SOUL_OF_OBSIDIAN.get())) {
            return generatedLoot;
        }

        ItemStack special = specialLoot(entity.getType());
        if (special.isEmpty()) {
            return generatedLoot;
        }
        boolean alreadyDropped = generatedLoot.stream()
                .anyMatch(stack -> stack.is(special.getItem()));
        if (!alreadyDropped && context.getRandom().nextFloat() <= SPECIAL_LOOT_CHANCE) {
            generatedLoot.add(special);
        }
        return generatedLoot;
    }

    private static ItemStack specialLoot(EntityType<?> type) {
        if (type == EntityType.WITHER_SKELETON) {
            return new ItemStack(Items.WITHER_SKELETON_SKULL);
        }
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
        if (id == null) {
            return ItemStack.EMPTY;
        }
        return switch (id.toString()) {
            case "goety:heretic" -> item("goety", "infernal_tome");
            case "goety:warlock" -> item("goety", "warlock_sash");
            case "minecraft:witch" -> item("goety", "witch_hat");
            default -> ItemStack.EMPTY;
        };
    }

    private static ItemStack item(String namespace, String path) {
        Item item = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(namespace, path));
        return item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
    }

    @Override
    public @NotNull MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
