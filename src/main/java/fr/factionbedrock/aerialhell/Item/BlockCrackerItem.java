package fr.factionbedrock.aerialhell.Item;

import fr.factionbedrock.aerialhell.Block.DungeonCores.*;
import fr.factionbedrock.aerialhell.Registry.AerialHellBlocks;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Block;

import javax.annotation.Nullable;

//placing cracked variant with 10% chance
public class BlockCrackerItem extends BlockAgingItem
{
    public BlockCrackerItem(Properties prop) {super(prop, SoundEvents.TURTLE_EGG_CRACK, 0.1F);}

    @Override protected float getChance() {return 0.25F;}

    @Override @Nullable protected Block getNextBlock(Block previousBlock)
    {
        if (previousBlock instanceof CoreProtectedSlabBlock previousCoreProtectedSlabBlock) {return previousCoreProtectedSlabBlock.getCrackedVariant();}
        else if (previousBlock instanceof CoreProtectedStairsBlock previousCoreProtectedStairsBlock) {return previousCoreProtectedStairsBlock.getCrackedVariant();}
        else if (previousBlock instanceof CoreProtectedWallBlock previousCoreProtectedWallBlock) {return previousCoreProtectedWallBlock.getCrackedVariant();}
        else if (previousBlock instanceof CoreProtectedBlock previousCoreProtectedBlock) {return previousCoreProtectedBlock.getCrackedVariant();}
        else if (previousBlock == AerialHellBlocks.SLIPPERY_SAND_STONE_BRICKS.get()) {return AerialHellBlocks.CRACKED_SLIPPERY_SAND_STONE_BRICKS.get();}
        else if (previousBlock == AerialHellBlocks.SLIPPERY_SAND_STONE_BRICKS_SLAB.get()) {return AerialHellBlocks.CRACKED_SLIPPERY_SAND_STONE_BRICKS_SLAB.get();}
        else if (previousBlock == AerialHellBlocks.SLIPPERY_SAND_STONE_BRICKS_STAIRS.get()) {return AerialHellBlocks.CRACKED_SLIPPERY_SAND_STONE_BRICKS_STAIRS.get();}
        else if (previousBlock == AerialHellBlocks.SLIPPERY_SAND_STONE_BRICKS_WALL.get()) {return AerialHellBlocks.CRACKED_SLIPPERY_SAND_STONE_BRICKS_WALL.get();}
        else if (previousBlock == AerialHellBlocks.STELLAR_STONE_BRICKS.get()) {return AerialHellBlocks.CRACKED_STELLAR_STONE_BRICKS.get();}
        else if (previousBlock == AerialHellBlocks.STELLAR_STONE_BRICKS_SLAB.get()) {return AerialHellBlocks.CRACKED_STELLAR_STONE_BRICKS_SLAB.get();}
        else if (previousBlock == AerialHellBlocks.STELLAR_STONE_BRICKS_STAIRS.get()) {return AerialHellBlocks.CRACKED_STELLAR_STONE_BRICKS_STAIRS.get();}
        else if (previousBlock == AerialHellBlocks.STELLAR_STONE_BRICKS_WALL.get()) {return AerialHellBlocks.CRACKED_STELLAR_STONE_BRICKS_WALL.get();}
        return null;
    }
}
