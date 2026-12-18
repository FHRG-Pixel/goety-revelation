package com.goetyrevelation.entity;

import com.Polarice3.Goety.api.items.magic.IWand;
import com.Polarice3.Goety.common.entities.neutral.Owned;
import com.goetyrevelation.block.RuneReactorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * 符文反应堆的隐形施法者（原作 {@code FakeSpellerEntity} 的简化实现）。
 * <p>
 * 固定悬浮在反应堆上方，仅用于让法术从反应堆位置起效；
 * 不参与 AI、碰撞、渲染与伤害结算。
 */
public class ReactorCaster extends Owned {

    @Nullable
    private BlockPos reactorPos;
    private ItemStack wand = ItemStack.EMPTY;

    public ReactorCaster(EntityType<? extends Owned> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
        this.noPhysics = true;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH, 1.0D)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED, 0.0D);
    }

    public void setWand(ItemStack stack) {
        this.wand = stack.copy();
    }

    public ItemStack getWand() {
        return this.wand;
    }

    public void setReactorPos(BlockPos pos) {
        this.reactorPos = pos;
    }

    @Nullable
    public BlockPos getReactorPos() {
        return this.reactorPos;
    }

    @Override
    protected void registerGoals() {
    }

    @Override
    public void tick() {
        super.tick();
        BlockPos pos = this.reactorPos;
        if (pos == null || this.level().isClientSide) {
            return;
        }
        if (!(this.level().getBlockEntity(pos) instanceof RuneReactorBlockEntity reactor)
                || !(reactor.getInsertItem().getItem() instanceof IWand)
                || !(this.wand.getItem() instanceof IWand)) {
            this.discard();
            return;
        }
        Vec3 target = new Vec3(pos.getX() + 0.5D, pos.getY() + 1.5D, pos.getZ() + 0.5D);
        this.setPos(target.x, target.y, target.z);
        this.setDeltaMovement(Vec3.ZERO);
        this.getNavigation().stop();
        this.setYRot(reactor.getFacingYaw());
        this.yHeadRot = this.getYRot();
    }

    @Override
    public ItemStack getItemInHand(InteractionHand hand) {
        return hand == InteractionHand.MAIN_HAND ? this.wand : super.getItemInHand(hand);
    }

    @Override
    public ItemStack getMainHandItem() {
        return this.wand;
    }

    @Override
    public boolean isInvisible() {
        return true;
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
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean canBeAffected(@NotNull MobEffectInstance effect) {
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Wand")) {
            this.wand = ItemStack.parseOptional(this.registryAccess(), tag.getCompound("Wand"));
        }
        if (tag.contains("ReactorPos")) {
            this.reactorPos = BlockPos.of(tag.getLong("ReactorPos"));
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (!this.wand.isEmpty()) {
            tag.put("Wand", this.wand.save(this.registryAccess()));
        }
        if (this.reactorPos != null) {
            tag.putLong("ReactorPos", this.reactorPos.asLong());
        }
    }

    public static ReactorCaster create(Level level, BlockPos pos, ItemStack wand, @Nullable Player owner) {
        ReactorCaster caster = new ReactorCaster(ModEntityTypes.REACTOR_CASTER.get(), level);
        caster.setReactorPos(pos);
        caster.setWand(wand);
        if (owner != null) {
            caster.setTrueOwner(owner);
        }
        caster.setPos(pos.getX() + 0.5D, pos.getY() + 1.5D, pos.getZ() + 0.5D);
        return caster;
    }
}
