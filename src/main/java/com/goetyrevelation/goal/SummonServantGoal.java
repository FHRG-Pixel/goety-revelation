/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.Polarice3.Goety.common.entities.ModEntityType
 *  com.Polarice3.Goety.common.entities.ally.spider.CaveSpiderServant
 *  com.Polarice3.Goety.common.entities.ally.undead.WraithServant
 *  com.Polarice3.Goety.common.entities.ally.undead.skeleton.SkeletonServant
 *  com.Polarice3.Goety.common.entities.ally.undead.skeleton.StrayServant
 *  com.Polarice3.Goety.common.entities.ally.undead.zombie.HuskServant
 *  com.Polarice3.Goety.common.entities.boss.Apostle
 *  com.Polarice3.Goety.common.entities.hostile.cultists.SpellCastingCultist
 *  com.Polarice3.Goety.common.entities.hostile.cultists.SpellCastingCultist$SpellType
 *  com.Polarice3.Goety.common.entities.hostile.servants.Inferno
 *  com.Polarice3.Goety.common.entities.hostile.servants.Malghast
 *  com.Polarice3.Goety.common.entities.neutral.Owned
 *  com.Polarice3.Goety.common.entities.neutral.SummonedFlying
 *  com.Polarice3.Goety.common.entities.util.SummonCircle
 *  com.Polarice3.Goety.init.ModSounds
 *  com.Polarice3.Goety.utils.BlockFinder
 *  com.Polarice3.Goety.utils.MathHelper
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.BlockPos$MutableBlockPos
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.MobSpawnType
 *  net.minecraft.world.entity.SpawnGroupData
 *  net.minecraft.world.level.ServerLevelAccessor
 */
package com.goetyrevelation.goal;

import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.common.entities.ally.Summoned;
import com.Polarice3.Goety.common.entities.ally.spider.CaveSpiderServant;
import com.Polarice3.Goety.common.entities.ally.undead.WraithServant;
import com.Polarice3.Goety.common.entities.ally.undead.skeleton.SkeletonServant;
import com.Polarice3.Goety.common.entities.ally.undead.skeleton.StrayServant;
import com.Polarice3.Goety.common.entities.ally.undead.zombie.HuskServant;
import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.Polarice3.Goety.common.entities.hostile.cultists.SpellCastingCultist;
import com.Polarice3.Goety.common.entities.hostile.servants.Inferno;
import com.Polarice3.Goety.common.entities.hostile.servants.Malghast;
import com.Polarice3.Goety.common.entities.neutral.Owned;
import com.Polarice3.Goety.common.entities.neutral.SummonedFlying;
import com.Polarice3.Goety.common.entities.util.SummonCircle;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.BlockFinder;
import com.Polarice3.Goety.utils.MathHelper;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;
import com.goetyrevelation.entity.PhantomServant;
import com.goetyrevelation.goal.CastingGoal;
import com.goetyrevelation.util.ApollyonAbilityHelper;

