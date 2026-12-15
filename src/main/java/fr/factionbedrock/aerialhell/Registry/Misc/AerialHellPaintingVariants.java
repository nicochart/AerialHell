package fr.factionbedrock.aerialhell.Registry.Misc;

import fr.factionbedrock.aerialhell.AerialHell;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.decoration.PaintingVariant;

public class AerialHellPaintingVariants
{
    public static final Holder<PaintingVariant> HOSTILE_PARADISE = register("hostile_paradise", 16, 16);
    public static final Holder<PaintingVariant> SPOOKY_ISLANDS = register("spooky_islands", 16, 16);

    public static final Holder<PaintingVariant> BROWN_SHROOM_ISLAND = register("brown_shroom_island", 16, 32);

    public static final Holder<PaintingVariant> LIVING_ISLAND = register("living_island", 32, 16);

    public static final Holder<PaintingVariant> FLOADING_ISLANDS_LANDSCAPE = register("floating_islands_landscape", 32, 32);
    public static final Holder<PaintingVariant> MUD_CYCLE_MAGE = register("mud_cycle_mage", 32, 32);

    public static final Holder<PaintingVariant> CUTE_SHROOMS = register("cute_shrooms", 64, 32);

    public static final Holder<PaintingVariant> MAGICAL_ISLAND = register("magical_island", 64, 48);
    public static final Holder<PaintingVariant> FOGGY_PEAKS = register("foggy_peaks", 64, 48);

    public static final Holder<PaintingVariant> SHROOM_AND_VEGETATION_ISLANDS = register("shroom_and_vegetation_islands", 64, 64);
    public static final Holder<PaintingVariant> SHROOM_ISLAND_PIXELART = register("shroom_island_pixelart", 64, 64);
    public static final Holder<PaintingVariant> MAGICAL_SHROOM_ISLAND = register("magical_shroom_island", 64, 64);
    public static final Holder<PaintingVariant> MYSTERY_ISLANDS = register("mystery_islands", 64, 64);
    public static final Holder<PaintingVariant> CYAN_SHROOM_ISLAND = register("cyan_shroom_island", 64, 64);
    public static final Holder<PaintingVariant> CHAINED_GOD = register("chained_god", 64, 64);
    public static final Holder<PaintingVariant> LILITH = register("lilith", 64, 64);

    private static Holder<PaintingVariant> register(String name, int width, int height)
    {
        return Registry.registerForHolder(BuiltInRegistries.PAINTING_VARIANT, AerialHell.id(name), new PaintingVariant(width, height));
    }

    public static void load() {}
}
