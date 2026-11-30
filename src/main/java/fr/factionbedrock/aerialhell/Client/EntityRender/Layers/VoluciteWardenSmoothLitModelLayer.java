package fr.factionbedrock.aerialhell.Client.EntityRender.Layers;

import com.mojang.blaze3d.vertex.PoseStack;
import fr.factionbedrock.aerialhell.Client.EntityModels.VoluciteWardenPartModel;
import fr.factionbedrock.aerialhell.Client.EntityRender.Helper.SmoothLightingRenderHelper;
import fr.factionbedrock.aerialhell.Client.EntityRender.State.VoluciteWardenPartRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;

//base model of a part lit like terrain (see SmoothLightingRenderHelper), instead of the vanilla base model render (see VoluciteWardenPartRender.getRenderType)
public class VoluciteWardenSmoothLitModelLayer extends RenderLayer<VoluciteWardenPartRenderState, VoluciteWardenPartModel>
{
    private final SmoothLightingRenderHelper.LightCache lightCache;

    public VoluciteWardenSmoothLitModelLayer(RenderLayerParent<VoluciteWardenPartRenderState, VoluciteWardenPartModel> layerParent, SmoothLightingRenderHelper.LightCache lightCache)
    {
        super(layerParent);
        this.lightCache = lightCache;
    }

    @Override public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int packedLight, VoluciteWardenPartRenderState renderState, float yRot, float xRot)
    {
        if (renderState.isInvisible) {return;}
        VoluciteWardenPartModel model = this.getParentModel();
        SmoothLightingRenderHelper.submit(model, renderState, poseStack, submitNodeCollector, model.renderType(renderState.texture), this.lightCache, renderState.cameraPos, SmoothLightingRenderHelper.SMOOTH_LIGHT, LivingEntityRenderer.getOverlayCoords(renderState, 0.0F), -1);
    }
}
