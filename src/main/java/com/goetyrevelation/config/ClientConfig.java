package com.goetyrevelation.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * 客户端配置（对应原作 revelationfix 的 {@code ClientConfig}）。
 */
public final class ClientConfig {

    public static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    public static final ModConfigSpec SPEC;

    /** 阿波利昂在下界时是否使用下界版（新）贴图。 */
    public static final ModConfigSpec.ConfigValue<Boolean> ENABLE_NEW_NETHER_APOLLYON_TEXTURE;

    static {
        ENABLE_NEW_NETHER_APOLLYON_TEXTURE = BUILDER
                .comment("Use the new nether Apollyon texture set while Apollyon is in the Nether, Default: true")
                .define("enable_new_nether_apollyon_texture", true);
        SPEC = BUILDER.build();
    }

    private ClientConfig() {
    }
}
