package fr.factionbedrock.aerialhell.Client.EntityRender.State;

import fr.factionbedrock.aerialhell.Client.EntityRender.Helper.SmoothLightingRenderHelper;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.jspecify.annotations.Nullable;

//render state of a mob lit like terrain (see SmoothLitMobRender)
public class SmoothLitRenderState extends LivingEntityRenderState
{
    public SmoothLightingRenderHelper.@Nullable LightSource lightSource; //light emitted by the mob, if any
    public SmoothLightingRenderHelper.ModelLighting lighting; //shared by the base model and the layers, set when the mob is submitted
}
