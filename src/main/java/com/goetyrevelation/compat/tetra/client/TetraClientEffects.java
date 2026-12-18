package com.goetyrevelation.compat.tetra.client;

import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.compat.tetra.effect.BeelzebubEffect;
import com.goetyrevelation.compat.tetra.effect.CursedBladeEffect;
import com.goetyrevelation.compat.tetra.effect.DeicideEffect;
import com.goetyrevelation.compat.tetra.effect.DoomEffect;
import com.goetyrevelation.compat.tetra.effect.FadingEffect;
import com.goetyrevelation.compat.tetra.effect.FrostInfusionEffect;
import com.goetyrevelation.compat.tetra.effect.IceBladeEffect;
import com.goetyrevelation.compat.tetra.effect.MiscSpellAttributeEffect;
import com.goetyrevelation.compat.tetra.effect.MysteriousBladeEffect;
import com.goetyrevelation.compat.tetra.effect.PositionBladeEffect;
import com.goetyrevelation.compat.tetra.effect.RulerOfNocturnalEffect;
import com.goetyrevelation.compat.tetra.effect.ShadowWalkEffect;
import com.goetyrevelation.compat.tetra.effect.SoulRepairEffect;
import com.goetyrevelation.compat.tetra.effect.VizirEffect;
import com.goetyrevelation.compat.tetra.effect.VoidEchoEffect;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.IStatGetter;
import se.mickelus.tetra.gui.stats.getter.ITooltipGetter;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectEfficiency;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

/**
 * Tetra 自定义效果的客户端统计条与 tooltip 展示层。
 * <p>
 * 对应原作 1.20.1 各效果类的 {@code @OnlyIn(Dist.CLIENT) init()}：
 * 弑神 / 流逝 / 神秘之刃 / 虚空回响 / 灵魂修复，以及诅咒利刃、寒芒、蛛毒侵蚀、
 * 融身入影、暗夜主宰、别西卜、维吉尔、末日、沁冰与施法属性，
 * 各自向工作台与全息统计面板注册 {@link GuiStatBar}。
 * <p>
 * 仅在装有 Tetra 且处于客户端时由 {@code GoetyRevelation} 注册的客户端 tick 监听触发；
 * 服务端与未装 Tetra 的环境不会加载本类，因此不会触碰 Tetra API。
 */
public final class TetraClientEffects {

    /** 原作 {@code ServerConfig.tetra_maxFadingEffectDecrease} 默认值。 */
    private static final double MAX_FADING_DECREASE = 0.99999;

    private static boolean initialized;

    private TetraClientEffects() {
    }

