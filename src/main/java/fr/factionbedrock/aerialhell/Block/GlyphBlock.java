package fr.factionbedrock.aerialhell.Block;

import fr.factionbedrock.aerialhell.Registry.AerialHellSoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class GlyphBlock extends Block
{
	public static final int GLYPH_MAX_INDEX = 45;
	public static final IntegerProperty GLYPH_INDEX = IntegerProperty.create("glyph_index", 0, GLYPH_MAX_INDEX);
	public static final BooleanProperty NORTH = BlockStateProperties.NORTH;
	public static final BooleanProperty EAST = BlockStateProperties.EAST;
	public static final BooleanProperty SOUTH = BlockStateProperties.SOUTH;
	public static final BooleanProperty WEST = BlockStateProperties.WEST;

	public GlyphBlock(BlockBehaviour.Properties settings)
	{
		super(settings);
		this.registerDefaultState(this.stateDefinition.any().setValue(GLYPH_INDEX, 0).setValue(NORTH, true).setValue(EAST, true).setValue(SOUTH, true).setValue(WEST, true));
	}

	@Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {builder.add(GLYPH_INDEX, NORTH, EAST, SOUTH, WEST);}

	@Override public InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit)
	{
		Direction face = hit.getDirection();
		if (face == Direction.UP || face == Direction.DOWN) {return InteractionResult.PASS;}

		if (!player.onGround()) //disable / able glyph block face
		{
			BooleanProperty property = getFaceProperty(face);
			world.setBlockAndUpdate(pos, state.setValue(property, !state.getValue(property)));
			world.playSound(player, pos, this.getInteractSound(state, world, pos, player), SoundSource.BLOCKS, 1.0F, 0.9F + (0.2F * world.getRandom().nextFloat()));
			return InteractionResult.SUCCESS;
		}
		else //change glyph if valid face
		{
			if ((face == Direction.NORTH && !state.getValue(NORTH)) || (face == Direction.EAST && !state.getValue(EAST)) || (face == Direction.SOUTH && !state.getValue(SOUTH)) || (face == Direction.WEST && !state.getValue(WEST))) {return InteractionResult.PASS;}
			if (state.getBlock() instanceof GlyphBlock)
			{
				int newIndex = getNextIndex(state.getValue(GLYPH_INDEX), player);
				world.setBlockAndUpdate(pos, state.setValue(GLYPH_INDEX, newIndex));
				world.playSound(player, pos, this.getInteractSound(state, world, pos, player), SoundSource.BLOCKS, 1.0F, 0.9F + (0.2F * world.getRandom().nextFloat()));
				return InteractionResult.SUCCESS;
			}
		}
		return InteractionResult.PASS;
	}

	private static int getNextIndex(int previousIndex, @Nullable Player interactingPlayer)
	{
		if (interactingPlayer != null && interactingPlayer.isShiftKeyDown()) {return previousIndex == 0 ? GLYPH_MAX_INDEX : previousIndex - 1;}
		else {return previousIndex < GLYPH_MAX_INDEX ? previousIndex + 1 : 0;}
	}

	protected SoundEvent getInteractSound(BlockState state, Level world, BlockPos pos, Player entity) {return AerialHellSoundEvents.GLYPH_BLOCK_INTERACT;}

	@Override protected BlockState rotate(BlockState state, Rotation rotation)
	{
		BlockState rotatedState = state;
		for (Direction face : Direction.Plane.HORIZONTAL) {rotatedState = rotatedState.setValue(getFaceProperty(rotation.rotate(face)), state.getValue(getFaceProperty(face)));}
		return rotatedState;
	}

	@Override protected BlockState mirror(BlockState state, Mirror mirror)
	{
		BlockState mirroredState = state;
		for (Direction face : Direction.Plane.HORIZONTAL) {mirroredState = mirroredState.setValue(getFaceProperty(mirror.mirror(face)), state.getValue(getFaceProperty(face)));}
		return mirroredState;
	}

	public static BooleanProperty getFaceProperty(Direction horizontalFace) {return horizontalFace == Direction.NORTH ? NORTH : horizontalFace == Direction.EAST ? EAST : horizontalFace == Direction.SOUTH ? SOUTH : WEST;}
}