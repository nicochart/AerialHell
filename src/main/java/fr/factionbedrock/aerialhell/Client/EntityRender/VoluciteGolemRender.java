package fr.factionbedrock.aerialhell.Client.EntityRender;

import fr.factionbedrock.aerialhell.AerialHell;
import fr.factionbedrock.aerialhell.Client.EntityModels.AerialHellModelLayers;
import fr.factionbedrock.aerialhell.Client.EntityModels.VoluciteGolemModel;
import fr.factionbedrock.aerialhell.Client.EntityRender.State.VoluciteGolemRenderState;
import fr.factionbedrock.aerialhell.Entity.Monster.VoluciteGolem.VoluciteGolemEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class VoluciteGolemRender extends MobRenderer<VoluciteGolemEntity, VoluciteGolemRenderState, VoluciteGolemModel>
{
	private static String name = "volucite_golem";
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(AerialHell.MODID, "textures/entity/" + name + "/" + name + ".png");
    private static final Identifier PRISTINE_TEXTURE = Identifier.fromNamespaceAndPath(AerialHell.MODID, "textures/entity/" + name + "/" + name + "_pristine.png");

    public VoluciteGolemRender(EntityRendererProvider.Context context)
    {
        super(context, new VoluciteGolemModel(context.bakeLayer(AerialHellModelLayers.VOLUCITE_GOLEM)), 0.6f);
    }

    @Override public VoluciteGolemRenderState createRenderState() {return new VoluciteGolemRenderState();}

    @Override public void extractRenderState(VoluciteGolemEntity entity, VoluciteGolemRenderState renderState, float partialTick)
    {
        super.extractRenderState(entity, renderState, partialTick);
        renderState.isPristine = entity.isPristine();
        renderState.attackTimer = entity.attackTimer;
        renderState.beamStartPosition = entity.getEyePosition(partialTick);
    }

    @Override public Identifier getTextureLocation(VoluciteGolemRenderState renderState) {return getTexture(renderState);}

    public static Identifier getTexture(VoluciteGolemRenderState renderState) {return renderState.isPristine ? PRISTINE_TEXTURE : TEXTURE;}
}