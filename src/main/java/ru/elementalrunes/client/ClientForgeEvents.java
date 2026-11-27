package ru.elementalrunes.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.api.distmarker.Dist;
import ru.elementalrunes.ElementalRunes;
import ru.elementalrunes.client.screen.DrawingScreen;
import ru.elementalrunes.item.GrimoireItem;
import ru.elementalrunes.registry.ModItems;

@Mod.EventBusSubscriber(modid = ElementalRunes.MOD_ID, value = Dist.CLIENT)
public final class ClientForgeEvents {
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null || minecraft.screen != null) return;
        while (ClientModEvents.OPEN_DRAWING.get().consumeClick()) {
            String selected = findSelectedGrimoire();
            if (!selected.isEmpty()) minecraft.setScreen(new DrawingScreen(selected, true));
        }
    }

    private static String findSelectedGrimoire() {
        Minecraft minecraft = Minecraft.getInstance();
        for (ItemStack stack : minecraft.player.getInventory().items) {
            if (stack.is(ModItems.ELEMENTAL_GRIMOIRE.get())) {
                String selected = GrimoireItem.getSelectedElement(stack);
                if (!selected.isEmpty()) return selected;
            }
        }
        for (ItemStack stack : minecraft.player.getInventory().offhand) {
            if (stack.is(ModItems.ELEMENTAL_GRIMOIRE.get())) {
                String selected = GrimoireItem.getSelectedElement(stack);
                if (!selected.isEmpty()) return selected;
            }
        }
        return "";
    }

    private ClientForgeEvents() {}
}
