package fr.factionbedrock.aerialhell.Client.BlockBakedModels;

import com.mojang.math.Quadrant;
import com.mojang.serialization.MapCodec;
import fr.factionbedrock.aerialhell.AerialHell;
import fr.factionbedrock.aerialhell.Block.GlyphBlock;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.block.dispatch.Variant;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.neoforged.neoforge.client.model.DynamicBlockStateModel;
import net.neoforged.neoforge.client.model.block.CustomUnbakedBlockStateModel;

import java.util.ArrayList;
import java.util.List;

//client side only blockstate model
//base model + the state glyph on each enabled side face
//faster to load than a multipart : glyph and faces are read from the state, instead of testing 4 * 46 = 184 conditions (+ 1 for the base model) on each state
public class GlyphBlockBakedModel implements DynamicBlockStateModel
{
    private static final BooleanProperty[] FACES = {GlyphBlock.NORTH, GlyphBlock.EAST, GlyphBlock.SOUTH, GlyphBlock.WEST}; //glyph model y rotation : 0, 90, 180, 270

    private final BlockStateModel base;
    private final BlockStateModelPart[][] glyphParts; //[glyph index][face]
    private final @BakedQuad.MaterialFlags int materialFlags;

    public GlyphBlockBakedModel(BlockStateModel base, BlockStateModelPart[][] glyphParts)
    {
        this.base = base;
        this.glyphParts = glyphParts;
        int flags = base.materialFlags();
        for (BlockStateModelPart[] faces : glyphParts) {for (BlockStateModelPart part : faces) {flags |= part.materialFlags();}}
        this.materialFlags = flags;
    }

    @Override public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockStateModelPart> output)
    {
        random.setSeed(random.nextLong()); //same random use as a multipart model : volucite glyph blocks keep their base variant
        this.base.collectParts(level, pos, state, random, output);
        this.collectGlyphParts(state, output);
    }

    //glyph planes shown by the state (none for a state of another block, e.g. a call without context)
    private void collectGlyphParts(BlockState state, List<BlockStateModelPart> output)
    {
        if (!state.hasProperty(GlyphBlock.GLYPH_INDEX)) {return;}
        BlockStateModelPart[] faces = this.glyphParts[state.getValue(GlyphBlock.GLYPH_INDEX)];
        for (int face = 0; face < FACES.length; face++) {if (state.getValue(FACES[face])) {output.add(faces[face]);}}
    }

    @Override public @BakedQuad.MaterialFlags int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state)
    {
        List<BlockStateModelPart> glyphParts = new ArrayList<>(FACES.length);
        this.collectGlyphParts(state, glyphParts);
        int flags = this.base.materialFlags(level, pos, state);
        for (BlockStateModelPart part : glyphParts) {flags |= part.materialFlags();}
        return flags;
    }

    @Override public Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state) {return this.base.particleMaterial(level, pos, state);}
    @Override public Material.Baked particleMaterial() {return this.base.particleMaterial();}
    @Override public @BakedQuad.MaterialFlags int materialFlags() {return this.materialFlags;}

    public record Unbaked(BlockStateModel.Unbaked base) implements CustomUnbakedBlockStateModel
    {
        public static final MapCodec<Unbaked> MAP_CODEC = BlockStateModel.Unbaked.CODEC.fieldOf("base").xmap(Unbaked::new, Unbaked::base);

        @Override public MapCodec<Unbaked> codec() {return MAP_CODEC;}

        @Override public void resolveDependencies(ResolvableModel.Resolver resolver)
        {
            this.base.resolveDependencies(resolver);
            for (int glyph = 0; glyph <= GlyphBlock.GLYPH_MAX_INDEX; glyph++) {resolver.markDependency(glyphModel(glyph));}
        }

        @Override public BlockStateModel bake(ModelBaker baker)
        {
            BlockStateModelPart[][] glyphParts = new BlockStateModelPart[GlyphBlock.GLYPH_MAX_INDEX + 1][FACES.length];
            for (int glyph = 0; glyph <= GlyphBlock.GLYPH_MAX_INDEX; glyph++)
            {
                Variant variant = new Variant(glyphModel(glyph)).withUvLock(true);
                for (int face = 0; face < FACES.length; face++) {glyphParts[glyph][face] = variant.withYRot(Quadrant.values()[face]).bake(baker);}
            }
            return new GlyphBlockBakedModel(this.base.bake(baker), glyphParts);
        }

        //states with the same glyph and faces look the same (core_protected has no visual)
        @Override public BlockStateModel.UnbakedRoot asRoot()
        {
            return new BlockStateModel.SimpleCachedUnbakedRoot(this)
            {
                @Override public Object visualEqualityGroup(BlockState state)
                {
                    return List.of(this, state.getValue(GlyphBlock.GLYPH_INDEX), state.getValue(GlyphBlock.NORTH), state.getValue(GlyphBlock.EAST), state.getValue(GlyphBlock.SOUTH), state.getValue(GlyphBlock.WEST));
                }
            };
        }

        private static Identifier glyphModel(int glyph) {return Identifier.fromNamespaceAndPath(AerialHell.MODID, "block/glyph_" + glyph);}
    }
}
