package com.goetyrevelation.entity;

import com.Polarice3.Goety.api.entities.IOwned;
import com.goetyrevelation.death.DeathPerformance;
import com.goetyrevelation.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;

/**
 * 星辰之矢（原作 revelationfix 的 {@code StarArrow}）。
 * <p>
 * 终末之环佩戴者使用凋灵骷髅法术时替代普通凋灵之首发射的追踪星矢：
 * 带随机星辉颜色与持续拖尾，只锁定主人的敌人；命中施加四种负面效果，
 * 并在落点对半径内敌人结算一次基于主人攻击力的范围伤害与概率禁疗，
 * 随后进入隐形的消散阶段。行为数值与原作保持一致。
 */
public class StarArrowEntity extends WitherSkull {

    private static final EntityDataAccessor<Integer> DATA_COLOR =
            SynchedEntityData.defineId(StarArrowEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_STAR_SIZE =
            SynchedEntityData.defineId(StarArrowEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_DAMAGE_MULTIPLIER =
            SynchedEntityData.defineId(StarArrowEntity.class, EntityDataSerializers.FLOAT);

    /** 星矢隐形消散阶段的持续 tick（原作 {@code maxTrialLife}）。 */
    public static final int MAX_LIFE = 53;
    /** 原作：飞行超过 100 tick 后强制进入消散阶段。 */
    private static final int FORCED_DISSOLVE_TICK = 100;
    /** 索敌前向距离。 */
    private static final double SEEK_DISTANCE = 5.0D;
    /** 索敌锥角（半角 30°）。 */
    private static final double SEEK_HALF_ANGLE = 0.5235987755982988D;
    private static final double SEEK_THRESHOLD = 0.5D;

    private static final String TAG_EXPLODED = "exploded";
    private static final String TAG_DISSOLVED = "StarDissolved";

    /** 预置的星辉配色（参考原作的随机 RGB）。 */
    private static final int[] STAR_COLORS = {
            0xFFF2C4, 0xFFD37A, 0xFF9C5C, 0x9CD8FF, 0x6C8CFF, 0xC59CFF, 0xFFFFFF, 0xFF7FB0
    };

    private int targetId = -1;
    private boolean invisibleStar;
    private int trailLifeTime = MAX_LIFE;

    public StarArrowEntity(EntityType<? extends WitherSkull> type, Level level) {
        super(type, level);
        this.setDangerous(false);
    }

    public StarArrowEntity(Level level, LivingEntity owner, double dx, double dy, double dz) {
        this(ModEntityTypes.STAR_ARROW.get(), level);
        this.setOwner(owner);
        Vec3 start = owner.getEyePosition().add(owner.getLookAngle().scale(0.4D));
        this.setPos(start.x, start.y, start.z);
        this.setDeltaMovement(dx, dy, dz);
        this.setStarColor(STAR_COLORS[this.getRandom().nextInt(STAR_COLORS.length)]);
        this.setStarSize(1.0F + this.getRandom().nextFloat() * 0.4F);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_COLOR, 0xFFFFFF);
        builder.define(DATA_STAR_SIZE, 1.0F);
        builder.define(DATA_DAMAGE_MULTIPLIER, 1.0F);
    }

    public int getStarColor() {
        return this.getEntityData().get(DATA_COLOR);
    }

    public void setStarColor(int color) {
        this.getEntityData().set(DATA_COLOR, color & 0xFFFFFF);
    }

    public float getStarSize() {
        return this.getEntityData().get(DATA_STAR_SIZE);
    }

    public void setStarSize(float size) {
        this.getEntityData().set(DATA_STAR_SIZE, Mth.clamp(size, 0.4F, 4.0F));
    }

    public float getDamageMultiplier() {
        return this.getEntityData().get(DATA_DAMAGE_MULTIPLIER);
    }

    public void setDamageMultiplier(float multiplier) {
        this.getEntityData().set(DATA_DAMAGE_MULTIPLIER, Mth.clamp(multiplier, 0.1F, 10.0F));
    }

    public boolean isInvisibleStar() {
        return this.invisibleStar;
    }

    /** 进入隐形消散阶段：停用碰撞与渲染，只倒计时消散。 */
    public void setInvisibleStar(boolean invisible) {
        this.invisibleStar = invisible;
        if (invisible) {
            this.setInvisible(true);
        }
    }

    public void setTarget(@NotNull Entity target) {
        if (target instanceof LivingEntity living
                && this.getOwner() instanceof Player player
                && shouldHurt(player, living)) {
            this.targetId = target.getId();
        }
    }

    private Entity getTargetEntity() {
        if (this.targetId < 0 || !(this.level() instanceof ServerLevel serverLevel)) {
            return null;
        }
        Entity entity = serverLevel.getEntity(this.targetId);
        if (entity == null || !entity.isAlive() || entity == this.getOwner()) {
            this.targetId = -1;
            return null;
        }
        return entity;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 262144.0D;
    }

    /** 星辉拖尾：按自身颜色生成尘埃粒子。 */
    @Override
    protected ParticleOptions getTrailParticle() {
        int color = this.getStarColor();
        return new DustParticleOptions(colorVec(color), 1.4F);
    }

    private static Vector3f colorVec(int color) {
        return new Vector3f(((color >> 16) & 0xFF) / 255.0F,
                ((color >> 8) & 0xFF) / 255.0F,
                (color & 0xFF) / 255.0F);
    }

    @Override
    public void tick() {
        if (!this.level().isClientSide && !this.invisibleStar && this.tickCount > FORCED_DISSOLVE_TICK) {
            this.setInvisibleStar(true);
        }
        if (this.invisibleStar) {
            if (!this.level().isClientSide) {
                this.trailLifeTime--;
                if (this.level() instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.END_ROD,
                            this.getX(), this.getY(), this.getZ(), 2, 0.2D, 0.2D, 0.2D, 0.01D);
                    serverLevel.sendParticles(new DustParticleOptions(colorVec(this.getStarColor()), 1.0F),
                            this.getX(), this.getY(), this.getZ(), 3, 0.25D, 0.25D, 0.25D, 0.02D);
                }
                if (this.trailLifeTime < 0) {
                    this.discard();
                }
            }
            return;
        }
        super.tick();
        if (this.level().isClientSide) {
            return;
        }
        Vec3 motion = this.getDeltaMovement();
        if (this.onGround() || motion.lengthSqr() <= 1.0D) {
            return;
        }
        Entity target = this.getTargetEntity();
        if (target == null) {
            target = this.updateTarget(SEEK_DISTANCE, SEEK_HALF_ANGLE * 2.0D);
        }
        if (target == null) {
            return;
        }
        Vec3 targetVec = target.getBoundingBox().getCenter().subtract(this.position()).normalize().scale(0.2D);
        Vec3 courseVec = motion;
        double courseLen = courseVec.length();
        double targetLen = targetVec.length();
        if (courseLen <= 1.0E-6D || targetLen <= 1.0E-6D) {
            return;
        }
        double dot = courseVec.dot(targetVec) / (courseLen * targetLen);
        if (dot > SEEK_THRESHOLD) {
            double totalLen = Math.sqrt(courseLen * courseLen + targetLen * targetLen);
            Vec3 steered = courseVec.scale(courseLen / totalLen).add(targetVec.scale(courseLen / totalLen));
            this.setDeltaMovement(steered.add(0.0D, 0.045D, 0.0D));
        } else {
            this.targetId = -1;
        }
    }

