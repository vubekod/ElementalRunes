package ru.elementalrunes.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import ru.elementalrunes.ElementalRunes;

public final class ModNetwork {
    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(ElementalRunes.MOD_ID, "main"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);
    private static int packetId = 0;

    public static void register() {
        CHANNEL.registerMessage(packetId++, SelectElementPacket.class,
                SelectElementPacket::encode, SelectElementPacket::decode, SelectElementPacket::handle);
        CHANNEL.registerMessage(packetId++, CastSpellPacket.class,
                CastSpellPacket::encode, CastSpellPacket::decode, CastSpellPacket::handle);
    }

    private ModNetwork() {}
}
