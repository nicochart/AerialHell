package fr.factionbedrock.aerialhell.Mixin;

import fr.factionbedrock.aerialhell.Registry.Misc.AerialHellRarities;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Item.class)
public class RarityFromItemStackMixin
{
    @Shadow @Final private Rarity rarity;

    //fixes a game crash caused by getRarity() when an item with a AerialHellRarity is enchanted, and tooltip is displayed
    //vanilla switches on the rarity of enchanted items, and the switch does not know the enum values added by AerialHellRarities
    @Inject(method = "getRarity", at = @At("HEAD"), cancellable = true)
    private void onGetRarity(ItemStack stack, CallbackInfoReturnable<Rarity> cir)
    {
        if (AerialHellRarities.VALUES.contains(this.rarity)) {cir.setReturnValue(this.rarity);}
    }
}
