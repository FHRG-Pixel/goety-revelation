package com.goetyrevelation.death;

import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.goetyrevelation.config.ApollyonConfig;
import com.goetyrevelation.entity.ReactorCaster;
import com.goetyrevelation.util.ATAHelper;
import com.goetyrevelation.util.ApollyonAbilityHelper;
import com.goetyrevelation.util.ApostleDeathStateAccess;
import com.goetyrevelation.util.RevelationDamageSources;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 下界阿波利昂结局演出（原作 {@code DeathPerformance}）。
 * <p>
 * 阿波利昂在下界死亡时不会立刻倒下，而是展开持续 560 tick 的终末演出：
 * 前段膨胀并持续压制周围敌人，后段收束；演出期间周围有敌人时倒计时暂停。
 * 若演出结束时周围仍有玩家，阿波利昂会以 7% 生命复活（并清空演出状态），否则真正死亡。
 */
public final class DeathPerformance {

    public static final int MAX_TIME = 560;
    public static final int CHANGE_TIME = 60;

    public static final int FLAG_REVIVED = 1;
    public static final int FLAG_BARRIER_KILLED = 2;
    public static final int FLAG_DROPPED = 4;
    public static final int FLAG_FINAL_KILL = 8;

    private static final String NBT_FINAL_KILL = "DeathPerformanceFinalKill";
    /** 最终死亡的战利品已经结算过；读档后不得再次掉落（H2）。 */
    private static final String NBT_FINAL_LOOTED = "DeathPerformanceFinalLooted";
    private static final String NBT_X = "DeathPerformanceX";
    private static final String NBT_Y = "DeathPerformanceY";
    private static final String NBT_Z = "DeathPerformanceZ";
    /** 触发演出时的击杀者与伤害类型；用于最终死亡时还原击杀归属与经验/战利品判定。 */
    private static final String NBT_KILLER = "DeathPerformanceKiller";
    private static final String NBT_DAMAGE_TYPE = "DeathPerformanceDamageType";

    /** 禁疗剩余 tick（原作 {@code EntityExpandedContext.banHealingTime}）。 */
    public static final String NBT_BAN_HEALING = "goetyrevelation_ban_healing";
    /** 原作：结界每 tick 把目标的禁疗计时重置为 20。 */
    public static final int BARRIER_BAN_HEALING_TICKS = 20;
    /** 结界伤害半径（原作 17 格）。 */
    private static final double BARRIER_RADIUS = 17.0D;

    private DeathPerformance() {
    }

    public static boolean shouldPerform(Apostle apostle) {
        ApollyonAbilityHelper helper = (ApollyonAbilityHelper) apostle;
        return helper.allTitlesApostle_1_20_1$isApollyon() && apostle.isInNether();
    }

    public static boolean isPerforming(Apostle apostle) {
        return ((ApollyonAbilityHelper) apostle).revelation$getDeathTimeLeft() > 0;
    }

    /**
     * 是否为最终死亡。
     * <p>
     * {@code NBT_FINAL_KILL} 只存在于服务端存档数据，客户端读不到；{@code DEATH_FLAGS} 是同步数据，
     * 客户端必须同时认 {@code FLAG_FINAL_KILL} 位，否则 {@code ApostleApollyonMixin#tickDeath}
     * 会在客户端一直取消 Goety 的死亡动画。服务端两个写入点（{@link #forceFinalKill}、{@link #finish}）
     * 都会同时置该同步位，因此服务端判定结果不变。
     */
    public static boolean isFinalKill(Apostle apostle) {
        return apostle.getPersistentData().getBoolean(NBT_FINAL_KILL)
                || ((ApollyonAbilityHelper) apostle).revelation$getDeathFlag(FLAG_FINAL_KILL);
    }

    /**
     * 强制最终死亡（{@code generic_kill}，例如 {@code /kill} 或创造模式潜行左键）：
     * 跳过 560 tick 演出并允许正常结算掉落，与 {@code ApollyonEvents} 对该伤害类型的放行保持一致。
     */
    public static void forceFinalKill(Apostle apostle) {
        ApollyonAbilityHelper helper = (ApollyonAbilityHelper) apostle;
        helper.revelation$setDeathTimeLeft(-1);
        helper.revelation$setDeathGrowingTime(0);
        helper.revelation$setFinalDeathTime(-1);
        helper.revelation$setDeathFlag(FLAG_FINAL_KILL, true);
        CompoundTag data = apostle.getPersistentData();
        data.putBoolean(NBT_FINAL_KILL, true);
        data.remove(NBT_FINAL_LOOTED);
        data.remove(NBT_X);
        data.remove(NBT_Y);
        data.remove(NBT_Z);
        apostle.setInvulnerable(false);
        if (apostle instanceof Mob mob) {
            mob.setNoAi(false);
        }
        apostle.setHealth(0.0F);
    }

