package com.goetyrevelation.compat.tetra.effect;

import com.goetyrevelation.attribute.ModAttributes;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.IStatGetter;
import se.mickelus.tetra.gui.stats.getter.ITooltipGetter;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatGetterAttribute;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

/**
 * 施法相关属性的 Tetra 统计条（原作 {@code MiscSpellAttributeEffect}）：
 * 聚晶冷却缩减、巫法强度乘数、巫法强度、施法时间。
 * <p>
 * 该类只被客户端 {@code TetraClientEffects} 调用，服务端不会加载，
 * 因此可以安全地引用 Tetra 客户端统计条 API。
 */
public final class MiscSpellAttributeEffect {

    private MiscSpellAttributeEffect() {
    }

    public static void init() {
        createPercentAttributeBar(ModAttributes.SPELL_COOLDOWN.get(), "spell_cooldown");
        createPercentAttributeBar(ModAttributes.SPELL_POWER_MULTIPLIER.get(), "spell_power_multiplier");
        createPercentAttributeBar(ModAttributes.SPELL_POWER.get(), "spell_power");
        createPercentAttributeBar(ModAttributes.CAST_DURATION.get(), "cast_duration");
    }

    private static void createPercentAttributeBar(Attribute attribute, String languageKey) {
        try {
            PercentStatGetter getter = new PercentStatGetter(attribute);
            GuiStatBar bar = new GuiStatBar(0, 0, 59, attribute.getDescriptionId(), 0.0, 100.0, false,
                    getter, LabelGetterBasic.decimalLabel, new TooltipGetterSimpleAttribute(attribute, languageKey));
            WorkbenchStatsGui.addBar(bar);
            HoloStatsGui.addBar(bar);
        } catch (Throwable ignored) {
            // 与现有客户端统计条保持一致：Tetra 界面异常不应影响游戏
        }
    }

    /** 把属性值放大 100 倍用于百分比展示（原作 {@code HundredMultiStatGetterAttribute}）。 */
    private static final class PercentStatGetter extends StatGetterAttribute {
        private PercentStatGetter(Attribute attribute) {
            super(attribute, true);
        }

        @Override
        public double getValue(Player player, ItemStack itemStack) {
            return super.getValue(player, itemStack) * 100.0;
        }

        @Override
        public double getValue(Player player, ItemStack itemStack, String slot) {
            return super.getValue(player, itemStack, slot) * 100.0;
        }

        @Override
        public double getValue(Player player, ItemStack itemStack, String slot, String improvement) {
            return super.getValue(player, itemStack, slot, improvement) * 100.0;
        }
    }

    private static final class TooltipGetterSimpleAttribute implements ITooltipGetter {
        private final PercentStatGetter levelGetter;
        private final String languageKey;

        private TooltipGetterSimpleAttribute(Attribute attribute, String languageKey) {
            this.levelGetter = new PercentStatGetter(attribute);
            this.languageKey = languageKey;
        }

        @Override
        public String getTooltipBase(Player player, ItemStack itemStack) {
            String level = String.format("%.0f%%", levelGetter.getValue(player, itemStack));
            return I18n.get("goety_revelation.effect." + languageKey + ".tooltip", level);
        }

        @Override
        public boolean hasExtendedTooltip(Player player, ItemStack itemStack) {
            return false;
        }

        @Override
        public String getTooltipExtension(Player player, ItemStack itemStack) {
            return "";
        }
    }
}
