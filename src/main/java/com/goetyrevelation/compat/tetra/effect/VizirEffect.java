package com.goetyrevelation.compat.tetra.effect;

import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.common.entities.ally.illager.raider.AllyVex;
import com.Polarice3.Goety.common.entities.projectiles.Fangs;
import com.Polarice3.Goety.common.entities.projectiles.MasterFangs;
import com.Polarice3.Goety.utils.WandUtil;
import com.goetyrevelation.util.ExtraDamageGuard;
import java.util.Optional;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.projectile.EvokerFangs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.items.modular.ModularItem;

/**
 * 维吉尔（goety_revelation.vizir）：命中时按 level% 概率在目标脚下生成尖牙，
 * 并召唤一只持续 100 tick 的恼鬼仆从（主手附魔锋利 III）。
 * <p>
 * 对应原作 1.20.1 {@code VizirEffect#onHurtEntity}。原作通过伤害源 tag=3 防止递归，
 * 1.21.1 改为过滤尖牙直接伤害源，避免尖牙再次触发本效果造成指数级召唤。
 */
public final class VizirEffect {

    public static final ItemEffect ITEM_EFFECT = ItemEffect.get("goety_revelation.vizir");

    /** 召唤只应发生一次，避免一次伤害流程中的多次事件派发重复召唤。 */
    private static boolean summoning;

    private VizirEffect() {
    }

    @SubscribeEvent
    public static void onHurtEntity(LivingDamageEvent.Pre event) {
        if (ExtraDamageGuard.isActive() || summoning) {
            return;
        }
        if (event.getEntity().isDamageSourceBlocked(event.getSource())
                || event.getNewDamage() <= 0.0F) {
            return;
        }
        // 尖牙自身造成的伤害会再次进入本效果；只要不是尖牙即可放行。
        if (event.getSource().getDirectEntity() instanceof Fangs
                || event.getSource().getDirectEntity() instanceof MasterFangs
                || event.getSource().getDirectEntity() instanceof EvokerFangs) {
            return;
        }
        if (!(event.getSource().getEntity() instanceof LivingEntity attacker)) {
            return;
        }
        LivingEntity target = event.getEntity();
        if (!(attacker.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        ItemStack stack = attacker.getMainHandItem();
        if (!(stack.getItem() instanceof ModularItem modularItem)) {
            return;
        }
        int level = modularItem.getEffectLevel(stack, ITEM_EFFECT);
        if (level <= 0 || (double) level <= Math.random() * 100.0D) {
            return;
        }
        summoning = true;
        try {
            float yaw = (float) Mth.atan2(target.getZ() - attacker.getZ(), target.getX() - attacker.getX());
            WandUtil.spawnFangs(attacker, target.getX(), target.getZ(), target.getY(),
                    target.getY() + 1.0D, yaw, 1, 3, 0);

            BlockPos blockPos = attacker.blockPosition().above();
            AllyVex vex = new AllyVex(ModEntityType.VEX_SERVANT.get(), serverLevel);
            vex.setTrueOwner(attacker);
            vex.moveTo(blockPos, 0.0F, 0.0F);
            vex.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(blockPos),
                    MobSpawnType.MOB_SUMMONED, null);
            vex.setBoundOrigin(blockPos);
            vex.setLimitedLife(100);

            ItemStack vexStack = vex.getMainHandItem();
            Optional<Holder.Reference<Enchantment>> sharpness =
                    serverLevel.registryAccess().lookup(Registries.ENCHANTMENT)
                            .flatMap(registry -> registry.get(Enchantments.SHARPNESS));
            sharpness.ifPresent(holder -> vexStack.enchant(holder, 3));
            vex.setItemSlot(EquipmentSlot.MAINHAND, vexStack);

            if (attacker instanceof ServerPlayer serverPlayer) {
                CriteriaTriggers.SUMMONED_ENTITY.trigger(serverPlayer, vex);
            }
            serverLevel.playSound(null, attacker.blockPosition(), SoundEvents.EVOKER_CAST_SPELL,
                    SoundSource.PLAYERS, 1.0F, 1.0F);
            vex.setTarget(target);
            serverLevel.addFreshEntity(vex);
        } finally {
            summoning = false;
        }
    }
}