    /**
     * 开始结局演出。由 {@code ApostleApollyonMixin#die} 在首次致死伤害时调用。
     */
    public static void start(Apostle apostle, @Nullable DamageSource source) {
        ApollyonAbilityHelper helper = (ApollyonAbilityHelper) apostle;
        Level level = apostle.level();
        helper.revelation$setDeathTimeLeft(MAX_TIME);
        helper.revelation$setDeathGrowingTime(0);
        helper.revelation$setFinalDeathTime(-1);
        helper.revelation$setDeathFlag(FLAG_REVIVED, false);
        helper.revelation$setDeathFlag(FLAG_BARRIER_KILLED, false);
        helper.revelation$setDeathFlag(FLAG_FINAL_KILL, false);
        apostle.getPersistentData().remove(NBT_FINAL_KILL);
        apostle.getPersistentData().remove(NBT_FINAL_LOOTED);
        recordSource(apostle, source);
        apostle.setHealth(1.0F);
        apostle.setRegen(false);
        apostle.deathTime = 0;
        apostle.setInvulnerable(true);
        if (apostle instanceof Mob mob) {
            mob.setNoAi(true);
        }
        apostle.getNavigation().stop();
        apostle.setDeltaMovement(Vec3.ZERO);
        apostle.getPersistentData().putDouble(NBT_X, apostle.getX());
        apostle.getPersistentData().putDouble(NBT_Y, apostle.getY());
        apostle.getPersistentData().putDouble(NBT_Z, apostle.getZ());
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                    apostle.getX(), apostle.getY() + 2.0D, apostle.getZ(),
                    120, 3.0D, 3.0D, 3.0D, 0.02D);
            serverLevel.playSound(null, apostle.blockPosition(),
                    SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 3.0F, 0.6F);
        }
    }

    /**
     * 记录击杀者与伤害类型，供最终死亡时重建 {@link DamageSource}。
     * 演出期间可能重载，故写入持久化数据。
     */
    public static void recordSource(Apostle apostle, @Nullable DamageSource source) {
        CompoundTag data = apostle.getPersistentData();
        if (source != null) {
            source.typeHolder().unwrapKey().ifPresent(key ->
                    data.putString(NBT_DAMAGE_TYPE, key.location().toString()));
            if (source.getEntity() instanceof LivingEntity killer) {
                data.putUUID(NBT_KILLER, killer.getUUID());
            }
        } else {
            LivingEntity killer = apostle.getLastHurtByMob();
            if (killer != null) {
                data.putUUID(NBT_KILLER, killer.getUUID());
            }
        }
    }

    /**
     * 演出期间的服务器逻辑。仅在服务端调用。
     */
    public static void tick(Apostle apostle) {
        if (apostle.level().isClientSide) {
            return;
        }
        ApollyonAbilityHelper helper = (ApollyonAbilityHelper) apostle;
        if (!shouldPerform(apostle)) {
            // 演出期间被传送/带离下界：必须收尾，否则 deathTimeLeft>0、NoAI 与无敌会被持久化并永久卡死。
            if (helper.revelation$getDeathTimeLeft() > 0) {
                finish(apostle);
            }
            return;
        }
        int left = helper.revelation$getDeathTimeLeft();
        if (left <= 0) {
            return;
        }
        // 演出状态每 tick 重建，避免重载后 setInvulnerable/setNoAi 丢失（不依赖存档里的临时标志）。
        apostle.setInvulnerable(true);
        if (apostle instanceof Mob mob) {
            mob.setNoAi(true);
        }
        // 演出期间生命必须固定为 1.0：Goety 的下界保底回血会绕过 setRegen，
        // 这里每 tick 再夹一次，覆盖读档值与其它直接 setHealth 的写入。
        if (apostle.getHealth() != 1.0F) {
            apostle.setHealth(1.0F);
        }
        var data = apostle.getPersistentData();
        if (data.contains(NBT_X)) {
            apostle.setPos(data.getDouble(NBT_X), data.getDouble(NBT_Y), data.getDouble(NBT_Z));
            apostle.setDeltaMovement(Vec3.ZERO);
        }
        int growing = helper.revelation$getDeathGrowingTime();
        int finalTime = helper.revelation$getFinalDeathTime();
        if (left >= MAX_TIME - CHANGE_TIME) {
            helper.revelation$setDeathGrowingTime(growing + 1);
        } else if (left <= CHANGE_TIME && finalTime == -1) {
            helper.revelation$setFinalDeathTime(growing);
            if (growing > 0) {
                helper.revelation$setDeathGrowingTime(0);
            }
        }
        if (helper.revelation$getFinalDeathTime() != -1 && helper.revelation$getDeathGrowingTime() > 0) {
            helper.revelation$setDeathGrowingTime(helper.revelation$getDeathGrowingTime() - 1);
        }

        boolean barrierPhase = MAX_TIME - left > CHANGE_TIME && left > CHANGE_TIME / 2;
        boolean noNearbyEnemies = true;
        if (barrierPhase) {
            AABB area = new AABB(apostle.blockPosition()).inflate(BARRIER_RADIUS);
            List<Entity> targets = apostle.level().getEntities(apostle, area,
                    entity -> !(entity instanceof Player player)
                            || (!player.isCreative() && !player.isSpectator()));
            for (Entity entity : targets) {
                // 原作：FakeSpellerEntity（技术实体）不计入敌人、也不受结界伤害。
                if (!(entity instanceof LivingEntity living) || living instanceof ReactorCaster
                        || !living.isAlive()) {
                    continue;
                }
                noNearbyEnemies = false;
                // 原作：每 tick 把禁疗计时重置为 20。
                living.getPersistentData().putInt(NBT_BAN_HEALING, BARRIER_BAN_HEALING_TICKS);
                applyBarrierDamage(apostle, living);
                // 原作默认配置 barrierKillingMobsHealingMode=true：被结界杀死即标记，用于复活判定。
                if (ApollyonConfig.BARRIER_KILLING_MOBS_HEALING_MODE.get() && living.isDeadOrDying()) {
                    helper.revelation$setDeathFlag(FLAG_BARRIER_KILLED, true);
                }
            }
        }

        if (noNearbyEnemies) {
            int next = left - 1;
            helper.revelation$setDeathTimeLeft(next);
            if (next <= 0) {
                finish(apostle);
            }
        }
    }

    /**
     * 原作结界伤害：34 种伤害源各结算一次，单次 {@code maxHealth / 17 / 20 / 20 + 0.01}，全部穿透护甲。
     * <p>
     * 1.21.1 移植：不再逐条派发 34 次完整伤害事件（会造成 34 倍事件开销、并绕过 {@code die()} 记账），
     * 而是把等效总伤害合并为一次 {@code hurt}，使用 {@code goety_revelation:fe_power}
     * 专用伤害类型——它已在数据标签中穿透护甲、抗性、盾牌、无敌帧与效果，语义与原先的
     * {@code setBypassArmor} + 裸 {@code actuallyHurt} 等价，但会正常触发图腾保护与 {@code die()}。
     * <p>
     * Odamane 在原作中会跳过裸伤害分支，因此只承受一半伤害，这里同样减半。
     */
    private static void applyBarrierDamage(Apostle apostle, LivingEntity living) {
        float perSource = living.getMaxHealth() / 17.0F / 20.0F / 20.0F + 0.01F;
        boolean odamane = ATAHelper.hasOdamane(living);
        float total = perSource * (odamane ? 17.0F : 34.0F);
        // fe_power 已带 bypasses_cooldown，无需手工清零无敌帧；清零反而会剥掉目标本应保留的受击帧。
        living.hurt(RevelationDamageSources.fePower(living.level(), apostle, apostle), total);
        // 原作：tickCount > 0（实际恒真）且非 Odamane，钉回上一 tick 的位置并清零速度。
        if (living.tickCount > 0 && !odamane) {
            living.setPos(living.xo, living.yo, living.zo);
            living.setOldPosAndRot();
            living.setDeltaMovement(Vec3.ZERO);
        }
    }

    private static void finish(Apostle apostle) {
        ApollyonAbilityHelper helper = (ApollyonAbilityHelper) apostle;
        boolean hasPlayers = !apostle.level().getEntitiesOfClass(Player.class,
                new AABB(apostle.blockPosition()).inflate(512.0D),
                player -> !player.isSpectator()).isEmpty();
        // 原作：512 格内有玩家「且」结界杀死过生物，才复活。
        boolean revive = hasPlayers && helper.revelation$getDeathFlag(FLAG_BARRIER_KILLED);

        helper.revelation$setDeathTimeLeft(-1);
        helper.revelation$setDeathGrowingTime(0);
        helper.revelation$setFinalDeathTime(-1);
        apostle.setInvulnerable(false);
        if (apostle instanceof Mob mob) {
            mob.setNoAi(false);
        }
        apostle.getPersistentData().remove(NBT_X);
        apostle.getPersistentData().remove(NBT_Y);
        apostle.getPersistentData().remove(NBT_Z);

        if (revive) {
            helper.revelation$setDeathFlag(FLAG_BARRIER_KILLED, false);
            helper.revelation$setDeathFlag(FLAG_REVIVED, true);
            // die() 从未真正执行，但防御性复位，避免任何分支提前写入 dead 后无法再次死亡。
            ((ApostleDeathStateAccess) apostle).revelation$setDead(false);
            apostle.deathTime = 0;
            apostle.setNoGravity(false);
            apostle.setHealth(Math.max(1.0F, apostle.getMaxHealth() * 0.07F));
            if (apostle.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.TOTEM_OF_UNDYING,
                        apostle.getX(), apostle.getY() + 1.0D, apostle.getZ(),
                        200, 1.5D, 2.0D, 1.5D, 0.2D);
            }
            apostle.level().playSound(null, apostle.blockPosition(),
                    SoundEvents.TOTEM_USE, SoundSource.HOSTILE, 5.0F, 0.8F);
        } else {
            // 最终死亡：只有此刻才允许掉落。die() 由 mixin 放行（FLAG_FINAL_KILL 已置位），
            // deathTime=1 用于绕过 Goety Apostle 的延迟死亡分支，确保真正执行 super.die()。
            DamageSource source = resolveFinalSource(apostle);
            helper.revelation$setDeathFlag(FLAG_FINAL_KILL, true);
            apostle.getPersistentData().putBoolean(NBT_FINAL_KILL, true);
            apostle.getPersistentData().remove(NBT_KILLER);
            apostle.getPersistentData().remove(NBT_DAMAGE_TYPE);
            applyKillerCredit(apostle, source);
            apostle.setHealth(0.0F);
            apostle.deathTime = 1;
            apostle.die(source);
            // 战利品已在此刻结算；读档后的死亡动画不得再次调用 dropAllDeathLoot。
            apostle.getPersistentData().putBoolean(NBT_FINAL_LOOTED, true);
        }
    }

    /** 该亚波利昂的最终战利品是否已经结算过（用于读档后阻止重复掉落）。 */
    public static boolean isFinalLooted(Apostle apostle) {
        return apostle.getPersistentData().getBoolean(NBT_FINAL_LOOTED);
    }

    /** 重载后从持久化数据重建最终死亡的伤害来源。 */
    private static DamageSource resolveFinalSource(Apostle apostle) {
        CompoundTag data = apostle.getPersistentData();
        Entity killer = null;
        if (data.hasUUID(NBT_KILLER) && apostle.level() instanceof ServerLevel serverLevel) {
            killer = serverLevel.getEntity(data.getUUID(NBT_KILLER));
        }
        String typeId = data.getString(NBT_DAMAGE_TYPE);
        if (!typeId.isEmpty()) {
            try {
                ResourceKey<DamageType> key = ResourceKey.create(Registries.DAMAGE_TYPE,
                        ResourceLocation.parse(typeId));
                var holder = apostle.level().registryAccess()
                        .registryOrThrow(Registries.DAMAGE_TYPE).getHolder(key);
                if (holder.isPresent()) {
                    return new DamageSource(holder.get(), killer, killer);
                }
            } catch (RuntimeException ignored) {
                // 非法/已移除的伤害类型：回退到普通攻击来源
            }
        }
        if (killer instanceof Player player) {
            return apostle.damageSources().playerAttack(player);
        }
        if (killer instanceof LivingEntity living) {
            return apostle.damageSources().mobAttack(living);
        }
        return apostle.damageSources().generic();
    }

    /** 让掉落/经验按「最近被玩家击杀」处理，否则 560 tick 演出后 lastHurtByPlayer 已过期。 */
    private static void applyKillerCredit(Apostle apostle, DamageSource source) {
        if (source.getEntity() instanceof Player player) {
            apostle.setLastHurtByPlayer(player);
            apostle.setLastHurtByMob(player);
        } else if (source.getEntity() instanceof LivingEntity living) {
            apostle.setLastHurtByMob(living);
        }
    }
}
