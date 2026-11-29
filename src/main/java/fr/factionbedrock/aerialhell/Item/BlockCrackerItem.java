package fr.factionbedrock.aerialhell.Item;

import fr.factionbedrock.aerialhell.Block.DungeonCores.*;
import fr.factionbedrock.aerialhell.Registry.AerialHellBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class BlockCrackerItem extends WithInformationItem
{
    public BlockCrackerItem(Item.Properties settings) {super(settings);}

    @Override public InteractionResult use(Level world, Player user, InteractionHand hand)
    {
        BlockPos origin = user.blockPosition();
        if (user.isCreative())
        {
            this.crackRandomBlocks(world, origin, 0.25F);
            user.playSound(SoundEvents.TURTLE_EGG_CRACK, 1.0F, 0.1F);
            user.getCooldowns().addCooldown(user.getItemInHand(hand), 10);
            return InteractionResult.CONSUME;
        }
        else
        {
            return InteractionResult.PASS;
        }
    }

    protected void crackRandomBlocks(Level world, BlockPos origin, float chance)
    {
        BlockPos setPos;
        int x, y, z, range = 5;
        for (x=-range - 1; x<=range + 1; x++)
        {
            for (y=-range - 1; y<=range + 1; y++)
            {
                for (z=-range - 1; z<=range + 1; z++)
                {
                    setPos = origin.offset(x, y, z);
                    if (setPos.distSqr(origin) < range * range && world.getRandom().nextFloat() < chance)
                    {
                        this.tryCrackingBlock(world, setPos);
                    }
                }
            }
        }
    }

    protected void tryCrackingBlock(Level world, BlockPos pos)
    {
        BlockState previousBlockState = world.getBlockState(pos);
        @Nullable BlockState nextBlockState = getNextBlockState(previousBlockState);

        if (nextBlockState != null) {world.setBlockAndUpdate(pos, nextBlockState);}
    }

    @Nullable protected BlockState getNextBlockState(BlockState previousBlockState)
    {
        Block previousBlock = previousBlockState.getBlock();
        @Nullable Block nextBlock = getNextBlock(previousBlock);
        if (nextBlock == null) {return null;}

        if (previousBlock instanceof SlabBlock)
        {
            return nextBlock.defaultBlockState().setValue(SlabBlock.TYPE, previousBlockState.getValue(SlabBlock.TYPE));
        }
        else if (previousBlock instanceof StairBlock)
        {
            return nextBlock.defaultBlockState().setValue(StairBlock.FACING, previousBlockState.getValue(StairBlock.FACING)).setValue(StairBlock.HALF, previousBlockState.getValue(StairBlock.HALF)).setValue(StairBlock.SHAPE, previousBlockState.getValue(StairBlock.SHAPE));
        }
        else if (previousBlock instanceof WallBlock)
        {
            return nextBlock.defaultBlockState().setValue(WallBlock.UP, previousBlockState.getValue(WallBlock.UP)).setValue(WallBlock.NORTH, previousBlockState.getValue(WallBlock.NORTH)).setValue(WallBlock.SOUTH, previousBlockState.getValue(WallBlock.SOUTH)).setValue(WallBlock.WEST, previousBlockState.getValue(WallBlock.WEST)).setValue(WallBlock.EAST, previousBlockState.getValue(WallBlock.EAST)).setValue(WallBlock.WATERLOGGED, previousBlockState.getValue(WallBlock.WATERLOGGED));
        }
        else
        {
            return nextBlock.defaultBlockState();
        }
    }

    @Nullable protected Block getNextBlock(Block previousBlock)
    {
        if (previousBlock instanceof CoreProtectedSlabBlock previousCoreProtectedSlabBlock) {return previousCoreProtectedSlabBlock.getCrackedVariant();}
        else if (previousBlock instanceof CoreProtectedStairsBlock previousCoreProtectedStairsBlock) {return previousCoreProtectedStairsBlock.getCrackedVariant();}
        else if (previousBlock instanceof CoreProtectedWallBlock previousCoreProtectedWallBlock) {return previousCoreProtectedWallBlock.getCrackedVariant();}
        else if (previousBlock instanceof CoreProtectedBlock previousCoreProtectedBlock) {return previousCoreProtectedBlock.getCrackedVariant();}
        else if (previousBlock == AerialHellBlocks.SLIPPERY_SAND_STONE_BRICKS) {return AerialHellBlocks.CRACKED_SLIPPERY_SAND_STONE_BRICKS;}
        else if (previousBlock == AerialHellBlocks.SLIPPERY_SAND_STONE_BRICKS_SLAB) {return AerialHellBlocks.CRACKED_SLIPPERY_SAND_STONE_BRICKS_SLAB;}
        else if (previousBlock == AerialHellBlocks.SLIPPERY_SAND_STONE_BRICKS_STAIRS) {return AerialHellBlocks.CRACKED_SLIPPERY_SAND_STONE_BRICKS_STAIRS;}
        else if (previousBlock == AerialHellBlocks.SLIPPERY_SAND_STONE_BRICKS_WALL) {return AerialHellBlocks.CRACKED_SLIPPERY_SAND_STONE_BRICKS_WALL;}
        else if (previousBlock == AerialHellBlocks.STELLAR_STONE_BRICKS) {return AerialHellBlocks.CRACKED_STELLAR_STONE_BRICKS;}
        else if (previousBlock == AerialHellBlocks.STELLAR_STONE_BRICKS_SLAB) {return AerialHellBlocks.CRACKED_STELLAR_STONE_BRICKS_SLAB;}
        else if (previousBlock == AerialHellBlocks.STELLAR_STONE_BRICKS_STAIRS) {return AerialHellBlocks.CRACKED_STELLAR_STONE_BRICKS_STAIRS;}
        else if (previousBlock == AerialHellBlocks.STELLAR_STONE_BRICKS_WALL) {return AerialHellBlocks.CRACKED_STELLAR_STONE_BRICKS_WALL;}
        return null;
    }
}
