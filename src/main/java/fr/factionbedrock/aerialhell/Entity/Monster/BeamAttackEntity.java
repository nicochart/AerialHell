package fr.factionbedrock.aerialhell.Entity.Monster;

import fr.factionbedrock.aerialhell.Entity.AI.BeamingPhases;
import fr.factionbedrock.aerialhell.Registry.AerialHellDamageTypes;
import fr.factionbedrock.aerialhell.Registry.AerialHellSoundEvents;
import fr.factionbedrock.aerialhell.Registry.Misc.AerialHellTags;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;

import java.awt.*;
import java.util.Optional;

public interface BeamAttackEntity extends SyncedTargetEntity
{
    int DEFAULT_LOAD_COLOR = new Color(253, 0, 0).getRGB(); //red
    int DEFAULT_NORMAL_COLOR = new Color(115, 255, 255).getRGB(); //cyan
    int DEFAULT_OVERHEAT_COLOR = new Color(255, 251, 122).getRGB(); //yellow
    int DEFAULT_COLOR = new Color(255, 255, 255).getRGB(); //white

    /* ---------------------------------------------------- */
    /* ---------- Methods needing implementation ---------- */
    /* ---------------------------------------------------- */
    BeamAttackEntityInfo getBeamAttackEntityInfo();
    /* ---------------------------------------------------- */
    /* ---------------------------------------------------- */
    /* ---------------------------------------------------- */

    /* ----------------------------------------------- */
    /* -------- Delegate methods needing call -------- */
    /* ----------------------------------------------- */
    default void beamAttackTick() //call this in entity tick() method
    {
        this.syncedTargetEntityTick();

        if (!this.isBeaming())
        {
            //forcing client side beam target pos reinitialization on next beam use
            this.setBeamTargetPos(null);
            this.setPrevBeamTargetPos(null);
            this.setBeamEndPos(null);
            this.setPrevBeamEndPos(null);
            this.setBeamBlockEndPos(null);
            this.setPrevBeamBlockEndPos(null);
        }
        else //if (this.isBeaming())
        {
            //initializing beam pos if not done yet
            boolean needsInitialization = this.beamTargetPosNeedsInit();
            if (needsInitialization)
            {
                Vec3 targetInitialPos = this.getBeamTargetInitialPos();
                this.setBeamTargetPos(targetInitialPos);
                this.setPrevBeamTargetPos(targetInitialPos);
            }

            this.updateBeamPositions();
            this.displayParticles();
            this.updatePhaseTransitionTick();
            this.updateLoadConvergenceTick();
        }
    }
    /* ----------------------------------------------- */
    /* ----------------------------------------------- */
    /* ----------------------------------------------- */

    /* ---------------------------------------------------------------------------- */
    /* -------- Other methods to eventually override for specific behavior -------- */
    /* ---------------------------------------------------------------------------- */
    default boolean beamTargetPosNeedsInit() {return this.getPrevBeamTargetPos() == null || this.getBeamTargetPos() == null;}
    @NotNull default Vec3 getBeamTargetInitialPos()
    {
        if (this.getBeamAttackTarget() != null)
        {
            return this.getBeamAttackTarget().position().add(getBeamTargetPosOffset(this.getBeamAttackTarget()));
        }
        else {return this.getBeamTargetDefaultInitialPos();}
    }

    @NotNull default Vec3 getBeamTargetDefaultInitialPos()
    {
        return this.getSelf().getEyePosition().add(this.getSelf().getLookAngle().scale(5));
    }

    default float getMaxConvergenceAngle() {return 30.0F;}

    default float getBeamScale(int beamingPhase) {return beamingPhase == BeamingPhases.BEAMING_LOAD ? 0.3F : 1.0F;} //beam size multiplier

    //durations are in ticks
    default int getLoadConvergenceDuration() {return 0;} //set it to any positive int if you want a load animation (4 little beams converging)
    default int getOverheatTransitionDuration() {return 120;} //set it to 0 if you want no transition

    default int getBeamColor(int beamingPhase)
    {
        return switch (beamingPhase)
        {
            case 1 -> DEFAULT_LOAD_COLOR;
            case 2 -> DEFAULT_NORMAL_COLOR;
            case 3 -> DEFAULT_OVERHEAT_COLOR;
            default -> DEFAULT_COLOR; //fallback
        };
    }

