package fr.factionbedrock.aerialhell.Entity.Bosses.VoluciteWarden;

import fr.factionbedrock.aerialhell.Block.DungeonCores.DungeonCoreBlock;
import fr.factionbedrock.aerialhell.Registry.Misc.AerialHellTags;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.jetbrains.annotations.Nullable;

//anchored warden boss room core protection : when the warden dies, the volucite blocks around the boss room lose their core protection, like with a broken dungeon core
public class BossRoomCoreProtectionHandler
{
    //cube centered on the boss room sphere. its pieces go from 22 blocks below to 57 blocks above the warden room piece bottom, and up to 43 blocks from its center horizontally (openings in the corners)
    private static final int SPHERE_CENTER_HEIGHT = 17; //from the warden room piece bottom (boss_room/second_basement/center)
    private static final int RANGE = 95; //cube side : 47 blocks around the center, a few more than the sphere

    private final VoluciteWardenEntity warden;
    @Nullable private BoundingBox room; //boss room piece (the one the warden stands in), null outside a volucite castle

    public BossRoomCoreProtectionHandler(VoluciteWardenEntity warden) {this.warden = warden;}

    public void setRoom(@Nullable BoundingBox room) {this.room = room;}

    //server side, when the warden dies (see VoluciteWardenEntity.die)
    public void removeCoreProtection()
    {
        if (this.room == null || !(this.warden.level() instanceof ServerLevel level)) {return;}
        BlockPos sphereCenter = new BlockPos((this.room.minX() + this.room.maxX() + 1) / 2, this.room.minY() + SPHERE_CENTER_HEIGHT, (this.room.minZ() + this.room.maxZ() + 1) / 2);
        DungeonCoreBlock.setAreaProtected(level, sphereCenter, RANGE, AerialHellTags.Blocks.VOLUCITE_DUNGEON, false);
    }
}
