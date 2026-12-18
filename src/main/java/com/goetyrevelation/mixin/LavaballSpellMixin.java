/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.Polarice3.Goety.common.entities.projectiles.HellBlast
 *  com.Polarice3.Goety.common.magic.Spell
 *  com.Polarice3.Goety.common.magic.spells.nether.LavaballSpell
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.Vec3
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.Redirect
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.goetyrevelation.mixin;

import com.Polarice3.Goety.common.entities.projectiles.HellBlast;
import com.Polarice3.Goety.common.magic.Spell;
import com.Polarice3.Goety.common.magic.spells.nether.LavaballSpell;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.goetyrevelation.util.ATAHelper;

@Mixin(value={LavaballSpell.class})
public abstract class LavaballSpellMixin
extends Spell {
    @Unique
    LivingEntity allTitlesApostle_1_20_1$user;
    @Unique
    ItemStack allTitlesApostle_1_20_1$stack;

    @Inject(at={@At(value="HEAD")}, method={"SpellResult"}, remap=false)
    private void getSpellUser(ServerLevel worldIn, LivingEntity entityLiving, ItemStack staff, com.Polarice3.Goety.common.magic.SpellStat spellStat, CallbackInfo ci) {
        this.allTitlesApostle_1_20_1$user = entityLiving;
        this.allTitlesApostle_1_20_1$stack = staff;
    }

    @Inject(at={@At(value="RETURN")}, method={"defaultSpellCooldown"}, cancellable=true, remap=false)
    private void getSpellCooldown(CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(ATAHelper.halfValueCondition(ATAHelper.hasHalo((LivingEntity)this.allTitlesApostle_1_20_1$user), cir.getReturnValueI()));
    }

    @Inject(at={@At(value="RETURN")}, method={"defaultCastDuration"}, cancellable=true, remap=false)
    private void getUseTime(CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(ATAHelper.halfValueCondition(ATAHelper.hasHalo((LivingEntity)this.allTitlesApostle_1_20_1$user), cir.getReturnValueI()));
    }

    @Redirect(at=@At(value="INVOKE", target="Lnet/minecraft/server/level/ServerLevel;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"), method={"SpellResult"})
    private boolean createHellBlast(ServerLevel instance, Entity p_8837_) {
        Vec3 vector3d = this.allTitlesApostle_1_20_1$user.getViewVector(1.0f);
        if (ATAHelper.hasHalo((LivingEntity)this.allTitlesApostle_1_20_1$user) && this.rightStaff(this.allTitlesApostle_1_20_1$stack)) {
            HellBlast hellBlast = new HellBlast(this.allTitlesApostle_1_20_1$user.getX() + vector3d.x / 2.0 + instance.random.nextGaussian(), this.allTitlesApostle_1_20_1$user.getEyeY() - 0.2, this.allTitlesApostle_1_20_1$user.getZ() + vector3d.z / 2.0 + instance.random.nextGaussian(), vector3d.x, vector3d.y, vector3d.z, (Level)instance);
            hellBlast.setOwner((Entity)this.allTitlesApostle_1_20_1$user);
            p_8837_ = hellBlast;
        }
        return instance.addFreshEntity(p_8837_);
    }
}






