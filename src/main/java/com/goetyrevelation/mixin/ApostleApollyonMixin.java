package com.goetyrevelation.mixin;

import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.Polarice3.Goety.common.entities.hostile.cultists.SpellCastingCultist;
import com.Polarice3.Goety.common.entities.neutral.AbstractObsidianMonolith;
import com.Polarice3.Goety.common.entities.neutral.Owned;
import com.Polarice3.Goety.common.entities.projectiles.NetherMeteor;
import com.Polarice3.Goety.common.entities.util.FireBlastTrap;
import com.Polarice3.Goety.config.AttributesConfig;
import com.Polarice3.Goety.config.MobsConfig;
import com.Polarice3.Goety.utils.MobUtil;
import com.goetyrevelation.RevelationLegacyItems;
import com.goetyrevelation.config.ApollyonConfig;
import com.goetyrevelation.goal.ApollyonDeathArrowGoal;
import com.goetyrevelation.item.RevelationCurios;
import com.goetyrevelation.util.ApollyonAbilityHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 让 Goety 的 Apostle 成为「阿波利昂」：新增状态同步数据、14 段血量称号、掉落与下界强化。
 * <p>
 * 对应原作 {@code z1gned.goetyrevelation.mixin.ApostleMixin}（1.21.1 NeoForge 适配版）。
 */
@Mixin(Apostle.class)
public abstract class ApostleApollyonMixin extends SpellCastingCultist implements ApollyonAbilityHelper {

    @Unique
    private static final EntityDataAccessor<Boolean> APOLLYON =
            SynchedEntityData.defineId(Apostle.class, EntityDataSerializers.BOOLEAN);
    @Unique
    private static final EntityDataAccessor<Integer> HIT_COOLDOWN =
            SynchedEntityData.defineId(Apostle.class, EntityDataSerializers.INT);
    @Unique
    private static final EntityDataAccessor<Boolean> SHOOTING =
            SynchedEntityData.defineId(Apostle.class, EntityDataSerializers.BOOLEAN);
    @Unique
    private static final EntityDataAccessor<Boolean> SILENT =
            SynchedEntityData.defineId(Apostle.class, EntityDataSerializers.BOOLEAN);
    @Unique
    private static final EntityDataAccessor<Boolean> DOOM =
            SynchedEntityData.defineId(Apostle.class, EntityDataSerializers.BOOLEAN);
    @Unique
    private static final EntityDataAccessor<Boolean> SETTING_DOOM =
            SynchedEntityData.defineId(Apostle.class, EntityDataSerializers.BOOLEAN);
    @Unique
    private static final EntityDataAccessor<Integer> TIME =
            SynchedEntityData.defineId(Apostle.class, EntityDataSerializers.INT);
    @Unique
    private static final EntityDataAccessor<Integer> DEATH_LEFT =
            SynchedEntityData.defineId(Apostle.class, EntityDataSerializers.INT);
    @Unique
    private static final EntityDataAccessor<Integer> DEATH_GROWING =
            SynchedEntityData.defineId(Apostle.class, EntityDataSerializers.INT);
    @Unique
    private static final EntityDataAccessor<Integer> DEATH_FINAL =
            SynchedEntityData.defineId(Apostle.class, EntityDataSerializers.INT);
    @Unique
    private static final EntityDataAccessor<Byte> DEATH_FLAGS =
            SynchedEntityData.defineId(Apostle.class, EntityDataSerializers.BYTE);
    @Unique
    private static final EntityDataAccessor<Boolean> ILLUSION_MODE =
            SynchedEntityData.defineId(Apostle.class, EntityDataSerializers.BOOLEAN);

    /** 巨石护盾连续存在的 tick 数（防止巨石召唤失败/失效后 obsidianInvul 永久不清零）。 */
    @Unique
    private int revelation$monolithShieldTicks;
    /** 巨石护盾开启但 32 格内没有己方巨石的连续 tick 数。 */
    @Unique
    private int revelation$monolithMissingTicks;

    /** 当前已设置的称号名与维度，避免每 tick 重建 Component 并把自定义名标脏同步。 */
    @Unique
    private int revelation$nameTitle = Integer.MIN_VALUE;
    @Unique
    private boolean revelation$nameNether;

    /** 客户端末日幻影：插值剩余 tick。 */
    @Unique
    private int revelation$illusionTicks;
    /** 客户端末日幻影：是否已生成过偏移。 */
    @Unique
    private boolean revelation$illusionSeeded;
    /** 客户端末日幻影：上一 tick 的攻击动画进度，用于检测挥击起点。 */
    @Unique
    private float revelation$lastAttackAnim;
    /** 客户端末日幻影：上一帧 / 当前帧的四组偏移。 */
    @Unique
    private final net.minecraft.world.phys.Vec3[][] revelation$illusionOffsets =
            new net.minecraft.world.phys.Vec3[][]{
                    {net.minecraft.world.phys.Vec3.ZERO, net.minecraft.world.phys.Vec3.ZERO,
                            net.minecraft.world.phys.Vec3.ZERO, net.minecraft.world.phys.Vec3.ZERO},
                    {net.minecraft.world.phys.Vec3.ZERO, net.minecraft.world.phys.Vec3.ZERO,
                            net.minecraft.world.phys.Vec3.ZERO, net.minecraft.world.phys.Vec3.ZERO}};

