package com.goetyrevelation.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * 展示用掉落物实体（原作 {@code FakeItemEntity} 的简化版）。
 * <p>
 * 不做拾取、不触发物品事件，只以掉落物形态展示一个 ItemStack，
 * 用于时间停止等场合“冻结”物品。超过寿命或物品被清空时自动消失。
 */
public class FakeItemEntity extends Entity {

    private static final EntityDataAccessor<ItemStack> DATA_ITEM =
            SynchedEntityData.defineId(FakeItemEntity.class, EntityDataSerializers.ITEM_STACK);

    public final float bobOffs;
    public int lifespan = 6000;
    private int age;

    public FakeItemEntity(EntityType<? extends Entity> type, Level level) {
        super(type, level);
        this.bobOffs = this.random.nextFloat() * (float) Math.PI * 2.0F;
        this.setYRot(this.random.nextFloat() * 360.0F);
    }

    public FakeItemEntity(Level level, double x, double y, double z, ItemStack stack,
            double vx, double vy, double vz) {
        this(ModEntityTypes.FAKE_ITEM_ENTITY.get(), level);
        this.setPos(x, y, z);
        this.setDeltaMovement(vx, vy, vz);
        this.setItem(stack);
        this.lifespan = stack.isEmpty() ? 6000 : stack.getEntityLifespan(level);
    }

    public ItemStack getItem() {
        return this.entityData.get(DATA_ITEM);
    }

    public void setItem(ItemStack stack) {
        this.entityData.set(DATA_ITEM, stack);
    }

    /** 掉落物旋转进度（弧度）。 */
    public float getSpin(float partialTick) {
        return (this.age + partialTick) / 20.0F + this.bobOffs;
    }

    public int getAge() {
        return this.age;
    }

    @Override
    public void tick() {
        if (this.getItem().isEmpty()) {
            this.discard();
            return;
        }
        super.tick();
        this.age++;
        if (!this.level().isClientSide) {
            Vec3 motion = this.getDeltaMovement();
            this.setDeltaMovement(motion.x * 0.98D, motion.y - 0.04D, motion.z * 0.98D);
            this.move(MoverType.SELF, this.getDeltaMovement());
            if (this.onGround()) {
                this.setDeltaMovement(this.getDeltaMovement().multiply(0.7D, 1.0D, 0.7D));
            }
            if (this.age > this.lifespan) {
                this.discard();
            }
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_ITEM, ItemStack.EMPTY);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains("Item")) {
            this.setItem(ItemStack.parse(this.registryAccess(), tag.getCompound("Item"))
                    .orElse(ItemStack.EMPTY));
        }
        this.age = tag.getShort("Age");
        this.lifespan = tag.getInt("Lifespan");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        if (!this.getItem().isEmpty()) {
            tag.put("Item", this.getItem().save(this.registryAccess()));
        }
        tag.putShort("Age", (short) this.age);
        tag.putInt("Lifespan", this.lifespan);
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
    public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
        return false;
    }
}
