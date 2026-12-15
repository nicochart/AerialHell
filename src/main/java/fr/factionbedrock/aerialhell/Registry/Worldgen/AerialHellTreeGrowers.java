package fr.factionbedrock.aerialhell.Registry.Worldgen;

import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.grower.AbstractMegaTreeGrower;
import net.minecraft.world.level.block.grower.AbstractTreeGrower;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

public class AerialHellTreeGrowers
{
    public static final AbstractTreeGrower AERIAL_TREE = createSimpleTreeGrower(AerialHellConfiguredFeatures.AERIAL_TREE);
    public static final AbstractTreeGrower COPPER_PINE = createSimpleTreeGrower(AerialHellConfiguredFeatures.COPPER_PINE);
    public static final AbstractTreeGrower GOLDEN_BEECH = createSimpleTreeGrower(AerialHellConfiguredFeatures.GOLDEN_BEECH);
    public static final AbstractTreeGrower LAPIS_ROBINIA = createSimpleTreeGrower(AerialHellConfiguredFeatures.LAPIS_ROBINIA);
    public static final AbstractTreeGrower PURPLE_SHADOW_PINE = createSimpleMegaTreeGrower(AerialHellConfiguredFeatures.MEGA_PURPLE_SHADOW_PINE, AerialHellConfiguredFeatures.PURPLE_SHADOW_PINE);
    public static final AbstractTreeGrower SHADOW_PINE = createSimpleMegaTreeGrower(AerialHellConfiguredFeatures.MEGA_SHADOW_PINE, AerialHellConfiguredFeatures.SHADOW_PINE);
    public static final AbstractTreeGrower STELLAR_JUNGLE_TREE = createSimpleMegaTreeGrower(AerialHellConfiguredFeatures.MEGA_STELLAR_JUNGLE_TREE, AerialHellConfiguredFeatures.STELLAR_JUNGLE_TREE);

    private static AbstractTreeGrower createSimpleTreeGrower(ResourceKey<ConfiguredFeature<?, ?>> tree)
    {
        return new AbstractTreeGrower()
        {
            @Override protected ResourceKey<ConfiguredFeature<?, ?>> getConfiguredFeature(RandomSource random, boolean hasFlowers) {return tree;}
        };
    }

    private static AbstractTreeGrower createSimpleMegaTreeGrower(ResourceKey<ConfiguredFeature<?, ?>> megaTree, ResourceKey<ConfiguredFeature<?, ?>> tree)
    {
        return new AbstractMegaTreeGrower()
        {
            @Override protected ResourceKey<ConfiguredFeature<?, ?>> getConfiguredFeature(RandomSource random, boolean hasFlowers) {return tree;}
            @Override protected ResourceKey<ConfiguredFeature<?, ?>> getConfiguredMegaFeature(RandomSource random) {return megaTree;}
        };
    }
}
