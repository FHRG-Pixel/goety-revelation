package com.goetyrevelation.api.event;

import com.Polarice3.Goety.common.blocks.entities.DarkAltarBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForge;

/**
 * 与原作同名的事件入口，便于移植整合包脚本时无痛替换。
 */
public final class GoetyEventHooks {

    private GoetyEventHooks() {
    }

    /**
     * @return 事件是否被取消（仅 before 阶段有意义）
     */
    public static boolean postStopRitualEvent(LevelAccessor level, BlockPos pos, BlockState state,
            DarkAltarBlockEntity altarBlockEntity, boolean before, boolean finished,
            DarkAltarEvent.StopRitualEvent.Reason reason) {
        DarkAltarEvent.StopRitualEvent event = new DarkAltarEvent.StopRitualEvent(
                level, pos, state, altarBlockEntity, before, finished, reason);
        NeoForge.EVENT_BUS.post(event);
        return event.isCanceled();
    }
}
