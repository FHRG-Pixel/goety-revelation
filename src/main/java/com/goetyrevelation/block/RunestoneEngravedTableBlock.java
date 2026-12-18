package com.goetyrevelation.block;

import com.Polarice3.Goety.common.items.ModItems;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * 符文雕刻台（原作 {@code RunestoneEngravedTableBlock}）。
 * <p>
 * 在台面嵌入四种核心之一（生机 / 饥饿 / 秘法 / 风），符文反应堆会读取周围 9 格内
 * 最多四张雕刻台的核心组合来决定仪式或法术强化。
 */
public class RunestoneEngravedTableBlock extends Block {

    public static final com.mojang.serialization.MapCodec<RunestoneEngravedTableBlock> CODEC =
            simpleCodec(properties -> new RunestoneEngravedTableBlock());
    public static final BooleanProperty IS_STRUCTURE_PLACED = BooleanProperty.create("structure_placed");
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final IntegerProperty CORE = IntegerProperty.create("core", 0, 4);

    private static final VoxelShape BASE_SHAPE = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 13.0D, 16.0D);
    private static final VoxelShape CORE_SHAPE = Block.box(4.0D, 13.0D, 4.0D, 12.0D, 16.0D, 12.0D);
    private static final VoxelShape FULL_SHAPE = Shapes.or(BASE_SHAPE, CORE_SHAPE);

    public RunestoneEngravedTableBlock() {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_GRAY)
                .instrument(NoteBlockInstrument.BASEDRUM)
                .requiresCorrectToolForDrops()
                .sound(SoundType.STONE)
                .strength(1.5F, 3600000.0F)
                .pushReaction(PushReaction.BLOCK)
                .lightLevel(state -> state.getValue(CORE) > 0 ? 9 : 0));
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(CORE, 0)
                .setValue(IS_STRUCTURE_PLACED, false));
    }

    @Override
    protected com.mojang.serialization.MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, CORE, IS_STRUCTURE_PLACED);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(CORE) > 0 ? FULL_SHAPE : BASE_SHAPE;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection().getOpposite())
                .setValue(CORE, 0);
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
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) {
            if (state.getValue(CORE) == 0 && isCore(stack.getItem())) {
                return ItemInteractionResult.SUCCESS;
            }
            return state.getValue(CORE) > 0 ? ItemInteractionResult.SUCCESS : ItemInteractionResult.FAIL;
        }
        if (state.getValue(CORE) == 0 && isCore(stack.getItem())) {
            BlockState newState = state.setValue(CORE, getCore(stack.getItem()));
            level.setBlock(pos, newState, 3);
            stack.shrink(1);
            level.levelEvent(1503, pos, 0);
            return ItemInteractionResult.SUCCESS;
        }
        if (state.getValue(CORE) > 0) {
            player.getInventory().placeItemBackInInventory(
                    new ItemStack(getCore(state.getValue(CORE))));
            level.setBlock(pos, state.setValue(CORE, 0), 3);
            level.levelEvent(232424314, pos, 0);
            return ItemInteractionResult.SUCCESS;
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        List<ItemStack> drops = super.getDrops(state, params);
        if (state.getValue(CORE) > 0) {
            drops.add(new ItemStack(getCore(state.getValue(CORE))));
        }
        return drops;
    }

    public int getCore(Item item) {
        if (item == ModItems.ANIMATION_CORE.get()) {
            return 1;
        }
        if (item == ModItems.HUNGER_CORE.get()) {
            return 2;
        }
        if (item == ModItems.MYSTIC_CORE.get()) {
            return 3;
        }
        if (item == ModItems.WIND_CORE.get()) {
            return 4;
        }
        return -1;
    }

    public Item getCore(int core) {
        return switch (core) {
            case 1 -> ModItems.ANIMATION_CORE.get();
            case 2 -> ModItems.HUNGER_CORE.get();
            case 3 -> ModItems.MYSTIC_CORE.get();
            case 4 -> ModItems.WIND_CORE.get();
            default -> Items.AIR;
        };
    }

    public boolean isCore(Item item) {
        return getCore(item) > 0;
    }

    @Override
    public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        if (!player.isCreative() && state.getValue(IS_STRUCTURE_PLACED)) {
            return 0.0F;
        }
        return super.getDestroyProgress(state, player, level, pos);
    }

    /** 镶嵌核心的雕刻台会持续逸散冰霜之花（原作同名表现）。 */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(CORE) <= 0) {
            return;
        }
        double x = pos.getX() + 0.5D + (random.nextDouble() - 0.5D) * 0.6D;
        double y = pos.getY() + 0.9D + random.nextDouble() * 0.4D;
        double z = pos.getZ() + 0.5D + (random.nextDouble() - 0.5D) * 0.6D;
        level.addParticle(com.goetyrevelation.particle.ModParticleTypes.FROST_FLOWER.get(),
                x, y, z, 0.0D, 0.1D, 0.0D);
    }
}
