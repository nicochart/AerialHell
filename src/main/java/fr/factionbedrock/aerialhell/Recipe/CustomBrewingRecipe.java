package fr.factionbedrock.aerialhell.Recipe;

import fr.factionbedrock.aerialhell.Registry.AerialHellItems;
import net.fabricmc.fabric.api.registry.FabricBrewingRecipeRegistry;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;

public class CustomBrewingRecipe
{
    public static void addBrewingRecipes()
    {
        FabricBrewingRecipeRegistry.registerPotionRecipe(Potions.AWKWARD, Ingredient.of(AerialHellItems.SHADOW_SPIDER_EYE), Potions.POISON);
        FabricBrewingRecipeRegistry.registerPotionRecipe(Potions.AWKWARD, Ingredient.of(AerialHellItems.VENOMOUS_SNAKE_SKIN), Potions.HEALING);
    }
}
