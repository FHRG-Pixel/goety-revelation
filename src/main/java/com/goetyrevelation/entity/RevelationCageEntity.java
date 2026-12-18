package com.goetyrevelation.entity;

import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.items.magic.MagicFocus;
import com.Polarice3.Goety.config.SpellConfig;
import com.goetyrevelation.item.spell.RevelationSpell;
import com.goetyrevelation.util.ApollyonAbilityHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 炼狱结界（原作 RevelationCageEntity）：启示法器持续施法时环绕施法者的结界，
 * 对周围 8.5 格内所有敌对生物造成随时间递增的生命上限比例伤害并禁锢，
 * 施法者获得 90% 减伤（见 {@code RevelationEvents}）。
 * 停止施法后结界进入 30 tick 的消散阶段。
 */
public class RevelationCageEntity extends Entity {

    public static final int END_TICKS = 30;
    /** 施法超过该 tick 数后进入过载模式（原作为 SpellEventFactory.isOverCharged 判定） */
    private static final int OVERCHARGE_TICKS = 100;
    private static final double RANGE = 8.5D;

    private static final EntityDataAccessor<Optional<UUID>> OWNER =
            SynchedEntityData.defineId(RevelationCageEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Integer> ENDING =
            SynchedEntityData.defineId(RevelationCageEntity.class, EntityDataSerializers.INT);

    public RevelationCageEntity(EntityType<? extends RevelationCageEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(OWNER, Optional.empty());
        builder.define(ENDING, 0);
    }

    public void setOwner(Player player) {
        this.entityData.set(OWNER, Optional.of(player.getUUID()));
    }

    @Nullable
    public LivingEntity getOwner() {
        UUID id = this.entityData.get(OWNER).orElse(null);
        if (id == null) {
            return null;
        }
        if (this.level() instanceof ServerLevel serverLevel) {
            Entity entity = serverLevel.getEntity(id);
            return entity instanceof LivingEntity living ? living : null;
        }
        return this.level().getPlayerByUUID(id);
    }

    public boolean isEnding() {
        return this.entityData.get(ENDING) > 0;
    }

    /** 消散进度（0 = 施法中），客户端用于淡出渲染。 */
    public int getEndingTicks() {
        return this.entityData.get(ENDING);
    }

    public void endSpell() {
        if (!this.isEnding()) {
            this.entityData.set(ENDING, 1);
        }
    }

    /** 施法者的视线下方位置（结界中心）。 */
    public void updatePositionAndRotation(LivingEntity owner) {
        this.setPos(owner.getEyePosition().subtract(0.0, 0.85, 0.0));
        this.setYRot(owner.yBodyRot);
        this.setOldPosAndRot();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            return;
        }
        LivingEntity owner = this.getOwner();
        if (owner == null) {
            this.discard();
            return;
        }
        if (!(owner instanceof Player player)) {
            this.discard();
            return;
        }
        if (!player.isAlive()) {
            this.discard();
            return;
        }
        if (!this.isEnding()) {
            ItemStack useItem = player.getUseItem();
            boolean casting = player.isUsingItem() && useItem.getItem() instanceof MagicFocus focus
                    && focus.getSpell() instanceof RevelationSpell;
            if (!casting) {
                this.endSpell();
            }
        }
        if (this.isEnding()) {
            int ending = this.getEndingTicks() + 1;
            this.entityData.set(ENDING, ending);
            if (ending >= END_TICKS) {
                this.discard();
                return;
            }
        }
        this.updatePositionAndRotation(player);
        this.damageNearby(player);
    }

    private void damageNearby(Player owner) {
        boolean overcharge = owner.getTicksUsingItem() >= OVERCHARGE_TICKS;
        AABB area = new AABB(this.blockPosition()).inflate(RANGE);
        List<LivingEntity> victims = this.level().getEntitiesOfClass(LivingEntity.class, area,
                entity -> entity.isAlive() && entity != owner && !entity.isAlliedTo(owner)
                        && !com.Polarice3.Goety.utils.MobUtil.areAllies(owner, entity)
                        && (!(entity instanceof Player other) || owner.canHarmPlayer(other)));
        for (LivingEntity victim : victims) {
            if (victim instanceof Player victimPlayer
                    && (victimPlayer.isCreative() || victimPlayer.isSpectator())) {
                continue;
            }
            if (victim instanceof ApollyonAbilityHelper apollyon && apollyon.allTitlesApostle_1_20_1$isApollyon()) {
                continue;
            }
            if (SpellConfig.CorruptionImmobile.get()) {
                victim.setDeltaMovement(Vec3.ZERO);
                victim.xo = victim.getX();
                victim.yo = victim.getY();
                victim.zo = victim.getZ();
            }
            float f1 = victim.getMaxHealth() / 17.0F;
            float f2 = victim.getMaxHealth() / 20.0F;
            float f3 = f1 > 4.0F ? f1 : f2;
            if (overcharge) {
                f3 = f3 * 2.0F + 0.01F;
                f3 /= 20.0F;
            }
            // 原作通过 endinglib 的 actuallyHurt 绕过受伤无敌帧
            victim.invulnerableTime = 0;
            victim.hurt(owner.damageSources().magic(), f3 * (this.tickCount / 4 + 1));
            victim.addEffect(new MobEffectInstance(GoetyEffects.CURSED, 4, 0, false, false), owner);
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        this.entityData.get(OWNER).ifPresent(id -> tag.putUUID("CageOwner", id));
        tag.putInt("CageEnding", this.getEndingTicks());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.entityData.set(OWNER,
                tag.hasUUID("CageOwner") ? Optional.of(tag.getUUID("CageOwner")) : Optional.empty());
        this.entityData.set(ENDING, tag.getInt("CageEnding"));
    }
}
