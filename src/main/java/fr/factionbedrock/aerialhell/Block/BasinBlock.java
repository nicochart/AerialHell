package fr.factionbedrock.aerialhell.Block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BasinBlock extends DecorativeBlock
{
    private static final VoxelShape FOOT = Shapes.or(Block.column(8.0D, 0.0D, 2.0D), Block.column(6.0D, 2.0D, 4.0D));
    private static final VoxelShape BOWL = Shapes.or(Block.column(12.0D, 4.0D, 7.0D), Block.column(16.0D, 7.0D, 11.0D));
    private static final VoxelShape SHAPE = Shapes.or(FOOT, BOWL); //no hitbox for the crystals

    public BasinBlock(Properties properties) {super(properties);}

    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {return SHAPE;}
}
