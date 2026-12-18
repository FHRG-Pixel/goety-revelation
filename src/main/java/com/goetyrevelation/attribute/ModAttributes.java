package com.goetyrevelation.attribute;

import com.Polarice3.Goety.api.magic.SpellType;
import com.goetyrevelation.GoetyRevelation;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.Nullable;

/**
 * 启示录自定义属性（原作 {@code com.mega.revelationfix.common.init.ModAttributes}）。
 * <p>
 * 命名空间沿用 {@code goety_revelation}，与 Tetra 数据中的
 * {@code goety_revelation:spell_cooldown} 等键以及现有 26 条
 * {@code attribute.name.goety_revelation.*} 翻译一一对应。
 */
public final class ModAttributes {

    public static final DeferredRegister<Attribute> ATTRIBUTES =
            DeferredRegister.create(Registries.ATTRIBUTE, GoetyRevelation.DATA_NAMESPACE);

    public static final DeferredHolder<Attribute, Attribute> DAMAGE_RESISTANCE =
            register("resistance", 1.0D, 0.0D, 2.0D);
    public static final DeferredHolder<Attribute, Attribute> ARMOR_PENETRATION =
            register("armor_penetration", 1.0D, 0.0D, 2.0D);
    public static final DeferredHolder<Attribute, Attribute> ENCHANTMENT_PIERCING =
            register("enchantment_piercing", 1.0D, 0.0D, 2.0D);
    public static final DeferredHolder<Attribute, Attribute> SPELL_POWER_MULTIPLIER =
            register("spell_power_multiplier", 1.0D, 0.0D, 32767.0D);
    public static final DeferredHolder<Attribute, Attribute> SPELL_COOLDOWN =
            register("spell_cooldown", 1.0D, -5.0D, 32767.0D);
    public static final DeferredHolder<Attribute, Attribute> SPELL_POWER =
            register("spell_power", 0.0D, -32767.0D, 32767.0D);
    public static final DeferredHolder<Attribute, Attribute> CAST_DURATION =
            register("cast_duration", 1.0D, -5.0D, 32767.0D);
    public static final DeferredHolder<Attribute, Attribute> SOUL_INCREASE_EFFICIENCY =
            register("soul_increase_efficiency", 1.0D, 0.0D, 32767.0D);
    public static final DeferredHolder<Attribute, Attribute> SOUL_DECREASE_REDUCTION =
            register("soul_decrease_reduction", 1.0D, -32767.0D, 2.0D);
    public static final DeferredHolder<Attribute, Attribute> SPELL_RANGE =
            register("spell_range", 0.0D, -1000000.0D, 1000000.0D);
    public static final DeferredHolder<Attribute, Attribute> SPELL_RADIUS =
            register("spell_radius", 0.0D, -1000000.0D, 1000000.0D);
    public static final DeferredHolder<Attribute, Attribute> SPELL_BURNING_VALUE =
            register("spell_burning_value", 0.0D, -1000000.0D, 1000000.0D);
    public static final DeferredHolder<Attribute, Attribute> SPELL_DURATION =
            register("spell_duration", 1.0D, -1000000.0D, 32767.0D);
    public static final DeferredHolder<Attribute, Attribute> SPELL_VELOCITY =
            register("spell_velocity", 1.0D, -1000000.0D, 32767.0D);
    public static final DeferredHolder<Attribute, Attribute> SOUL_STEALING =
            register("soul_stealing", 1.0D, 0.0D, 1000000.0D);

    /** 每个法术学派一条强度属性，对应原作的 {@code <spellType>_power}。 */
    private static final Map<SpellType, DeferredHolder<Attribute, Attribute>> SPELL_POWER_BY_TYPE =
            new EnumMap<>(SpellType.class);

    static {
        for (SpellType type : SpellType.values()) {
            String name = type.name().toLowerCase(Locale.ROOT) + "_power";
            SPELL_POWER_BY_TYPE.put(type, register(name, 0.0D, 0.0D, 32767.0D));
        }
    }

    private ModAttributes() {
    }

    private static DeferredHolder<Attribute, Attribute> register(String name, double defaultValue,
                                                                 double min, double max) {
        return register(name, defaultValue, min, max, true);
    }

    private static DeferredHolder<Attribute, Attribute> register(String name, double defaultValue,
                                                                 double min, double max, boolean syncable) {
        return ATTRIBUTES.register(name, () -> {
            RangedAttribute attribute = new RangedAttribute(
                    "attribute.name." + GoetyRevelation.DATA_NAMESPACE + "." + name,
                    defaultValue, min, max);
            attribute.setSyncable(syncable);
            return attribute;
        });
    }

    /** 取某学派的强度属性；未知学派返回 {@code null}。 */
    @Nullable
    public static DeferredHolder<Attribute, Attribute> spellPower(SpellType type) {
        return SPELL_POWER_BY_TYPE.get(type);
    }

    /** 累加一个法术涉及的学派强度属性值。 */
    public static double schoolPower(LivingEntity entity, List<SpellType> spellTypes) {
        double value = 0.0D;
        for (SpellType type : spellTypes) {
            DeferredHolder<Attribute, Attribute> attribute = SPELL_POWER_BY_TYPE.get(type);
            if (attribute != null) {
                value += entity.getAttributeValue(attribute);
            }
        }
        return value;
    }

    /**
     * 把属性挂到实体上：
     * <ul>
     *   <li>伤害抗性、护甲穿透、附魔穿透：所有生物；</li>
     *   <li>其余施法属性：玩家。</li>
     * </ul>
     */
    public static void modifyEntityAttributes(EntityAttributeModificationEvent event) {
        event.getTypes().forEach(type -> {
            event.add(type, DAMAGE_RESISTANCE);
            event.add(type, ARMOR_PENETRATION);
            event.add(type, ENCHANTMENT_PIERCING);
        });
        for (DeferredHolder<Attribute, ? extends Attribute> attribute : ATTRIBUTES.getEntries()) {
            if (attribute == DAMAGE_RESISTANCE || attribute == ARMOR_PENETRATION
                    || attribute == ENCHANTMENT_PIERCING) {
                continue;
            }
            event.add(EntityType.PLAYER, attribute);
            event.add(com.goetyrevelation.entity.ModEntityTypes.REACTOR_CASTER.get(), attribute);
        }
    }
}
