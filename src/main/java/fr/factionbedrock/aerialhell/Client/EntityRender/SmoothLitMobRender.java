package fr.factionbedrock.aerialhell.Client.EntityRender;

import com.mojang.blaze3d.vertex.PoseStack;
import fr.factionbedrock.aerialhell.Client.EntityRender.Helper.SmoothLightingRenderHelper;
import fr.factionbedrock.aerialhell.Client.EntityRender.Layers.SmoothLitModelLayer;
import fr.factionbedrock.aerialhell.Client.EntityRender.State.SmoothLitRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.Mob;
import org.jspecify.annotations.Nullable;

//mob lit like terrain (see SmoothLightingRenderHelper) : the base model is rendered by SmoothLitModelLayer, the lit layers use the same lighting
public abstract class SmoothLitMobRender<T extends Mob, S extends SmoothLitRenderState, M extends EntityModel<? super S>> extends MobRenderer<T, S, M>
{
    private final SmoothLightingRenderHelper.LightCache lightCache = new SmoothLightingRenderHelper.LightCache(); //shared by the mobs rendered by this renderer

    protected SmoothLitMobRender(EntityRendererProvider.Context context, M model, float shadowRadius)
    {
        super(context, model, shadowRadius);
        this.addLayer(new SmoothLitModelLayer<>(this));
    }

    @Override public void submit(S renderState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState)
    {
        renderState.lighting = new SmoothLightingRenderHelper.ModelLighting(this.lightCache, cameraRenderState.pos, renderState.lightSource);
        super.submit(renderState, poseStack, submitNodeCollector, cameraRenderState);
    }

    //no vanilla base model render (a single light value for the whole model) : rendered by SmoothLitModelLayer
    //glowing mob : the outline of the base render type, an outline render type only draws the outline (see SubmitNodeCollection.submitModel). custom geometry has no outline
    @Override protected @Nullable RenderType getRenderType(S renderState, boolean isBodyVisible, boolean forceTransparent, boolean appearGlowing)
    {
        if (!isBodyVisible) {return super.getRenderType(renderState, isBodyVisible, forceTransparent, appearGlowing);}
        return appearGlowing ? this.getModel().renderType(this.getTextureLocation(renderState)).outline().orElse(null) : null;
    }
}
