package fr.factionbedrock.aerialhell.Block.Plants;

import fr.factionbedrock.aerialhell.Registry.Misc.AerialHellTags;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.state.BlockState;

public class StellarMossCarpetBlock extends CarpetBlock
{
    public StellarMossCarpetBlock(Properties properties) {super(properties);}

    //plants never grow on volucite
    @Override protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {return super.canSurvive(state, level, pos) && !level.getBlockState(pos.below()).is(AerialHellTags.Blocks.CANNOT_SUPPORT_MOSS);}
}