public class SummonServantGoal
extends CastingGoal {
    Apostle apostle;
    private final Predicate<Owned> RANGED_MINIONS = owned -> (owned instanceof Inferno || owned instanceof Malghast) && owned.getTrueOwner() == this.apostle;

    public SummonServantGoal(SpellCastingCultist mob) {
        super(mob);
        this.apostle = (Apostle)mob;
    }

    @Override
    public boolean canUse() {
        int title = ((ApollyonAbilityHelper)this.apostle).allTitleApostle$getTitleNumber();
        int i = this.apostle.level().getEntitiesOfClass(Owned.class, this.apostle.getBoundingBox().inflate(64.0), this.RANGED_MINIONS).size();
        if (title == 13) {
            return false;
        }
        if (!super.canUse()) {
            return false;
        }
        int cool = this.apostle.spellStart();
        return this.apostle.getCoolDown() >= cool && this.apostle.getSpellCycle() == 3 && !this.apostle.isSettingUpSecond() && this.apostle.getInfernoCoolDown() <= 0 && (i < 6 || i == 11 || i == 12);
    }

    @Override
    protected int getCastingTime() {
        return super.getCastingTime();
    }

    @Override
    public void castSpell() {
        if (!this.apostle.level().isClientSide) {
            int s;
            ServerLevel serverLevel = (ServerLevel)this.apostle.level();
            LivingEntity livingentity = this.apostle.getTarget();
            RandomSource r = this.apostle.getRandom();
            int i = ((ApollyonAbilityHelper)this.apostle).allTitleApostle$getTitleNumber();
            int n = s = i == 12 ? this.apostle.level().random.nextInt(12) : i;
            if (livingentity != null) {
                if (r.nextBoolean()) {
                    if (this.apostle.isSecondPhase()) {
                        int p0 = (12 + r.nextInt(12)) * (r.nextBoolean() ? -1 : 1);
                        int p = (12 + r.nextInt(12)) * (r.nextBoolean() ? -1 : 1);
                        BlockPos.MutableBlockPos blockpos$mutable = this.apostle.blockPosition().mutable().move(p0, 0, p);
                        blockpos$mutable.setX(blockpos$mutable.getX() + r.nextInt(5) - r.nextInt(5));
                        blockpos$mutable.setY((int)BlockFinder.moveDownToGround((Entity)this.apostle));
                        blockpos$mutable.setZ(blockpos$mutable.getZ() + r.nextInt(5) - r.nextInt(5));
                        Malghast summonedentityx = new Malghast((EntityType)ModEntityType.MALGHAST.get(), this.apostle.level());
                        if (serverLevel.noCollision((Entity)summonedentityx, summonedentityx.getBoundingBox().move(blockpos$mutable.above(2)).inflate(0.25))) {
                            summonedentityx.setPos((double)blockpos$mutable.getX(), (double)(blockpos$mutable.getY() + 2), (double)blockpos$mutable.getZ());
                        } else {
                            blockpos$mutable = this.apostle.blockPosition().mutable();
                            summonedentityx.setPos((double)blockpos$mutable.getX(), (double)(blockpos$mutable.getY() + 2), (double)blockpos$mutable.getZ());
                        }
                        summonedentityx.setTrueOwner((LivingEntity)this.apostle);
                        summonedentityx.setLimitedLife(60 * (90 + this.apostle.level().random.nextInt(180)));
                        summonedentityx.finalizeSpawn((ServerLevelAccessor)serverLevel, this.apostle.level().getCurrentDifficultyAt(blockpos$mutable.above(2)), MobSpawnType.MOB_SUMMONED, null);
                        summonedentityx.setTarget(livingentity);
                        SummonCircle summonCirclex = new SummonCircle(this.apostle.level(), (BlockPos)blockpos$mutable, (Entity)summonedentityx, false, false, (LivingEntity)this.apostle);
                        this.apostle.level().addFreshEntity((Entity)summonCirclex);
                    } else {
                        BlockPos blockpos = this.apostle.blockPosition();
                        if (s == 2) {
                            CaveSpiderServant summonedentity = new CaveSpiderServant((EntityType)ModEntityType.CAVE_SPIDER_SERVANT.get(), this.apostle.level());
                            summonedentity.moveTo(blockpos, 0.0f, 0.0f);
                            ((com.Polarice3.Goety.api.entities.IOwned)summonedentity).setTrueOwner((LivingEntity)this.apostle);
                            ((com.Polarice3.Goety.api.entities.IOwned)summonedentity).setLimitedLife(60 * (90 + this.apostle.level().random.nextInt(180)));
                            ((com.Polarice3.Goety.api.entities.ally.IServant)summonedentity).setUpgraded(true);
                            summonedentity.finalizeSpawn((ServerLevelAccessor)serverLevel, this.apostle.level().getCurrentDifficultyAt(blockpos), MobSpawnType.MOB_SUMMONED, null);
                            summonedentity.setTarget(livingentity);
                            // 原实现此处构造了 PhantomServant 却从未 addFreshEntity，属于无条件浪费。
                            SummonCircle summonCircle = new SummonCircle(this.apostle.level(), blockpos, (Entity)summonedentity, false, true, (LivingEntity)this.apostle);
                            this.apostle.level().addFreshEntity((Entity)summonCircle);
                            this.apostle.setInfernoCoolDown(MathHelper.secondsToTicks((int)45));
                        } else {
                            Mob summonedentity = new Inferno((EntityType)ModEntityType.INFERNO.get(), this.apostle.level());
                            if (s == 7) {
                                summonedentity = new HuskServant((EntityType)ModEntityType.HUSK_SERVANT.get(), this.apostle.level());
                            } else if (s == 9) {
                                summonedentity = new WraithServant((EntityType)ModEntityType.WRAITH_SERVANT.get(), this.apostle.level());
                            } else if (s == 3) {
                                summonedentity = new SkeletonServant((EntityType)ModEntityType.SKELETON_SERVANT.get(), this.apostle.level());
                            } else if (s == 8) {
                                summonedentity = new StrayServant((EntityType)ModEntityType.STRAY_SERVANT.get(), this.apostle.level());
                            }
                            summonedentity.moveTo(blockpos, 0.0f, 0.0f);
                            ((com.Polarice3.Goety.api.entities.IOwned)summonedentity).setTrueOwner((LivingEntity)this.apostle);
                            ((com.Polarice3.Goety.api.entities.IOwned)summonedentity).setLimitedLife(60 * (90 + this.apostle.level().random.nextInt(180)));
                            ((com.Polarice3.Goety.api.entities.ally.IServant)summonedentity).setUpgraded(true);
                            summonedentity.finalizeSpawn((ServerLevelAccessor)serverLevel, this.apostle.level().getCurrentDifficultyAt(blockpos), MobSpawnType.MOB_SUMMONED, null);
                            summonedentity.setTarget(livingentity);
                            PhantomServant phantomServant = new PhantomServant((EntityType<? extends SummonedFlying>)((EntityType)com.goetyrevelation.entity.ModEntityTypes.PHANTOM_SERVANT.get()), this.apostle.level());
                            phantomServant.setTrueOwner((LivingEntity)this.apostle);
                            phantomServant.setLimitedLife(60 * (90 + this.apostle.level().random.nextInt(180)));
                            phantomServant.finalizeSpawn((ServerLevelAccessor)serverLevel, this.apostle.level().getCurrentDifficultyAt(blockpos.above(2)), MobSpawnType.MOB_SUMMONED, null);
                            phantomServant.setTarget(livingentity);
                            SummonCircle summonCircle = new SummonCircle(this.apostle.level(), blockpos, (Entity)summonedentity, false, true, (LivingEntity)this.apostle);
                            if (s == 4) {
                                summonCircle = new SummonCircle(this.apostle.level(), blockpos, (Entity)phantomServant, false, true, (LivingEntity)this.apostle);
                            }
                            this.apostle.level().addFreshEntity((Entity)summonCircle);
                            this.apostle.setInfernoCoolDown(MathHelper.secondsToTicks((int)45));
                        }
                    }
                } else {
                    int p0 = this.apostle.isInNether() ? 2 : 1;
                    for (int p = 0; p < p0 + r.nextInt(1 + p0); ++p) {
                        Mob summonedentityxx;
                        int k = (12 + r.nextInt(12)) * (r.nextBoolean() ? -1 : 1);
                        int l = (12 + r.nextInt(12)) * (r.nextBoolean() ? -1 : 1);
                        BlockPos.MutableBlockPos blockpos$mutablex = this.apostle.blockPosition().mutable().move(k, 0, l);
                        blockpos$mutablex.setX(blockpos$mutablex.getX() + r.nextInt(5) - r.nextInt(5));
                        blockpos$mutablex.setY((int)BlockFinder.moveDownToGround((Entity)this.apostle));
                        blockpos$mutablex.setZ(blockpos$mutablex.getZ() + r.nextInt(5) - r.nextInt(5));
                        if (s == 2) {
                            summonedentityxx = new CaveSpiderServant((EntityType)ModEntityType.CAVE_SPIDER_SERVANT.get(), this.apostle.level());
                            summonedentityxx.moveTo((BlockPos)blockpos$mutablex, 0.0f, 0.0f);
                            ((com.Polarice3.Goety.api.entities.IOwned)summonedentityxx).setTrueOwner((LivingEntity)this.apostle);
                            ((com.Polarice3.Goety.api.entities.IOwned)summonedentityxx).setLimitedLife(60 * (90 + this.apostle.level().random.nextInt(180)));
                            summonedentityxx.finalizeSpawn((ServerLevelAccessor)serverLevel, this.apostle.level().getCurrentDifficultyAt((BlockPos)blockpos$mutablex), MobSpawnType.MOB_SUMMONED, null);
                            summonedentityxx.setTarget(livingentity);
                            SummonCircle summonCirclexx = new SummonCircle(this.apostle.level(), (BlockPos)blockpos$mutablex, (Entity)summonedentityxx, false, true, (LivingEntity)this.apostle);
                            this.apostle.level().addFreshEntity((Entity)summonCirclexx);
                            continue;
                        }
                        summonedentityxx = new Inferno((EntityType)ModEntityType.INFERNO.get(), this.apostle.level());
                        if (s == 7) {
                            summonedentityxx = new HuskServant((EntityType)ModEntityType.HUSK_SERVANT.get(), this.apostle.level());
                        } else if (s == 9) {
                            summonedentityxx = new WraithServant((EntityType)ModEntityType.WRAITH_SERVANT.get(), this.apostle.level());
                        } else if (s == 3) {
                            summonedentityxx = new SkeletonServant((EntityType)ModEntityType.SKELETON_SERVANT.get(), this.apostle.level());
                        } else if (s == 8) {
                            summonedentityxx = new StrayServant((EntityType)ModEntityType.STRAY_SERVANT.get(), this.apostle.level());
                        }
                        Malghast malghast = new Malghast((EntityType)ModEntityType.MALGHAST.get(), this.apostle.level());
                        malghast.setTrueOwner((LivingEntity)this.apostle);
                        malghast.setLimitedLife(60 * (90 + this.apostle.level().random.nextInt(180)));
                        malghast.finalizeSpawn((ServerLevelAccessor)serverLevel, this.apostle.level().getCurrentDifficultyAt(blockpos$mutablex.above(2)), MobSpawnType.MOB_SUMMONED, null);
                        malghast.setTarget(livingentity);
                        PhantomServant phantomServant = new PhantomServant((EntityType<? extends SummonedFlying>)((EntityType)com.goetyrevelation.entity.ModEntityTypes.PHANTOM_SERVANT.get()), this.apostle.level());
                        phantomServant.setTrueOwner((LivingEntity)this.apostle);
                        phantomServant.setLimitedLife(60 * (90 + this.apostle.level().random.nextInt(180)));
                        phantomServant.finalizeSpawn((ServerLevelAccessor)serverLevel, this.apostle.level().getCurrentDifficultyAt(blockpos$mutablex.above(2)), MobSpawnType.MOB_SUMMONED, null);
                        phantomServant.setTarget(livingentity);
                        summonedentityxx.moveTo((BlockPos)blockpos$mutablex, 0.0f, 0.0f);
                        ((com.Polarice3.Goety.api.entities.IOwned)summonedentityxx).setTrueOwner((LivingEntity)this.apostle);
                        ((com.Polarice3.Goety.api.entities.IOwned)summonedentityxx).setLimitedLife(60 * (90 + this.apostle.level().random.nextInt(180)));
                        summonedentityxx.finalizeSpawn((ServerLevelAccessor)serverLevel, this.apostle.level().getCurrentDifficultyAt((BlockPos)blockpos$mutablex), MobSpawnType.MOB_SUMMONED, null);
                        summonedentityxx.setTarget(livingentity);
                        SummonCircle summonCirclexx = new SummonCircle(this.apostle.level(), (BlockPos)blockpos$mutablex, (Entity)summonedentityxx, false, true, (LivingEntity)this.apostle);
                        if (s == 1 && this.apostle.isSecondPhase()) {
                            summonCirclexx = new SummonCircle(this.apostle.level(), (BlockPos)blockpos$mutablex, (Entity)malghast, false, true, (LivingEntity)this.apostle);
                        } else if (s == 4) {
                            summonCirclexx = new SummonCircle(this.apostle.level(), (BlockPos)blockpos$mutablex, (Entity)phantomServant, false, true, (LivingEntity)this.apostle);
                        }
                        this.apostle.level().addFreshEntity((Entity)summonCirclexx);
                    }
                    this.apostle.setInfernoCoolDown(MathHelper.secondsToTicks((int)45));
                }
                this.apostle.postSpellCast();
            }
        }
    }

    @Override
    protected SoundEvent getSpellPrepareSound() {
        return (SoundEvent)ModSounds.APOSTLE_PREPARE_SUMMON.get();
    }

    @Override
    protected SpellCastingCultist.SpellType getSpellType() {
        return SpellCastingCultist.SpellType.RANGED;
    }
}










