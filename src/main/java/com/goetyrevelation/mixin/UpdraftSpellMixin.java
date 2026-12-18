/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.Polarice3.Goety.common.enchantments.ModEnchantments
 *  com.Polarice3.Goety.common.entities.ModEntityType
 *  com.Polarice3.Goety.common.entities.util.FireBlastTrap
 *  com.Polarice3.Goety.common.items.ModItems
 *  com.Polarice3.Goety.common.magic.Spell
 *  com.Polarice3.Goety.common.magic.SpellStat
 *  com.Polarice3.Goety.common.magic.spells.wind.UpdraftSpell
 *  com.Polarice3.Goety.init.ModSounds
 *  com.Polarice3.Goety.utils.WandUtil
 *  net.minecraft.core.BlockPos
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.enchantment.Enchantment
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.BlockHitResult
 *  net.minecraft.world.phys.HitResult
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.goetyrevelation.mixin;

import com.Polarice3.Goety.common.enchantments.ModEnchantments;
import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.common.entities.util.FireBlastTrap;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.magic.Spell;
import com.Polarice3.Goety.common.magic.SpellStat;
import com.Polarice3.Goety.common.magic.spells.wind.UpdraftSpell;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.WandUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.goetyrevelation.util.ATAHelper;

@Mixin(value={UpdraftSpell.class})
public abstract class UpdraftSpellMixin
extends Spell {
    @Inject(at={@At(value="HEAD")}, method={"SpellResult"}, cancellable=true, remap=false)
    private void createFireBlastTrap(ServerLevel worldIn, LivingEntity caster, ItemStack staff, SpellStat spellStat, CallbackInfo ci) {
        if (ATAHelper.hasHalo(caster) && staff.is((Item)ModItems.NETHER_STAFF.get())) {
            ci.cancel();
            this.fire(worldIn, caster, 48);
            worldIn.playSound(null, caster.getX(), caster.getY(), caster.getZ(), (SoundEvent)ModSounds.APOSTLE_PREPARE_SPELL.get(), this.getSoundSource(), 1.0f, 1.0f);
        }
    }

    @Unique
    public void fire(ServerLevel worldIn, LivingEntity entityLiving, int range) {
        double radius = 2.0;
        if (WandUtil.enchantedFocus((LivingEntity)entityLiving)) {
            range += WandUtil.getLevels(ModEnchantments.RANGE, (LivingEntity)entityLiving);
            radius += (double)WandUtil.getLevels(ModEnchantments.RADIUS, (LivingEntity)entityLiving);
        }
        HitResult rayTraceResult = this.rayTrace((Level)worldIn, entityLiving, range, radius);
        LivingEntity target = this.getTarget(entityLiving, range);
        if (target != null) {
            FireBlastTrap fireBlastTrap = new FireBlastTrap((EntityType)ModEntityType.FIRE_BLAST_TRAP.get(), (Level)worldIn);
            fireBlastTrap.setOwner(entityLiving);
            fireBlastTrap.setPos(target.position());
            fireBlastTrap.setAreaOfEffect(7.5f);
            worldIn.addFreshEntity((Entity)fireBlastTrap);
        } else if (rayTraceResult instanceof BlockHitResult) {
            BlockPos blockPos = ((BlockHitResult)rayTraceResult).getBlockPos();
            FireBlastTrap fireBlastTrap = new FireBlastTrap((EntityType)ModEntityType.FIRE_BLAST_TRAP.get(), (Level)worldIn);
            fireBlastTrap.setOwner(entityLiving);
            fireBlastTrap.setAreaOfEffect(7.5f);
            fireBlastTrap.setPos((double)((float)blockPos.getX() + 0.5f), (double)((float)blockPos.getY() + 1.0f), (double)((float)blockPos.getZ() + 0.5f));
            worldIn.addFreshEntity((Entity)fireBlastTrap);
        }
    }
}






