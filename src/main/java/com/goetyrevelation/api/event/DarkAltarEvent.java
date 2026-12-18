package com.goetyrevelation.api.event;

import com.Polarice3.Goety.common.blocks.entities.DarkAltarBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

/**
 * 黑暗祭坛事件。移植自原作 RevelationFix 的
 * {@code com.mega.revelationfix.api.event.block.DarkAltarEvent}，
 * 仅保留仪式停止所需的 {@link StopRitualEvent}，供整合包/附属模组按原 API 监听。
 */
public abstract class DarkAltarEvent extends BlockEvent {

    private final DarkAltarBlockEntity altarBlockEntity;

    protected DarkAltarEvent(LevelAccessor level, BlockPos pos, BlockState state,
            DarkAltarBlockEntity altarBlockEntity) {
        super(level, pos, state);
        this.altarBlockEntity = altarBlockEntity;
    }

    public DarkAltarBlockEntity getAltarBlockEntity() {
        return this.altarBlockEntity;
    }

    /**
     * 仪式停止事件。{@code before=true} 时可取消以阻止本次停止；
     * {@code after=true} 仅用于通知。
     */
    public static class StopRitualEvent extends DarkAltarEvent implements ICancellableEvent {

        private final boolean before;
        private final boolean finished;
        private final Reason reason;
        private boolean canceled;

        public StopRitualEvent(LevelAccessor level, BlockPos pos, BlockState state,
                DarkAltarBlockEntity altarBlockEntity, boolean before, boolean finished, Reason reason) {
            super(level, pos, state, altarBlockEntity);
            this.before = before;
            this.finished = finished;
            this.reason = reason;
        }

        public boolean isFinished() {
            return this.finished;
        }

        public boolean isTypeBefore() {
            return this.before;
        }

        public boolean isTypeAfter() {
            return !this.before;
        }

        public Reason getReason() {
            return this.reason;
        }

        public boolean isCancelable() {
            return this.before;
        }

        @Override
        public boolean isCanceled() {
            return this.canceled;
        }

        @Override
        public void setCanceled(boolean canceled) {
            if (canceled && !this.isCancelable()) {
                throw new UnsupportedOperationException("StopRitualEvent 的 after 阶段不可取消");
            }
            this.canceled = canceled;
        }

        public enum Reason {
            INVALID_RITUAL_RECIPE,
            NOT_ENOUGH_SOULS_WITH_MSG,
            NOT_ENOUGH_SOULS_WITHOUT_MSG,
            ENCHANTMENT_RITUAL_NOT_ENOUGH_EXP,
            CANNOT_CONSUME_INGREDIENTS,
            CONVERSION_NOT_IN_RANGE_WHEN_WILL_FINISHED,
            CONVERSION_NOT_IN_RANGE,
            INVALID_STRUCTURE,
            FINISHED_ENCHANTMENT,
            FINISHED_NORMAL,
            FINISHED_CONVERSION
        }
    }
}
