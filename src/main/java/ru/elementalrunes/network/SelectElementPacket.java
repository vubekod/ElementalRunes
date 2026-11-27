package ru.elementalrunes.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;
import ru.elementalrunes.game.SpellCatalog;
import ru.elementalrunes.item.GrimoireItem;
import ru.elementalrunes.registry.ModItems;

public record SelectElementPacket(String element, InteractionHand hand) {
    public static void encode(SelectElementPacket packet, FriendlyByteBuf buffer) {
        buffer.writeUtf(packet.element, 16);
        buffer.writeEnum(packet.hand);
    }
    public static SelectElementPacket decode(FriendlyByteBuf buffer) {
        return new SelectElementPacket(buffer.readUtf(16), buffer.readEnum(InteractionHand.class));
    }
    public static void handle(SelectElementPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            Player player = context.getSender();
            if (player == null || !SpellCatalog.isElement(packet.element)) return;
            ItemStack stack = player.getItemInHand(packet.hand);
            if (stack.is(ModItems.ELEMENTAL_GRIMOIRE.get())) {
                GrimoireItem.setSelectedElement(stack, packet.element);
            }
        });
        context.setPacketHandled(true);
    }
}
