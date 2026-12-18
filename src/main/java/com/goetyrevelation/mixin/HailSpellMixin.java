/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.Polarice3.Goety.common.enchantments.ModEnchantments
 *  com.Polarice3.Goety.common.entities.projectiles.HellCloud
 *  com.Polarice3.Goety.common.items.ModItems
 *  com.Polarice3.Goety.common.magic.Spell
 *  com.Polarice3.Goety.common.magic.SpellStat
 *  com.Polarice3.Goety.common.magic.spells.frost.HailSpell
 *  com.Polarice3.Goety.utils.WandUtil
 *  net.minecraft.core.BlockPos
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.enchantment.Enchantment
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.BlockHitResult
 *  net.minecraft.world.phys.HitResult
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.goetyrevelation.mixin;

import com.Polarice3.Goety.common.enchantments.ModEnchantments;
import com.Polarice3.Goety.common.entities.projectiles.HellCloud;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.magic.Spell;
import com.Polarice3.Goety.common.magic.SpellStat;
import com.Polarice3.Goety.common.magic.spells.frost.HailSpell;
import com.Polarice3.Goety.utils.WandUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.goetyrevelation.util.ATAHelper;

@Mixin(value={HailSpell.class})
public abstract class HailSpellMixin
extends Spell {
    @Inject(at={@At(value="HEAD")}, method={"SpellResult"}, cancellable=true, remap=false)
    private void createHellCloud(ServerLevel worldIn, LivingEntity caster, ItemStack staff, SpellStat spellStat, CallbackInfo ci) {
        if (ATAHelper.hasHalo(caster) && staff.is((Item)ModItems.NETHER_STAFF.get())) {
            ci.cancel();
            int range = 16;
            int duration = 100;
            double radius = 2.0;
            float damage = 0.0f;
            if (WandUtil.enchantedFocus((LivingEntity)caster)) {
                range += WandUtil.getLevels(ModEnchantments.RANGE, (LivingEntity)caster);
                duration *= WandUtil.getLevels(ModEnchantments.DURATION, (LivingEntity)caster) + 1;
                damage += (float)WandUtil.getLevels(ModEnchantments.POTENCY, (LivingEntity)caster);
                radius += (double)WandUtil.getLevels(ModEnchantments.RADIUS, (LivingEntity)caster);
            }
            HitResult rayTraceResult = this.rayTrace((Level)worldIn, caster, range, radius);
            LivingEntity target = this.getTarget(caster, range);
            if (target != null) {
                if (target instanceof LivingEntity) {
                    HellCloud hellCloud = new HellCloud((Level)worldIn, caster, target);
                    hellCloud.setExtraDamage(damage);
                    hellCloud.setRadius((float)radius * 4.0f);
                    hellCloud.setLifeSpan(duration * 2);
                    hellCloud.setStaff(staff.is((Item)ModItems.NETHER_STAFF.get()));
                    worldIn.addFreshEntity((Entity)hellCloud);
                }
                worldIn.playSound(null, caster.getX(), caster.getY(), caster.getZ(), SoundEvents.PLAYER_HURT_FREEZE, this.getSoundSource(), 1.0f, 1.0f);
            } else if (rayTraceResult instanceof BlockHitResult) {
                BlockPos blockPos = ((BlockHitResult)rayTraceResult).getBlockPos();
                HellCloud hellCloud = new HellCloud((Level)worldIn, caster, null);
                hellCloud.setExtraDamage(damage);
                hellCloud.setRadius((float)radius * 4.0f);
                hellCloud.setLifeSpan(duration * 2);
                hellCloud.setStaff(staff.is((Item)ModItems.NETHER_STAFF.get()));
                hellCloud.setPos((double)((float)blockPos.getX() + 0.5f), (double)(blockPos.getY() + 4), (double)((float)blockPos.getZ() + 0.5f));
                worldIn.addFreshEntity((Entity)hellCloud);
            }
        }
    }
}






