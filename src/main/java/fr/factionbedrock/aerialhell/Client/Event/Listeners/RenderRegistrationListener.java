package fr.factionbedrock.aerialhell.Client.Event.Listeners;

import fr.factionbedrock.aerialhell.AerialHell;
import fr.factionbedrock.aerialhell.Client.BlockBakedModels.GlyphBlockBakedModel;
import fr.factionbedrock.aerialhell.Client.BlockBakedModels.PhasedGlowBlockBakedModel;
import fr.factionbedrock.aerialhell.Client.BlockEntityRenderer.AerialHellChestBlockEntityRenderer;
import fr.factionbedrock.aerialhell.Client.BlockEntityRenderer.AerialHellChestMimicBlockEntityRenderer;
import fr.factionbedrock.aerialhell.Client.BlockEntityRenderer.VoluciteBarrierRenderer;
import fr.factionbedrock.aerialhell.Client.EntityModels.*;
import fr.factionbedrock.aerialhell.Client.EntityRender.*;
import fr.factionbedrock.aerialhell.Client.Texture.PhasedAnimationSpriteSource;
import fr.factionbedrock.aerialhell.Client.Util.ShiftedModelRenderHelper;
import fr.factionbedrock.aerialhell.Registry.AerialHellBlockEntities;
import fr.factionbedrock.aerialhell.Registry.AerialHellBlocks;
import fr.factionbedrock.aerialhell.Registry.Entities.AerialHellEntities;
import net.fabricmc.fabric.api.client.model.loading.v1.CustomUnbakedBlockStateModel;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.SpriteSourceRegistry;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.blockentity.HangingSignRenderer;
import net.minecraft.client.renderer.blockentity.StandingSignRenderer;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.world.level.block.state.BlockState;

