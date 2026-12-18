package com.goetyrevelation.entity;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * 末影守卫剑的残影（原作 {@code ShadowPlayerEntity} 的移植）。
 * <p>
 * 只是绑定玩家在生成瞬间的“静态快照”：无 AI、无碰撞、无重力、无声音，
 * 由客户端渲染器直接镜像绑定玩家的皮肤与姿势，约 14 tick 后自行消散。
 */
public class ShadowPlayerEntity extends Mob {

    /** 绑定的玩家实体 id（-1 表示尚未绑定）。 */
    private static final EntityDataAccessor<Integer> OWNER_PLAYER =
            SynchedEntityData.defineId(ShadowPlayerEntity.class, EntityDataSerializers.INT);

    /** 残影存续 tick 数，与原作一致。 */
    private static final int LIFETIME = 14;

    /** 生成瞬间的动画快照，由客户端渲染器在首帧采样。 */
    public int frozenTick;
    public float sXRotOld;
    public float sXRot;
    public float sYBodyRotOld;
    public float sYBodyRot;
    public float sYHeadRotOld;
    public float sYHeadRot;
    public float sSwimAmount;
    public float sWalkSpeed;
    public float sWalkPosition;
    public float sAttackAnim;
    public ItemStack sMainHandItem = ItemStack.EMPTY;
    public ItemStack sOffHandItem = ItemStack.EMPTY;
    public Pose sPose = Pose.STANDING;
    public HumanoidArm sMainArm = HumanoidArm.RIGHT;
    public boolean crouching;
    /** 客户端首帧采样标记。 */
    public boolean snapshotReady;

    public ShadowPlayerEntity(EntityType<? extends Mob> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 1.0D);
    }

    /** 在指定位置生成一个残影。 */
    public static ShadowPlayerEntity spawn(Level level, Player player, Vec3 pos) {
        ShadowPlayerEntity shadow = new ShadowPlayerEntity(ModEntityTypes.SHADOW_PLAYER.get(), level);
        shadow.setBind(player);
        shadow.setPos(pos.x, pos.y, pos.z);
        level.addFreshEntity(shadow);
        return shadow;
    }

    @Nullable
    public Player getBind() {
        int id = this.entityData.get(OWNER_PLAYER);
        if (id < 0) {
            return null;
        }
        if (this.level().getEntity(id) instanceof Player player) {
            return player;
        }
        // 服务端的玩家不一定出现在实体索引中，退回到玩家列表查找
        if (this.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            for (net.minecraft.server.level.ServerPlayer serverPlayer : serverLevel.players()) {
                if (serverPlayer.getId() == id) {
                    return serverPlayer;
                }
            }
        }
        return null;
    }

    public void setBind(Player player) {
        this.entityData.set(OWNER_PLAYER, player.getId());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(OWNER_PLAYER, -1);
    }

    @Override
    public void tick() {
        this.noPhysics = true;
        super.tick();
        if (this.tickCount >= LIFETIME && !this.level().isClientSide) {
            this.discard();
            return;
        }
        if (this.getBind() == null) {
            if (this.level().isClientSide) {
                this.setInvisible(true);
            } else {
                this.discard();
            }
            return;
        }
        if (this.level().isClientSide && this.isInvisible()) {
            this.setInvisible(false);
        }
        // 姿势是生成瞬间的冻结快照：覆盖 Mob 每 tick 对旋转字段的刷新
        this.setYRot(this.sYBodyRot);
        this.setXRot(this.sXRot);
        this.yRotO = this.sYBodyRotOld;
        this.xRotO = this.sXRotOld;
        this.yBodyRot = this.sYBodyRot;
        this.yBodyRotO = this.sYBodyRotOld;
        this.yHeadRot = this.sYHeadRot;
        this.yHeadRotO = this.sYHeadRotOld;
    }

    @Override
    public void kill() {
        this.discard();
    }

    @Override
    public void playSound(@NotNull SoundEvent sound, float volume, float pitch) {
    }

    @Override
    public @NotNull Vec3 getDeltaMovement() {
        return Vec3.ZERO;
    }

    @Override
    public void setDeltaMovement(@NotNull Vec3 motion) {
    }

    @Override
    public void move(@NotNull MoverType type, @NotNull Vec3 motion) {
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    @Override
    public boolean canCollideWith(@NotNull Entity entity) {
        return false;
    }

    @Override
    public boolean isAffectedByPotions() {
        return false;
    }

    @Override
    public boolean hurt(@NotNull net.minecraft.world.damagesource.DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public @NotNull Pose getPose() {
        return this.sPose;
    }

    @Override
    public boolean hasPose(@NotNull Pose pose) {
        return pose == this.sPose;
    }

    @Override
    public boolean isCrouching() {
        return this.crouching;
    }

    @Override
    public float getSwimAmount(float partialTick) {
        return this.sSwimAmount;
    }

    @Override
    public boolean isVisuallySwimming() {
        return this.sPose == Pose.SWIMMING;
    }

    @Override
    public boolean displayFireAnimation() {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        // 贴脸时隐藏残影，避免遮挡第一人称视野
        return distance >= 3.0D && super.shouldRenderAtSqrDistance(distance);
    }

    @Override
    public @NotNull HumanoidArm getMainArm() {
        return this.sMainArm;
    }

    @Override
    public @NotNull ItemStack getItemInHand(@NotNull InteractionHand hand) {
        return hand == InteractionHand.MAIN_HAND ? this.sMainHandItem : this.sOffHandItem;
    }
}
