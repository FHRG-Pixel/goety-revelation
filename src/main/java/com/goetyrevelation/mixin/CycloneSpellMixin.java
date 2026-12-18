/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.Polarice3.Goety.common.enchantments.ModEnchantments
 *  com.Polarice3.Goety.common.entities.projectiles.FireTornado
 *  com.Polarice3.Goety.common.items.ModItems
 *  com.Polarice3.Goety.common.magic.Spell
 *  com.Polarice3.Goety.common.magic.SpellStat
 *  com.Polarice3.Goety.common.magic.spells.wind.CycloneSpell
 *  com.Polarice3.Goety.init.ModSounds
 *  com.Polarice3.Goety.utils.WandUtil
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.enchantment.Enchantment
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

import com.Polarice3.Goety.common.enchantments.ModEnchantments;
import com.Polarice3.Goety.common.entities.projectiles.FireTornado;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.magic.Spell;
import com.Polarice3.Goety.common.magic.SpellStat;
import com.Polarice3.Goety.common.magic.spells.wind.CycloneSpell;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.WandUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.goetyrevelation.util.ATAHelper;

@Mixin(value={CycloneSpell.class})
public abstract class CycloneSpellMixin
extends Spell {
    @Unique
    LivingEntity allTitlesApostle_1_20_1$user;
    @Unique
    ItemStack allTitlesApostle_1_20_1$stack;

    @Inject(at={@At(value="HEAD")}, method={"SpellResult"}, remap=false)
    private void getSpellUser(ServerLevel worldIn, LivingEntity caster, ItemStack staff, SpellStat spellStat, CallbackInfo ci) {
        this.allTitlesApostle_1_20_1$user = caster;
        this.allTitlesApostle_1_20_1$stack = staff;
    }

    @Inject(at={@At(value="RETURN")}, method={"defaultSpellCooldown"}, cancellable=true, remap=false)
    private void getSpellCooldown(CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue((ATAHelper.halfValueCondition(ATAHelper.hasHalo((LivingEntity)this.allTitlesApostle_1_20_1$user), cir.getReturnValueI()) / 2));
    }

    @Inject(at={@At(value="HEAD")}, method={"SpellResult"}, cancellable=true, remap=false)
    private void createFireTornado(ServerLevel worldIn, LivingEntity caster, ItemStack staff, SpellStat spellStat, CallbackInfo ci) {
        if (ATAHelper.hasHalo(caster) && staff.is((Item)ModItems.NETHER_STAFF.get())) {
            ci.cancel();
            if (this.getTarget(caster) != null) {
                Vec3 vector3d = caster.getViewVector(1.0f);
                FireTornado cyclone = new FireTornado((Level)worldIn, caster.getX() + vector3d.x / 2.0, caster.getEyeY() - 0.2, caster.getZ() + vector3d.z / 2.0, vector3d.x, vector3d.y, vector3d.z);
                cyclone.setOwnerId(caster.getUUID());
                cyclone.setTarget(this.getTarget(caster));
                float size = 2.0f;
                float damage = 7.0f;
                if (this.rightStaff(staff)) {
                    size += 1.0f;
                    damage += 1.0f;
                }
                cyclone.setOwner(caster);
                cyclone.setDamage(damage * (float)(WandUtil.getLevels(ModEnchantments.POTENCY, (LivingEntity)caster) + 1));
                cyclone.setTotalLife(2400 * (WandUtil.getLevels(ModEnchantments.DURATION, (LivingEntity)caster) + 1));
                cyclone.setBoltSpeed(WandUtil.getLevels(ModEnchantments.VELOCITY, (LivingEntity)caster));
                cyclone.setSize(size + (float)WandUtil.getLevels(ModEnchantments.RADIUS, (LivingEntity)caster) / 10.0f);
                worldIn.addFreshEntity((Entity)cyclone);
                worldIn.playSound(null, caster.getX(), caster.getY(), caster.getZ(), (SoundEvent)ModSounds.APOSTLE_PREPARE_SPELL.get(), this.getSoundSource(), 1.0f, 1.0f);
            } else {
                FireTornado cyclone = new FireTornado((Level)worldIn, caster, caster.getX(), caster.getY(), caster.getZ());
                cyclone.setOwnerId(caster.getUUID());
                float size = 2.0f;
                float damage = 7.0f;
                if (this.rightStaff(staff)) {
                    size += 1.0f;
                    damage += 1.0f;
                }
                cyclone.setOwner(caster);
                cyclone.setDamage(damage * (float)(WandUtil.getLevels(ModEnchantments.POTENCY, (LivingEntity)caster) + 1));
                cyclone.setTotalLife(2400 * (WandUtil.getLevels(ModEnchantments.DURATION, (LivingEntity)caster) + 1));
                cyclone.setBoltSpeed(WandUtil.getLevels(ModEnchantments.VELOCITY, (LivingEntity)caster));
                cyclone.setSize(size + (float)WandUtil.getLevels(ModEnchantments.RADIUS, (LivingEntity)caster) / 10.0f);
                worldIn.addFreshEntity((Entity)cyclone);
                worldIn.playSound(null, caster.getX(), caster.getY(), caster.getZ(), (SoundEvent)ModSounds.APOSTLE_PREPARE_SPELL.get(), this.getSoundSource(), 1.0f, 1.0f);
            }
        }
    }
}