    @Shadow
    public abstract boolean isSecondPhase();

    @Shadow
    public abstract boolean isSettingUpSecond();

    @Shadow
    public abstract void setRegen(boolean value);

    @Shadow
    public abstract boolean isInNether();

    @Shadow
    protected abstract NetherMeteor getNetherMeteor();

    @Shadow
    public abstract void setTornadoCoolDown(int value);

    @Shadow
    public abstract void setMonolithCoolDown(int value);

    @Shadow
    public abstract void setConfigurableAttributes();

    @Shadow
    public abstract net.minecraft.world.entity.projectile.AbstractArrow getArrow(ItemStack stack, float damage);

    protected ApostleApollyonMixin(EntityType<? extends SpellCastingCultist> type, Level level) {
        super(type, level);
    }

    @Inject(method = "addAdditionalSaveData", at = @At("HEAD"))
    private void revelation$writeNbt(CompoundTag tag, CallbackInfo ci) {
        tag.putBoolean("isApollyon", this.allTitlesApostle_1_20_1$isApollyon());
        tag.putInt("deathPerformance", this.revelation$getDeathTimeLeft());
        tag.putInt("deathGrowTime", this.revelation$getDeathGrowingTime());
        tag.putInt("finalDeathTime", this.revelation$getFinalDeathTime());
        tag.putByte("ApollyonDeathFlags", (byte) this.entityData.get(DEATH_FLAGS));
        tag.putBoolean("IllusionMode", this.illusionMode());
    }

    @Inject(method = "readAdditionalSaveData", at = @At("HEAD"))
    private void revelation$readNbt(CompoundTag tag, CallbackInfo ci) {
        this.allTitlesApostle_1_20_1$setApollyon(tag.getBoolean("isApollyon"));
        this.revelation$setDeathTimeLeft(tag.getInt("deathPerformance"));
        this.revelation$setDeathGrowingTime(tag.getInt("deathGrowTime"));
        this.revelation$setFinalDeathTime(tag.contains("finalDeathTime")
                ? tag.getInt("finalDeathTime") : -1);
        this.entityData.set(DEATH_FLAGS, tag.getByte("ApollyonDeathFlags"));
        this.setIllusionMode(tag.getBoolean("IllusionMode"));
        // 读档时若仍在演出中，立刻恢复不可攻击/停 AI，避免加载后的第一 tick 被 AI 移动或打伤。
        if (this.revelation$getDeathTimeLeft() > 0) {
            this.setInvulnerable(true);
            this.setNoAi(true);
        }
    }

    /**
     * 读档发生在演出中时，原版 {@code readAdditionalSaveData} 会用存档里的 Health
     * 覆盖构造后的生命值；必须在 TAIL 再夹回 1.0，避免把演出期间积累的回血值带入下一段演出。
     */
    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void revelation$clampPerformanceHealth(CompoundTag tag, CallbackInfo ci) {
        if (this.revelation$getDeathTimeLeft() > 0) {
            this.setHealth(1.0F);
            this.setRegen(false);
        }
    }

    @Inject(method = "defineSynchedData", at = @At("TAIL"))
    private void revelation$defineData(SynchedEntityData.Builder builder, CallbackInfo ci) {
        builder.define(APOLLYON, false);
        builder.define(HIT_COOLDOWN, 0);
        builder.define(SHOOTING, false);
        builder.define(SILENT, false);
        builder.define(DOOM, false);
        builder.define(SETTING_DOOM, false);
        builder.define(TIME, 0);
        builder.define(DEATH_LEFT, -1);
        builder.define(DEATH_GROWING, 0);
        builder.define(DEATH_FINAL, -1);
        builder.define(DEATH_FLAGS, (byte) 0);
        builder.define(ILLUSION_MODE, false);
    }

    /** 阿波利昂的生命/护甲不接受 Goety 的常规配置覆盖。 */
    @Inject(method = "setConfigurableAttributes", at = @At("HEAD"), cancellable = true)
    private void revelation$resetBaseHealth(CallbackInfo ci) {
        if (this.allTitlesApostle_1_20_1$isApollyon()) {
            ci.cancel();
            AttributeInstance maxHealth = this.getAttribute(Attributes.MAX_HEALTH);
            if (maxHealth != null) {
                MobUtil.setBaseAttributes(maxHealth, ApollyonConfig.APOLLYON_HEALTH.get());
            }
            AttributeInstance armor = this.getAttribute(Attributes.ARMOR);
            if (armor != null) {
                MobUtil.setBaseAttributes(armor, AttributesConfig.ApostleArmor.get());
            }
            AttributeInstance toughness = this.getAttribute(Attributes.ARMOR_TOUGHNESS);
            if (toughness != null) {
                MobUtil.setBaseAttributes(toughness, AttributesConfig.ApostleToughness.get());
            }
        }
    }

