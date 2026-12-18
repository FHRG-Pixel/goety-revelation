/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.Polarice3.Goety.common.entities.neutral.SummonedFlying
 *  javax.annotation.Nullable
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Vec3i
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.util.Mth
 *  net.minecraft.world.DifficultyInstance
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityDimensions
 *  net.minecraft.world.entity.EntitySelector
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.entity.MobSpawnType
 *  net.minecraft.world.entity.MobType
 *  net.minecraft.world.entity.Pose
 *  net.minecraft.world.entity.SpawnGroupData
 *  net.minecraft.world.entity.ai.attributes.AttributeSupplier$Builder
 *  net.minecraft.world.entity.ai.attributes.Attributes
 *  net.minecraft.world.entity.ai.control.BodyRotationControl
 *  net.minecraft.world.entity.ai.control.LookControl
 *  net.minecraft.world.entity.ai.control.MoveControl
 *  net.minecraft.world.entity.ai.goal.Goal
 *  net.minecraft.world.entity.ai.goal.Goal$Flag
 *  net.minecraft.world.entity.ai.targeting.TargetingConditions
 *  net.minecraft.world.entity.animal.Cat
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.ServerLevelAccessor
 *  net.minecraft.world.level.levelgen.Heightmap$Types
 *  net.minecraft.world.phys.Vec3
 */
package com.goetyrevelation.entity;

