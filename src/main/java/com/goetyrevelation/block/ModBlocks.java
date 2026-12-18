package com.goetyrevelation.block;

import com.goetyrevelation.GoetyRevelation;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 符文反应堆与符文雕刻台的方块 / 方块实体注册。
 */
public final class ModBlocks {

    /** 方块与物品沿用原作命名空间，直接复用原作模型/贴图/战利品表路径。 */
    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(GoetyRevelation.DATA_NAMESPACE);
    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(GoetyRevelation.DATA_NAMESPACE);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, GoetyRevelation.DATA_NAMESPACE);

    public static final DeferredBlock<RuneReactorBlock> RUNE_REACTOR =
            BLOCKS.register("rune_reactor", RuneReactorBlock::new);
    public static final DeferredBlock<RunestoneEngravedTableBlock> RUNESTONE_ENGRAVED_TABLE =
            BLOCKS.register("runestone_engraved_table", RunestoneEngravedTableBlock::new);

    public static final DeferredItem<BlockItem> RUNE_REACTOR_ITEM =
            ITEMS.registerSimpleBlockItem(RUNE_REACTOR);
    public static final DeferredItem<BlockItem> RUNESTONE_ENGRAVED_TABLE_ITEM =
            ITEMS.registerSimpleBlockItem(RUNESTONE_ENGRAVED_TABLE);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RuneReactorBlockEntity>> RUNE_REACTOR_ENTITY =
            BLOCK_ENTITIES.register("rune_reactor", () -> BlockEntityType.Builder
                    .of(RuneReactorBlockEntity::new, RUNE_REACTOR.get())
                    .build(null));

    private ModBlocks() {
    }
}
