package com.goetyrevelation.client.post;

import com.goetyrevelation.mixin.PostChainAccessor;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.shaders.Uniform;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.PostPass;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.List;

/**
 * 单个后处理效果（工单 F1）。
 * <p>
 * 直接包装原版 {@link PostChain}，不引入 EndlessLib，也不接管 LevelRenderer 的
 * 渲染目标切换：只在 {@code RenderLevelStageEvent.Stage.AFTER_LEVEL} 阶段调用
 * {@link PostChain#process(float)}，由 {@code shaders/post/<name>.json} 自己声明
 * 输入/输出目标，最终仍写回 minecraft:main。
 * <p>
 * 链采用懒创建：第一次真正需要绘制时才编译并分配临时 target；窗口尺寸变化时
 * 调用 {@link PostChain#resize(int, int)}；创建或编译失败时把链置 null 并永久禁用，
 * 不会向调用方抛异常。
 */
public final class PostEffect implements AutoCloseable {

    private static final Logger LOGGER = LoggerFactory.getLogger("goety_revelation/PostEffect");

    /** 效果 id，同时是 {@code shaders/post/<path>.json} 的路径。 */
    private final ResourceLocation id;
    /** 是否默认启用；运行期可用 {@link #setEnabled(boolean)} 切换。 */
    private boolean enabled;
    /** 懒创建的链；创建失败后保持 null。 */
    @Nullable
    private PostChain chain;
    /** 创建失败后不再重试，避免每帧刷日志。 */
    private boolean failed;
    /** 链当前生效的尺寸，用于判断是否需要 resize。 */
    private int width = -1;
    private int height = -1;
    /** 每帧处理前的回调，用来刷新 uniform / sampler。 */
    @Nullable
    private Runnable frameUpdate;

    public PostEffect(ResourceLocation id) {
        this(id, true);
    }

    public PostEffect(ResourceLocation id, boolean enabledByDefault) {
        this.id = id;
        this.enabled = enabledByDefault;
    }

    public ResourceLocation id() {
        return id;
    }

    public boolean isEnabled() {
        return enabled && !failed;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    /** 本帧是否值得触碰 GL：关闭或创建失败时不产生任何渲染调用。 */
    public boolean isActive() {
        return isEnabled();
    }

    /**
     * 取当前窗口尺寸对应的链，必要时懒创建或 resize。
     *
     * @return 可用的链；创建失败时返回 null（已记录日志并禁用该效果）
     */
    @Nullable
    public PostChain getOrCreate(int targetWidth, int targetHeight) {
        if (!isActive()) {
            return null;
        }
        return ensureChain(targetWidth, targetHeight);
    }

    /**
     * 预先创建并编译效果链，避免首次触发时现场编译导致约 1 秒的首帧延迟（工单 P2）。
     * 只创建链，不改变启用状态。
     */
    public void prewarm(int targetWidth, int targetHeight) {
        if (!failed && targetWidth > 0 && targetHeight > 0) {
            ensureChain(targetWidth, targetHeight);
        }
    }

    /** 链已创建成功（或已确定失败），用于判断预热是否还需继续。 */
    public boolean isReady() {
        return chain != null || failed;
    }

    @Nullable
    private PostChain ensureChain(int targetWidth, int targetHeight) {
        if (failed) {
            return null;
        }
        if (chain == null) {
            Minecraft minecraft = Minecraft.getInstance();
            try {
                chain = new PostChain(minecraft.getTextureManager(), minecraft.getResourceManager(),
                        minecraft.getMainRenderTarget(), id);
                width = -1;
                height = -1;
                LOGGER.info("Created post effect {}", id);
            } catch (IOException | RuntimeException exception) {
                failed = true;
                chain = null;
                LOGGER.error("Failed to create post effect {}, it will stay disabled", id, exception);
                return null;
            }
        }
        if (width != targetWidth || height != targetHeight) {
            chain.resize(targetWidth, targetHeight);
            width = targetWidth;
            height = targetHeight;
        }
        return chain;
    }

    /** 在 AFTER_LEVEL 阶段执行一次后处理。 */
    public void process(float partialTick) {
        if (chain != null && isActive()) {
            chain.process(partialTick);
        }
    }

    /**
     * 设置每帧处理前的回调；传 null 取消。回调只在链真正存在时执行。
     */
    public void setFrameUpdate(@Nullable Runnable update) {
        this.frameUpdate = update;
    }

    /** 交给管理器在 {@link #process(float)} 之前调用。 */
    public void beforeProcess() {
        if (frameUpdate != null && chain != null && isActive()) {
            frameUpdate.run();
        }
    }

    /**
     * 更新链上同名 uniform；链尚未创建或该 pass 没有这个 uniform 时静默忽略。
     */
    public void setUniform(String name, float value) {
        if (chain != null) {
            chain.setUniform(name, value);
        }
    }

    /**
     * 设置 vec2 / vec3 / vec4 uniform。
     * <p>
     * 1.21.1 的 {@link PostChain#setUniform(String, float)} 只能写 x 分量，向量 uniform
     * 必须直接取 pass 上的 {@link Uniform} 写入，链上所有声明了该 uniform 的 pass 都会被更新；
     * 值数组长度必须与 uniform 的 count 一致。
     */
    public void setVectorUniform(String name, float... values) {
        if (chain == null) {
            return;
        }
        List<PostPass> passes = ((PostChainAccessor) chain).goetyrevelation$passes();
        for (PostPass pass : passes) {
            Uniform uniform = pass.getEffect().getUniform(name);
            if (uniform != null) {
                uniform.set(values);
            }
        }
    }

    /**
     * 给第 {@code passIndex} 个 pass 绑定自定义 sampler；链不存在或下标越界时静默忽略。
     */
    public void setSampler(int passIndex, String name, ResourceLocation texture) {
        if (chain == null) {
            return;
        }
        List<PostPass> passes = ((PostChainAccessor) chain).goetyrevelation$passes();
        if (passIndex < 0 || passIndex >= passes.size()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        passes.get(passIndex).getEffect().setSampler(name,
                () -> minecraft.getTextureManager().getTexture(texture).getId());
    }

    @Override
    public void close() {
        if (chain != null) {
            chain.close();
            chain = null;
        }
        width = -1;
        height = -1;
    }
}
