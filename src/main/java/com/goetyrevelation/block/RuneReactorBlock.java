package com.goetyrevelation.block;

import com.Polarice3.Goety.common.items.ModItems;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 符文反应堆（原作 {@code RuneReactorBlock}）。
 * <p>
 * 放置在被诅咒之笼上方，插入仪式核心（根之图腾 / 灵魂图腾 / 灵魂转移宝石）
 * 或带聚晶的法杖后，以笼中灵魂驱动符文仪式或自动施法。
 */
public class RuneReactorBlock extends BaseEntityBlock {

    public static final com.mojang.serialization.MapCodec<RuneReactorBlock> CODEC =
            simpleCodec(properties -> new RuneReactorBlock());
    public static final int RANGE = 9;
    public static final BooleanProperty IS_STRUCTURE_PLACED = BooleanProperty.create("structure_placed");
    public static final IntegerProperty RITUAL_CORE = IntegerProperty.create("ritual_core", 0, 3);
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    private static final VoxelShape BASE_SHAPE = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 13.0D, 16.0D);
    private static final VoxelShape CORE_SHAPE = Block.box(4.0D, 13.0D, 4.0D, 12.0D, 16.0D, 12.0D);
    private static final VoxelShape FULL_SHAPE = Shapes.or(BASE_SHAPE, CORE_SHAPE);

    public RuneReactorBlock() {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_GRAY)
                .instrument(NoteBlockInstrument.BASEDRUM)
                .requiresCorrectToolForDrops()
                .sound(SoundType.STONE)
                .strength(1.5F, 3600000.0F)
                .pushReaction(PushReaction.BLOCK));
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(IS_STRUCTURE_PLACED, false)
                .setValue(RITUAL_CORE, 0));
    }

    public static boolean isRitualStructureCore(ItemStack stack) {
        return stack.is(ModItems.TOTEM_OF_ROOTS.get())
                || stack.is(ModItems.TOTEM_OF_SOULS.get())
                || stack.is(ModItems.SOUL_TRANSFER.get());
    }

    public static int getRitualStructureCoreIndex(ItemStack stack) {
        if (stack.is(ModItems.TOTEM_OF_ROOTS.get())) {
            return 1;
        }
        if (stack.is(ModItems.TOTEM_OF_SOULS.get())) {
            return 2;
        }
        if (stack.is(ModItems.SOUL_TRANSFER.get())) {
            return 3;
        }
        return 0;
    }

    @Override
    protected com.mojang.serialization.MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, IS_STRUCTURE_PLACED, RITUAL_CORE);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(RITUAL_CORE) > 0 ? FULL_SHAPE : BASE_SHAPE;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        if (player.isShiftKeyDown()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof RuneReactorBlockEntity reactor)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (reactor.getInsertItem().isEmpty()) {
            if (stack.isEmpty()) {
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            }
            if (isRitualStructureCore(stack)) {
                level.setBlock(pos, state.setValue(RITUAL_CORE, getRitualStructureCoreIndex(stack)), 3);
            }
            reactor.setOwner(player);
            ItemStack stored = stack.copy();
            stored.setCount(1);
            reactor.setInsertItem(stored);
            stack.shrink(1);
            level.levelEvent(1503, pos, 0);
            return ItemInteractionResult.SUCCESS;
        }
        // 已有插入物：返还
        if (isRitualStructureCore(reactor.getInsertItem())) {
            level.setBlock(pos, state.setValue(RITUAL_CORE, 0), 3);
        }
        reactor.dropCaster();
        player.getInventory().placeItemBackInInventory(reactor.getInsertItem().copy());
        reactor.setInsertItem(ItemStack.EMPTY);
        level.levelEvent(232424314, pos, 0);
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        return super.useWithoutItem(state, level, pos, player, hit);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof RuneReactorBlockEntity reactor) {
                ItemStack stack = reactor.getInsertItem();
                if (!stack.isEmpty()) {
                    Block.popResource(level, pos, stack);
                }
                reactor.dropCaster();
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        if (!player.isCreative() && state.getValue(IS_STRUCTURE_PLACED)) {
            return 0.0F;
        }
        return super.getDestroyProgress(state, player, level, pos);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RuneReactorBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                   BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return createTickerHelper(type, ModBlocks.RUNE_REACTOR_ENTITY.get(),
                (lvl, pos, st, be) -> RuneReactorBlockEntity.serverTick(lvl, pos, st, (RuneReactorBlockEntity) be));
    }
}
