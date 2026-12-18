package com.goetyrevelation.item;

import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.RevelationLegacyItems;
import com.goetyrevelation.sound.ModSounds;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 幽魂 / 蜘蛛两套护甲的材质注册。
 * 数值取自原作 {@code ModArmorMaterials}（护甲值、韧性、击退抗性、附魔能力一致）。
 */
public final class ModArmorMaterials {

    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS =
            DeferredRegister.create(Registries.ARMOR_MATERIAL, GoetyRevelation.DATA_NAMESPACE);

    private static final Map<ArmorItem.Type, Integer> SPIDER_DEFENSE = defense(2, 7, 5, 2);
    private static final Map<ArmorItem.Type, Integer> SPECTRE_DEFENSE = defense(2, 7, 5, 2);
    private static final Map<ArmorItem.Type, Integer> APOCALYPTIUM_DEFENSE = defense(6, 11, 9, 6);
    private static final Map<ArmorItem.Type, Integer> DARKMAGE_DEFENSE = defense(3, 8, 6, 3);

    /** 蜘蛛护甲：附魔能力 18，韧性 2.0，击退抗性 0.1 */
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> SPIDER = ARMOR_MATERIALS.register(
            "spider", () -> new ArmorMaterial(
                    SPIDER_DEFENSE,
                    18,
                    SoundEvents.ARMOR_EQUIP_NETHERITE,
                    () -> Ingredient.of(Items.SPIDER_EYE),
                    List.of(new ArmorMaterial.Layer(
                            ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "spider_armor"))),
                    2.0F,
                    0.1F));

    /** 幽魂护甲：附魔能力 18，韧性 2.0，击退抗性 0.1 */
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> SPECTRE = ARMOR_MATERIALS.register(
            "spectre", () -> new ArmorMaterial(
                    SPECTRE_DEFENSE,
                    18,
                    SoundEvents.ARMOR_EQUIP_NETHERITE,
                    () -> Ingredient.of(Items.PHANTOM_MEMBRANE),
                    List.of(new ArmorMaterial.Layer(
                            ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "spectre_armor"))),
                    2.0F,
                    0.1F));

    /**
     * 天启护甲：原作数值（护甲值 6/11/9/6，韧性 4.0，击退抗性 0.3，附魔能力 25）。
     * <p>
     * 专用穿戴层纹理为 {@code apocalyptium_armor_layer_1/_2}。
     */
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> APOCALYPTIUM = ARMOR_MATERIALS.register(
            "apocalyptium", () -> new ArmorMaterial(
                    APOCALYPTIUM_DEFENSE,
                    25,
                    ModSounds.APOCALYPTIUM_EQUIP,
                    () -> Ingredient.of(RevelationLegacyItems.APOCALYPTIUM_INGOT.get()),
                    List.of(new ArmorMaterial.Layer(
                            ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "apocalyptium_armor"))),
                    4.0F,
                    0.3F));

    /**
     * 蜘蛛暗法师护甲：原作数值（护甲值 3/8/6/3，韧性 3.5，击退抗性 0.1，附魔能力 25）。
     */
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> SPIDER_DARKMAGE = ARMOR_MATERIALS.register(
            "spider_darkmage", () -> new ArmorMaterial(
                    DARKMAGE_DEFENSE,
                    25,
                    ModSounds.SPIDER_DARKMAGE_EQUIP,
                    () -> Ingredient.of(RevelationLegacyItems.SPIDER_FANG.get()),
                    List.of(new ArmorMaterial.Layer(
                            ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE,
                                    "spider_darkmage_armor"))),
                    3.5F,
                    0.1F));

    /**
     * 幽魂暗法师护甲：原作数值（护甲值 3/8/6/3，韧性 3.5，击退抗性 0.1，附魔能力 25）。
     */
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> SPECTRE_DARKMAGE = ARMOR_MATERIALS.register(
            "spectre_darkmage", () -> new ArmorMaterial(
                    DARKMAGE_DEFENSE,
                    25,
                    ModSounds.SPECTRE_DARKMAGE_EQUIP,
                    () -> Ingredient.of(Items.PHANTOM_MEMBRANE),
                    List.of(new ArmorMaterial.Layer(
                            ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE,
                                    "spectre_darkmage_armor"))),
                    3.5F,
                    0.1F));

    private static Map<ArmorItem.Type, Integer> defense(int helmet, int chestplate, int leggings, int boots) {
        Map<ArmorItem.Type, Integer> map = new EnumMap<>(ArmorItem.Type.class);
        map.put(ArmorItem.Type.HELMET, helmet);
        map.put(ArmorItem.Type.CHESTPLATE, chestplate);
        map.put(ArmorItem.Type.LEGGINGS, leggings);
        map.put(ArmorItem.Type.BOOTS, boots);
        return map;
    }

    /** 耐久倍率：原作 SPIDER 材质 40 倍、SPECTRE 材质 50 倍、APOCALYPTIUM 材质 666 倍。 */
    public static final int SPIDER_DURABILITY = 40;
    public static final int SPECTRE_DURABILITY = 50;
    public static final int APOCALYPTIUM_DURABILITY = 666;

    /** 暗法师护甲耐久倍率（头盔/胸甲/护腿/靴子分别对应原作的 840/1040/1000/920 与 950/1200/1150/1050）。 */
    public static final int SPIDER_DARKMAGE_HELMET_DURABILITY = 840;
    public static final int SPIDER_DARKMAGE_CHESTPLATE_DURABILITY = 1040;
    public static final int SPIDER_DARKMAGE_LEGGINGS_DURABILITY = 1000;
    public static final int SPIDER_DARKMAGE_BOOTS_DURABILITY = 920;
    public static final int SPECTRE_DARKMAGE_HELMET_DURABILITY = 950;
    public static final int SPECTRE_DARKMAGE_CHESTPLATE_DURABILITY = 1200;
    public static final int SPECTRE_DARKMAGE_LEGGINGS_DURABILITY = 1150;
    public static final int SPECTRE_DARKMAGE_BOOTS_DURABILITY = 1050;

    /** 按护甲类型取暗法师护甲的耐久倍率。 */
    public static int darkmageDurability(ArmorItem.Type type, boolean spectre) {
        if (spectre) {
            return switch (type) {
                case HELMET -> SPECTRE_DARKMAGE_HELMET_DURABILITY;
                case CHESTPLATE -> SPECTRE_DARKMAGE_CHESTPLATE_DURABILITY;
                case LEGGINGS -> SPECTRE_DARKMAGE_LEGGINGS_DURABILITY;
                case BOOTS -> SPECTRE_DARKMAGE_BOOTS_DURABILITY;
                default -> SPECTRE_DARKMAGE_CHESTPLATE_DURABILITY;
            };
        }
        return switch (type) {
            case HELMET -> SPIDER_DARKMAGE_HELMET_DURABILITY;
            case CHESTPLATE -> SPIDER_DARKMAGE_CHESTPLATE_DURABILITY;
            case LEGGINGS -> SPIDER_DARKMAGE_LEGGINGS_DURABILITY;
            case BOOTS -> SPIDER_DARKMAGE_BOOTS_DURABILITY;
            default -> SPIDER_DARKMAGE_CHESTPLATE_DURABILITY;
        };
    }

    private ModArmorMaterials() {
    }
}
