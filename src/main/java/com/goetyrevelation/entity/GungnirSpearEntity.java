package com.goetyrevelation.entity;

import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.goetyrevelation.RevelationLegacyItems;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 冈格尼尔的投掷长枪（原作 {@code GungnirSpearEntity} 的简化移植）。
 * <p>
 * 命中时造成高额伤害，并对目标（潜行真实投掷时为周围敌人）施加眩晕与燃烧诅咒、
 * 留下终末狱火；命中或落地后自动飞回投掷者手中。
 */
public class GungnirSpearEntity extends AbstractArrow {

    /** 回返加速度，与原作一致。 */
    private static final byte RETURN_ACCELERATION = 5;
    /** 追踪搜索距离（原作 seekDistance）。 */
    private static final double SEEK_DISTANCE = 8.0D;
    /** 追踪搜索锥的半角，约 11.25 度（原作 seekAngle）。 */
    private static final double SEEK_ANGLE = 0.19634954084936207D;
    /** 目标必须大致处于正前方，点积阈值与原作一致。 */
    private static final double SEEK_DOT_THRESHOLD = 0.5D;

    private boolean dealtDamage;
    /** 非潜行投掷的“虚影枪”：不消耗物品、不可拾取。 */
    private boolean spectral;
    /** 当前锁定的追踪目标，避免每 tick 重复搜索。 */
    @Nullable
    private Entity seekTarget;
    /** 客户端拖尾采样点（最新的在最前）。 */
    private final java.util.ArrayDeque<Vec3> clientTrail = new java.util.ArrayDeque<>();
    public int clientSideReturnTridentTickCount;

    public GungnirSpearEntity(EntityType<? extends GungnirSpearEntity> type, Level level) {
        super(type, level);
    }

    public java.util.List<Vec3> getClientTrail() {
        return new java.util.ArrayList<>(this.clientTrail);
    }

    public GungnirSpearEntity(Level level, LivingEntity owner, ItemStack stack, boolean spectral) {
        // 拾取物不能为空栈：空栈会让实体 NBT 序列化报 "Cannot encode empty ItemStack"，
        // 虚影枪通过 pickup 类型控制不可拾取即可。
        super(ModEntityTypes.GUNGNIR_SPEAR.get(), owner, level, stack.copy(), stack.copy());
        this.spectral = spectral;
        if (spectral) {
            this.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
        }
    }

    /**
     * 实体从网络/存档重建时没有武器栈，原版返回 null；
     * 统一回退为空栈，避免渲染与附魔计算出现空指针。
     */
    @Override
    public ItemStack getWeaponItem() {
        ItemStack weapon = super.getWeaponItem();
        return weapon == null ? ItemStack.EMPTY : weapon;
    }

    public boolean isSpectral() {
        return this.spectral;
    }

    /** 更新返回时给予玩家的物品副本，用于保留投掷消耗的耐久。 */
    public void setPickupStack(ItemStack stack) {
        this.setPickupItemStack(stack);
    }

