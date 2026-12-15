package fr.factionbedrock.aerialhell.Registry;

import fr.factionbedrock.aerialhell.AerialHell;
import fr.factionbedrock.aerialhell.Enchantments.SolidEtherWalker;
import fr.factionbedrock.aerialhell.Enchantments.VulnerabilityAspect;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;

public class AerialHellEnchantments
{
    private static final EquipmentSlot[] ARMOR_SLOTS = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final EquipmentSlot[] MAIN_HAND = new EquipmentSlot[]{EquipmentSlot.MAINHAND};

    public static final Enchantment SOLID_ETHER_WALKER = register("solid_ether_walker", new SolidEtherWalker(Enchantment.Rarity.RARE, ARMOR_SLOTS));
    public static final Enchantment VULNERABILITY_ASPECT = register("vulnerability_aspect", new VulnerabilityAspect(Enchantment.Rarity.RARE, MAIN_HAND));

    private static Enchantment register(String name, Enchantment enchantment) {return Registry.register(BuiltInRegistries.ENCHANTMENT, AerialHell.id(name), enchantment);}

    public static void load() {}
}