    default SoundEvent getBeamLoadSound() {return AerialHellSoundEvents.ENTITY_VOLUCITE_GOLEM_BEAM_LOAD.get();} //will play on BeamAttackGoal activation. Default sound duration is 42 ticks, so using this sound, beam load duration should be 42 ticks.
    default SoundEvent getBeamStartSound() {return AerialHellSoundEvents.ENTITY_VOLUCITE_GOLEM_BEAM_START.get();} //will start playing after beamingLoadDuration (first parameter of goal)
    default SoundEvent getBeamLoopSound() {return AerialHellSoundEvents.ENTITY_VOLUCITE_GOLEM_BEAM_LOOP.get();} //will start playing at same time as start sound and will repeat each beamLoopSoundLength (below) ticks

    //real loop sound length is 78, two loop sounds overlap.
    //so beam total duration should be (load length) 42 + a multiple of 60 (to align with loop sound) + a bit less than 18 (a bit less than overlap duration because during overlap the volume decreases).
    //example in VoluciteWardenHeadEntity
    //real loop duration = repeat interval + overlap
    default int getBeamLoopSoundRepeatInterval() {return 60;}
    default int getBeamLoopSoundOverlap() {return 18;} //real duration - repeat interval; currently unused

    default boolean isBeamSilent() {return this.getSelf().isSilent();}

    default boolean canBeamHitEntity(LivingEntity entity) {return true;}
    default boolean canBeamBeAbsorbedBy(Entity entity) {return entity.is(AerialHellTags.Entities.ABSORBS_BEAMS);}
    default Entity getImmediateBeamSource() {return this.getSelf();}
    default Entity getTrueBeamSource() {return this.getSelf();}
    default ResourceKey<DamageType> getBeamDamageType() {return AerialHellDamageTypes.GOLEM_BEAM;}
    default float getBaseDamage() {return 6.0F;} //normal phase damage (damage to players is scaled with difficulty by vanilla)
    default float getOverheatDamageBonus() {return 2.0F;} //overheat phase damage = base damage + overheat bonus
    default void onStartBeaming(int beamingDuration) {this.getSelf().addEffect(new MobEffectInstance(MobEffects.SLOWNESS, beamingDuration, 2, false, false));}
    default void onStopBeaming() {this.getSelf().removeEffect(MobEffects.SLOWNESS);}

    default float getMaxBeamLength() {return 30.0F;}
    default float getAbsorbedBeamMaxDepth() {return 0.5F;}
    default Vec3 getBeamStartPos() {return this.getBeamStartPos(1.0F);}
    default Vec3 getBeamStartPos(float partialTick) {return this.getBeamStartPos(this.getSelf().getEyePosition(partialTick), partialTick);}
    default Vec3 getBeamStartPos(Vec3 eyePos, float partialTick) {return eyePos;} //override this method, adding offset, if you want to move beam start pos
    default Vec3 getBeamTargetPosOffset(Entity target) {return new Vec3(0, target.getBoundingBox().getYsize() * 0.75F, 0);}

    @Nullable default ParticleOptions getBeamParticles()
    {
        if (this.isBeamingLoadingPhase() || this.isBeamingOffPhase()) {return null;}
        return this.isBeamingNormalPhase() ? ParticleTypes.CRIMSON_SPORE : ParticleTypes.DUST_PLUME;
    }
    default float getParticleChance() {return 0.05F;}
    /* ---------------------------------------------------------------------------- */
    /* ---------------------------------------------------------------------------- */
    /* ---------------------------------------------------------------------------- */
    default float getBeamScale() {return this.getBeamScale(this.getBeamingPhase());}
    static float getBeamHitRadius(float beamScale) {return 0.105F * beamScale;}

    default int getBeamLoadConvergenceTick() {return this.getBeamAttackEntityInfo().loadConvergenceTick;}
    default int getBeamPrevLoadConvergenceTick() {return this.getBeamAttackEntityInfo().prevLoadConvergenceTick;}

    default float getBeamConvergenceAngle(float partialTick)
    {
        if (!this.isBeamingLoadingPhase() || this.getLoadConvergenceDuration() < 1) {return 0.0F;}

        float exactTick = Mth.lerp(partialTick, this.getBeamPrevLoadConvergenceTick(), this.getBeamLoadConvergenceTick());
        float progress = Mth.clamp(exactTick / (float) this.getLoadConvergenceDuration(), 0.0F, 1.0F);

        return (1.0F - progress) * this.getMaxConvergenceAngle();
    }