    /**
     * 客户端首个字体就绪的 tick 注册统计条（{@code GuiString} 构造期需要 {@code Minecraft#font}）。
     */
    public static void onClientTick(ClientTickEvent.Post event) {
        if (initialized) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null || minecraft.font == null) {
            return;
        }
        initialized = true;
        try {
            init();
        } catch (Throwable throwable) {
            GoetyRevelation.LOGGER.error("Failed to register Tetra effect stat bars", throwable);
        }
    }

    private static void init() {
        IStatGetter deicideLevel = levelGetter(DeicideEffect.ITEM_EFFECT);
        addBar(new GuiStatBar(0, 0, 59, "goety_revelation.effect.deicide.name", 0.0, 100.0, false,
                deicideLevel, LabelGetterBasic.decimalLabel,
                tooltip(null, (player, stack) -> I18n.get("goety_revelation.effect.deicide.tooltip",
                        noDecimal(deicideLevel.getValue(player, stack))))));

        IStatGetter fadingLevel = levelGetter(FadingEffect.ITEM_EFFECT);
        IStatGetter fadingTrigger = new MultipliedStatGetter(levelGetter(FadingEffect.ITEM_EFFECT), 3.0);
        addBar(new GuiStatBar(0, 0, 59, "goety_revelation.effect.fading.name", 0.0, 100.0, false,
                fadingLevel, LabelGetterBasic.decimalLabel,
                tooltip(null, (player, stack) -> I18n.get("goety_revelation.effect.fading.tooltip",
                        noDecimal(fadingLevel.getValue(player, stack)),
                        noDecimal(MAX_FADING_DECREASE * 100.0),
                        noDecimal(fadingTrigger.getValue(player, stack))))));

        IStatGetter bladeLevel = levelGetter(MysteriousBladeEffect.ITEM_EFFECT);
        addBar(new GuiStatBar(0, 0, 59, "goety_revelation.effect.mysterious_blade.name", 0.0, 100.0, false,
                bladeLevel, LabelGetterBasic.decimalLabel,
                tooltip(null, (player, stack) -> {
                    String level = noDecimal(bladeLevel.getValue(player, stack));
                    return I18n.get("goety_revelation.effect.mysterious_blade.tooltip", level, level);
                })));

        IStatGetter voidLevel = levelGetter(VoidEchoEffect.ITEM_EFFECT);
        IStatGetter voidEfficiency = efficiencyGetter(VoidEchoEffect.ITEM_EFFECT);
        addBar(new GuiStatBar(0, 0, 59, "goety_revelation.effect.void_echo.name", 0.0, 5.0, false,
                voidLevel, LabelGetterBasic.decimalLabel,
                tooltip("goety_revelation.effect.void_echo.tooltip_extended",
                        (player, stack) -> I18n.get("goety_revelation.effect.void_echo.tooltip",
                                noDecimal(voidEfficiency.getValue(player, stack)),
                                noDecimal(voidLevel.getValue(player, stack))))));

        IStatGetter repairLevel = levelGetter(SoulRepairEffect.ITEM_EFFECT);
        addBar(new GuiStatBar(0, 0, 59, "goety_revelation.effect.soul_repair.name", 0.0, 10.0, false,
                repairLevel, LabelGetterBasic.integerLabel,
                tooltip(null, (player, stack) -> I18n.get("goety_revelation.effect.soul_repair.tooltip",
                        noDecimal(repairLevel.getValue(player, stack))))));

        IStatGetter cursedLevel = levelGetter(CursedBladeEffect.ITEM_EFFECT);
        IStatGetter cursedEfficiency = efficiencyGetter(CursedBladeEffect.ITEM_EFFECT);
        addBar(new GuiStatBar(0, 0, 59, "goety_revelation.effect.cursed_blade.name", 0.0, 100.0, false,
                cursedLevel, LabelGetterBasic.decimalLabel,
                tooltip("goety_revelation.effect.cursed_blade.tooltip_extended",
                        (player, stack) -> I18n.get("goety_revelation.effect.cursed_blade.tooltip",
                                percent(cursedLevel, player, stack),
                                noDecimal(cursedEfficiency.getValue(player, stack))))));

        IStatGetter iceLevel = levelGetter(IceBladeEffect.ITEM_EFFECT);
        IStatGetter iceEfficiency = efficiencyGetter(IceBladeEffect.ITEM_EFFECT);
        addBar(new GuiStatBar(0, 0, 59, "goety_revelation.effect.ice_blade.name", 0.0, 100.0, false,
                iceLevel, LabelGetterBasic.decimalLabel,
                tooltip("goety_revelation.effect.ice_blade.tooltip_extended",
                        (player, stack) -> I18n.get("goety_revelation.effect.ice_blade.tooltip",
                                percent(iceLevel, player, stack),
                                noDecimal(iceEfficiency.getValue(player, stack)),
                                percent(iceLevel.getValue(player, stack) * 0.05D),
                                noDecimal(iceEfficiency.getValue(player, stack))))));

        IStatGetter positionLevel = levelGetter(PositionBladeEffect.ITEM_EFFECT);
        IStatGetter positionEfficiency = efficiencyGetter(PositionBladeEffect.ITEM_EFFECT);
        addBar(new GuiStatBar(0, 0, 59, "goety_revelation.effect.position_blade.name", 0.0, 100.0, false,
                positionLevel, LabelGetterBasic.decimalLabel,
                tooltip(null, (player, stack) -> I18n.get("goety_revelation.effect.position_blade.tooltip",
                        percent(positionLevel, player, stack),
                        integer(positionEfficiency.getValue(player, stack)),
                        integer(positionEfficiency.getValue(player, stack) * 3.0D)))));

        IStatGetter shadowLevel = levelGetter(ShadowWalkEffect.ITEM_EFFECT);
        IStatGetter shadowEfficiency = efficiencyGetter(ShadowWalkEffect.ITEM_EFFECT);
        addBar(new GuiStatBar(0, 0, 59, "goety_revelation.effect.shadow_walk.name", 0.0, 100.0, false,
                shadowLevel, LabelGetterBasic.decimalLabel,
                tooltip("goety_revelation.effect.shadow_walk.tooltip_extended",
                        (player, stack) -> I18n.get("goety_revelation.effect.shadow_walk.tooltip",
                                percent(shadowLevel, player, stack),
                                noDecimal(shadowEfficiency.getValue(player, stack))))));

        IStatGetter nocturnalLevel = levelGetter(RulerOfNocturnalEffect.ITEM_EFFECT);
        addBar(new GuiStatBar(0, 0, 59, "goety_revelation.effect.ruler_of_nocturnal.name", 0.0, 1.0, false,
                nocturnalLevel, LabelGetterBasic.noLabel,
                tooltip(null, (player, stack) -> I18n.get("goety_revelation.effect.ruler_of_nocturnal.tooltip"))));

        IStatGetter beelzebubLevel = levelGetter(BeelzebubEffect.ITEM_EFFECT);
        IStatGetter beelzebubEfficiency = efficiencyGetter(BeelzebubEffect.ITEM_EFFECT);
        addBar(new GuiStatBar(0, 0, 59, "goety_revelation.effect.beelzebub.name", 0.0, 100.0, false,
                beelzebubLevel, LabelGetterBasic.decimalLabel,
                tooltip(null, (player, stack) -> I18n.get("goety_revelation.effect.beelzebub.tooltip",
                        percent(beelzebubLevel, player, stack),
                        noDecimal(beelzebubEfficiency.getValue(player, stack)),
                        noDecimal(beelzebubEfficiency.getValue(player, stack))))));

        IStatGetter vizirLevel = levelGetter(VizirEffect.ITEM_EFFECT);
        addBar(new GuiStatBar(0, 0, 59, "goety_revelation.effect.vizir.name", 0.0, 100.0, false,
                vizirLevel, LabelGetterBasic.percentageLabel,
                tooltip(null, (player, stack) -> I18n.get("goety_revelation.effect.vizir.tooltip",
                        String.format("%.1f", vizirLevel.getValue(player, stack))))));

        IStatGetter doomLevel = levelGetter(DoomEffect.ITEM_EFFECT);
        addBar(new GuiStatBar(0, 0, 59, "goety_revelation.effect.doom.name", 0.0, 100.0, false,
                doomLevel, LabelGetterBasic.decimalLabel,
                tooltip(null, (player, stack) -> I18n.get("goety_revelation.effect.doom.tooltip",
                        noDecimal(doomLevel.getValue(player, stack))))));

        IStatGetter frostLevel = levelGetter(FrostInfusionEffect.ITEM_EFFECT);
        addBar(new GuiStatBar(0, 0, 59, "goety_revelation.effect.frost_infusion.name", 0.0, 100.0, false,
                frostLevel, LabelGetterBasic.decimalLabel,
                tooltip("goety_revelation.effect.frost_infusion.tooltip_extended",
                        (player, stack) -> I18n.get("goety_revelation.effect.frost_infusion.tooltip",
                                percent(frostLevel, player, stack)))));

        MiscSpellAttributeEffect.init();
    }

    private static String percent(IStatGetter getter, Player player, ItemStack stack) {
        return percent(getter.getValue(player, stack));
    }

    private static String percent(double value) {
        return noDecimal(value) + "%";
    }

    private static String integer(double value) {
        return String.format("%d", (int) value);
    }

    private static void addBar(GuiStatBar bar) {
        WorkbenchStatsGui.addBar(bar);
        HoloStatsGui.addBar(bar);
    }

    private static IStatGetter levelGetter(ItemEffect effect) {
        return new StatGetterEffectLevel(effect, 1.0, 0.0);
    }

    private static IStatGetter efficiencyGetter(ItemEffect effect) {
        return new StatGetterEffectEfficiency(effect, 1.0, 0.0);
    }

    private static ITooltipGetter tooltip(String extendedKey, TooltipText text) {
        return new ITooltipGetter() {
            @Override
            public String getTooltipBase(Player player, ItemStack itemStack) {
                return text.create(player, itemStack);
            }

            @Override
            public boolean hasExtendedTooltip(Player player, ItemStack itemStack) {
                return extendedKey != null;
            }

            @Override
            public String getTooltipExtension(Player player, ItemStack itemStack) {
                return extendedKey == null ? "" : I18n.get(extendedKey);
            }
        };
    }

    private static String noDecimal(double value) {
        return String.format("%.0f", value);
    }

    @FunctionalInterface
    private interface TooltipText {
        String create(Player player, ItemStack itemStack);
    }

    /** 效果等级的倍数，用于流逝的「触发概率」显示（原作 {@code MultiStatGetterEffectLevel}）。 */
    private static final class MultipliedStatGetter implements IStatGetter {
        private final IStatGetter parent;
        private final double multiplier;

        private MultipliedStatGetter(IStatGetter parent, double multiplier) {
            this.parent = parent;
            this.multiplier = multiplier;
        }

        @Override
        public double getValue(Player player, ItemStack itemStack) {
            return parent.getValue(player, itemStack) * multiplier;
        }

        @Override
        public double getValue(Player player, ItemStack itemStack, String slot) {
            return parent.getValue(player, itemStack, slot) * multiplier;
        }

        @Override
        public double getValue(Player player, ItemStack itemStack, String slot, String improvement) {
            return parent.getValue(player, itemStack, slot, improvement) * multiplier;
        }
    }
}
