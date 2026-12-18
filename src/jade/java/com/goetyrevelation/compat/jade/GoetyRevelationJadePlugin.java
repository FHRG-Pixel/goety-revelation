package com.goetyrevelation.compat.jade;

import com.goetyrevelation.block.RuneReactorBlock;
import com.goetyrevelation.block.RuneReactorBlockEntity;
import com.goetyrevelation.block.RunestoneEngravedTableBlock;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

/**
 * Jade 插件入口（原作 {@code JadePlugin}）。
 * <p>
 * {@link WailaPlugin} 的 value 必须是实际加载的 mod id（Jade 会校验），
 * 而配置键命名空间来自各 provider 的 uid 命名空间（{@code goety_revelation}），
 * 对应现成的 {@code config.jade.plugin_goety_revelation.*} 语言键。
 */
@WailaPlugin("goetyrevelation")
public class GoetyRevelationJadePlugin implements IWailaPlugin {

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(RuneReactorCoreProvider.INSTANCE, RuneReactorBlockEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(RunestoneCoreProvider.INSTANCE, RunestoneEngravedTableBlock.class);
        registration.registerBlockComponent(RuneReactorCoreProvider.INSTANCE, RuneReactorBlock.class);
    }
}
