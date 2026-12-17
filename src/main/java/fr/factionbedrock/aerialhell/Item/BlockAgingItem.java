package fr.factionbedrock.aerialhell.Item;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

public abstract class BlockAgingItem extends WithInformationItem
{
    private final SoundEvent useSound;
    private final float useSoundPitch;

    public BlockAgingItem(Properties prop, SoundEvent useSound, float useSoundPitch)
    {
        super(prop);
        this.useSound = useSound;
        this.useSoundPitch = useSoundPitch;
    }

    @Override public InteractionResult use(Level level, Player player, InteractionHand hand)
    {
        BlockPos origin = player.blockPosition();
        if (player.isCreative())
        {
            this.ageRandomBlocks(level, origin, this.getChance());
            player.playSound(this.useSound, 1.0F, this.useSoundPitch);
            player.getCooldowns().addCooldown(player.getItemInHand(hand), 10);
            return InteractionResult.CONSUME;
        }
        else
        {
            return InteractionResult.PASS;
        }
    }

    protected void ageRandomBlocks(Level level, BlockPos origin, float chance)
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
                    if (setPos.distSqr(origin) < range * range && level.getRandom().nextFloat() < chance)
                    {
                        this.tryAgingBlock(level, setPos);
                    }
                }
            }
        }
    }

    protected void tryAgingBlock(Level level, BlockPos pos)
    {
        BlockState previousBlockState = level.getBlockState(pos);
        @Nullable BlockState nextBlockState = getNextBlockState(previousBlockState);

        if (nextBlockState != null) {level.setBlockAndUpdate(pos, nextBlockState);}
    }

    @Nullable protected BlockState getNextBlockState(BlockState previousBlockState)
    {
        Block previousBlock = previousBlockState.getBlock();
        @Nullable Block nextBlock = getNextBlock(previousBlock);
        if (nextBlock == null || nextBlock == previousBlock) {return null;} //core protected blocks without variant give themselves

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

    //of each block in range to age, per right click
    protected abstract float getChance();

    //null or the block itself when it has no aged variant
    @Nullable protected abstract Block getNextBlock(Block previousBlock);
}
