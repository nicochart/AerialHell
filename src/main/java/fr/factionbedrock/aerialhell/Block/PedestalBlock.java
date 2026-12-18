package fr.factionbedrock.aerialhell.Block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.function.Function;

//stacked pedestals form a pillar, with its base at the bottom and its capital at the top
public class PedestalBlock extends DecorativeBlock
{
    public static final BooleanProperty UP = BlockStateProperties.UP; //same pedestal above : no capital
    public static final BooleanProperty DOWN = BlockStateProperties.DOWN; //same pedestal below : no base

    private static final VoxelShape BASE = Shapes.or(Block.column(16.0D, 0.0D, 3.0D), Block.column(14.0D, 3.0D, 5.0D));
    private static final VoxelShape SHAFT = Block.column(12.0D, 0.0D, 16.0D);
    private static final VoxelShape CAPITAL = Shapes.or(Block.column(14.0D, 11.0D, 13.0D), Block.column(16.0D, 13.0D, 16.0D));

    private final Function<BlockState, VoxelShape> shapes = this.getShapeForEachState(state -> Shapes.or(SHAFT, state.getValue(DOWN) ? Shapes.empty() : BASE, state.getValue(UP) ? Shapes.empty() : CAPITAL), WATERLOGGED);

    public PedestalBlock(Properties properties) {super(properties); this.registerDefaultState(this.defaultBlockState().setValue(UP, false).setValue(DOWN, false));}

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {super.createBlockStateDefinition(builder); builder.add(UP, DOWN);}

    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {return this.shapes.apply(state);}

    @Override public BlockState getStateForPlacement(BlockPlaceContext context)
    {
        BlockGetter level = context.getLevel(); BlockPos pos = context.getClickedPos();
        return super.getStateForPlacement(context).setValue(UP, level.getBlockState(pos.above()).is(this)).setValue(DOWN, level.getBlockState(pos.below()).is(this));
    }

    @Override protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction directionToNeighbour, BlockPos neighbourPos, BlockState neighbourState, RandomSource random)
    {
        BlockState newState = super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
        return switch (directionToNeighbour)
        {
            case UP -> newState.setValue(UP, neighbourState.is(this));
            case DOWN -> newState.setValue(DOWN, neighbourState.is(this));
            default -> newState;
        };
    }
}
