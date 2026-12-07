package dev.brewbook;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class BrewBookScreen extends Screen {
    private final Screen parent;

    private static final List<String> RECIPES = List.of(
            "Awkward Potion + Sugar -> Potion of Swiftness",
            "Awkward Potion + Magma Cream -> Potion of Fire Resistance",
            "Awkward Potion + Blaze Powder -> Potion of Strength",
            "Awkward Potion + Glistering Melon Slice -> Potion of Healing",
            "Awkward Potion + Golden Carrot -> Potion of Night Vision",
            "Night Vision Potion + Fermented Spider Eye -> Potion of Invisibility",
            "Awkward Potion + Phantom Membrane -> Potion of Slow Falling",
            "Awkward Potion + Pufferfish -> Potion of Water Breathing",
            "Awkward Potion + Spider Eye -> Potion of Poison",
            "Water Bottle + Fermented Spider Eye -> Potion of Weakness"
    );

    public BrewBookScreen(Screen parent) {
        super(Component.literal("Brewing Recipe Book"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int buttonWidth = 100;
        addRenderableWidget(Button.builder(Component.literal("Back"), button -> onClose())
                .bounds(width / 2 - buttonWidth / 2, height - 32, buttonWidth, 20)
                .build());
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().gui.setScreen(parent);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        graphics.centeredText(font, title, width / 2, 18, 0xFFFFFFFF);
        graphics.centeredText(font,
                Component.literal("Base ingredient: Nether Wart (except Weakness)"),
                width / 2, 38, 0xFFD8C7A2);
        graphics.centeredText(font,
                Component.literal("Add Blaze Powder as fuel to power the Brewing Stand."),
                width / 2, 52, 0xFFD8C7A2);

        int y = 78;
        for (String recipe : RECIPES) {
            graphics.text(font, "• " + recipe, width / 2 - 145, y, 0xFFFFFFFF, false);
            y += 16;
        }
    }
}
