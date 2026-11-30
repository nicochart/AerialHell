package fr.factionbedrock.aerialhell.Client.EntityRender.Helper;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

//overlay textures rendered over a model (same uv), with 3 lighting modes. translucent render types : textures can have semi transparent pixels
//alpha : opacity of the whole overlay (0 to 1), to fade it in or out
//smoothLightCache : model lit like terrain (see SmoothLightingRenderHelper, with cameraPos) : lit passes lit the same way, every pass on its tiles. null : vanilla model render, lit passes with the single light value given (lightCoords)
public class EmissiveRenderHelper
{
    //semi emissive textures minimum brightness, as a fraction of full brightness (even in complete darkness). 0.0F = normal (lit) texture, 1.0F = fully emissive texture
    public static final float SEMI_EMISSIVE_MIN_BRIGHTNESS = 0.5F;

    public enum Mode
    {
        NORMAL, //lit by the world, like the model
        SEMI_EMISSIVE, //brightness never goes below SEMI_EMISSIVE_MIN_BRIGHTNESS. uses 2 orders : order and order + 1
        EMISSIVE //always fully bright, like vanilla eyes
    }

    public static <S extends LivingEntityRenderState> void submit(Mode mode, Model<? super S> model, Identifier texture, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, S state, int order) {submit(mode, model, texture, poseStack, submitNodeCollector, lightCoords, state, order, 1.0F, null, Vec3.ZERO);}
    public static <S extends LivingEntityRenderState> void submit(Mode mode, Model<? super S> model, Identifier texture, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, S state, int order, float alpha, SmoothLightingRenderHelper.@Nullable LightCache smoothLightCache, Vec3 cameraPos)
    {
        if (state.isInvisible || alpha <= 0.0F) {return;}
        switch (mode)
        {
            case NORMAL -> submitLit(model, texture, poseStack, submitNodeCollector, lightCoords, state, order, alpha, smoothLightCache, cameraPos);
            case SEMI_EMISSIVE -> submitSemiEmissive(model, texture, poseStack, submitNodeCollector, lightCoords, state, order, SEMI_EMISSIVE_MIN_BRIGHTNESS, alpha, smoothLightCache, cameraPos);
            case EMISSIVE -> submitEmissive(model, texture, poseStack, submitNodeCollector, state, order, alpha, smoothLightCache, cameraPos);
        }
    }

    public static <S extends LivingEntityRenderState> void submitLit(Model<? super S> model, Identifier texture, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, S state, int order, float alpha, SmoothLightingRenderHelper.@Nullable LightCache smoothLightCache, Vec3 cameraPos)
    {
        int passLightCoords = smoothLightCache != null ? SmoothLightingRenderHelper.SMOOTH_LIGHT : lightCoords;
        submitPass(model, state, poseStack, submitNodeCollector.order(order), RenderTypes.entityTranslucent(texture), passLightCoords, LivingEntityRenderer.getOverlayCoords(state, 0.0F), white(alpha), smoothLightCache, cameraPos);
    }

    //lit texture, then the same texture fully bright on top, with minBrightness opacity : brightness = minBrightness + (1 - minBrightness) * world light
    public static <S extends LivingEntityRenderState> void submitSemiEmissive(Model<? super S> model, Identifier texture, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, S state, int order, float minBrightness, float alpha, SmoothLightingRenderHelper.@Nullable LightCache smoothLightCache, Vec3 cameraPos)
    {
        submitLit(model, texture, poseStack, submitNodeCollector, lightCoords, state, order, alpha, smoothLightCache, cameraPos);
        submitPass(model, state, poseStack, submitNodeCollector.order(order + 1), RenderTypes.entityTranslucentEmissive(texture), LightCoordsUtil.FULL_BRIGHT, LivingEntityRenderer.getOverlayCoords(state, 0.0F), white(Mth.clamp(minBrightness, 0.0F, 1.0F) * alpha), smoothLightCache, cameraPos);
    }

    public static <S extends LivingEntityRenderState> void submitEmissive(Model<? super S> model, Identifier texture, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, S state, int order, float alpha, SmoothLightingRenderHelper.@Nullable LightCache smoothLightCache, Vec3 cameraPos)
    {
        submitPass(model, state, poseStack, submitNodeCollector.order(order), RenderTypes.entityTranslucentEmissive(texture), LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, white(alpha), smoothLightCache, cameraPos);
    }

    //smooth lit model : the pass is drawn on the tiles of the model (same vertices, no z-fighting with the passes under it). otherwise : vanilla model submit
    private static <S extends LivingEntityRenderState> void submitPass(Model<? super S> model, S state, PoseStack poseStack, OrderedSubmitNodeCollector submitNodeCollector, RenderType renderType, int lightCoords, int overlayCoords, int color, SmoothLightingRenderHelper.@Nullable LightCache smoothLightCache, Vec3 cameraPos)
    {
        if (smoothLightCache != null) {SmoothLightingRenderHelper.submit(model, state, poseStack, submitNodeCollector, renderType, smoothLightCache, cameraPos, lightCoords, overlayCoords, color);}
        else {submitNodeCollector.submitModel(model, state, poseStack, renderType, lightCoords, overlayCoords, color, null, state.outlineColor);}
    }

    private static int white(float alpha) {return ARGB.white(Mth.clamp(alpha, 0.0F, 1.0F));}
}
