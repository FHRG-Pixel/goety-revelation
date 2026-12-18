package com.goetyrevelation.event;

import com.Polarice3.Goety.common.entities.neutral.Wartling;
import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.item.VenomousSpiderWhipItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/**
 * 毒蛛长鞭的「唤蛛」：攻击时召唤一只疣蛛（Goety Wartling），
 * 并把玩家身上的一个负面效果转移到它身上，冷却 40 tick。
 */
@EventBusSubscriber(modid = GoetyRevelation.MOD_ID)
public final class WhipEvents {

    private static final ResourceLocation WARTLING_ID =
            ResourceLocation.fromNamespaceAndPath("goety", "wartling");
    private static final int WARTLING_LIFETICKS = 20 * 9;
    private static final int SUMMON_COOLDOWN = 40;

    @SubscribeEvent
    public static void onLivingAttack(LivingDamageEvent.Post event) {
        // 只在实际造成伤害后结算：被格挡、取消或被无敌帧丢弃的命中不应召唤疣蛛。
        if (event.getNewDamage() <= 0.0F
                || event.getEntity().isDamageSourceBlocked(event.getSource())) {
            return;
        }
        Entity source = event.getSource().getEntity();
        if (!(source instanceof Player player) || player.level().isClientSide()) {
            return;
        }
        ItemStack weapon = player.getMainHandItem();
        if (!(weapon.getItem() instanceof VenomousSpiderWhipItem)) {
            return;
        }
        if (player.getCooldowns().isOnCooldown(weapon.getItem())) {
            return;
        }
        if (summonWartling(player)) {
            player.getCooldowns().addCooldown(weapon.getItem(), SUMMON_COOLDOWN);
        }
    }

    private static boolean summonWartling(Player player) {
        if (!(player.level() instanceof ServerLevel level)) {
            return false;
        }
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(WARTLING_ID);
        if (!(type.create(level) instanceof Wartling wartling)) {
            return false;
        }
        wartling.setTrueOwner(player);
        wartling.setLimitedLife(WARTLING_LIFETICKS);
        wartling.moveTo(player.blockPosition(), player.getYRot(), player.getXRot());
        player.getActiveEffects().stream()
                .filter(effect -> effect.getEffect().value().getCategory() == MobEffectCategory.HARMFUL)
                .findFirst()
                .ifPresent(effect -> {
                    wartling.setStoredEffect(effect);
                    player.removeEffect(effect.getEffect());
                });
        wartling.finalizeSpawn(level, level.getCurrentDifficultyAt(player.blockPosition()),
                MobSpawnType.MOB_SUMMONED, null);
        level.addFreshEntity(wartling);
        level.playSound(null, player.blockPosition(), SoundEvents.EVOKER_CAST_SPELL,
                SoundSource.PLAYERS, 1.0F, 0.8F);
        return true;
    }

    private WhipEvents() {
    }
}
