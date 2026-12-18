/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.Polarice3.Goety.api.items.magic.IWand
 *  com.Polarice3.Goety.common.items.ModItems
 *  com.Polarice3.Goety.common.items.magic.DarkWand
 *  com.Polarice3.Goety.init.ModSounds
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.Level
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.ModifyArg
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.goetyrevelation.mixin;

import com.Polarice3.Goety.api.items.magic.IWand;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.items.magic.DarkWand;
import com.Polarice3.Goety.init.ModSounds;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.goetyrevelation.util.ATAHelper;

@Mixin(value={DarkWand.class})
public abstract class DarkWandMixin
implements IWand {
    @Unique
    LivingEntity allTitlesApostle_1_20_1$user;
    @Unique
    ItemStack allTitlesApostle_1_20_1$stack;

    @Inject(at={@At(value="HEAD")}, method={"onUseTick"})
    private void getUser(Level worldIn, LivingEntity livingEntityIn, ItemStack stack, int count, CallbackInfo ci) {
        this.allTitlesApostle_1_20_1$user = livingEntityIn;
        this.allTitlesApostle_1_20_1$stack = stack;
    }

    @ModifyArg(at=@At(value="INVOKE", target="Lnet/minecraft/world/level/Level;playSound(Lnet/minecraft/world/entity/player/Player;DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V"), index=4, method={"onUseTick"})
    private SoundEvent getSound(SoundEvent p_46547_) {
        boolean currentFocusSummon;
        ItemStack focus = IWand.getFocus((ItemStack)this.allTitlesApostle_1_20_1$stack);
        boolean currentFocusMagic = focus.is((Item)ModItems.WITHER_SKULL_FOCUS.get()) || focus.is((Item)ModItems.CYCLONE_FOCUS.get()) || focus.is((Item)ModItems.UPDRAFT_FOCUS.get()) || focus.is((Item)ModItems.LAVABALL_FOCUS.get()) || focus.is((Item)ModItems.FIREBALL_FOCUS.get());
        boolean bl = currentFocusSummon = focus.is((Item)ModItems.BLAZING_FOCUS.get()) || focus.is((Item)ModItems.ROTTING_FOCUS.get()) || focus.is((Item)ModItems.SKULL_FOCUS.get()) || focus.is((Item)ModItems.HAIL_FOCUS.get()) || focus.is((Item)ModItems.GHASTLY_FOCUS.get()) || focus.is((Item)ModItems.BARRICADE_FOCUS.get());
        if (ATAHelper.hasHalo(this.allTitlesApostle_1_20_1$user) && this.allTitlesApostle_1_20_1$stack.is((Item)ModItems.NETHER_STAFF.get())) {
            if (currentFocusMagic) {
                p_46547_ = (SoundEvent)ModSounds.APOSTLE_PREPARE_SPELL.get();
            }
            if (currentFocusSummon) {
                p_46547_ = (SoundEvent)ModSounds.APOSTLE_PREPARE_SUMMON.get();
            }
        }
        return p_46547_;
    }
}



