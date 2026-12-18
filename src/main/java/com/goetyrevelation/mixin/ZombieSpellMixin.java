/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.Polarice3.Goety.common.effects.GoetyEffects
 *  com.Polarice3.Goety.common.entities.ModEntityType
 *  com.Polarice3.Goety.common.entities.neutral.ZPiglinBruteServant
 *  com.Polarice3.Goety.common.items.ModItems
 *  com.Polarice3.Goety.common.magic.SpellStat
 *  com.Polarice3.Goety.common.magic.SummonSpell
 *  com.Polarice3.Goety.common.magic.spells.necromancy.ZombieSpell
 *  com.Polarice3.Goety.init.ModSounds
 *  com.Polarice3.Goety.utils.BlockFinder
 *  com.Polarice3.Goety.utils.EffectsUtil
 *  com.Polarice3.Goety.utils.MobUtil
 *  net.minecraft.core.BlockPos
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.util.Mth
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.effect.MobEffect
 *  net.minecraft.world.effect.MobEffectInstance
 *  net.minecraft.world.effect.MobEffects
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.EquipmentSlot
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.entity.MobSpawnType
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.Items
 *  net.minecraft.world.level.ItemLike
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.ServerLevelAccessor
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.goetyrevelation.mixin;

import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.common.entities.neutral.ZPiglinBruteServant;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.magic.SpellStat;
import com.Polarice3.Goety.common.magic.SummonSpell;
import com.Polarice3.Goety.common.magic.spells.necromancy.ZombieSpell;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.BlockFinder;
import com.Polarice3.Goety.utils.EffectsUtil;
import com.Polarice3.Goety.utils.MobUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.goetyrevelation.util.ATAHelper;

@Mixin(value={ZombieSpell.class})
public abstract class ZombieSpellMixin
extends SummonSpell {
    @Inject(at={@At(value="HEAD")}, method={"SpellResult"}, cancellable=true, remap=false)
    private void createBrute(ServerLevel worldIn, LivingEntity caster, ItemStack staff, SpellStat spellStat, CallbackInfo ci) {
        if (ATAHelper.hasHalo(caster) && staff.is((Item)ModItems.NETHER_STAFF.get())) {
            ci.cancel();
            this.commonResult(worldIn, caster);
            int i = 1;
            if (staff.is((Item)ModItems.NETHER_STAFF.get()) && !caster.isShiftKeyDown()) {
                i = 2 + caster.level().random.nextInt(4);
            }
            for (int i1 = 0; i1 < i; ++i1) {
                ZPiglinBruteServant blazeServant = new ZPiglinBruteServant((EntityType)ModEntityType.ZPIGLIN_BRUTE_SERVANT.get(), (Level)worldIn);
                BlockPos blockPos = BlockFinder.SummonRadius((BlockPos)caster.blockPosition(), (Entity)blazeServant, (Level)worldIn);
                if (caster.isUnderWater()) {
                    blockPos = BlockFinder.SummonWaterRadius((LivingEntity)caster, (Level)worldIn);
                }
                blazeServant.setTrueOwner(caster);
                blazeServant.moveTo(blockPos, 0.0f, 0.0f);
                MobUtil.moveDownToGround((Entity)blazeServant);
                blazeServant.setPersistenceRequired();
                blazeServant.finalizeSpawn((ServerLevelAccessor)worldIn, caster.level().getCurrentDifficultyAt(caster.blockPosition()), MobSpawnType.MOB_SUMMONED, null);
                if (spellStat.potency > 0) {
                    int boost = Mth.clamp((int)(spellStat.potency - 1), (int)0, (int)10);
                    blazeServant.addEffect(new MobEffectInstance(GoetyEffects.BUFF, EffectsUtil.infiniteEffect(), boost, false, false));
                }
                if (caster.isShiftKeyDown()) {
                    blazeServant.setUpgraded(true);
                    blazeServant.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack((ItemLike)Items.NETHERITE_AXE));
                    blazeServant.setItemSlot(EquipmentSlot.HEAD, new ItemStack((ItemLike)Items.NETHERITE_HELMET));
                    blazeServant.setItemSlot(EquipmentSlot.CHEST, new ItemStack((ItemLike)Items.NETHERITE_CHESTPLATE));
                    blazeServant.setItemSlot(EquipmentSlot.LEGS, new ItemStack((ItemLike)Items.NETHERITE_LEGGINGS));
                    blazeServant.setItemSlot(EquipmentSlot.FEET, new ItemStack((ItemLike)Items.NETHERITE_BOOTS));
                    blazeServant.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, EffectsUtil.infiniteEffect(), 1));
                }
                this.SummonSap(caster, (LivingEntity)blazeServant);
                this.setTarget(caster, (Mob)blazeServant);
                worldIn.addFreshEntity((Entity)blazeServant);
                this.summonAdvancement(caster, caster);
            }
            this.SummonDown(caster);
            worldIn.playSound(null, caster.getX(), caster.getY(), caster.getZ(), (SoundEvent)ModSounds.SUMMON_SPELL_FIERY.get(), this.getSoundSource(), 1.0f, 1.0f);
        }
    }
}






