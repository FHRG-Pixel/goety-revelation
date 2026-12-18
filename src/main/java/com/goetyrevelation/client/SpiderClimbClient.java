package com.goetyrevelation.client;

import com.goetyrevelation.GoetyRevelation;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

/**
 * 蜘蛛套装攀爬开关的快捷键注册。
 * <p>
 * 默认 N：原作 {@code ModKeyMappings.ACTIVE_ARMOR_SKILL}（"key.revelationfix.armor_skill"）
 * 用的就是 GLFW 键码 78（N），1.21.1 原版默认未占用该键。
 */
@EventBusSubscriber(modid = GoetyRevelation.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class SpiderClimbClient {

    public static final KeyMapping SPIDER_CLIMB_KEY = new KeyMapping(
            "key.goety_revelation.armor_skill",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_N,
            "key.categories.goety_revelation");

    private SpiderClimbClient() {
    }

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(SPIDER_CLIMB_KEY);
    }
}
