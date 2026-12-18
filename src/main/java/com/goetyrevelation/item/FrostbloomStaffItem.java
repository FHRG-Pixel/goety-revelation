package com.goetyrevelation.item;

import com.Polarice3.Goety.api.magic.SpellType;
import com.Polarice3.Goety.common.items.magic.DarkStaff;
import com.Polarice3.Goety.common.items.magic.DarkWand;
import com.Polarice3.Goety.init.ModAttributes;
import com.goetyrevelation.GoetyRevelation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import org.jetbrains.annotations.NotNull;

/**
 * 霜花法杖。
 * <p>
 * 移植自原作 RevelationFix 的 {@code FrostbloomStaff}：冰霜系二级法杖，
 * 基础伤害 7.5、攻击速度 -2.2，比普通法杖多出 1.5 点冰霜法术强度。
 * 施法逻辑全部复用 Goety 的 {@link DarkStaff}，本类只补充冰霜强度修正。
 */
public class FrostbloomStaffItem extends DarkStaff {

    /** 额外冰霜强度的修饰符 ID，避免与其它装备的修饰符冲突。 */
    private static final ResourceLocation FROST_POTENCY_ID =
            ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "frostbloom_frost_potency");

    public FrostbloomStaffItem() {
        super(DarkWand.wandProperties().rarity(Rarity.EPIC), 7.5D, -2.2D, SpellType.FROST);
    }

    /**
     * 在法杖自带的主手属性之上追加冰霜强度 +1.5。
     * <p>
     * DarkStaff 在构造时已经把攻击伤害/攻速写入属性组件，这里通过
     * {@link ItemAttributeModifiers#withModifierAdded} 叠加，而不是重建整份属性。
     */
    @Override
    public @NotNull ItemAttributeModifiers getDefaultAttributeModifiers() {
        return super.getDefaultAttributeModifiers().withModifierAdded(
                ModAttributes.FROST_POTENCY,
                new AttributeModifier(FROST_POTENCY_ID, 1.5D, AttributeModifier.Operation.ADD_VALUE),
                EquipmentSlotGroup.MAINHAND);
    }
}
