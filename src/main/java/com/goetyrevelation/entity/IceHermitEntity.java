package com.goetyrevelation.entity;

import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.utils.CuriosFinder;
import com.Polarice3.Goety.utils.MiscCapHelper;
import com.goetyrevelation.config.ApollyonConfig;
import com.goetyrevelation.config.EntityConfig;
import com.goetyrevelation.mechanic.FrostbiteHelper;
import com.goetyrevelation.particle.FreeSnowGatherParticleOption;
import com.goetyrevelation.particle.FreeWindGatherParticleOption;
import com.goetyrevelation.particle.ModParticleTypes;
import com.goetyrevelation.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.stats.Stats;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 冰霜隐士（Ice Hermit）：霜原竞技场的守卫 BOSS。
 * <p>
 * 移植自原作 RevelationFix 4.8 的 {@code IceHermitEntity}。
 * 已实现：属性、竞技场绑定、BOSS 血条、阶段强化、近战、冰刺投射、瞬移、
 * 五个专属技能与半血仪式（绝对零度 + 四根冰柱）、关键帧动画与专属 HUD；
 * 以及血量 25% 以下的最终领域与对冻结目标的冰锥处决。
 */
public class IceHermitEntity extends Monster {

    public static final int PHASE_NORMAL = 0;
    public static final int PHASE_RITUAL = 1;
    public static final int PHASE_EMPOWERED = 2;
    public static final float ARENA_RADIUS = 94.0F;

    /** 技能编号，用于客户端选择 A01~A07 施法动画。 */
    public static final int SKILL_NONE = 0;
    public static final int SKILL_ICE_SPIKE = 1;
    public static final int SKILL_FROST_NOVA = 2;
    public static final int SKILL_GLACIAL_WALL = 3;
    public static final int SKILL_ICE_STORM = 4;
    public static final int SKILL_HAIL = 5;
    public static final int SKILL_ICE_BEAM = 6;
    public static final int SKILL_ICE_CHUNK = 7;

    /** 半血仪式持续时长（原作 ritualDuration 600 tick）。 */
    private static final int RITUAL_DURATION = 600;
    /** 仪式四根冰柱相对竞技场中心的水平偏移（原作 corePosition ±20）。 */
    private static final int RITUAL_PILLAR_OFFSET = 20;
    /** 绝对零度脉冲半径（原作 absoluteRadius 24 / absoluteEmpoweredRadius 48）。 */
    private static final double RITUAL_RADIUS = 24.0D;
    private static final double RITUAL_EMPOWERED_RADIUS = 48.0D;
    private static final int RITUAL_PULSE_INTERVAL = 20;
    /** 头顶冰锥生成间隔（原作 absoluteChunkInterval 40）。 */
    private static final int RITUAL_CHUNK_INTERVAL = 40;
    /** 冰雨：每 4 tick 随机落下一枚冰刺。 */
    private static final int RITUAL_RAIN_INTERVAL = 4;
    /** 非终域推挤参数（原作 absolutePushRadius / Speed / Acceleration）。 */
    private static final double DOMAIN_PUSH_RADIUS = 7.5D;
    private static final double DOMAIN_PUSH_FULL_DISTANCE = 5.0D;
    private static final double DOMAIN_PUSH_SPEED = 0.5D;
    private static final double DOMAIN_PUSH_ACCELERATION = 0.12D;
    /** 脉冲命中后累积的霜蚀值（原作 Frostbite.hurt 的 bonus）。 */
    private static final float DOMAIN_PULSE_COLD = 5.0F;
    /** 四根冰柱全部被击碎后的硬直（原作 ritualStagger 60）。 */
    private static final int RITUAL_STAGGER = 60;

    /** 最终领域：开场蓄力时长（原作 domainWarmupTicks 23 / finalAnimationTicks 73）。 */
    private static final int FINAL_WARMUP = 23;
    /** 最终领域持续时间（原作终域为常驻，这里做成一段可结束的爆发领域）。 */
    private static final int FINAL_DURATION = 400;
    /** 最终领域结束后再次开启的冷却。 */
    private static final int FINAL_COOLDOWN = 1800;
    /** 最终领域半径（原作 finalRadius 60）。 */
    private static final double FINAL_RADIUS = 60.0D;
    /** 每 20 tick 一次的绝对零度脉冲。 */
    private static final int FINAL_PULSE_INTERVAL = 20;
    /** 光束爆发窗口：每 400 tick 周期的前 160 tick，每 20 tick 一组（原作 finalBeamBurst*）。 */
    private static final int FINAL_BEAM_BURST_PERIOD = 400;
    private static final int FINAL_BURST_DURATION = 160;
    private static final int FINAL_BEAM_INTERVAL = 20;
    /** 光束命中后累积的霜蚀值（原作 finalBeamCold 15）。 */
    private static final float FINAL_BEAM_COLD = 15.0F;
    private static final double FINAL_BEAM_OFFSET = 1.5D;
    /** 开场一次性推挤（原作 initialPushRadius 40 / initialPushSpeed 1.5）。 */
    private static final double FINAL_INITIAL_PUSH_RADIUS = 40.0D;
    private static final double FINAL_INITIAL_PUSH_SPEED = 1.5D;
    /** 处决冷却。 */
    private static final int EXECUTION_COOLDOWN = 320;

