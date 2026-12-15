package fr.factionbedrock.aerialhell.Registry;

import fr.factionbedrock.aerialhell.AerialHell;
import fr.factionbedrock.aerialhell.Effect.*;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class AerialHellMobEffects
{
    public static final MobEffect HEAD_IN_THE_CLOUDS = register("head_in_the_clouds", new HeadInTheCloudsEffect(MobEffectCategory.BENEFICIAL, 8171462).addAttributeModifier(Attributes.MOVEMENT_SPEED, "91AEAA56-376B-4498-935B-2F7F68070635", 0.2F, AttributeModifier.Operation.MULTIPLY_TOTAL));
    public static final MobEffect GOD = register("god", new GodEffect(MobEffectCategory.BENEFICIAL, 9740385).addAttributeModifier(Attributes.ATTACK_SPEED, "AF8B6E3F-3328-4C0A-AA36-5BA2BB9DBEF3", 0.1F, AttributeModifier.Operation.MULTIPLY_TOTAL));
    public static final MobEffect SHADOW_IMMUNITY = register("shadow_immunity", new AerialHellEffect(MobEffectCategory.BENEFICIAL, 9740385));
    public static final MobEffect SHADOW_BIND = register("shadow_bind", new ShadowBind(MobEffectCategory.BENEFICIAL, 9740385));
    public static final MobEffect VULNERABILITY = register("vulnerability", new VulnerabilityEffect(MobEffectCategory.HARMFUL, 6501508));
    public static final MobEffect TRAITOR = register("traitor", new AerialHellEffect(MobEffectCategory.HARMFUL, 6501508));
    public static final MobEffect AERIAL_HELL_PORTAL = register("aerial_hell_portal", new AerialHellPortalEffect(MobEffectCategory.NEUTRAL, 8171462));
    public static final MobEffect AERIAL_HELL_PORTAL_COOLDOWN = register("aerial_hell_portal_cooldown", new AerialHellEffect(MobEffectCategory.NEUTRAL, 6501508));

    private static MobEffect register(String name, MobEffect statusEffect)
    {
        return Registry.register(BuiltInRegistries.MOB_EFFECT, AerialHell.id(name), statusEffect);
    }

    public static void load() {}

    /*public static class Cures TODO Effect cures
    {
        public static final EffectCure SHADOW_FRUIT_STEW = EffectCure.get("shadow_fruit_stew");
    }*/
}
