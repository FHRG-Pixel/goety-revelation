package com.goetyrevelation.entity;

import com.Polarice3.Goety.common.entities.util.SummonApostle;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/**
 * 阿波利昂召唤动画实体（原作 SummonApollyon）。
 * <p>
 * 本体只是一个标记类型，真正的替换逻辑在 {@code SummonApostleMixin} 中。
 */
public class SummonApollyonEntity extends SummonApostle {

    public SummonApollyonEntity(EntityType<?> type, Level level) {
        super(type, level);
    }
}
