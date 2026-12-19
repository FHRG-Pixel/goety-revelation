package com.goetyrevelation.client.render.ui;

import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.client.shader.CoreShaders;
import com.goetyrevelation.entity.IceHermitEntity;
import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

/**
 * 冰霜隐士专属血条 HUD。
 * <p>
 * 移植自原作 RevelationFix 的 {@code IceHermitHud}：在
 * {@link CustomizeGuiOverlayEvent.BossEventProgress} 中拦截原版 BOSS 血条，
 * 改为绘制 210×47 的冰霜边框 + 190 像素冰蓝血条 + 左下角冰晶图标，
 * 并在血量下降的瞬间叠加一层白色闪光。事件被取消后原版血条不再绘制，
 * 通过 {@code setIncrement(52)} 保留与原版一致的纵向堆叠高度，避免多条 BOSS 重叠。
 * <p>
 * 贴图 {@code ice_boss_bar.png} 的布局（210×96）：
 * <pre>
 *   (0, 0)   210×47  外框、槽体与顶部冰棱装饰
 *   (15, 49) 190×10  血条填充段
 *   (15, 62) 190×9   空槽段
 *   (0, 74)  15×15   左下角冰晶图标
 * </pre>
 */
@EventBusSubscriber(modid = GoetyRevelation.MOD_ID, value = Dist.CLIENT)
public final class IceHermitHud {

    /** 冰霜血条贴图：边框、空槽、填充段与冰晶图标都来自这一张图。 */
    private static final ResourceLocation BAR = ResourceLocation.fromNamespaceAndPath(
            "goety_revelation", "textures/ui/boss_bar/ice_hermit/ice_boss_bar.png");

    /** 满血时填充段在贴图中的横向长度（190 像素）。 */
    private static final int FILL_WIDTH = 190;
    /** 贴图尺寸（非 256×256，blit 必须显式传入，否则 UV 会按 256 采样而错位）。 */
    private static final int TEXTURE_WIDTH = 210;
    private static final int TEXTURE_HEIGHT = 96;
    /** 受击白光持续时间（毫秒），从检测到血量下降开始计时。 */
    private static final int FLASH_DURATION_MS = 220;

