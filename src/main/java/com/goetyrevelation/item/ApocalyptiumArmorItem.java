package com.goetyrevelation.item;

import com.Polarice3.Goety.api.items.ISoulRepair;
import com.Polarice3.Goety.api.items.armor.ISoulDiscount;
import com.goetyrevelation.GoetyRevelation;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * 天启护甲。
 * <p>
 * 单件：头盔免疫失明/黑暗/反胃，护腿免疫缓慢并 50% 概率取消投掷物伤害，
 * 靴子免疫摔落伤害，胸甲持续提供抗性提升 I 与速度 II，并有 15% 概率免死。
 * 套装：每 20 tick 回复 2 点生命（原作无套装属性加成，见
 * {@link com.goetyrevelation.event.ArmorEvents}）。
 */
public class ApocalyptiumArmorItem extends ArmorItem implements ISoulRepair, ISoulDiscount {

    public ApocalyptiumArmorItem(ArmorItem.Type type) {
        super(ModArmorMaterials.APOCALYPTIUM, type,
                new Item.Properties()
                        .durability(type.getDurability(ModArmorMaterials.APOCALYPTIUM_DURABILITY))
                        .rarity(Rarity.UNCOMMON));
    }

    @Override
    public int getSoulDiscount(EquipmentSlot slot, ItemStack stack) {
        return 16;
    }

    /**
     * 天启护甲使用自定义 3D 几何（{@code ApocalyptiumArmorModel}），四个部位共用
     * 一张 128×64 的自定义 UV 图集；普通态与转化态（{@code goety_revelation:transformed}）
     * 各一张贴图，与原作 {@code ApocalyptiumArmor#getArmorTexture} 的路径一致。
     * <p>
     * 该方法由 {@code HumanoidArmorLayer#renderArmorPiece} 在持有该槽位物品栈的上下文里调用；
     * 自定义几何不使用原版的内层/外层布局，因此 {@code innerModel} 被忽略。
     */
    @Override
    public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot,
                                            ArmorMaterial.Layer layer, boolean innerModel) {
        String path = Boolean.TRUE.equals(stack.get(ModDataComponents.TRANSFORMED.get()))
                ? "textures/models/armor/transform/apocalyptium_custom.png"
                : "textures/models/armor/apocalyptium_custom.png";
        return ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, path);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.goety_revelation.apocalyptium_piece")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.goety_revelation.apocalyptium_set")
                .withStyle(ChatFormatting.DARK_PURPLE));
        tooltip.add(Component.translatable("tooltip.goety_revelation.damage_limit", 20)
                .withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
