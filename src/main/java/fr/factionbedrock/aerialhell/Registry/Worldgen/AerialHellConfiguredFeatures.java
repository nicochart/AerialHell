package fr.factionbedrock.aerialhell.Registry.Worldgen;

import fr.factionbedrock.aerialhell.AerialHell;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

import java.util.List;

public class AerialHellConfiguredFeatures
{
    public static final ResourceKey<ConfiguredFeature<?, ?>> AERIAL_HELL_WATER_LAKE = createKey("aerial_hell_water_lake");

    public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_STELLAR_GRASS = createKey("patch_stellar_grass");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_STELLAR_GRASS_BALL = createKey("patch_stellar_grass_ball");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_BRAMBLES = createKey("patch_brambles");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_STELLAR_FERN = createKey("patch_stellar_fern");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_STELLAR_TALL_GRASS = createKey("patch_stellar_tall_grass");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_STELLAR_TALL_FERN = createKey("patch_stellar_tall_fern");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_STELLAR_DEAD_BUSH = createKey("patch_stellar_dead_bush");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_AERIAL_BERRY_BUSH = createKey("patch_aerial_berry_bush");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_SHADOW_GRASS = createKey("patch_shadow_grass");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_SHADOW_GRASS_BALL = createKey("patch_shadow_grass_ball");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_SHADOW_BRAMBLES = createKey("patch_shadow_brambles");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_PURPLISH_STELLAR_GRASS = createKey("patch_purplish_stellar_grass");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_SKY_CACTUS = createKey("patch_sky_cactus");

    public static final ResourceKey<ConfiguredFeature<?, ?>> AERIAL_HELL_FLOWERS = createKey("aerial_hell_flowers");
    public static final ResourceKey<ConfiguredFeature<?, ?>> AERIAL_HELL_BELLFLOWERS = createKey("aerial_hell_bellflowers");

    public static final ResourceKey<ConfiguredFeature<?, ?>> GLOWING_STICK_FRUIT_VINES = createKey("glowing_stick_fruit_vines");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BLOSSOMING_VINES = createKey("blossoming_vines");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LAZULI_ROOTS = createKey("lazuli_roots");
    public static final ResourceKey<ConfiguredFeature<?, ?>> STELLAR_ROOTS = createKey("stellar_roots");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DEAD_ROOTS = createKey("dead_roots");