public class RenderRegistrationListener
{
    public static void registerBlockRenderLayers()
    {
        ChunkSectionLayer translucent = ChunkSectionLayer.TRANSLUCENT;
        ChunkSectionLayer cutout = ChunkSectionLayer.CUTOUT;

        //TODO is it still necessary ?
        /*
        BlockRenderLayerMap.putBlock(AerialHellBlocks.AERIAL_HELL_PORTAL, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.GHOST_BOAT_CHEST, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.GHOST_BOAT_PLANKS, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.GHOST_BOAT_LOG, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.GHOST_BOAT_WOOD, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.GHOST_BOAT_SLAB, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.GHOST_BOAT_STAIRS, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.GHOST_BOAT_FENCE, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.GHOST_BOAT_GATE, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.GHOST_BOAT_DOOR, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.GHOST_BOAT_TRAPDOOR, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.GHOST_STELLAR_COBBLESTONE, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.GHOST_STELLAR_FURNACE, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.GHOST_BOAT_WOOL, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.GHOST_RUBY_BLOCK, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.GHOST_FLUORITE_BLOCK, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.GHOST_AZURITE_BLOCK, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.GHOST_GOLD_BLOCK, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.GHOST_BOAT_BARREL, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.GHOST_BOAT_CRAFTING_TABLE, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.GHOST_BOAT_VINE_ROPE_SPOOL, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.GHOST_LANTERN, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.WHITE_SOLID_ETHER, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.BLUE_SOLID_ETHER, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.CRYSTAL_BLOCK, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.STELLAR_STONE_CRYSTAL_BLOCK, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.SHADOW_CRYSTAL_BLOCK, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.SHADOW_CRYSTAL_BLOCK, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.CRYSTALLIZED_LEAVES, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.CRYSTALLIZED_FIRE, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.GOLDEN_SOLID_ETHER, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.GREEN_SOLID_ETHER, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.PURPLE_SOLID_ETHER, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.GLOWING_STICK_FRUIT_VINES, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.GLOWING_STICK_FRUIT_VINES_PLANT, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.BLOSSOMING_VINES, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.BLOSSOMING_VINES_PLANT, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.CLIMBING_VINE, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.STELLAR_SUGAR_CANE, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.FULL_MOON_FLOWER, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.LAZULI_ROOTS, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.LAZULI_ROOTS_PLANT, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.STELLAR_ROOTS, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.STELLAR_ROOTS_PLANT, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.DEAD_ROOTS, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.DEAD_ROOTS_PLANT, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.GLOWING_ROOTS, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.GLOWING_ROOTS_PLANT, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.SHADOW_GLOWING_ROOTS, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.SHADOW_GLOWING_ROOTS_PLANT, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.AERIAL_BERRY_BUSH, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.VIBRANT_AERIAL_BERRY_BUSH, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.STELLAR_WHEAT, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.BLUE_MEANIE_CROP, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.BLUE_FLOWER, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.BLACK_ROSE, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.BELLFLOWER, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.MOSSY_STELLAR_STONE, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.MOSSY_STELLAR_COBBLESTONE, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.MOSSY_STELLAR_STONE_SLAB, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.MOSSY_STELLAR_COBBLESTONE_SLAB, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.MOSSY_STELLAR_STONE_STAIRS, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.MOSSY_STELLAR_COBBLESTONE_STAIRS, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.MOSSY_STELLAR_STONE_WALL, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.MOSSY_STELLAR_COBBLESTONE_WALL, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.MOSSY_STELLAR_STONE_BRICKS, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.MOSSY_STELLAR_STONE_BRICKS_SLAB, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.MOSSY_STELLAR_STONE_BRICKS_STAIRS, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.MOSSY_STELLAR_STONE_BRICKS_WALL, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.MOSSY_MUD_BRICKS, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.MOSSY_SHADOW_CATACOMBS_BRICKS, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.MOSSY_MUD_BRICKS_SLAB, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.MOSSY_MUD_BRICKS_STAIRS, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.MOSSY_MUD_BRICKS_WALL, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.MOSSY_SHADOW_CATACOMBS_BRICKS_SLAB, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.MOSSY_SHADOW_CATACOMBS_BRICKS_STAIRS, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.MOSSY_SHADOW_CATACOMBS_BRICKS_WALL, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.MUD_GLYPH_BLOCK, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.LUNATIC_GLYPH_BLOCK, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.GOLDEN_NETHER_PRISON_GLYPH_BLOCK, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.VOLUCITE_GLYPH_BLOCK, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.SHADOW_CATACOMBS_GLYPH_BLOCK, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.STELLAR_GRASS_BLOCK, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.STELLAR_PODZOL, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.CHISELED_STELLAR_GRASS_BLOCK, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.SHADOW_GRASS_BLOCK, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.STELLAR_GRASS, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.STELLAR_GRASS_BALL, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.STELLAR_FERN, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.BRAMBLES, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.SHADOW_BRAMBLES, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.SHADOW_GRASS, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.SHADOW_GRASS_BALL, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.PURPLISH_STELLAR_GRASS, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.STELLAR_CLOVERS, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.GLOWING_STELLAR_GRASS, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.THORNY_COBWEB, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.AERIAL_TREE_SAPLING, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.GOLDEN_BEECH_SAPLING, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.COPPER_PINE_SAPLING, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.LAPIS_ROBINIA_SAPLING, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.SHADOW_PINE_SAPLING, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.STELLAR_JUNGLE_TREE_SAPLING, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.PURPLE_SHADOW_PINE_SAPLING, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.CORTINARIUS_VIOLACEUS, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.VERDIGRIS_AGARIC, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.GLOWING_BOLETUS, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.TALL_GLOWING_BOLETUS, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.BLUE_MEANIE_CLUSTER, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.GIANT_ROOT_SHROOM, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.STELLAR_TALL_GRASS, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.STELLAR_TALL_FERN, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.STELLAR_VERY_TALL_GRASS, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.BLUISH_FERN, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.TALL_BLUISH_FERN, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.POLYCHROME_FERN, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.TALL_POLYCHROME_FERN, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.STELLAR_DEAD_BUSH, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.POTTED_BLUE_FLOWER, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.POTTED_BLACK_ROSE, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.POTTED_BELLFLOWER, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.POTTED_STELLAR_FERN, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.POTTED_STELLAR_DEAD_BUSH, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.POTTED_SKY_CACTUS, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.POTTED_VIBRANT_SKY_CACTUS, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.POTTED_AERIAL_TREE_SAPLING, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.POTTED_GOLDEN_BEECH_SAPLING, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.POTTED_COPPER_PINE_SAPLING, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.POTTED_LAPIS_ROBINIA_SAPLING, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.POTTED_SHADOW_PINE_SAPLING, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.POTTED_PURPLE_SHADOW_PINE_SAPLING, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.POTTED_STELLAR_JUNGLE_TREE_SAPLING, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.POTTED_CORTINARIUS_VIOLACEUS, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.POTTED_VERDIGRIS_AGARIC, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.POTTED_VINE_BLOSSOM, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.POTTED_GLOWING_BOLETUS, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.SLIPPERY_SAND_GLASS, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.RED_SLIPPERY_SAND_GLASS, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.BLACK_SLIPPERY_SAND_GLASS, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.BLUE_SLIPPERY_SAND_GLASS, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.GREEN_SLIPPERY_SAND_GLASS, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.SLIPPERY_SAND_GLASS_PANE, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.RED_SLIPPERY_SAND_GLASS_PANE, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.BLACK_SLIPPERY_SAND_GLASS_PANE, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.BLUE_SLIPPERY_SAND_GLASS_PANE, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.GREEN_SLIPPERY_SAND_GLASS_PANE, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.MAGMATIC_GEL_BLOCK, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.MAGMATIC_GEL_SLAB, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.MAGMATIC_GEL_STAIRS, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.MAGMATIC_GEL_WALL, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.AERIAL_TREE_DOOR, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.GOLDEN_BEECH_DOOR, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.COPPER_PINE_DOOR, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.LAPIS_ROBINIA_DOOR, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.SHADOW_PINE_DOOR, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.SKY_CACTUS_FIBER_DOOR, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.GRAY_SHROOM_DOOR, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.RUBY_DOOR, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.AERIAL_TREE_TRAPDOOR, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.LAPIS_ROBINIA_TRAPDOOR, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.GOLDEN_BEECH_TRAPDOOR, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.COPPER_PINE_TRAPDOOR, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.SHADOW_PINE_TRAPDOOR, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.SKY_CACTUS_FIBER_TRAPDOOR, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.GRAY_SHROOM_TRAPDOOR, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.RUBY_TRAPDOOR, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.RUBY_BARS, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.SHADOW_BARS, translucent);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.SKY_CACTUS, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.VIBRANT_SKY_CACTUS, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.CRYSTALLIZED_TORCH, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.CRYSTALLIZED_WALL_TORCH, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.FLUORITE_TORCH, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.FLUORITE_WALL_TORCH, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.CRYSTALLIZED_LANTERN, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.RUBY_LANTERN, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.RUBY_CRYSTALLIZED_LANTERN, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.RUBY_FLUORITE_LANTERN, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.VOLUCITE_LANTERN, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.VOLUCITE_CRYSTALLIZED_LANTERN, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.VOLUCITE_FLUORITE_LANTERN, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.FLUORITE_LANTERN, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.LUNATIC_LANTERN, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.SHADOW_LANTERN, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.RUBY_CHAIN, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.VOLUCITE_CHAIN, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.LUNATIC_CHAIN, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.SHADOW_CHAIN, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.SHADOW_TORCH, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.SHADOW_WALL_TORCH, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.VOLUCITE_TORCH, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.VOLUCITE_WALL_TORCH, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.SKY_LADDER, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.MUD_CYCLE_MAGE_TROPHY, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.CHAINED_GOD_TROPHY, cutout);
        BlockRenderLayerMap.putBlock(AerialHellBlocks.INTANGIBLE_TEMPORARY_BLOCK, translucent);
        */
    }

