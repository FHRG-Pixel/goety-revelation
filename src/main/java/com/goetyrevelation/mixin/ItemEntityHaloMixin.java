/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.entity.item.ItemEntity
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.goetyrevelation.mixin;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.goetyrevelation.RevelationLegacyItems;

@Mixin(value={ItemEntity.class})
public abstract class ItemEntityHaloMixin {
    @Shadow
    public abstract ItemStack getItem();

    @Inject(at={@At(value="HEAD")}, method={"hurt"}, cancellable=true)
    private void setItemInvul(DamageSource p_32013_, float p_32014_, CallbackInfoReturnable<Boolean> cir) {
        if (this.getItem().is((Item)RevelationLegacyItems.ASCENSION_HALO.get()) || this.getItem().is((Item)RevelationLegacyItems.BROKEN_HALO.get())) {
            cir.setReturnValue(false);
        }
    }
}




