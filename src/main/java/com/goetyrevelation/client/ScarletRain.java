package com.goetyrevelation.client;

import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.config.ApollyonConfig;
import com.goetyrevelation.util.ApollyonAbilityHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.jetbrains.annotations.Nullable;

/**
 * 客户端下界血雨状态。
 * <p>
 * 对应原作 {@code ClientLevelExpandedContext} 中的 {@code oRainLevel / rainLevel /
 * currentNetherApollyon}：玩家位于下界、难度非和平、且存在处于二阶段的阿波利昂时，
 * 雨量以 0.01/tick 从 0 渐入到 1；条件消失时以同样速度渐出。
 */
@EventBusSubscriber(modid = GoetyRevelation.MOD_ID, value = Dist.CLIENT)
public final class ScarletRain {

    private static final float CHANGE_PER_TICK = 0.01F;

    @Nullable
    private static Apostle currentNetherApollyon;
    private static float oRainLevel;
    private static float rainLevel;

    private ScarletRain() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        ClientLevel level = Minecraft.getInstance().level;
        oRainLevel = rainLevel;
        if (level == null) {
            currentNetherApollyon = null;
            rainLevel = 0.0F;
            return;
        }
        if (level.dimension() != Level.NETHER) {
            currentNetherApollyon = null;
            rainLevel = Math.max(0.0F, rainLevel - CHANGE_PER_TICK);
            return;
        }
        currentNetherApollyon = findSecondPhaseApollyon(level);
        boolean shouldRain = level.getDifficulty() != Difficulty.PEACEFUL && currentNetherApollyon != null;
        rainLevel = Mth.clamp(rainLevel + (shouldRain ? CHANGE_PER_TICK : -CHANGE_PER_TICK), 0.0F, 1.0F);
    }

    @Nullable
    private static Apostle findSecondPhaseApollyon(ClientLevel level) {
        for (Entity entity : level.entitiesForRendering()) {
            if (entity instanceof Apostle apostle && !apostle.isRemoved()
                    && ((ApollyonAbilityHelper) apostle).allTitlesApostle_1_20_1$isApollyon()
                    && apostle.isSecondPhase()) {
                return apostle;
            }
        }
        return null;
    }

    public static boolean isScarletRaining() {
        return ApollyonConfig.ENABLE_SCARLET_RAIN.get() && getRainLevel(1.0F) > 0.0F;
    }

    public static float getRainLevel(float partialTick) {
        return Mth.lerp(partialTick, oRainLevel, rainLevel);
    }
}
