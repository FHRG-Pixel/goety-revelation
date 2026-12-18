package com.goetyrevelation.event;

import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.mechanic.FrostbiteHelper;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * 霜蚀值的服务端 tick 驱动：衰减、冻结周期、移动锁定与阶梯效果。
 */
@EventBusSubscriber(modid = GoetyRevelation.MOD_ID)
public final class FrostbiteEvents {

    private FrostbiteEvents() {
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity living) || living.level().isClientSide()) {
            return;
        }
        FrostbiteHelper.tick(living);
    }
}
