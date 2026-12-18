package com.goetyrevelation.mixin;

import com.Polarice3.Goety.client.events.BossBarEvent;
import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.goetyrevelation.util.ApollyonAbilityHelper;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 阿波利昂专属 BOSS 血条（原作 BossBarEventMixin 的简化版，不依赖宇宙特效着色器）。
 */
@Mixin(BossBarEvent.class)
public class BossBarApollyonMixin {

    @Unique
    private static final ResourceLocation REVELATION_BAR = ResourceLocation.fromNamespaceAndPath(
            "goety_revelation", "textures/ui/boss_bar/apollyon/boss_bar_simple.png");

    /** 原作 {@code ApollyonBossbar.OLD_APOLLYON_NETHER}：下界用独立血条底图。 */
    @Unique
    private static final ResourceLocation REVELATION_BAR_NETHER = ResourceLocation.fromNamespaceAndPath(
            "goety_revelation", "textures/ui/boss_bar/apollyon/old/boss_bar_nether.png");

    /** 溶解转场时长（毫秒）：二阶段开始后血条从「几乎消失」逐渐显形。 */
    @Unique
    private static final long REVELATION_DISSOLVE_MS = 1200L;

    /** 上一帧是否处于二阶段，用于检测阶段切换的瞬间。 */
    @Unique
    private static boolean revelation$wasSecondPhase;
    /** 二阶段转场起始时间（毫秒）；-1 表示尚未开始。 */
    @Unique
    private static long revelation$dissolveStart = -1L;

    @Inject(method = "drawBar", at = @At("HEAD"), cancellable = true, remap = false)
    private static void revelation$drawBar(GuiGraphics graphics, int x, int y, float partialTicks,
                                           Mob mob, CallbackInfo ci) {
        if (!(mob instanceof Apostle apostle)
                || !((ApollyonAbilityHelper) apostle).allTitlesApostle_1_20_1$isApollyon()) {
            return;
        }
        ci.cancel();
        boolean secondPhase = apostle.isSecondPhase();
        if (secondPhase != revelation$wasSecondPhase) {
            revelation$wasSecondPhase = secondPhase;
            revelation$dissolveStart = secondPhase ? net.minecraft.Util.getMillis() : -1L;
        }
        float dissolve = 0.0F;
        if (secondPhase && revelation$dissolveStart > 0L) {
            float elapsed = (net.minecraft.Util.getMillis() - revelation$dissolveStart)
                    / (float) REVELATION_DISSOLVE_MS;
            dissolve = 1.0F - Math.min(1.0F, elapsed);
        }
        boolean useDissolve = dissolve > 0.001F && com.goetyrevelation.client.render.ui.DissolveBar.available();
        if (useDissolve) {
            com.goetyrevelation.client.render.ui.DissolveBar.setDissolve(dissolve);
        }
        int fill = (int) (apostle.getHealth() / apostle.getMaxHealth() * 182.0F);
        ResourceLocation barTexture = apostle.isInNether() ? REVELATION_BAR_NETHER : REVELATION_BAR;
        if (fill > 0) {
            if (useDissolve) {
                com.goetyrevelation.client.render.ui.DissolveBar.blit(graphics, x + 9, y + 4,
                        0.0F, 32.0F, fill, 8, 256, 256);
            } else {
                graphics.blit(barTexture, x + 9, y + 4, 0.0F, 32.0F, fill, 8, 256, 256);
            }
            com.goetyrevelation.client.render.ui.NetherStarBar.drawCosmicBar(graphics.pose(), graphics.bufferSource(),
                    x + 9, y + 4, fill, 8, ((ApollyonAbilityHelper) apostle).getApollyonTime());
        }
        if (useDissolve) {
            com.goetyrevelation.client.render.ui.DissolveBar.blit(graphics, x, y, 0.0F,
                    secondPhase ? 16.0F : 0.0F, 200, 16, 256, 256);
        } else {
            graphics.blit(barTexture, x, y, 0.0F, secondPhase ? 16.0F : 0.0F,
                    200, 16, 256, 256);
        }
    }
}
