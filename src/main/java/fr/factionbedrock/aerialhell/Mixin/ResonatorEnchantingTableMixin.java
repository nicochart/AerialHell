package fr.factionbedrock.aerialhell.Mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import fr.factionbedrock.aerialhell.Util.ItemHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/* Lets resonators get bow enchantments in the enchanting table */
@Mixin(EnchantmentHelper.class)
public class ResonatorEnchantingTableMixin
{
    @WrapOperation(method = "getAvailableEnchantmentResults", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/enchantment/EnchantmentCategory;canEnchant(Lnet/minecraft/world/item/Item;)Z"))
    private static boolean canEnchantResonator(EnchantmentCategory category, Item item, Operation<Boolean> original, @Local(argsOnly = true) ItemStack stack)
    {
        return original.call(category, item) || ItemHelper.isResonatorBowEnchantment(category, stack);
    }
}
