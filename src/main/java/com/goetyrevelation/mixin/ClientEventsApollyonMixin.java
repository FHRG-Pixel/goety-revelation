package com.goetyrevelation.mixin;

import com.Polarice3.Goety.client.events.ClientEvents;
import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.goetyrevelation.sound.ModSounds;
import com.goetyrevelation.util.ApollyonAbilityHelper;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 阿波利昂专属 BGM：下界使用下界主题，主世界使用主世界主题；
 * 普通使徒仍沿用 Goety 原版主题曲。
 */
@Mixin(ClientEvents.class)
public class ClientEventsApollyonMixin {

    @Redirect(method = "onEntityTick",
            at = @At(value = "INVOKE",
                    target = "Lcom/Polarice3/Goety/client/events/ClientEvents;playBossMusic(Lnet/minecraft/sounds/SoundEvent;Lnet/minecraft/world/entity/Mob;)V"),
            remap = false)
    private static void revelation$playBossMusic(SoundEvent sound, Mob mob) {
        if (mob instanceof Apostle apostle && ((ApollyonAbilityHelper) apostle).allTitlesApostle_1_20_1$isApollyon()) {
            SoundEvent theme = apostle.isInNether()
                    ? ModSounds.APOLLYON_THEME_NETHER.get()
                    : ModSounds.APOLLYON_THEME_OVERWORLD.get();
            ClientEvents.playBossMusic(theme, mob);
            return;
        }
        ClientEvents.playBossMusic(sound, mob);
    }
}
