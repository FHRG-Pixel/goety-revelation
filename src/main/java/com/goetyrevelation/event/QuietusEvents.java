package com.goetyrevelation.event;

import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.common.entities.ally.undead.skeleton.WitherSkeletonServant;
import com.Polarice3.Goety.common.entities.util.SummonCircle;
import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.effect.ModEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * 寂灭（{@code QuietusEffect}）的配套规则：
 * <ul>
 *   <li>II 级起禁止治疗（最大生命削减由效果自身的属性修饰器完成）；</li>
 *   <li>因寂灭而死亡时，在尸体位置召唤一只限时凋灵骷髅仆从（同原作）。</li>
 * </ul>
 */
@EventBusSubscriber(modid = GoetyRevelation.MOD_ID)
public final class QuietusEvents {

    /** 原作 {@code EntityExpandedContext.quietusCaster}：记录寂灭的施加者。 */
    private static final Map<LivingEntity, LivingEntity> QUIETUS_CASTERS =
            Collections.synchronizedMap(new WeakHashMap<>());

    private QuietusEvents() {
    }

    /** 记录某次寂灭由谁施加，供死亡召唤与等级进阶判定使用。 */
    public static void recordCaster(LivingEntity target, LivingEntity caster) {
        if (caster != null) {
            QUIETUS_CASTERS.put(target, caster);
        }
    }

    public static LivingEntity getCaster(LivingEntity target) {
        return QUIETUS_CASTERS.get(target);
    }

    /** II 级寂灭：禁疗。 */
    @SubscribeEvent
    public static void onHeal(LivingHealEvent event) {
        MobEffectInstance quietus = event.getEntity().getEffect(ModEffects.QUIETUS);
        if (quietus != null && quietus.getAmplifier() >= 1) {
            event.setCanceled(true);
        }
    }

    /** 寂灭致死：召唤限时凋灵骷髅仆从。 */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDeath(LivingDeathEvent event) {
        // 其它监听器已取消死亡（如天启胸甲/终末之环复活）时不应再生成仆从。
        if (event.isCanceled()) {
            return;
        }
        LivingEntity entity = event.getEntity();
        Level level = entity.level();
        if (!(level instanceof net.minecraft.server.level.ServerLevel serverLevel)) {
            return;
        }
        if (entity.getEffect(ModEffects.QUIETUS) == null) {
            return;
        }
        LivingEntity caster = QUIETUS_CASTERS.remove(entity);
        if (caster == null && event.getSource().getEntity() instanceof LivingEntity living) {
            caster = living;
        }
        // 原作：若施加者是仆从，则把真正的召唤主作为归属
        LivingEntity trueOwner = caster;
        if (caster instanceof IOwned owned) {
            trueOwner = owned.getTrueOwner();
        }
        WitherSkeletonServant servant =
                new WitherSkeletonServant(ModEntityType.WITHER_SKELETON_SERVANT.get(), level);
        servant.setPos(entity.getX(), entity.getY(), entity.getZ());
        servant.setTrueOwner(trueOwner);
        servant.setLimitedLife(6000);
        servant.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(entity.blockPosition()),
                MobSpawnType.MOB_SUMMONED, null);
        if (caster != null) {
            SummonCircle circle = new SummonCircle(level, entity.blockPosition(), servant, false, true, caster);
            level.addFreshEntity(circle);
        } else {
            level.addFreshEntity(servant);
        }
    }
}
