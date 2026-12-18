/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.Polarice3.Goety.common.enchantments.ModEnchantments
 *  com.Polarice3.Goety.common.entities.projectiles.NetherMeteor
 *  com.Polarice3.Goety.common.magic.Spell
 *  com.Polarice3.Goety.common.magic.SpellStat
 *  com.Polarice3.Goety.common.magic.spells.nether.WitherSkullSpell
 *  com.Polarice3.Goety.utils.WandUtil
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.enchantment.Enchantment
 *  net.minecraft.world.phys.Vec3
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.goetyrevelation.mixin;

import com.Polarice3.Goety.common.enchantments.ModEnchantments;
import com.Polarice3.Goety.common.entities.projectiles.NetherMeteor;
import com.Polarice3.Goety.common.magic.Spell;
import com.Polarice3.Goety.common.magic.SpellStat;
import com.Polarice3.Goety.common.magic.spells.nether.WitherSkullSpell;
import com.Polarice3.Goety.utils.WandUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.goetyrevelation.util.ATAHelper;
import com.goetyrevelation.entity.StarArrowEntity;

@Mixin(value={WitherSkullSpell.class})
public abstract class WitherSkullSpellMixin
extends Spell {
    @Unique
    LivingEntity allTitlesApostle_1_20_1$user;

    @Inject(at={@At(value="RETURN")}, method={"defaultSpellCooldown"}, cancellable=true, remap=false)
    private void getSpellCooldown(CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(ATAHelper.halfValueCondition(ATAHelper.hasHalo((LivingEntity)this.allTitlesApostle_1_20_1$user), cir.getReturnValueI()));
    }

    @Inject(at={@At(value="RETURN")}, method={"defaultCastDuration"}, cancellable=true, remap=false)
    private void getUseTime(CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(ATAHelper.halfValueCondition(ATAHelper.hasHalo((LivingEntity)this.allTitlesApostle_1_20_1$user), cir.getReturnValueI()));
    }

    @Inject(at={@At(value="HEAD")}, method={"SpellResult"}, cancellable=true, remap=false)
    private void createStar(ServerLevel worldIn, LivingEntity caster, ItemStack staff, SpellStat spellStat, CallbackInfo ci) {
        this.allTitlesApostle_1_20_1$user = caster;
        if (this.rightStaff(staff) && ATAHelper.hasOdamane((LivingEntity)this.allTitlesApostle_1_20_1$user)) {
            ci.cancel();
            Vec3 vector3d = caster.getViewVector(1.0f);
            StarArrowEntity star = new StarArrowEntity(worldIn, caster,
                    vector3d.x * 4.0D, vector3d.y * 4.0D, vector3d.z * 4.0D);
            star.setOwner(caster);
            star.setDamageMultiplier(1.0F + (float) WandUtil.getLevels(ModEnchantments.POTENCY, caster) / 10.0F);
            if (this.isShifting(caster)) {
                star.setInvisible(true);
            }
            net.minecraft.world.phys.HitResult hit = caster.pick(64.0D, 1.0F, false);
            if (hit instanceof net.minecraft.world.phys.EntityHitResult entityHit) {
                Entity target = entityHit.getEntity();
                if (target != caster && target.isAlive()) {
                    star.setTarget(target);
                }
            }
            worldIn.playSound(null, caster.getX(), caster.getY(), caster.getZ(),
                    com.goetyrevelation.sound.ModSounds.STAR_ARROW_CAST.get(), this.getSoundSource(), 1.0f, 1.0f);
            worldIn.addFreshEntity(star);
        }
    }
}






