package dev.brewbook;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.BrewingStandScreen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class BrewBookClient implements ClientModInitializer {
    private static KeyMapping openBookKey;

    @Override
    public void onInitializeClient() {
        openBookKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.brewbook.open",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_B,
                "category.brewbook"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openBookKey.consumeClick()) {
                if (client.screen instanceof BrewingStandScreen) {
                    client.gui.setScreen(new BrewBookScreen(client.screen));
                }
            }
        });
    }
}
