package ru.elementalrunes.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import ru.elementalrunes.client.screen.GrimoireScreen;

public final class ClientHooks {
    public static void openGrimoire(InteractionHand hand) {
        Minecraft.getInstance().setScreen(new GrimoireScreen(hand));
    }
    private ClientHooks() {}
}