    default int getBeamOverheatTransitionTick() {return this.getBeamAttackEntityInfo().overheatTransitionTick;}
    default int getBeamPrevOverheatTransitionTick() {return this.getBeamAttackEntityInfo().prevOverheatTransitionTick;}

    default int getBeamColor(float partialTick)
    {
        int phase = this.getBeamingPhase();

        //visual transition if overheat phase start
        if (phase == BeamingPhases.BEAMING_OVERHEAT && this.getOverheatTransitionDuration() > 0)
        {
            float exactTick = Mth.lerp(partialTick, this.getBeamPrevOverheatTransitionTick(), this.getBeamOverheatTransitionTick());
            //from 0.0 to 1.0
            float delta = exactTick / (float) this.getOverheatTransitionDuration();

            if (delta < 1.0F)
            {
                //mixing colors
                return this.lerpColor(delta, this.getBeamColor(BeamingPhases.BEAMING_NORMAL), this.getBeamColor(BeamingPhases.BEAMING_OVERHEAT));
            }

            return this.getBeamColor(BeamingPhases.BEAMING_OVERHEAT);
        }

        return this.getBeamColor(phase);
    }

    default int lerpColor(float delta, int colorA, int colorB)
    {
        int r1 = (colorA >> 16) & 0xFF;
        int g1 = (colorA >> 8) & 0xFF;
        int b1 = colorA & 0xFF;

        int r2 = (colorB >> 16) & 0xFF;
        int g2 = (colorB >> 8) & 0xFF;
        int b2 = colorB & 0xFF;

        int r = (int) Mth.lerp(delta, r1, r2);
        int g = (int) Mth.lerp(delta, g1, g2);
        int b = (int) Mth.lerp(delta, b1, b2);

        return (r << 16) | (g << 8) | b;
    }

    default void tickBeamSounds(int currentBeamingTime, int loadDuration, int totalDuration)
    {
        if (this.isBeamSilent()) {return;}

        if (currentBeamingTime == 1) //beam load
        {
            this.playBeamSound(this.getBeamLoadSound());
        }
        else if (currentBeamingTime == loadDuration) //beam start
        {
            this.playBeamSound(this.getBeamStartSound());
            this.playBeamSound(this.getBeamLoopSound());
        }
        else if (currentBeamingTime > loadDuration && currentBeamingTime + this.getBeamLoopSoundRepeatInterval() <= totalDuration) //beam loop
        {
            int timeInLoop = currentBeamingTime - loadDuration;
            if (timeInLoop % this.getBeamLoopSoundRepeatInterval() == 0)
            {
                this.playBeamSound(this.getBeamLoopSound());
            }
        }
    }

    default void playBeamSound(@Nullable SoundEvent sound)
    {
        if (sound == null) return;

        //volume = 1.25F * this.getMaxBeamLength() / 16.0F because this.getMaxBeamLength() / 16.0F = can be hear up to laser max length. adding 25%
        float volume = 0.078125F * this.getMaxBeamLength();

        this.getLevel().playSound(null, this.getX(), this.getY(), this.getZ(), sound, this.getSelf().getSoundSource(), volume, 1.0F);
    }

    @Override default SyncedTargetEntityInfo getSyncedTargetEntityInfo() {return this.getBeamAttackEntityInfo();}

    default @Nullable Vec3 getBeamTargetPos() {return this.getBeamAttackEntityInfo().beamTargetPos;}
    default @Nullable Vec3 getPrevBeamTargetPos() {return this.getBeamAttackEntityInfo().prevBeamTargetPos;}
    default @Nullable Vec3 getBeamEndPos() {return this.getBeamAttackEntityInfo().beamEndPos;}
    default @Nullable Vec3 getPrevBeamEndPos() {return this.getBeamAttackEntityInfo().prevBeamEndPos;}
    default @Nullable Vec3 getBeamBlockEndPos() {return this.getBeamAttackEntityInfo().beamBlockEndPos;}
    default @Nullable Vec3 getPrevBeamBlockEndPos() {return this.getBeamAttackEntityInfo().prevBeamBlockEndPos;}

    default @Nullable Vec3 getBeamEndPos(float partialTick) {return lerpBeamPos(this.getPrevBeamEndPos(), this.getBeamEndPos(), partialTick);}
    default @Nullable Vec3 getBeamBlockEndPos(float partialTick) {return lerpBeamPos(this.getPrevBeamBlockEndPos(), this.getBeamBlockEndPos(), partialTick);}

