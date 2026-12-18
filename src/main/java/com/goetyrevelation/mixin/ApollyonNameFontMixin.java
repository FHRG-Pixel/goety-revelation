package com.goetyrevelation.mixin;

import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.FormattedCharSequence;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 阿波利昂称号文字特效：名字使用 0xAA0000 时，额外以 3x3 偏移叠加绘制，
 * 形成原作「厚描边暗红称号」的观感（简化自原作 Font/StringRenderOutput 双 mixin）。
 */
@Mixin(Font.class)
public abstract class ApollyonNameFontMixin {

    @Unique
    private static boolean revelation$drawing;

    @Inject(method = "drawInBatch(Lnet/minecraft/util/FormattedCharSequence;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;II)I",
            at = @At("TAIL"))
    private void revelation$thicken(FormattedCharSequence sequence, float x, float y, int color, boolean shadow,
                                    Matrix4f pose, MultiBufferSource buffer, Font.DisplayMode mode,
                                    int packedLight, int packedOverlay, CallbackInfoReturnable<Integer> cir) {
        if (revelation$drawing || !revelation$hasApollyonColor(sequence)) {
            return;
        }
        revelation$drawing = true;
        try {
            Font font = (Font) (Object) this;
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    if (dx == 0 && dy == 0) {
                        continue;
                    }
                    font.drawInBatch(sequence, x + dx, y + dy, 0xFFAA0000, false, pose, buffer, mode, packedLight, packedOverlay);
                }
            }
        } finally {
            revelation$drawing = false;
        }
    }

    @Unique
    private static boolean revelation$hasApollyonColor(FormattedCharSequence sequence) {
        AtomicBoolean found = new AtomicBoolean(false);
        sequence.accept((index, style, codePoint) -> {
            TextColor color = style.getColor();
            if (color != null && color.getValue() == 0xAA0000) {
                found.set(true);
                return false;
            }
            return true;
        });
        return found.get();
    }
}
