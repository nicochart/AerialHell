package fr.factionbedrock.aerialhell.Client.EntityRender.Helper;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.Model;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

//entity models lit like terrain, for very big entities : vanilla lights a whole entity with the light of a single block (at its eye), faces far from it stay dark next to a torch
//each model face is cut into tiles of a few blocks, lit with the world light : per tile corner (smooth, like terrain with the vanilla smooth lighting option), or per tile without this option
public class SmoothLightingRenderHelper
{
    public static final int SMOOTH_LIGHT = -1; //lightCoords to light the tiles with the model lighting (see submit)

    //like vanilla model submits, the model is set up and rendered at render time (custom geometry)
    //lightCoords : SMOOTH_LIGHT, or the same light for every vertex. the tiles don't depend on it : every pass of a model (base model, layers over it, emissive or not) gets the same vertices
    //a layer drawn over smooth lit faces with vanilla vertices would z-fight with them (same plane, other triangles : slightly different depths)
    public static <S> void submit(Model<? super S> model, S state, PoseStack poseStack, OrderedSubmitNodeCollector submitNodeCollector, RenderType renderType, ModelLighting lighting, int lightCoords, int overlayCoords, int color)
    {
        submitNodeCollector.submitCustomGeometry(poseStack, renderType, (pose, buffer) ->
        {
            Minecraft minecraft = Minecraft.getInstance();
            @Nullable ClientLevel level = minecraft.level;
            if (level == null) {return;}
            lighting.lightCache().prepare(level);
            PoseStack modelPoseStack = new PoseStack();
            modelPoseStack.last().set(pose);
            model.setupAnim(state);
            model.renderToBuffer(modelPoseStack, new TilingVertexConsumer(buffer, lighting, lightCoords, minecraft.options.ambientOcclusion().get()), 0, overlayCoords, color); //light given per tile
        });
    }

    //what lights a model : the world, and its own light source (null if it doesn't emit light)
    //cameraPos : model vertices are relative to the camera
    public record ModelLighting(LightCache lightCache, Vec3 cameraPos, @Nullable LightSource lightSource)
    {
        private int getLightCoords(double x, double y, double z, boolean smoothLighting)
        {
            int worldLight = smoothLighting ? this.lightCache.getLightCoords(x, y, z) : this.lightCache.getBlockLightCoords(x, y, z);
            if (this.lightSource == null) {return worldLight;}
            int blockLight = Math.max(LightCoordsUtil.smoothBlock(worldLight), this.lightSource.getBlockLight(x, y, z));
            return LightCoordsUtil.smoothPack(blockLight, LightCoordsUtil.smoothSky(worldLight));
        }
    }

    //light emitted by a model, spreading like a block light (1 level less per block along each axis). it only lights this model, nothing around it
    public record LightSource(Vec3 pos, int level)
    {
        private int getBlockLight(double x, double y, double z)
        {
            double distance = Math.abs(x - this.pos.x) + Math.abs(y - this.pos.y) + Math.abs(z - this.pos.z);
            return (int) Math.round(Math.min(15.0D, this.level - distance) * 16.0D); //16 steps per level, like LightCache
        }
    }

    //receives the model faces (ModelPart.Cube.compile : 4 vertices going around each face, with the same normal) and emits each of them cut into tiles of at most TILE_SIZE blocks
    //vanilla smooth lighting option on : each tile corner gets the world light at its position (interpolated). off : each tile gets the light of the block at its center, like terrain faces without this option
    //2 blocks tiles : light levels change linearly (1 level per block), so the interpolation between tile corners stays close to 1 block tiles, for 4 times fewer tiles
    //the light is read half a block in front of the face, like terrain faces lit by the air block in front of them
    private static class TilingVertexConsumer implements VertexConsumer
    {
        private static final float TILE_SIZE = 2.0F, NORMAL_OFFSET = 0.5F; //blocks

        private final VertexConsumer buffer;
        private final ModelLighting lighting;
        private final int lightCoords; //SMOOTH_LIGHT : lights of the model lighting. otherwise they are only read to choose the tiles (see emitTiles)
        private final boolean smoothLighting; //vanilla smooth lighting option : lights per tile corner, or per tile
        private final float[] xs = new float[4], ys = new float[4], zs = new float[4], us = new float[4], vs = new float[4];
        private int vertexCount, color, overlayCoords;
        private float nx, ny, nz;
        private int[] lights = new int[64]; //per tile corner (smooth lighting), or per tile

