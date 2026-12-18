package com.goetyrevelation.mixin.tetra;

import com.Polarice3.Goety.api.items.ISoulRepair;
import com.goetyrevelation.compat.tetra.effect.SoulRepairEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import se.mickelus.tetra.items.modular.IModularItem;
import se.mickelus.tetra.items.modular.ModularItem;

/**
 * 让 Tetra 模块化武器接入 Goety 的灵魂修复（原作 1.20.1 {@code ModularItemMixin}）。
 * <p>
 * 只有带 {@code goety_revelation.soul_repair} 效果的模块化物品才会真正修复，
 * 其余 ModularItem 虽然实现了 ISoulRepair，但 level<=0 时直接返回。
 */
@Mixin(ModularItem.class)
public abstract class TetraModularItemMixin implements ISoulRepair, IModularItem {

    @Override
    public void repairTick(ItemStack stack, Entity entityIn, boolean isSelected) {
        SoulRepairEffect.repairTick(this, stack, entityIn, isSelected);
    }
}