    @Override
    public void tick() {
        if (this.level().isClientSide) {
            if (this.clientTrail.isEmpty()
                    || this.clientTrail.peekFirst().distanceToSqr(this.position()) > 0.04D) {
                this.clientTrail.addFirst(this.position());
            }
            while (this.clientTrail.size() > 16) {
                this.clientTrail.removeLast();
            }
        }
        if (this.inGroundTime > 4) {
            this.dealtDamage = true;
        }
        Entity owner = this.getOwner();
        if (this.dealtDamage && owner != null) {
            if (!this.isAcceptableReturnOwner()) {
                if (!this.level().isClientSide && this.pickup == AbstractArrow.Pickup.ALLOWED) {
                    this.spawnAtLocation(this.getPickupItem(), 0.1F);
                }
                this.discard();
            } else {
                this.setNoPhysics(true);
                Vec3 toOwner = owner.getEyePosition().subtract(this.position());
                this.setPosRaw(this.getX(), this.getY() + toOwner.y * 0.015D * RETURN_ACCELERATION, this.getZ());
                if (this.level().isClientSide) {
                    this.yOld = this.getY();
                }
                double speed = 0.05D * RETURN_ACCELERATION;
                this.setDeltaMovement(this.getDeltaMovement().scale(0.95D)
                        .add(toOwner.normalize().scale(speed)));
                if (this.clientSideReturnTridentTickCount == 0) {
                    this.playSound(SoundEvents.TRIDENT_RETURN, 10.0F, 1.0F);
                }
                this.clientSideReturnTridentTickCount++;
                // 飞回手中：真实投掷放回背包，虚影枪直接消散
                if (!this.level().isClientSide && owner.distanceToSqr(this) < 4.0D) {
                    if (this.pickup == AbstractArrow.Pickup.ALLOWED) {
                        if (owner instanceof ServerPlayer serverPlayer
                                && serverPlayer.getInventory().add(this.getPickupItem())) {
                            this.discard();
                        } else {
                            ItemStack drop = this.getPickupItem();
                            if (!drop.isEmpty()) {
                                this.spawnAtLocation(drop, 0.1F);
                            }
                            this.discard();
                        }
                    } else {
                        this.discard();
                    }
                    return;
                }
            }
        }
        super.tick();
        if (!this.level().isClientSide && !this.dealtDamage && !this.inGround
                && this.getDeltaMovement().lengthSqr() > 1.0D) {
            this.seekTarget();
        }
        if (this.tickCount > 400 || this.getY() < this.level().getMinBuildHeight()) {
            this.dealtDamage = true;
            if (!this.level().isClientSide && this.getOwner() instanceof LivingEntity ownerEntity
                    && this.isAcceptableReturnOwner()) {
                this.setPos(ownerEntity.getX(), ownerEntity.getY() + 1.0D, ownerEntity.getZ());
                this.discard();
            }
        }
    }

    /**
     * 复刻原作的制导逻辑：沿飞行方向 ±11.25° 的锥形区域搜索目标，
     * 锁定后把速度方向按当前速度与目标方向的夹角进行修正。
     */
    private void seekTarget() {
        if (!(this.level() instanceof ServerLevel)) {
            return;
        }
        Entity target = this.findSeekTarget();
        if (target == null) {
            return;
        }
        Vec3 targetVec = this.getVectorToTarget(target).scale(0.5D);
        Vec3 courseVec = this.getDeltaMovement();
        double courseLen = courseVec.length();
        double targetLen = targetVec.length();
        if (courseLen < 1.0E-4D || targetLen < 1.0E-4D) {
            return;
        }
        double totalLen = Math.sqrt(courseLen * courseLen + targetLen * targetLen);
        if (courseVec.dot(targetVec) / (courseLen * targetLen) > SEEK_DOT_THRESHOLD) {
            this.setDeltaMovement(courseVec.scale(courseLen / totalLen)
                    .add(targetVec.scale(courseLen / totalLen))
                    .add(0.0D, 0.045D, 0.0D));
        } else {
            // 目标已经偏到身后，放弃锁定，让长枪继续按当前弹道飞行
            this.seekTarget = null;
        }
    }

