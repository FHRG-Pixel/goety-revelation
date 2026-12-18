package com.goetyrevelation.client.render;

import com.goetyrevelation.config.ClientConfig;
import net.minecraft.resources.ResourceLocation;

import java.time.LocalDate;

/**
 * 亚波伦本体贴图选择（对应原作 {@code revelationfix} 的 {@code ApostleRendererMixin#getTextureLocation0}）。
 * <p>
 * 优先级：manba 日 → 下界版（配置开启时）→ 主世界版；二阶段换第二套。
 * 发光层始终跟随基础贴图，把 {@code .png} 换成 {@code _glow.png}。
 */
public final class ApostleTextures {

    private static final ResourceLocation OVERWORLD = texture("goety_revelation", "apollyon.png");
    private static final ResourceLocation OVERWORLD_SECOND = texture("goety_revelation", "apollyon_second.png");
    private static final ResourceLocation NETHER = texture("goety_revelation", "apollyon_nether.png");
    private static final ResourceLocation NETHER_SECOND = texture("goety_revelation", "apollyon_nether_second.png");
    private static final ResourceLocation MANBA = texture("goety_revelation", "manba_apollyon.png");
    private static final ResourceLocation MANBA_SECOND = texture("goety_revelation", "manba_apollyon_second.png");

    private static final ResourceLocation OVERWORLD_GLOW = texture("goety_revelation", "apollyon_glow.png");
    private static final ResourceLocation OVERWORLD_SECOND_GLOW = texture("goety_revelation", "apollyon_second_glow.png");
    private static final ResourceLocation NETHER_GLOW = texture("goety_revelation", "apollyon_nether_glow.png");
    private static final ResourceLocation NETHER_SECOND_GLOW = texture("goety_revelation", "apollyon_nether_second_glow.png");
    private static final ResourceLocation MANBA_GLOW = texture("goety_revelation", "manba_apollyon_glow.png");
    private static final ResourceLocation MANBA_SECOND_GLOW = texture("goety_revelation", "manba_apollyon_second_glow.png");

    /** 缓存的 manba 日判定，避免每帧 LocalDate.now()。 */
    private static long lastManbaCheck;
    private static boolean manbaCached;

    private ApostleTextures() {
    }

    private static ResourceLocation texture(String namespace, String name) {
        return ResourceLocation.fromNamespaceAndPath(namespace, "textures/entity/apollyon/" + name);
    }

    /** 原作 {@code SafeClass.manbaDay()}：8 月 14 日至 8 月 24 日。 */
    public static boolean manbaDay() {
        long now = System.currentTimeMillis();
        if (now - lastManbaCheck > 60_000L) {
            lastManbaCheck = now;
            LocalDate today = LocalDate.now();
            int yearDay = today.getMonthValue() * 100 + today.getDayOfMonth();
            manbaCached = yearDay >= 814 && yearDay <= 824;
        }
        return manbaCached;
    }

    public static boolean newNetherTextureEnabled() {
        try {
            return ClientConfig.ENABLE_NEW_NETHER_APOLLYON_TEXTURE.get();
        } catch (Exception ignored) {
            return true;
        }
    }

    public static ResourceLocation base(boolean secondPhase, boolean inNether) {
        if (manbaDay()) {
            return secondPhase ? MANBA_SECOND : MANBA;
        }
        if (inNether && newNetherTextureEnabled()) {
            return secondPhase ? NETHER_SECOND : NETHER;
        }
        return secondPhase ? OVERWORLD_SECOND : OVERWORLD;
    }

    public static ResourceLocation glow(boolean secondPhase, boolean inNether) {
        if (manbaDay()) {
            return secondPhase ? MANBA_SECOND_GLOW : MANBA_GLOW;
        }
        if (inNether && newNetherTextureEnabled()) {
            return secondPhase ? NETHER_SECOND_GLOW : NETHER_GLOW;
        }
        return secondPhase ? OVERWORLD_SECOND_GLOW : OVERWORLD_GLOW;
    }
}
