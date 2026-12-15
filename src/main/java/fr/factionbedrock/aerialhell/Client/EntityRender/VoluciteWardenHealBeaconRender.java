package fr.factionbedrock.aerialhell.Client.EntityRender;

import com.mojang.blaze3d.vertex.PoseStack;
import fr.factionbedrock.aerialhell.AerialHell;
import fr.factionbedrock.aerialhell.Client.EntityModels.AerialHellModelLayers;
import fr.factionbedrock.aerialhell.Client.EntityModels.VoluciteWardenHealBeaconModel;
import fr.factionbedrock.aerialhell.Client.EntityRender.Helper.BeamRenderHelper;
import fr.factionbedrock.aerialhell.Client.EntityRender.Helper.SmoothLightingRenderHelper;
import fr.factionbedrock.aerialhell.Client.EntityRender.Layers.VoluciteWardenHealBeaconStateLayer;
import fr.factionbedrock.aerialhell.Client.EntityRender.State.VoluciteWardenHealBeaconRenderState;
import fr.factionbedrock.aerialhell.Entity.Bosses.VoluciteWarden.VoluciteWardenEntity;
import fr.factionbedrock.aerialhell.Entity.Bosses.VoluciteWarden.VoluciteWardenHealBeaconEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class VoluciteWardenHealBeaconRender extends SmoothLitMobRender<VoluciteWardenHealBeaconEntity, VoluciteWardenHealBeaconRenderState, VoluciteWardenHealBeaconModel>
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(AerialHell.MODID, "textures/entity/volucite_warden/heal_beacon/heal_beacon.png");
    private static final float HEAL_BEAM_SCALE = 1.5F;
    private static final int CORE_LIGHT_LEVEL = 15;

    public VoluciteWardenHealBeaconRender(EntityRendererProvider.Context context)
    {
        super(context, new VoluciteWardenHealBeaconModel(context.bakeLayer(AerialHellModelLayers.VOLUCITE_WARDEN_HEAL_BEACON)), 1.5F);
        this.addLayer(new VoluciteWardenHealBeaconStateLayer(this));
    }

    @Override public VoluciteWardenHealBeaconRenderState createRenderState() {return new VoluciteWardenHealBeaconRenderState();}

    @Override public void extractRenderState(VoluciteWardenHealBeaconEntity entity, VoluciteWardenHealBeaconRenderState renderState, float partialTick)
    {
        super.extractRenderState(entity, renderState, partialTick);
        renderState.beaconState = entity.getBeaconState();

        Vec3 corePos = entity.getCoreCenterPos(partialTick);
        renderState.lightSource = new SmoothLightingRenderHelper.LightSource(corePos, CORE_LIGHT_LEVEL); //the boss room is dark : the beacon is lit by its core
        renderState.healBeamVectors = getHealBeamTargetPositions(entity, partialTick).stream().map(targetPos -> targetPos.subtract(corePos)).toList();
    }

    @Override public Identifier getTextureLocation(VoluciteWardenHealBeaconRenderState renderState) {return TEXTURE;}

    @Override protected void setupRotations(VoluciteWardenHealBeaconRenderState renderState, PoseStack poseStack, float bodyRot, float scale) {} //block-like : no body rotation, no death fall

    @Override public void submit(VoluciteWardenHealBeaconRenderState renderState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState)
    {
        super.submit(renderState, poseStack, submitNodeCollector, cameraRenderState);

        //heal beams, from beacon core to warden core (direct heal) or to its shield beacons (see VoluciteWardenEntity.isHealedThroughShieldBeacons)
        if (!renderState.healBeamVectors.isEmpty())
        {
            poseStack.pushPose();
            poseStack.translate(0.0F, VoluciteWardenHealBeaconEntity.CORE_RELATIVE_HEIGHT, 0.0F);
            for (Vec3 healBeamVector : renderState.healBeamVectors) {BeamRenderHelper.renderBeam(poseStack, submitNodeCollector, healBeamVector, BeamRenderHelper.getBeamTextureLocation(), VoluciteWardenHealBeaconEntity.HEALING_COLOR, 2.0F * VoluciteWardenHealBeaconEntity.HEAL_RANGE, HEAL_BEAM_SCALE, 0.0F);}
            poseStack.popPose();
        }
    }

    @Override protected AABB getBoundingBoxForCulling(VoluciteWardenHealBeaconEntity entity, float partialTicks)
    {
        AABB box = super.getBoundingBoxForCulling(entity, partialTicks);

        //-- adapting culling bounding box to heal beams --
        Vec3 corePos = entity.getCoreCenterPos(partialTicks);
        for (Vec3 healBeamTargetPos : getHealBeamTargetPositions(entity, partialTicks)) {box = BeamRenderHelper.calculateBeamCullingBox(box, corePos, healBeamTargetPos, HEAL_BEAM_SCALE);}
        return box;
    }

    //heal beam targets, if the beacon is healing : warden core (direct heal), or center of the shield beacons of a warden healed through them (see VoluciteWardenHealBeaconEntity.getHealedShieldBeacons)
    private static List<Vec3> getHealBeamTargetPositions(VoluciteWardenHealBeaconEntity entity, float partialTick)
    {
        if (!entity.isBeaconHealing() || !(entity.getSyncedTarget() instanceof VoluciteWardenEntity warden)) {return List.of();}
        if (!warden.isHealedThroughShieldBeacons()) {return List.of(VoluciteWardenHealBeaconEntity.getWardenCoreCenterPos(warden, partialTick));}
        return entity.getHealedShieldBeacons().stream().filter(LivingEntity::isAlive).map(beacon -> beacon.getPosition(partialTick).add(0.0D, beacon.getBbHeight() / 2.0F, 0.0D)).toList();
    }
}
