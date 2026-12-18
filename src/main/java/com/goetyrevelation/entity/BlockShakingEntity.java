package com.goetyrevelation.entity;

import com.Polarice3.Goety.common.blocks.ModBlocks;
import com.goetyrevelation.network.EndRitualStatePayload;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 方块震动虚影（原作 {@code BlockShakingEntity}）。
 * <p>
 * 终末仪式运行期间，在祭坛/基座位置生成一个 1.1 倍大小的方块虚影并循环抖动，
 * 用来表现“整个祭坛在震动”。实体本身无碰撞、无重力、无速度。
 */
public class BlockShakingEntity extends Entity {

    /** 进度归一时间（原作 30 tick）。 */
    private static final float MAX_PROGRESS_TICKS = 30.0F;

    private static final net.minecraft.network.syncher.EntityDataAccessor<BlockPos> DATA_START_POS =
            net.minecraft.network.syncher.SynchedEntityData.defineId(BlockShakingEntity.class,
                    net.minecraft.network.syncher.EntityDataSerializers.BLOCK_POS);
    private static final net.minecraft.network.syncher.EntityDataAccessor<BlockState> BLOCK_STATE =
            net.minecraft.network.syncher.SynchedEntityData.defineId(BlockShakingEntity.class,
                    net.minecraft.network.syncher.EntityDataSerializers.BLOCK_STATE);
    private static final net.minecraft.network.syncher.EntityDataAccessor<Integer> DURATION =
            net.minecraft.network.syncher.SynchedEntityData.defineId(BlockShakingEntity.class,
                    net.minecraft.network.syncher.EntityDataSerializers.INT);
    private static final net.minecraft.network.syncher.EntityDataAccessor<Integer> ALIVE_TICKS =
            net.minecraft.network.syncher.SynchedEntityData.defineId(BlockShakingEntity.class,
                    net.minecraft.network.syncher.EntityDataSerializers.INT);

    public int durationO;
    public int aliveTicksO;
    public int duration;
    public int aliveTicks;
    /** 是否已经向客户端广播过“仪式进行中”。 */
    private boolean announced;

