package com.goetyrevelation.mixin;

import com.goetyrevelation.item.ModArmorMaterials;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * 护甲单次耐久损耗上限 20（原作 EndingLibrary {@code IDamageLimitItem#getUseDamageLimit}）。
 * <p>
 * 原作在 {@code ItemStack#hurt} 头部用 {@code @ModifyVariable(argsOnly = true)} 把损耗量夹成
 * {@code Math.min(limit, amount)}；1.21.1 该方法已并入
 * {@code hurtAndBreak(int, ServerLevel, LivingEntity, Consumer)}，三个重载最终都汇入这里，
 * 因此在同一个位置夹取可保持"按件、对所有损耗路径生效"的原作语义。
 * 只对天启与两种暗法师护甲生效，普通装备不走这条分支。
 */
@Mixin(ItemStack.class)
public abstract class ItemStackHurtMixin {

    private static final int DAMAGE_LIMIT = 20;

    @ModifyVariable(method = "hurtAndBreak(ILnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Consumer;)V",
            at = @At("HEAD"), argsOnly = true, index = 1)
    private int revelation$limitDurabilityLoss(int amount) {
        if (amount <= DAMAGE_LIMIT) {
            return amount;
        }
        ItemStack stack = (ItemStack) (Object) this;
        if (stack.getItem() instanceof ArmorItem armor
                && (armor.getMaterial().value() == ModArmorMaterials.APOCALYPTIUM.value()
                || armor.getMaterial().value() == ModArmorMaterials.SPECTRE_DARKMAGE.value()
                || armor.getMaterial().value() == ModArmorMaterials.SPIDER_DARKMAGE.value())) {
            return DAMAGE_LIMIT;
        }
        return amount;
    }
}
