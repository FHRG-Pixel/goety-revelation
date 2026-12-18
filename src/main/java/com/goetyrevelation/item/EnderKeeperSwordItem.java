package com.goetyrevelation.item;

import com.Polarice3.Goety.api.items.ISoulRepair;
import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.entity.ShadowPlayerEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundAnimatePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * 末影守卫剑与破碎的末影守卫。
 * <p>
 * 完整剑为下界合金级 +20 伤害，命中附加虚空侵蚀并触发虚空粒子与音效；
 * 破碎版本仅相当于木剑，挥砍只有灰烟与微弱声响（见 {@link com.goetyrevelation.event.WeaponEvents}）。
 */
public class EnderKeeperSwordItem extends SwordItem implements ISoulRepair {

    private static final ResourceLocation ENTITY_REACH_ID =
            ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "ender_keeper_entity_reach");

    private final boolean broken;

    public EnderKeeperSwordItem(Tier tier, float attackDamage, boolean broken) {
        super(tier, new Item.Properties()
                .rarity(Rarity.EPIC)
                .fireResistant()
                .attributes(createAttributes(tier, attackDamage, broken)));
        this.broken = broken;
    }

    /** 完整剑额外提供 +3 实体交互距离（原作 {@code injectExtraAttributes}）。 */
    private static net.minecraft.world.item.component.ItemAttributeModifiers createAttributes(
            Tier tier, float attackDamage, boolean broken) {
        var modifiers = SwordItem.createAttributes(tier, attackDamage, -3.5F);
        if (broken) {
            return modifiers;
        }
        return modifiers.withModifierAdded(Attributes.ENTITY_INTERACTION_RANGE,
                new AttributeModifier(ENTITY_REACH_ID, 3.0D, AttributeModifier.Operation.ADD_VALUE),
                EquipmentSlotGroup.MAINHAND);
    }

    /** 破碎版本不附加虚空侵蚀。 */
    public boolean isBroken() {
        return broken;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(broken
                        ? "tooltip.goety_revelation.broken_ender_keeper"
                        : "tooltip.goety_revelation.ender_keeper_sword")
                .withStyle(broken ? ChatFormatting.DARK_GRAY : ChatFormatting.DARK_PURPLE));
        super.appendHoverText(stack, context, tooltip, flag);
    }

    /** 手持时的常驻粒子与挥砍轨迹：完整剑逸散虚空传送门，破碎剑冒灰烟。 */
    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        super.inventoryTick(stack, level, entity, slotId, isSelected);
        if (!isSelected || !(level instanceof ServerLevel serverLevel) || !(entity instanceof LivingEntity living)) {
            return;
        }
        if (living.swinging && living.tickCount % 2 == 0) {
            Vec3 look = living.getLookAngle();
            Vec3 side = new Vec3(-look.z, 0.0D, look.x)
                    .scale(Math.sin(living.tickCount * 0.5D) * 0.45D);
            Vec3 pos = living.getEyePosition()
                    .add(look.scale(0.8D))
                    .add(side)
                    .add(0.0D, -0.3D, 0.0D);
            if (broken) {
                serverLevel.sendParticles(ParticleTypes.SMOKE,
                        pos.x, pos.y, pos.z, 2, 0.05D, 0.05D, 0.05D, 0.01D);
            } else {
                serverLevel.sendParticles(ParticleTypes.PORTAL,
                        pos.x, pos.y, pos.z, 2, 0.1D, 0.1D, 0.1D, 0.02D);
            }
            return;
        }
        if (living.tickCount % 10 != 0) {
            return;
        }
        Vec3 tip = living.getEyePosition()
                .add(living.getLookAngle().scale(broken ? 0.4D : 0.9D))
                .add(0.0D, -0.2D, 0.0D);
        if (broken) {
            serverLevel.sendParticles(ParticleTypes.SMOKE,
                    tip.x, tip.y, tip.z, 1, 0.02D, 0.02D, 0.02D, 0.005D);
        } else {
            serverLevel.sendParticles(ParticleTypes.PORTAL,
                    tip.x, tip.y, tip.z, 1, 0.05D, 0.05D, 0.05D, 0.01D);
        }
    }

    /**
     * 右键瞬移：潜行时向视线方向冲刺 2.8 格，否则向后跃 1.5 格，
     * 并在原地留下一个残影（原作 {@code use()} 的移植）。
     */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!this.broken && level instanceof ServerLevel serverLevel
                && !player.getCooldowns().isOnCooldown(this)) {
            boolean forward = player.isShiftKeyDown();
            Vec3 look = player.getLookAngle();
            Vec3 motion = forward ? look.scale(2.8D) : look.scale(-1.5D);
            ShadowPlayerEntity.spawn(serverLevel, player, player.position());
            player.push(motion.x, 0.0D, motion.z);
            player.hurtMarked = true;
            player.hasImpulse = true;
            player.getCooldowns().addCooldown(this, forward ? 25 : 10);
            serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                    (forward
                            ? com.Polarice3.Goety.init.ModSounds.ENDERLING_TELEPORT_IN
                            : com.Polarice3.Goety.init.ModSounds.ENDERLING_TELEPORT_OUT).get(),
                    SoundSource.PLAYERS, 1.0F, 1.0F);
            serverLevel.sendParticles(ParticleTypes.PORTAL,
                    player.getX(), player.getY() + 1.0D, player.getZ(),
                    24, 0.4D, 0.6D, 0.4D, 0.12D);
            serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL,
                    player.getX(), player.getY() + 1.0D, player.getZ(),
                    16, 0.4D, 0.6D, 0.4D, 0.06D);
            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.connection.send(new ClientboundAnimatePacket(serverPlayer,
                        hand == InteractionHand.MAIN_HAND ? 0 : 3));
            }
        }
        return InteractionResultHolder.pass(stack);
    }

    /**
     * 挥砍瞬移斩：射线命中 2 倍触及距离内的生物时，沿路径留下残影，
     * 传送到目标面前并补上一记满蓄力、伤害 +25% 的斩击（原作 {@code onEntitySwing} 的移植）。
     */
    @Override
    public boolean onEntitySwing(ItemStack stack, LivingEntity entity, InteractionHand hand) {
        if (!this.broken && hand == InteractionHand.MAIN_HAND && entity instanceof ServerPlayer player) {
            dashSlash(player, stack);
        }
        return super.onEntitySwing(stack, entity, hand);
    }

    private void dashSlash(ServerPlayer player, ItemStack stack) {
        // 原作 onEntitySwing 首条件为潜行，非潜行挥砍不触发瞬移斩。
        if (!player.isShiftKeyDown() || player.getCooldowns().isOnCooldown(this)) {
            return;
        }
        double reach = Math.max(player.blockInteractionRange(), player.entityInteractionRange()) * 2.0D;
        Vec3 eye = player.getEyePosition(1.0F);
        Vec3 end = eye.add(player.getViewVector(1.0F).scale(reach));
        AABB search = player.getBoundingBox().expandTowards(end.subtract(eye)).inflate(1.0D);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(player, eye, end, search,
                candidate -> candidate instanceof LivingEntity living
                        && living.isAlive() && !living.isSpectator() && !living.isAlliedTo(player),
                reach * reach);
        if (hit == null || !(hit.getEntity() instanceof LivingEntity target)) {
            return;
        }
        Vec3 from = player.position();
        Vec3 center = target.getBoundingBox().getCenter();
        Vec3 axis = target.calculateViewVector(0.0F, target.getYRot());
        double size = Math.max(1.0D, Math.sqrt(
                target.getBoundingBox().getXsize() * target.getBoundingBox().getXsize()
                        + target.getBoundingBox().getZsize() * target.getBoundingBox().getZsize()));
        Vec3 destination = center.add(axis.scale(1.0D - size));
        double distance = from.distanceTo(destination);
        int count = Math.max(1, (int) (distance / 3.0D));
        ServerLevel serverLevel = player.serverLevel();
        for (int i = 0; i < count; i++) {
            double percent = (double) i / (double) count;
            Vec3 pos = new Vec3(
                    Mth.lerp(percent, from.x, destination.x),
                    Mth.lerp(percent, from.y, destination.y),
                    Mth.lerp(percent, from.z, destination.z));
            ShadowPlayerEntity.spawn(serverLevel, player, pos);
        }
        Vec3 look = center.subtract(destination.add(0.0D, player.getEyeHeight(), 0.0D));
        float yaw = (float) (Mth.atan2(look.z, look.x) * (180.0D / Math.PI)) - 90.0F;
        float pitch = (float) (-(Mth.atan2(look.y, look.horizontalDistance()) * (180.0D / Math.PI)));
        player.teleportTo(serverLevel, destination.x, destination.y, destination.z, yaw, pitch);
        // 原作通过攻击力修饰符实现 +25% 满蓄力斩击；此处直接按满蓄力伤害结算
        DamageSource source = player.damageSources().playerAttack(player);
        float damage = (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE);
        damage = EnchantmentHelper.modifyDamage(serverLevel, player.getMainHandItem(), target, source, damage);
        target.hurt(source, damage * 1.25F);
        player.setLastHurtMob(target);
        player.getCooldowns().addCooldown(this, 20);
    }
}