    public static void registerRenderers()
    {
        EntityRendererRegistry.register(AerialHellEntities.STELLAR_STONE_AUTOMATON, StellarStoneAutomatonRender::new);
        EntityRendererRegistry.register(AerialHellEntities.VOLUCITE_GOLEM, VoluciteGolemRender::new);
        EntityRendererRegistry.register(AerialHellEntities.VOLUCITE_GOLEM_HEAD, VoluciteGolemHeadRender::new);
        EntityRendererRegistry.register(AerialHellEntities.MUD_GOLEM, MudGolemRender::new);
        EntityRendererRegistry.register(AerialHellEntities.MUD_SPECTRAL_GOLEM, MudGolemRender::new);
        EntityRendererRegistry.register(AerialHellEntities.CRYSTAL_GOLEM, CrystalGolemRender::new);
        EntityRendererRegistry.register(AerialHellEntities.LUNATIC_PRIEST, LunaticPriestRender::new);
        EntityRendererRegistry.register(AerialHellEntities.EVIL_COW, EvilCowRender::new);
        EntityRendererRegistry.register(AerialHellEntities.STELLAR_ENT, EntRender::new);
        EntityRendererRegistry.register(AerialHellEntities.VENOMOUS_SNAKE, SnakeRender::new);
        EntityRendererRegistry.register(AerialHellEntities.WORM, SnakeRender::new);
        EntityRendererRegistry.register(AerialHellEntities.CORTINARIUS_COW, CortinariusCowRender::new);
        EntityRendererRegistry.register(AerialHellEntities.STELLAR_CHICKEN, StellarChickenRender::new);
        EntityRendererRegistry.register(AerialHellEntities.STELLAR_BOAR, BoarRender::new);
        EntityRendererRegistry.register(AerialHellEntities.SHROOMBOOM, ShroomBoomRender::new);
        EntityRendererRegistry.register(AerialHellEntities.VERDIGRIS_ZOMBIE, VerdigrisZombieRender::new);
        EntityRendererRegistry.register(AerialHellEntities.MUMMY, HumanoidTwoLayerRender::new);
        EntityRendererRegistry.register(AerialHellEntities.SLIME_PIRATE, HumanoidTwoLayerRender::new);
        EntityRendererRegistry.register(AerialHellEntities.SLIME_NINJA_PIRATE, HumanoidTwoLayerRender::new);
        EntityRendererRegistry.register(AerialHellEntities.GHOST_SLIME_PIRATE, HumanoidTwoLayerRender::new);
        EntityRendererRegistry.register(AerialHellEntities.GHOST_SLIME_NINJA_PIRATE, HumanoidTwoLayerRender::new);
        EntityRendererRegistry.register(AerialHellEntities.SANDY_SHEEP, SandySheepRender::new);
        EntityRendererRegistry.register(AerialHellEntities.GLIDING_TURTLE, GlidingTurtleRender::new);
        EntityRendererRegistry.register(AerialHellEntities.FAT_PHANTOM, FatPhantomRender::new);
        EntityRendererRegistry.register(AerialHellEntities.KODAMA, KodamaRender::new);
        EntityRendererRegistry.register(AerialHellEntities.CRYSTAL_SLIME, CrystalSlimeRender::new);
        EntityRendererRegistry.register(AerialHellEntities.MUD_SOLDIER, MudSoldierRender::new);
        EntityRendererRegistry.register(AerialHellEntities.MUD_SPECTRAL_SOLDIER, MudSoldierRender::new);
        EntityRendererRegistry.register(AerialHellEntities.MUD_CYCLE_MAGE, MudCycleMageRender::new);
        EntityRendererRegistry.register(AerialHellEntities.MUD_SPECTRAL_CYCLE_MAGE, MudCycleMageRender::new);
        EntityRendererRegistry.register(AerialHellEntities.TORN_SPIRIT, TornSpiritRender::new);
        EntityRendererRegistry.register(AerialHellEntities.ICE_SPIRIT, ElementSpiritRender::new);
        EntityRendererRegistry.register(AerialHellEntities.FIRE_SPIRIT, ElementSpiritRender::new);
        EntityRendererRegistry.register(AerialHellEntities.ELECTRO_SPIRIT, ElementSpiritRender::new);
        EntityRendererRegistry.register(AerialHellEntities.CHAINED_GOD, ChainedGodRender::new);
        EntityRendererRegistry.register(AerialHellEntities.FLYING_JELLYFISH, FlyingJellyfishRender::new);
        EntityRendererRegistry.register(AerialHellEntities.SHADOW_FLYING_SKULL, ShadowFlyingSkullRender::new);
        EntityRendererRegistry.register(AerialHellEntities.SHADOW_TROLL, ShadowTrollRender::new);
        EntityRendererRegistry.register(AerialHellEntities.SHADOW_AUTOMATON, ShadowAutomatonRender::new);
        EntityRendererRegistry.register(AerialHellEntities.AERIAL_TREE_MIMIC, ChestMimicRender::new);
        EntityRendererRegistry.register(AerialHellEntities.GOLDEN_BEECH_MIMIC, ChestMimicRender::new);
        EntityRendererRegistry.register(AerialHellEntities.SKY_CACTUS_FIBER_MIMIC, ChestMimicRender::new);
        EntityRendererRegistry.register(AerialHellEntities.COPPER_PINE_MIMIC, ChestMimicRender::new);
        EntityRendererRegistry.register(AerialHellEntities.SHADOW_PINE_MIMIC, SpiderBarrelMimicRender::new);
        EntityRendererRegistry.register(AerialHellEntities.HELL_SPIDER, HellSpiderRender::new);
        EntityRendererRegistry.register(AerialHellEntities.CRYSTAL_SPIDER, HellSpiderRender::new);
        EntityRendererRegistry.register(AerialHellEntities.SHADOW_SPIDER, HellSpiderRender::new);
        EntityRendererRegistry.register(AerialHellEntities.LILITH, LilithRender::new);
        EntityRendererRegistry.register(AerialHellEntities.FOREST_CATERPILLAR, ForestCaterpillarRender::new);
        EntityRendererRegistry.register(AerialHellEntities.CRYSTAL_CATERPILLAR, CaterpillarRender::new);

        EntityRendererRegistry.register(AerialHellEntities.THROWN_STELLAR_EGG, ThrownItemRenderer::new);
        EntityRendererRegistry.register(AerialHellEntities.IRON_SHURIKEN, ShurikenRender::new);
        EntityRendererRegistry.register(AerialHellEntities.GOLD_SHURIKEN, ShurikenRender::new);
        EntityRendererRegistry.register(AerialHellEntities.DIAMOND_SHURIKEN, ShurikenRender::new);
        EntityRendererRegistry.register(AerialHellEntities.NETHERITE_SHURIKEN, ShurikenRender::new);
        EntityRendererRegistry.register(AerialHellEntities.RUBY_SHURIKEN, ShurikenRender::new);
        EntityRendererRegistry.register(AerialHellEntities.AZURITE_SHURIKEN, ShurikenRender::new);
        EntityRendererRegistry.register(AerialHellEntities.MAGMATIC_GEL_SHURIKEN, ShurikenRender::new);
        EntityRendererRegistry.register(AerialHellEntities.VOLUCITE_SHURIKEN, ShurikenRender::new);
        EntityRendererRegistry.register(AerialHellEntities.OBSIDIAN_SHURIKEN, ShurikenRender::new);
        EntityRendererRegistry.register(AerialHellEntities.LUNATIC_CRYSTAL_SHURIKEN, ShurikenRender::new);
        EntityRendererRegistry.register(AerialHellEntities.ARSONIST_SHURIKEN, ShurikenRender::new);
        EntityRendererRegistry.register(AerialHellEntities.LIGHTNING_SHURIKEN, ShurikenRender::new);
        EntityRendererRegistry.register(AerialHellEntities.POISONBALL, FireballLikeProjectileRender::new);
        EntityRendererRegistry.register(AerialHellEntities.DIMENSION_SHATTERER_PROJECTILE, FireballLikeProjectileRender::new);
        EntityRendererRegistry.register(AerialHellEntities.VOLUCITE_SHARD, ResonatorShardRender::new);
        EntityRendererRegistry.register(AerialHellEntities.RUBY_SHARD, ResonatorShardRender::new);
        EntityRendererRegistry.register(AerialHellEntities.LUNATIC_PROJECTILE, LightProjectileRender::new);
        EntityRendererRegistry.register(AerialHellEntities.SHADOW_PROJECTILE, LightProjectileRender::new);
        EntityRendererRegistry.register(AerialHellEntities.AERIAL_HELL_PAINTING, AerialHellPaintingRender::new);

        BlockEntityRenderers.register(AerialHellBlockEntities.CHEST, AerialHellChestBlockEntityRenderer::new);
        BlockEntityRenderers.register(AerialHellBlockEntities.CHEST, AerialHellChestBlockEntityRenderer::new);
        BlockEntityRenderers.register(AerialHellBlockEntities.CHEST_MIMIC, AerialHellChestMimicBlockEntityRenderer::new);
        BlockEntityRenderers.register(AerialHellBlockEntities.SIGN, StandingSignRenderer::new);
        BlockEntityRenderers.register(AerialHellBlockEntities.HANGING_SIGN, HangingSignRenderer::new);
        BlockEntityRenderers.register(AerialHellBlockEntities.VOLUCITE_BARRIER, VoluciteBarrierRenderer::new);
    }

