package com.goetyrevelation.item;

import com.Polarice3.Goety.api.magic.ISpell;
import com.Polarice3.Goety.api.magic.SpellType;
import com.Polarice3.Goety.common.items.magic.DarkStaff;
import com.Polarice3.Goety.common.items.magic.DarkWand;
import com.Polarice3.Goety.init.ModAttributes;
import com.Polarice3.Goety.init.ModSounds;
import com.goetyrevelation.GoetyRevelation;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * 阿波利昂之杖。
 * <p>
 * 基于原作 {@code SecondPhaseStaff} 的二级法杖定位：下界系施法、7.5 基础伤害、
 * -2.2 攻速，并额外提供 1.5 点法术强度。施法音效改用使徒的吟唱声，
 * 施法时在杖尖生成紫色传送门粒子与灵魂火，手持时还有持续的低量灵魂粒子。
 */
public class ApollyonStaffItem extends DarkStaff {

    private static final ResourceLocation SPELL_POTENCY_ID =
            ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "apollyon_staff_spell_potency");

    public ApollyonStaffItem() {
        super(DarkWand.wandProperties().rarity(Rarity.EPIC), 7.5D, -2.2D, SpellType.NETHER);
    }

    /** 在主手属性上追加法术强度 +1.5。 */
    @Override
    public @NotNull ItemAttributeModifiers getDefaultAttributeModifiers() {
        return super.getDefaultAttributeModifiers().withModifierAdded(
                ModAttributes.SPELL_POTENCY,
                new AttributeModifier(SPELL_POTENCY_ID, 1.5D, AttributeModifier.Operation.ADD_VALUE),
                EquipmentSlotGroup.MAINHAND);
    }

    /** 专属吟唱音效：使徒施法声，音调压低以贴合阿波利昂的低沉嗓音。 */
    @Override
    public SoundEvent CastingSound(ItemStack stack, LivingEntity entity) {
        return ModSounds.APOSTLE_CAST_SPELL.get();
    }

    @Override
    public float castingVolume(ItemStack stack) {
        return 1.0F;
    }

    @Override
    public float castingPitch(ItemStack stack) {
        return 0.75F;
    }

    /** 施法粒子：杖尖的紫色传送门旋涡 + 灵魂火，外圈少量向上升腾的粒子。 */
    @Override
    public void useParticles(Level level, LivingEntity entity, ItemStack stack, ISpell spell) {
        if (level instanceof ServerLevel serverLevel) {
            Vec3 tip = staffTip(entity);
            serverLevel.sendParticles(ParticleTypes.PORTAL,
                    tip.x, tip.y, tip.z, 8, 0.12D, 0.12D, 0.12D, 0.04D);
            serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                    tip.x, tip.y, tip.z, 4, 0.08D, 0.08D, 0.08D, 0.01D);
            serverLevel.sendParticles(ParticleTypes.SOUL,
                    entity.getX(), entity.getY() + 0.2D, entity.getZ(),
                    6, 0.35D, 0.1D, 0.35D, 0.02D);
        }
        super.useParticles(level, entity, stack, spell);
    }

    /** 手持时每 10 tick 在杖尖逸散 1 个传送门粒子，作为常驻的虚空气息。 */
    @Override
    public void inventoryTick(@NotNull ItemStack stack, @NotNull Level level, @NotNull Entity entity,
                              int slotId, boolean isSelected) {
        super.inventoryTick(stack, level, entity, slotId, isSelected);
        if (!isSelected || !(level instanceof ServerLevel serverLevel) || !(entity instanceof LivingEntity living)
                || living.tickCount % 10 != 0) {
            return;
        }
        Vec3 tip = staffTip(living);
        serverLevel.sendParticles(ParticleTypes.PORTAL,
                tip.x, tip.y, tip.z, 1, 0.05D, 0.05D, 0.05D, 0.01D);
    }

    /** 杖尖大致位置：视线方向 0.9 格、略低于眼睛的高度。 */
    private static Vec3 staffTip(LivingEntity entity) {
        return entity.getEyePosition().add(entity.getLookAngle().scale(0.9D)).add(0.0D, -0.15D, 0.0D);
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull Item.TooltipContext context,
                                @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        tooltip.add(Component.translatable("item.goety_revelation.apollyon_staff.desc")
                .withStyle(ChatFormatting.DARK_PURPLE));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
