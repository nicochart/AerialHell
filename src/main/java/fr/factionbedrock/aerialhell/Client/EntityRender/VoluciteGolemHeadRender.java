package fr.factionbedrock.aerialhell.Client.EntityRender;

import com.mojang.blaze3d.vertex.PoseStack;
import fr.factionbedrock.aerialhell.Client.EntityModels.AerialHellModelLayers;
import fr.factionbedrock.aerialhell.Client.EntityModels.VoluciteGolemHeadModel;
import fr.factionbedrock.aerialhell.Client.EntityRender.Helper.BeamRenderHelper;
import fr.factionbedrock.aerialhell.Client.EntityRender.State.VoluciteGolemRenderState;
import fr.factionbedrock.aerialhell.Entity.AI.BeamingPhases;
import fr.factionbedrock.aerialhell.Entity.Monster.VoluciteGolem.VoluciteGolemEntity;
import fr.factionbedrock.aerialhell.Entity.Monster.VoluciteGolem.VoluciteGolemHeadEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;

public class VoluciteGolemHeadRender extends MobRenderer<VoluciteGolemHeadEntity, VoluciteGolemRenderState, VoluciteGolemHeadModel>
{
    public VoluciteGolemHeadRender(EntityRendererProvider.Context context)
    {
        super(context, new VoluciteGolemHeadModel(context.bakeLayer(AerialHellModelLayers.VOLUCITE_GOLEM_HEAD)), 0.1f);
    }

    @Override public VoluciteGolemRenderState createRenderState() {return new VoluciteGolemRenderState();}

    @Override public void extractRenderState(VoluciteGolemHeadEntity entity, VoluciteGolemRenderState renderState, float partialTick)
    {
        super.extractRenderState(entity, renderState, partialTick);
        VoluciteGolemEntity master = entity.getMaster();
        renderState.isPristine = master != null && master.isPristine();
        renderState.attackTimer = master != null ? master.attackTimer : 0;

        if (entity.isBeaming() && entity.getBeamEndPos() != null && entity.getPrevBeamEndPos() != null)
        {
            renderState.beamStartPosition = BeamRenderHelper.toRenderRelativePos(entity, entity.getBeamStartPos(partialTick), partialTick);
            renderState.beamTargetPosition = BeamRenderHelper.toRenderRelativePos(entity, entity.getBeamEndPos(partialTick), partialTick);
            renderState.beamTexture = BeamRenderHelper.getBeamTextureLocation();
            renderState.beamConvergenceAngle = entity.getBeamConvergenceAngle(partialTick);
            renderState.beamColor = entity.getBeamColor(partialTick);
            renderState.maxBeamLength = entity.getMaxBeamLength();
            renderState.beamScale = entity.getBeamScale();
        }
        else
        {
            renderState.beamTargetPosition = null;
            renderState.beamTexture = null;
            renderState.beamConvergenceAngle = 0.0F;
            renderState.beamColor = entity.getBeamColor(BeamingPhases.OFF);
            renderState.maxBeamLength = 0.0F;
            renderState.beamScale = 1.0F;
        }
    }

    @Override public Identifier getTextureLocation(VoluciteGolemRenderState renderState) {return VoluciteGolemRender.getTexture(renderState);}

    @Override public void submit(VoluciteGolemRenderState renderState, PoseStack poseStack, SubmitNodeCollector nodeCollector, CameraRenderState cameraRenderState)
    {
        super.submit(renderState, poseStack, nodeCollector, cameraRenderState);
        if (renderState.beamTargetPosition != null && renderState.beamStartPosition != null)
        {
            poseStack.pushPose();
            poseStack.translate(renderState.beamStartPosition);

            BeamRenderHelper.renderBeam(poseStack, nodeCollector, renderState.beamTargetPosition.subtract(renderState.beamStartPosition), renderState.beamTexture, renderState.beamColor, renderState.maxBeamLength, renderState.beamScale, renderState.beamConvergenceAngle);
            poseStack.popPose();
        }
    }

    @Override public AABB getBoundingBoxForCulling(VoluciteGolemHeadEntity entity, float partialTicks)
    {
        AABB box = super.getBoundingBoxForCulling(entity, partialTicks);
        if (entity.isBeaming() && entity.getBeamEndPos() != null)
        {
            return BeamRenderHelper.calculateBeamCullingBox(box, entity.getBeamStartPos(), entity.getBeamEndPos(), entity.getBeamScale());
        }
        return box;
    }
}