    public static void registerBlockStateModels()
    {
        //client side model to render volucite stone glow
        CustomUnbakedBlockStateModel.register(AerialHell.id("phased_glow"), PhasedGlowBlockBakedModel.Unbaked.MAP_CODEC);
        //client side model to render glyph block states (base model + glyph faces)
        CustomUnbakedBlockStateModel.register(AerialHell.id("glyph_block"), GlyphBlockBakedModel.Unbaked.MAP_CODEC);
    }

    public static void registerSpriteSources()
    {
        //phased animation : copies of an animated texture with a time offset
        SpriteSourceRegistry.register(AerialHell.id("phased_animation"), PhasedAnimationSpriteSource.MAP_CODEC);
    }

    public static void registerLayerDefinitions()
    {
        ModelLayerRegistry.registerModelLayer(AerialHellModelLayers.CATERPILLAR, ForestCaterpillarModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(AerialHellModelLayers.BOAR, BoarModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(AerialHellModelLayers.ENT, EntModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(AerialHellModelLayers.SNAKE, SnakeModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(AerialHellModelLayers.STELLAR_CHICKEN, StellarChickenModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(AerialHellModelLayers.CHAINED_GOD, ChainedGodModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(AerialHellModelLayers.CHEST_MIMIC, ChestMimicModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(AerialHellModelLayers.CRYSTAL_GOLEM, CrystalGolemModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(AerialHellModelLayers.CRYSTAL_SLIME, CrystalSlimeModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(AerialHellModelLayers.ELEMENT_SPIRIT, ElementSpiritModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(AerialHellModelLayers.FLYING_JELLYFISH, FlyingJellyfishModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(AerialHellModelLayers.GLIDING_TURTLE, GlidingTurtleModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(AerialHellModelLayers.GLIDING_TURTLE_SADDLE, GlidingTurtleSaddleModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(AerialHellModelLayers.KODAMA, KodamaModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(AerialHellModelLayers.LILITH, LilithModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(AerialHellModelLayers.LUNATIC_PRIEST, LunaticPriestModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(AerialHellModelLayers.MUD_CYCLE_MAGE, MudCycleMageModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(AerialHellModelLayers.VOLUCITE_GOLEM, VoluciteGolemModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(AerialHellModelLayers.VOLUCITE_GOLEM_HEAD, VoluciteGolemHeadModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(AerialHellModelLayers.MUD_GOLEM, MudGolemModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(AerialHellModelLayers.SANDY_SHEEP, SandySheepModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(AerialHellModelLayers.SHADOW_FLYING_SKULL, ShadowFlyingSkullModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(AerialHellModelLayers.SHADOW_TROLL, ShadowTrollModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(AerialHellModelLayers.SHROOMBOOM, ShroomBoomModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(AerialHellModelLayers.SPIDER_BARREL_MIMIC, SpiderBarrelMimicModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(AerialHellModelLayers.AUTOMATON, AutomatonModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(AerialHellModelLayers.TORN_SPIRIT, TornSpiritModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(AerialHellModelLayers.VERDIGRIS_ZOMBIE, VerdigrisZombieModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(AerialHellModelLayers.SLIME_PIRATE, HumanoidTwoLayerModel::createBodyLayer);

        ModelLayerRegistry.registerModelLayer(AerialHellModelLayers.CORTINARIUS_COW_SHROOM, CortinariusCowShroomModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(AerialHellModelLayers.CRYSTAL_GOLEM_CRYSTAL, CrystalGolemCrystalModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(AerialHellModelLayers.SPIDER_SPIKE, HellSpiderSpikeModel::createBodyLayer);

        ModelLayerRegistry.registerModelLayer(AerialHellModelLayers.RESONATOR_SHARD, ResonatorShardModel::createBodyLayer);

        ModelLayerRegistry.registerModelLayer(AerialHellModelLayers.EMPTY, EmptyModel::createBodyLayer);
    }

    public static void registerShiftingBakedModels()
    {
        ModelLoadingPlugin.register(plugin -> plugin.modifyBlockModelAfterBake().register((originalModel, context) ->
        {
            BlockState originalState = context.state();

            if (originalState.is(AerialHellBlocks.STELLAR_STONE_CRYSTAL_BLOCK)) {return ShiftedModelRenderHelper.createAndRegisterDefaultShiftedRender(originalModel, originalState);}
            else if (originalState.is(AerialHellBlocks.SHADOW_CRYSTAL_BLOCK)) {return ShiftedModelRenderHelper.createAndRegisterDefaultShiftedRender(originalModel, originalState);}
            else if (originalState.is(AerialHellBlocks.STELLAR_GRASS_BLOCK)) {return ShiftedModelRenderHelper.createAndRegisterDefaultShiftedRender(originalModel, originalState);}
            else if (originalState.is(AerialHellBlocks.SHADOW_GRASS_BLOCK)) {return ShiftedModelRenderHelper.createAndRegisterDefaultShiftedRender(originalModel, originalState);}
            else if (originalState.is(AerialHellBlocks.STELLAR_GRASS)) {return ShiftedModelRenderHelper.createAndRegisterDefaultShiftedRender(originalModel, originalState);}
            else if (originalState.is(AerialHellBlocks.STELLAR_GRASS_BALL)) {return ShiftedModelRenderHelper.createAndRegisterDefaultShiftedRender(originalModel, originalState);}
            else if (originalState.is(AerialHellBlocks.SHADOW_GRASS)) {return ShiftedModelRenderHelper.createAndRegisterDefaultShiftedRender(originalModel, originalState);}
            else if (originalState.is(AerialHellBlocks.SHADOW_GRASS_BALL)) {return ShiftedModelRenderHelper.createAndRegisterDefaultShiftedRender(originalModel, originalState);}
            else if (originalState.is(AerialHellBlocks.BRAMBLES)) {return ShiftedModelRenderHelper.createAndRegisterDefaultShiftedRender(originalModel, originalState);}
            else if (originalState.is(AerialHellBlocks.SHADOW_BRAMBLES)) {return ShiftedModelRenderHelper.createAndRegisterDefaultShiftedRender(originalModel, originalState);}
            else if (originalState.is(AerialHellBlocks.AERIAL_TREE_LOG)) {return ShiftedModelRenderHelper.createAndRegisterDefaultShiftedRender(originalModel, originalState);}
            else if (originalState.is(AerialHellBlocks.SHADOW_AERIAL_TREE_LOG)) {return ShiftedModelRenderHelper.createAndRegisterDefaultShiftedRender(originalModel, originalState);}
            else if (originalState.is(AerialHellBlocks.GOLDEN_BEECH_LOG)) {return ShiftedModelRenderHelper.createAndRegisterDefaultShiftedRender(originalModel, originalState);}
            else if (originalState.is(AerialHellBlocks.SHADOW_GOLDEN_BEECH_LOG)) {return ShiftedModelRenderHelper.createAndRegisterDefaultShiftedRender(originalModel, originalState);}
            else if (originalState.is(AerialHellBlocks.COPPER_PINE_LOG)) {return ShiftedModelRenderHelper.createAndRegisterDefaultShiftedRender(originalModel, originalState);}
            else if (originalState.is(AerialHellBlocks.SHADOW_COPPER_PINE_LOG)) {return ShiftedModelRenderHelper.createAndRegisterDefaultShiftedRender(originalModel, originalState);}
            else if (originalState.is(AerialHellBlocks.LAPIS_ROBINIA_LOG)) {return ShiftedModelRenderHelper.createAndRegisterDefaultShiftedRender(originalModel, originalState);}
            else if (originalState.is(AerialHellBlocks.SHADOW_LAPIS_ROBINIA_LOG)) {return ShiftedModelRenderHelper.createAndRegisterDefaultShiftedRender(originalModel, originalState);}
            else if (originalState.is(AerialHellBlocks.ENCHANTED_LAPIS_ROBINIA_LOG)) {return ShiftedModelRenderHelper.createAndRegisterDefaultShiftedRender(originalModel, originalState);}
            else if (originalState.is(AerialHellBlocks.HOLLOW_SHADOW_PINE_LOG)) {return ShiftedModelRenderHelper.createAndRegisterDefaultShiftedRender(originalModel, originalState);}
            else if (originalState.is(AerialHellBlocks.SHADOW_PINE_LOG)) {return ShiftedModelRenderHelper.createAndRegisterDefaultShiftedRender(originalModel, originalState);}
            else if (originalState.is(AerialHellBlocks.EYE_SHADOW_PINE_LOG)) {return ShiftedModelRenderHelper.createAndRegisterDefaultShiftedRender(originalModel, originalState);}
            else if (originalState.is(AerialHellBlocks.STELLAR_JUNGLE_TREE_LOG)) {return ShiftedModelRenderHelper.createAndRegisterDefaultShiftedRender(originalModel, originalState);}
            else if (originalState.is(AerialHellBlocks.SHADOW_STELLAR_JUNGLE_TREE_LOG)) {return ShiftedModelRenderHelper.createAndRegisterDefaultShiftedRender(originalModel, originalState);}
            else if (originalState.is(AerialHellBlocks.AERIAL_TREE_LEAVES)) {return ShiftedModelRenderHelper.createAndRegisterDefaultShiftedRender(originalModel, originalState);}
            else if (originalState.is(AerialHellBlocks.SHADOW_AERIAL_TREE_LEAVES)) {return ShiftedModelRenderHelper.createAndRegisterDefaultShiftedRender(originalModel, originalState);}
            else if (originalState.is(AerialHellBlocks.GOLDEN_BEECH_LEAVES)) {return ShiftedModelRenderHelper.createAndRegisterDefaultShiftedRender(originalModel, originalState);}
            else if (originalState.is(AerialHellBlocks.SHADOW_GOLDEN_BEECH_LEAVES)) {return ShiftedModelRenderHelper.createAndRegisterDefaultShiftedRender(originalModel, originalState);}
            else if (originalState.is(AerialHellBlocks.COPPER_PINE_LEAVES)) {return ShiftedModelRenderHelper.createAndRegisterDefaultShiftedRender(originalModel, originalState);}
            else if (originalState.is(AerialHellBlocks.SHADOW_COPPER_PINE_LEAVES)) {return ShiftedModelRenderHelper.createAndRegisterDefaultShiftedRender(originalModel, originalState);}
            else if (originalState.is(AerialHellBlocks.LAPIS_ROBINIA_LEAVES)) {return ShiftedModelRenderHelper.createAndRegisterDefaultShiftedRender(originalModel, originalState);}
            else if (originalState.is(AerialHellBlocks.SHADOW_LAPIS_ROBINIA_LEAVES)) {return ShiftedModelRenderHelper.createAndRegisterDefaultShiftedRender(originalModel, originalState);}
            else if (originalState.is(AerialHellBlocks.SHADOW_PINE_LEAVES)) {return ShiftedModelRenderHelper.createAndRegisterDefaultShiftedRender(originalModel, originalState);}
            else if (originalState.is(AerialHellBlocks.HOLLOW_SHADOW_PINE_LEAVES)) {return ShiftedModelRenderHelper.createAndRegisterDefaultShiftedRender(originalModel, originalState);}
            else if (originalState.is(AerialHellBlocks.PURPLE_SHADOW_PINE_LEAVES)) {return ShiftedModelRenderHelper.createAndRegisterDefaultShiftedRender(originalModel, originalState);}
            else if (originalState.is(AerialHellBlocks.HOLLOW_PURPLE_SHADOW_PINE_LEAVES)) {return ShiftedModelRenderHelper.createAndRegisterDefaultShiftedRender(originalModel, originalState);}
            else if (originalState.is(AerialHellBlocks.STELLAR_JUNGLE_TREE_LEAVES)) {return ShiftedModelRenderHelper.createAndRegisterDefaultShiftedRender(originalModel, originalState);}
            else if (originalState.is(AerialHellBlocks.SHADOW_STELLAR_JUNGLE_TREE_LEAVES)) {return ShiftedModelRenderHelper.createAndRegisterDefaultShiftedRender(originalModel, originalState);}
            else if (originalState.is(AerialHellBlocks.GLOWING_ROOTS_PLANT)) {return ShiftedModelRenderHelper.createAndRegisterDefaultShiftedRender(originalModel, originalState);}
            else if (originalState.is(AerialHellBlocks.GLOWING_ROOTS)) {return ShiftedModelRenderHelper.createAndRegisterDefaultShiftedRender(originalModel, originalState);}
            else if (originalState.is(AerialHellBlocks.SHADOW_GLOWING_ROOTS_PLANT)) {return ShiftedModelRenderHelper.createAndRegisterDefaultShiftedRender(originalModel, originalState);}
            else if (originalState.is(AerialHellBlocks.SHADOW_GLOWING_ROOTS)) {return ShiftedModelRenderHelper.createAndRegisterDefaultShiftedRender(originalModel, originalState);}
            else {return originalModel;}
        }));
    }
}
