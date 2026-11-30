package fr.factionbedrock.aerialhell.Entity.Bosses.VoluciteWarden;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

//anchored warden boss room core lights : 8 invisible light blocks (vanilla light, level 15), one in each corner of the core main cube (4x4x4 blocks), inside the core
//placed once the warden stands at its place (room center, on the ground), removed when the warden dies (its core explodes)
//only air is replaced : a block at one of these positions stays as it is
public class BossRoomCoreLightsHandler
{
    private static final BlockState CORE_LIGHT = Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 15);
    private static final double CORNER_OFFSET = 1.5D; //corner blocks centers, from the core center. in the boss room, the core main cube is aligned with the blocks

    private final VoluciteWardenEntity warden;
    @Nullable private BoundingBox room; //boss room piece (the one the warden stands in), null outside a volucite castle
    private boolean lightsPlaced; //not saved : after a reload, missing lights are placed again

    public BossRoomCoreLightsHandler(VoluciteWardenEntity warden) {this.warden = warden;}

    public void setRoom(@Nullable BoundingBox room)
    {
        if (Objects.equals(room, this.room)) {return;}
        this.room = room;
        this.lightsPlaced = false;
    }

    public void tick()
    {
        if (this.lightsPlaced || this.room == null || !this.warden.onGround() || this.warden.isInDeadOrDyingPhase() || !(this.warden.level() instanceof ServerLevel level)) {return;}
        List<BlockPos> corners = this.getCornerPositions();
        if (!corners.stream().allMatch(level::isLoaded)) {return;} //tried again next tick
        for (BlockPos pos : corners)
        {
            if (level.getBlockState(pos).isAir()) {level.setBlock(pos, CORE_LIGHT, Block.UPDATE_CLIENTS);}
        }
        this.lightsPlaced = true;
    }

    //server side, when the warden dies (see VoluciteWardenEntity.die)
    public void removeLights()
    {
        if (this.room == null || !(this.warden.level() instanceof ServerLevel level)) {return;}
        for (BlockPos pos : this.getCornerPositions())
        {
            if (level.isLoaded(pos) && level.getBlockState(pos).is(Blocks.LIGHT)) {level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);}
        }
    }

    //the 8 corner blocks of the core main cube, around the real core center (see VoluciteWardenEntity.getCoreLightningStartPos)
    private List<BlockPos> getCornerPositions()
    {
        Vec3 coreCenter = this.warden.getCoreLightningStartPos();
        List<BlockPos> corners = new ArrayList<>(8);
        for (int corner = 0; corner < 8; corner++)
        {
            double dx = (corner & 1) == 0 ? -CORNER_OFFSET : CORNER_OFFSET, dy = (corner & 2) == 0 ? -CORNER_OFFSET : CORNER_OFFSET, dz = (corner & 4) == 0 ? -CORNER_OFFSET : CORNER_OFFSET;
            corners.add(BlockPos.containing(coreCenter.x + dx, coreCenter.y + dy, coreCenter.z + dz));
        }
        return corners;
    }
}