        private TilingVertexConsumer(VertexConsumer buffer, ModelLighting lighting, int lightCoords, boolean smoothLighting)
        {
            this.buffer = buffer;
            this.lighting = lighting;
            this.lightCoords = lightCoords;
            this.smoothLighting = smoothLighting;
        }

        @Override public void addVertex(float x, float y, float z, int color, float u, float v, int overlayCoords, int lightCoords, float nx, float ny, float nz)
        {
            this.xs[this.vertexCount] = x; this.ys[this.vertexCount] = y; this.zs[this.vertexCount] = z;
            this.us[this.vertexCount] = u; this.vs[this.vertexCount] = v;
            this.color = color; this.overlayCoords = overlayCoords;
            this.nx = nx; this.ny = ny; this.nz = nz;
            if (++this.vertexCount == 4) {this.vertexCount = 0; this.emitTiles();}
        }

        private void emitTiles()
        {
            boolean facesCamera = this.nx * this.xs[0] + this.ny * this.ys[0] + this.nz * this.zs[0] < 0.0F; //vertices are relative to the camera
            int tilesS = facesCamera ? this.getTileCount(1) : 1, tilesT = facesCamera ? this.getTileCount(3) : 1; //back faces are hidden by the cube front faces : emitted whole
            if (this.lightCoords != SMOOTH_LIGHT && tilesS * tilesT == 1) {this.emitTile(0, 0, 1, 1); return;} //no tile to choose : no light to read
            int lightsS = this.smoothLighting ? tilesS + 1 : tilesS, lightsT = this.smoothLighting ? tilesT + 1 : tilesT;
            if (this.lights.length < lightsS * lightsT) {this.lights = new int[lightsS * lightsT];}
            float lightOffset = this.smoothLighting ? 0.0F : 0.5F; //tile corners, or tile centers
            Vec3 cameraPos = this.lighting.cameraPos();
            boolean uniformLight = true;
            for (int j = 0; j < lightsT; j++)
            {
                for (int i = 0; i < lightsS; i++)
                {
                    float s = (i + lightOffset) / tilesS, t = (j + lightOffset) / tilesT;
                    double x = cameraPos.x + lerp(this.xs, s, t) + this.nx * NORMAL_OFFSET, y = cameraPos.y + lerp(this.ys, s, t) + this.ny * NORMAL_OFFSET, z = cameraPos.z + lerp(this.zs, s, t) + this.nz * NORMAL_OFFSET;
                    int light = this.lighting.getLightCoords(x, y, z, this.smoothLighting);
                    this.lights[j * lightsS + i] = light;
                    uniformLight &= light == this.lights[0];
                }
            }
            if (uniformLight) {tilesS = 1; tilesT = 1; this.lights[1] = this.lights[2] = this.lights[3] = this.lights[0];} //same light everywhere : the face is emitted whole
            for (int j = 0; j < tilesT; j++)
            {
                for (int i = 0; i < tilesS; i++) {this.emitTile(i, j, tilesS, tilesT);}
            }
        }

        private void emitTile(int i, int j, int tilesS, int tilesT)
        {
            this.emitCorner(i, j, i, j, tilesS, tilesT);
            this.emitCorner(i + 1, j, i, j, tilesS, tilesT);
            this.emitCorner(i + 1, j + 1, i, j, tilesS, tilesT);
            this.emitCorner(i, j + 1, i, j, tilesS, tilesT);
        }

        //corner (i, j) of the tile (tileI, tileJ)
        private void emitCorner(int i, int j, int tileI, int tileJ, int tilesS, int tilesT)
        {
            float s = (float) i / tilesS, t = (float) j / tilesT;
            int light = this.lightCoords != SMOOTH_LIGHT ? this.lightCoords : this.smoothLighting ? this.lights[j * (tilesS + 1) + i] : this.lights[tileJ * tilesS + tileI];
            this.buffer.addVertex(lerp(this.xs, s, t), lerp(this.ys, s, t), lerp(this.zs, s, t), this.color, lerp(this.us, s, t), lerp(this.vs, s, t), this.overlayCoords, light, this.nx, this.ny, this.nz);
        }

