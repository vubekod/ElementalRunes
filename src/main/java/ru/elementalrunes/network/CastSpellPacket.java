package ru.elementalrunes.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import ru.elementalrunes.game.SpellCatalog;
import ru.elementalrunes.game.SpellEngine;

public record CastSpellPacket(String element, String spellId) {
    public static void encode(CastSpellPacket packet, FriendlyByteBuf buffer) {
        buffer.writeUtf(packet.element, 16);
        buffer.writeUtf(packet.spellId, 32);
    }
    public static CastSpellPacket decode(FriendlyByteBuf buffer) {
        return new CastSpellPacket(buffer.readUtf(16), buffer.readUtf(32));
    }
    public static void handle(CastSpellPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null || !SpellCatalog.isElement(packet.element)) return;
            SpellEngine.cast(player, packet.element, packet.spellId);
        });
        context.setPacketHandled(true);
    }
}
