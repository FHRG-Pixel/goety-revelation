package com.goetyrevelation.entity;

import com.goetyrevelation.block.RuneReactorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/**
 * 符文反应堆的传送标记实体（原作 {@code TeleportEntity} 的简化版）。
 * <p>
 * 只记录反应堆位置，供渲染与交互判定使用；反应堆消失后自动清除。
 */
public class TeleportEntity extends Entity {

    private static final EntityDataAccessor<BlockPos> REACTOR_POS =
            SynchedEntityData.defineId(TeleportEntity.class, EntityDataSerializers.BLOCK_POS);

    public TeleportEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public TeleportEntity(Level level, BlockPos reactorPos) {
        this(ModEntityTypes.TELEPORT_ENTITY.get(), level);
        this.setReactorPos(reactorPos);
        this.setPos(reactorPos.getX(), reactorPos.getY(), reactorPos.getZ());
    }

    public BlockPos getReactorPos() {
        return this.entityData.get(REACTOR_POS);
    }

    public void setReactorPos(BlockPos pos) {
        this.entityData.set(REACTOR_POS, pos);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && this.tickCount % 10 == 0 && this.tickCount > 0
                && !(this.level().getBlockEntity(this.getReactorPos()) instanceof RuneReactorBlockEntity)) {
            this.discard();
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(REACTOR_POS, BlockPos.ZERO);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        int[] pos = tag.getIntArray("ReactorPos");
        if (pos.length == 3) {
            this.setReactorPos(new BlockPos(pos[0], pos[1], pos[2]));
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        BlockPos pos = this.getReactorPos();
        tag.putIntArray("ReactorPos", new int[]{pos.getX(), pos.getY(), pos.getZ()});
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }
}
