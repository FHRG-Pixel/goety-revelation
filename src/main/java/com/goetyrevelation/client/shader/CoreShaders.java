package com.goetyrevelation.client.shader;

import com.goetyrevelation.GoetyRevelation;
import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Map;
import java.util.function.Consumer;

/**
 * 核心着色器注册表（工单 S0）。
 * <p>
 * 七个 core shader 在 {@link RegisterShadersEvent} 中注册；任何一项失败都只把对应句柄
 * 置 null 并记录日志，绝不抛出异常。渲染器在使用前必须判空并回退到移植前的实现，
 * 从而保证关闭着色器时行为与旧版一致。
 * <p>
 * 全局开关：JVM 参数 {@code -Dgoetyrevelation.shaders=false} 可在不删资源的情况下整体禁用。
 */
@EventBusSubscriber(modid = GoetyRevelation.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class CoreShaders {

    private static final Logger LOGGER = LoggerFactory.getLogger("goety_revelation/CoreShaders");

    /** 全局开关：关闭后所有 getter 返回 null，渲染器自动走旧路径。 */
    private static final boolean GLOBAL_ENABLED =
            Boolean.parseBoolean(System.getProperty("goetyrevelation.shaders", "true"));

    /** 供 C6/C7 使用的无缝噪声图，由 tools/gen_noise.ps1 生成。 */
    public static final ResourceLocation NOISE_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            GoetyRevelation.DATA_NAMESPACE, "textures/ui/noise.png");

    public static ShaderInstance hermitIceBeam;
    public static ShaderInstance hermitIceBeamWarning;
    public static ShaderInstance quietusBeam;
    public static ShaderInstance lightBeaconBeam;
    public static ShaderInstance bossBarHit;
    public static ShaderInstance dissolve2d;
    public static ShaderInstance dissolveText;

    public static Uniform quietusBeamLength;
    public static Uniform quietusBeamProgress;
    public static Uniform quietusBeamSeed;
    public static Uniform quietusBeamMat;

    public static Uniform bossBarHitProgress;
    public static Uniform bossBarHitFillPixels;

    public static Uniform dissolve2dAmount;
    public static Uniform dissolveTextAmount;
    public static Uniform dissolveTextTime;

    /** 每个着色器必须能取到的 uniform，注册后逐项校验并写日志。 */
    private static final Map<String, String[]> REQUIRED_UNIFORMS = Map.of(
            "quietus_beam", new String[]{"BeamLength", "Progress", "Seed", "BeamMat"},
            "bossbar_hit", new String[]{"HitProgress", "FillPixels"},
            "dissolve_2d", new String[]{"Dissolve"},
            "dissolve_text", new String[]{"Dissolve"});

    private CoreShaders() {
    }

    public static boolean enabled() {
        return GLOBAL_ENABLED;
    }

    public static ShaderInstance getHermitIceBeam() {
        return GLOBAL_ENABLED ? hermitIceBeam : null;
    }

    public static ShaderInstance getHermitIceBeamWarning() {
        return GLOBAL_ENABLED ? hermitIceBeamWarning : null;
    }

    public static ShaderInstance getQuietusBeam() {
        return GLOBAL_ENABLED ? quietusBeam : null;
    }

    public static ShaderInstance getLightBeaconBeam() {
        return GLOBAL_ENABLED ? lightBeaconBeam : null;
    }

    public static ShaderInstance getBossBarHit() {
        return GLOBAL_ENABLED ? bossBarHit : null;
    }

    public static ShaderInstance getDissolve2d() {
        return GLOBAL_ENABLED ? dissolve2d : null;
    }

    public static ShaderInstance getDissolveText() {
        return GLOBAL_ENABLED ? dissolveText : null;
    }

    @SubscribeEvent
    public static void onRegisterShaders(RegisterShadersEvent event) {
        if (!GLOBAL_ENABLED) {
            // 关闭时不构造任何 ShaderInstance，避免无谓的编译与显存占用
            LOGGER.info("Core shaders disabled by -Dgoetyrevelation.shaders=false");
            return;
        }
        register(event, "hermit_ice_beam", DefaultVertexFormat.POSITION_TEX_COLOR, shader -> hermitIceBeam = shader);
        register(event, "hermit_ice_beam_warning", DefaultVertexFormat.POSITION_TEX_COLOR,
                shader -> hermitIceBeamWarning = shader);
        register(event, "quietus_beam", DefaultVertexFormat.POSITION_COLOR_NORMAL, shader -> {
            quietusBeam = shader;
            quietusBeamLength = shader.getUniform("BeamLength");
            quietusBeamProgress = shader.getUniform("Progress");
            quietusBeamSeed = shader.getUniform("Seed");
            quietusBeamMat = shader.getUniform("BeamMat");
        });
        // 顶点属性必须与使用该着色器的 RenderType 顶点格式一致，否则属性槽位错位：
        // 拖尾 RenderType 使用 POSITION_COLOR_TEX_LIGHTMAP（Position/Color/UV0/UV2），
        // 若这里按 POSITION_TEX_COLOR 构造，Color 与 UV0 会被绑定到对方的槽位上。
        register(event, "rendertype_light_beacon_beam", DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP,
                shader -> lightBeaconBeam = shader);
        register(event, "bossbar_hit", DefaultVertexFormat.POSITION_TEX, shader -> {
            bossBarHit = shader;
            bossBarHitProgress = shader.getUniform("HitProgress");
            bossBarHitFillPixels = shader.getUniform("FillPixels");
        });
        register(event, "dissolve_2d", DefaultVertexFormat.POSITION_TEX, shader -> {
            dissolve2d = shader;
            dissolve2dAmount = shader.getUniform("Dissolve");
        });
        register(event, "dissolve_text", DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP, shader -> {
            dissolveText = shader;
            dissolveTextAmount = shader.getUniform("Dissolve");
            dissolveTextTime = shader.getUniform("_ProgramTime");
        });
    }

    /**
     * 注册单个 shader。构造失败（资源缺失 / 编译失败）只记录日志并保持句柄为 null，
     * 绝不让异常冒泡到事件总线导致客户端崩溃。
     */
    private static void register(RegisterShadersEvent event, String name, VertexFormat format,
                                 Consumer<ShaderInstance> onLoaded) {
        ResourceLocation location = ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, name);
        try {
            event.registerShader(new ShaderInstance(event.getResourceProvider(), location, format), shader -> {
                try {
                    onLoaded.accept(shader);
                    LOGGER.info("Registered core shader {}{}", location, describeUniforms(location, shader));
                } catch (RuntimeException exception) {
                    LOGGER.error("Failed to bind uniforms for shader {}, renderer will fall back", location, exception);
                }
            });
        } catch (IOException exception) {
            LOGGER.error("Failed to load core shader {}, renderer will fall back", location, exception);
        } catch (RuntimeException exception) {
            LOGGER.error("Unexpected error registering core shader {}, renderer will fall back", location, exception);
        }
    }

    /** 校验并汇总该着色器声明的 uniform，供客户端日志验收。 */
    private static String describeUniforms(ResourceLocation location, ShaderInstance shader) {
        String[] required = REQUIRED_UNIFORMS.get(location.getPath());
        if (required == null) {
            return "";
        }
        int found = 0;
        for (String name : required) {
            if (shader.getUniform(name) != null) {
                found++;
            } else {
                LOGGER.warn("Shader {} is missing uniform {}", location, name);
            }
        }
        return " (" + found + "/" + required.length + " uniforms)";
    }
}
