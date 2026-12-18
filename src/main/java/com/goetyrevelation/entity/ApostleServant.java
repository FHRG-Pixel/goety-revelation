package com.goetyrevelation.entity;

import com.Polarice3.Goety.api.entities.IOwned;
import com.goetyrevelation.GoetyRevelation;
import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.Polarice3.Goety.common.entities.hostile.cultists.SpellCastingCultist;
import com.Polarice3.Goety.common.entities.neutral.Owned;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;

/**
 * 使徒仆从（原作 {@code ApostleServant}）。
 * <p>
 * 继承 Goety 的 {@link Apostle} 以获得完整的使徒施法 AI 与渲染，
 * 再通过 {@link IOwned} 提供主人、敌对与跟随逻辑：
 * <ul>
 *   <li>主人受击时反击、跟随主人（距离超过 16 格时飞近）</li>
 *   <li>不会攻击主人与盟友</li>
 *   <li>隐藏 Boss 血条（原作同样覆写了血条行为）</li>
 * </ul>
 * 原作的命令系统（蹲下指定位置）、升级标志与寿命倒计时未移植。
 */
public class ApostleServant extends Apostle implements IOwned {

    private static final EntityDataAccessor<Optional<UUID>> OWNER_ID =
            SynchedEntityData.defineId(ApostleServant.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Boolean> HOSTILE =
            SynchedEntityData.defineId(ApostleServant.class, EntityDataSerializers.BOOLEAN);
    /** 召唤等级（0~3），同步给客户端用于外观与属性展示。 */
    private static final EntityDataAccessor<Integer> UPGRADE_LEVEL =
            SynchedEntityData.defineId(ApostleServant.class, EntityDataSerializers.INT);

    private static final int MAX_UPGRADE_LEVEL = 3;
    /** 驻守指令有效时长（60 秒）。 */
    private static final int COMMAND_TICKS = 20 * 60;
    /** 刷怪蛋召唤时的默认寿命（30 分钟）。 */
    private static final int DEFAULT_LIFESPAN = 20 * 60 * 30;

    private static final ResourceLocation UPGRADE_HEALTH_ID =
            ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "apostle_servant_upgrade_health");
    private static final ResourceLocation UPGRADE_DAMAGE_ID =
            ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "apostle_servant_upgrade_damage");

    /** 寿命倒计时，>0 时递减到 0 即消散。 */
    private int limitedLifeTicks;
    /** 驻守指令剩余 tick。 */
    private int commandTicks;
    @Nullable
    private BlockPos commandPos;

    @SuppressWarnings("unchecked")
    public ApostleServant(EntityType<? extends ApostleServant> type, Level level) {
        super((EntityType<? extends SpellCastingCultist>) (EntityType<?>) type, level);
        // 仆从不需要 Boss 血条
        this.bossInfo.setVisible(false);
        this.setHostile(false);
    }

    public static AttributeSupplier.Builder setCustomAttributes() {
        return Apostle.setCustomAttributes();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(OWNER_ID, Optional.empty());
        builder.define(HOSTILE, false);
        builder.define(UPGRADE_LEVEL, 0);
    }

    // ---------------------------------------------------------------- 召唤 / 寿命 / 等级

    /** 刷怪蛋生成时自动认主，并按等级初始化。 */
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        MobSpawnType spawnType, @Nullable SpawnGroupData data) {
        SpawnGroupData result = super.finalizeSpawn(level, difficulty, spawnType, data);
        if (spawnType == MobSpawnType.SPAWN_EGG && this.getOwnerId() == null) {
            Player nearest = level.getLevel().getNearestPlayer(this, 16.0D);
            if (nearest != null) {
                this.setOwnerId(nearest.getUUID());
                this.setLimitedLife(DEFAULT_LIFESPAN);
            }
        }
        this.applyUpgradeAttributes(this.getUpgradeLevel());
        return result;
    }

    public int getUpgradeLevel() {
        return this.entityData.get(UPGRADE_LEVEL);
    }

    /** 提升召唤等级（最高 3 级），每级生命与攻击 +10%。 */
    public void setUpgradeLevel(int level) {
        int clamped = Math.max(0, Math.min(MAX_UPGRADE_LEVEL, level));
        this.entityData.set(UPGRADE_LEVEL, clamped);
        this.applyUpgradeAttributes(clamped);
    }

    private void applyUpgradeAttributes(int level) {
        AttributeInstance health = this.getAttribute(Attributes.MAX_HEALTH);
        if (health != null) {
            if (level > 0) {
                health.addOrUpdateTransientModifier(new AttributeModifier(
                        UPGRADE_HEALTH_ID, level * 0.1D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            } else if (health.hasModifier(UPGRADE_HEALTH_ID)) {
                health.removeModifier(UPGRADE_HEALTH_ID);
            }
        }
        AttributeInstance damage = this.getAttribute(Attributes.ATTACK_DAMAGE);
        if (damage != null) {
            if (level > 0) {
                damage.addOrUpdateTransientModifier(new AttributeModifier(
                        UPGRADE_DAMAGE_ID, level * 0.1D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            } else if (damage.hasModifier(UPGRADE_DAMAGE_ID)) {
                damage.removeModifier(UPGRADE_DAMAGE_ID);
            }
        }
    }

    /** 设置寿命（tick），<=0 表示永久。 */
    public void setLimitedLife(int ticks) {
        this.limitedLifeTicks = Math.max(0, ticks);
    }

    // ---------------------------------------------------------------- 交互：认主 / 驻守 / 解雇

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.level().isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        LivingEntity owner = this.getTrueOwner();
        // 用持久化的 ownerId 判断“真正无主”；主人离线/跨维度时 getTrueOwner() 会暂时为 null，
        // 不能把这种情况当成无主，否则任何玩家都能抢走所有权。
        if (this.getOwnerId() == null) {
            // 无主：右键认主
            if (!player.isShiftKeyDown()) {
                this.setOwnerId(player.getUUID());
                this.setLimitedLife(DEFAULT_LIFESPAN);
                this.setHostile(false);
                this.level().playSound(null, this.blockPosition(),
                        net.minecraft.sounds.SoundEvents.EVOKER_CAST_SPELL,
                        net.minecraft.sounds.SoundSource.PLAYERS, 1.0F, 0.8F);
                return InteractionResult.SUCCESS;
            }
            return super.mobInteract(player, hand);
        }
        if (owner != player) {
            return super.mobInteract(player, hand);
        }
        if (player.isShiftKeyDown()) {
            // 蹲下右键：解雇，释放为无主并消散
            this.ejectOwner();
            return InteractionResult.SUCCESS;
        }
        // 右键：命令驻守当前位置
        this.commandPos = player.blockPosition();
        this.commandTicks = COMMAND_TICKS;
        boolean upgraded = this.getUpgradeLevel() < MAX_UPGRADE_LEVEL && player.isCreative();
        if (upgraded) {
            this.setUpgradeLevel(this.getUpgradeLevel() + 1);
        }
        this.level().playSound(null, this.blockPosition(),
                net.minecraft.sounds.SoundEvents.ENDERMAN_TELEPORT,
                net.minecraft.sounds.SoundSource.PLAYERS, 0.6F, 1.2F);
        return InteractionResult.SUCCESS;
    }

    /** 解除主人绑定并消散（与原作解雇行为一致）。 */
    private void ejectOwner() {
        this.setOwnerId(null);
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.PORTAL,
                    this.getX(), this.getY() + 1.0D, this.getZ(),
                    40, 0.6D, 0.8D, 0.6D, 0.05D);
        }
        this.discard();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            return;
        }
        if (this.limitedLifeTicks > 0) {
            this.limitedLifeTicks--;
            if (this.limitedLifeTicks <= 0) {
                this.discard();
                return;
            }
        }
        if (this.commandTicks > 0) {
            this.commandTicks--;
            if (this.commandTicks <= 0) {
                this.commandPos = null;
            }
        }
    }

    @Nullable
    public BlockPos getCommandPos() {
        return this.commandPos;
    }

    public boolean isCommanded() {
        return this.commandTicks > 0 && this.commandPos != null;
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        // 替换使徒的敌对目标选择：只对主人与盟友之外的目标出手
        this.targetSelector.removeAllGoals(goal -> true);
        this.targetSelector.addGoal(1, new Owned.OwnerHurtByTargetGoal<>(this));
        this.targetSelector.addGoal(2, new Owned.OwnerHurtTargetGoal<>(this));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Monster.class, true));
        this.goalSelector.addGoal(6, new FollowOwnerGoal(this));
        this.goalSelector.addGoal(7, new HoldPositionGoal(this));
    }

    /** 排除主人与盟友。 */
    private boolean isValidTarget(LivingEntity candidate) {
        return candidate.isAlive()
                && candidate != this.getTrueOwner()
                && !this.isAlliedTo(candidate);
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target != null && (target == this.getTrueOwner() || this.isAlliedTo(target))) {
            return;
        }
        super.setTarget(target);
    }

    // ---------------------------------------------------------------- IOwned

    @Nullable
    @Override
    public LivingEntity getTrueOwner() {
        UUID id = this.getOwnerId();
        if (id == null) {
            return null;
        }
        if (this.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            Entity entity = serverLevel.getEntity(id);
            if (entity instanceof LivingEntity living) {
                return living;
            }
        }
        return this.level().getPlayerByUUID(id);
    }

    @Nullable
    @Override
    public UUID getOwnerId() {
        return this.entityData.get(OWNER_ID).orElse(null);
    }

    @Override
    public void setOwnerId(@Nullable UUID id) {
        this.entityData.set(OWNER_ID, Optional.ofNullable(id));
    }

    @Override
    public void setHostile(boolean hostile) {
        this.entityData.set(HOSTILE, hostile);
    }

    @Override
    public boolean isHostile() {
        return this.entityData.get(HOSTILE);
    }

    // ---------------------------------------------------------------- 存档

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        UUID id = this.getOwnerId();
        if (id != null) {
            tag.putUUID("Owner", id);
        }
        tag.putBoolean("ServantHostile", this.isHostile());
        tag.putInt("ServantUpgrade", this.getUpgradeLevel());
        tag.putInt("ServantLife", this.limitedLifeTicks);
        tag.putInt("ServantCommandTicks", this.commandTicks);
        if (this.commandPos != null) {
            tag.putLong("ServantCommandPos", this.commandPos.asLong());
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("Owner")) {
            this.setOwnerId(tag.getUUID("Owner"));
        }
        this.setHostile(tag.getBoolean("ServantHostile"));
        this.limitedLifeTicks = tag.getInt("ServantLife");
        this.commandTicks = tag.getInt("ServantCommandTicks");
        this.commandPos = tag.contains("ServantCommandPos")
                ? BlockPos.of(tag.getLong("ServantCommandPos"))
                : null;
        this.setUpgradeLevel(tag.getInt("ServantUpgrade"));
    }

    /** 距离主人超过 16 格时飞向主人。 */
    private static final class FollowOwnerGoal extends Goal {

        private final ApostleServant servant;

        private FollowOwnerGoal(ApostleServant servant) {
            this.servant = servant;
        }

        @Override
        public boolean canUse() {
            if (this.servant.isCommanded()) {
                return false;
            }
            LivingEntity owner = this.servant.getTrueOwner();
            return owner != null && owner.isAlive() && !owner.isSpectator()
                    && this.servant.distanceToSqr(owner) > 256.0D;
        }

        @Override
        public boolean canContinueToUse() {
            return this.canUse();
        }

        @Override
        public void tick() {
            LivingEntity owner = this.servant.getTrueOwner();
            if (owner == null) {
                return;
            }
            Mob mob = this.servant;
            mob.getMoveControl().setWantedPosition(owner.getX(), owner.getY() + 2.0D, owner.getZ(), 1.0D);
        }
    }

    /** 驻守指令：飞向命令位置并在附近停留。 */
    private static final class HoldPositionGoal extends Goal {

        private final ApostleServant servant;

        private HoldPositionGoal(ApostleServant servant) {
            this.servant = servant;
        }

        @Override
        public boolean canUse() {
            return this.servant.isCommanded();
        }

        @Override
        public boolean canContinueToUse() {
            return this.servant.isCommanded();
        }

        @Override
        public void tick() {
            BlockPos pos = this.servant.getCommandPos();
            if (pos == null) {
                return;
            }
            Mob mob = this.servant;
            if (mob.distanceToSqr(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D) > 4.0D) {
                mob.getMoveControl().setWantedPosition(
                        pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D, 1.0D);
            }
        }
    }
}