    private static final EntityDataAccessor<Integer> PHASE =
            SynchedEntityData.defineId(IceHermitEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TELEPORT_TIME =
            SynchedEntityData.defineId(IceHermitEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> CASTING =
            SynchedEntityData.defineId(IceHermitEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> SKILL_ID =
            SynchedEntityData.defineId(IceHermitEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> FINAL_PHASE =
            SynchedEntityData.defineId(IceHermitEntity.class, EntityDataSerializers.BOOLEAN);
    /** 仪式剩余 tick：必须同步到客户端，否则模型永远读到 0。 */
    private static final EntityDataAccessor<Integer> RITUAL_TICKS =
            SynchedEntityData.defineId(IceHermitEntity.class, EntityDataSerializers.INT);
    /** 仪式打断后的硬直 tick：同上。 */
    private static final EntityDataAccessor<Integer> STAGGER_TICKS =
            SynchedEntityData.defineId(IceHermitEntity.class, EntityDataSerializers.INT);
    /** 血条 UUID：客户端据此判断某条 BOSS 血条属于哪个实体，避免与残留血条混淆。 */
    private static final EntityDataAccessor<Optional<UUID>> BOSS_BAR_ID =
            SynchedEntityData.defineId(IceHermitEntity.class, EntityDataSerializers.OPTIONAL_UUID);

    /** 二阶段属性强化修饰符（对应原作 {@code EMPOWERED_ATTRIBUTE} / "Frostyard second phase"}）。 */
    private static final ResourceLocation EMPOWERED_ATTRIBUTE_ID =
            ResourceLocation.fromNamespaceAndPath("goety_revelation", "ice_hermit_empowered");

    private final ServerBossEvent bossEvent =
            new ServerBossEvent(Component.translatable("entity.goety_revelation.ice_hermit"),
                    BossEvent.BossBarColor.BLUE, BossEvent.BossBarOverlay.PROGRESS);

    @Nullable
    private BlockPos arenaCenter;
    @Nullable
    private UUID lastTargetId;
    private Rotation arenaRotation = Rotation.NONE;
    private int attackCooldown;
    private int teleportCooldown;
    private int castingTicks;
    private int novaCooldown;
    private int wallCooldown;
    private int stormCooldown;
    private int cloudCooldown;
    private int beamCooldown;
    private int chunkCooldown;
    private int executeCooldown;

    /** 最终领域是否正在进行（含开场蓄力）。 */
    private boolean finalStarted;
    /** 最终领域的绝对零度是否已激活。 */
    private boolean finalActive;
    /** 最终领域已进行的 tick 数。 */
    private int finalElapsed;
    /** 最终领域结束后的冷却。 */
    private int finalCooldown;

    /** 半血仪式是否已经触发过（一场战斗仅一次）。 */
    private boolean ritualTriggered;
    /** 仪式剩余 tick，>0 表示正处于仪式中。 */
    private int ritualTicks;
    /** 仪式已进行的 tick 数，用于脉冲/冰锥节奏。 */
    private int ritualElapsed;
    /** 四根冰柱的实体 UUID；为空表示未生成或已破碎。 */
    private final UUID[] pillarIds = new UUID[4];
    /** 已破碎冰柱的位掩码。 */
    private int brokenPillarMask;
    /** 仪式被打断后的硬直 tick。 */
    private int staggerTicks;
    /** 暴怒状态：血量低于 25% 后保持（原作 {@code HermitEnraged}）。 */
    private boolean enraged;
    /** 有效战斗 tick 计数，用于二阶段每秒回血节奏（原作 {@code ActiveTicks}）。 */
    private int activeTicks;
    /** 终域/仪式目标扫描缓存，避免每 tick 扫 120×48×120（M7）。 */
    private List<LivingEntity> cachedDomainVictims = List.of();
    private List<LivingEntity> cachedFinalVictims = List.of();

    public IceHermitEntity(EntityType<? extends IceHermitEntity> type, Level level) {
        super(type, level);
        this.setPathfindingMalus(PathType.WATER, -1.0F);
        this.setPathfindingMalus(PathType.LAVA, 8.0F);
        this.xpReward = 500;
        this.bossEvent.setDarkenScreen(true);
        // 属性在配置加载前构建，实体创建时再按配置抬高生命上限（取配置与基础 268 的较大者）
        AttributeInstance maxHealth = this.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth != null) {
            maxHealth.setBaseValue(Math.max(EntityConfig.maximumHealth, 268.0D));
            this.setHealth(this.getMaxHealth());
        }
        // 血条 UUID 只在服务端生成并同步；客户端实例若也写入会得到本地随机 UUID，永远匹配不上
        if (!level.isClientSide) {
            this.entityData.set(BOSS_BAR_ID, Optional.of(this.bossEvent.getId()));
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.35D)
                .add(Attributes.MAX_HEALTH, 268.0D)
                .add(Attributes.ATTACK_DAMAGE, 10.0D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 3.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(PHASE, PHASE_NORMAL);
        builder.define(TELEPORT_TIME, 0);
        builder.define(CASTING, false);
        builder.define(SKILL_ID, SKILL_NONE);
        builder.define(FINAL_PHASE, false);
        builder.define(RITUAL_TICKS, 0);
        builder.define(STAGGER_TICKS, 0);
        builder.define(BOSS_BAR_ID, Optional.empty());
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 32.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    // ------------------------------------------------------------------
    // 竞技场
    // ------------------------------------------------------------------

    public BlockPos getArenaCenter() {
        return this.arenaCenter == null ? this.blockPosition() : this.arenaCenter;
    }

    public void setArenaCenter(BlockPos pos) {
        this.arenaCenter = pos.immutable();
    }

    public Rotation getArenaRotation() {
        return this.arenaRotation;
    }

    public void setArenaRotation(Rotation rotation) {
        this.arenaRotation = rotation == null ? Rotation.NONE : rotation;
    }

    public AABB getArenaBounds() {
        return new AABB(this.getArenaCenter()).inflate(ARENA_RADIUS, 80.0D, ARENA_RADIUS);
    }

    /**
     * 竞技场内的非友方存活生物才算有效目标（原作 {@code isValidVictim}）。
     */
    public boolean isValidVictim(LivingEntity victim) {
        return victim != this && victim.isAlive() && !victim.isSpectator()
                && !(victim instanceof HermitGlacialWall)
                && !com.Polarice3.Goety.utils.MobUtil.areAllies(victim, this)
                && !(victim instanceof com.Polarice3.Goety.api.entities.IOwned owned
                        && owned.getTrueOwner() == this)
                && this.getArenaBounds().contains(victim.position());
    }

    /**
     * 恢复仇恨目标。
     * <p>
     * {@code HurtByTargetGoal} 依赖最近受击时间来判定，目标超过 5 秒未再次攻击 BOSS 时
     * 该目标会停止并调用 {@code TargetGoal#stop}，把 {@code Mob#getTarget()} 清空，
     * 导致 BOSS 半途放弃已经锁定的敌人。这里按 UUID 找回仍然有效的目标。
     */
    @Nullable
    private LivingEntity restoreTarget() {
        if (this.lastTargetId == null || !(this.level() instanceof ServerLevel serverLevel)) {
            return null;
        }
        Entity entity = serverLevel.getEntity(this.lastTargetId);
        if (entity instanceof LivingEntity living && living.isAlive() && this.isValidVictim(living)) {
            this.setTarget(living);
            return living;
        }
        this.lastTargetId = null;
        return null;
    }

    // ------------------------------------------------------------------
    // 血条 / 阶段
    // ------------------------------------------------------------------

    public int getPhase() {
        return this.entityData.get(PHASE);
    }

    public boolean isEmpowered() {
        return this.getPhase() == PHASE_EMPOWERED;
    }

    public int getTeleportTime() {
        return this.entityData.get(TELEPORT_TIME);
    }

    public boolean isCasting() {
        return this.entityData.get(CASTING);
    }

    /** 当前施放的技能编号（0 表示未施放），客户端据此播放 A01~A07。 */
    public int getSkillId() {
        return this.entityData.get(SKILL_ID);
    }

    /** 最终领域（血量 25% 以下开启）是否正在进行，含开场蓄力。 */
    public boolean isInFinalPhase() {
        return this.entityData.get(FINAL_PHASE);
    }

    /** 开始一次带技能编号的施法动作。 */
    private void beginCast(int skillId, int ticks) {
        this.entityData.set(CASTING, true);
        this.entityData.set(SKILL_ID, skillId);
        this.castingTicks = ticks;
    }

    /** 目标是否处于冻结状态（Goety 冰霜效果或原版冻结值）。 */
    public static boolean isFrozenTarget(LivingEntity target) {
        return target.hasEffect(GoetyEffects.FREEZING) || target.getTicksFrozen() > 0;
    }

    /** 本条 BOSS 血条的 UUID，客户端 HUD 用它把血条与实体一一对应。 */
    public UUID getBossBarId() {
        return this.entityData.get(BOSS_BAR_ID).orElse(null);
    }

    /**
     * 配置热重载：生命上限在构造函数里只应用一次，这里在运行时发现配置变化就同步，
     * 并按当前生命比例缩放，避免老实例永远停留在旧上限。
     */
    private void refreshConfiguredHealth() {
        AttributeInstance maxHealth = this.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth == null || !this.isAlive() || this.getHealth() <= 0.0F) {
            return;
        }
        double configured = Math.max(EntityConfig.maximumHealth, 268.0D);
        if (Math.abs(maxHealth.getBaseValue() - configured) <= 1.0E-4D) {
            return;
        }
        float ratio = this.getMaxHealth() <= 0.0F ? 1.0F : this.getHealth() / this.getMaxHealth();
        maxHealth.setBaseValue(configured);
        this.setHealth(Math.max(1.0F, (float) (configured * ratio)));
    }

    private void updateEmpowerment() {
        if (this.getPhase() != PHASE_NORMAL) {
            return;
        }
        // 半血由仪式接管：未触发仪式前不进入强化阶段
        if (!this.ritualTriggered && this.getHealth() <= this.getMaxHealth() * 0.5F) {
            return;
        }
        if (this.getHealth() <= this.getMaxHealth() / 3.0F) {
            this.applyEmpowered();
        }
    }

    /** 进入强化阶段：写入 PHASE 并叠加属性修正。 */
    private void applyEmpowered() {
        this.entityData.set(PHASE, PHASE_EMPOWERED);
        this.applyEmpoweredAttributes();
        this.bossEvent.setColor(BossEvent.BossBarColor.BLUE);
        this.playSound(ModSounds.ICE_HERMIT_BEAM.get(), 1.2F, 0.8F);
    }

    /**
     * 二阶段属性强化（原作 {@code applyEmpoweredAttributes}）：
     * 攻击力、护甲、护甲韧性各获得 +50% 基础值（MULTIPLY_BASE），
     * 未处于强化阶段时移除该修饰符。
     */
    private void applyEmpoweredAttributes() {
        for (Holder<Attribute> attribute : List.of(Attributes.ATTACK_DAMAGE,
                Attributes.ARMOR, Attributes.ARMOR_TOUGHNESS)) {
            AttributeInstance instance = this.getAttribute(attribute);
            if (instance == null) {
                continue;
            }
            instance.removeModifier(EMPOWERED_ATTRIBUTE_ID);
            if (!this.isEmpowered()) {
                continue;
            }
            instance.addOrUpdateTransientModifier(new AttributeModifier(EMPOWERED_ATTRIBUTE_ID, 0.5D,
                    AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        }
    }

    private void updateBossBar() {
        this.bossEvent.setName(this.getDisplayName());
        this.bossEvent.setProgress(Math.max(0.0F, this.getHealth() / this.getMaxHealth()));
        if (!(this.level() instanceof ServerLevel)) {
            return;
        }
        for (Player player : this.level().players()) {
            if (player instanceof ServerPlayer serverPlayer) {
                if (player.distanceToSqr(this) <= 64.0D * 64.0D) {
                    this.bossEvent.addPlayer(serverPlayer);
                } else {
                    this.bossEvent.removePlayer(serverPlayer);
                }
            }
        }
    }

    // ------------------------------------------------------------------
    // tick
    // ------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            if (this.getTeleportTime() > 0) {
                this.entityData.set(TELEPORT_TIME, this.getTeleportTime() - 1);
            }
            return;
        }

        this.updateEmpowerment();
        this.updateBossBar();
        this.refreshConfiguredHealth();
        // 同步仇恨目标，供客户端 BOSS 音乐判定（Goety 的 MiscCapHelper）
        MiscCapHelper.updateMobTarget(this);

        // 被动效果（原作每 20 tick 施加）：偏转常驻，冰霜光环随暴怒提升，暴怒时附带寒冰潜伏
        if (this.tickCount % 20 == 0 || !this.hasEffect(GoetyEffects.DEFLECTIVE)) {
            this.addEffect(new MobEffectInstance(GoetyEffects.DEFLECTIVE, 60, 1));
        }
        if (this.getHealth() < this.getMaxHealth() * 0.25F) {
            this.enraged = true;
        }
        if (this.tickCount % 20 == 0) {
            this.addEffect(new MobEffectInstance(GoetyEffects.FROSTY_AURA, 60, this.enraged ? 2 : 1));
            if (this.enraged) {
                this.addEffect(new MobEffectInstance(GoetyEffects.CHILL_HIDE, 60, 3));
            }
        }

        if (this.getTeleportTime() > 0) {
            this.entityData.set(TELEPORT_TIME, this.getTeleportTime() - 1);
        }
        if (this.castingTicks > 0) {
            this.castingTicks--;
            if (this.castingTicks == 0) {
                this.entityData.set(CASTING, false);
                this.entityData.set(SKILL_ID, SKILL_NONE);
            }
        }
        if (this.attackCooldown > 0) {
            this.attackCooldown--;
        }
        if (this.teleportCooldown > 0) {
            this.teleportCooldown--;
        }
        if (this.novaCooldown > 0) {
            this.novaCooldown--;
        }
        if (this.wallCooldown > 0) {
            this.wallCooldown--;
        }
        if (this.stormCooldown > 0) {
            this.stormCooldown--;
        }
        if (this.cloudCooldown > 0) {
            this.cloudCooldown--;
        }
        if (this.beamCooldown > 0) {
            this.beamCooldown--;
        }
        if (this.chunkCooldown > 0) {
            this.chunkCooldown--;
        }
        if (this.executeCooldown > 0) {
            this.executeCooldown--;
        }
        if (this.finalCooldown > 0) {
            this.finalCooldown--;
        }

        // 仪式被打断后的硬直：原地不动、不施法
        if (this.staggerTicks > 0) {
            this.staggerTicks--;
            this.entityData.set(STAGGER_TICKS, this.staggerTicks);
            this.getNavigation().stop();
            this.setDeltaMovement(0.0D, Math.min(0.0D, this.getDeltaMovement().y), 0.0D);
            return;
        }
        // 半血仪式进行中：BOSS 固定在竞技场中心持续释放绝对零度
        if (this.ritualTicks > 0) {
            this.tickRitual();
            return;
        }

        LivingEntity target = this.getTarget();
        if (target == null) {
            target = this.restoreTarget();
        }
        if (target != null && (!target.isAlive() || !this.isValidVictim(target))) {
            this.setTarget(null);
            this.lastTargetId = null;
            target = null;
        }
        if (target != null) {
            this.lastTargetId = target.getUUID();
            // 二阶段每秒回血（原作 activeTicks % 20 == 0 && isEmpowered）
            if (++this.activeTicks % 20 == 0 && this.isEmpowered() && this.getHealth() < this.getMaxHealth()) {
                this.heal((float) EntityConfig.regenerationPerSecond);
            }
        }

        // 最终领域进行中：BOSS 固定在开启位置，持续推挤、脉冲、光束与冰锥弹幕
        if (this.finalStarted) {
            if (this.level() instanceof ServerLevel serverLevel) {
                this.tickFinalPhase(serverLevel);
            }
            return;
        }
        if (target == null) {
            return;
        }

        // 半血：触发一次仪式
        if (!this.ritualTriggered && this.getPhase() == PHASE_NORMAL
                && this.getHealth() <= this.getMaxHealth() * 0.5F) {
            this.beginRitual();
            return;
        }

        // 血量 25% 以下：开启最终绝对零度领域
        if (this.finalCooldown <= 0 && this.isEmpowered()
                && this.getHealth() <= this.getMaxHealth() * 0.25F) {
            this.beginFinalPhase();
            return;
        }

        // 冻结目标处决：在其头顶瞬落冰锥并结算处决伤害
        if (this.executeCooldown <= 0 && this.castingTicks <= 0) {
            LivingEntity frozen = this.findFrozenVictim();
            if (frozen != null) {
                this.setTarget(frozen);
                this.lastTargetId = frozen.getUUID();
                this.castExecute(frozen);
                return;
            }
        }

        // 离开竞技场时拉回中心
        if (this.arenaCenter != null && !this.getArenaBounds().contains(this.position())) {
            this.randomTeleport(this.arenaCenter.getX() + 0.5D,
                    this.arenaCenter.getY(), this.arenaCenter.getZ() + 0.5D, false);
            return;
        }

        double distanceSqr = this.distanceToSqr(target);
        // 冰霜新星：目标近身时以自身为中心爆发一圈冰环
        if (this.novaCooldown <= 0 && distanceSqr <= 144.0D) {
            this.castFrostNova();
        }
        // 特殊技能：冰川之墙 / 冰风暴 / 冰雨 / 冰光束 / 冰锥随机择一，冷却各自独立
        if (this.castingTicks <= 0 && distanceSqr >= 64.0D && distanceSqr <= 1600.0D
                && this.getSensing().hasLineOfSight(target)) {
            boolean wallReady = this.wallCooldown <= 0 && distanceSqr <= 576.0D;
            boolean stormReady = this.stormCooldown <= 0 && distanceSqr <= 1024.0D;
            boolean cloudReady = this.cloudCooldown <= 0;
            boolean beamReady = this.beamCooldown <= 0 && distanceSqr <= 1024.0D;
            boolean chunkReady = this.chunkCooldown <= 0;
            int[] choices = new int[5];
            int count = 0;
            if (wallReady) {
                choices[count++] = 0;
            }
            if (stormReady) {
                choices[count++] = 1;
            }
            if (cloudReady) {
                choices[count++] = 2;
            }
            if (beamReady) {
                choices[count++] = 3;
            }
            if (chunkReady) {
                choices[count++] = 4;
            }
            if (count > 0) {
                switch (choices[this.random.nextInt(count)]) {
                    case 0 -> this.castGlacialWall(target);
                    case 1 -> this.castIceStorm(target);
                    case 2 -> this.castHailCloud(target);
                    case 3 -> this.castIceBeam(target);
                    default -> this.castIceChunk(target);
                }
            }
        }
        if (this.attackCooldown <= 0 && distanceSqr > 9.0D && distanceSqr <= 576.0D
                && this.getSensing().hasLineOfSight(target)) {
            this.castIceSpike(target);
        }
        // 瞬移：拉开距离后再接近目标
        if (this.teleportCooldown <= 0 && (distanceSqr > 256.0D || this.random.nextInt(4) == 0)) {
            this.teleportNear(target);
        }
    }

    /**
     * 冰风暴：在自身位置生成一团追踪目标的风暴，持续造成冻结伤害；
     * 强化阶段的风暴还会周期性追加冰刺。
     */
    private void castIceStorm(LivingEntity target) {
        if (this.castingTicks > 0) {
            return;
        }
        this.stormCooldown = this.isEmpowered() ? 240 : 400;
        this.beginCast(SKILL_ICE_STORM, 16);
        this.playSound(ModSounds.ICE_HERMIT_BEAM.get(), 1.2F, 0.9F);
        HermitIceStorm.spawn(this, target, this.getEyePosition());
    }

    /**
     * 冰雨：在目标周围随机位置的上空生成 3 团冰雨云。
     */
    private void castHailCloud(LivingEntity target) {
        if (this.castingTicks > 0) {
            return;
        }
        this.cloudCooldown = this.isEmpowered() ? 240 : 360;
        this.beginCast(SKILL_HAIL, 20);
        this.playSound(ModSounds.ICE_HERMIT_BEAM.get(), 1.0F, 0.7F);
        for (int i = 0; i < 3; i++) {
            double angle = this.random.nextDouble() * Math.PI * 2.0D;
            double radius = 8.0D + this.random.nextDouble() * 32.0D;
            Vec3 pos = target.position().add(Math.cos(angle) * radius, 6.0D, Math.sin(angle) * radius);
            HermitHailCloud.spawn(this, target, pos);
        }
    }

    /**
     * 冰光束：在目标脚部位置生成预警线，20 tick 后降下竖直冰柱，
     * 对菱形截面内的目标造成冻结伤害。
     */
    private void castIceBeam(LivingEntity target) {
        if (this.castingTicks > 0) {
            return;
        }
        this.beamCooldown = this.isEmpowered() ? 180 : 300;
        this.beginCast(SKILL_ICE_BEAM, 14);
        this.playSound(ModSounds.ICE_HERMIT_BEAM.get(), 1.3F, 0.8F);
        Vec3 feet = new Vec3(target.getX(), target.getY(), target.getZ());
        HermitIceBeamWarning.spawn(this, feet, this.isEmpowered());
    }

    /**
     * 冰锥：在目标上空生成一枚悬浮冰锥，短暂悬停追踪后受重力砸落，
     * 命中时造成范围冻结伤害。
     */
    private void castIceChunk(LivingEntity target) {
        if (this.castingTicks > 0) {
            return;
        }
        this.chunkCooldown = this.isEmpowered() ? 160 : 280;
        this.beginCast(SKILL_ICE_CHUNK, 14);
        this.playSound(ModSounds.ICE_HERMIT_BEAM.get(), 1.0F, 0.75F);
        int count = this.isEmpowered() ? 3 : 1;
        for (int i = 0; i < count; i++) {
            double angle = this.random.nextDouble() * Math.PI * 2.0D;
            double radius = 2.0D + this.random.nextDouble() * 3.0D;
            Vec3 pos = target.position()
                    .add(Math.cos(angle) * radius, 6.0D + this.random.nextDouble() * 4.0D, Math.sin(angle) * radius);
            HermitIceChunk chunk = HermitIceChunk.spawn(this, target, this.isEmpowered(), pos);
            chunk.setHoverTicks(20 + this.random.nextInt(15));
            chunk.setHoverTracking(i == 0);
        }
    }

    // ------------------------------------------------------------------
    // 半血仪式：绝对零度领域 + 四根冰柱
    // ------------------------------------------------------------------

    public boolean isInRitual() {
        return this.entityData.get(RITUAL_TICKS) > 0;
    }

    /** 仪式被打断后的硬直阶段（原作 ritualStagger）。 */
    public boolean isStaggering() {
        return this.entityData.get(STAGGER_TICKS) > 0;
    }

    public int getRitualTicks() {
        return this.entityData.get(RITUAL_TICKS);
    }

    public int getBrokenPillarMask() {
        return this.brokenPillarMask;
    }

    /**
     * 触发半血仪式：BOSS 回到竞技场中心、进入无敌引导状态，
     * 在四个角落升起仪式冰柱，并持续释放绝对零度。
     */
    private void beginRitual() {
        this.ritualTriggered = true;
        this.entityData.set(PHASE, PHASE_RITUAL);
        this.ritualTicks = RITUAL_DURATION;
        this.entityData.set(RITUAL_TICKS, this.ritualTicks);
        this.ritualElapsed = 0;
        this.brokenPillarMask = 0;
        Arrays.fill(this.pillarIds, null);
        if (this.arenaCenter == null) {
            this.arenaCenter = this.blockPosition().immutable();
        }
        this.getNavigation().stop();
        this.setDeltaMovement(Vec3.ZERO);
        this.setNoAi(true);
        this.randomTeleport(this.arenaCenter.getX() + 0.5D,
                this.arenaCenter.getY(), this.arenaCenter.getZ() + 0.5D, false);
        this.playSound(ModSounds.ICE_HERMIT_BEAM.get(), 1.4F, 0.5F);
        if (this.level() instanceof ServerLevel serverLevel) {
            this.ensureRitualPillars(serverLevel);
            serverLevel.sendParticles(ParticleTypes.SNOWFLAKE,
                    this.getX(), this.getY() + 1.0D, this.getZ(), 80, 4.0D, 1.5D, 4.0D, 0.05D);
        }
    }

    private void tickRitual() {
        this.getNavigation().stop();
        this.setDeltaMovement(0.0D, Math.min(0.0D, this.getDeltaMovement().y), 0.0D);
        BlockPos center = this.getArenaCenter();
        double dx = center.getX() + 0.5D - this.getX();
        double dz = center.getZ() + 0.5D - this.getZ();
        if (dx * dx + dz * dz > 4.0D) {
            this.setPos(center.getX() + 0.5D, this.getY(), center.getZ() + 0.5D);
        }
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        this.ensureRitualPillars(serverLevel);
        this.updateBrokenPillars(serverLevel);
        if (this.brokenPillarMask == 0b1111) {
            this.endRitual(true);
            return;
        }
        this.tickAbsoluteZero(serverLevel);
        this.ritualElapsed++;
        this.ritualTicks--;
        this.entityData.set(RITUAL_TICKS, Math.max(0, this.ritualTicks));
        if (this.ritualTicks <= 0) {
            this.endRitual(false);
        }
    }

    /**
     * 绝对零度领域（半血仪式与二阶段）：
     * 每 tick 按距离曲线向外推挤、每 4 tick 落下冰雨、每 20 tick 脉冲冻结伤害，
     * 每 40 tick 在目标头顶生成冰锥。
     */
    private void tickAbsoluteZero(ServerLevel level) {
        double radius = this.domainRadius();
        AABB area = this.getBoundingBox().inflate(radius, 12.0D, radius);
        // 扫描 120×24×120 很昂贵，按 4 tick 缓存；推挤仍每 tick 执行。
        if (this.ritualElapsed % 4 == 0 || this.cachedDomainVictims.isEmpty()) {
            this.cachedDomainVictims = level.getEntitiesOfClass(LivingEntity.class, area, this::isValidVictim);
        }
        List<LivingEntity> victims = this.cachedDomainVictims;

        this.domainPush(victims);

        if (this.ritualElapsed % 10 == 0) {
            level.sendParticles(ParticleTypes.SNOWFLAKE,
                    this.getX(), this.getY() + 1.0D, this.getZ(), 24, 6.0D, 1.0D, 6.0D, 0.02D);
            // 冰霜之花沿领域边界铺开
            for (int i = 0; i < 16; i++) {
                double angle = i * Math.PI * 2.0D / 16.0D;
                level.sendParticles(ModParticleTypes.FROST_FLOWER.get(),
                        this.getX() + Math.cos(angle) * radius, this.getY() + 0.3D,
                        this.getZ() + Math.sin(angle) * radius,
                        1, 0.08D, 0.1D, 0.08D, 0.02D);
            }
        }
        if (this.ritualElapsed % 20 == 0) {
            // 环绕 BOSS 内收的雪片
            for (int i = 0; i < 7; i++) {
                double angle = this.random.nextDouble() * Math.PI * 2.0D;
                level.sendParticles(new FreeSnowGatherParticleOption(this.getId()),
                        this.getX() + Math.cos(angle) * 3.0D + this.random.nextDouble(),
                        this.getY() + 8.5D,
                        this.getZ() + Math.sin(angle) * 3.0D + this.random.nextDouble(),
                        1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }
        if (this.ritualElapsed % RITUAL_RAIN_INTERVAL == 0) {
            this.spawnIceRain(level, victims);
        }
        if (this.ritualElapsed % RITUAL_PULSE_INTERVAL == 0) {
            this.domainPulse(victims);
            BlockParticleOption ice = new BlockParticleOption(ParticleTypes.BLOCK,
                    Blocks.BLUE_ICE.defaultBlockState());
            for (int i = 0; i < 48; i++) {
                double angle = i * Math.PI * 2.0D / 48.0D;
                level.sendParticles(ice,
                        this.getX() + Math.cos(angle) * radius, this.getY() + 0.3D,
                        this.getZ() + Math.sin(angle) * radius, 1,
                        0.05D, 0.05D, 0.05D, 0.01D);
            }
        }
        if (this.ritualElapsed % RITUAL_CHUNK_INTERVAL == 0 && !victims.isEmpty()) {
            int count = Math.min(3, victims.size());
            for (int i = 0; i < count; i++) {
                LivingEntity victim = victims.get(i);
                Vec3 pos = victim.position().add(0.0D, 7.0D, 0.0D);
                HermitIceChunk chunk = HermitIceChunk.spawn(this, victim, false, pos);
                chunk.setHoverTicks(30);
            }
        }
    }

    /**
     * 二阶段领域半径 48，否则 24（原作 absoluteRadius / absoluteEmpoweredRadius）。
     * <p>
     * 半血仪式期间阶段标记为 {@link #PHASE_RITUAL}，但它属于二阶段内容，
     * 因此只要不是普通阶段就按强化半径计算。
     */
    private double domainRadius() {
        return this.getPhase() == PHASE_NORMAL ? RITUAL_RADIUS : RITUAL_EMPOWERED_RADIUS;
    }

    /**
     * 非终域推挤（原作 {@code pushDomainTarget}）：仅在 7.5 格内生效，
     * 速度按三次方距离曲线逼近 0.5，每 tick 最大增加 0.12。
     */
    private void domainPush(List<LivingEntity> victims) {
        for (LivingEntity victim : victims) {
            Vec3 offset = new Vec3(victim.getX() - this.getX(), 0.0D, victim.getZ() - this.getZ());
            double distanceSqr = offset.lengthSqr();
            if (distanceSqr >= DOMAIN_PUSH_RADIUS * DOMAIN_PUSH_RADIUS) {
                continue;
            }
            double distance = Math.sqrt(distanceSqr);
            Vec3 direction = distance < 1.0E-4D
                    ? horizontalDirection(victim)
                    : new Vec3(offset.x / distance, 0.0D, offset.z / distance);
            double transition = DOMAIN_PUSH_RADIUS - Math.min(DOMAIN_PUSH_RADIUS, DOMAIN_PUSH_FULL_DISTANCE);
            double intensity = transition <= 0.0D
                    ? 1.0D
                    : Math.min(1.0D, (DOMAIN_PUSH_RADIUS - distance) / transition);
            double speed = DOMAIN_PUSH_SPEED * intensity * intensity * intensity;
            Vec3 motion = victim.getDeltaMovement();
            double radialSpeed = motion.x * direction.x + motion.z * direction.z;
            double correction = Math.min(DOMAIN_PUSH_ACCELERATION, Math.max(0.0D, speed - radialSpeed));
            if (correction <= 0.0D) {
                continue;
            }
            victim.push(direction.x * correction, 0.0D, direction.z * correction);
        }
    }

    /**
     * 绝对零度脉冲（原作 {@code IceSpell} 的 pulse 分支）：
     * 冻结伤害 + 霜蚀累积，冰霜长袍玩家免疫，随后施加环境寒冷。
     */
    private void domainPulse(List<LivingEntity> victims) {
        // 半血仪式同属二阶段，寒冷强度按强化值结算
        boolean empowered = this.getPhase() != PHASE_NORMAL;
        for (LivingEntity victim : victims) {
            if (victim instanceof Player player && CuriosFinder.hasFrostRobes(player)) {
                continue;
            }
            FrostbiteHelper.hurt(victim, this, this,
                    EntityConfig.absolutePulseDamage, DOMAIN_PULSE_COLD, true);
            victim.addEffect(new MobEffectInstance(GoetyEffects.FREEZING, 300), this);
            FrostbiteHelper.addEnvironmental(victim, empowered ? 5.0F : 2.0F);
        }
    }

    /** 冰雨：随机在某个目标头顶生成一枚高伤害冰刺。 */
    private void spawnIceRain(ServerLevel level, List<LivingEntity> victims) {
        if (victims.isEmpty()) {
            return;
        }
        LivingEntity victim = victims.get(this.random.nextInt(victims.size()));
        Vec3 origin = victim.position().add(0.0D, 12.0D + this.random.nextDouble() * 4.0D, 0.0D);
        HermitIceSpike spike = new HermitIceSpike(level, this);
        spike.setDamageAndCold(EntityConfig.absoluteSpikeDamage, DOMAIN_PULSE_COLD);
        spike.setPos(origin.x, origin.y, origin.z);
        Vec3 aim = victim.getEyePosition().subtract(origin);
        spike.shoot(aim.x, aim.y, aim.z, 1.04F, 8.0F);
        if (level.addFreshEntity(spike)) {
            this.playSound(ModSounds.ICE_HERMIT_BEAM.get(), 1.0F, 1.1F);
        }
    }

    private void ensureRitualPillars(ServerLevel level) {
        BlockPos center = this.getArenaCenter();
        for (int i = 0; i < 4; i++) {
            if (this.pillarIds[i] != null || (this.brokenPillarMask & (1 << i)) != 0) {
                continue;
            }
            int localX = (i == 1 || i == 2) ? RITUAL_PILLAR_OFFSET : -RITUAL_PILLAR_OFFSET;
            int localZ = (i >= 2) ? RITUAL_PILLAR_OFFSET : -RITUAL_PILLAR_OFFSET;
            BlockPos pos = this.rotateArenaOffset(center, localX, localZ);
            pos = HermitGlacialWall.groundBelow(level, pos);
            AABB box = new AABB(pos.getX(), pos.getY(), pos.getZ(),
                    pos.getX() + 1.0D, pos.getY() + 3.1D, pos.getZ() + 1.0D);
            if (!level.noCollision(box)) {
                // 位置不可用视为该冰柱已损毁，避免每 tick 反复尝试
                this.brokenPillarMask |= 1 << i;
                continue;
            }
            HermitGlacialWall pillar = HermitGlacialWall.spawn(this, null, false,
                    Vec3.atBottomCenterOf(pos), 0.0F);
            pillar.setRitualPillar(i);
            this.pillarIds[i] = pillar.getUUID();
        }
    }

    private void updateBrokenPillars(ServerLevel level) {
        for (int i = 0; i < 4; i++) {
            UUID id = this.pillarIds[i];
            if (id == null) {
                continue;
            }
            Entity entity = level.getEntity(id);
            if (entity instanceof LivingEntity living && living.isAlive()) {
                continue;
            }
            this.pillarIds[i] = null;
            this.brokenPillarMask |= 1 << i;
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK,
                            Blocks.BLUE_ICE.defaultBlockState()),
                    this.getArenaCenter().getX(), this.getY(), this.getArenaCenter().getZ(),
                    0, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    private void removeRitualPillars(ServerLevel level) {
        for (int i = 0; i < 4; i++) {
            UUID id = this.pillarIds[i];
            if (id == null) {
                continue;
            }
            if (level.getEntity(id) instanceof HermitGlacialWall wall) {
                wall.discard();
            }
            this.pillarIds[i] = null;
        }
    }

    private void endRitual(boolean interrupted) {
        if (this.level() instanceof ServerLevel serverLevel) {
            if (!interrupted) {
                for (LivingEntity victim : serverLevel.getEntitiesOfClass(LivingEntity.class,
                        this.getArenaBounds(), this::isValidVictim)) {
                    victim.hurt(this.damageSources().indirectMagic(this, this), 6.0F);
                    victim.addEffect(new MobEffectInstance(GoetyEffects.FREEZING, 1000), this);
                }
                this.setHealth(this.getMaxHealth() * 0.75F);
            }
            this.removeRitualPillars(serverLevel);
        }
        this.ritualTicks = 0;
        this.ritualElapsed = 0;
        this.brokenPillarMask = 0;
        Arrays.fill(this.pillarIds, null);
        this.staggerTicks = interrupted ? RITUAL_STAGGER : 0;
        this.entityData.set(RITUAL_TICKS, 0);
        this.entityData.set(STAGGER_TICKS, this.staggerTicks);
        this.setNoAi(false);
        this.applyEmpowered();
        this.playSound(ModSounds.ICE_HERMIT_POST.get(), 1.2F, 1.0F);
    }

    /** 按竞技场朝向旋转四角偏移。 */
    private BlockPos rotateArenaOffset(BlockPos center, int x, int z) {
        return switch (this.arenaRotation) {
            case CLOCKWISE_90 -> new BlockPos(center.getX() - z, center.getY(), center.getZ() + x);
            case CLOCKWISE_180 -> new BlockPos(center.getX() - x, center.getY(), center.getZ() - z);
            case COUNTERCLOCKWISE_90 -> new BlockPos(center.getX() + z, center.getY(), center.getZ() - x);
            default -> center.offset(x, 0, z);
        };
    }

    /**
     * 仪式期间 BOSS 无敌：必须打碎四根冰柱才能中断。
     */
    @Override
    public boolean hurt(@NotNull DamageSource source, float amount) {
        if (this.ritualTicks > 0 && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return false;
        }
        return super.hurt(source, amount);
    }

    /**
     * 单次受击上限：对应原作 2.3.6（RF 4.9）的 {@code EntityConfig.maximumDamagePerHit}。
     * <p>
     * 截断发生在护甲/附魔减免、吸收与 {@code LivingDamageEvent.Pre} 之后，作用对象是最终生命伤害；
     * 绕过无敌的伤害（{@code BYPASSES_INVULNERABILITY}）不受此上限约束。
     */
    @Override
    protected void actuallyHurt(@NotNull DamageSource source, float amount) {
        if (this.isInvulnerableTo(source)) {
            return;
        }
        DamageContainer container = this.damageContainers.peek();
        container.setReduction(DamageContainer.Reduction.ARMOR,
                container.getNewDamage() - this.getDamageAfterArmorAbsorb(source, container.getNewDamage()));
        this.getDamageAfterMagicAbsorb(source, container.getNewDamage());
        float damage = CommonHooks.onLivingDamagePre(this, container);
        container.setReduction(DamageContainer.Reduction.ABSORPTION,
                Math.min(this.getAbsorptionAmount(), damage));
        float absorbed = Math.min(damage, container.getReduction(DamageContainer.Reduction.ABSORPTION));
        this.setAbsorptionAmount(Math.max(0.0F, this.getAbsorptionAmount() - absorbed));
        if (absorbed > 0.0F && absorbed < Float.MAX_VALUE && source.getEntity() instanceof ServerPlayer serverPlayer) {
            serverPlayer.awardStat(Stats.DAMAGE_DEALT_ABSORBED, Math.round(absorbed * 10.0F));
        }
        float healthDamage = container.getNewDamage();
        if (!source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            healthDamage = Math.min(healthDamage,
                    ApollyonConfig.ICE_HERMIT_MAXIMUM_DAMAGE_PER_HIT.get().floatValue());
            container.setNewDamage(healthDamage);
        }
        if (healthDamage != 0.0F) {
            this.getCombatTracker().recordDamage(source, healthDamage);
            this.setHealth(this.getHealth() - healthDamage);
            this.gameEvent(GameEvent.ENTITY_DAMAGE);
            this.onDamageTaken(container);
        }
        CommonHooks.onLivingDamagePost(this, container);
    }

    /**
     * 冰川之墙：在目标周围升起一圈（或一列）蓝冰碑体。
     * <p>
     * 原作从 12 根直线墙与 16 根方形围墙中随机选择；墙体自身会周期性地
     * 冻结并伤害靠近的目标，寿命结束后自然消失。
     */
    private void castGlacialWall(LivingEntity target) {
        if (this.castingTicks > 0) {
            return;
        }
        this.wallCooldown = this.isEmpowered() ? 180 : 320;
        this.beginCast(SKILL_GLACIAL_WALL, 18);
        this.playSound(ModSounds.ICE_HERMIT_BEAM.get(), 1.0F, 0.6F);

        boolean square = this.random.nextBoolean();
        int count = square ? 16 : 12;
        Level level = this.level();
        for (int i = 0; i < count; i++) {
            double x;
            double z;
            if (square) {
                int side = i / 4;
                int step = i % 4;
                x = switch (side) {
                    case 0 -> -2 + step;
                    case 1 -> 2.0D;
                    case 2 -> 2 - step;
                    default -> -2.0D;
                };
                z = switch (side) {
                    case 0 -> -2.0D;
                    case 1 -> -2 + step;
                    case 2 -> 2.0D;
                    default -> 2 - step;
                };
            } else {
                boolean acrossZ = target.getDirection().getAxis()
                        == net.minecraft.core.Direction.Axis.X;
                x = acrossZ ? 2.0D : i - 6;
                z = acrossZ ? i - 6 : 2.0D;
            }
            BlockPos pos = BlockPos.containing(target.getX() + x, target.getY(), target.getZ() + z);
            pos = HermitGlacialWall.groundBelow(level, pos);
            AABB box = new AABB(pos.getX(), pos.getY(), pos.getZ(),
                    pos.getX() + 1.0D, pos.getY() + 3.1D, pos.getZ() + 1.0D);
            if (!level.noCollision(box)) {
                continue;
            }
            Vec3 spawnPos = Vec3.atBottomCenterOf(pos);
            HermitGlacialWall wall = HermitGlacialWall.spawn(this, target, this.isEmpowered(),
                    spawnPos, (float) (this.random.nextInt(4) * 90));
            if (this.arenaCenter != null && !this.getArenaBounds().contains(wall.position())) {
                wall.discard();
            }
        }
    }

    /**
     * 冰霜新星：半径 8 格内的有效目标受到伤害、减速与冻结，并向外击退。
     */
    private void castFrostNova() {
        if (this.castingTicks > 0) {
            return;
        }
        this.novaCooldown = this.isEmpowered() ? 140 : 220;
        this.beginCast(SKILL_FROST_NOVA, 12);
        this.playSound(ModSounds.ICE_HERMIT_BEAM.get(), 1.2F, 0.7F);

        double radius = 8.0D;
        AABB area = this.getBoundingBox().inflate(radius, 3.0D, radius);
        for (LivingEntity victim : this.level().getEntitiesOfClass(LivingEntity.class, area,
                candidate -> candidate != this && this.isValidVictim(candidate))) {
            victim.hurt(this.damageSources().mobAttack(this), 10.0F);
            victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1), this);
            victim.setTicksFrozen(Math.max(victim.getTicksFrozen(), 200));
            Vec3 push = victim.position().subtract(this.position());
            if (push.lengthSqr() > 1.0E-4D) {
                push = push.normalize().scale(0.6D);
                victim.push(push.x, 0.2D, push.z);
            }
        }

        if (this.level() instanceof ServerLevel serverLevel) {
            BlockParticleOption ice = new BlockParticleOption(ParticleTypes.BLOCK,
                    Blocks.BLUE_ICE.defaultBlockState());
            for (int i = 0; i < 64; i++) {
                double angle = i * Math.PI * 2.0D / 64.0D;
                double x = this.getX() + Math.cos(angle) * radius;
                double z = this.getZ() + Math.sin(angle) * radius;
                serverLevel.sendParticles(ice, x, this.getY() + 0.4D, z, 2, 0.1D, 0.1D, 0.1D, 0.02D);
            }
            serverLevel.sendParticles(ParticleTypes.SNOWFLAKE,
                    this.getX(), this.getY() + 1.0D, this.getZ(), 40, radius * 0.6D, 0.5D, radius * 0.6D, 0.02D);
        }
    }

    private void castIceSpike(LivingEntity target) {
        if (this.castingTicks > 0) {
            return;
        }
        this.beginCast(SKILL_ICE_SPIKE, 10);
        this.attackCooldown = this.isEmpowered() ? 55 : 90;
        this.playSound(ModSounds.ICE_HERMIT_BEAM.get(), 1.0F, 1.0F);

        HermitIceSpike spike = new HermitIceSpike(this.level(), this);
        Vec3 aim = target.getEyePosition().subtract(this.getEyePosition()).normalize();
        spike.setPos(this.getX(), this.getEyeY() - 0.2D, this.getZ());
        spike.shoot(aim.x, aim.y, aim.z, 1.4F, 3.0F);
        this.level().addFreshEntity(spike);

        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BLUE_ICE.defaultBlockState()),
                    this.getX(), this.getEyeY() - 0.2D, this.getZ(), 12, 0.2D, 0.2D, 0.2D, 0.05D);
        }
    }

    // ------------------------------------------------------------------
    // 冻结处决
    // ------------------------------------------------------------------

    /** 在竞技场内寻找最近的冻结目标。 */
    @Nullable
    private LivingEntity findFrozenVictim() {
        if (!(this.level() instanceof ServerLevel)) {
            return null;
        }
        LivingEntity nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (LivingEntity candidate : this.level().getEntitiesOfClass(LivingEntity.class,
                this.getArenaBounds(), this::isValidVictim)) {
            if (!isFrozenTarget(candidate)) {
                continue;
            }
            double distance = this.distanceToSqr(candidate);
            if (distance < nearestDistance) {
                nearest = candidate;
                nearestDistance = distance;
            }
        }
        return nearest;
    }

    /**
     * 冰锥处决：冻结目标脚下直接生成 hover=0 的冰锥，命中时结算处决伤害；
     * 强化阶段命中后回复 50 点生命。
     */
    private void castExecute(LivingEntity target) {
        if (this.castingTicks > 0) {
            return;
        }
        this.beginCast(SKILL_ICE_CHUNK, 20);
        this.executeCooldown = EXECUTION_COOLDOWN;
        this.playSound(ModSounds.ICE_HERMIT_BEAM.get(), 1.4F, 0.5F);
        this.getNavigation().stop();
        this.getLookControl().setLookAt(target, 90.0F, 90.0F);
        HermitIceChunk chunk = HermitIceChunk.spawn(this, target, this.isEmpowered(), target.position());
        chunk.setHoverTicks(0);
        chunk.setExecution(true);
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BLUE_ICE.defaultBlockState()),
                    target.getX(), target.getY() + 0.2D, target.getZ(), 24, 0.4D, 0.2D, 0.4D, 0.04D);
        }
    }

    // ------------------------------------------------------------------
    // 最终领域：绝对零度（血量 25% 以下）
    // ------------------------------------------------------------------

    private void beginFinalPhase() {
        this.finalStarted = true;
        this.finalActive = false;
        this.finalElapsed = 0;
        this.cachedFinalVictims = List.of();
        this.cachedDomainVictims = List.of();
        this.entityData.set(FINAL_PHASE, true);
        this.entityData.set(CASTING, false);
        this.entityData.set(SKILL_ID, SKILL_NONE);
        this.castingTicks = 0;
        this.getNavigation().stop();
        this.setDeltaMovement(0.0D, Math.min(0.0D, this.getDeltaMovement().y), 0.0D);
        this.setNoAi(true);
        this.playSound(ModSounds.ICE_HERMIT_BEAM.get(), 1.5F, 0.4F);
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.SNOWFLAKE,
                    this.getX(), this.getY() + 1.0D, this.getZ(), 100, 6.0D, 1.5D, 6.0D, 0.05D);
        }
    }

    private void tickFinalPhase(ServerLevel level) {
        this.getNavigation().stop();
        this.setDeltaMovement(0.0D, Math.min(0.0D, this.getDeltaMovement().y), 0.0D);
        int elapsed = this.finalElapsed;
        this.finalElapsed++;

        // 开场蓄力：BOSS 原地引导，脚下不断积聚冰霜
        if (elapsed < FINAL_WARMUP) {
            if (elapsed % 4 == 0) {
                level.sendParticles(ParticleTypes.SNOWFLAKE,
                        this.getX(), this.getY() + 1.0D, this.getZ(), 24,
                        FINAL_RADIUS * 0.75D, 1.5D, FINAL_RADIUS * 0.75D, 0.02D);
            }
            return;
        }
        // 领域开启：一次性推挤 + 冰环爆发
        if (!this.finalActive) {
            this.finalActive = true;
            List<LivingEntity> victims = this.finalVictims(level);
            this.pushFinal(victims);
            this.spawnFinalRing(level);
            this.playSound(ModSounds.ICE_HERMIT_BEAM.get(), 1.6F, 0.3F);
            return;
        }

        int domainTime = elapsed - FINAL_WARMUP;
        if (domainTime >= FINAL_DURATION) {
            this.endFinalPhase();
            return;
        }

        // 索引缓存：终域每 tick 扫 120×48×120 开销过大，按 4 tick 刷新。
        if (domainTime % 4 == 0 || this.cachedFinalVictims.isEmpty()) {
            this.cachedFinalVictims = this.finalVictims(level);
        }
        List<LivingEntity> victims = this.cachedFinalVictims;

        // 绝对零度脉冲（原作终域脉冲同样使用冻结伤害与霜蚀累积）
        if (domainTime % FINAL_PULSE_INTERVAL == 0) {
            this.domainPulse(victims);
            level.sendParticles(ParticleTypes.SNOWFLAKE,
                    this.getX(), this.getY() + 1.0D, this.getZ(), 48,
                    FINAL_RADIUS * 0.6D, 2.0D, FINAL_RADIUS * 0.6D, 0.02D);
        }
        // 冰雨：终域每 4 tick 随机落下高伤害冰刺
        if (domainTime % RITUAL_RAIN_INTERVAL == 0) {
            this.spawnIceRain(level, victims);
        }
        // 领域边界冰环
        if (domainTime % 40 == 0) {
            this.spawnFinalRing(level);
        }
        // 光束爆发：每 400 tick 周期的前 160 tick 内，每 20 tick 在目标与其前进方向生成一对预警线
        int burstElapsed = domainTime % FINAL_BEAM_BURST_PERIOD;
        if (burstElapsed < FINAL_BURST_DURATION && burstElapsed % FINAL_BEAM_INTERVAL == 0) {
            boolean spawned = false;
            for (LivingEntity victim : victims) {
                HermitIceBeamWarning.spawn(this, victim.position(), true,
                        EntityConfig.finalBeamDamage, FINAL_BEAM_COLD);
                Vec3 ahead = victim.position().add(horizontalDirection(victim).scale(FINAL_BEAM_OFFSET));
                HermitIceBeamWarning.spawn(this, ahead, true,
                        EntityConfig.finalBeamDamage, FINAL_BEAM_COLD);
                spawned = true;
            }
            if (spawned) {
                this.playSound(ModSounds.ICE_HERMIT_BEAM.get(), 1.3F, 0.6F);
            }
        }
        // 终域中仍会处决冻结目标
        if (this.executeCooldown <= 0) {
            LivingEntity frozen = this.findFrozenVictim();
            if (frozen != null) {
                this.setTarget(frozen);
                this.lastTargetId = frozen.getUUID();
                this.castExecute(frozen);
            }
        }
    }

    private List<LivingEntity> finalVictims(ServerLevel level) {
        return level.getEntitiesOfClass(LivingEntity.class,
                this.getBoundingBox().inflate(FINAL_RADIUS, 24.0D, FINAL_RADIUS), this::isValidVictim);
    }

    /** 最终领域的开场一次性击退（原作 initialPushRadius 40 / initialPushSpeed 1.5）。 */
    private void pushFinal(List<LivingEntity> victims) {
        for (LivingEntity victim : victims) {
            Vec3 offset = new Vec3(victim.getX() - this.getX(), 0.0D, victim.getZ() - this.getZ());
            double distanceSqr = offset.lengthSqr();
            if (distanceSqr > FINAL_INITIAL_PUSH_RADIUS * FINAL_INITIAL_PUSH_RADIUS) {
                continue;
            }
            Vec3 direction;
            if (distanceSqr < 1.0E-4D) {
                direction = horizontalDirection(victim);
            } else {
                double length = Math.sqrt(distanceSqr);
                direction = new Vec3(offset.x / length, 0.0D, offset.z / length);
            }
            victim.push(direction.x * FINAL_INITIAL_PUSH_SPEED, 0.0D, direction.z * FINAL_INITIAL_PUSH_SPEED);
        }
    }

    private void spawnFinalRing(ServerLevel level) {
        BlockParticleOption ice = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BLUE_ICE.defaultBlockState());
        for (int i = 0; i < 96; i++) {
            double angle = i * Math.PI * 2.0D / 96.0D;
            level.sendParticles(ice,
                    this.getX() + Math.cos(angle) * FINAL_RADIUS, this.getY() + 0.3D,
                    this.getZ() + Math.sin(angle) * FINAL_RADIUS, 1,
                    0.05D, 0.05D, 0.05D, 0.01D);
        }
    }

    private void endFinalPhase() {
        this.finalStarted = false;
        this.finalActive = false;
        this.finalElapsed = 0;
        this.finalCooldown = FINAL_COOLDOWN;
        this.entityData.set(FINAL_PHASE, false);
        this.entityData.set(CASTING, false);
        this.entityData.set(SKILL_ID, SKILL_NONE);
        this.castingTicks = 0;
        this.setNoAi(false);
        this.playSound(ModSounds.ICE_HERMIT_POST.get(), 1.0F, 0.8F);
    }

    /** 目标当前的移动方向；静止时退回朝向方向。 */
    private static Vec3 horizontalDirection(LivingEntity target) {
        Vec3 motion = target.getDeltaMovement();
        double speed = Math.sqrt(motion.x * motion.x + motion.z * motion.z);
        if (speed > 1.0E-4D) {
            return new Vec3(motion.x / speed, 0.0D, motion.z / speed);
        }
        float yaw = (float) Math.toRadians(target.getYRot());
        return new Vec3(-Mth.sin(yaw), 0.0D, Mth.cos(yaw));
    }

    private void teleportNear(LivingEntity target) {
        double angle = this.random.nextDouble() * Math.PI * 2.0D;
        double distance = 5.0D + this.random.nextDouble() * 5.0D;
        double x = target.getX() + Math.cos(angle) * distance;
        double z = target.getZ() + Math.sin(angle) * distance;
        if (this.arenaCenter != null) {
            AABB bounds = this.getArenaBounds();
            x = Math.max(bounds.minX + 2.0D, Math.min(bounds.maxX - 2.0D, x));
            z = Math.max(bounds.minZ + 2.0D, Math.min(bounds.maxZ - 2.0D, z));
        }
        // 目标落点必须能容纳 BOSS，避免瞬移进冰块后窒息
        double y = target.getY();
        AABB box = new AABB(x - 0.3D, y, z - 0.3D, x + 0.3D, y + 1.95D, z + 0.3D);
        for (int i = 0; i < 3 && !this.level().noCollision(this, box); i++) {
            y += 1.0D;
            box = box.move(0.0D, 1.0D, 0.0D);
        }
        if (!this.level().noCollision(this, box)) {
            this.teleportCooldown = 20;
            return;
        }
        this.entityData.set(TELEPORT_TIME, 6);
        this.teleportCooldown = this.isEmpowered() ? 120 : 220;
        this.randomTeleport(x, y, z, true);
        this.playSound(ModSounds.ICE_HERMIT_BEAM.get(), 0.8F, 1.6F);
        if (this.level() instanceof ServerLevel serverLevel) {
            // 落点周围的风暴汇聚轨迹（原作 IceHermitTeleport）
            for (int i = 0; i < 12; i++) {
                double vertical = 1.0D - 2.0D * ((double) i + 0.5D) / 12.0D;
                double ring = Math.sqrt(1.0D - vertical * vertical);
                double windAngle = i * Math.PI * (3.0D - Math.sqrt(5.0D));
                serverLevel.sendParticles(new FreeWindGatherParticleOption(0.2F, 0.55F, 1.0F, 5, 0.3F, 15, this.getId()),
                        x + 3.0D * ring * Math.cos(windAngle),
                        y + 1.0D + 3.0D * vertical,
                        z + 3.0D * ring * Math.sin(windAngle),
                        1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }
    }

    /** BOSS 不因远离玩家而消失（原作同样设置持久化）。 */
    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    // ------------------------------------------------------------------
    // 死亡 / 存档 / 音效
    // ------------------------------------------------------------------

    @Override
    public void die(@NotNull DamageSource source) {
        this.bossEvent.removeAllPlayers();
        this.playSound(ModSounds.ICE_HERMIT_POST.get(), 1.0F, 1.0F);
        // 死亡雪崩：大范围雪花 + 蓝冰碎屑，对应原作的冰隐士消亡粒子
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.SNOWFLAKE,
                    this.getX(), this.getY() + 1.0D, this.getZ(), 180,
                    2.2D, 1.6D, 2.2D, 0.08D);
            serverLevel.sendParticles(
                    new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BLUE_ICE.defaultBlockState()),
                    this.getX(), this.getY() + 0.6D, this.getZ(), 60,
                    1.8D, 1.0D, 1.8D, 0.1D);
            serverLevel.sendParticles(ModParticleTypes.HERMIT_DEATH_SNOW.get(),
                    this.getX(), this.getY() + 1.0D, this.getZ(), 120,
                    1.8D, 1.4D, 1.8D, 0.12D);
        }
        super.die(source);
    }

    @Override
    public void remove(@NotNull RemovalReason reason) {
        this.bossEvent.removeAllPlayers();
        super.remove(reason);
    }

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.arenaCenter != null) {
            tag.putLong("ArenaCenter", this.arenaCenter.asLong());
        }
        tag.putString("ArenaRotation", this.arenaRotation.name());
        tag.putInt("HermitPhase", this.getPhase());
        tag.putBoolean("RitualTriggered", this.ritualTriggered);
        tag.putBoolean("HermitEnraged", this.enraged);
        tag.putInt("ActiveTicks", this.activeTicks);
        tag.putInt("RitualTicks", this.ritualTicks);
        tag.putInt("RitualElapsed", this.ritualElapsed);
        tag.putInt("BrokenPillars", this.brokenPillarMask);
        tag.putBoolean("FinalStarted", this.finalStarted);
        tag.putBoolean("FinalActive", this.finalActive);
        tag.putInt("FinalElapsed", this.finalElapsed);
        tag.putInt("FinalCooldown", this.finalCooldown);
        tag.putInt("ExecuteCooldown", this.executeCooldown);
        // 其余冷却、施法/硬直计时与当前技能必须对称存档，否则重载后技能节奏丢失。
        tag.putInt("AttackCooldown", this.attackCooldown);
        tag.putInt("TeleportCooldown", this.teleportCooldown);
        tag.putInt("NovaCooldown", this.novaCooldown);
        tag.putInt("WallCooldown", this.wallCooldown);
        tag.putInt("StormCooldown", this.stormCooldown);
        tag.putInt("CloudCooldown", this.cloudCooldown);
        tag.putInt("BeamCooldown", this.beamCooldown);
        tag.putInt("ChunkCooldown", this.chunkCooldown);
        tag.putInt("CastingTicks", this.castingTicks);
        tag.putInt("CastingSkill", this.entityData.get(SKILL_ID));
        tag.putInt("StaggerTicks", this.staggerTicks);
        for (int i = 0; i < this.pillarIds.length; i++) {
            if (this.pillarIds[i] != null) {
                tag.putUUID("Pillar" + i, this.pillarIds[i]);
            }
        }
        if (this.lastTargetId != null) {
            tag.putUUID("HermitTarget", this.lastTargetId);
        }
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("ArenaCenter")) {
            this.arenaCenter = BlockPos.of(tag.getLong("ArenaCenter"));
        }
        if (tag.contains("ArenaRotation")) {
            this.arenaRotation = parseRotation(tag.getString("ArenaRotation"));
        }
        this.entityData.set(PHASE, tag.getInt("HermitPhase"));
        this.lastTargetId = tag.hasUUID("HermitTarget") ? tag.getUUID("HermitTarget") : null;
        this.ritualTriggered = tag.getBoolean("RitualTriggered");
        this.enraged = tag.getBoolean("HermitEnraged");
        this.activeTicks = tag.getInt("ActiveTicks");
        this.ritualTicks = tag.getInt("RitualTicks");
        this.ritualElapsed = tag.getInt("RitualElapsed");
        this.brokenPillarMask = tag.getInt("BrokenPillars");
        this.finalStarted = tag.getBoolean("FinalStarted");
        this.finalActive = tag.getBoolean("FinalActive");
        this.finalElapsed = tag.getInt("FinalElapsed");
        this.finalCooldown = tag.getInt("FinalCooldown");
        this.executeCooldown = tag.getInt("ExecuteCooldown");
        this.attackCooldown = tag.getInt("AttackCooldown");
        this.teleportCooldown = tag.getInt("TeleportCooldown");
        this.novaCooldown = tag.getInt("NovaCooldown");
        this.wallCooldown = tag.getInt("WallCooldown");
        this.stormCooldown = tag.getInt("StormCooldown");
        this.cloudCooldown = tag.getInt("CloudCooldown");
        this.beamCooldown = tag.getInt("BeamCooldown");
        this.chunkCooldown = tag.getInt("ChunkCooldown");
        this.castingTicks = tag.getInt("CastingTicks");
        int savedSkill = tag.getInt("CastingSkill");
        this.entityData.set(CASTING, this.castingTicks > 0);
        this.entityData.set(SKILL_ID, this.castingTicks > 0 ? savedSkill : SKILL_NONE);
        this.staggerTicks = tag.getInt("StaggerTicks");
        this.entityData.set(RITUAL_TICKS, this.ritualTicks);
        this.entityData.set(STAGGER_TICKS, this.staggerTicks);
        this.entityData.set(FINAL_PHASE, this.finalStarted);
        for (int i = 0; i < this.pillarIds.length; i++) {
            this.pillarIds[i] = tag.hasUUID("Pillar" + i) ? tag.getUUID("Pillar" + i) : null;
        }
        // 读档时恢复二阶段属性（临时修饰符不随存档保存）
        this.applyEmpoweredAttributes();
        // 读档时恢复仪式的静止状态
        this.setNoAi(this.ritualTicks > 0 || this.finalStarted);
    }

    /** 非法/旧版本存档的旋转名不能抛异常，回退到 {@link Rotation#NONE}。 */
    private static Rotation parseRotation(String name) {
        for (Rotation rotation : Rotation.values()) {
            if (rotation.name().equals(name)) {
                return rotation;
            }
        }
        return Rotation.NONE;
    }

    @Nullable
    @Override
    protected SoundEvent getHurtSound(@NotNull DamageSource source) {
        return null;
    }

    @Nullable
    @Override
    protected SoundEvent getDeathSound() {
        return null;
    }
}
