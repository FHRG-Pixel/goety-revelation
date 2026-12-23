package com.goetyrevelation.client.shader;

import com.goetyrevelation.GoetyRevelation;
import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.util.function.Function;

/**
 * 阿波利昂宇宙血条的着色器（原作 {@code NetherStarShaders}）。
 * <p>
 * 两套实现并存：
 * <ul>
 *   <li>{@code cosmic}——原作方案，fsh 逐字节取自 2.3.6，采样 10 张
 *       {@code item/stars/cosmic_0…9.png}（11 个 sampler：血条遮罩 + 10 张星辰）；</li>
 *   <li>{@code cosmic_procedural}——移植端早期的程序化星点，作为兜底：
 *       任一星辰 sprite 或 {@code cosmicuvs} uniform 解析失败时改用它，且只告警一次。</li>
 * </ul>
 * 1.21.1 用原版 {@link ShaderInstance} + {@link Uniform}，替代原作自定义的
 * NetherStarShaderInstance / ATAUniform 子系统；sampler 仍按名称绑定（与原作一致）。
 */
@EventBusSubscriber(modid = GoetyRevelation.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class NetherStarShaders {

    /** 原作 cosmic.fsh 写死的星辰数量（{@code cosmiccount = 10}）。 */
    public static final int SPRITE_COUNT = 10;

    private static final String SAMPLER_PREFIX = "CosmicSampler";
    private static final String UV_UNIFORM = "cosmicuvs";

    /** 原作实现（10 张星辰贴图）。 */
    @Nullable
    public static ShaderInstance cosmicShader;
    /** 兜底实现（程序化星点）。 */
    @Nullable
    public static ShaderInstance proceduralShader;
    @Nullable
    public static Uniforms cosmicUniforms;
    @Nullable
    public static Uniforms proceduralUniforms;

    @Nullable
    private static TextureAtlasSprite[] sprites;
    private static boolean spritesResolved;
    private static boolean warned;

    private NetherStarShaders() {
    }

    /** 单个 shader 实例的 uniform 句柄组，避免两套实现的句柄互相覆盖。 */
    public static final class Uniforms {

        public final boolean withSprites;
        /** 声明齐全时为 true；缺 uniform 说明被编译器优化掉，该 shader 不可用。 */
        public final boolean complete;
        @Nullable
        public final Uniform time;
        @Nullable
        public final Uniform yaw;
        @Nullable
        public final Uniform pitch;
        @Nullable
        public final Uniform externalScale;
        @Nullable
        public final Uniform opacity;
        @Nullable
        public final Uniform hurt;
        /** 长度 0 表示程序化版本（没有 cosmicuvs）。 */
        public final Uniform[] cosmicUVs;

        private Uniforms(ShaderInstance shader, boolean withSprites) {
            this.withSprites = withSprites;
            this.time = shader.getUniform("time");
            this.yaw = shader.getUniform("yaw");
            this.pitch = shader.getUniform("pitch");
            this.externalScale = shader.getUniform("externalScale");
            this.opacity = shader.getUniform("opacity");
            this.hurt = shader.getUniform("hurt");
            if (!withSprites) {
                this.cosmicUVs = new Uniform[0];
                this.complete = true;
                return;
            }
            Uniform[] uvs = new Uniform[SPRITE_COUNT];
            boolean ok = true;
            for (int i = 0; i < SPRITE_COUNT; i++) {
                uvs[i] = shader.getUniform(i == 0 ? UV_UNIFORM : UV_UNIFORM + i);
                ok &= uvs[i] != null;
            }
            this.cosmicUVs = uvs;
            this.complete = ok;
        }
    }

    @SubscribeEvent
    public static void onRegisterShaders(RegisterShadersEvent event) {
        try {
            event.registerShader(new ShaderInstance(event.getResourceProvider(),
                    shaderId("cosmic"), DefaultVertexFormat.BLOCK), shader -> {
                Uniforms uniforms = new Uniforms(shader, true);
                cosmicUniforms = uniforms;
                cosmicShader = uniforms.complete ? shader : null;
                if (!uniforms.complete) {
                    warnOnce("cosmic shader is missing cosmicuvs uniforms; falling back to procedural stars");
                }
            });
        } catch (IOException e) {
            // 着色器缺失不应中断客户端启动；保留 null，由血条绘制回退。
            GoetyRevelation.LOGGER.error("Failed to initialize cosmic shader; falling back to procedural stars", e);
            cosmicShader = null;
            cosmicUniforms = null;
        }
        try {
            event.registerShader(new ShaderInstance(event.getResourceProvider(),
                    shaderId("cosmic_procedural"), DefaultVertexFormat.BLOCK), shader -> {
                proceduralUniforms = new Uniforms(shader, false);
                proceduralShader = shader;
            });
        } catch (IOException e) {
            GoetyRevelation.LOGGER.error("Failed to initialize procedural cosmic shader", e);
            proceduralShader = null;
            proceduralUniforms = null;
        }
    }

    /** 选择实际使用的 uniform 组；星辰不可用时返回程序化版本（可能为 null）。 */
    @Nullable
    public static Uniforms uniformsFor(boolean withSprites) {
        if (withSprites && cosmicUniforms != null && cosmicUniforms.complete && cosmicShader != null) {
            return cosmicUniforms;
        }
        return proceduralUniforms;
    }

    /**
     * 10 张星辰 sprite 是否可用。首次调用时解析并缓存；任何一张缺失都返回 false，
     * 只告警一次，不抛异常。
     */
    public static boolean cosmicSpritesUsable() {
        if (cosmicShader == null || cosmicUniforms == null || !cosmicUniforms.complete) {
            return false;
        }
        return resolveSprites();
    }

    /**
     * 按名称绑定 10 个星辰采样器，并写入各自的 {@code cosmicuvs} 区域。
     * 1.21.1 的 {@code ShaderInstance#apply()} 会按 json 声明顺序把 sampler 上传到纹理单元。
     */
    public static void bindCosmicSamplers() {
        ShaderInstance shader = cosmicShader;
        TextureAtlasSprite[] resolved = sprites;
        Uniforms uniforms = cosmicUniforms;
        if (shader == null || resolved == null || uniforms == null) {
            return;
        }
        TextureManager manager = Minecraft.getInstance().getTextureManager();
        for (int i = 0; i < resolved.length; i++) {
            TextureAtlasSprite sprite = resolved[i];
            AbstractTexture texture = manager.getTexture(sprite.atlasLocation());
            if (texture == null) {
                // resolveSprites 已校验过；这里只做防御，跳过该张而不是抛异常。
                continue;
            }
            shader.setSampler(SAMPLER_PREFIX + i, texture.getId());
            Uniform uv = uniforms.cosmicUVs[i];
            if (uv != null) {
                uv.set(new float[]{sprite.getU0(), sprite.getV0(), sprite.getU1(), sprite.getV1()});
            }
        }
    }

    private static boolean resolveSprites() {
        if (spritesResolved) {
            return sprites != null;
        }
        spritesResolved = true;
        try {
            Function<ResourceLocation, TextureAtlasSprite> atlas =
                    Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS);
            TextureManager manager = Minecraft.getInstance().getTextureManager();
            TextureAtlasSprite[] resolved = new TextureAtlasSprite[SPRITE_COUNT];
            for (int i = 0; i < SPRITE_COUNT; i++) {
                ResourceLocation id = spriteId(i);
                TextureAtlasSprite sprite = atlas.apply(id);
                if (sprite == null || sprite.atlasLocation() == null
                        || manager.getTexture(sprite.atlasLocation()) == null) {
                    warnOnce("cosmic star sprite unavailable: " + id + "; falling back to procedural stars");
                    return false;
                }
                resolved[i] = sprite;
            }
            sprites = resolved;
            return true;
        } catch (RuntimeException e) {
            warnOnce("failed to resolve cosmic star sprites (" + e + "); falling back to procedural stars");
            return false;
        }
    }

    private static ResourceLocation spriteId(int index) {
        return ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "item/stars/cosmic_" + index);
    }

    private static ResourceLocation shaderId(String name) {
        return ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, name);
    }

    private static void warnOnce(String message) {
        if (warned) {
            return;
        }
        warned = true;
        GoetyRevelation.LOGGER.warn(message);
    }
}
