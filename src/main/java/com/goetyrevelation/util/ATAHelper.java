package com.goetyrevelation.util;

import com.Polarice3.Goety.utils.CuriosFinder;
import com.goetyrevelation.item.AscensionHaloItem;
import com.goetyrevelation.item.BrokenHaloItem;
import com.goetyrevelation.item.OdamaneHaloItem;
import com.goetyrevelation.item.RevelationCurios;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.LivingEntity;

/**
 * 饰品（升天光环 / 破碎光环 / 终末之环）相关的通用判断。
 */
public final class ATAHelper {

    private ATAHelper() {
    }

    public static boolean hasHalo(LivingEntity entity) {
        return entity != null && CuriosFinder.hasCurio(entity, stack -> stack.getItem() instanceof AscensionHaloItem);
    }

    public static boolean hasBrokenHalo(LivingEntity entity) {
        return CuriosFinder.hasCurio(entity, stack -> stack.getItem() instanceof BrokenHaloItem);
    }

    /** 终末之环（原作 {@code ATAHelper2.hasOdamane}）。 */
    public static boolean hasOdamane(LivingEntity entity) {
        return entity != null && CuriosFinder.hasCurio(entity, stack -> stack.getItem() instanceof OdamaneHaloItem);
    }

    /** 永恒怀表（时间停止的另一触发饰品）。 */
    public static boolean hasEternalWatch(LivingEntity entity) {
        return entity != null && CuriosFinder.hasCurio(entity,
                stack -> stack.getItem() instanceof RevelationCurios.EternalWatchItem);
    }

    public static int halfValueCondition(boolean flag, int value) {
        return flag ? value / 2 : value;
    }

    /** 读取格式化文本中第一个非空样式颜色（原作同名工具）。 */
    public static String getFormattingName(FormattedCharSequence sequence) {
        AtomicReference<String> result = new AtomicReference<>("");
        sequence.accept((index, style, codePoint) -> {
            Optional<TextColor> color = Optional.ofNullable(style.getColor());
            color.ifPresent(c -> result.set(c.serialize()));
            return true;
        });
        return result.get();
    }
}
