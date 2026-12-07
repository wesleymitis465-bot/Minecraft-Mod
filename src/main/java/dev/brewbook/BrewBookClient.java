package dev.brewbook;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.inventory.BrewingStandScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import com.mojang.blaze3d.platform.InputConstants;

public final class BrewBookClient implements ClientModInitializer {
    private static KeyMapping openBookKey;

    @Override
    public void onInitializeClient() {
        openBookKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.brewbook.open",
                InputConstants.KEY_B,
                KeyMapping.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openBookKey.consumeClick()) {
                Screen currentScreen = client.gui.screen();
                if (currentScreen instanceof BrewingStandScreen) {
                    client.gui.setScreen(new BrewBookScreen(currentScreen));
                }
            }
        });
    }
}
