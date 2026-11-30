package fr.factionbedrock.aerialhell.Client.EntityRender;

import com.mojang.blaze3d.vertex.PoseStack;
import fr.factionbedrock.aerialhell.AerialHell;
import fr.factionbedrock.aerialhell.Client.EntityModels.VoluciteWardenPartModel;
import fr.factionbedrock.aerialhell.Client.EntityRender.Helper.EmissiveRenderHelper;
import fr.factionbedrock.aerialhell.Client.EntityRender.Helper.SmoothLightingRenderHelper;
import fr.factionbedrock.aerialhell.Client.EntityRender.Layers.VoluciteWardenAwakenedLayer;
import fr.factionbedrock.aerialhell.Client.EntityRender.Layers.VoluciteWardenHeadReactorLayer;
import fr.factionbedrock.aerialhell.Client.EntityRender.Layers.VoluciteWardenSmoothLitModelLayer;
import fr.factionbedrock.aerialhell.Client.EntityRender.State.VoluciteWardenPartRenderState;
import fr.factionbedrock.aerialhell.Entity.Bosses.VoluciteWarden.VoluciteWardenChestPartEntity;
import fr.factionbedrock.aerialhell.Entity.Bosses.VoluciteWarden.VoluciteWardenEntity;
import fr.factionbedrock.aerialhell.Entity.Bosses.VoluciteWarden.VoluciteWardenPartEntity;
import fr.factionbedrock.aerialhell.Entity.MultipartEntity.MasterPartEntity;
import fr.factionbedrock.aerialhell.Entity.MultipartEntity.PartStatus;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class VoluciteWardenPartRender<P extends VoluciteWardenPartEntity> extends MobRenderer<P, VoluciteWardenPartRenderState, VoluciteWardenPartModel>
{
	private final VoluciteWardenPartModel.Part part;
	private final SmoothLightingRenderHelper.LightCache lightCache = new SmoothLightingRenderHelper.LightCache(); //shared by the lit layers of the parts rendered by this renderer

	//parts are lit like terrain (see SmoothLightingRenderHelper) : the base model is rendered by VoluciteWardenSmoothLitModelLayer, the lit layers use the same lighting
    public VoluciteWardenPartRender(EntityRendererProvider.Context context, VoluciteWardenPartModel.Part part)
	{
		super(context, new VoluciteWardenPartModel(context.bakeLayer(part.getModelLayerLocation()), part), 1.0F);
        this.part = part;
		this.addLayer(new VoluciteWardenSmoothLitModelLayer(this, this.lightCache));
		if (part == VoluciteWardenPartModel.Part.HEAD)
		{
			this.addLayer(new VoluciteWardenHeadReactorLayer(this, this.lightCache));
			this.addLayer(new VoluciteWardenAwakenedLayer(this, "head_mask", EmissiveRenderHelper.Mode.SEMI_EMISSIVE, 1, this.lightCache)); //orders 1 & 2
			this.addLayer(new VoluciteWardenAwakenedLayer(this, "head_eye", EmissiveRenderHelper.Mode.EMISSIVE, 3, this.lightCache));
		}
		else if (part == VoluciteWardenPartModel.Part.ARM)
		{
			this.addLayer(new VoluciteWardenAwakenedLayer(this, "arm_frame", EmissiveRenderHelper.Mode.NORMAL, 1, this.lightCache));
			this.addLayer(new VoluciteWardenAwakenedLayer(this, "arm_lights", EmissiveRenderHelper.Mode.SEMI_EMISSIVE, 2, this.lightCache)); //orders 2 & 3
		}
    }

	@Override public VoluciteWardenPartRenderState createRenderState() {return new VoluciteWardenPartRenderState();}

	@Override public void extractRenderState(P entity, VoluciteWardenPartRenderState renderState, float partialTick)
	{
		super.extractRenderState(entity, renderState, partialTick);
		MasterPartEntity master = entity.getMaster();

		//left leg & right leg have -1, other parts (including right leg & left arm) have 1. The parameter is only used for legs in model animation.
		renderState.walkAnimationDirection = master instanceof VoluciteWardenEntity wardenMaster && (wardenMaster.recognizesLeftLegPart(entity) || wardenMaster.recognizesRightArmSegmentPart(entity)) ? 1 : -1;
		renderState.shouldRender = !(entity instanceof VoluciteWardenChestPartEntity chestPartEntity) || chestPartEntity.shouldRender();
		renderState.shouldRenderUpperStructure = !(entity instanceof VoluciteWardenChestPartEntity chestPartEntity) || chestPartEntity.shouldRenderUpperStructure();
		renderState.shouldRenderReactor = this.part == VoluciteWardenPartModel.Part.HEAD && entity.getPartStatus() != PartStatus.ATTACHED;
		//parts only detach after the awakening (and fully detached parts forget their master) : detached parts are always awake
		float masterAwakeningProgress = master instanceof VoluciteWardenEntity wardenMaster ? wardenMaster.getAwakeningProgress(partialTick) : 0.0F;
		renderState.awakeningProgress = entity.getPartStatus() == PartStatus.ATTACHED ? masterAwakeningProgress : 1.0F;
		if (master instanceof VoluciteWardenEntity wardenMaster)
		{
			renderState.walkAnimationPos = wardenMaster.walkAnimation.position(partialTick);
			renderState.walkAnimationSpeed = wardenMaster.walkAnimation.speed(partialTick);
		}

		renderState.texture = getTextureLocation(entity, this.part);
	}

	@Override public void submit(VoluciteWardenPartRenderState renderState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState)
	{
		if (!renderState.shouldRender) {return;}
		renderState.cameraPos = cameraRenderState.pos;
		super.submit(renderState, poseStack, submitNodeCollector, cameraRenderState);
	}

	//no vanilla base model render (a single light value for the whole part) : rendered by VoluciteWardenSmoothLitModelLayer
	//glowing part : the outline of the base render type, an outline render type only draws the outline (see SubmitNodeCollection.submitModel). custom geometry has no outline
	@Override protected @Nullable RenderType getRenderType(VoluciteWardenPartRenderState renderState, boolean isBodyVisible, boolean forceTransparent, boolean appearGlowing)
	{
		if (!isBodyVisible) {return super.getRenderType(renderState, isBodyVisible, forceTransparent, appearGlowing);}
		return appearGlowing ? this.getModel().renderType(this.getTextureLocation(renderState)).outline().orElse(null) : null;
	}

	@Override public AABB getBoundingBoxForCulling(P entity, float partialTicks)
	{
		AABB box = super.getBoundingBoxForCulling(entity, partialTicks);

		//specific to Chest part
		if (entity instanceof VoluciteWardenChestPartEntity chestPartEntity && chestPartEntity.shouldRender())
		{
			//Chest total size (lower chest + core, ribs + upper chest) is 10.0F
			float y = 8.0F; //Minus 2.0F because the size of the lower chest is already in the bounding box max position.
			Vec3 start = box.getMinPosition();
			Vec3 end = box.getMaxPosition().add(0.0F, y, 0.0F);
			return new AABB(start, end);
		}
		else {return box;}
	}

	private Identifier getTextureLocation(P entity, VoluciteWardenPartModel.Part part)
    {
		return getPartTextureLocation(part);
    }

	private Identifier getPartTextureLocation(VoluciteWardenPartModel.Part part) {return getPartTextureLocation(part, "");}
	private Identifier getPartTextureLocation(VoluciteWardenPartModel.Part part, String variant)
	{
		String variantString = variant.isEmpty() ? "" : "_" + variant;
		return Identifier.fromNamespaceAndPath(AerialHell.MODID, "textures/entity/volucite_warden/" + part.getName() + variantString + ".png");
	}

	@Override public Identifier getTextureLocation(VoluciteWardenPartRenderState renderState) {return renderState.texture;}
}