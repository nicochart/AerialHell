package fr.factionbedrock.aerialhell.Entity.MultipartEntity;

import fr.factionbedrock.aerialhell.Entity.BaseMobEntityInterface;
import fr.factionbedrock.aerialhell.Util.DebugHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.Map;
import java.util.UUID;

public interface MasterPartEntity extends BaseMobEntityInterface
{
    int MAX_TICKS_IN_INVALID_SITUATION = 5;
    int SEMI_DETACHED_PART_MAX_MISSING_TICKS = PartEntity.SEMI_DETACHED_MAX_TICKS_WITHOUT_MASTER + 100;

    /* ---------------------------------------------------- */
    /* ---------- Methods needing implementation ---------- */
    /* ---------------------------------------------------- */
    //You will also need to implement getSelf() from BaseEntityInterface

    Map<String, PartInfo> getPartInfoMap();
    /* ---------------------------------------------------- */
    /* ---------------------------------------------------- */
    /* ---------------------------------------------------- */

    /* ----------------------------------------------- */
    /* -------- Delegate methods needing call -------- */
    /* ----------------------------------------------- */
    default void partEntityTick() //call in tick()
    {
        if (!this.getSelf().isAlive()) {return;}
        //master created without finalizeSpawn (for example by /summon with nbt) : parts summoned now (a reset would spawn a new master, losing the nbt)
        if (!this.getLevel().isClientSide() && this.hasNeverHadParts()) {this.summonChildParts();}
        for (PartInfo partInfo : this.getPartInfoMap().values())
        {
            if (partInfo.getStatus() == PartStatus.DEAD || partInfo.getStatus() == PartStatus.FULLY_DETACHED) {continue;} //dead & fully detached parts are no longer expected
            PartEntity synchedPartEntity = this.syncPart(partInfo); //server-client part sync
            if (synchedPartEntity == null || synchedPartEntity.getSelf().isRemoved())
            {
                partInfo.incrementTicksInInvalidSituation();
                //only a missing attached part is an invalid situation : a semi detached part can be far away or unloaded, the master just tries to find it back
                //server side only : master's part status is not synced, the client can't know if the part is semi detached
                boolean canBeInvalidSituation = partInfo.getStatus() == PartStatus.ATTACHED && !this.getLevel().isClientSide();
                if (canBeInvalidSituation && partInfo.getTicksInInvalidSituation() > MAX_TICKS_IN_INVALID_SITUATION)  //should not happen if part is not removed or if the uuid changed (if the entity is loaded from a structure nbt for example)
                {
                    //DebugHelper.sendDebugMessage(this.getLevel(), "Master Part : invalid situation with child part "+partInfo.getName(), true); //temporary debug TODO remove
                    boolean shouldBreak = this.reactToInvalidSituationWithPart(partInfo);
                    if (shouldBreak) {break;}
                }
                //semi detached part missing for too long : considered dead (it probably died while the master was not loaded)
                //if it was only unloaded, it will die by itself when loaded back (no master found, see PartEntity semiDetachedPartTick)
                if (partInfo.getStatus() == PartStatus.SEMI_DETACHED && !this.getLevel().isClientSide() && partInfo.getTicksInInvalidSituation() > this.getSemiDetachedPartMaxMissingTicks())
                {
                    //DebugHelper.sendDebugMessage(this.getLevel(), "Master Part : semi detached child part "+partInfo.getName()+" missing for too long, considered dead", true); //temporary debug TODO remove
                    partInfo.setStatus(PartStatus.DEAD);
                    this.forgetChildPart(partInfo);
                    continue;
                }
                this.tryToFindBackPart(partInfo);
            }
            else
            {
                partInfo.resetTicksInInvalidSituation();

                //below sometimes happens client-side. If player is far-away,
                MasterPartEntity partMaster = synchedPartEntity.getMaster();
                if (partMaster == null || partMaster.getId() != this.getId()) {synchedPartEntity.setMasterRaw(this);}

                if (!this.getLevel().isClientSide()) {this.checkPartStatus(partInfo, synchedPartEntity);}
            }
        }
    }

