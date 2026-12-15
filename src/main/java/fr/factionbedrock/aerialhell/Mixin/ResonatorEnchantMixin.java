package fr.factionbedrock.aerialhell.Mixin;

import fr.factionbedrock.aerialhell.Util.ItemHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/* Lets resonators get bow enchantments in the anvil */
@Mixin(Enchantment.class)
public class ResonatorEnchantMixin
{
    @Inject(method = "canEnchant", at = @At("RETURN"), cancellable = true)
    private void canEnchantResonator(ItemStack stack, CallbackInfoReturnable<Boolean> cir)
    {
        if (!cir.getReturnValue() && ItemHelper.isResonatorBowEnchantment(((Enchantment) (Object) this).category, stack)) {cir.setReturnValue(true);}
    }
}
