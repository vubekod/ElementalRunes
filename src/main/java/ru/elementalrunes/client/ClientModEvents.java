package ru.elementalrunes.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.common.util.Lazy;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.api.distmarker.Dist;
import org.lwjgl.glfw.GLFW;
import ru.elementalrunes.ElementalRunes;

@Mod.EventBusSubscriber(modid = ElementalRunes.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientModEvents {
    public static final Lazy<KeyMapping> OPEN_DRAWING = Lazy.of(() -> new KeyMapping(
            "key.elementalrunes.open_drawing", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_R, "key.categories.elementalrunes"));

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(OPEN_DRAWING.get());
    }

    private ClientModEvents() {}
}
