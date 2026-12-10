package fr.factionbedrock.aerialhell.Client.Color.Item;

import com.mojang.serialization.MapCodec;
import fr.factionbedrock.aerialhell.Client.Util.ColorHandlerHelper;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class StellarMossItemTint implements ItemTintSource
{
    public static final StellarMossItemTint INSTANCE = new StellarMossItemTint();
    public static final MapCodec<StellarMossItemTint> MAP_CODEC = MapCodec.unit(INSTANCE);

    private StellarMossItemTint() {}

    @Override public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity) {return ColorHandlerHelper.getStellarMossColor(ColorHandlerHelper.AERIAL_HELL_PLAINS_GRASS_COLOR);}

    @Override public MapCodec<StellarMossItemTint> type() {return MAP_CODEC;}
}