import com.Polarice3.Goety.common.entities.neutral.SummonedFlying;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class PhantomServant
extends SummonedFlying {
    public static final int TICKS_PER_FLAP = Mth.ceil((float)24.166098f);
    private static final EntityDataAccessor<Integer> ID_SIZE = SynchedEntityData.defineId(PhantomServant.class, (EntityDataSerializer)EntityDataSerializers.INT);
    Vec3 moveTargetPoint = Vec3.ZERO;
    BlockPos anchorPoint = BlockPos.ZERO;
    AttackPhase attackPhase = AttackPhase.CIRCLE;

    public PhantomServant(EntityType<? extends SummonedFlying> type, Level worldIn) {
        super(type, worldIn);
        this.xpReward = 5;
        this.moveControl = new PhantomServantMoveControl((Mob)this);
        this.lookControl = new PhantomServantLookControl((Mob)this);
    }

    public boolean isFlapping() {
        return (this.getUniqueFlapTickOffset() + this.tickCount) % TICKS_PER_FLAP == 0;
    }

    protected BodyRotationControl createBodyControl() {
        return new PhantomServantBodyRotationControl((Mob)this);
    }

    protected void registerGoals() {
        this.goalSelector.addGoal(1, (Goal)new PhantomServantAttackStrategyGoal());
        this.goalSelector.addGoal(2, (Goal)new PhantomServantSweepAttackGoal());
        this.goalSelector.addGoal(3, (Goal)new PhantomServantCircleAroundAnchorGoal());
        this.targetSelector.addGoal(1, (Goal)new PhantomServantAttackPlayerTargetGoal());
    }

    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ID_SIZE, 0);
    }

    public static AttributeSupplier.Builder setCustomAttributes() {
        return Mob.createMobAttributes().add(Attributes.ATTACK_DAMAGE, 2.0).add(Attributes.ARMOR_TOUGHNESS, 0.0).add(Attributes.MOVEMENT_SPEED, 0.6999999997901).add(Attributes.ARMOR, 0.0).add(Attributes.MAX_HEALTH, 20.0);
    }

    public void setPhantomServantSize(int p_33109_) {
        this.entityData.set(ID_SIZE, Mth.clamp((int)p_33109_, (int)0, (int)64));
    }

    private void updatePhantomServantSizeInfo() {
        this.refreshDimensions();
        this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue((double)(6 + this.getPhantomServantSize()));
    }

    public int getPhantomServantSize() {
        return (Integer)this.entityData.get(ID_SIZE);
    }

    protected float getStandingEyeHeight(Pose p_33136_, EntityDimensions p_33137_) {
        return p_33137_.height() * 0.35f;
    }

    public void onSyncedDataUpdated(EntityDataAccessor<?> p_33134_) {
        if (ID_SIZE.equals(p_33134_)) {
            this.updatePhantomServantSizeInfo();
        }
        super.onSyncedDataUpdated(p_33134_);
    }

    public int getUniqueFlapTickOffset() {
        return this.getId() * 3;
    }

    protected boolean shouldDespawnInPeaceful() {
        return true;
    }

    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            float f = Mth.cos((float)((float)(this.getUniqueFlapTickOffset() + this.tickCount) * 7.448451f * ((float)Math.PI / 180) + (float)Math.PI));
            float f1 = Mth.cos((float)((float)(this.getUniqueFlapTickOffset() + this.tickCount + 1) * 7.448451f * ((float)Math.PI / 180) + (float)Math.PI));
            if (f > 0.0f && f1 <= 0.0f) {
                this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.PHANTOM_FLAP, this.getSoundSource(), 0.95f + this.random.nextFloat() * 0.05f, 0.95f + this.random.nextFloat() * 0.05f, false);
            }
            int i = this.getPhantomServantSize();
            float f2 = Mth.cos((float)(this.getYRot() * ((float)Math.PI / 180))) * (1.3f + 0.21f * (float)i);
            float f3 = Mth.sin((float)(this.getYRot() * ((float)Math.PI / 180))) * (1.3f + 0.21f * (float)i);
            float f4 = (0.3f + f * 0.45f) * ((float)i * 0.2f + 1.0f);
            this.level().addParticle((ParticleOptions)ParticleTypes.MYCELIUM, this.getX() + (double)f2, this.getY() + (double)f4, this.getZ() + (double)f3, 0.0, 0.0, 0.0);
            this.level().addParticle((ParticleOptions)ParticleTypes.MYCELIUM, this.getX() - (double)f2, this.getY() + (double)f4, this.getZ() - (double)f3, 0.0, 0.0, 0.0);
        }
    }

    public void aiStep() {
        if (this.isAlive() && this.isSunBurnTick()) {
            this.igniteForSeconds(8);
        }
        super.aiStep();
    }

    protected void customServerAiStep() {
        super.customServerAiStep();
    }

    public SpawnGroupData finalizeSpawn(ServerLevelAccessor p_33126_, DifficultyInstance p_33127_, MobSpawnType p_33128_, @Nullable SpawnGroupData p_33129_) {
        this.anchorPoint = this.blockPosition().above(5);
        this.setPhantomServantSize(0);
        return super.finalizeSpawn(p_33126_, p_33127_, p_33128_, p_33129_);
    }

    public void readAdditionalSaveData(CompoundTag p_33132_) {
        super.readAdditionalSaveData(p_33132_);
        if (p_33132_.contains("AX")) {
            this.anchorPoint = new BlockPos(p_33132_.getInt("AX"), p_33132_.getInt("AY"), p_33132_.getInt("AZ"));
        }
        this.setPhantomServantSize(p_33132_.getInt("Size"));
    }

    public void addAdditionalSaveData(CompoundTag p_33141_) {
        super.addAdditionalSaveData(p_33141_);
        p_33141_.putInt("AX", this.anchorPoint.getX());
        p_33141_.putInt("AY", this.anchorPoint.getY());
        p_33141_.putInt("AZ", this.anchorPoint.getZ());
        p_33141_.putInt("Size", this.getPhantomServantSize());
    }

    public boolean shouldRenderAtSqrDistance(double p_33107_) {
        return true;
    }

    public SoundSource getSoundSource() {
        return SoundSource.HOSTILE;
    }

    protected SoundEvent getAmbientSound() {
        return SoundEvents.PHANTOM_AMBIENT;
    }

    protected SoundEvent getHurtSound(DamageSource p_33152_) {
        return SoundEvents.PHANTOM_HURT;
    }

    protected SoundEvent getDeathSound() {
        return SoundEvents.PHANTOM_DEATH;
    }

    protected float getSoundVolume() {
        return 1.0f;
    }

    public boolean canAttackType(EntityType<?> p_33111_) {
        return true;
    }

    public double getPassengersRidingOffset() {
        return this.getEyeHeight();
    }

    static enum AttackPhase {
        CIRCLE,
        SWOOP;

    }

    class PhantomServantMoveControl
    extends MoveControl {
        private float speed;

        public PhantomServantMoveControl(Mob p_33241_) {
            super(p_33241_);
            this.speed = 0.1f;
        }

        public void tick() {
            if (PhantomServant.this.horizontalCollision) {
                PhantomServant.this.setYRot(PhantomServant.this.getYRot() + 180.0f);
                this.speed = 0.1f;
            }
            double d0 = PhantomServant.this.moveTargetPoint.x - PhantomServant.this.getX();
            double d1 = PhantomServant.this.moveTargetPoint.y - PhantomServant.this.getY();
            double d2 = PhantomServant.this.moveTargetPoint.z - PhantomServant.this.getZ();
            double d3 = Math.sqrt(d0 * d0 + d2 * d2);
            if (Math.abs(d3) > (double)1.0E-5f) {
                double d4 = 1.0 - Math.abs(d1 * (double)0.7f) / d3;
                d3 = Math.sqrt((d0 *= d4) * d0 + (d2 *= d4) * d2);
                double d5 = Math.sqrt(d0 * d0 + d2 * d2 + d1 * d1);
                float f = PhantomServant.this.getYRot();
                float f1 = (float)Mth.atan2((double)d2, (double)d0);
                float f2 = Mth.wrapDegrees((float)(PhantomServant.this.getYRot() + 90.0f));
                float f3 = Mth.wrapDegrees((float)(f1 * 57.295776f));
                PhantomServant.this.setYRot(Mth.approachDegrees((float)f2, (float)f3, (float)4.0f) - 90.0f);
                PhantomServant.this.yBodyRot = PhantomServant.this.getYRot();
                this.speed = Mth.degreesDifferenceAbs((float)f, (float)PhantomServant.this.getYRot()) < 3.0f ? Mth.approach((float)this.speed, (float)1.8f, (float)(0.005f * (1.8f / this.speed))) : Mth.approach((float)this.speed, (float)0.2f, (float)0.025f);
                float f4 = (float)(-(Mth.atan2((double)(-d1), (double)d3) * 57.2957763671875));
                PhantomServant.this.setXRot(f4);
                float f5 = PhantomServant.this.getYRot() + 90.0f;
                double d6 = (double)(this.speed * Mth.cos((float)(f5 * ((float)Math.PI / 180)))) * Math.abs(d0 / d5);
                double d7 = (double)(this.speed * Mth.sin((float)(f5 * ((float)Math.PI / 180)))) * Math.abs(d2 / d5);
                double d8 = (double)(this.speed * Mth.sin((float)(f4 * ((float)Math.PI / 180)))) * Math.abs(d1 / d5);
                Vec3 vec3 = PhantomServant.this.getDeltaMovement();
                PhantomServant.this.setDeltaMovement(vec3.add(new Vec3(d6, d8, d7).subtract(vec3).scale(0.2)));
            }
        }
    }

    class PhantomServantLookControl
    extends LookControl {
        public PhantomServantLookControl(Mob p_33235_) {
            super(p_33235_);
        }

        public void tick() {
        }
    }

    class PhantomServantBodyRotationControl
    extends BodyRotationControl {
        public PhantomServantBodyRotationControl(Mob p_33216_) {
            super(p_33216_);
        }

        public void clientTick() {
            PhantomServant.this.yHeadRot = PhantomServant.this.yBodyRot;
            PhantomServant.this.yBodyRot = PhantomServant.this.getYRot();
        }
    }

    class PhantomServantAttackStrategyGoal
    extends Goal {
        private int nextSweepTick;

        PhantomServantAttackStrategyGoal() {
        }

        public boolean canUse() {
            LivingEntity livingentity = PhantomServant.this.getTarget();
            return livingentity != null ? PhantomServant.this.canAttack(livingentity, TargetingConditions.DEFAULT) : false;
        }

        public void start() {
            this.nextSweepTick = this.adjustedTickDelay(10);
            PhantomServant.this.attackPhase = AttackPhase.CIRCLE;
            this.setAnchorAboveTarget();
        }

        public void stop() {
            PhantomServant.this.anchorPoint = PhantomServant.this.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, PhantomServant.this.anchorPoint).above(10 + PhantomServant.this.random.nextInt(20));
        }

        public void tick() {
            if (PhantomServant.this.attackPhase == AttackPhase.CIRCLE) {
                --this.nextSweepTick;
                if (this.nextSweepTick <= 0) {
                    PhantomServant.this.attackPhase = AttackPhase.SWOOP;
                    this.setAnchorAboveTarget();
                    this.nextSweepTick = this.adjustedTickDelay((8 + PhantomServant.this.random.nextInt(4)) * 20);
                    PhantomServant.this.playSound(SoundEvents.PHANTOM_SWOOP, 10.0f, 0.95f + PhantomServant.this.random.nextFloat() * 0.1f);
                }
            }
        }

        private void setAnchorAboveTarget() {
            LivingEntity target = PhantomServant.this.getTarget();
            if (target == null) {
                return;
            }
            PhantomServant.this.anchorPoint = target.blockPosition().above(20 + PhantomServant.this.random.nextInt(20));
            if (PhantomServant.this.anchorPoint.getY() < PhantomServant.this.level().getSeaLevel()) {
                PhantomServant.this.anchorPoint = new BlockPos(PhantomServant.this.anchorPoint.getX(), PhantomServant.this.level().getSeaLevel() + 1, PhantomServant.this.anchorPoint.getZ());
            }
        }
    }

    class PhantomServantSweepAttackGoal
    extends PhantomServantMoveTargetGoal {
        private static final int CAT_SEARCH_TICK_DELAY = 20;
        private boolean isScaredOfCat;
        private int catSearchTick;

        PhantomServantSweepAttackGoal() {
        }

        public boolean canUse() {
            return PhantomServant.this.getTarget() != null && PhantomServant.this.attackPhase == AttackPhase.SWOOP;
        }

        public boolean canContinueToUse() {
            LivingEntity livingentity = PhantomServant.this.getTarget();
            if (livingentity == null) {
                return false;
            }
            if (!livingentity.isAlive()) {
                return false;
            }
            if (livingentity instanceof Player) {
                Player player = (Player)livingentity;
                if (livingentity.isSpectator() || player.isCreative()) {
                    return false;
                }
            }
            if (!this.canUse()) {
                return false;
            }
            if (PhantomServant.this.tickCount > this.catSearchTick) {
                this.catSearchTick = PhantomServant.this.tickCount + 20;
                List<Cat> list = PhantomServant.this.level().getEntitiesOfClass(Cat.class, PhantomServant.this.getBoundingBox().inflate(16.0), EntitySelector.ENTITY_STILL_ALIVE);
                for (Cat cat : list) {
                    cat.hiss();
                }
                this.isScaredOfCat = !list.isEmpty();
            }
            return !this.isScaredOfCat;
        }

        public void start() {
        }

        public void stop() {
            PhantomServant.this.setTarget(null);
            PhantomServant.this.attackPhase = AttackPhase.CIRCLE;
        }

        public void tick() {
            LivingEntity livingentity = PhantomServant.this.getTarget();
            if (livingentity != null) {
                PhantomServant.this.moveTargetPoint = new Vec3(livingentity.getX(), livingentity.getY(0.5), livingentity.getZ());
                if (PhantomServant.this.getBoundingBox().inflate((double)0.2f).intersects(livingentity.getBoundingBox())) {
                    PhantomServant.this.doHurtTarget((Entity)livingentity);
                    PhantomServant.this.attackPhase = AttackPhase.CIRCLE;
                    if (!PhantomServant.this.isSilent()) {
                        PhantomServant.this.level().levelEvent(1039, PhantomServant.this.blockPosition(), 0);
                    }
                } else if (PhantomServant.this.horizontalCollision || PhantomServant.this.hurtTime > 0) {
                    PhantomServant.this.attackPhase = AttackPhase.CIRCLE;
                }
            }
        }
    }

    class PhantomServantCircleAroundAnchorGoal
    extends PhantomServantMoveTargetGoal {
        private float angle;
        private float distance;
        private float height;
        private float clockwise;

        PhantomServantCircleAroundAnchorGoal() {
        }

        public boolean canUse() {
            return PhantomServant.this.getTarget() == null || PhantomServant.this.attackPhase == AttackPhase.CIRCLE;
        }

        public void start() {
            this.distance = 5.0f + PhantomServant.this.random.nextFloat() * 10.0f;
            this.height = -4.0f + PhantomServant.this.random.nextFloat() * 9.0f;
            this.clockwise = PhantomServant.this.random.nextBoolean() ? 1.0f : -1.0f;
            this.selectNext();
        }

        public void tick() {
            if (PhantomServant.this.random.nextInt(this.adjustedTickDelay(350)) == 0) {
                this.height = -4.0f + PhantomServant.this.random.nextFloat() * 9.0f;
            }
            if (PhantomServant.this.random.nextInt(this.adjustedTickDelay(250)) == 0) {
                this.distance += 1.0f;
                if (this.distance > 15.0f) {
                    this.distance = 5.0f;
                    this.clockwise = -this.clockwise;
                }
            }
            if (PhantomServant.this.random.nextInt(this.adjustedTickDelay(450)) == 0) {
                this.angle = PhantomServant.this.random.nextFloat() * 2.0f * (float)Math.PI;
                this.selectNext();
            }
            if (this.touchingTarget()) {
                this.selectNext();
            }
            if (PhantomServant.this.moveTargetPoint.y < PhantomServant.this.getY() && !PhantomServant.this.level().isEmptyBlock(PhantomServant.this.blockPosition().below(1))) {
                this.height = Math.max(1.0f, this.height);
                this.selectNext();
            }
            if (PhantomServant.this.moveTargetPoint.y > PhantomServant.this.getY() && !PhantomServant.this.level().isEmptyBlock(PhantomServant.this.blockPosition().above(1))) {
                this.height = Math.min(-1.0f, this.height);
                this.selectNext();
            }
        }

        private void selectNext() {
            if (BlockPos.ZERO.equals(PhantomServant.this.anchorPoint)) {
                PhantomServant.this.anchorPoint = PhantomServant.this.blockPosition();
            }
            this.angle += this.clockwise * 15.0f * ((float)Math.PI / 180);
            PhantomServant.this.moveTargetPoint = Vec3.atLowerCornerOf((Vec3i)PhantomServant.this.anchorPoint).add((double)(this.distance * Mth.cos((float)this.angle)), (double)(-4.0f + this.height), (double)(this.distance * Mth.sin((float)this.angle)));
        }
    }

    class PhantomServantAttackPlayerTargetGoal
    extends Goal {
        private final TargetingConditions attackTargeting = TargetingConditions.forCombat().range(64.0);
        private int nextScanTick = PhantomServantAttackPlayerTargetGoal.reducedTickDelay((int)20);

        PhantomServantAttackPlayerTargetGoal() {
        }

        /**
         * 旧实现每 3 秒选一次最近的玩家，会主动攻击其他玩家。
         * 现在只跟随主人的敌人：优先主人当前目标/最近攻击者，其次扫描正在攻击主人的敌对生物，
         * 并显式排除玩家与友方。
         */
        public boolean canUse() {
            if (this.nextScanTick > 0) {
                --this.nextScanTick;
                return false;
            }
            // 每 20 tick 选一次靶；旧代码 reducedTickDelay(60) 实际是 30 tick，且只扫玩家，会长时间空窗。
            this.nextScanTick = PhantomServantAttackPlayerTargetGoal.reducedTickDelay((int)40);
            LivingEntity owner = PhantomServant.this.getTrueOwner();
            if (owner == null) {
                return false;
            }

            // 1) 主人的当前目标 / 最近攻击者。
            //    注意：getLastHurtMob() 是「主人最后攻击的生物」，getLastHurtByMob() 才是「最近攻击主人的生物」。
            LivingEntity preferred = null;
            if (owner instanceof Mob mob) {
                preferred = mob.getTarget();
            }
            if (preferred == null) {
                preferred = owner.getLastHurtByMob();
            }
            if (preferred == null) {
                preferred = owner.getLastHurtMob();
            }
            if (this.isValidEnemy(owner, preferred)
                    && PhantomServant.this.canAttack(preferred, TargetingConditions.DEFAULT)) {
                this.assignTarget(preferred);
                return true;
            }

            // 2) 正在攻击主人的敌对生物。扫描以主人为中心，而不是以幻翼自己（它可能在 20+ 格高空）。
            AABB ownerArea = owner.getBoundingBox().inflate(32.0D, 32.0D, 32.0D);
            for (Mob candidate : PhantomServant.this.level().getEntitiesOfClass(Mob.class, ownerArea,
                    mob -> mob != owner && mob.isAlive() && mob.getTarget() == owner)) {
                if (!this.isValidEnemy(owner, candidate)
                        || !PhantomServant.this.canAttack(candidate, TargetingConditions.DEFAULT)) {
                    continue;
                }
                this.assignTarget(candidate);
                return true;
            }

            // 3) 兜底：主人 24 格内最近的敌对生物（仍排除玩家/同主召唤物）。
            LivingEntity nearest = null;
            double bestDistance = Double.MAX_VALUE;
            AABB hostileArea = owner.getBoundingBox().inflate(24.0D, 24.0D, 24.0D);
            for (Mob candidate : PhantomServant.this.level().getEntitiesOfClass(Mob.class, hostileArea)) {
                if (!(candidate instanceof Enemy)
                        || !this.isValidEnemy(owner, candidate)
                        || !PhantomServant.this.canAttack(candidate, TargetingConditions.DEFAULT)) {
                    continue;
                }
                double distance = candidate.distanceToSqr(owner);
                if (distance < bestDistance) {
                    bestDistance = distance;
                    nearest = candidate;
                }
            }
            if (nearest != null) {
                this.assignTarget(nearest);
                return true;
            }
            return false;
        }

        /**
         * {@code Summoned#setTarget} 在「守卫区域」模式下会静默拒绝区域外的目标。
         * 这里已经通过 owner/友方校验，若目标没被接受则显式接管（被安抚时仍禁止）。
         */
        private void assignTarget(LivingEntity candidate) {
            PhantomServant.this.setTarget(candidate);
            if (PhantomServant.this.getTarget() != candidate
                    && PhantomServant.this.getPacifyTick() <= 0) {
                PhantomServant.this.overrideSetTarget(candidate);
            }
        }

        private boolean isValidEnemy(@Nullable LivingEntity owner, @Nullable LivingEntity candidate) {
            if (candidate == null || candidate == owner || candidate == PhantomServant.this
                    || !candidate.isAlive() || candidate.isSpectator()) {
                return false;
            }
            // 明确排除玩家：仆从只替主人打敌人，不主动 PVP
            if (candidate instanceof Player) {
                return false;
            }
            if (candidate instanceof com.Polarice3.Goety.api.entities.IOwned owned
                    && owned.getTrueOwner() == owner) {
                return false;
            }
            if (candidate instanceof net.minecraft.world.entity.OwnableEntity ownable
                    && ownable.getOwner() == owner) {
                return false;
            }
            return !com.Polarice3.Goety.utils.MobUtil.areAllies(candidate, owner);
        }

        public boolean canContinueToUse() {
            LivingEntity livingentity = PhantomServant.this.getTarget();
            if (!this.isValidEnemy(PhantomServant.this.getTrueOwner(), livingentity)) {
                return false;
            }
            return PhantomServant.this.canAttack(livingentity, TargetingConditions.DEFAULT);
        }
    }

    abstract class PhantomServantMoveTargetGoal
    extends Goal {
        public PhantomServantMoveTargetGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        protected boolean touchingTarget() {
            return PhantomServant.this.moveTargetPoint.distanceToSqr(PhantomServant.this.getX(), PhantomServant.this.getY(), PhantomServant.this.getZ()) < 4.0;
        }
    }
}