    private static @Nullable Vec3 lerpBeamPos(@Nullable Vec3 prevPos, @Nullable Vec3 pos, float partialTick)
    {
        if (pos == null || prevPos == null || partialTick >= 1.0F) {return pos;}
        return prevPos.lerp(pos, partialTick);
    }

    default void setBeamTargetPos(Vec3 pos) {this.getBeamAttackEntityInfo().beamTargetPos = pos;}
    default void setPrevBeamTargetPos(Vec3 pos) {this.getBeamAttackEntityInfo().prevBeamTargetPos = pos;}
    default void setBeamEndPos(Vec3 pos) {this.getBeamAttackEntityInfo().beamEndPos = pos;}
    default void setPrevBeamEndPos(Vec3 pos) {this.getBeamAttackEntityInfo().prevBeamEndPos = pos;}
    default void setBeamBlockEndPos(Vec3 pos) {this.getBeamAttackEntityInfo().beamBlockEndPos = pos;}
    default void setPrevBeamBlockEndPos(Vec3 pos) {this.getBeamAttackEntityInfo().prevBeamBlockEndPos = pos;}

    default EntityDataAccessor<Integer> getBeamTargetEntityIdData() {return this.getBeamAttackEntityInfo().beamTargetEntityIdData;}
    default EntityDataAccessor<Integer> getBeamingPhaseData() {return this.getBeamAttackEntityInfo().beamingPhaseData;}

    default boolean isBeaming() {return this.getEntityData().get(this.getBeamingPhaseData()) != 0;}
    default int getBeamingPhase() {return this.getEntityData().get(this.getBeamingPhaseData());}
    default void setBeamingPhase(int phaseId) {this.getEntityData().set(this.getBeamingPhaseData(), phaseId);}

    @Nullable default LivingEntity getBeamAttackTarget() //must be client-server sync
    {
        return this.getSyncedTarget();
    }

    //both beamTargetPos and prevBeamTargetPos must be initialized on call (must be not null)
    default void updateBeamPositions() //must be deterministic to be calculated the same way on both client and server sides
    {
        LivingEntity beamTarget = this.getBeamAttackTarget(); //the active target is the only synchronized thing
        Vec3 beamTargetPos = this.getBeamTargetPos(); //beamTargetPos is not the real target pos. It is a fictitious "target" following real target.
        Vec3 prevBeamTargetPos = this.getPrevBeamTargetPos();
        Vec3 beamEndPos = this.getBeamEndPos();
        Vec3 prevBeamEndPos = this.getPrevBeamEndPos();

        if (beamTarget == null || beamTargetPos == null) {return;}

        Vec3 previousStep = beamTargetPos.subtract(prevBeamTargetPos);
        this.setPrevBeamTargetPos(beamTargetPos);
        this.setPrevBeamEndPos(beamEndPos);
        this.setPrevBeamBlockEndPos(this.getBeamBlockEndPos());
        prevBeamTargetPos = beamTargetPos;
        prevBeamEndPos = beamEndPos;

        //beamTarget update - fictitious "target" following real target
        Vec3 targetEntityPos = beamTarget.position().add(getBeamTargetPosOffset(beamTarget));
        float speed = this.getBeamTrackingSpeedFactor();
        if (this.getBeamingPhase() == BeamingPhases.BEAMING_LOAD)
        {
            this.updateBeamTargetPosLinearWithMaxDistance(targetEntityPos, prevBeamTargetPos, 0.30F * speed);
        }
        else if (this.getBeamingPhase() == BeamingPhases.BEAMING_NORMAL)
        {
            this.updateBeamTargetPosRealisticWithInertia(previousStep, targetEntityPos, prevBeamTargetPos, scaledInertia(0.95F, speed), 0.04F * speed * speed, 0.3F * speed); //0.95F, 0.04F, 0.3F allows easier dodge
        }
        else //if (this.getBeamingPhase() == BeamingPhases.BEAMING_OVERHEAT)
        {
            this.updateBeamTargetPosRealisticWithInertia(previousStep, targetEntityPos, prevBeamTargetPos, scaledInertia(0.99F, speed), 0.05F * speed * speed, 0.4F * speed);
        }

        //beamEnd update - the pos where the beam hits a solid obstacle, is absorbed by an entity (or reaches max distance)
        this.updateBeamEndPos(this.getBeamTargetPos(), this.getMaxBeamLength());
    }

