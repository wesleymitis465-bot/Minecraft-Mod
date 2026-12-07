package dev.brewbook;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.BrewingStandScreen;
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

        // Add a small book button to the vanilla Brewing Stand screen.
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof BrewingStandScreen) {
                int guiLeft = (scaledWidth - 176) / 2;
                int guiTop = (scaledHeight - 166) / 2;

                Button bookButton = Button.builder(
                        net.minecraft.network.chat.Component.literal("▤"),
                        button -> client.gui.setScreen(new BrewBookScreen(screen))
                ).bounds(guiLeft + 153, guiTop + 4, 18, 18).build();

                Screens.getWidgets(screen).add(bookButton);
            }
        });

        // Keep the B key as an alternative way to open BrewBook.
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
