package com.goetyrevelation.compat.tetra;

import com.goetyrevelation.compat.tetra.effect.BeelzebubEffect;
import com.goetyrevelation.compat.tetra.effect.CursedBladeEffect;
import com.goetyrevelation.compat.tetra.effect.DeicideEffect;
import com.goetyrevelation.compat.tetra.effect.DoomEffect;
import com.goetyrevelation.compat.tetra.effect.FadingEffect;
import com.goetyrevelation.compat.tetra.effect.FrostInfusionEffect;
import com.goetyrevelation.compat.tetra.effect.IceBladeEffect;
import com.goetyrevelation.compat.tetra.effect.MysteriousBladeEffect;
import com.goetyrevelation.compat.tetra.effect.PositionBladeEffect;
import com.goetyrevelation.compat.tetra.effect.RulerOfNocturnalEffect;
import com.goetyrevelation.compat.tetra.effect.ShadowWalkEffect;
import com.goetyrevelation.compat.tetra.effect.VizirEffect;
import com.goetyrevelation.compat.tetra.effect.VoidEchoEffect;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Tetra 自定义效果注册入口。
 * <p>
 * 仅在安装 Tetra 时由 {@code GoetyRevelation} 调用，确保 ItemEffect.get 在数据加载前完成。
 * soul_repair 的行为通过 {@code TetraModularItemMixin} 实现，无需事件监听；
 * misc 施法属性只有客户端统计条，不在事件总线注册。
 */
public final class TetraEffects {

    private TetraEffects() {
    }

    public static void init() {
        NeoForge.EVENT_BUS.register(DeicideEffect.class);
        NeoForge.EVENT_BUS.register(FadingEffect.class);
        NeoForge.EVENT_BUS.register(MysteriousBladeEffect.class);
        NeoForge.EVENT_BUS.register(VoidEchoEffect.class);

        NeoForge.EVENT_BUS.register(CursedBladeEffect.class);
        NeoForge.EVENT_BUS.register(IceBladeEffect.class);
        NeoForge.EVENT_BUS.register(PositionBladeEffect.class);
        NeoForge.EVENT_BUS.register(ShadowWalkEffect.class);
        NeoForge.EVENT_BUS.register(RulerOfNocturnalEffect.class);
        NeoForge.EVENT_BUS.register(BeelzebubEffect.class);
        NeoForge.EVENT_BUS.register(VizirEffect.class);
        NeoForge.EVENT_BUS.register(DoomEffect.class);
        NeoForge.EVENT_BUS.register(FrostInfusionEffect.class);
    }
}