    @Inject(method = "dropCustomDeathLoot", at = @At("HEAD"), cancellable = true)
    private void revelation$dropHalo(net.minecraft.server.level.ServerLevel level,
                                     net.minecraft.world.damagesource.DamageSource source,
                                     boolean recentlyHit, CallbackInfo ci) {
        Apostle apostle = (Apostle) (Object) this;
        // 演出期间绝不掉落；只有 FLAG_FINAL_KILL 置位后的真正死亡才结算。
        if (this.allTitlesApostle_1_20_1$isApollyon()
                && com.goetyrevelation.death.DeathPerformance.shouldPerform(apostle)
                && !com.goetyrevelation.death.DeathPerformance.isFinalKill(apostle)) {
            ci.cancel();
            return;
        }
        if (this.allTitlesApostle_1_20_1$isApollyon()) {
            ItemEntity item = this.spawnAtLocation(RevelationLegacyItems.ASCENSION_HALO.get());
            if (item != null) {
                item.setExtendedLifetime();
                item.setGlowingTag(true);
            }
            // 原作：下界击杀掉混音版唱片，其他维度掉主世界版
            this.spawnAtLocation(new net.minecraft.world.item.ItemStack(
                    this.isInNether() ? RevelationLegacyItems.DISC_ARCH_ILLAGER_REMIX.get()
                            : RevelationLegacyItems.DISC_ARCH_ILLAGER.get()));
            // 原作：下界击杀额外掉落真品恶蝗蛰针
            if (this.isInNether()) {
                ItemStack needle = new ItemStack(RevelationLegacyItems.THE_NEEDLE.get());
                RevelationCurios.TheNeedleItem.markReal(needle);
                this.spawnAtLocation(needle);
            }
        } else if (this.level().random.nextInt(10) == 0) {
            ItemEntity item = this.spawnAtLocation(RevelationLegacyItems.BROKEN_HALO.get());
            if (item != null) {
                item.setExtendedLifetime();
            }
        }
    }

    /**
     * 演出开始：拦截真正的 {@code die()}，只记录击杀来源并进入持续演出。
     * <p>
     * 原版/Goety 的 {@code die()} 一旦执行就会置 {@code dead=true} 并立即掉落战利品，
     * 演出复活后既无法再次死亡、物品也早已掉在地上。这里在 HEAD 取消，把真正死亡推迟到
     * {@code DeathPerformance.finish} 的最终分支（届时 FLAG_FINAL_KILL 已置位）。
     */
    @Inject(method = "die", at = @At("HEAD"), cancellable = true)
    private void revelation$deferDeath(net.minecraft.world.damagesource.DamageSource source, CallbackInfo ci) {
        Apostle apostle = (Apostle) (Object) this;
        if (com.goetyrevelation.death.DeathPerformance.isFinalKill(apostle)) {
            // 读档/重复 death 流程：战利品已结算过则只推进死亡状态，绝不再掉一次。
            if (com.goetyrevelation.death.DeathPerformance.isFinalLooted(apostle)) {
                ci.cancel();
                ((com.goetyrevelation.util.ApostleDeathStateAccess) apostle).revelation$setDead(true);
            }
            return;
        }
        // /kill 与创造模式强制击杀使用 generic_kill：直接进入最终死亡并允许掉落，
        // 不能被 560 tick 演出拦截，否则会导致“杀不死/复活”。
        if (source.is(net.minecraft.world.damagesource.DamageTypes.GENERIC_KILL)
                && this.allTitlesApostle_1_20_1$isApollyon()) {
            com.goetyrevelation.death.DeathPerformance.forceFinalKill(apostle);
            return;
        }
        if (!com.goetyrevelation.death.DeathPerformance.shouldPerform(apostle)) {
            return;
        }
        ci.cancel();
        if (!com.goetyrevelation.death.DeathPerformance.isPerforming(apostle)) {
            com.goetyrevelation.death.DeathPerformance.start(apostle, source);
        } else {
            com.goetyrevelation.death.DeathPerformance.recordSource(apostle, source);
        }
    }

    /**
     * 演出期间禁止一切治疗（原作 {@code ApollyonMixin#doomNoHealing}）。
     * <p>
     * Goety 的 {@code Apostle.aiStep} 在下界即使 {@code Regen()==false} 仍会按固定周期
     * 调用 {@code heal(1.0)}（另有巨石护盾回血与二阶段切换回血），只靠
     * {@code setRegen(false)} 无法阻止。这里在 HEAD 直接取消，确保演出期间生命不增长。
     */
    @Inject(method = "heal", at = @At("HEAD"), cancellable = true)
    private void revelation$banHealDuringPerformance(float amount, CallbackInfo ci) {
        if (com.goetyrevelation.death.DeathPerformance.isPerforming((Apostle) (Object) this)) {
            ci.cancel();
        }
    }

