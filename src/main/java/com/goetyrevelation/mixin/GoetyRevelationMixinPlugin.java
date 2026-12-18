package com.goetyrevelation.mixin;

import java.util.List;
import java.util.Set;
import net.neoforged.fml.loading.FMLLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * Mixin 配置插件：Tetra / EpicFight / Patchouli 兼容 Mixin 仅在安装对应 mod 时应用。
 * <p>
 * 未安装时直接跳过相应包下的 Mixin，避免目标类缺失导致启动失败。
 */
public class GoetyRevelationMixinPlugin implements IMixinConfigPlugin {

    private static final String TETRA_MIXIN_PACKAGE = "com.goetyrevelation.mixin.tetra.";
    private static final String EPICFIGHT_MIXIN_PACKAGE = "com.goetyrevelation.mixin.epicfight.";
    private static final String PATCHOULI_MIXIN_PACKAGE = "com.goetyrevelation.mixin.patchouli.";

    private boolean tetraLoaded;
    private boolean epicFightLoaded;
    private boolean patchouliLoaded;

    @Override
    public void onLoad(String mixinPackage) {
        try {
            tetraLoaded = FMLLoader.getLoadingModList().getModFileById("tetra") != null;
        } catch (Throwable ignored) {
            tetraLoaded = false;
        }
        try {
            epicFightLoaded = FMLLoader.getLoadingModList().getModFileById("epicfight") != null;
        } catch (Throwable ignored) {
            epicFightLoaded = false;
        }
        try {
            patchouliLoaded = FMLLoader.getLoadingModList().getModFileById("patchouli") != null;
        } catch (Throwable ignored) {
            patchouliLoaded = false;
        }
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (mixinClassName.startsWith(TETRA_MIXIN_PACKAGE)) {
            return tetraLoaded;
        }
        if (mixinClassName.startsWith(EPICFIGHT_MIXIN_PACKAGE)) {
            return epicFightLoaded;
        }
        if (mixinClassName.startsWith(PATCHOULI_MIXIN_PACKAGE)) {
            return patchouliLoaded;
        }
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
