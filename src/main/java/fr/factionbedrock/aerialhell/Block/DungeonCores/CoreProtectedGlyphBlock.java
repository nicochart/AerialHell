package fr.factionbedrock.aerialhell.Block.DungeonCores;

import net.minecraft.world.InteractionHand;

import fr.factionbedrock.aerialhell.Block.GlyphBlock;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

import static fr.factionbedrock.aerialhell.Block.DungeonCores.CoreProtectedBlock.CORE_PROTECTED;

public class CoreProtectedGlyphBlock extends GlyphBlock
{
	public CoreProtectedGlyphBlock(BlockBehaviour.Properties settings)
	{
		super(settings);
		this.registerDefaultState(this.defaultBlockState().setValue(CORE_PROTECTED, false));
	}
	
	public boolean isProtected(BlockState state)
	{
		return state.getValue(CORE_PROTECTED);
	}

	@Override public InteractionResult use(BlockState state, Level world, net.minecraft.core.BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit)
	{
		if (!player.isCreative() && this.isProtected(state)) {return InteractionResult.PASS;}
		else {return super.use(state, world, pos, player, hand, hit);}
	}
	
	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
	{
		builder.add(CORE_PROTECTED);
		super.createBlockStateDefinition(builder);
	}
}
