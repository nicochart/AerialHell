package fr.factionbedrock.aerialhell.Client.EntityRender.Layers;

import com.mojang.blaze3d.vertex.PoseStack;
import fr.factionbedrock.aerialhell.Client.EntityRender.Helper.SmoothLightingRenderHelper;
import fr.factionbedrock.aerialhell.Client.EntityRender.SmoothLitMobRender;
import fr.factionbedrock.aerialhell.Client.EntityRender.State.SmoothLitRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;

//base model of a mob lit like terrain (see SmoothLightingRenderHelper), instead of the vanilla base model render (see SmoothLitMobRender.getRenderType)
public class SmoothLitModelLayer<S extends SmoothLitRenderState, M extends EntityModel<? super S>> extends RenderLayer<S, M>
{
    private final SmoothLitMobRender<?, S, M> renderer; //for its texture

    public SmoothLitModelLayer(SmoothLitMobRender<?, S, M> renderer)
    {
        super(renderer);
        this.renderer = renderer;
    }

    @Override public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int packedLight, S renderState, float yRot, float xRot)
    {
        if (renderState.isInvisible) {return;}
        M model = this.getParentModel();
        SmoothLightingRenderHelper.submit(model, renderState, poseStack, submitNodeCollector, model.renderType(this.renderer.getTextureLocation(renderState)), renderState.lighting, SmoothLightingRenderHelper.SMOOTH_LIGHT, LivingEntityRenderer.getOverlayCoords(renderState, 0.0F), -1);
    }
}
