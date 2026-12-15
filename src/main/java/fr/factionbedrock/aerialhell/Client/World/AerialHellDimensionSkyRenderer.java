package fr.factionbedrock.aerialhell.Client.World;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import fr.factionbedrock.aerialhell.AerialHell;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class AerialHellDimensionSkyRenderer
{
	private static VertexBuffer starBuffer;
	//private final VertexFormat skyVertexFormat = DefaultVertexFormat.POSITION;

	private static final ResourceLocation AERIAL_HELL_SUN_LOCATION = AerialHell.id("textures/environment/aerial_hell_sun.png");
	private static final ResourceLocation AERIAL_HELL_MOON_PHASES_LOCATION = AerialHell.id("textures/environment/aerial_hell_moon_phases.png");

	// Copy from net.minecraft.client.renderer.LevelRenderer
	private static void generateStars()
	{
		Tesselator tesselator = Tesselator.getInstance();
		BufferBuilder bufferbuilder = tesselator.getBuilder();
		RenderSystem.setShader(GameRenderer::getPositionShader);
		if (starBuffer != null) {starBuffer.close();}

		starBuffer = new VertexBuffer(VertexBuffer.Usage.STATIC);
		BufferBuilder.RenderedBuffer renderedBuffer = renderStars(bufferbuilder);
		starBuffer.bind();
		starBuffer.upload(renderedBuffer);
		VertexBuffer.unbind();
	}

	// Copy from net.minecraft.client.renderer.LevelRenderer renderSky(PoseStack matrixStackIn, float partialTicks) function, only overworld part
	@SuppressWarnings("deprecation")
	public static boolean render(ClientLevel world, PoseStack matrixstack, Matrix4f projectionMatrix, float partialTicks, Camera camera, boolean isFoggy, Runnable setupFog)
	{
		LevelRenderer worldRenderer = Minecraft.getInstance().levelRenderer;
		setupFog.run();
		if (!isFoggy)
		{
			FogType fogtype = camera.getFluidInCamera();
			if (fogtype != FogType.POWDER_SNOW && fogtype != FogType.LAVA && !doesMobEffectBlockSky(camera))
			{
				Vec3 vec3 = world.getSkyColor(camera.getPosition(), partialTicks);
				float f = (float)vec3.x;
				float f1 = (float)vec3.y;
				float f2 = (float)vec3.z;
				FogRenderer.levelFogColor();
				BufferBuilder bufferbuilder = Tesselator.getInstance().getBuilder();
				RenderSystem.depthMask(false);
				RenderSystem.setShaderColor(f, f1, f2, 1.0F);
				ShaderInstance shaderProgram = RenderSystem.getShader();
				worldRenderer.skyBuffer.bind();
				worldRenderer.skyBuffer.drawWithShader(matrixstack.last().pose(), projectionMatrix, shaderProgram);
				VertexBuffer.unbind();
				RenderSystem.enableBlend();
				//no sunrise / sunset effect in sky (don't know how to remove fog effect yet)
				RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
				matrixstack.pushPose();
				//float rainReduction = 1.0F - level.getRainLevel(partialTicks); No rain effect on shader color
				//RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, rainReduction);

				matrixstack.mulPose(Axis.YP.rotationDegrees(-90.0F));
				matrixstack.mulPose(Axis.XP.rotationDegrees(world.getTimeOfDay(partialTicks) * 360.0F));
				//sun and moon
				float moonBrightness = Math.min(world.getStarBrightness(partialTicks) * 2, 1.0F); //Moon brightness = 0.0F during the day, 1.0F during the night. Using / 0.5F and "min" because StarBrightness is never 1.0F (never above 0.6F) apparently
				float sunBrightness = 1.0F - moonBrightness; //Sun brightness = 1.0F during the day, 0.0F during the night
				RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, sunBrightness); //Sun is visible only during the day
				Matrix4f matrix4f1 = matrixstack.last().pose();
				float f12 = 30.0F;
				RenderSystem.setShader(GameRenderer::getPositionTexShader);
				RenderSystem.setShaderTexture(0, AERIAL_HELL_SUN_LOCATION);
				bufferbuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
				bufferbuilder.vertex(matrix4f1, -f12, 100.0F, -f12).uv(0.0F, 0.0F).endVertex();
				bufferbuilder.vertex(matrix4f1, f12, 100.0F, -f12).uv(1.0F, 0.0F).endVertex();
				bufferbuilder.vertex(matrix4f1, f12, 100.0F, f12).uv(1.0F, 1.0F).endVertex();
				bufferbuilder.vertex(matrix4f1, -f12, 100.0F, f12).uv(0.0F, 1.0F).endVertex();
				BufferUploader.drawWithShader(bufferbuilder.end());
				RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, moonBrightness); //Moon is visible only at night
				f12 = 20.0F;
				RenderSystem.setShaderTexture(0, AERIAL_HELL_MOON_PHASES_LOCATION);
				int k = world.getMoonPhase();
				int l = k % 4;
				int i1 = k / 4 % 2;
				float f13 = (float)(l + 0) / 4.0F;
				float f14 = (float)(i1 + 0) / 2.0F;
				float f15 = (float)(l + 1) / 4.0F;
				float f16 = (float)(i1 + 1) / 2.0F;
				bufferbuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
				bufferbuilder.vertex(matrix4f1, -f12, -100.0F, f12).uv(f15, f16).endVertex();
				bufferbuilder.vertex(matrix4f1, f12, -100.0F, f12).uv(f13, f16).endVertex();
				bufferbuilder.vertex(matrix4f1, f12, -100.0F, -f12).uv(f13, f14).endVertex();
				bufferbuilder.vertex(matrix4f1, -f12, -100.0F, -f12).uv(f15, f14).endVertex();
				BufferUploader.drawWithShader(bufferbuilder.end());

				//stars
				float starBrightness = world.getStarBrightness(partialTicks); //* rainReduction; no Rain effect
				if (starBrightness > 0.0F)
				{
					//if (starBrightness > 0.7F) {starBrightness = 0.7F;} //maximum brightness = 0.7F
					RenderSystem.setShaderColor(starBrightness, starBrightness, starBrightness, starBrightness);
					FogRenderer.setupNoFog();
					if (starBuffer == null) {generateStars();}
					starBuffer.bind();
					starBuffer.drawWithShader(matrixstack.last().pose(), projectionMatrix, GameRenderer.getPositionShader());
					VertexBuffer.unbind();
					setupFog.run();
				}

				RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
				RenderSystem.disableBlend();
				RenderSystem.defaultBlendFunc();
				matrixstack.popPose();
				RenderSystem.setShaderColor(0.0F, 0.0F, 0.0F, 1.0F);
				//no fog change when y < sea level
				RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
				RenderSystem.depthMask(true);
			}
		}
		return true;
	}

	private static boolean doesMobEffectBlockSky(Camera camera)
	{
		return !(camera.getEntity() instanceof LivingEntity livingentity) ? false : livingentity.hasEffect(MobEffects.BLINDNESS) || livingentity.hasEffect(MobEffects.DARKNESS);
	}

	// Copy from net.minecraft.client.renderer.LevelRenderer drawStars(BufferBuilder bufferBuilderIn) but with more stars
	private static BufferBuilder.RenderedBuffer renderStars(BufferBuilder buffer)
	{
		RandomSource rand = RandomSource.create(10842L);
		buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);

		//vecx & vecz are angular coordinates, vecy is distance - lens effect (0.0 looks like the cluster is closer, bigger. 1.0 or -1.0 is far away, smaller)
		//vecx is horizontal angle and vecz vertical angle. vecx = 0 -> vertically aligned with the moon
		renderStarCluster(buffer, 500, new Vector3f(0.3F, -0.7F, 0.25F), new Vector3f(0.5F, 0.5F, 0.8F), 0.1F, 0.6F, rand);
		renderStarCluster(buffer, 600, new Vector3f(-0.3F, -0.6F, -0.7F), new Vector3f(0.5F, 0.5F, 0.6F), 0.2F, 0.5F, rand);
		renderStarCluster(buffer, 400, new Vector3f(0.2F, 0.2F, -0.7F), new Vector3f(0.5F, 0.3F, 0.5F), 0.1F, 0.4F, rand);
		renderStarCluster(buffer, 600, new Vector3f(0.65F, 0.7F, 0.45F), new Vector3f(0.7F, 0.6F, 0.7F), 0.3F, 0.6F, rand);
		renderStarCluster(buffer, 700, new Vector3f(-0.8F, 0.1F, -0.5F), new Vector3f(0.8F, 0.7F, 0.7F), 0.1F, 0.6F, rand);
		renderStarCluster(buffer, 500, new Vector3f(0.7F, 0.75F, -0.4F), new Vector3f(0.6F, 0.5F, 0.6F), 0.15F, 0.4F, rand);
		renderScatteredStars(buffer, 2000, 0.01F, 0.4F, rand);
		return buffer.end();
	}

	private static void renderScatteredStars(BufferBuilder builder, int starNumber, float bigChance, float bigSizeBonus, RandomSource rand)
	{
		for (int i = 0; i < starNumber; i++)
		{
			Vector3f starVec = createRandomStar(rand);
			float starSize = 0.15F + rand.nextFloat() * 0.1F;
			if (rand.nextFloat() < bigChance) {starSize += rand.nextFloat() * bigSizeBonus;}

			double lengthSquared = Mth.lengthSquared(starVec.x, starVec.y, starVec.z);
			if (lengthSquared < 1.0D && lengthSquared > 0.01D)
			{
				lengthSquared = 1.0D / Math.sqrt(lengthSquared);
				starVec.mul((float) lengthSquared);
				generateStar(builder, starVec, starSize, rand);
			}
		}
	}

	private static void renderStarCluster(BufferBuilder builder, int starNumber, Vector3f origin, Vector3f size, float bigChance, float bigSizeBonus, RandomSource rand)
	{
		for (int i = 0; i < starNumber; i++)
		{
			Vector3f starVec = createRandomStar(origin, size, rand);
			float starSize = 0.15F + rand.nextFloat() * 0.1F;
			if (rand.nextFloat() < bigChance) {starSize += rand.nextFloat() * bigSizeBonus;}

			double lengthSquared = Mth.lengthSquared(starVec.x, starVec.y, starVec.z);
			if (lengthSquared < 1.0D && lengthSquared > 0.01D)
			{
				lengthSquared = 1.0D / Math.sqrt(lengthSquared);
				starVec.mul((float) lengthSquared);
				if (isStarInsideCluster(origin, starVec, new Vector3f(size).mul(0.70F)))
				{
					generateStar(builder, starVec, starSize, rand);
				}
				else if (isStarInsideCluster(origin, starVec, size))
				{
					if (rand.nextFloat() < 0.6F) {generateStar(builder, starVec, starSize, rand);}
				}
				else if (isStarInsideCluster(origin, starVec, new Vector3f(size).mul(1.15F)))
				{
					if (rand.nextFloat() < 0.2F) {generateStar(builder, starVec, starSize, rand);}
				}
			}
		}
	}

	private static void generateStar(BufferBuilder buffer, Vector3f starVec, float starSize, RandomSource rand)
	{
		double f1 = starVec.x;
		double f2 = starVec.y;
		double f3 = starVec.z;
		starVec.mul(100.0F);
		double d5 = starVec.x;
		double d6 = starVec.y;
		double d7 = starVec.z;
		double d8 = Math.atan2(f1, f3);
		double d9 = Math.sin(d8);
		double d10 = Math.cos(d8);
		double d11 = Math.atan2(Math.sqrt(f1 * f1 + f3 * f3), f2);
		double d12 = Math.sin(d11);
		double d13 = Math.cos(d11);
		double d14 = rand.nextDouble() * Math.PI * 2.0D;
		double d15 = Math.sin(d14);
		double d16 = Math.cos(d14);

		for(int j = 0; j < 4; ++j)
		{
			double d18 = (double)((j & 2) - 1) * starSize;
			double d19 = (double)((j + 1 & 2) - 1) * starSize;
			double d21 = d18 * d16 - d19 * d15;
			double d22 = d19 * d16 + d18 * d15;
			double d23 = d21 * d12 + 0.0D * d13;
			double d24 = 0.0D * d12 - d21 * d13;
			double d25 = d24 * d9 - d22 * d10;
			double d26 = d22 * d9 + d24 * d10;
			buffer.vertex(d5 + d25, d6 + d23, d7 + d26).endVertex();
		}
	}

	private static Vector3f createRandomStar(Vector3f origin, Vector3f size, RandomSource rand)
	{
		return new Vector3f(origin.x + size.x * (rand.nextFloat() - 0.5F), origin.y + size.y * (rand.nextFloat() - 0.5F), origin.z + size.z * (rand.nextFloat() - 0.5F));
	}

	private static Vector3f createRandomStar(RandomSource rand)
	{
		return new Vector3f(rand.nextFloat() * 2.0F - 1.0F, rand.nextFloat() * 2.0F - 1.0F, rand.nextFloat() * 2.0F - 1.0F);
	}

	protected static boolean isStarInsideCluster(Vector3f clusterCenter, Vector3f star, Vector3f clusterSize)
	{
		float x = star.x - clusterCenter.x, y = star.y - clusterCenter.y, z = star.z - clusterCenter.z;
		float sizex = clusterSize.x/2, sizey = clusterSize.y/2, sizez = clusterSize.z/2;
		return x*x/(sizex*sizex) + y*y/(sizey*sizey) + z*z/(sizez*sizez) < 1.0F;
	}
}