    @Nullable
    private Entity findSeekTarget() {
        Entity current = this.seekTarget;
        if (current != null && (!current.isAlive() || current.level() != this.level())) {
            current = null;
            this.seekTarget = null;
        }
        if (current != null) {
            return current;
        }
        Vec3 motion = this.getDeltaMovement();
        if (motion.lengthSqr() < 1.0E-4D) {
            return null;
        }
        Vec3 origin = this.position();
        Vec3 forward = motion.scale(SEEK_DISTANCE);
        AABB search = new AABB(origin, origin)
                .minmax(new AABB(origin.add(forward.yRot((float) SEEK_ANGLE)),
                        origin.add(forward.yRot((float) SEEK_ANGLE)))
                )
                .minmax(new AABB(origin.add(forward.yRot((float) -SEEK_ANGLE)),
                        origin.add(forward.yRot((float) -SEEK_ANGLE)))
                )
                .inflate(0.0D, SEEK_DISTANCE * 0.5D, 0.0D);
        Entity owner = this.getOwner();
        List<LivingEntity> candidates = ((ServerLevel) this.level()).getEntitiesOfClass(
                LivingEntity.class, search, entity -> this.canSeek(entity, owner));
        if (candidates.isEmpty()) {
            return null;
        }
        // 优先锁定正在攻击投掷者的怪物，保证长枪第一时间回防
        for (LivingEntity candidate : candidates) {
            if (owner != null && candidate instanceof Monster monster && monster.getTarget() == owner) {
                this.seekTarget = candidate;
                return candidate;
            }
        }
        Vec3 direction = motion.normalize();
        LivingEntity best = null;
        double bestDot = SEEK_DOT_THRESHOLD;
        for (LivingEntity candidate : candidates) {
            double dot = direction.dot(this.getVectorToTarget(candidate).normalize());
            if (dot > bestDot) {
                bestDot = dot;
                best = candidate;
            }
        }
        this.seekTarget = best;
        return best;
    }

    /** 排除投掷者、友军、宠物与和平玩家。 */
    private boolean canSeek(LivingEntity entity, @Nullable Entity owner) {
        if (!entity.isAlive() || entity.isSpectator() || entity == owner) {
            return false;
        }
        if (owner != null && (entity.isAlliedTo(owner) || owner.isAlliedTo(entity))) {
            return false;
        }
        if (owner instanceof Player player) {
            if (entity instanceof Player other && !player.canHarmPlayer(other)) {
                return false;
            }
            if (entity instanceof OwnableEntity ownable && ownable.getOwner() == player) {
                return false;
            }
        }
        return true;
    }

    private Vec3 getVectorToTarget(Entity target) {
        return new Vec3(target.getX() - this.getX(),
                target.getY() + target.getBbHeight() * 0.5D - this.getY(),
                target.getZ() - this.getZ());
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        Entity victim = hit.getEntity();
        float damage = 20.0F + (float) this.getBaseDamage();
        Entity ownerEntity = this.getOwner();
        DamageSource source = this.damageSources().trident(this, ownerEntity == null ? this : ownerEntity);
        if (this.level() instanceof ServerLevel serverLevel) {
            damage = EnchantmentHelper.modifyDamage(serverLevel, this.getWeaponItem(), victim, source, damage);
        }
        this.dealtDamage = true;
        if (victim.hurt(source, damage)) {
            if (victim.getType() == EntityType.ENDERMAN) {
                return;
            }
            if (victim instanceof LivingEntity livingVictim
                    && this.level() instanceof ServerLevel serverLevel) {
                EnchantmentHelper.doPostAttackEffectsWithItemSource(serverLevel, victim, source, this.getWeaponItem());
                this.applyCurse(serverLevel, livingVictim, ownerEntity, damage);
            }
        }
        SoundEvent sound = SoundEvents.TRIDENT_HIT;
        float volume = 1.0F;
        // 原作：投掷枪带引雷附魔、雷雨天且命中点可见天空时，在命中处生成闪电。
        if (this.level() instanceof ServerLevel serverLevel
                && serverLevel.isThundering()
                && this.isChanneling()
                && serverLevel.canSeeSky(victim.blockPosition())) {
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(serverLevel);
            if (bolt != null) {
                bolt.moveTo(Vec3.atBottomCenterOf(victim.blockPosition()));
                Entity owner = this.getOwner();
                bolt.setCause(owner instanceof ServerPlayer player ? player : null);
                serverLevel.addFreshEntity(bolt);
                sound = SoundEvents.LIGHTNING_BOLT_THUNDER;
                volume = 5.0F;
            }
        }
        this.setDeltaMovement(this.getDeltaMovement().multiply(-0.01D, -0.1D, -0.01D));
        this.playSound(sound, volume, 1.0F);
    }

