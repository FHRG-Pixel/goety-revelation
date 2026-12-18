/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.Polarice3.Goety.common.entities.ModEntityType
 *  com.Polarice3.Goety.common.entities.hostile.servants.ObsidianMonolith
 *  com.Polarice3.Goety.common.items.ModItems
 *  com.Polarice3.Goety.common.magic.Spell
 *  com.Polarice3.Goety.common.magic.SpellStat
 *  com.Polarice3.Goety.common.magic.spells.geomancy.BarricadeSpell
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Vec3i
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.MobSpawnType
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.ServerLevelAccessor
 *  net.minecraft.world.phys.BlockHitResult
 *  net.minecraft.world.phys.HitResult
 *  net.minecraft.world.phys.Vec3
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.goetyrevelation.mixin;

import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.common.entities.hostile.servants.ObsidianMonolith;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.magic.Spell;
import com.Polarice3.Goety.common.magic.SpellStat;
import com.Polarice3.Goety.common.magic.spells.geomancy.BarricadeSpell;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.goetyrevelation.util.ATAHelper;
import com.goetyrevelation.util.PlayerAbilityHelper;

@Mixin(value={BarricadeSpell.class})
public abstract class BarricadeSpellMixin
extends Spell {
    @Inject(at={@At(value="HEAD")}, method={"SpellResult"}, cancellable=true, remap=false)
    private void createObsidianMonolith(ServerLevel worldIn, LivingEntity caster, ItemStack staff, SpellStat spellStat, CallbackInfo ci) {
        if (ATAHelper.hasHalo(caster) && staff.is((Item)ModItems.NETHER_STAFF.get())) {
            ci.cancel();
            HitResult rayTraceResult = this.rayTrace((Level)worldIn, caster, 16, 3.0);
            if (rayTraceResult instanceof BlockHitResult) {
                BlockPos blockPos = ((BlockHitResult)rayTraceResult).getBlockPos();
                blockPos = blockPos.offset(0, 1, 0);
                Vec3 vec3 = Vec3.atBottomCenterOf((Vec3i)blockPos);
                ObsidianMonolith monolith = (ObsidianMonolith)((EntityType)ModEntityType.OBSIDIAN_MONOLITH.get()).create(worldIn);
                if (monolith != null) {
                    EntityType entityType = monolith.getVariant((Level)worldIn, blockPos);
                    if (entityType != null) {
                        monolith = (ObsidianMonolith)((EntityType)ModEntityType.OBSIDIAN_MONOLITH.get()).create(worldIn);
                    }
                    if (monolith != null) {
                        monolith.setTrueOwner(caster);
                        monolith.setPos(vec3.x(), vec3.y(), vec3.z());
                        if (worldIn instanceof ServerLevel) {
                            monolith.finalizeSpawn((ServerLevelAccessor)worldIn, worldIn.getCurrentDifficultyAt(blockPos), MobSpawnType.MOB_SUMMONED, null);
                        }
                        worldIn.addFreshEntity((Entity)monolith);
                        if (((PlayerAbilityHelper)caster).getMonolith() == null) {
                            ((PlayerAbilityHelper)caster).setMonolith(monolith);
                        } else {
                            ((PlayerAbilityHelper)caster).getMonolith().silentDie(caster.damageSources().starve());
                            ((PlayerAbilityHelper)caster).setMonolith(monolith);
                        }
                    }
                }
            }
        }
    }
}






