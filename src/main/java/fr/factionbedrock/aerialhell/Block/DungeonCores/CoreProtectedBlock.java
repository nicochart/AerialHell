package fr.factionbedrock.aerialhell.Block.DungeonCores;

import fr.factionbedrock.aerialhell.Registry.AerialHellBlocks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.StateDefinition;

public class CoreProtectedBlock extends Block
{
	public static final BooleanProperty CORE_PROTECTED = BooleanProperty.create("core_protected");
	
	public CoreProtectedBlock(BlockBehaviour.Properties settings)
	{
		super(settings);
		this.registerDefaultState(this.defaultBlockState().setValue(CORE_PROTECTED, false));
	}

	//Called once on common setup. Protected states get the same hardness as bedrock (-1), so that anything checking the hardness
	//(vanilla pistons, Create drills and contraptions, other mods block breakers) can't break or move them.
	//need access widener to access and modify state.destroySpeed
	public static void makeProtectedStatesUnbreakable()
	{
		for (Block block : BuiltInRegistries.BLOCK)
		{
			if (!block.getStateDefinition().getProperties().contains(CORE_PROTECTED)) {continue;}
			for (BlockState state : block.getStateDefinition().getPossibleStates())
			{
				if (state.getValue(CORE_PROTECTED)) {state.destroySpeed = -1.0F;}
			}
		}
	}

	public boolean isProtected(BlockState state) {return state.getValue(CORE_PROTECTED);}

	@Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {builder.add(CORE_PROTECTED);}

	public Block getCrackedVariant()
	{
		if (this == AerialHellBlocks.MUD_BRICKS) {return AerialHellBlocks.CRACKED_MUD_BRICKS;}
		else if (this == AerialHellBlocks.LIGHT_MUD_BRICKS) {return AerialHellBlocks.CRACKED_LIGHT_MUD_BRICKS;}
		else if (this == AerialHellBlocks.LUNATIC_STONE) {return AerialHellBlocks.CRACKED_LUNATIC_STONE;}
		else if (this == AerialHellBlocks.LIGHT_LUNATIC_STONE) {return AerialHellBlocks.CRACKED_LIGHT_LUNATIC_STONE;}
		else if (this == AerialHellBlocks.SHADOW_CATACOMBS_BRICKS) {return AerialHellBlocks.CRACKED_SHADOW_CATACOMBS_BRICKS;}
		else if (this == AerialHellBlocks.LIGHT_SHADOW_CATACOMBS_BRICKS) {return AerialHellBlocks.CRACKED_LIGHT_SHADOW_CATACOMBS_BRICKS;}
		else if (this == AerialHellBlocks.GOLDEN_NETHER_BRICKS) {return AerialHellBlocks.CRACKED_GOLDEN_NETHER_BRICKS;}
		else if (this == AerialHellBlocks.LIGHT_GOLDEN_NETHER_BRICKS) {return AerialHellBlocks.CRACKED_LIGHT_GOLDEN_NETHER_BRICKS;}
		else if (this == AerialHellBlocks.VOLUCITE_STONE) {return AerialHellBlocks.CRACKED_VOLUCITE_STONE;}
		else if (this == AerialHellBlocks.LIGHT_VOLUCITE_STONE) {return AerialHellBlocks.CRACKED_LIGHT_VOLUCITE_STONE;}
		else {return this;}
	}
}
