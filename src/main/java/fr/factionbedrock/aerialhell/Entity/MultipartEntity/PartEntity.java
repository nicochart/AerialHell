package fr.factionbedrock.aerialhell.Entity.MultipartEntity;

import fr.factionbedrock.aerialhell.Entity.BaseMobEntityInterface;
import fr.factionbedrock.aerialhell.Util.DebugHelper;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

public interface PartEntity extends BaseMobEntityInterface
{
    //You may also want to edit the entity xpReward for part entities

    int MAX_TICKS_IN_INVALID_SITUATION = 5;
    int SEMI_DETACHED_MAX_TICKS_WITHOUT_MASTER = 100;

    /* ---------------------------------------------------- */
    /* ---------- Methods needing implementation ---------- */
    /* ---------------------------------------------------- */
    //You will also need to implement getSelf() from BaseEntityInterface

    boolean partSuperHurtServer(ServerLevel level, DamageSource source, float amount); //override and return super.hurtServer(level, source, amount)
    boolean isPartInvulnerableToBase(DamageSource damageSource); //override and return super.isInvulnerableToBase(damageSource)

    MasterPartInfo getMasterInfo();
    /* ---------------------------------------------------- */
    /* ---------------------------------------------------- */
    /* ---------------------------------------------------- */

    /* ----------------------------------------------- */
    /* -------- Delegate methods needing call -------- */
    /* ----------------------------------------------- */
    default void partEntityTick() //call in tick()
    {
        switch (this.getPartStatus())
        {
            case ATTACHED -> this.attachedPartTick();
            case SEMI_DETACHED -> this.semiDetachedPartTick();
            case FULLY_DETACHED -> {if (this.getMasterRaw() != null) {this.setMasterRaw(null);}} //no master anymore (also forgotten client side, where the master id sync is not enough)
            case DEAD -> {} //killed by the master or dead while semi detached : no master check while dying
        }
    }

    default boolean partDoHurtServer(ServerLevel level, DamageSource source, float amount, boolean forceLocalDamage) //replace super.hurtServer(level, source, amount) call by this call with false "forceLocalDamage" (do not call super!)
    {
        if (forceLocalDamage) {return this.partSuperHurtServer(level, source, amount);}
        else
        {
            if (this.isInvulnerable() || this.isPartInvulnerableToBase(source) || this.getSelf().isDeadOrDying() || this.getPartStatus() == PartStatus.DEAD) {return false;}
            if (this.getPartStatus() == PartStatus.SEMI_DETACHED) {return this.semiDetachedPartHurtServer(level, source, amount);}
            if (this.getPartStatus() == PartStatus.FULLY_DETACHED) {return this.partSuperHurtServer(level, source, amount);} //own health only
            return this.tryRedirectHurtServerToMaster(level, source, amount);
        }
    }

    default void childPartAddAdditionalSaveData(ValueOutput valueOutput) //call in addAdditionalSaveData(valueOutput)
    {
        valueOutput.putString("part_status", this.getPartStatus().name());
    }

    default void childPartReadAdditionalSaveData(ValueInput valueInput) //call in readAdditionalSaveData(valueInput)
    {
        this.setPartStatus(PartStatus.byName(valueInput.getStringOr("part_status", PartStatus.ATTACHED.name())));
    }

    default boolean canPartBePushedBy(Entity other) //call as condition in push(entity)
    {
        if (this.getMaster() == null) {return true;}
        return !other.is(this.getMaster().getSelf());
    }

    default boolean recognizesPart(Entity other) //call in is(entity)
    {
        if (this.getMaster() == null) {return false;}
        return this.getMaster() == other || this.getMaster().recognizesChildPart(other);
    }

    default DamageSource getPartDeathSource(DamageSource source) {return this.isPartDeathAKill() ? source : new DamageSource(source.typeHolder());} //call in die(source) : super.die(this.getPartDeathSource(source)) - a part death is not a kill
    @Nullable default LivingEntity getPartKillCredit(@Nullable LivingEntity killCredit) {return this.isPartDeathAKill() ? killCredit : null;} //call & return in getKillCredit() : return this.getPartKillCredit(super.getKillCredit())

    default BodyRotationControl createPartBodyControl() {return new PartBodyRotationControl(this);} //return it in createBodyControl() (optional : for parts whose model turns with the body rotation, see PartBodyRotationControl)
    default LookControl createPartLookControl() {return new PartLookControl(this);} //set it as lookControl in the constructor (optional : for parts whose model uses the head pitch, see PartLookControl)
    /* ----------------------------------------------- */
    /* ----------------------------------------------- */
    /* ----------------------------------------------- */

    /* -------------------------------------------------------------- */
    /* -------- Other utility methods to eventually override -------- */
    /* -------------------------------------------------------------- */