        //tiles along the edge from vertex 0 to the given vertex (1 or 3)
        private int getTileCount(int vertex)
        {
            float dx = this.xs[vertex] - this.xs[0], dy = this.ys[vertex] - this.ys[0], dz = this.zs[vertex] - this.zs[0];
            return Math.max(1, Mth.ceil(Mth.sqrt(dx * dx + dy * dy + dz * dz) / TILE_SIZE));
        }

        //bilinear interpolation over the face : s from vertex 0 toward vertex 1, t from vertex 0 toward vertex 3
        private static float lerp(float[] values, float s, float t) {return Mth.lerp(t, Mth.lerp(s, values[0], values[1]), Mth.lerp(s, values[3], values[2]));}

        //chained vertex calls are not used by model parts : forwarded without tiling
        @Override public VertexConsumer addVertex(float x, float y, float z) {return this.buffer.addVertex(x, y, z);}
        @Override public VertexConsumer setColor(int r, int g, int b, int a) {return this.buffer.setColor(r, g, b, a);}
        @Override public VertexConsumer setColor(int color) {return this.buffer.setColor(color);}
        @Override public VertexConsumer setUv(float u, float v) {return this.buffer.setUv(u, v);}
        @Override public VertexConsumer setUv1(int u, int v) {return this.buffer.setUv1(u, v);}
        @Override public VertexConsumer setUv2(int u, int v) {return this.buffer.setUv2(u, v);}
        @Override public VertexConsumer setUv3(float u, float v) {return this.buffer.setUv3(u, v);}
        @Override public VertexConsumer setNormal(float x, float y, float z) {return this.buffer.setNormal(x, y, z);}
        @Override public VertexConsumer setLineWidth(float width) {return this.buffer.setLineWidth(width);}
    }

    //world light at any position : interpolated between the 8 nearest block centers (like terrain smooth lighting), or light of the block at this position
    //each block light is read once per tick : the cache is shared by every render of its owner during a tick (light changes are not that fast)
    public static class LightCache
    {
        @Nullable private ClientLevel level;
        private long gameTime;
        private final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        private final Long2IntOpenHashMap blockLights = new Long2IntOpenHashMap(); //block light | sky light << 4

        public LightCache() {this.blockLights.defaultReturnValue(-1);}

        //to call before reading lights, at render time
        public LightCache prepare(ClientLevel level)
        {
            if (level == this.level && level.getGameTime() == this.gameTime) {return this;}
            this.level = level;
            this.gameTime = level.getGameTime();
            this.blockLights.clear();
            return this;
        }

        //light coords with fractional light levels (16 steps per level), like terrain smooth lighting
        public int getLightCoords(double x, double y, double z)
        {
            double cx = x - 0.5D, cy = y - 0.5D, cz = z - 0.5D; //relative to block centers
            int x0 = Mth.floor(cx), y0 = Mth.floor(cy), z0 = Mth.floor(cz);
            float fx = (float) (cx - x0), fy = (float) (cy - y0), fz = (float) (cz - z0);
            float blockLight = 0.0F, skyLight = 0.0F;
            for (int corner = 0; corner < 8; corner++)
            {
                int dx = corner & 1, dy = corner >> 1 & 1, dz = corner >> 2 & 1;
                float weight = (dx == 1 ? fx : 1.0F - fx) * (dy == 1 ? fy : 1.0F - fy) * (dz == 1 ? fz : 1.0F - fz);
                if (weight <= 0.0F) {continue;} //position on a block center plane : 4 blocks only
                int light = this.getLight(x0 + dx, y0 + dy, z0 + dz);
                blockLight += weight * (light & 15);
                skyLight += weight * (light >> 4);
            }
            return Math.round(blockLight * 16.0F) | Math.round(skyLight * 16.0F) << 16;
        }

        //light coords of the block at this position, without interpolation (like terrain faces without the smooth lighting option)
        public int getBlockLightCoords(double x, double y, double z)
        {
            int light = this.getLight(Mth.floor(x), Mth.floor(y), Mth.floor(z));
            return LightCoordsUtil.pack(light & 15, light >> 4);
        }

        private int getLight(int x, int y, int z)
        {
            long key = BlockPos.asLong(x, y, z);
            int light = this.blockLights.get(key);
            if (light < 0)
            {
                this.pos.set(x, y, z);
                light = this.level.getBrightness(LightLayer.BLOCK, this.pos) | this.level.getBrightness(LightLayer.SKY, this.pos) << 4;
                this.blockLights.put(key, light);
            }
            return light;
        }
    }
}