    //beam target tracking speed multiplier (1.0F = default speed, 0.5F = twice slower)
    //the beam follows its target the same way (same trajectory shape, same overshoot when the target turns), only slower or faster
    //to get this, each tracking parameter is scaled : max velocity * factor, attraction * factor^2, inertia damping (1 - inertiaFactor) * factor
    default float getBeamTrackingSpeedFactor() {return 1.0F;}
    private static float scaledInertia(float inertiaFactor, float speedFactor) {return 1.0F - (1.0F - inertiaFactor) * speedFactor;}

    default void updatePhaseTransitionTick()
    {
        if (this.getOverheatTransitionDuration() < 1) {return;}

        //Normal phase -> Overheat phase transition (tick count used client side)
        //When in overheat phase, the entity starts counting for transition. The transition starts on overheat phase start
        this.getBeamAttackEntityInfo().prevOverheatTransitionTick = this.getBeamAttackEntityInfo().overheatTransitionTick;

        if (this.getBeamingPhase() == BeamingPhases.BEAMING_OVERHEAT)
        {
            if (this.getBeamAttackEntityInfo().overheatTransitionTick < this.getOverheatTransitionDuration())
            {
                this.getBeamAttackEntityInfo().overheatTransitionTick++;
            }
        }
        else
        {
            this.getBeamAttackEntityInfo().overheatTransitionTick = 0;
        }
    }

    default void updateLoadConvergenceTick()
    {
        if (this.getLoadConvergenceDuration() < 1) {return;}

        //Load start "transition" (convergence of 4 beams to center)
        this.getBeamAttackEntityInfo().prevLoadConvergenceTick = this.getBeamAttackEntityInfo().loadConvergenceTick;

        if (this.getBeamingPhase() == BeamingPhases.BEAMING_LOAD)
        {
            if (this.getBeamAttackEntityInfo().loadConvergenceTick < this.getLoadConvergenceDuration())
            {
                this.getBeamAttackEntityInfo().loadConvergenceTick++;
            }
        }
        else
        {
            this.getBeamAttackEntityInfo().loadConvergenceTick = 0;
        }
    }

    default void updateBeamTargetPosLinearWithMaxDistance(Vec3 targetEntityPos, Vec3 prevBeamTargetPos, float maxVelocity)
    {
        Vec3 velocity = targetEntityPos.subtract(prevBeamTargetPos);
        this.setBeamTargetPos(velocity.length() <= maxVelocity ? targetEntityPos : prevBeamTargetPos.add(velocity.normalize().scale(maxVelocity)));
    }

    default void updateBeamTargetPosRealisticWithInertia(Vec3 previousVelocity, Vec3 targetEntityPos, Vec3 prevBeamTargetPos, float inertiaFactor, float attractionFactor, float maxVelocity)
    {
        Vec3 linearVelocity = targetEntityPos.subtract(prevBeamTargetPos);
        Vec3 acceleration = linearVelocity.scale(attractionFactor);

        Vec3 velocity = previousVelocity.scale(inertiaFactor).add(acceleration);
        this.setBeamTargetPos(prevBeamTargetPos.add(velocity.length() < maxVelocity ? velocity : velocity.normalize().scale(maxVelocity)));
    }

    default void updateBeamEndPos(Vec3 beamTargetPos, float maxDistance)
    {
        Vec3 beamStart = this.getBeamStartPos();
        Vec3 direction = beamTargetPos.subtract(beamStart).normalize();
        Vec3 furthestBeamEnd = beamStart.add(direction.scale(maxDistance));

        BlockHitResult beamHit = this.getLevel().clip(new ClipContext(this.getBeamStartPos(), furthestBeamEnd, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this.getSelf()));
        this.setBeamBlockEndPos(beamHit.getType() == HitResult.Type.BLOCK ? beamHit.getLocation() : furthestBeamEnd);
        this.setBeamEndPos(this.getAbsorbedBeamEndPos(beamStart, this.getBeamBlockEndPos()));
    }

