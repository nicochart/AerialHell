package fr.factionbedrock.aerialhell.Client.Packet;

import fr.factionbedrock.aerialhell.AerialHell;
import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;
import net.minecraft.network.FriendlyByteBuf;

public record AerialHellData(String name, int age) implements FabricPacket
{
    public static final PacketType<AerialHellData> ID = PacketType.create(AerialHell.id("data"), AerialHellData::new);

    public AerialHellData(FriendlyByteBuf buf) {this(buf.readUtf(), buf.readVarInt());}

    @Override public void write(FriendlyByteBuf buf) {buf.writeUtf(this.name); buf.writeVarInt(this.age);}
    @Override public PacketType<?> getType() {return ID;}
}
