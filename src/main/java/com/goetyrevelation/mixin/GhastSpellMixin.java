/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.Polarice3.Goety.common.entities.ModEntityType
 *  com.Polarice3.Goety.common.entities.hostile.servants.Malghast
 *  com.Polarice3.Goety.common.magic.SpellStat
 *  com.Polarice3.Goety.common.magic.SummonSpell
 *  com.Polarice3.Goety.common.magic.spells.nether.GhastSpell
 *  com.Polarice3.Goety.config.SpellConfig
 *  com.Polarice3.Goety.utils.EffectsUtil
 *  net.minecraft.core.BlockPos
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.util.Mth
 *  net.minecraft.world.effect.MobEffect
 *  net.minecraft.world.effect.MobEffects
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.entity.MobSpawnType
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.ServerLevelAccessor
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.Redirect
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.goetyrevelation.mixin;

import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.common.entities.hostile.servants.Malghast;
import com.Polarice3.Goety.common.magic.SpellStat;
import com.Polarice3.Goety.common.magic.SummonSpell;
import com.Polarice3.Goety.common.magic.spells.nether.GhastSpell;
import com.Polarice3.Goety.config.SpellConfig;
import com.Polarice3.Goety.utils.EffectsUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.goetyrevelation.util.ATAHelper;

@Mixin(value={GhastSpell.class})
public abstract class GhastSpellMixin
extends SummonSpell {
    @Unique
    LivingEntity allTitlesApostle_1_20_1$user;
    @Unique
    ItemStack allTitlesApostle_1_20_1$stack;
    @Unique
    SpellStat allTitlesApostle_1_20_1$spellStat;

    @Inject(at={@At(value="HEAD")}, method={"SpellResult"}, remap=false)
    private void getSpellUser(ServerLevel worldIn, LivingEntity caster, ItemStack staff, SpellStat spellStat, CallbackInfo ci) {
        this.allTitlesApostle_1_20_1$user = caster;
        this.allTitlesApostle_1_20_1$stack = staff;
        this.allTitlesApostle_1_20_1$spellStat = spellStat;
    }

    @Redirect(at=@At(value="INVOKE", target="Lnet/minecraft/server/level/ServerLevel;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"), method={"SpellResult"})
    private boolean createGhast(ServerLevel instance, Entity p_8837_) {
        if (ATAHelper.hasHalo((LivingEntity)this.allTitlesApostle_1_20_1$user) && this.rightStaff(this.allTitlesApostle_1_20_1$stack)) {
            BlockPos blockpos = this.allTitlesApostle_1_20_1$user.blockPosition().offset(-2 + this.allTitlesApostle_1_20_1$user.getRandom().nextInt(5), 1, -2 + this.allTitlesApostle_1_20_1$user.getRandom().nextInt(5));
            Malghast malghast = new Malghast((EntityType)ModEntityType.MALGHAST.get(), (Level)instance);
            malghast.setTrueOwner((LivingEntity)this.allTitlesApostle_1_20_1$user);
            malghast.moveTo(blockpos, this.allTitlesApostle_1_20_1$user.getYRot(), 0.0f);
            malghast.finalizeSpawn((ServerLevelAccessor)instance, this.allTitlesApostle_1_20_1$user.level().getCurrentDifficultyAt(blockpos), MobSpawnType.MOB_SUMMONED, null);
            this.SummonSap((LivingEntity)this.allTitlesApostle_1_20_1$user, (LivingEntity)malghast);
            int boost = Mth.clamp((int)this.allTitlesApostle_1_20_1$spellStat.potency, (int)0, (int)10);
            malghast.setFireBallDamage((float)(boost - EffectsUtil.getAmplifierPlus((LivingEntity)this.allTitlesApostle_1_20_1$user, (MobEffect)MobEffects.WEAKNESS)));
            float extraBlast = (float)Mth.clamp((int)this.allTitlesApostle_1_20_1$spellStat.potency, (int)0, (int)((Integer)SpellConfig.MaxRadiusLevel.get())) / 2.5f;
            malghast.setExplosionPower(malghast.getExplosionPower() + extraBlast);
            this.setTarget((LivingEntity)this.allTitlesApostle_1_20_1$user, (Mob)malghast);
            p_8837_ = malghast;
        }
        return instance.addFreshEntity(p_8837_);
    }
}






