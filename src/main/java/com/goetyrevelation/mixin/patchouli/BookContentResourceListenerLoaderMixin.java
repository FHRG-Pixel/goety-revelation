package com.goetyrevelation.mixin.patchouli;

import com.google.gson.JsonElement;
import com.goetyrevelation.compat.patchouli.BrewPatchouliPages;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vazkii.patchouli.client.book.BookContentLoader;
import vazkii.patchouli.client.book.BookContentResourceListenerLoader;
import vazkii.patchouli.common.book.Book;

/**
 * 对应原作 {@code BookContentResourceListenerLoaderMixin}：
 * 在 Patchouli 读取书页 JSON 时记录来源路径，并在构造 {@code LoadResult} 前注入本模组的酿造催化剂页。
 * <p>
 * 仅在装有 Patchouli 时由 {@code GoetyRevelationMixinPlugin} 应用；
 * 注入点均为 {@code require = 0}，Patchouli 版本变动时最多静默失效，不影响启动。
 */
@Mixin(BookContentResourceListenerLoader.class)
public class BookContentResourceListenerLoaderMixin {

    @Inject(method = "loadJson", at = @At("HEAD"), remap = false, require = 0)
    private void goetyrevelation$captureFile(Book book, ResourceLocation file,
            CallbackInfoReturnable<BookContentLoader.LoadResult> cir, @Share("grBrewPageTarget") LocalIntRef target) {
        target.set(BrewPatchouliPages.isTarget(file) ? 1 : 0);
    }

    @ModifyArg(method = "loadJson",
            at = @At(value = "INVOKE",
                    target = "Lvazkii/patchouli/client/book/BookContentLoader$LoadResult;<init>(Lcom/google/gson/JsonElement;Ljava/lang/String;)V",
                    remap = false),
            index = 0, remap = false, require = 0)
    private JsonElement goetyrevelation$injectBrewPage(JsonElement element, @Share("grBrewPageTarget") LocalIntRef target) {
        return target.get() == 1 ? BrewPatchouliPages.inject(element) : element;
    }
}
