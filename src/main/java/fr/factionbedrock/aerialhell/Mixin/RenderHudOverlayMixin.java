package fr.factionbedrock.aerialhell.Mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import fr.factionbedrock.aerialhell.AerialHell;
import fr.factionbedrock.aerialhell.Registry.AerialHellMobEffects;
import fr.factionbedrock.aerialhell.Registry.Misc.AerialHellTags;
import fr.factionbedrock.aerialhell.Util.EntityHelper;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class RenderHudOverlayMixin
{
    private static final ResourceLocation VULNERABLE_OVERLAY = AerialHell.id("textures/misc/vulnerability_blur.png");
    private static final ResourceLocation LIQUID_OF_THE_GODS_OVERLAY = AerialHell.id("textures/block/liquid_of_the_gods_overlay.png");
    private static final ResourceLocation AERIAL_HELL_PORTAL_OVERLAY = new ResourceLocation(AerialHell.MODID, "textures/misc/aerial_hell_portal_overlay.png");

    @Inject(method = "render", at = @At("HEAD"))
    private void renderMiscOverlays(GuiGraphics context, float partialTick, CallbackInfo callbackInfo)
    {
        Gui hud = (Gui) (Object) this;
        Player player = hud.minecraft.player;

        if (player == null) {return;}

        if (EntityHelper.isLivingEntityVulnerable(player))
        {
            float alpha = Math.min(20, player.getEffect(AerialHellMobEffects.VULNERABILITY).getDuration()) / 20.0F;
            renderOverlay(context, VULNERABLE_OVERLAY, alpha);
        }

        if (EntityHelper.isLivingEntityUnderAerialHellPortalEffect(player))
        {
            int duration = player.getEffect(AerialHellMobEffects.AERIAL_HELL_PORTAL).getDuration();
            float alphaToSub = Mth.sin(duration / 5.0F) * 0.2F + 0.2F;
            float baseAlpha = Math.min(20, duration) / 20.0F;
            renderOverlay(context, AERIAL_HELL_PORTAL_OVERLAY, Math.max(0.0F, baseAlpha - alphaToSub));
        }

        FluidState fluidState = EntityHelper.getInLiquidFluidState(player);
        if (fluidState != null && fluidState.is(AerialHellTags.Fluids.LIQUID_OF_THE_GODS))
        {
            renderOverlay(context, LIQUID_OF_THE_GODS_OVERLAY, 1.0F);
        }
    }

    //copy of net.minecraft.client.gui.hud.InGameHud method of same name
    private void renderOverlay(GuiGraphics context, ResourceLocation texture, float opacity)
    {
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        context.setColor(1.0F, 1.0F, 1.0F, opacity);
        context.blit(texture, 0, 0, -90, 0.0F, 0.0F, context.guiWidth(), context.guiHeight(), context.guiWidth(), context.guiHeight());
        RenderSystem.disableBlend();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        context.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }
}
