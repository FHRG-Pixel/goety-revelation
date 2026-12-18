package com.goetyrevelation.sound;

import com.goetyrevelation.GoetyRevelation;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 阿波利昂 BOSS 音乐事件（对应 assets/goety_revelation/sounds.json）。
 */
public final class ModSounds {

    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(Registries.SOUND_EVENT, GoetyRevelation.DATA_NAMESPACE);

    public static final DeferredHolder<SoundEvent, SoundEvent> APOLLYON_THEME_OVERWORLD =
            register("apollyon_theme_overworld");
    public static final DeferredHolder<SoundEvent, SoundEvent> APOLLYON_THEME_NETHER =
            register("apollyon_theme_nether");
    public static final DeferredHolder<SoundEvent, SoundEvent> APOLLYON_THEME_POST =
            register("apollyon_theme_post");
    /** 决战时刻唱片曲目（原作 APOLLYON_NEW_NETHER_THEME）。 */
    public static final DeferredHolder<SoundEvent, SoundEvent> APOLLYON_NEW_NETHER_THEME =
            register("apollyon_new_nether_theme");

    public static final DeferredHolder<SoundEvent, SoundEvent> ICE_HERMIT_BEAM =
            register("ice_hermit_beam");
    public static final DeferredHolder<SoundEvent, SoundEvent> ICE_HERMIT_POST =
            register("ice_hermit_post");
    public static final DeferredHolder<SoundEvent, SoundEvent> ICE_HERMIT_THEME =
            register("ice_hermit_theme");

    /** 天启护甲穿戴音效 */
    public static final DeferredHolder<SoundEvent, SoundEvent> APOCALYPTIUM_EQUIP =
            register("apocalyptium_equip");
    /** 天启护腿弹开投掷物音效 */
    public static final DeferredHolder<SoundEvent, SoundEvent> APOCALYPTIUM_DEFLECT =
            register("apocalyptium_deflect");
    /** 天启胸甲免死触发音效 */
    public static final DeferredHolder<SoundEvent, SoundEvent> APOCALYPTIUM_WARD =
            register("apocalyptium_ward");

    /** 蜘蛛暗法师护甲穿戴音效 */
    public static final DeferredHolder<SoundEvent, SoundEvent> SPIDER_DARKMAGE_EQUIP =
            register("spider_darkmage_equip");
    /** 幽魂暗法师护甲穿戴音效 */
    public static final DeferredHolder<SoundEvent, SoundEvent> SPECTRE_DARKMAGE_EQUIP =
            register("spectre_darkmage_equip");
    /** 蜘蛛暗法师攻击回血音效 */
    public static final DeferredHolder<SoundEvent, SoundEvent> DARKMAGE_HEAL =
            register("darkmage_heal");
    /** 幽魂暗法师魔法护盾生成音效 */
    public static final DeferredHolder<SoundEvent, SoundEvent> DARKMAGE_SHIELD =
            register("darkmage_shield");

    /** 末影守卫剑命中音效 */
    public static final DeferredHolder<SoundEvent, SoundEvent> ENDER_KEEPER_HIT =
            register("ender_keeper_hit");
    /** 破碎的末影守卫挥砍音效 */
    public static final DeferredHolder<SoundEvent, SoundEvent> BROKEN_ENDER_KEEPER_SWING =
            register("broken_ender_keeper_swing");
    /** 末影守卫剑击杀音效 */
    public static final DeferredHolder<SoundEvent, SoundEvent> ENDER_KEEPER_KILL =
            register("ender_keeper_kill");
    /** 冈格尼尔落雷音效 */
    public static final DeferredHolder<SoundEvent, SoundEvent> GUNGNIR_LIGHTNING =
            register("gungnir_lightning");
    /** 怪异斧凋零低语音效 */
    public static final DeferredHolder<SoundEvent, SoundEvent> EERIE_AXE_WHISPER =
            register("eerie_axe_whisper");
    /** 启示录之弓命中音效 */
    public static final DeferredHolder<SoundEvent, SoundEvent> BOW_OF_REVELATION_HIT =
            register("bow_of_revelation_hit");
    /** 寂灭光束音效 */
    public static final DeferredHolder<SoundEvent, SoundEvent> WITHER_QUIETUS_BEAM =
            register("wither_quietus_beam");
    /** 寂灭光束蓄力音效 */
    public static final DeferredHolder<SoundEvent, SoundEvent> WITHER_QUIETUS_CHARGE =
            register("wither_quietus_charge");
    /** 寂灭光束命中音效 */
    public static final DeferredHolder<SoundEvent, SoundEvent> WITHER_QUIETUS_IMPACT =
            register("wither_quietus_impact");
    /** 冈格尼尔挥砍音效 */
    public static final DeferredHolder<SoundEvent, SoundEvent> GUNGNIR_SWING =
            register("gungnir_swing");
    /** 怪异斧挥砍音效 */
    public static final DeferredHolder<SoundEvent, SoundEvent> EERIE_AXE_SWING =
            register("eerie_axe_swing");
    /** 启示录之弓释放音效 */
    public static final DeferredHolder<SoundEvent, SoundEvent> BOW_OF_REVELATION_SHOOT =
            register("bow_of_revelation_shoot");
    /** 断曜流光命中音效 */
    public static final DeferredHolder<SoundEvent, SoundEvent> VALETTEIN_HIT =
            register("valettein_hit");
    /** 断曜流光突进音效 */
    public static final DeferredHolder<SoundEvent, SoundEvent> VALETTEIN_DASH =
            register("valettein_dash");
    /** 断曜流光挥砍音效 */
    public static final DeferredHolder<SoundEvent, SoundEvent> VALETTEIN_SWING =
            register("valettein_swing");
    /** 断曜流光触发断曜效果音效 */
    public static final DeferredHolder<SoundEvent, SoundEvent> VALETTEIN_QUIESCENCE =
            register("valettein_quiescence");

    /** 终末之环常驻低鸣 */
    public static final DeferredHolder<SoundEvent, SoundEvent> HALO_OF_THE_END_AMBIENT =
            register("halo_of_the_end_ambient");
    /** 终末之环时间停止启动音效 */
    public static final DeferredHolder<SoundEvent, SoundEvent> HALO_OF_THE_END_ACTIVATE =
            register("halo_of_the_end_activate");
    /** 终末之环免死复活音效 */
    public static final DeferredHolder<SoundEvent, SoundEvent> HALO_OF_THE_END_REVIVE =
            register("halo_of_the_end_revive");
    /** 星辰之矢发射音效 */
    public static final DeferredHolder<SoundEvent, SoundEvent> STAR_ARROW_CAST =
            register("star_arrow_cast");
    /** 星辰之矢爆炸音效 */
    public static final DeferredHolder<SoundEvent, SoundEvent> STAR_ARROW_EXPLODE =
            register("star_arrow_explode");

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(
                ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, name)));
    }

    private ModSounds() {
    }
}