    //returns the pos where the first absorbing entity (see canBeamBeAbsorbedBy) stops the beam, or beamEnd if no entity absorbs it
    default Vec3 getAbsorbedBeamEndPos(Vec3 beamStart, Vec3 beamEnd)
    {
        float hitRadius = getBeamHitRadius(this.getBeamScale());
        double beamLength = beamStart.distanceTo(beamEnd);
        double stopDistance = beamLength;
        Entity beamSource = this.getTrueBeamSource();

        for (Entity entity : this.getLevel().getEntities(this.getSelf(), new AABB(beamStart, beamEnd).inflate(hitRadius), EntitySelector.ENTITY_STILL_ALIVE.and(EntitySelector.CAN_BE_PICKED).and(this::canBeamBeAbsorbedBy))) //not pickable hitboxes aren't the entity shape (volucite warden master)
        {
            AABB hitbox = entity.getBoundingBox().inflate(hitRadius);
            boolean containsBeamStart = hitbox.contains(beamStart);
            if (containsBeamStart && beamSource.is(entity)) {continue;} //the beam comes out of this source part (overlapping hitboxes)

            Optional<Vec3> entryPos = containsBeamStart ? Optional.of(beamStart) : hitbox.clip(beamStart, beamEnd);
            if (entryPos.isEmpty()) {continue;}

            double entryDistance = beamStart.distanceTo(entryPos.get());
            double exitDistance = hitbox.clip(beamEnd, beamStart).map(beamStart::distanceTo).orElse(beamLength); //no exit if beamEnd is inside the hitbox
            stopDistance = Math.min(stopDistance, Math.min((entryDistance + exitDistance) * 0.5D, entryDistance + hitRadius + this.getAbsorbedBeamMaxDepth())); //middle of the hitbox, or max depth past its surface
        }

        return stopDistance < beamLength ? beamStart.add(beamEnd.subtract(beamStart).scale(stopDistance / beamLength)) : beamEnd;
    }

    default boolean isBeamingLoadingPhase() {return this.getBeamingPhase() == BeamingPhases.BEAMING_LOAD;}
    default boolean isBeamingNormalPhase() {return this.getBeamingPhase() == BeamingPhases.BEAMING_NORMAL;}
    default boolean isBeamingOverheatPhase() {return this.getBeamingPhase() == BeamingPhases.BEAMING_OVERHEAT;}
    default boolean isBeamingOffPhase() {return this.getBeamingPhase() == BeamingPhases.OFF;}
    default void setBeamingPhaseToLoading() {this.setBeamingPhase(BeamingPhases.BEAMING_LOAD);}
    default void setBeamingPhaseToNormal() {this.setBeamingPhase(BeamingPhases.BEAMING_NORMAL);}
    default void setBeamingPhaseToOverheat() {this.setBeamingPhase(BeamingPhases.BEAMING_OVERHEAT);}
    default void setBeamingPhaseToOff() {this.setBeamingPhase(BeamingPhases.OFF);}

    private void displayParticles()
    {
        ParticleOptions type = this.getBeamParticles();
        if (type != null && this.getBeamEndPos() != null)
        {

            Vec3 beamStart = this.getBeamStartPos();
            Vec3 beamEnd = this.getBeamEndPos();
            Vec3 delta = beamEnd.subtract(beamStart);
            double distance = delta.length();

            if (distance < 0.001D) return;

            Vec3 direction = delta.normalize();

            double particleStep = 0.2D;
            float chance = this.getParticleChance();

            for (double traveled = 0.0D; traveled <= distance; traveled += particleStep)
            {
                if (this.getSelf().getRandom().nextFloat() < chance)
                {
                    Vec3 pos = beamStart.add(direction.scale(traveled));
                    this.getLevel().addParticle(type, pos.x, pos.y, pos.z, 0.0D, 0.0D, 0.0D);
                }
            }
        }
    }

    class BeamAttackEntityInfo extends SyncedTargetEntityInfo
    {
        private final EntityDataAccessor<Integer> beamTargetEntityIdData;
        private final EntityDataAccessor<Integer> beamingPhaseData;
        @Nullable private Vec3 beamTargetPos;
        @Nullable private Vec3 prevBeamTargetPos;
        @Nullable private Vec3 beamEndPos; //where the beam stops
        @Nullable private Vec3 prevBeamEndPos;
        @Nullable private Vec3 beamBlockEndPos; //where the beam would stop without absorbing entities (solid block or max distance)
        @Nullable private Vec3 prevBeamBlockEndPos;
        private int overheatTransitionTick = 0;
        private int prevOverheatTransitionTick = 0;
        private int loadConvergenceTick = 0;
        private int prevLoadConvergenceTick = 0;

        public BeamAttackEntityInfo(EntityDataAccessor<Integer> beamTargetEntityIdData, EntityDataAccessor<Integer> beamingPhaseData)
        {
            super(beamTargetEntityIdData);
            this.beamTargetEntityIdData = beamTargetEntityIdData;
            this.beamingPhaseData = beamingPhaseData;
        }
    }
}