    /** 1.21 的引雷是数据驱动附魔，按附魔注册表读取，不再有 EnchantmentHelper.hasChanneling。 */
    private boolean isChanneling() {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return false;
        }
        return EnchantmentHelper.getItemEnchantmentLevel(
                serverLevel.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.CHANNELING),
                this.getWeaponItem()) > 0;
    }

    /** 眩晕 + 燃烧诅咒 + 终末狱火；真实投掷时波及周围 6 格敌人。 */
    private void applyCurse(ServerLevel level, LivingEntity target, @Nullable Entity ownerEntity, float damage) {
        LivingEntity owner = ownerEntity instanceof LivingEntity living ? living : null;
        // 原作：虚影枪（noPhysics）单体 200 tick；真实枪 6 格内 300 tick，仅排除 owner。
        int duration = this.spectral ? 200 : 300;
        List<LivingEntity> victims = this.spectral
                ? List.of(target)
                : level.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(6.0D),
                        entity -> canSeek(entity, ownerEntity));
        for (LivingEntity victim : victims) {
            victim.addEffect(new MobEffectInstance(GoetyEffects.STUNNED, duration, 4), owner);
            victim.addEffect(new MobEffectInstance(GoetyEffects.BURN_HEX, duration, 4), owner);
            Vec3 pos = victim.position().add(0.0D, victim.getBbHeight() * 0.5D, 0.0D);
            level.addFreshEntity(new TheEndHellfire(level, pos, owner));
            level.sendParticles(ParticleTypes.END_ROD,
                    pos.x, pos.y, pos.z, 10, 0.3D, 0.3D, 0.3D, 0.05D);
        }
        // 原作：命中后对目标 128 格内“属于目标”的仆从按同一伤害结算。
        DamageSource ownedSource = level.damageSources().indirectMagic(this, target);
        for (LivingEntity owned : level.getEntitiesOfClass(LivingEntity.class,
                target.getBoundingBox().inflate(128.0D),
                entity -> entity != target && entity != owner && isOwnedBy(entity, target))) {
            owned.hurt(ownedSource, damage);
        }
    }

    private static boolean isOwnedBy(Entity entity, LivingEntity owner) {
        if (entity instanceof IOwned owned) {
            return owned.getTrueOwner() == owner;
        }
        return entity instanceof OwnableEntity ownable && ownable.getOwner() == owner;
    }

    private boolean isAcceptableReturnOwner() {
        Entity owner = this.getOwner();
        if (owner == null || !owner.isAlive()) {
            return false;
        }
        return !(owner instanceof ServerPlayer serverPlayer) || !serverPlayer.isSpectator();
    }

    @Override
    @Nullable
    protected EntityHitResult findHitEntity(Vec3 from, Vec3 to) {
        return this.dealtDamage ? null : super.findHitEntity(from, to);
    }

    @Override
    protected boolean tryPickup(Player player) {
        return super.tryPickup(player) || this.isNoPhysics() && this.ownedBy(player)
                && this.pickup == AbstractArrow.Pickup.ALLOWED
                && player.getInventory().add(this.getPickupItem());
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(RevelationLegacyItems.GUNGNIR.get());
    }

    @Override
    protected SoundEvent getDefaultHitGroundSoundEvent() {
        return SoundEvents.TRIDENT_HIT_GROUND;
    }

    @Override
    public void playerTouch(Player player) {
        if (this.ownedBy(player) || this.getOwner() == null) {
            super.playerTouch(player);
        }
    }

    @Override
    public void tickDespawn() {
        if (this.pickup != AbstractArrow.Pickup.ALLOWED) {
            super.tickDespawn();
        }
    }

    @Override
    protected float getWaterInertia() {
        return 0.99F;
    }

    @Override
    public boolean shouldRender(double x, double y, double z) {
        return true;
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.dealtDamage = tag.getBoolean("DealtDamage");
        this.spectral = tag.getBoolean("Spectral");
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("DealtDamage", this.dealtDamage);
        tag.putBoolean("Spectral", this.spectral);
    }
}
