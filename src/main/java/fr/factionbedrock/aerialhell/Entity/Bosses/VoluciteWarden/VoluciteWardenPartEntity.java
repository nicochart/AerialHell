package fr.factionbedrock.aerialhell.Entity.Bosses.VoluciteWarden;

import fr.factionbedrock.aerialhell.Entity.MultipartEntity.MasterPartInfo;
import fr.factionbedrock.aerialhell.Entity.MultipartEntity.PartEntity;
import fr.factionbedrock.aerialhell.Entity.MultipartEntity.PartStatus;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

public class VoluciteWardenPartEntity extends Monster implements PartEntity
{
    /* -- PartEntity fields -- */
    private static final EntityDataAccessor<Integer> MASTER_ID = SynchedEntityData.defineId(VoluciteWardenPartEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> PART_STATUS = SynchedEntityData.defineId(VoluciteWardenPartEntity.class, EntityDataSerializers.INT);
    private final MasterPartInfo MASTER = new MasterPartInfo(MASTER_ID, PART_STATUS);
    public static final double SEMI_DETACHED_MAX_DISTANCE_TO_MASTER = 48.0D;
    /* ----------------------- */

    public VoluciteWardenPartEntity(EntityType<? extends Monster> type, Level level)
    {
        super(type, level);
        this.lookControl = this.createPartLookControl();
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder builder)
    {
        super.defineSynchedData(builder);

        /* -- PartEntity synched data -- */
        builder.define(MASTER_ID, 0);
        builder.define(PART_STATUS, PartStatus.ATTACHED.ordinal());
        /* ----------------------------- */
    }

    @Override public boolean fireImmune() {return true;}
    @Override public boolean displayFireAnimation() {return false;}

    /* ------------------------------------------------------------------- */
    /* ---------- PartEntity : Interface methods implementation ---------- */
    /* ------------------------------------------------------------------- */
    @Override public Mob getSelf() {return this;}

    @Override public boolean partSuperHurtServer(ServerLevel level, DamageSource source, float amount) {return super.hurtServer(level, source, amount);}
    @Override public boolean isPartInvulnerableToBase(DamageSource damageSource) {return super.isInvulnerableToBase(damageSource) || this.isMadeInvulnerableByMaster(damageSource);}

    @Override public MasterPartInfo getMasterInfo() {return this.MASTER;}

    @Override public double getSemiDetachedMaxDistanceToMaster() {return SEMI_DETACHED_MAX_DISTANCE_TO_MASTER;}

    //secondary parts are invulnerable (can't hit them to hit master)
    //only the core, the head & arm segments aren't secondary (are "vulnerable")
    public boolean isSecondaryPart() {return true;}

    //kill & void damage are never blocked. a part without master (fully detached) is not concerned
    //dying warden (death animation) : every part is invulnerable, semi detached ones included
    private boolean isMadeInvulnerableByMaster(DamageSource damageSource)
    {
        if (damageSource.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || this.getMaster() == null || !(this.getMaster().getSelf() instanceof VoluciteWardenEntity warden)) {return false;}
        return warden.isInDeadOrDyingPhase() || (this.isSecondaryPart() && warden.areSecondaryPartsInvulnerable());
    }
    /* ------------------------------------------------------------------- */
    /* ------------------------------------------------------------------- */
    /* ------------------------------------------------------------------- */

    /* ----------------------------------------------------------------------------------------- */
    /* ---------- PartEntity : Superclass methods Overridden to delegate to interface ---------- */
    /* ----------------------------------------------------------------------------------------- */
    @Override public void push(Entity other) {if (this.canPartBePushedBy(other)) {super.push(other);}}
    //@Override public void tick() {this.onTick(); super.tick();} done above for both PartEntity & BeamAttackEntity

    @Override public final boolean hurtServer(ServerLevel level, DamageSource source, float amount) {return this.partDoHurtServer(level, source, amount, false);}

    @Override public boolean is(Entity other) {return super.is(other) || this.recognizesPart(other);}

    @Override public void die(DamageSource source) {super.die(this.getPartDeathSource(source));}
    @Override @Nullable public LivingEntity getKillCredit() {return this.getPartKillCredit(super.getKillCredit());}

    @Override protected BodyRotationControl createBodyControl() {return this.createPartBodyControl();}

    @Override public void tick()
    {
        this.partEntityTick();
        super.tick();
    }

    @Override protected void addAdditionalSaveData(ValueOutput valueOutput)
    {
        super.addAdditionalSaveData(valueOutput);
        this.childPartAddAdditionalSaveData(valueOutput);
    }

    @Override protected void readAdditionalSaveData(ValueInput valueInput)
    {
        super.readAdditionalSaveData(valueInput);
        this.childPartReadAdditionalSaveData(valueInput);
    }
    /* ----------------------------------------------------------------------------------------- */
    /* ----------------------------------------------------------------------------------------- */
    /* ----------------------------------------------------------------------------------------- */

    /* --------------------------------------------------------------------------------------------- */
    /* ----------- PartEntity : Superclass methods Overridden for part-specific behavior ----------- */
    /* --------------------------------------------------------------------------------------------- */
    @Override public boolean isPushable() {return false;}
    @Override public boolean isInWall() {return false;}
    @Override public boolean isAttackable() {return true;}
    @Override public boolean causeFallDamage(double fallDistance, float damageMultiplier, DamageSource damageSource) {return false;}
    @Override public boolean isNoGravity() {return this.getPartStatus() == PartStatus.ATTACHED && !this.isDeadOrDying();} //detached parts fall (override for flying parts)
    @Override public boolean isSilent() {return true;}
    @Override public boolean removeWhenFarAway(double distanceToClosestPlayer) {return false;}
    @Override public void knockback(double strength, double x, double z, DamageSource damageSource, float damage) {}
    @Override public void knockback(double strength, double x, double z, DamageSource damageSource, float damage, boolean comesFromEffect) {}
    /* --------------------------------------------------------------------------------------------- */
    /* --------------------------------------------------------------------------------------------- */
    /* --------------------------------------------------------------------------------------------- */

    public static AttributeSupplier.Builder registerAttributes()
    {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 100.0D)
                .add(Attributes.ARMOR, 1.0D)
                .add(Attributes.ATTACK_DAMAGE, 1.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.1D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 48.0D);
    }
}
