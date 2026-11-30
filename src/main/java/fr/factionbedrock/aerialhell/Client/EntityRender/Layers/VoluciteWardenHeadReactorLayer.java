package fr.factionbedrock.aerialhell.Client.EntityRender.Layers;

import com.mojang.blaze3d.vertex.PoseStack;
import fr.factionbedrock.aerialhell.AerialHell;
import fr.factionbedrock.aerialhell.Client.EntityModels.VoluciteWardenPartModel;
import fr.factionbedrock.aerialhell.Client.EntityRender.Helper.SmoothLightingRenderHelper;
import fr.factionbedrock.aerialhell.Client.EntityRender.State.VoluciteWardenPartRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

//reactor under the head, only visible when the head is detached (final phase). texture is transparent except the bottom face reactor. lit like the base model (see VoluciteWardenSmoothLitModelLayer)
public class VoluciteWardenHeadReactorLayer extends RenderLayer<VoluciteWardenPartRenderState, VoluciteWardenPartModel>
{
    private static final Identifier REACTOR_TEXTURE = Identifier.fromNamespaceAndPath(AerialHell.MODID, "textures/entity/volucite_warden/head_reactor.png");

    private final SmoothLightingRenderHelper.LightCache lightCache;

    public VoluciteWardenHeadReactorLayer(RenderLayerParent<VoluciteWardenPartRenderState, VoluciteWardenPartModel> layerParent, SmoothLightingRenderHelper.LightCache lightCache)
    {
        super(layerParent);
        this.lightCache = lightCache;
    }

    @Override public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int packedLight, VoluciteWardenPartRenderState renderState, float yRot, float xRot)
    {
        if (!renderState.shouldRenderReactor || renderState.isInvisible) {return;}
        SmoothLightingRenderHelper.submit(this.getParentModel(), renderState, poseStack, submitNodeCollector.order(1), RenderTypes.entityCutout(REACTOR_TEXTURE), this.lightCache, renderState.cameraPos, SmoothLightingRenderHelper.SMOOTH_LIGHT, LivingEntityRenderer.getOverlayCoords(renderState, 0.0F), -1);
    }
}