    @Inject(method = "tickDeath", at = @At("HEAD"), cancellable = true)
    private void revelation$tickDeath(CallbackInfo ci) {
        Apostle apostle = (Apostle) (Object) this;
        if (!com.goetyrevelation.death.DeathPerformance.shouldPerform(apostle)
                || com.goetyrevelation.death.DeathPerformance.isFinalKill(apostle)) {
            return;
        }
        if (!com.goetyrevelation.death.DeathPerformance.isPerforming(apostle)) {
            com.goetyrevelation.death.DeathPerformance.start(apostle, null);
        }
        ci.cancel();
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void revelation$tickAbility(CallbackInfo ci) {
        com.goetyrevelation.death.DeathPerformance.tick((Apostle) (Object) this);
        // 后续称号光环、仆从/投射物清理均为服务端逻辑；客户端执行会误删本地实体并造成状态漂移。
        if (this.level().isClientSide) {
            return;
        }
        if (this.allTitlesApostle_1_20_1$getHitCooldown() > 0) {
            this.allTitlesApostle_1_20_1$setHitCooldown(this.allTitlesApostle_1_20_1$getHitCooldown() - 1);
        }
        if (!this.allTitlesApostle_1_20_1$isApollyon()) {
            return;
        }
        int title = this.revelation$titleNumber(this.getHealth());
        boolean nether = this.isInNether();
        if (title != this.revelation$nameTitle || nether != this.revelation$nameNether) {
            this.revelation$nameTitle = title;
            this.revelation$nameNether = nether;
            this.setCustomName(this.revelation$getNameComponent());
        }
        this.setRegen(title == 0 || title == 12);
        if ((title == 0 || title == 12) && this.isInNether()) {
            this.setMonolithCoolDown(0);
        }
        if (title == 6 || title == 12) {
            this.addEffect(new MobEffectInstance(GoetyEffects.FIERY_AURA, 100, 1, false, false), this);
        }
        if (title == 9 || title == 12) {
            this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100, 1, false, false), this);
        }
        if (title == 10 || title == 12) {
            this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 0, false, false), this);
        }
        if ((title == 11 || title == 12) && this.isInNether()) {
            this.setTornadoCoolDown(0);
        }
        if (title == 1 && !this.isInNether()) {
            for (LivingEntity close : this.level().getEntitiesOfClass(LivingEntity.class,
                    new AABB(this.blockPosition()).inflate(3.0D), this.revelation$notOwnedFilter())) {
                if (close == this) {
                    continue;
                }
                // 先清零再结算，避免本次光环命中被目标已有无敌帧吞掉；
                // 结算后再清零会让其它伤害在同一 tick 内无帧连击。
                close.invulnerableTime = 0;
                close.hurt(this.damageSources().indirectMagic(this, this), 12.0F);
            }
        } else if (title == 12) {
            for (LivingEntity close : this.level().getEntitiesOfClass(LivingEntity.class,
                    new AABB(this.blockPosition()).inflate(3.0D), this.revelation$notOwnedFilter())) {
                if (close == this) {
                    continue;
                }
                if (!this.isInNether()) {
                    close.invulnerableTime = 0;
                }
                close.hurt(this.damageSources().indirectMagic(this, this), 12.0F);
            }
        }
        if (title == 1 || title == 13) {
            for (LivingEntity close : this.level().getEntitiesOfClass(LivingEntity.class,
                    new AABB(this.blockPosition()).inflate(5.0D), this.revelation$notOwnedFilter())) {
                if (close instanceof Player player && !player.isCreative() && !player.isSpectator()) {
                    close.addEffect(new MobEffectInstance(GoetyEffects.SAPPED, 40, 4));
                } else if (!(close instanceof Player)) {
                    close.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 40, 3));
                }
            }
        }
        if (title == 8 || title == 12) {
            for (LivingEntity close : this.level().getEntitiesOfClass(LivingEntity.class,
                    new AABB(this.blockPosition()).inflate(5.0D), this.revelation$notOwnedFilter())) {
                if (close instanceof Player player && !player.isCreative() && !player.isSpectator()) {
                    close.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1));
                } else if (!(close instanceof Player)) {
                    close.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1));
                }
            }
            for (LivingEntity close : this.level().getEntitiesOfClass(LivingEntity.class,
                    new AABB(this.blockPosition()).inflate(3.0D), this.revelation$notOwnedFilter())) {
                if (close instanceof Player player && !player.isCreative() && !player.isSpectator()) {
                    close.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 6));
                } else if (!(close instanceof Player)) {
                    close.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 6));
                }
            }
        }
        if (title == 13) {
            this.setRegen(false);
            LivingEntity target = this.getTarget();
            if (target != null) {
                target.addEffect(new MobEffectInstance(GoetyEffects.CURSED, 60, 0, false, false), this);
                target.addEffect(new MobEffectInstance(GoetyEffects.SAPPED, 80, 0, false, false), this);
            }
            if (!this.isInNether()) {
                for (LivingEntity close : this.level().getEntitiesOfClass(LivingEntity.class,
                        new AABB(this.blockPosition()).inflate(3.0D), this.revelation$notOwnedFilter())) {
                    if (close == this) {
                        continue;
                    }
                    close.invulnerableTime = 0;
                    close.hurt(this.damageSources().magic(), 1.0F);
                }
            }
            // 注意：原作在 13 阶段只清除“非生物实体/他人投射物”，不会清除自己的仆从。
            for (Projectile projectile : this.level().getEntitiesOfClass(Projectile.class,
                    new AABB(this.blockPosition()).inflate(3.0D),
                    entity -> entity.getOwner() != null && entity.getOwner() != this)) {
                projectile.discard();
            }
        }
        this.revelation$tickMonolithShield();
    }

    /**
     * 巨石护盾看门狗。
     * <p>
     * 原版机制：存活的 {@code ObsidianMonolith} 每 tick 把主人的 {@code obsidianInvul} 刷成 10，
     * 主人靠 {@code aiStep} 每 tick 递减 1，所以只要巨石存活，阿波利昂就一直免疫伤害。
     * 当巨石召唤失败（{@code marked as removed already}）或巨石被地形卡在远处、玩家无法处理时，
     * 这个护盾会永久存在，形成软锁。
     * <p>
     * 保底规则：
     * <ul>
     *   <li>32 格内没有任何己方存活巨石持续 5 秒 —— 判定护盾失效；</li>
     *   <li>护盾连续存在 30 秒 —— 无条件强制解除（防止巨石近在咫尺却永远打不到）。</li>
     * </ul>
     * 解除时同时清理 128 格内所有己方巨石，避免它们在下一 tick 重新刷新护盾。
     */
    @Unique
    private void revelation$tickMonolithShield() {
        Apostle self = (Apostle) (Object) this;
        if (self.level().isClientSide) {
            return;
        }
        if (self.obsidianInvul <= 0) {
            this.revelation$monolithShieldTicks = 0;
            this.revelation$monolithMissingTicks = 0;
            return;
        }
        ++this.revelation$monolithShieldTicks;
        boolean hasNearMonolith = !self.level().getEntitiesOfClass(AbstractObsidianMonolith.class,
                self.getBoundingBox().inflate(32.0D),
                monolith -> monolith.isAlive() && monolith.getTrueOwner() == self).isEmpty();
        if (hasNearMonolith) {
            this.revelation$monolithMissingTicks = 0;
        } else {
            ++this.revelation$monolithMissingTicks;
        }
        if (this.revelation$monolithMissingTicks > 100 || this.revelation$monolithShieldTicks > 600) {
            self.obsidianInvul = 0;
            for (AbstractObsidianMonolith monolith : self.level().getEntitiesOfClass(AbstractObsidianMonolith.class,
                    self.getBoundingBox().inflate(128.0D),
                    monolith -> monolith.isAlive() && monolith.getTrueOwner() == self)) {
                monolith.silentDie(monolith.damageSources().starve());
            }
            this.revelation$monolithShieldTicks = 0;
            this.revelation$monolithMissingTicks = 0;
        }
    }

    @Inject(method = "aiStep", at = @At("TAIL"))
    private void revelation$netherUpgrade(CallbackInfo ci) {
        if (this.level().isClientSide || !this.allTitlesApostle_1_20_1$isApollyon() || !this.isInNether()) {
            return;
        }
        int title;
        if (this.isSecondPhase()) {
            int interval = 20;
            if (this.allTitleApostle$getTitleNumber() == 6) {
                interval /= 2;
            } else if (this.allTitleApostle$getTitleNumber() == 12) {
                interval /= 3;
            }
            if (this.tickCount % interval == 0) {
                BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(
                        this.getRandomX(0.2D), this.getY(), this.getRandomZ(0.2D));
                while (pos.getY() < this.getY() + 64.0D
                        && !this.level().getBlockState(pos).isSolidRender(this.level(), pos)) {
                    pos.move(Direction.UP);
                }
                if (pos.getY() > this.getY() + 32.0D) {
                    NetherMeteor meteor = this.getNetherMeteor();
                    meteor.setDangerous(MobsConfig.ApocalypseMode.get());
                    meteor.setPos(pos.getX(), pos.getY(), pos.getZ());
                    this.level().addFreshEntity(meteor);
                }
                double offsetX = (this.random.nextDouble() * 2.0D - 1.0D) * 24.0D;
                double offsetZ = (this.random.nextDouble() * 2.0D - 1.0D) * 24.0D;
                FireBlastTrap trap = new FireBlastTrap(this.level(), this.getX() + offsetX, this.getY(), this.getZ() + offsetZ);
                trap.setOwner(this);
                trap.setAreaOfEffect(3.0F);
                this.level().addFreshEntity(trap);
            }
        }
        title = this.revelation$titleNumber(this.getHealth());
        if (title == 4 || title == 12) {
            for (Player player : this.level().getEntitiesOfClass(Player.class,
                    new AABB(this.blockPosition()).inflate(64.0D), p -> !p.isSpectator() && !p.isCreative())) {
                player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0));
            }
            for (Owned owned : this.level().getEntitiesOfClass(Owned.class,
                    new AABB(this.blockPosition()).inflate(64.0D), owned -> owned.getTrueOwner() == this)) {
                owned.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 100, 0));
            }
            this.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 100, 1, false, false), this);
        }
        if ((title == 7 || title == 12) && this.tickCount % 100 == 0) {
            this.revelation$removeBeneficialEffects(64.0D);
        }
        if ((title == 9 || title == 12) && this.random.nextInt(20) == 0) {
            com.Polarice3.Goety.common.entities.projectiles.Hellfire hellfire =
                    new com.Polarice3.Goety.common.entities.projectiles.Hellfire(
                            this.level(), net.minecraft.world.phys.Vec3.atCenterOf(this.blockPosition()), this);
            this.level().addFreshEntity(hellfire);
        }
        if (title == 5 || title == 12) {
            for (LivingEntity living : this.level().getEntitiesOfClass(LivingEntity.class,
                    new AABB(this.blockPosition()).inflate(3.0D), this.revelation$notOwnedFilter())) {
                living.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 1));
            }
        }
        if (title == 1 || title == 12) {
            // 与 revelationfix 原实现一致：不能给“主人是亚波利昂”的 Owned 上 WILD_RAGE，
            // 否则 Owned#getTrueOwner 会因 WILD_RAGE 返回 null，仆从会反叛并攻击主人。
            for (LivingEntity living : this.level().getEntitiesOfClass(LivingEntity.class,
                    new AABB(this.blockPosition()).inflate(128.0D), entity ->
                            !(entity instanceof Owned owned
                                    && owned.getMasterOwner() instanceof Apostle master
                                    && ((ApollyonAbilityHelper) master).allTitlesApostle_1_20_1$isApollyon()))) {
                living.addEffect(new MobEffectInstance(GoetyEffects.WILD_RAGE, 100, 0));
            }
        }
        if (title == 13) {
            this.revelation$removeBeneficialEffects(64.0D);
            LivingEntity target = this.getTarget();
            if (target != null) {
                // 不能直接 setHealth：会绕过 hurt/die/事件，把已死亡或濒死实体“改写”为 1 血且不触发死亡链。
                target.addEffect(new MobEffectInstance(GoetyEffects.CURSED, 100, 1));
                target.addEffect(new MobEffectInstance(GoetyEffects.BURN_HEX, 100, 1));
            }
        }
        this.revelation$shootArrowsIfNeeded();
    }

    @Unique
    private void revelation$shootArrowsIfNeeded() {
        LivingEntity target = this.getTarget();
        if (!this.allTitlesApostle_1_20_1$isShooting() || target == null || !this.isAlive() || this.isDeadOrDying()) {
            return;
        }
        net.minecraft.world.InteractionHand hand = net.minecraft.world.entity.projectile.ProjectileUtil
                .getWeaponHoldingHand(this, item -> item instanceof net.minecraft.world.item.BowItem);
        ItemStack stack = this.getProjectile(this.getItemInHand(hand));
        net.minecraft.world.entity.projectile.AbstractArrow arrow =
                this.getArrow(stack, AttributesConfig.ApostleBowDamage.get());
        double dx = target.getX() - this.getX();
        double dy = target.getY(0.5D) - this.getY(0.5D);
        double dz = target.getZ() - this.getZ();
        double offset = (-0.5D + this.random.nextDouble()) / 8.0D;
        arrow.shoot(dx + offset, dy, dz + offset, 3.2F, 1.0F);
        this.playSound(com.Polarice3.Goety.init.ModSounds.APOSTLE_SHOOT.get(), 1.0F,
                1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
        this.level().addFreshEntity(arrow);
    }

    /**
     * 对应原作 {@code ApollyonMixin#doomShootArrow}：doom 且身处下界时取消普通射击，
     * 改为一次射出 3 箭（速度 2.4/2.4/3.2，精度 5/5/1）。
     */
    @Inject(method = "performRangedAttack", at = @At("HEAD"), cancellable = true)
    private void revelation$doomShootArrows(LivingEntity target, float distanceFactor, CallbackInfo ci) {
        if (!this.allTitlesApostle_1_20_1$isApollyon() || !this.isInNether() || !this.getDoom()) {
            return;
        }
        ci.cancel();
        net.minecraft.world.InteractionHand hand = net.minecraft.world.entity.projectile.ProjectileUtil
                .getWeaponHoldingHand(this, item -> item instanceof net.minecraft.world.item.BowItem);
        ItemStack stack = this.getProjectile(this.getItemInHand(hand));
        for (int i = 0; i < 3; i++) {
            net.minecraft.world.entity.projectile.AbstractArrow arrow =
                    this.getArrow(stack, distanceFactor * AttributesConfig.ApostleBowDamage.get());
            double dx = target.getX() - this.getX();
            double dy = target.getY(0.5D) - this.getY(0.5D);
            double dz = target.getZ() - this.getZ();
            float speed = 2.4F;
            float accuracy = 5.0F;
            if (i == 2) {
                speed = 3.2F;
                accuracy = 1.0F;
            }
            arrow.shoot(dx, dy, dz, speed, accuracy);
            this.playSound(com.Polarice3.Goety.init.ModSounds.APOSTLE_SHOOT.get(), 1.0F,
                    1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
            this.level().addFreshEntity(arrow);
        }
    }

    @Inject(method = "registerGoals", at = @At("HEAD"))
    private void revelation$registerGoal(CallbackInfo ci) {
        this.goalSelector.addGoal(3, new ApollyonDeathArrowGoal((Apostle) (Object) this));
    }

    @Inject(method = "setCustomName", at = @At("RETURN"), cancellable = true)
    private void revelation$componentName(@Nullable Component name, CallbackInfo ci) {
        if (this.allTitlesApostle_1_20_1$isApollyon()
                && name != this.revelation$getNameComponent()) {
            ci.cancel();
        }
    }

    @Inject(method = "getExperienceReward", at = @At("HEAD"), cancellable = true)
    private void revelation$setReward(CallbackInfoReturnable<Integer> cir) {
        int reward = 1000;
        if (this.isInNether()) {
            reward = this.allTitlesApostle_1_20_1$isApollyon() ? 1200000 : 12000;
        } else if (this.allTitlesApostle_1_20_1$isApollyon()) {
            reward = 10000;
        }
        cir.setReturnValue(reward);
    }

    @Unique
    private java.util.function.Predicate<LivingEntity> revelation$notOwnedFilter() {
        return entity -> !(entity instanceof Owned owned && owned.getTrueOwner() == this);
    }

    @Unique
    private void revelation$removeBeneficialEffects(double range) {
        for (LivingEntity living : this.level().getEntitiesOfClass(LivingEntity.class,
                new AABB(this.blockPosition()).inflate(range), entity -> {
                    return entity != this && (!(entity instanceof Owned owned) || owned.getTrueOwner() != this);
                })) {
            List<MobEffectInstance> beneficial = new ArrayList<>();
            for (MobEffectInstance instance : living.getActiveEffects()) {
                // 与 revelationfix 原实现一致：保留夜视，避免把 4/12 阶段给己方加的夜视清掉。
                if (instance.getEffect().value().isBeneficial()
                        && !instance.getEffect().is(MobEffects.NIGHT_VISION)) {
                    beneficial.add(instance);
                }
            }
            for (MobEffectInstance instance : beneficial) {
                living.removeEffect(instance.getEffect());
            }
        }
    }

    @Unique
    private int revelation$titleNumber(float health) {
        int title = 7;
        float max = this.getMaxHealth();
        float per = max / 14.0F;
        boolean second = this.isSettingUpSecond() || this.isSecondPhase();
        if (second && health > max - 240.0F) {
            title = 6;
        }
        if (!second && health <= max - per && health > max - per * 2.0F) {
            title = 4;
        }
        if (!second && health <= max - per * 2.0F && health > max - per * 3.0F) {
            title = 2;
        }
        if (!second && health <= max - per * 3.0F && health > max - per * 4.0F) {
            title = 9;
        }
        if (!second && health <= max - per * 4.0F && health > max - per * 5.0F) {
            title = 3;
        }
        if (health <= max - per * 5.0F && health > max - per * 6.0F) {
            title = 6;
        }
        if (health <= max - per * 6.0F && health > max - per * 7.0F) {
            title = 10;
        }
        if (health <= max - per * 7.0F && health > max - per * 8.0F) {
            title = 5;
        }
        if (health <= max - per * 8.0F && health > max - per * 9.0F) {
            title = 1;
        }
        if (health <= max - per * 9.0F && health > max - per * 10.0F) {
            title = 8;
        }
        if (health <= max - per * 10.0F && health > max - per * 11.0F) {
            title = 11;
        }
        if (health <= max - per * 11.0F && health > max - per * 12.0F) {
            title = 0;
        }
        if (health <= max - per * 12.0F && health > max - per * 13.0F) {
            title = 12;
        }
        if (health <= max - per * 13.0F) {
            title = 13;
            this.setDoom(true);
        }
        return title;
    }

    @Unique
    private Component revelation$getNameComponent() {
        MutableComponent name = Component.translatable("name.goety_revelation.apollyon")
                .append(Component.translatable("title.goety." + this.revelation$titleNumber(this.getHealth())));
        if (this.isInNether()) {
            name = name.withStyle(ChatFormatting.BOLD).withStyle(style -> style.withColor(0xAA0000));
        }
        return name;
    }

    @Override
    public boolean allTitlesApostle_1_20_1$isApollyon() {
        return this.entityData.get(APOLLYON);
    }

    @Override
    public void allTitlesApostle_1_20_1$setApollyon(boolean value) {
        this.entityData.set(APOLLYON, value);
        if (!this.level().isClientSide) {
            AttributeInstance maxHealth = this.getAttribute(Attributes.MAX_HEALTH);
            if (maxHealth != null) {
                if (value) {
                    MobUtil.setBaseAttributes(maxHealth, ApollyonConfig.APOLLYON_HEALTH.get());
                    AttributeInstance armor = this.getAttribute(Attributes.ARMOR);
                    if (armor != null) {
                        MobUtil.setBaseAttributes(armor, AttributesConfig.ApostleArmor.get());
                    }
                    AttributeInstance toughness = this.getAttribute(Attributes.ARMOR_TOUGHNESS);
                    if (toughness != null) {
                        MobUtil.setBaseAttributes(toughness, AttributesConfig.ApostleToughness.get());
                    }
                    this.setHealth(this.getMaxHealth());
                    this.goalSelector.addGoal(4,
                            new com.goetyrevelation.goal.SummonServantGoal((SpellCastingCultist) (Object) this));
                } else {
                    this.setConfigurableAttributes();
                    this.setHealth(this.getMaxHealth());
                }
            }
        }
    }

    @Override
    public void allTitlesApostle_1_20_1$setHitCooldown(int value) {
        this.entityData.set(HIT_COOLDOWN, value);
    }

    @Override
    public int allTitlesApostle_1_20_1$getHitCooldown() {
        return this.entityData.get(HIT_COOLDOWN);
    }

    @Override
    public void allTitlesApostle_1_20_1$setShooting(boolean value) {
        this.entityData.set(SHOOTING, value);
    }

    @Override
    public boolean allTitlesApostle_1_20_1$isShooting() {
        return this.entityData.get(SHOOTING);
    }

    @Override
    public void allTitlesApostle_1_20_1$setSilent(boolean value) {
        this.entityData.set(SILENT, value);
    }

    @Override
    public boolean allTitlesApostle_1_20_1$isSilent() {
        return this.entityData.get(SILENT);
    }

    @Override
    public void setDoom(boolean value) {
        this.entityData.set(DOOM, value);
    }

    @Override
    public boolean getDoom() {
        return this.entityData.get(DOOM);
    }

    @Override
    public void setSettingUpDoom(boolean value) {
        this.entityData.set(SETTING_DOOM, value);
    }

    @Override
    public boolean isSettingUpDoom() {
        return this.entityData.get(SETTING_DOOM);
    }

    /**
     * 末日幻影状态：服务端按是否有存活目标同步 {@code illusionMode}；
     * 客户端在下界末日状态下按攻击动作刷新四组偏移。
     */
    @Inject(method = "tick", at = @At("HEAD"))
    private void revelation$tickIllusion(CallbackInfo ci) {
        if (this.level().isClientSide) {
            boolean doom = this.allTitlesApostle_1_20_1$isApollyon() && this.isSecondPhase() && this.isInNether()
                    && this.getHealth() / this.getMaxHealth() <= 0.071428575F;
            if (doom) {
                if (this.revelation$illusionTicks > 0) {
                    --this.revelation$illusionTicks;
                }
                boolean attackStarted = this.attackAnim > 0.0F && this.revelation$lastAttackAnim <= 0.0F;
                this.revelation$lastAttackAnim = this.attackAnim;
                if ((attackStarted || (this.illusionMode() && !this.revelation$illusionSeeded))
                        && this.illusionMode()) {
                    this.revelation$illusionSeeded = true;
                    this.revelation$illusionTicks = 3;
                    for (int i = 0; i < 4; i++) {
                        this.revelation$illusionOffsets[0][i] = this.revelation$illusionOffsets[1][i];
                        this.revelation$illusionOffsets[1][i] = new net.minecraft.world.phys.Vec3(
                                (-6.0F + this.getRandom().nextInt(13)) * 0.5D,
                                Math.max(0, this.getRandom().nextInt(6) - 4),
                                (-6.0F + this.getRandom().nextInt(13)) * 0.5D);
                    }
                }
            } else {
                this.revelation$illusionSeeded = false;
                this.revelation$lastAttackAnim = 0.0F;
                this.revelation$illusionTicks = 3;
                for (int i = 0; i < 4; i++) {
                    this.revelation$illusionOffsets[0][i] = this.revelation$illusionOffsets[1][i];
                    this.revelation$illusionOffsets[1][i] = net.minecraft.world.phys.Vec3.ZERO;
                }
            }
        } else {
            net.minecraft.world.entity.LivingEntity target = this.getTarget();
            boolean active = target != null && target.isAlive();
            if (active != this.illusionMode()) {
                this.setIllusionMode(active);
            }
        }
    }

    @Override
    public boolean illusionMode() {
        return this.entityData.get(ILLUSION_MODE);
    }

    @Override
    public void setIllusionMode(boolean value) {
        this.entityData.set(ILLUSION_MODE, value);
    }

    @Override
    public net.minecraft.world.phys.Vec3[] getIllusionOffsets(float partialTicks) {
        if (this.revelation$illusionTicks <= 0) {
            return this.revelation$illusionOffsets[1];
        }
        double d0 = ((float) this.revelation$illusionTicks - partialTicks) / 3.0D;
        d0 = Math.pow(d0, 0.25D);
        net.minecraft.world.phys.Vec3[] result = new net.minecraft.world.phys.Vec3[4];
        for (int i = 0; i < 4; i++) {
            result[i] = this.revelation$illusionOffsets[1][i].scale(1.0D - d0)
                    .add(this.revelation$illusionOffsets[0][i].scale(d0));
        }
        return result;
    }

    @Override
    public int allTitleApostle$getTitleNumber() {
        return this.revelation$titleNumber(this.getHealth());
    }

    @Override
    public void setApollyonTime(int value) {
        this.entityData.set(TIME, value);
    }

    @Override
    public int getApollyonTime() {
        return this.entityData.get(TIME);
    }

    @Override
    public int revelation$getDeathTimeLeft() {
        return this.entityData.get(DEATH_LEFT);
    }

    @Override
    public void revelation$setDeathTimeLeft(int value) {
        this.entityData.set(DEATH_LEFT, value);
    }

    @Override
    public int revelation$getDeathGrowingTime() {
        return this.entityData.get(DEATH_GROWING);
    }

    @Override
    public void revelation$setDeathGrowingTime(int value) {
        this.entityData.set(DEATH_GROWING, value);
    }

    @Override
    public int revelation$getFinalDeathTime() {
        return this.entityData.get(DEATH_FINAL);
    }

    @Override
    public void revelation$setFinalDeathTime(int value) {
        this.entityData.set(DEATH_FINAL, value);
    }

    @Override
    public boolean revelation$getDeathFlag(int mask) {
        return (this.entityData.get(DEATH_FLAGS) & mask) != 0;
    }

    @Override
    public void revelation$setDeathFlag(int mask, boolean value) {
        int flags = this.entityData.get(DEATH_FLAGS);
        this.entityData.set(DEATH_FLAGS, (byte) (value ? (flags | mask) : (flags & ~mask)));
    }

    /**
     * 对应原作 {@code ApollyonMixin#remove}：下界亚波伦被 KILLED 移除时，
     * 把夺取的饰品水晶内容倒进原地生成的箱子。
     */
    @Inject(method = "remove", at = @At("HEAD"))
    private void revelation$returnBannedCurios(Entity.RemovalReason reason, CallbackInfo ci) {
        if (reason == Entity.RemovalReason.KILLED) {
            com.goetyrevelation.event.ApollyonEvents.dropBannedCuriosOnDeath((Apostle) (Object) this);
        }
    }
}
