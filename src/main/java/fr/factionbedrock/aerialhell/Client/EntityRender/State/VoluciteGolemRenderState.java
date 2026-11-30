package fr.factionbedrock.aerialhell.Client.EntityRender.State;

import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class VoluciteGolemRenderState extends AerialHellGolemRenderState
{
    public boolean isPristine;
    public Vec3 beamTargetPosition;
    public Vec3 beamStartPosition;
    public float maxBeamLength;
    public float beamScale;
    public int beamColor;
    public float beamConvergenceAngle;
    @Nullable public Identifier beamTexture;
}
