package fr.factionbedrock.aerialhell.Item;

import fr.factionbedrock.aerialhell.Block.DungeonCores.*;
import fr.factionbedrock.aerialhell.Registry.AerialHellBlocks;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Block;

import javax.annotation.Nullable;

//placing mossy variant with 10% chance
public class BlockMosserItem extends BlockAgingItem
{
    public BlockMosserItem(Properties prop) {super(prop, SoundEvents.MOSS_PLACE, 1.0F);}

    @Override protected float getChance() {return 0.1F;}

    @Override @Nullable protected Block getNextBlock(Block previousBlock)
    {
        if (previousBlock instanceof CoreProtectedSlabBlock previousCoreProtectedSlabBlock) {return previousCoreProtectedSlabBlock.getMossyVariant();}
        else if (previousBlock instanceof CoreProtectedStairsBlock previousCoreProtectedStairsBlock) {return previousCoreProtectedStairsBlock.getMossyVariant();}
        else if (previousBlock instanceof CoreProtectedWallBlock previousCoreProtectedWallBlock) {return previousCoreProtectedWallBlock.getMossyVariant();}
        else if (previousBlock instanceof CoreProtectedBlock previousCoreProtectedBlock) {return previousCoreProtectedBlock.getMossyVariant();}
        else if (previousBlock == AerialHellBlocks.STELLAR_STONE.get()) {return AerialHellBlocks.MOSSY_STELLAR_STONE.get();}
        else if (previousBlock == AerialHellBlocks.STELLAR_STONE_SLAB.get()) {return AerialHellBlocks.MOSSY_STELLAR_STONE_SLAB.get();}
        else if (previousBlock == AerialHellBlocks.STELLAR_STONE_STAIRS.get()) {return AerialHellBlocks.MOSSY_STELLAR_STONE_STAIRS.get();}
        else if (previousBlock == AerialHellBlocks.STELLAR_STONE_WALL.get()) {return AerialHellBlocks.MOSSY_STELLAR_STONE_WALL.get();}
        else if (previousBlock == AerialHellBlocks.STELLAR_COBBLESTONE.get()) {return AerialHellBlocks.MOSSY_STELLAR_COBBLESTONE.get();}
        else if (previousBlock == AerialHellBlocks.STELLAR_COBBLESTONE_SLAB.get()) {return AerialHellBlocks.MOSSY_STELLAR_COBBLESTONE_SLAB.get();}
        else if (previousBlock == AerialHellBlocks.STELLAR_COBBLESTONE_STAIRS.get()) {return AerialHellBlocks.MOSSY_STELLAR_COBBLESTONE_STAIRS.get();}
        else if (previousBlock == AerialHellBlocks.STELLAR_COBBLESTONE_WALL.get()) {return AerialHellBlocks.MOSSY_STELLAR_COBBLESTONE_WALL.get();}
        else if (previousBlock == AerialHellBlocks.STELLAR_STONE_BRICKS.get()) {return AerialHellBlocks.MOSSY_STELLAR_STONE_BRICKS.get();}
        else if (previousBlock == AerialHellBlocks.STELLAR_STONE_BRICKS_SLAB.get()) {return AerialHellBlocks.MOSSY_STELLAR_STONE_BRICKS_SLAB.get();}
        else if (previousBlock == AerialHellBlocks.STELLAR_STONE_BRICKS_STAIRS.get()) {return AerialHellBlocks.MOSSY_STELLAR_STONE_BRICKS_STAIRS.get();}
        else if (previousBlock == AerialHellBlocks.STELLAR_STONE_BRICKS_WALL.get()) {return AerialHellBlocks.MOSSY_STELLAR_STONE_BRICKS_WALL.get();}
        return null;
    }
}
