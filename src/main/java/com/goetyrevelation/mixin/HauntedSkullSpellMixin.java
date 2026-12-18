/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.Polarice3.Goety.common.effects.GoetyEffects
 *  com.Polarice3.Goety.common.enchantments.ModEnchantments
 *  com.Polarice3.Goety.common.entities.ModEntityType
 *  com.Polarice3.Goety.common.entities.hostile.servants.Damned
 *  com.Polarice3.Goety.common.items.ModItems
 *  com.Polarice3.Goety.common.magic.SpellStat
 *  com.Polarice3.Goety.common.magic.SummonSpell
 *  com.Polarice3.Goety.common.magic.spells.necromancy.HauntedSkullSpell
 *  com.Polarice3.Goety.utils.EffectsUtil
 *  com.Polarice3.Goety.utils.MathHelper
 *  com.Polarice3.Goety.utils.WandUtil
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.util.Mth
 *  net.minecraft.world.effect.MobEffect
 *  net.minecraft.world.effect.MobEffectInstance
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.entity.MobSpawnType
 *  net.minecraft.world.entity.SpawnGroupData
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.enchantment.Enchantment
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.ServerLevelAccessor
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.goetyrevelation.mixin;

import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.enchantments.ModEnchantments;
import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.common.entities.hostile.servants.Damned;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.magic.SpellStat;
import com.Polarice3.Goety.common.magic.SummonSpell;
import com.Polarice3.Goety.common.magic.spells.necromancy.HauntedSkullSpell;
import com.Polarice3.Goety.utils.EffectsUtil;
import com.Polarice3.Goety.utils.MathHelper;
import com.Polarice3.Goety.utils.WandUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.goetyrevelation.util.ATAHelper;

@Mixin(value={HauntedSkullSpell.class})
public abstract class HauntedSkullSpellMixin
extends SummonSpell {
    @Unique
    ItemStack stack;

    @Inject(at={@At(value="HEAD")}, method={"SpellResult"}, cancellable=true, remap=false)
    private void createDamned(ServerLevel worldIn, LivingEntity caster, ItemStack staff, SpellStat spellStat, CallbackInfo ci) {
        this.stack = staff;
        if (ATAHelper.hasHalo(caster) && staff.is((Item)ModItems.NETHER_STAFF.get())) {
            ci.cancel();
            this.commonResult(worldIn, caster);
            int potency = spellStat.getPotency();
            int duration = spellStat.getDuration();
            int burning = spellStat.getBurning();
            double radius = spellStat.getRadius();
            if (WandUtil.enchantedFocus((LivingEntity)caster)) {
                potency += WandUtil.getLevels(ModEnchantments.POTENCY, (LivingEntity)caster);
                duration += WandUtil.getLevels(ModEnchantments.DURATION, (LivingEntity)caster) + 1;
                burning = WandUtil.getLevels(ModEnchantments.BURNING, (LivingEntity)caster);
                radius = WandUtil.getLevels(ModEnchantments.RADIUS, (LivingEntity)caster);
            }
            if (!this.isShifting(caster)) {
                int i = 1;
                if (this.rightStaff(staff)) {
                    i = 3;
                }
                for (int i1 = 0; i1 < i; ++i1) {
                    BlockPos blockpos = caster.blockPosition().offset(-2 + caster.getRandom().nextInt(5), 1, -2 + caster.getRandom().nextInt(5));
                    Damned summonedentity = new Damned((EntityType)ModEntityType.DAMNED.get(), (Level)worldIn);
                    summonedentity.setTrueOwner(caster);
                    summonedentity.moveTo(blockpos, 0.0f, 0.0f);
                    summonedentity.finalizeSpawn((ServerLevelAccessor)worldIn, caster.level().getCurrentDifficultyAt(blockpos), MobSpawnType.MOB_SUMMONED, (SpawnGroupData)null);
                    summonedentity.setLimitedLife(MathHelper.minutesToTicks((int)1) * duration);
                    if (potency > 0) {
                        int boost = Mth.clamp((int)(potency - 1), (int)0, (int)10);
                        summonedentity.addEffect(new MobEffectInstance(GoetyEffects.BUFF, EffectsUtil.infiniteEffect(), boost));
                    }
                    this.setTarget(caster, (Mob)summonedentity);
                    worldIn.addFreshEntity((Entity)summonedentity);
                    this.summonAdvancement(caster, (LivingEntity)summonedentity);
                }
                worldIn.playSound(null, caster.getX(), caster.getY(), caster.getZ(), SoundEvents.EVOKER_CAST_SPELL, this.getSoundSource(), 1.0f, 1.0f);
            }
        }
    }

    @Inject(at={@At(value="HEAD")}, method={"commonResultHit"}, cancellable=true, remap=false)
    private void result(ServerLevel worldIn, LivingEntity caster, CallbackInfo ci) {
        if (this.stack != null && ATAHelper.hasHalo(caster) && this.stack.is((Item)ModItems.NETHER_STAFF.get())) {
            ci.cancel();
            if (this.isShifting(caster)) {
                for (Entity entity : worldIn.getAllEntities()) {
                    if (!(entity instanceof Damned)) continue;
                    this.teleportServants(caster, entity);
                }
                for (int i = 0; i < caster.level().random.nextInt(35) + 10; ++i) {
                    worldIn.sendParticles((ParticleOptions)ParticleTypes.POOF, caster.getX(), caster.getEyeY(), caster.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
                }
                worldIn.playSound(null, caster.getX(), caster.getY(), caster.getZ(), SoundEvents.EVOKER_CAST_SPELL, this.getSoundSource(), 1.0f, 1.0f);
            }
        }
    }
}






