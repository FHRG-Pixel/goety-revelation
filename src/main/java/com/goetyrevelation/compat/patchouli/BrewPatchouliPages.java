package com.goetyrevelation.compat.patchouli;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.goetyrevelation.effect.ModEffects;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.resources.ResourceLocation;

/**
 * 女巫酿造「催化剂」Patchouli 页运行期注入。
 * <p>
 * 原作 {@code PatchouliBrewEntriesInjector} 在 Patchouli 读取 {@code goety:witches_brew} 的
 * {@code entries/brewing/catalysts.json} 时，为每个已加载的酿造催化剂追加 {@code goety:catalyst} 页，
 * 并用 {@code patchouli.witch_brew.<effect>} 补页内文字。
 * <p>
 * 移植版对应的两个催化剂：
 * <ul>
 *   <li>{@code effect.goety_revelation.counterspell}：无需外部 mod，始终注入；</li>
 *   <li>{@code effect.witherstormmod.wither_sickness}：依赖 {@code witherstormmod:tainted_dust} 与对应配方；
 *       以「效果 + 催化剂物品均已注册」为准注入（{@link ModEffects#isWitherSicknessAvailable()}），
 *       上游缺席或改名时该页不生成，书页保持 118 页。</li>
 * </ul>
 */
public final class BrewPatchouliPages {

    private static final String GOETY_NAMESPACE = "goety";
    private static final String TARGET_SUFFIX = "/entries/brewing/catalysts.json";
    private static final String PAGE_TYPE = "goety:catalyst";

    private static final Page COUNTERSPELL = new Page(
            "effect.goety_revelation.counterspell",
            "patchouli.witch_brew.effect.goety_revelation.counterspell");
    private static final Page WITHER_SICKNESS = new Page(
            "effect.witherstormmod.wither_sickness",
            "patchouli.witch_brew.effect.witherstormmod.wither_sickness");

    private BrewPatchouliPages() {
    }

    public static boolean isTarget(ResourceLocation file) {
        return file != null
                && GOETY_NAMESPACE.equals(file.getNamespace())
                && file.getPath().endsWith(TARGET_SUFFIX);
    }

    public static JsonElement inject(JsonElement source) {
        if (source == null || !source.isJsonObject()) {
            return source;
        }
        try {
            JsonObject root = source.getAsJsonObject().deepCopy();
            JsonElement pagesElement = root.get("pages");
            if (pagesElement == null || !pagesElement.isJsonArray()) {
                return source;
            }
            JsonArray pages = pagesElement.getAsJsonArray();
            appendPage(pages, COUNTERSPELL);
            if (ModEffects.isWitherSicknessAvailable()) {
                appendPage(pages, WITHER_SICKNESS);
            }
            return root;
        } catch (Throwable ignored) {
            return source;
        }
    }

    private static void appendPage(JsonArray pages, Page spec) {
        for (JsonElement page : pages) {
            if (!page.isJsonObject()) {
                continue;
            }
            JsonObject object = page.getAsJsonObject();
            if (PAGE_TYPE.equals(string(object, "type")) && spec.recipe.equals(string(object, "recipe"))) {
                return;
            }
        }
        JsonObject page = new JsonObject();
        page.addProperty("type", PAGE_TYPE);
        page.addProperty("recipe", spec.recipe);
        if (I18n.exists(spec.textKey)) {
            page.addProperty("text", I18n.get(spec.textKey));
        }
        pages.add(page);
    }

    private static String string(JsonObject object, String key) {
        JsonElement element = object.get(key);
        return element == null || !element.isJsonPrimitive() ? "" : element.getAsString();
    }

    private record Page(String recipe, String textKey) {
    }
}
