package com.goetyrevelation.client;

import com.goetyrevelation.util.ATAHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * 客户端谜题辅助方法。
 */
@OnlyIn(Dist.CLIENT)
public final class ClientPuzzleHelper {

    private ClientPuzzleHelper() {
    }

    public static boolean hasOdamane() {
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && ATAHelper.hasOdamane(player);
    }
}
