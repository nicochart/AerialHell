package fr.factionbedrock.aerialhell.Block.CorruptionProtectors;

import fr.factionbedrock.aerialhell.BlockEntity.BiomeShifter;
import fr.factionbedrock.aerialhell.BlockEntity.ReactorBlockEntity;
import fr.factionbedrock.aerialhell.Client.Registry.AerialHellParticleTypes;
import fr.factionbedrock.aerialhell.Registry.AerialHellBlockEntities;
import fr.factionbedrock.aerialhell.Registry.AerialHellSoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import org.joml.Vector3d;

import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

public class ReactorBlock extends BiomeShifterBlock
{
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
    private ReactorBlock(BlockBehaviour.Properties settings) {this(settings, BiomeShifter.MAX_PROTECTION_DISTANCE, BiomeShifter.ShiftType.UNCORRUPT, null);}
    public ReactorBlock(BlockBehaviour.Properties settings, int fieldSize, BiomeShifter.ShiftType shiftType, @Nullable Supplier<Block> shiftedOrBrokenVariant)
    {
        super(settings, fieldSize, shiftType, shiftedOrBrokenVariant);
        this.registerDefaultState(this.stateDefinition.any().setValue(ACTIVE, Boolean.FALSE));
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {builder.add(ACTIVE);}

    @Nullable @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {return new ReactorBlockEntity(pos, state, this.fieldSize, this.shiftType, this.getShiftedOrBrokenVariant());}

    @Override public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult)
    {
        if (world.isClientSide) {return InteractionResult.SUCCESS;}
        else
        {
            this.openScreen(world, pos, player);
            return InteractionResult.CONSUME;
        }
    }

    protected void openScreen(Level world, BlockPos pos, Player player)
    {
        BlockEntity blockentity = world.getBlockEntity(pos);
        if (blockentity instanceof ReactorBlockEntity reactorBlockEntity)
        {
            player.openMenu(reactorBlockEntity);
        }
    }

    @Override public void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean moved)
    {
        if (!state.is(newState.getBlock()) && world.getBlockEntity(pos) instanceof Container container)
        {
            Containers.dropContents(world, pos, container);
            world.updateNeighbourForOutputSignal(pos, this);
        }
        super.onRemove(state, world, pos, newState, moved);
    }

    //sent from server because client side do not have access to activeTimer update (always 0)
    public static void tickParticleAndSoundAnimation(ServerLevel world, BlockState state, BlockPos pos, RandomSource rand, BiomeShifter.ShiftType shiftType)
    {
        if (state.getValue(ACTIVE) && world.getBlockEntity(pos) instanceof ReactorBlockEntity reactorBlockEntity)
        {
            float percentage = ((float) reactorBlockEntity.getActiveTimer()) / ReactorBlockEntity.MAX_ACTIVE_TIMER;
            int particleNumber = (int) (percentage * 4);
            double pixel = 0.0625D;
            Vector3d basePos = new Vector3d(pos.getX() + 0.5, pos.getY() + 3.5 * pixel,pos.getZ() + 0.5);
            double offsetx, offsetz, offsety = rand.nextFloat() * percentage * 8 * pixel;
            double baseHorizontalParticleOffset = 0.09 * percentage, verticalParticleOffset = 0.1 * percentage;
            double basePosOffset = 0.52;
            double speed = 0.1D + 0.1D * percentage;
            //face 1
            offsetx = basePosOffset; offsetz = 0.0;
            sendReactorParticles(world, new Vector3d(basePos).add(offsetx, offsety, offsetz), particleNumber, 0.0, verticalParticleOffset, baseHorizontalParticleOffset, speed, shiftType);
            //face 2
            offsetx = -basePosOffset; offsetz = 0.0;
            sendReactorParticles(world, new Vector3d(basePos).add(offsetx, offsety, offsetz), particleNumber, 0.0, verticalParticleOffset, baseHorizontalParticleOffset, speed, shiftType);
            //face 3
            offsetx = 0.0; offsetz = basePosOffset;
            sendReactorParticles(world, new Vector3d(basePos).add(offsetx, offsety, offsetz), particleNumber, baseHorizontalParticleOffset, verticalParticleOffset, 0.0, speed, shiftType);
            //face 4
            offsetx = 0.0; offsetz = -basePosOffset;
            sendReactorParticles(world, new Vector3d(basePos).add(offsetx, offsety, offsetz), particleNumber, baseHorizontalParticleOffset, verticalParticleOffset, 0.0, speed, shiftType);
        }
    }

    @Override public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random)
    {
        float randFloat = random.nextFloat();
        if (!state.getValue(ACTIVE) || randFloat > 0.9F) {return;}
        SoundEvent ambientSound = randFloat < 0.1F ? AerialHellSoundEvents.REACTOR_AMBIENT : AerialHellSoundEvents.REACTOR_AMBIENT_SHORT;
        level.playLocalSound(pos.getX() + 0.5F, pos.getY(), pos.getZ() + 0.5F, ambientSound, SoundSource.BLOCKS, 0.7F, 0.8F + random.nextFloat() * 0.6F, false);
    }

    public static void sendReactorParticles(ServerLevel world, Vector3d pos, int number, double xOffset, double yOffset, double zOffset, double speed, BiomeShifter.ShiftType type)
    {
        ParticleOptions particle = type == BiomeShifter.ShiftType.CORRUPT ? AerialHellParticleTypes.SHADOW_LIGHT : AerialHellParticleTypes.OSCILLATOR;
        world.sendParticles(particle, pos.x, pos.y, pos.z, number, xOffset, yOffset, zOffset, speed);
    }

    @Nullable @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type)
    {
        return world.isClientSide ? null : createTickerHelper(type, AerialHellBlockEntities.REACTOR, ReactorBlockEntity::tick);
    }
}
