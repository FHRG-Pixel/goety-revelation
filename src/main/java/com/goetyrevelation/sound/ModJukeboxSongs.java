package com.goetyrevelation.sound;

import com.goetyrevelation.GoetyRevelation;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.JukeboxSong;

/**
 * 自定义唱片曲目。
 * <p>
 * 1.21 的唱片不再使用 {@code RecordItem}，而是由物品上的
 * {@code minecraft:jukebox_playable} 组件指向一个数据驱动的 {@link JukeboxSong}。
 * 对应的曲目定义位于 {@code data/goety_revelation/jukebox_song/}。
 */
public final class ModJukeboxSongs {

    /** 冰霜隐士主题曲（战斗 BOSS 音乐，同时作为唱片曲目）。 */
    public static final ResourceKey<JukeboxSong> ICE_HERMIT = ResourceKey.create(
            Registries.JUKEBOX_SONG,
            ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "ice_hermit"));

    /** 亚波伦主世界主题曲唱片（Peter Hont - The Arch-Illager）。 */
    public static final ResourceKey<JukeboxSong> ARCH_ILLAGER = ResourceKey.create(
            Registries.JUKEBOX_SONG,
            ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "arch_illager"));

    /** 亚波伦下界主题曲唱片（Infinite the Everlasting - Arch-Illager's Revenge）。 */
    public static final ResourceKey<JukeboxSong> ARCH_ILLAGER_REMIX = ResourceKey.create(
            Registries.JUKEBOX_SONG,
            ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "arch_illager_remix"));

    /** 决战时刻唱片（Tak_mfk - 決戦の刻）。 */
    public static final ResourceKey<JukeboxSong> DECISIVE_MOMENT = ResourceKey.create(
            Registries.JUKEBOX_SONG,
            ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "decisive_moment"));

    private ModJukeboxSongs() {
    }
}
