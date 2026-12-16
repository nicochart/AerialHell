package fr.factionbedrock.aerialhell.Block;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

//same logic as FlowerPotBlock, with crystals instead of plants
public class BasinBlock extends DecorativeBlock
{
    private static final VoxelShape FOOT = Shapes.or(Block.column(8.0D, 0.0D, 2.0D), Block.column(6.0D, 2.0D, 4.0D));
    private static final VoxelShape BOWL = Shapes.or(Block.column(12.0D, 4.0D, 7.0D), Block.column(16.0D, 7.0D, 11.0D));
    private static final VoxelShape SHAPE = Shapes.or(FOOT, BOWL); //no hitbox for the crystals

    @Nullable private final Supplier<BasinBlock> emptyBasin; //null for an empty basin
    @Nullable private final Supplier<Item> crystal; //null for an empty basin
    private final List<BasinBlock> fullBasins = new ArrayList<>(); //only used by an empty basin

    public BasinBlock(Properties properties) {super(properties); this.emptyBasin = null; this.crystal = null;}

    public BasinBlock(Supplier<BasinBlock> emptyBasin, Supplier<Item> crystal, Properties properties)
    {
        super(properties);
        this.emptyBasin = emptyBasin;
        this.crystal = crystal;
        emptyBasin.get().fullBasins.add(this);
    }

    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {return SHAPE;}

    @Override protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult)
    {
        BasinBlock fullBasin = this.getFullBasin(stack);
        if (fullBasin == null) {return InteractionResult.TRY_WITH_EMPTY_HAND;}
        if (!this.isEmpty()) {return InteractionResult.CONSUME;}

        level.setBlockAndUpdate(pos, fullBasin.withPropertiesOf(state)); //stays waterlogged
        level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
        stack.consume(1, player);
        return InteractionResult.SUCCESS;
    }

    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult)
    {
        if (this.isEmpty()) {return InteractionResult.CONSUME;}

        ItemStack stack = new ItemStack(this.crystal.get());
        if (!player.addItem(stack)) {player.drop(stack, false, Prediction.PREDICTED);}

        level.setBlockAndUpdate(pos, this.getEmptyBasin().withPropertiesOf(state));
        level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
        return InteractionResult.SUCCESS;
    }

    @Override protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {return this.isEmpty() ? super.getCloneItemStack(level, pos, state, includeData) : new ItemStack(this.crystal.get());}

    private boolean isEmpty() {return this.emptyBasin == null;}

    private BasinBlock getEmptyBasin() {return this.isEmpty() ? this : this.emptyBasin.get();}

    @Nullable private BasinBlock getFullBasin(ItemStack stack)
    {
        for (BasinBlock fullBasin : this.getEmptyBasin().fullBasins) {if (stack.is(fullBasin.crystal.get())) {return fullBasin;}}
        return null;
    }
}