    public static final ResourceKey<ConfiguredFeature<?, ?>> AERIAL_TREE = createKey("aerial_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FOREST_AERIAL_TREE = createKey("forest_aerial_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> COPPER_PINE = createKey("copper_pine");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LAPIS_ROBINIA = createKey("lapis_robinia");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SHADOW_PINE = createKey("shadow_pine");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PURPLE_SHADOW_PINE = createKey("purple_shadow_pine");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MEGA_SHADOW_PINE = createKey("mega_shadow_pine");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MEGA_PURPLE_SHADOW_PINE = createKey("mega_purple_shadow_pine");
    public static final ResourceKey<ConfiguredFeature<?, ?>> STELLAR_JUNGLE_TREE = createKey("stellar_jungle_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MEGA_STELLAR_JUNGLE_TREE = createKey("mega_stellar_jungle_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GOLDEN_BEECH = createKey("golden_beech");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CRYSTALLIZED_TREE = createKey("crystallized_tree");

    public static final ResourceKey<ConfiguredFeature<?, ?>> GIANT_AERIAL_TREE = createKey("giant_aerial_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GIANT_GOLDEN_BEECH = createKey("giant_golden_beech");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GIANT_COPPER_PINE = createKey("giant_copper_pine");
    public static final ResourceKey<ConfiguredFeature<?, ?>> HUGE_COPPER_PINE = createKey("huge_copper_pine");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GIANT_LAPIS_ROBINIA = createKey("giant_lapis_robinia");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GIANT_SHADOW_PINE = createKey("giant_shadow_pine");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GIANT_PURPLE_SHADOW_PINE = createKey("giant_purple_shadow_pine");
    public static final ResourceKey<ConfiguredFeature<?, ?>> HUGE_SHADOW_PINE = createKey("huge_shadow_pine");
    public static final ResourceKey<ConfiguredFeature<?, ?>> HUGE_PURPLE_SHADOW_PINE = createKey("huge_purple_shadow_pine");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GIANT_STELLAR_JUNGLE_TREE = createKey("giant_stellar_jungle_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GIANT_CRYSTALLIZED_TREE = createKey("giant_crystallized_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PETRIFIED_GIANT_AERIAL_TREE = createKey("petrified_giant_aerial_tree");

    public static final ResourceKey<ConfiguredFeature<?, ?>> CORTINARIUS_VIOLACEUS_MUSHROOM_CAPS_COLUMN = createKey("cortinarius_violaceus_mushroom_caps_column");

    public static final ResourceKey<ConfiguredFeature<?, ?>> AERIAL_TREE_VEGETATION = createKey("aerial_tree_vegetation");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FOREST_AERIAL_TREE_VEGETATION = createKey("forest_aerial_tree_vegetation");
    public static final ResourceKey<ConfiguredFeature<?, ?>> COPPER_PINE_VEGETATION = createKey("copper_pine_vegetation");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LAPIS_ROBINIA_VEGETATION = createKey("lapis_robinia_vegetation");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SHADOW_PINE_VEGETATION = createKey("shadow_pine_vegetation");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PURPLE_SHADOW_PINE_VEGETATION = createKey("purple_shadow_pine_vegetation");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MEGA_SHADOW_PINE_VEGETATION = createKey("mega_shadow_pine_vegetation");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MEGA_PURPLE_SHADOW_PINE_VEGETATION = createKey("mega_purple_shadow_pine_vegetation");
    public static final ResourceKey<ConfiguredFeature<?, ?>> STELLAR_JUNGLE_TREE_VEGETATION = createKey("stellar_jungle_tree_vegetation");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MEGA_STELLAR_JUNGLE_TREE_VEGETATION = createKey("mega_stellar_jungle_tree_vegetation");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GOLDEN_BEECH_VEGETATION = createKey("golden_beech_vegetation");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CRYSTALLIZED_TREE_VEGETATION = createKey("crystallized_tree_vegetation");

    public static final ResourceKey<ConfiguredFeature<?, ?>> GIANT_CORTINARIUS_VIOLACEUS = createKey("giant_cortinarius_violaceus");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GIANT_VERDIGRIS_AGARIC = createKey("giant_verdigris_agaric");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_CORTINARIUS_VIOLACEUS = createKey("patch_cortinarius_violaceus");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_VERDIGRIS_AGARIC = createKey("patch_verdigris_agaric");
    public static final ResourceKey<ConfiguredFeature<?, ?>> HUGE_VERDIGRIS_AGARIC = createKey("huge_verdigris_agaric");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GIANT_GANODERMA_APPLANATUM = createKey("giant_ganoderma_applanatum");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GIANT_RED_MUSHROOM = createKey("giant_red_mushroom");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_GLOWING_BOLETUS = createKey("patch_glowing_boletus");

    public static final ResourceKey<ConfiguredFeature<?, ?>> WHITE_SOLID_ETHER = createKey("white_solid_ether");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BLUE_SOLID_ETHER = createKey("blue_solid_ether");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GOLDEN_SOLID_ETHER = createKey("golden_solid_ether");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GREEN_SOLID_ETHER = createKey("green_solid_ether");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PURPLE_SOLID_ETHER = createKey("purple_solid_ether");

    public static final ResourceKey<ConfiguredFeature<?, ?>> ROOT_BRIDGE = createKey("root_bridge");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BLUE_MEANIE_FIELD = createKey("blue_meanie_field");
    public static final ResourceKey<ConfiguredFeature<?, ?>> STELLAR_WHEAT_FIELD = createKey("stellar_wheat_field");

    public static final ResourceKey<ConfiguredFeature<?, ?>> STELLAR_COARSE_FLOOR_IN_DARK_AREAS = createKey("stellar_coarse_floor_in_dark_areas");
    public static final ResourceKey<ConfiguredFeature<?, ?>> STELLAR_GRASS_IN_SHADOW_GRASS = createKey("stellar_coarse_floor_in_dark_areas");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MOSSY_STELLAR_COBBLESTONE_ROCK = createKey("mossy_stellar_cobblestone_rock");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DANGLING_CHAIN = createKey("dangling_chain");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SLIPPERY_SAND = createKey("slippery_sand");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CRYSTAL_BLOB = createKey("crystal_blob");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SHADOW_CRYSTAL_BLOB = createKey("shadow_crystal_blob");
    public static final ResourceKey<ConfiguredFeature<?, ?>> STELLAR_STONE_CRYSTAL_BLOB_IN_DARK_AREAS = createKey("stellar_stone_crystal_blob_in_dark_areas");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SHADOW_CRYSTAL_BLOB_IN_DARK_AREAS = createKey("shadow_crystal_blob_in_dark_areas");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CRYSTALLIZED_FIRE = createKey("cristallized_fire");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GIANT_CRYSTAL_BLOB = createKey("giant_crystal_blob");

    public static final ResourceKey<ConfiguredFeature<?, ?>> STELLAR_PORTAL_FRAME_ORE = createKey("stellar_portal_frame_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> IRON_STELLAR_ORE = createKey("iron_stellar_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GOLD_STELLAR_ORE = createKey("gold_stellar_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DIAMOND_STELLAR_ORE = createKey("diamond_stellar_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FLUORITE_ORE = createKey("fluorite_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> RUBY_ORE = createKey("ruby_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MAGMATIC_GEL_ORE = createKey("magmatic_gel_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> AZURITE_ORE = createKey("azurite_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SMOKY_QUARTZ_ORE = createKey("smoky_quartz_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> VOLUCITE_ORE = createKey("volucite_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> OBSIDIAN_ORE = createKey("obsidian_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GLAUCOPHANITE_ORE = createKey("glaucophanite_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> STELLAR_DIRT_ORE = createKey("stellar_dirt_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> STELLAR_COARSE_DIRT_ORE = createKey("stellar_coarse_dirt_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> STELLAR_CLAY_ORE = createKey("stellar_clay_ore");

    public static final ResourceKey<ConfiguredFeature<?, ?>> SINGLE_PIECE_OF_STELLAR_GRASS = createKey("single_piece_of_stellar_grass");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SINGLE_PIECE_OF_SHADOW_GRASS = createKey("single_piece_of_shadow_grass");

    public static final ResourceKey<ConfiguredFeature<?, ?>> GIANT_CORTINARIUS_VIOLACEUS_PLANTED = createKey("giant_cortinarius_violaceus_planted");

    public static ResourceKey<ConfiguredFeature<?, ?>> createKey(String name) {return ResourceKey.create(Registries.CONFIGURED_FEATURE, AerialHell.id(name));}

    public static final class Lists
    {
        //lists of configured features using feature
        public static final List<ResourceKey<ConfiguredFeature<?, ?>>> GIANT_GANODERMA_APPLANATUM_LIST = createList(GIANT_GANODERMA_APPLANATUM);

        public static final List<ResourceKey<ConfiguredFeature<?, ?>>> WHITE_SOLID_ETHER_LIST = createList(WHITE_SOLID_ETHER);
        public static final List<ResourceKey<ConfiguredFeature<?, ?>>> BLUE_SOLID_ETHER_LIST = createList(BLUE_SOLID_ETHER);
        public static final List<ResourceKey<ConfiguredFeature<?, ?>>> GOLDEN_SOLID_ETHER_LIST = createList(GOLDEN_SOLID_ETHER);
        public static final List<ResourceKey<ConfiguredFeature<?, ?>>> GREEN_SOLID_ETHER_LIST = createList(GREEN_SOLID_ETHER);
        public static final List<ResourceKey<ConfiguredFeature<?, ?>>> PURPLE_SOLID_ETHER_LIST = createList(PURPLE_SOLID_ETHER);

        public static final List<ResourceKey<ConfiguredFeature<?, ?>>> ROOT_BRIDGE_LIST = createList(ROOT_BRIDGE);
        public static final List<ResourceKey<ConfiguredFeature<?, ?>>> CLASSIC_GIANT_TREE_LIST = createList(GIANT_AERIAL_TREE, GIANT_GOLDEN_BEECH, GIANT_CRYSTALLIZED_TREE, GIANT_STELLAR_JUNGLE_TREE);
        public static final List<ResourceKey<ConfiguredFeature<?, ?>>> FORKING_GIANT_TREE_TREE = createList(GIANT_LAPIS_ROBINIA);
        public static final List<ResourceKey<ConfiguredFeature<?, ?>>> GIANT_PINE_TREE_LIST = createList(GIANT_COPPER_PINE, GIANT_PURPLE_SHADOW_PINE, GIANT_SHADOW_PINE, HUGE_COPPER_PINE, HUGE_PURPLE_SHADOW_PINE, HUGE_SHADOW_PINE);
        public static final List<ResourceKey<ConfiguredFeature<?, ?>>> DEAD_GIANT_TREE_TREE_LIST = createList(PETRIFIED_GIANT_AERIAL_TREE);

        public static final List<ResourceKey<ConfiguredFeature<?, ?>>> MUSHROOM_CAPS_COLUMN_LIST = createList(CORTINARIUS_VIOLACEUS_MUSHROOM_CAPS_COLUMN);

        public static final List<ResourceKey<ConfiguredFeature<?, ?>>> MOSSY_STELLAR_COBBLESTONE_ROCK_LIST = createList(MOSSY_STELLAR_COBBLESTONE_ROCK);

        public static final List<ResourceKey<ConfiguredFeature<?, ?>>> DANGLING_CHAIN_LIST = createList(DANGLING_CHAIN);
        public static final List<ResourceKey<ConfiguredFeature<?, ?>>> SLIPPERY_SAND_LIST = createList(SLIPPERY_SAND);
        public static final List<ResourceKey<ConfiguredFeature<?, ?>>> NATURAL_FIELD_LIST = createList(BLUE_MEANIE_FIELD, STELLAR_WHEAT_FIELD);

        @SafeVarargs public static List<ResourceKey<ConfiguredFeature<?, ?>>> createList(ResourceKey<ConfiguredFeature<?, ?>>... keys) {return List.of(keys);}
    }
}
