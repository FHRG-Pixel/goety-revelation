package com.goetyrevelation.event;

import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.RevelationLegacyItems;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * 炼狱结界施法期间的减伤（原作 CommonEventHandler）：
 * 玩家持续使用末影启示法器时，受到的伤害降为 10%。
 */
@EventBusSubscriber(modid = GoetyRevelation.MOD_ID)
public final class RevelationEvents {

    private RevelationEvents() {
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide()) {
            return;
        }
        if (player.isUsingItem()
                && player.getUseItem().is(RevelationLegacyItems.REVELATION_FOCUS.get())) {
            event.setAmount(event.getAmount() * 0.1F);
        }
    }
}
