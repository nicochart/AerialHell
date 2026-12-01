package fr.factionbedrock.aerialhell.Client.BlockBakedModels;

import com.mojang.math.Quadrant;
import com.mojang.serialization.MapCodec;
import fr.factionbedrock.aerialhell.AerialHell;
import fr.factionbedrock.aerialhell.Block.GlyphBlock;
import net.fabricmc.fabric.api.client.model.loading.v1.CustomUnbakedBlockStateModel;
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

import java.util.ArrayList;
import java.util.List;

//client side only blockstate model
//base model + the state glyph on each enabled side face
//faster to load than a multipart : glyph and faces are read from the state, instead of testing 4 * 46 = 184 conditions (+ 1 for the base model) on each state
//neoforge : one model for all the states, collectParts gets the state there (here one light model per state, the parts being baked once per block)
public class GlyphBlockBakedModel implements BlockStateModel
{
    private static final BooleanProperty[] FACES = {GlyphBlock.NORTH, GlyphBlock.EAST, GlyphBlock.SOUTH, GlyphBlock.WEST}; //glyph model y rotation : 0, 90, 180, 270

    private final BlockStateModel base;
    private final List<BlockStateModelPart> glyphParts; //glyph planes shown by the state
    private final @BakedQuad.MaterialFlags int glyphFlags;
    private final @BakedQuad.MaterialFlags int materialFlags; //base and every glyph plane, like a multipart

    private GlyphBlockBakedModel(BlockStateModel base, List<BlockStateModelPart> glyphParts, @BakedQuad.MaterialFlags int materialFlags)
    {
        this.base = base;
        this.glyphParts = glyphParts;
        int flags = 0;
        for (BlockStateModelPart part : glyphParts) {flags |= part.materialFlags();}
        this.glyphFlags = flags;
        this.materialFlags = materialFlags;
    }

    @Override public void collectParts(RandomSource random, List<BlockStateModelPart> output)
    {
        random.setSeed(random.nextLong()); //same random use as a multipart model : volucite glyph blocks keep their base variant
        this.base.collectParts(random, output);
        output.addAll(this.glyphParts);
    }

    @Override public @BakedQuad.MaterialFlags int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {return this.base.materialFlags(level, pos, state, random) | this.glyphFlags;}
    @Override public Material.Baked particleMaterial() {return this.base.particleMaterial();}
    @Override public @BakedQuad.MaterialFlags int materialFlags() {return this.materialFlags;}

    //base model and glyph planes ([glyph index][face]) of a glyph block, baked once for all its states
    private record BlockParts(BlockStateModel base, BlockStateModelPart[][] glyphParts, int materialFlags)
    {
        private GlyphBlockBakedModel forState(BlockState state)
        {
            List<BlockStateModelPart> stateGlyphParts = new ArrayList<>(FACES.length);
            BlockStateModelPart[] faces = this.glyphParts[state.getValue(GlyphBlock.GLYPH_INDEX)];
            for (int face = 0; face < FACES.length; face++) {if (state.getValue(FACES[face])) {stateGlyphParts.add(faces[face]);}}
            return new GlyphBlockBakedModel(this.base, stateGlyphParts, this.materialFlags);
        }
    }

    public record Unbaked(BlockStateModel.Unbaked base) implements CustomUnbakedBlockStateModel
    {
        public static final MapCodec<Unbaked> MAP_CODEC = BlockStateModel.Unbaked.CODEC.fieldOf("base").xmap(Unbaked::new, Unbaked::base);

        @Override public MapCodec<Unbaked> codec() {return MAP_CODEC;}

        @Override public void resolveDependencies(ResolvableModel.Resolver resolver)
        {
            this.base.resolveDependencies(resolver);
            for (int glyph = 0; glyph <= GlyphBlock.GLYPH_MAX_INDEX; glyph++) {resolver.markDependency(glyphModel(glyph));}
        }

        //without a block state (used out of a blockstate variant) : base model only
        @Override public BlockStateModel bake(ModelBaker baker) {return this.base.bake(baker);}

        @Override public BlockStateModel.UnbakedRoot asRoot() {return new Root(this);}

        private BlockParts bakeBlockParts(ModelBaker baker)
        {
            BlockStateModel base = this.base.bake(baker);
            int flags = base.materialFlags();
            BlockStateModelPart[][] glyphParts = new BlockStateModelPart[GlyphBlock.GLYPH_MAX_INDEX + 1][FACES.length];
            for (int glyph = 0; glyph <= GlyphBlock.GLYPH_MAX_INDEX; glyph++)
            {
                Variant variant = new Variant(glyphModel(glyph)).withUvLock(true);
                for (int face = 0; face < FACES.length; face++)
                {
                    glyphParts[glyph][face] = variant.withYRot(Quadrant.values()[face]).bake(baker);
                    flags |= glyphParts[glyph][face].materialFlags();
                }
            }
            return new BlockParts(base, glyphParts, flags);
        }

        private static Identifier glyphModel(int glyph) {return AerialHell.id("block/glyph_" + glyph);}
    }

    //one model per state, picking its glyph planes in the block parts (baked on the first state, like a multipart)
    private static class Root implements BlockStateModel.UnbakedRoot
    {
        private final Unbaked unbaked;
        private final ModelBaker.SharedOperationKey<BlockParts> blockPartsKey;

        private Root(Unbaked unbaked)
        {
            this.unbaked = unbaked;
            this.blockPartsKey = unbaked::bakeBlockParts;
        }

        @Override public void resolveDependencies(ResolvableModel.Resolver resolver) {this.unbaked.resolveDependencies(resolver);}

        @Override public BlockStateModel bake(BlockState state, ModelBaker baker) {return baker.compute(this.blockPartsKey).forState(state);}

        //states with the same glyph and faces look the same (core_protected has no visual)
        @Override public Object visualEqualityGroup(BlockState state)
        {
            return List.of(this, state.getValue(GlyphBlock.GLYPH_INDEX), state.getValue(GlyphBlock.NORTH), state.getValue(GlyphBlock.EAST), state.getValue(GlyphBlock.SOUTH), state.getValue(GlyphBlock.WEST));
        }
    }
}