    default void onPartDeath() {} //additional things to do when a part is killed, override if necessary

    //kill statistics, scoreboard & advancements : killing a part is not a kill, only killing its master is. a fully detached part is independent : its death is a kill
    default boolean isPartDeathAKill() {return this.getPartStatus() == PartStatus.FULLY_DETACHED;}

    default PartInvalidSituationBehavior getInvalidSituationBehavior() {return PartInvalidSituationBehavior.DISCARD;}

    default double getSemiDetachedMaxDistanceToMaster() {return 64.0D;} //a semi detached part dies if it is too far from its master
    default int getSemiDetachedMaxTicksWithoutMaster() {return SEMI_DETACHED_MAX_TICKS_WITHOUT_MASTER;} //a semi detached part dies if its master is not found for too long. keep it lower than master's getSemiDetachedPartMaxMissingTicks()
    default float getSemiDetachedDamageFractionToMaster() {return 0.25F;} //fraction of the damage taken by a semi detached part that is applied to its master
    /* -------------------------------------------------------------- */
    /* -------------------------------------------------------------- */
    /* -------------------------------------------------------------- */

    /* ----------------------------------------------------------- */
    /* -------- Other utility methods (for the interface) -------- */
    /* ----------------------------------------------------------- */
    //status set by the master (see PartStatus). parts without status data accessor are always attached
    //part status is synced (master's part status is not)
    default PartStatus getPartStatus()
    {
        EntityDataAccessor<Integer> statusData = this.getMasterInfo().getStatusData();
        return statusData != null ? PartStatus.byId(this.getEntityData().get(statusData)) : PartStatus.ATTACHED;
    }

    default void setPartStatus(PartStatus status)
    {
        EntityDataAccessor<Integer> statusData = this.getMasterInfo().getStatusData();
        if (statusData != null) {this.getEntityData().set(statusData, status.ordinal());}
    }

    private void attachedPartTick()
    {
        MasterPartEntity master = this.getMasterRaw();
        if (master == null || master.getSelf().isDeadOrDying() || master.getSelf().isRemoved() || !master.is(this.getSelf()))
        {
            this.incrementTicksInInvalidSituation();
            if (this.getTicksInInvalidSituation() > MAX_TICKS_IN_INVALID_SITUATION)
            {
                //DebugHelper.sendDebugMessage(this.getLevel(), "Child Part "+this.getSelf().getName().getString().replace("entity.aerialhell.", "")+": invalid situation with "+(master == null ? "null" : master.getSelf().isDeadOrDying() ? "dying" : master.getSelf().isRemoved() ? "removed" : "unrecognizing")+" master part", true); //temporary debug TODO remove
                this.reactToInvalidSituationWithMaster();
            }
            this.tryToFindBackMaster();
        }
        else {this.resetTicksInInvalidSituation();}
    }

    //semi detached part : independent, but still linked to its master. dies if the master dies, if too far from the master, or if the master is not found for too long
    private void semiDetachedPartTick()
    {
        MasterPartEntity master = this.getMasterRaw();
        if (master == null || master.getSelf().isRemoved())
        {
            this.tryToFindBackMaster(); //by synced id. after loading, the link is restored by the master (part found back by uuid)
            if (this.getLevel().isClientSide()) {return;}

            this.incrementTicksInInvalidSituation();
            if (this.getTicksInInvalidSituation() > this.getSemiDetachedMaxTicksWithoutMaster()) {this.killSemiDetachedPart();}
        }
        else if (!this.getLevel().isClientSide())
        {
            this.resetTicksInInvalidSituation();
            double maxDistance = this.getSemiDetachedMaxDistanceToMaster();
            boolean isMasterDead = master.getSelf().isDeadOrDying() || !master.is(this.getSelf()); //unrecognizing master : the part is no longer expected
            boolean isTooFar = this.getSelf().distanceToSqr(master.getSelf()) > maxDistance * maxDistance;
            if (isMasterDead || isTooFar) {this.killSemiDetachedPart();}
        }
    }

    private void killSemiDetachedPart()
    {
        this.setPartStatus(PartStatus.DEAD);
        this.killPart();
    }

    //semi detached part : takes the damage (own health, can die without killing the master)
    //a fraction of the damage is applied directly to the master's health (no hurt : no red overlay, no knockback, no sound...), only if it can't kill the master
    private boolean semiDetachedPartHurtServer(ServerLevel level, DamageSource source, float amount)
    {
        boolean damaged = this.partSuperHurtServer(level, source, amount);
        MasterPartEntity master = this.getMasterRaw();
        if (damaged && master != null && master.getSelf().isAlive() && !master.getSelf().isInvulnerableTo(level, source))
        {
            float masterHealth = master.getSelf().getHealth();
            float amountToMaster = amount * this.getSemiDetachedDamageFractionToMaster();
            if (masterHealth > amountToMaster) {master.getSelf().setHealth(masterHealth - amountToMaster);}
        }
        return damaged;
    }

