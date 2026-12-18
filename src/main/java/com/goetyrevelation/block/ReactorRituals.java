package com.goetyrevelation.block;

import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.utils.MobUtil;
import com.goetyrevelation.effect.ModEffects;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * 反应堆的十种符文组合（原作 {@code RunestoneRitualInit}）。
 * <p>
 * 组合码由四张雕刻台的核心数量组成：
 * 生机（animation）×1000 + 饥饿（hunger）×100 + 秘法（mystic）×10 + 风（wind）。
 */
public final class ReactorRituals {

    public static final int RITUAL_0 = 1111;
    public static final int RITUAL_1 = 4000;
    public static final int RITUAL_2 = 4;
    public static final int RITUAL_3 = 1003;
    public static final int RITUAL_4 = 13;
    public static final int RITUAL_5 = 103;
    public static final int RITUAL_6 = 400;
    public static final int RITUAL_7 = 202;
    public static final int RITUAL_8 = 220;
    public static final int RITUAL_9 = 3010;

    private ReactorRituals() {
    }

    public static void run(int code, ServerLevel level, RuneReactorBlockEntity reactor) {
        switch (code) {
            case RITUAL_0 -> denySpelling(level, reactor);
            case RITUAL_1 -> fertilize(level, reactor);
            case RITUAL_2 -> swirl(level, reactor);
            case RITUAL_3 -> pushFacing(level, reactor);
            case RITUAL_4 -> lift(level, reactor, 0.1D);
            case RITUAL_5 -> lift(level, reactor, -0.1D);
            case RITUAL_6 -> soulDrain(level, reactor);
            case RITUAL_7 -> velocityDamage(level, reactor);
            case RITUAL_8 -> counterspell(level, reactor);
            case RITUAL_9 -> {
            }
            default -> {
            }
        }
    }

    private static List<LivingEntity> targets(ServerLevel level, RuneReactorBlockEntity reactor) {
        AABB range = reactor.getRitualRange().inflate(0.5D);
        Player owner = reactor.getOwner();
        return level.getEntitiesOfClass(LivingEntity.class, range,
                entity -> entity.isAlive()
                        && entity != owner
                        && (owner == null || !MobUtil.areAllies(entity, owner)));
    }

    private static void denySpelling(ServerLevel level, RuneReactorBlockEntity reactor) {
        for (LivingEntity target : targets(level, reactor)) {
            target.addEffect(new MobEffectInstance(ModEffects.COUNTERSPELL, 20, 3, false, false));
        }
    }

    private static void fertilize(ServerLevel level, RuneReactorBlockEntity reactor) {
        if (reactor.getRitualTick() % (reactor.getRitualDelay() * 4) != 0) {
            return;
        }
        AABB range = reactor.getRitualRange();
        for (BlockPos pos : BlockPos.betweenClosed(
                BlockPos.containing(range.minX, range.minY, range.minZ),
                BlockPos.containing(range.maxX, range.maxY, range.maxZ))) {
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof BonemealableBlock bonemeal
                    && bonemeal.isValidBonemealTarget(level, pos, state)
                    && level.getRandom().nextInt(3) == 0) {
                bonemeal.performBonemeal(level, level.getRandom(), pos.immutable(), state);
            }
        }
    }

    private static void swirl(ServerLevel level, RuneReactorBlockEntity reactor) {
        AABB range = reactor.getRitualRange().inflate(0.5D);
        Vec3 center = range.getCenter();
        double size = range.getSize() / 3.0D;
        double reverse = reactor.getInsertItem().is(com.Polarice3.Goety.init.ModTags.Items.TOTEMS) ? -1.0D : 1.0D;
        for (Entity entity : level.getEntitiesOfClass(Entity.class, range,
                entity -> entity != reactor.getOwner() && entity.isAlive())) {
            double multiplier = entity instanceof net.minecraft.world.entity.projectile.Projectile ? 3.0D : 1.0D;
            Vec3 direction = entity.position().subtract(center);
            double distance = Math.max(0.5D, direction.length());
            Vec3 motion = direction.normalize().scale(size / distance).scale(multiplier * reverse);
            entity.hurtMarked = true;
            entity.push(motion.x, Math.max(-0.5D, Math.min(0.5D, motion.y)),
                    motion.z);
        }
    }

    private static void pushFacing(ServerLevel level, RuneReactorBlockEntity reactor) {
        BlockState state = reactor.getBlockState();
        Direction facing = state.getValue(RuneReactorBlock.FACING);
        double power = corePower(reactor.getInsertItem());
        Vec3 motion = new Vec3(facing.getStepX(), facing.getStepY(), facing.getStepZ()).scale(power * -1.0D);
        for (Entity entity : level.getEntitiesOfClass(Entity.class, reactor.getRitualRange().inflate(0.5D),
                entity -> entity != reactor.getOwner() && entity.isAlive())) {
            entity.hurtMarked = true;
            entity.push(motion.x, motion.y, motion.z);
        }
    }

    private static void lift(ServerLevel level, RuneReactorBlockEntity reactor, double base) {
        double power = corePower(reactor.getInsertItem());
        for (Entity entity : level.getEntitiesOfClass(Entity.class, reactor.getRitualRange().inflate(0.5D),
                entity -> entity.isAlive())) {
            if (entity instanceof Player player && player == reactor.getOwner() && !player.isShiftKeyDown()) {
                continue;
            }
            entity.hurtMarked = true;
            entity.push(0.0D, base * power, 0.0D);
        }
    }

    private static void soulDrain(ServerLevel level, RuneReactorBlockEntity reactor) {
        if (reactor.getRitualTick() % (reactor.getRitualDelay() * 4) != 0) {
            return;
        }
        Player owner = reactor.getOwner();
        for (LivingEntity target : targets(level, reactor)) {
            target.invulnerableTime = 0;
            if (target.hurt(level.damageSources().magic(), 1.5F)) {
                target.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 1));
                target.addEffect(new MobEffectInstance(GoetyEffects.SOUL_HUNGER, 80, 0));
                if (owner != null) {
                    owner.addEffect(new MobEffectInstance(MobEffects.SATURATION, 10, 0));
                }
            }
            target.invulnerableTime = 0;
        }
    }

    private static void velocityDamage(ServerLevel level, RuneReactorBlockEntity reactor) {
        for (LivingEntity target : targets(level, reactor)) {
            double speed = Math.sqrt(target.getDeltaMovement().x * target.getDeltaMovement().x
                    + target.getDeltaMovement().z * target.getDeltaMovement().z);
            if (speed > 0.05D) {
                target.hurt(level.damageSources().magic(), (float) Math.max(1.0D, speed / 0.0623D));
            }
        }
    }

    private static void counterspell(ServerLevel level, RuneReactorBlockEntity reactor) {
        for (LivingEntity target : targets(level, reactor)) {
            target.addEffect(new MobEffectInstance(ModEffects.COUNTERSPELL, 100, 3, false, false));
        }
    }

    private static double corePower(ItemStack stack) {
        if (stack.is(ModItems.TOTEM_OF_ROOTS.get())) {
            return 0.5D;
        }
        if (stack.is(ModItems.TOTEM_OF_SOULS.get())) {
            return 1.0D;
        }
        if (stack.is(ModItems.SOUL_TRANSFER.get())) {
            return 2.0D;
        }
        return 0.0D;
    }
}
