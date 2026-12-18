/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.Polarice3.Goety.common.entities.projectiles.HellBolt
 *  com.Polarice3.Goety.common.magic.Spell
 *  com.Polarice3.Goety.common.magic.spells.nether.FireballSpell
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.sounds.SoundEvents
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
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.goetyrevelation.mixin;

import com.Polarice3.Goety.common.entities.projectiles.HellBolt;
import com.Polarice3.Goety.common.magic.Spell;
import com.Polarice3.Goety.common.magic.spells.nether.FireballSpell;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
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
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.goetyrevelation.util.ATAHelper;

@Mixin(value={FireballSpell.class})
public abstract class FireballSpellMixin
extends Spell {
    @Unique
    LivingEntity allTitlesApostle_1_20_1$user;

    @Inject(at={@At(value="HEAD")}, method={"SpellResult"}, remap=false)
    private void getSpellUser(ServerLevel worldIn, LivingEntity entityLiving, ItemStack staff, com.Polarice3.Goety.common.magic.SpellStat spellStat, CallbackInfo ci) {
        this.allTitlesApostle_1_20_1$user = entityLiving;
    }

    @Inject(at={@At(value="RETURN")}, method={"defaultSpellCooldown"}, cancellable=true, remap=false)
    private void getSpellCooldown(CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue((ATAHelper.hasHalo((LivingEntity)this.allTitlesApostle_1_20_1$user) ? 0 : cir.getReturnValueI()));
    }

    @Inject(at={@At(value="RETURN")}, method={"defaultCastDuration"}, cancellable=true, remap=false)
    private void getUseTime(CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(ATAHelper.halfValueCondition(ATAHelper.hasHalo((LivingEntity)this.allTitlesApostle_1_20_1$user), cir.getReturnValueI()));
    }

    @Inject(at={@At(value="HEAD")}, method={"SpellResult"}, cancellable=true, remap=false)
    private void createFireball(ServerLevel worldIn, LivingEntity entityLiving, ItemStack staff, com.Polarice3.Goety.common.magic.SpellStat spellStat, CallbackInfo ci) {
        if (this.rightStaff(staff) && ATAHelper.hasHalo((LivingEntity)this.allTitlesApostle_1_20_1$user)) {
            ci.cancel();
            Vec3 vector3d = entityLiving.getViewVector(1.0f);
            HellBolt hellBolt = new HellBolt(entityLiving.getX() + vector3d.x / 2.0, entityLiving.getEyeY() - 0.2, entityLiving.getZ() + vector3d.z / 2.0, vector3d.x, vector3d.y, vector3d.z, (Level)worldIn);
            hellBolt.setOwner((Entity)entityLiving);
            worldIn.playSound(null, entityLiving.getX(), entityLiving.getY(), entityLiving.getZ(), SoundEvents.BLAZE_SHOOT, this.getSoundSource(), 1.0f, 1.0f);
            worldIn.addFreshEntity((Entity)hellBolt);
        }
    }
}