    /** 原作索敌：优先正在攻击主人的怪物，其次锥形范围内可伤害的生物。 */
    private Entity updateTarget(double distance, double angle) {
        Entity current = this.getTargetEntity();
        if (current != null) {
            return current;
        }
        Vec3 pos = this.position();
        Vec3 course = this.getDeltaMovement().normalize().scale(distance);
        AABB box = new AABB(pos, pos);
        box = box.expandTowards(course.yRot((float) angle));
        box = box.expandTowards(course.yRot((float) -angle));
        box = box.expandTowards(0.0D, distance * 0.5D, 0.0D);

        Entity owner = this.getOwner();
        var candidates = this.level().getEntitiesOfClass(LivingEntity.class, box,
                e -> e != owner && e.isAlive() && !e.isSpectator() && e.isPickable());

        for (LivingEntity candidate : candidates) {
            if (candidate instanceof Monster monster && monster.getTarget() == owner) {
                if (this.getOwner() instanceof Player player && shouldHurt(player, candidate)) {
                    this.setTarget(candidate);
                    return candidate;
                }
            }
        }
        LivingEntity closest = null;
        double closestDot = -1.0D;
        Vec3 forward = this.getDeltaMovement().normalize();
        for (LivingEntity candidate : candidates) {
            if (candidate instanceof NeutralMob || !canHurtCandidate(owner, candidate)) {
                continue;
            }
            Vec3 toCandidate = candidate.getBoundingBox().getCenter().subtract(pos).normalize();
            double dot = forward.dot(toCandidate);
            if (dot > Math.max(closestDot, SEEK_THRESHOLD)) {
                closestDot = dot;
                closest = candidate;
            }
        }
        if (closest != null) {
            this.setTarget(closest);
        }
        return closest;
    }

    /** 原作 {@code shouldHurt}：排除主人的仆从、宠物与创造/旁观实体。 */
    private static boolean shouldHurt(Player owner, Entity entity) {
        if (entity instanceof IOwned owned && owned.getMasterOwner() == owner) {
            return false;
        }
        if (entity instanceof OwnableEntity ownable && ownable.getOwner() == owner) {
            return false;
        }
        if (entity == owner || entity.isAlliedTo(owner) || owner.isAlliedTo(entity)) {
            return false;
        }
        if (entity instanceof Player other && !owner.canHarmPlayer(other)) {
            return false;
        }
        return EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(entity);
    }