    default void forgetMaster() //called by the master when fully detaching the part
    {
        this.setMasterRaw(null);
        this.setMasterId(0);
        this.resetTicksInInvalidSituation();
    }

    default EntityDataAccessor<Integer> getMasterIdData() {return this.getMasterInfo().getIdData();}
    default void setMasterRaw(MasterPartEntity master) {this.getMasterInfo().setMaster(master);}
    default @Nullable MasterPartEntity getMasterRaw() {return this.getMasterInfo().getMaster();}

    default int getTicksInInvalidSituation() {return this.getMasterInfo().getTicksInInvalidSituation();}
    default void incrementTicksInInvalidSituation() {this.getMasterInfo().incrementTicksInInvalidSituation();}
    default void resetTicksInInvalidSituation() {this.getMasterInfo().resetTicksInInvalidSituation();}

    default int getMasterId() {return this.getEntityData().get(this.getMasterIdData());}
    default boolean hasMasterId() {return this.getMasterId() != 0;}
    default void setMasterId(int entityId) {this.getEntityData().set(this.getMasterIdData(), entityId);}

    default void killPart()
    {
        this.onPartDeath();
        if (this.getLevel() instanceof ServerLevel serverLevel)
        {
            this.partDoHurtServer(serverLevel, this.getSelf().damageSources().fellOutOfWorld(), this.getSelf().getMaxHealth(), true);
        }
    }

    default boolean tryRedirectHurtServerToMaster(ServerLevel level, DamageSource source, float amount)
    {
        MasterPartEntity master = this.getMasterRaw();
        if (master == null || master.getSelf().isDeadOrDying()) {return this.partDoHurtServer(level, source, amount, true);} //if master can't receive hurtServer, hurt part instead
        return master.getSelf().hurtServer(level, source, amount);
    }

    //if the master is not found (for example after being placed with a structure nbt, or if the master was deleted for whatever reason)
    default void reactToInvalidSituationWithMaster()
    {
        switch (this.getInvalidSituationBehavior())
        {
            case NONE -> {}
            case DISCARD ->
            {
                if (!this.getLevel().isClientSide()) {this.getSelf().discard();}
            }
        }
    }

    private boolean tryToFindBackMaster()
    {
        MasterPartEntity master = this.getMasterByID();
        if (master == null || master.getSelf().isRemoved()) {return false;}
        else
        {
            this.setMasterRaw(master);
            return false;
        }
    }

    @Nullable default MasterPartEntity getMasterByID()
    {
        Entity entity = this.getLevel().getEntity(this.getMasterId());
        return entity instanceof MasterPartEntity masterEntity ? masterEntity : null;
    }

    @Nullable default MasterPartEntity getMaster() {return this.getMasterRaw();} //server-client sync is not necessary because sync is done once in onTick()
    default boolean setMaster(MasterPartEntity master)
    {
        boolean canSet = this.getMaster() == null;
        if (canSet)
        {
            this.setMasterRaw(master);
            this.setMasterId(master.getId());
        }
        return canSet;
    }
    /* ----------------------------------------------------------- */
    /* ----------------------------------------------------------- */
    /* ----------------------------------------------------------- */

    //attached part : body rot is the same as master body rot with no delay (not waiting head rotation to be stable)
    //the master sends its rotation to the part as head rotation. This control sets body rot to head rot immediately
    class PartBodyRotationControl extends BodyRotationControl
    {
        private final PartEntity part;

        public PartBodyRotationControl(PartEntity part)
        {
            super(part.getSelf());
            this.part = part;
        }

        @Override public void clientTick()
        {
            if (this.part.getPartStatus() == PartStatus.ATTACHED) {this.part.getSelf().yBodyRot = this.part.getSelf().getYHeadRot();}
            else {super.clientTick();} //detached parts move and turn by themselves
        }
    }

    //attached part : no pitch reset at each tick (vanilla look control resets it to 0) : the pitch is set by the master (see MasterPartEntity tickHeadPartRotation & tickNonHeadPartRotation)
    //with the reset, a part ticking after its master sends a 0 pitch to the client, applied by the client interpolation while the part moves (head pitch jerks)
    //look targets (setLookAt) still work
    class PartLookControl extends LookControl
    {
        private final PartEntity part;

        public PartLookControl(PartEntity part)
        {
            super(part.getSelf());
            this.part = part;
        }

        @Override protected boolean resetXRotOnTick() {return this.part.getPartStatus() != PartStatus.ATTACHED;} //detached parts look around by themselves
    }

    enum PartInvalidSituationBehavior{NONE, DISCARD}
}