    public BlockShakingEntity(EntityType<? extends Entity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public BlockShakingEntity(Level level, double x, double y, double z, BlockState state, int duration) {
        this(ModEntityTypes.BLOCK_SHAKING_ENTITY.get(), level);
        this.setBlock(state);
        this.setPos(x, y, z);
        this.setDeltaMovement(0.0D, 0.0D, 0.0D);
        this.duration = duration;
        this.setDuration(duration);
        this.xo = x;
        this.yo = y;
        this.zo = z;
        this.setStartPos(this.blockPosition());
        this.aliveTicks = 0;
    }

    public BlockPos getStartPos() {
        return this.entityData.get(DATA_START_POS);
    }

    public void setStartPos(BlockPos pos) {
        this.entityData.set(DATA_START_POS, pos);
    }

    public BlockState getBlockState() {
        return this.entityData.get(BLOCK_STATE);
    }

    public void setBlock(BlockState state) {
        this.entityData.set(BLOCK_STATE, state);
    }

    public void setDuration(int ticks) {
        this.entityData.set(DURATION, ticks);
    }

    public int getDurationData() {
        return this.entityData.get(DURATION);
    }

    public int getAliveTicks() {
        return this.entityData.get(ALIVE_TICKS);
    }

    public void setAliveTicks(int ticks) {
        this.entityData.set(ALIVE_TICKS, ticks);
    }

    /** 抖动进度：非基座方块用余弦抖动，基座方块用线性进度（同原作）。 */
    public float getProgress(float partialTick) {
        float progress;
        if (this.getBlockState().is(ModBlocks.PEDESTAL.get())) {
            progress = this.aliveTicks < MAX_PROGRESS_TICKS
                    ? Mth.lerp(partialTick, this.aliveTicksO, this.aliveTicks) / MAX_PROGRESS_TICKS
                    : 1.0F;
            if (this.duration <= MAX_PROGRESS_TICKS) {
                progress *= Mth.lerp(partialTick, this.durationO, this.duration) / MAX_PROGRESS_TICKS;
            }
        } else {
            float alive = Mth.lerp(partialTick, this.aliveTicksO, this.aliveTicks);
            progress = alive < MAX_PROGRESS_TICKS
                    ? alive / MAX_PROGRESS_TICKS
                    : Mth.abs(Mth.cos(alive / 15.0F));
            if (this.duration <= MAX_PROGRESS_TICKS) {
                progress *= Mth.lerp(partialTick, this.durationO, this.duration) / MAX_PROGRESS_TICKS;
            }
        }
        return Mth.clamp(progress, 0.0F, 1.0F);
    }

    @Override
    public void tick() {
        this.noPhysics = true;
        this.setDeltaMovement(0.0D, 0.0D, 0.0D);
        this.durationO = this.duration;
        this.aliveTicksO = this.aliveTicks;
        if (!this.level().isClientSide) {
            this.setAliveTicks(this.getAliveTicks() + 1);
            if (this.getAliveTicks() == 1) {
                this.announce(true);
            }
            if (this.getDurationData() <= 0) {
                this.discard();
            } else {
                this.setDuration(this.getDurationData() - 1);
            }
        }
        this.duration = this.getDurationData();
        this.aliveTicks = this.getAliveTicks();
    }

    /** 向附近玩家广播终末仪式状态（G1/G2 门控）。 */
    private void announce(boolean running) {
        if (!(this.level() instanceof ServerLevel server)) {
            return;
        }
        BlockPos start = this.getStartPos();
        BlockPos pos = BlockPos.ZERO.equals(start) ? this.blockPosition() : start;
        PacketDistributor.sendToPlayersNear(server, null,
                pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 128.0D,
                new EndRitualStatePayload(pos, running));
        this.announced = running;
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!this.level().isClientSide && this.announced) {
            this.announce(false);
        }
        super.remove(reason);
    }

    /** 在祭坛/基座附近生成一个震动虚影；已有同类虚影时不重复生成。 */
    public static void spawnAt(Level level, BlockPos pos, BlockState state, int duration) {
        if (level.isClientSide()) {
            return;
        }
        AABB area = AABB.ofSize(net.minecraft.world.phys.Vec3.atCenterOf(pos), 3.0D, 3.0D, 3.0D);
        if (!level.getEntitiesOfClass(BlockShakingEntity.class, area).isEmpty()) {
            return;
        }
        BlockShakingEntity entity = new BlockShakingEntity(level,
                pos.getX(), pos.getY(), pos.getZ(), state, duration);
        level.addFreshEntity(entity);
    }

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
        builder.define(DATA_START_POS, BlockPos.ZERO);
        builder.define(BLOCK_STATE, ModBlocks.PEDESTAL.get().defaultBlockState());
        builder.define(DURATION, 0);
        builder.define(ALIVE_TICKS, 0);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        Tag blockTag = tag.get("block");
        if (blockTag != null) {
            HolderGetter<net.minecraft.world.level.block.Block> lookup =
                    this.level().registryAccess().lookupOrThrow(Registries.BLOCK);
            BlockState state = NbtUtils.readBlockState(lookup, (CompoundTag) blockTag);
            if (state != null) {
                this.setBlock(state);
            }
        }
        if (tag.contains("Time")) {
            this.setDuration(tag.getInt("Time"));
        }
        if (tag.contains("AliveTicks")) {
            this.setAliveTicks(tag.getInt("AliveTicks"));
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        BlockState state = this.getBlockState();
        if (state != null) {
            tag.put("block", NbtUtils.writeBlockState(state));
        }
        tag.putInt("Time", this.getDurationData());
        tag.putInt("AliveTicks", this.getAliveTicks());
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