    /**
     * 受击闪光着色器材质（工单 C5）。
     * <p>
     * 顶点格式为 Position/UV0，UV0 直接作为血条像素坐标（x ∈ 0..190，y ∈ 0..9）传给
     * {@code bossbar_hit.fsh}，由着色器按 210×96 的贴图尺寸完成归一化采样。
     */
    private static final RenderType HIT_SHADER_TYPE = RenderType.create(
            "goety_revelation_bossbar_hit",
            DefaultVertexFormat.POSITION_TEX,
            VertexFormat.Mode.QUADS,
            4096,
            false,
            true,
            RenderType.CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(CoreShaders::getBossBarHit))
                    .setTextureState(new RenderStateShard.TextureStateShard(BAR, false, false))
                    .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                    .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST)
                    .setCullState(RenderStateShard.NO_CULL)
                    .setLightmapState(RenderStateShard.NO_LIGHTMAP)
                    .setOverlayState(RenderStateShard.NO_OVERLAY)
                    .setWriteMaskState(RenderStateShard.COLOR_WRITE)
                    .createCompositeState(false));

    /** 上一帧对应的实体 id，用于在切换 BOSS 时重置闪光状态，避免把旧血条的白光带到新血条。 */
    private static int lastBossId = Integer.MIN_VALUE;
    /** 上一帧记录的血量比例，用于判断本帧是否发生了掉血。 */
    private static float lastProgress = 1.0F;
    /** 最近一次掉血的系统时间（毫秒），0 表示当前没有闪光。 */
    private static long lastHitAt = 0L;

    /** 当前名称对应的实体 id，用于在切换 BOSS 时重新播放名称溶解动画。 */
    private static int lastNameBossId = Integer.MIN_VALUE;
    /** 名称溶解显现的起始时间（毫秒）。 */
    private static long nameAppearAt = 0L;

    private IceHermitHud() {
    }

    /**
     * 拦截原版 BOSS 血条的绘制事件。
     * <p>
     * 先按血条 UUID 找到对应实体：找到则改画冰霜血条并取消原版绘制；
     * 找不到但名称仍是“寒冰隐士”时，说明是实体已卸载后残留的同名血条，
     * 同样取消并让堆叠增量为 0，避免它在原版 {@code guiHeight/3} 上限内挤掉真实血条。
     */
    @SubscribeEvent
    public static void onBossEventProgress(CustomizeGuiOverlayEvent.BossEventProgress event) {
        Component name = event.getBossEvent().getName();
        IceHermitEntity boss = findBoss(event.getBossEvent().getId());
        if (boss == null) {
            if (isHermitBarName(name)) {
                // 实体已消失但客户端仍残留的血条：隐藏且不占用堆叠空间
                event.setCanceled(true);
                event.setIncrement(0);
            }
            return;
        }
        // 原版血条的 x 原点比贴图边框靠右 14 像素，这里左移使边框与槽体对齐
        renderBar(event.getGuiGraphics(), event.getX() - 14, event.getY(),
                event.getBossEvent().getProgress(), name, boss);
        event.setIncrement(52);
        event.setCanceled(true);
    }

    /** 名称是否与冰霜隐士实体同名（用于识别实体已卸载的残留血条）。 */
    private static boolean isHermitBarName(Component name) {
        return name.getString().equals(
                Component.translatable("entity.goety_revelation.ice_hermit").getString());
    }

    /**
     * 绘制一条完整的冰霜血条。
     *
     * @param graphics    当前帧的 GUI 绘制上下文
     * @param x           210×47 外框左上角的屏幕 X 坐标
     * @param y           210×47 外框左上角的屏幕 Y 坐标
     * @param rawProgress 事件给出的血量比例（0~1）
     * @param name        BOSS 显示名称，居中绘制在外框上方 9 像素处
     * @param boss        对应的冰霜隐士实体，用于读取 id 驱动受击闪光
     */
    private static void renderBar(GuiGraphics graphics, int x, int y, float rawProgress,
                                  Component name, IceHermitEntity boss) {
        float progress = Mth.clamp(rawProgress, 0.0F, 1.0F);
        // 用 ceil 保证血量极低时仍至少绘制 1 像素，不会出现视觉上的“空血”
        int filled = Mth.ceil(progress * FILL_WIDTH);

        // 绘制顺序：空槽 → 血量 → 边框 → 冰晶。
        // 所有 blit 都使用 9 参重载并传入真实的 210×96 贴图尺寸，避免 UV 按 256 采样错位。
        graphics.blit(BAR, x + 15, y + 17, 15, 62, FILL_WIDTH, 9, TEXTURE_WIDTH, TEXTURE_HEIGHT);
        if (filled > 0) {
            graphics.blit(BAR, x + 15, y + 17, 15, 49, filled, 10, TEXTURE_WIDTH, TEXTURE_HEIGHT);
        }
        // 边框最后绘制，盖住血条两端，形成内嵌槽体的效果
        graphics.blit(BAR, x, y, 0, 0, 210, 47, TEXTURE_WIDTH, TEXTURE_HEIGHT);
        // 冰晶图标（贴图左下角 15×15）
        graphics.blit(BAR, x + 15, y + 13, 0, 74, 15, 15, TEXTURE_WIDTH, TEXTURE_HEIGHT);

        Font font = Minecraft.getInstance().font;
        // 名称水平居中于 210 宽的外框，位于外框上方 9 像素；
        // 首次出现时走 dissolve_text 专用路径，由噪声图驱动逐渐显形（工单 C7）
        if (boss.getId() != lastNameBossId) {
            lastNameBossId = boss.getId();
            nameAppearAt = Util.getMillis();
        }
        DissolveText.draw(graphics, font, name, x + 105 - font.width(name) / 2, y - 9, 0xD8F4FF,
                true, DissolveText.appearProgress(nameAppearAt));

        renderHitFlash(graphics, x, y, progress, filled, boss);
    }

    /**
     * 血量下降时在血条填充段上叠加一层随时间淡出的白光。
     * <p>
     * 每次检测到 {@code progress} 比上一帧低 0.2% 以上就记录时间；
     * 白光透明度按剩余时间线性衰减（起始 180 / 255），持续时间 {@link #FLASH_DURATION_MS}。
     */
    private static void renderHitFlash(GuiGraphics graphics, int x, int y, float progress,
                                      int filled, IceHermitEntity boss) {
        // 切换实体时重置基准，防止旧 BOSS 的血量差被误判为受击
        if (boss.getId() != lastBossId) {
            lastBossId = boss.getId();
            lastProgress = progress;
            lastHitAt = 0L;
        }
        if (progress < lastProgress - 0.002F) {
            lastHitAt = System.currentTimeMillis();
        }
        lastProgress = progress;

        long age = System.currentTimeMillis() - lastHitAt;
        if (age < 0L || age > FLASH_DURATION_MS) {
            return;
        }
        ShaderInstance shader = CoreShaders.getBossBarHit();
        if (shader == null) {
            // 回退：移植前的冰蓝白光，保持关闭着色器时行为不变
            // 1 → 0 线性衰减，最高 180 透明度，颜色为冰蓝色 0xDFF6FF
            float alpha = 1.0F - (float) age / (float) FLASH_DURATION_MS;
            int a = (int) (alpha * 180.0F);
            int color = (a << 24) | 0xDFF6FF;
            graphics.fill(x + 15, y + 17, x + 15 + filled, y + 26, color);
            return;
        }
        // fsh 的 envelope = 1 - sin(t·π/2)：t=0 最强，t=1 完全消失
        float hitProgress = (float) age / (float) FLASH_DURATION_MS;
        Uniform progressUniform = CoreShaders.bossBarHitProgress;
        if (progressUniform != null) {
            progressUniform.set(hitProgress);
        }
        Uniform fillUniform = CoreShaders.bossBarHitFillPixels;
        if (fillUniform != null) {
            // FillPixels 在 json 中声明为 float，必须用 float 重载，否则 set(int) 会 NPE
            fillUniform.set((float) filled);
        }

        // 先冲刷已排队的空槽/填充/边框/文字，保证闪光覆盖在血条之上
        graphics.flush();
        Matrix4f matrix = graphics.pose().last().pose();
        VertexConsumer out = graphics.bufferSource().getBuffer(HIT_SHADER_TYPE);
        quad(out, matrix, x + 15, y + 17);
        graphics.flush();
    }

    /**
     * 写出血条区域的单个 quad。
     * <p>
     * UV0 不是归一化坐标，而是 {@code bossbar_hit.vsh} 所需的像素坐标：
     * 横向 0..{@link #FILL_WIDTH}（190），纵向 0..9。
     */
    private static void quad(VertexConsumer out, Matrix4f matrix, int left, int top) {
        int right = left + FILL_WIDTH;
        int bottom = top + 9;
        out.addVertex(matrix, left, top, 0.0F).setUv(0.0F, 0.0F);
        out.addVertex(matrix, left, bottom, 0.0F).setUv(0.0F, 9.0F);
        out.addVertex(matrix, right, bottom, 0.0F).setUv((float) FILL_WIDTH, 9.0F);
        out.addVertex(matrix, right, top, 0.0F).setUv((float) FILL_WIDTH, 0.0F);
    }

    /** 按血条 UUID 找到对应的存活冰霜隐士（同名血条可能有多条残留，必须精确匹配）。 */
    @Nullable
    private static IceHermitEntity findBoss(java.util.UUID barId) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null) {
            return null;
        }
        // 每帧扫 96 格并新建 AABB 太贵；按 UUID 维护缓存，每 20 帧刷新一次。
        if (BOSS_CACHE_AGE-- <= 0 || BOSS_CACHE.isEmpty()) {
            BOSS_CACHE_AGE = 20;
            BOSS_CACHE.clear();
            AABB area = new AABB(minecraft.player.blockPosition()).inflate(96.0D);
            for (IceHermitEntity hermit : minecraft.level.getEntitiesOfClass(IceHermitEntity.class, area)) {
                java.util.UUID id = hermit.getBossBarId();
                if (hermit.isAlive() && id != null) {
                    BOSS_CACHE.put(id, hermit);
                }
            }
        }
        IceHermitEntity hermit = BOSS_CACHE.get(barId);
        if (hermit != null && (!hermit.isAlive() || hermit.isRemoved())) {
            BOSS_CACHE.remove(barId);
            return null;
        }
        return hermit;
    }

    private static final java.util.Map<java.util.UUID, IceHermitEntity> BOSS_CACHE = new java.util.HashMap<>();
    private static int BOSS_CACHE_AGE = 0;
}