    private static boolean canHurtCandidate(Entity owner, LivingEntity candidate) {
        if (owner instanceof Player player) {
            return shouldHurt(player, candidate);
        }
        return true;
    }

    /** 原作：命中生物只施加药水效果，伤害在 {@link #onHit} 中按范围结算。 */
    @Override
    protected void onHitEntity(@NotNull EntityHitResult result) {
        if (this.level().isClientSide) {
            return;
        }
        Entity hit = result.getEntity();
        if (!(this.getOwner() instanceof Player player)) {
            return;
        }
        if (hit instanceof LivingEntity living) {
            if (!shouldHurt(player, living)) {
                return;
            }
            int duration = 0;
            Difficulty difficulty = this.level().getDifficulty();
            if (difficulty == Difficulty.NORMAL) {
                duration = 10;
            } else if (difficulty == Difficulty.HARD) {
                duration = 40;
            }
            if (duration > 0) {
                Entity owner = this.getOwner();
                living.addEffect(new MobEffectInstance(MobEffects.WITHER, 20 * duration, 1), owner);
                living.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 15 * duration, 1), owner);
                living.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 10 * duration, 1), owner);
                living.addEffect(new MobEffectInstance(MobEffects.HARM, 1, 1), owner);
            }
        } else if (!(hit instanceof ItemEntity)) {
            hit.hurt(this.damageSources().magic(), 20.0F);
        }
    }

    @Override
    protected void onHit(@NotNull HitResult result) {
        if (!(this.getOwner() instanceof Player owner)) {
            return;
        }
        if (result.getType() == HitResult.Type.ENTITY) {
            EntityHitResult entityHit = (EntityHitResult) result;
            if (entityHit.getEntity() == owner) {
                return;
            }
            this.onHitEntity(entityHit);
            this.level().gameEvent(GameEvent.PROJECTILE_LAND, result.getLocation(),
                    GameEvent.Context.of(this));
        }
        if (!this.getPersistentData().getBoolean(TAG_EXPLODED) && !this.level().isClientSide) {
            float power = (float) Math.max(15.0D, owner.getAttributeValue(Attributes.ATTACK_DAMAGE));
            double radius = Mth.clamp(5.0F + power / 10.0F, 5.0F, 15.0F);
            AABB area = new AABB(this.blockPosition()).inflate(radius);
            for (LivingEntity target : this.level().getEntitiesOfClass(LivingEntity.class, area,
                    e -> e != owner && shouldHurt(owner, e))) {
                if (this.random.nextFloat() < 0.5F) {
                    target.getPersistentData().putInt(DeathPerformance.NBT_BAN_HEALING, 60);
                }
                target.invulnerableTime = 0;
                target.hurt(this.damageSources().indirectMagic(this, owner),
                        power * this.getDamageMultiplier());
                target.invulnerableTime = 0;
                target.hurt(this.damageSources().magic(), power * 0.1F);
            }
            // 原作：无伤害爆炸，仅视觉效果
            if (this.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.EXPLOSION_EMITTER,
                        this.getX(), this.getY(), this.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
                serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                        SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 4.0F,
                        (1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.2F) * 0.7F);
            }
        }
        this.getPersistentData().putBoolean(TAG_EXPLODED, true);
        this.playSound(ModSounds.STAR_ARROW_EXPLODE.get(), 3.0F,
                1.0F + this.random.nextFloat() - this.random.nextFloat());
        if (!this.level().isClientSide) {
            this.setInvisibleStar(true);
        }
    }

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("StarColor", this.getStarColor());
        tag.putFloat("StarSize", this.getStarSize());
        tag.putFloat("DamageMultiplier", this.getDamageMultiplier());
        tag.putInt("TargetId", this.targetId);
        tag.putBoolean(TAG_DISSOLVED, this.invisibleStar);
        tag.putInt("StarTrailLife", this.trailLifeTime);
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("StarColor")) {
            this.setStarColor(tag.getInt("StarColor"));
        }
        if (tag.contains("StarSize")) {
            this.setStarSize(tag.getFloat("StarSize"));
        }
        if (tag.contains("DamageMultiplier")) {
            this.setDamageMultiplier(tag.getFloat("DamageMultiplier"));
        }
        this.targetId = tag.getInt("TargetId");
        this.invisibleStar = tag.getBoolean(TAG_DISSOLVED);
        if (this.invisibleStar) {
            this.setInvisible(true);
        }
        if (tag.contains("StarTrailLife")) {
            this.trailLifeTime = tag.getInt("StarTrailLife");
        }
    }
}