    default void partHurtServer(boolean superDamaged, ServerLevel level, DamageSource source, float amount) //call in hurtServer(level, source, amount)
    {
        if (superDamaged && this.getSelf().isDeadOrDying()) {this.onHurtCausingDeath();}
        else if (superDamaged)
        {
            //attacking other (attached) parts just for attack animation (red overlay)
            for (PartInfo partInfo : this.getPartInfoMap().values())
            {
                if (partInfo.getStatus() == PartStatus.ATTACHED) {falseAttackForRedAnimation(partInfo.getPart(), level, source);}
            }
        }
    }

    @Nullable default SpawnGroupData finalizePartSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData spawnData) //call in finalizeSpawn(level, difficulty, reason, spawnData)
    {
        this.summonChildParts();
        return spawnData;
    }

    default void partAiStep() //call in aiStep()
    {
        if (this.getLevel().isClientSide())
        {
            this.fixPartsXRot();
        }
        else
        {
            this.setPartsPos(this.getX(), this.getY(), this.getZ());
            this.setPartsRotation();
        }
    }

    default void partAddAdditionalSaveData(ValueOutput valueOutput) //call in addAdditionalSaveData(valueOutput)
    {
        valueOutput.putFloat("master_body_rot", this.getSelf().yBodyRot);

        for (PartInfo partInfo : this.getPartInfoMap().values())
        {
            PartEntity part = partInfo.getPart();
            if (part != null)
            {
                valueOutput.putString(partInfo.getName() + "_uuid", part.getSelf().getStringUUID());
            }
            valueOutput.putString(partInfo.getName() + "_status", partInfo.getStatus().name());
        }
    }

    default void partReadAdditionalSaveData(ValueInput valueInput) //call in readAdditionalSaveData(valueInput)
    {
        this.getSelf().yBodyRot = valueInput.getFloatOr("master_body_rot", 0);
        
        for (PartInfo partInfo : this.getPartInfoMap().values())
        {
            if (valueInput.getString(partInfo.getName() +"_uuid").isPresent())
            {
                this.setPartStringUUID(partInfo, valueInput.getString(partInfo.getName() +"_uuid").get());
            }
            partInfo.setStatus(PartStatus.byName(valueInput.getStringOr(partInfo.getName() + "_status", PartStatus.ATTACHED.name())));
        }
    }

    default boolean partCanBePushedBy(Entity other) //call in push(entity) and if return false, do nothing
    {
        return !other.is(this.getSelf());
    }

    default boolean recognizesChildPart(Entity potentialChild) //call in is(entity)
    {
        if (!(potentialChild instanceof PartEntity)) {return false;}
        for (PartInfo partInfo : this.getPartInfoMap().values())
        {
            PartEntity part = partInfo.getPart();
            if (part != null && part == potentialChild) {return true;}
        }
        return false;
    }
    /* ----------------------------------------------- */
    /* ----------------------------------------------- */
    /* ----------------------------------------------- */

    /* --------------------------------------------------------------------- */
    /* ------- Other methods to override for specific part behaviors ------- */
    /* --------------------------------------------------------------------- */
    default MasterInvalidSituationBehavior getInvalidSituationBehavior() {return MasterInvalidSituationBehavior.RESET;}

    //a semi detached part not found for too long is considered dead. keep it greater than parts' getSemiDetachedMaxTicksWithoutMaster()
    default int getSemiDetachedPartMaxMissingTicks() {return SEMI_DETACHED_PART_MAX_MISSING_TICKS;}

    default Vec3 adjustPartOffset(PartInfo partInfo, PartEntity partEntity, Vec3 masterPos, Vec3 unadjustedPosOffset)
    {
        return unadjustedPosOffset;
    }

    default void tickHeadPartRotation(PartInfo partInfo)
    {
        if (partInfo.getPart() == null) {return;}
        Mob part = partInfo.getPart().getSelf();
        Mob self = this.getSelf();
        part.yBodyRotO = part.yBodyRot;
        part.yHeadRotO = part.yHeadRot;

        part.yBodyRot = self.yHeadRot; //the whole "body" is head
        part.yHeadRot = self.yHeadRot;
        part.setXRot(self.getXRot());
        part.setYRot(self.getYRot());
    }

    default void tickNonHeadPartRotation(PartInfo partInfo)
    {
        if (partInfo.getPart() == null) {return;}
        Mob part = partInfo.getPart().getSelf();
        Mob self = this.getSelf();
        part.yBodyRotO = part.yBodyRot;
        part.yHeadRotO = part.yHeadRot;

        part.yBodyRot = self.yBodyRot;
        part.yHeadRot = self.yBodyRot; //non-head part : head rotation = body rotation (with master head rotation, client side part body rotation would follow master head)
        part.setXRot(self.getXRot());
        part.setYRot(self.yBodyRot);
        part.xRotO = part.getXRot();
    }

    default void onPartSummoned(PartInfo partInfo) {} //additional things to do when part is summoned (write data, set values, for example)
    /* --------------------------------------------------------------------- */
    /* --------------------------------------------------------------------- */
    /* --------------------------------------------------------------------- */

    /* ----------------------------------------------------------- */
    /* -------- Other utility methods (for the interface) -------- */
    /* ----------------------------------------------------------- */
    default @Nullable String getPartStringUUID(PartInfo part) {return part.getPartUUID();}
    default void setPartStringUUID(PartInfo part, String uuid) {part.setPartUUID(uuid);}

    default PartEntity getPartRaw(PartInfo partInfo) {return partInfo.getPart();}
    default void setPartRaw(PartInfo partInfo, PartEntity part) {partInfo.setPart(part);}

    default int getPartEntityId(PartInfo part) {return this.getEntityData().get(part.getIdData());}
    default boolean hasPartEntityId(PartInfo part) {return this.getPartEntityId(part) != 0;}
    default void setPartEntityId(PartInfo part, int entityId) {this.getEntityData().set(part.getIdData(), entityId);}

    private boolean tryToFindBackPart(PartInfo partInfo)
    {
        this.setPartRaw(partInfo, this.getPartByUUID(this.getPartStringUUID(partInfo)));
        if (this.getPartRaw(partInfo) != null)
        {
            this.setPartEntityId(partInfo, this.getPartRaw(partInfo).getId());
            this.getPartRaw(partInfo).setMaster(this);
            return true; //return true if part is found
        }
        return false; //return false if part is still not found
    }

    @Nullable default PartEntity getPartByUUID(@Nullable String stringUUID)
    {
        if (stringUUID == null) {return null;}

        Entity entity = this.getLevel().getEntity(UUID.fromString(stringUUID));
        return entity instanceof PartEntity foundPart ? foundPart : null;
    }

    private void onHurtCausingDeath()
    {
        //kill other parts (attached & semi detached)
        for (PartInfo partInfo : this.getPartInfoMap().values())
        {
            PartEntity part = partInfo.getPart();
            if (part != null && (partInfo.getStatus() == PartStatus.ATTACHED || partInfo.getStatus() == PartStatus.SEMI_DETACHED)) {part.killPart();}
        }
    }

    default void semiDetachChildPart(PartInfo partInfo) //server side. the part becomes independent, but stays linked to the master (see PartStatus)
    {
        partInfo.setStatus(PartStatus.SEMI_DETACHED);
        PartEntity part = partInfo.getPart();
        if (part != null) {part.setPartStatus(PartStatus.SEMI_DETACHED);} //if the part is not loaded, its status is corrected when found back (see checkPartStatus)
    }

    //server side. the part becomes fully independent : master and part forget each other (see PartStatus)
    //the part needs to be loaded : the master forgets its uuid, an unloaded part can't be found back to get its status corrected
    default void fullyDetachChildPart(PartInfo partInfo)
    {
        partInfo.setStatus(PartStatus.FULLY_DETACHED);
        PartEntity part = partInfo.getPart();
        if (part != null)
        {
            part.setPartStatus(PartStatus.FULLY_DETACHED);
            part.forgetMaster();
        }
        this.forgetChildPart(partInfo);
    }

    private void forgetChildPart(PartInfo partInfo) //no reference, no synced id, no saved uuid : the part can't be found back
    {
        this.setPartRaw(partInfo, null);
        this.setPartEntityId(partInfo, 0);
        this.setPartStringUUID(partInfo, null);
        partInfo.resetTicksInInvalidSituation();
    }

    default void killChildPart(PartInfo partInfo) //server side. the part dies, without killing the master, and is no longer expected
    {
        partInfo.setStatus(PartStatus.DEAD);
        PartEntity part = partInfo.getPart();
        if (part != null)
        {
            part.setPartStatus(PartStatus.DEAD);
            part.killPart();
        }
    }

    default void discardChildPart(PartInfo partInfo) //server side. the part is removed (no death animation), without killing the master, and is no longer expected
    {
        partInfo.setStatus(PartStatus.DEAD);
        PartEntity part = partInfo.getPart();
        if (part != null) {part.getSelf().discard();}
    }

    //server side : master's part status. client side : part's synced status (master's part status is not synced)
    default boolean isPartAttached(PartInfo partInfo)
    {
        if (this.getLevel().isClientSide()) {return partInfo.getPart() == null || partInfo.getPart().getPartStatus() == PartStatus.ATTACHED;}
        else {return partInfo.getStatus() == PartStatus.ATTACHED;}
    }

    //server side. master's part status is the reference : the part status is corrected if both are inconsistent (part and master not saved at the same time, for example)
    private void checkPartStatus(PartInfo partInfo, PartEntity part)
    {
        if (partInfo.getStatus() == PartStatus.SEMI_DETACHED && part.getSelf().isDeadOrDying()) //semi detached part died (own health reached 0, or too far from the master)
        {
            partInfo.setStatus(PartStatus.DEAD);
            part.setPartStatus(PartStatus.DEAD);
        }
        else if (part.getPartStatus() != partInfo.getStatus())
        {
            //DebugHelper.sendDebugMessage(this.getLevel(), "Master Part : inconsistent status with child part "+partInfo.getName()+" (master : "+partInfo.getStatus()+", part : "+part.getPartStatus()+"), part status corrected", true); //temporary debug TODO remove
            part.setPartStatus(partInfo.getStatus());
        }
    }

    private static void falseAttackForRedAnimation(@Nullable PartEntity part, ServerLevel level, DamageSource source)
    {
        if (part != null)
        {
            part.partDoHurtServer(level, source, 0.5F, true);
            part.getSelf().heal(0.5F);
        }
    }

    //if the part is not found (for example after being placed with a structure nbt, or if the part was deleted for whatever reason)
    //returns true if other parts are impacted by the reaction
    default boolean reactToInvalidSituationWithPart(PartInfo part)
    {
        return switch (this.getInvalidSituationBehavior())
        {
            case NONE -> false;
            case PART_RESPAWN ->
            {
                this.trySummonAndRegisterPart(part); //only reset the part. Can cause sync problem.
                yield false;
            }
            case RESET ->
            {
                this.resetSelf(); //full reset is the best to do to avoid unsync animation.
                yield true;
            }
        };
    }

    //this master is replaced by a new one, with new attached parts (fresh entities : no unsync animation)
    //the new master loads this master saved data, uuid included, like after a world reload : health, phase... are kept, links to this master (by uuid) stay valid
    //only the attached parts references are dropped from the data, so that the new master summons new ones. semi detached parts are kept : the new master finds them back by uuid
    default void resetSelf()
    {
        if (!(this.getLevel() instanceof ServerLevel serverLevel)) {return;}

        Entity self = this.getSelf();
        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, serverLevel.registryAccess());
        self.saveWithoutId(output);
        CompoundTag savedData = output.buildResult();
        for (PartInfo partInfo : this.getPartInfoMap().values())
        {
            if (partInfo.getStatus() == PartStatus.ATTACHED) {savedData.remove(partInfo.getName() + "_uuid");}
        }

        @Nullable Entity entity = self.getType().create(serverLevel, EntitySpawnReason.LOAD);
        if (!(entity instanceof MasterPartEntity newMaster)) {return;}
        entity.load(TagValueInput.create(ProblemReporter.DISCARDING, serverLevel.registryAccess(), savedData));

        //old attached parts & old master removed first : their uuid is free for the new master
        for (PartInfo partInfo : this.getPartInfoMap().values())
        {
            PartEntity part = partInfo.getPart();
            if (part != null && partInfo.getStatus() == PartStatus.ATTACHED) {part.getSelf().setRemoved(Entity.RemovalReason.DISCARDED);}
        }
        self.setRemoved(Entity.RemovalReason.DISCARDED);
        serverLevel.addFreshEntity(entity);

        for (PartInfo partInfo : newMaster.getPartInfoMap().values())
        {
            if (partInfo.getStatus() == PartStatus.ATTACHED) {newMaster.trySummonAndRegisterPart(partInfo);}
        }
    }

    default void summonChildParts()
    {
        for (PartInfo partInfo : this.getPartInfoMap().values())
        {
            this.trySummonAndRegisterPart(partInfo);
        }
    }

    //no part known (reference, synced id or saved uuid) and no part status change (dead, detached) : the parts were never summoned
    default boolean hasNeverHadParts()
    {
        for (PartInfo partInfo : this.getPartInfoMap().values())
        {
            if (this.getPartRaw(partInfo) != null || this.hasPartEntityId(partInfo) || this.getPartStringUUID(partInfo) != null || partInfo.getStatus() != PartStatus.ATTACHED) {return false;}
        }
        return true;
    }

    default void trySummonAndRegisterPart(PartInfo partInfo)
    {
        PartEntity partEntity = this.summonPart(partInfo);
        if (partEntity != null)
        {
            this.setPartRaw(partInfo, partEntity);
            this.setPartEntityId(partInfo, partEntity.getId());
            this.onPartSummoned(partInfo);
        }
    }

    default PartEntity summonPart(PartInfo part)
    {
        Mob master = this.getSelf();
        Entity entity = part.getType().create(this.getLevel(), EntitySpawnReason.NATURAL);
        if (entity instanceof PartEntity summonedPart)
        {
            if (master.isPersistenceRequired() && summonedPart instanceof Mob mobEntity) {mobEntity.setPersistenceRequired();}
            summonedPart.setCustomName(master.getCustomName());
            summonedPart.setPermanentlyInvulnerable(master.isInvulnerable());
            summonedPart.setMaster(this);
            summonedPart.getSelf().snapTo(this.getX() + part.getUnrotatedRelativePositionOffset().x, this.getY() + part.getUnrotatedRelativePositionOffset().y, this.getZ() + part.getUnrotatedRelativePositionOffset().z, this.getSelf().getYRot(), this.getSelf().getXRot());
            this.getLevel().addFreshEntity(summonedPart.getSelf());
            return summonedPart;
        }
        else {return null;}
    }

    @Nullable default PartEntity syncPart(PartInfo partInfo)
    {
        int partId = this.getPartEntityId(partInfo);
        if (!this.hasPartEntityId(partInfo)) {return null;}
        else if (this.getLevel().isClientSide()) //Client side
        {
            PartEntity currentPart = this.getPartRaw(partInfo);
            if (currentPart != null && currentPart.getId() == partId) //if client cached target exists & is valid (same id as synced id)
            {
                return currentPart;
            }
            else //trying to update part
            {
                Entity entity = this.getLevel().getEntity(partId);
                if (entity instanceof PartEntity partEntity)
                {
                    this.setPartRaw(partInfo, partEntity);
                    return partEntity;
                }
                else {return null;}
            }
        }
        else //Server side
        {
            return getPartRaw(partInfo);
        }
    }

    default void setPartsPos(double masterX, double masterY, double masterZ)
    {
        //do not try to set pos of another entity on client side. Let server side do.
        //null getAllParts happens on entity creation (when constructor is called)
        if (this.getLevel().isClientSide() || this.getPartInfoMap() == null) {return;}
        for (PartInfo partInfo : this.getPartInfoMap().values())
        {
            if (!this.isPartAttached(partInfo)) {continue;} //detached parts move by themselves
            Vec3 partPos = this.calculatePartPos(partInfo, masterX, masterY, masterZ);
            if (partPos != null && partInfo.getPart() != null)
            {
                partInfo.getPart().setPos(partPos.x, partPos.y, partPos.z);
            }
        }
    }

    default void fixPartsXRot()
    {
        for (PartInfo partInfo : this.getPartInfoMap().values())
        {
            if (this.isPartAttached(partInfo)) {this.fixPartXRot(partInfo);}
        }
    }

    default void fixPartXRot(PartInfo partInfo)
    {
        //client-side, by default (if you don't call this method for all parts), if a multi-part entity was already present after disconnect-reconnect,
        //the interpolator loops setting xRot to 0 if you don't set xRot0 to xRot.
        //to avoid this problem, need to manually set xRot0 to the right value.
        if (partInfo.getPart() == null) {return;}
        partInfo.getPart().getSelf().setXRot(this.getSelf().getXRot());
        partInfo.getPart().getSelf().xRotO = this.getSelf().xRotO;
    }

    default void setPartsRotation()
    {
        for (PartInfo partInfo : this.getPartInfoMap().values())
        {
            if (this.isPartAttached(partInfo)) {this.tickPartRotation(partInfo);}
        }
    }

    default void tickPartRotation(PartInfo partInfo)
    {
        if (partInfo.isHead())
        {
            this.tickHeadPartRotation(partInfo);
        }
        else
        {
            this.tickNonHeadPartRotation(partInfo);
        }
    }

    @Nullable default Vec3 calculatePartPos(PartInfo partInfo, double masterX, double masterY, double masterZ)
    {
        PartEntity part = partInfo.getPart();
        Vec3 offset = partInfo.getUnrotatedRelativePositionOffset();
        if (part != null)
        {
            Vec3 adjustedOffset = this.adjustPartOffset(partInfo, part, new Vec3(masterX, masterY, masterZ), offset);
            Vec3 partRelativePos = this.toRotatedPos(adjustedOffset);
            return new Vec3(masterX + partRelativePos.x, masterY + partRelativePos.y, masterZ + partRelativePos.z);
        }
        return null;
    }

    default float calculateXRotFromOriginToTarget(Vec3 origin, Vec3 target)
    {
        double x = origin.x, y = origin.y, z = origin.z;
        double tx = target.x, ty = target.y, tz = target.z;
        double dx = x - tx;
        double dy = y - ty;
        double dz = z - tz;
        double xzDistance = Math.sqrt(dx * dx + dz * dz);
        return (float)(Math.atan2(dy, xzDistance) * (180F / Math.PI));
    }
    /* ----------------------------------------------------------- */
    /* ----------------------------------------------------------- */
    /* ----------------------------------------------------------- */

    enum MasterInvalidSituationBehavior{RESET, PART_RESPAWN, NONE}
}
