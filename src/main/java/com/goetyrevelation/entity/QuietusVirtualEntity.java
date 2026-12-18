package com.goetyrevelation.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * 寂灭光束的虚拟实体（原作 {@code QuietusVirtualEntity}）。
 * <p>
 * 不参与碰撞与保存，只在生成的第一 tick 沿光束方向铺一排烟雾粒子，
 * 8 tick 后自动消散；用于让客户端在法术命中瞬间看到一道清晰的光束。
 */
public class QuietusVirtualEntity extends Entity {

    /** 存活时长（原作 8）。 */
    public static final int LIFETIME = 8;

    private static final EntityDataAccessor<Float> DATA_DISTANCE =
            SynchedEntityData.defineId(QuietusVirtualEntity.class, EntityDataSerializers.FLOAT);

    public QuietusVirtualEntity(EntityType<? extends Entity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public QuietusVirtualEntity(Level level, Vec3 start, Vec3 end, Entity owner) {
        this(ModEntityTypes.QUIETUS_VIRTUAL_ENTITY.get(), level);
        this.setPos(start.x, start.y, start.z);
        Vec3 direction = end.subtract(start);
        this.entityData.set(DATA_DISTANCE, (float) direction.length());
        this.setYRot((float) Math.toDegrees(Math.atan2(-direction.x, direction.z)));
        this.setXRot((float) -Math.toDegrees(Math.atan2(direction.y, direction.horizontalDistance())));
        this.setOldPosAndRot();
    }

    public float getDistance() {
        return this.entityData.get(DATA_DISTANCE);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_DISTANCE, 0.0F);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.tickCount == 1 && this.level().isClientSide) {
            Vec3 forward = this.getViewVector(0.0F);
            for (float i = 1.0F; i < this.getDistance(); i += 0.5F) {
                Vec3 pos = this.position().add(forward.scale(i));
                this.level().addParticle(ParticleTypes.SMOKE, pos.x, pos.y, pos.z, 0.0D, 0.0D, 0.0D);
            }
        }
        if (this.tickCount > LIFETIME) {
            this.discard();
        }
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
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.entityData.set(DATA_DISTANCE, tag.getFloat("Distance"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putFloat("Distance", this.getDistance());
    }
}
