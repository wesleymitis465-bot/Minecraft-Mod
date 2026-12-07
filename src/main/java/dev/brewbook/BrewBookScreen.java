package dev.brewbook;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Locale;

public final class BrewBookScreen extends Screen {
    private final Screen parent;
    private EditBox searchBox;
    private int page = 0;

    private record Recipe(String name, String ingredient, String base,
                          String modifier, String stronger, String extra) {
        String searchable() {
            return (name + " " + ingredient + " " + base + " " + modifier + " " + stronger + " " + extra)
                    .toLowerCase(Locale.ROOT);
        }
    }

    private static final List<Recipe> RECIPES = List.of(
        new Recipe("Swiftness", "Sugar", "Awkward Potion", "Redstone: 8:00", "Glowstone: Swiftness II (1:30)", "Fermented Spider Eye on Swiftness makes Slowness."),
        new Recipe("Leaping", "Rabbit's Foot", "Awkward Potion", "Redstone: 8:00", "Glowstone: Leaping II (1:30)", "Fermented Spider Eye makes Slowness."),
        new Recipe("Strength", "Blaze Powder", "Awkward Potion", "Redstone: 8:00", "Glowstone: Strength II (1:30)", "Blaze Powder is also brewing-stand fuel."),
        new Recipe("Healing", "Glistering Melon Slice", "Awkward Potion", "No duration extension", "Glowstone: Healing II (stronger instant effect)", "Fermented Spider Eye turns Healing into Harming."),
        new Recipe("Fire Resistance", "Magma Cream", "Awkward Potion", "Redstone: 8:00", "No stronger version", "Provides fire and lava resistance."),
        new Recipe("Night Vision", "Golden Carrot", "Awkward Potion", "Redstone: 8:00", "No stronger version", "Fermented Spider Eye turns Night Vision into Invisibility."),
        new Recipe("Invisibility", "Fermented Spider Eye", "Night Vision Potion", "Redstone: 8:00", "No stronger version", "First brew Night Vision, then add Fermented Spider Eye."),
        new Recipe("Regeneration", "Ghast Tear", "Awkward Potion", "Redstone: 1:30", "Glowstone: Regeneration II (0:22)", "Redstone and Glowstone are alternatives; do not combine them."),
        new Recipe("Water Breathing", "Pufferfish", "Awkward Potion", "Redstone: 8:00", "No stronger version", "Allows breathing underwater."),
        new Recipe("Slow Falling", "Phantom Membrane", "Awkward Potion", "Redstone: 4:00", "No stronger version", "Redstone extends the duration."),
        new Recipe("Poison", "Spider Eye", "Awkward Potion", "Redstone: 1:30", "Glowstone: Poison II (0:21)", "Fermented Spider Eye turns Poison into Harming."),
        new Recipe("Weakness", "Fermented Spider Eye", "Water Bottle", "Redstone: 4:00", "No stronger version", "This is the exception: it brews directly from a Water Bottle, without Nether Wart."),
        new Recipe("Harming", "Fermented Spider Eye", "Healing Potion or Poison Potion", "No duration extension", "Glowstone: Harming II (stronger instant effect)", "First brew Healing or Poison, then add Fermented Spider Eye."),
        new Recipe("Slowness", "Fermented Spider Eye", "Swiftness Potion or Leaping Potion", "Redstone: 4:00", "Glowstone: Slowness IV (0:20)", "First brew Swiftness or Leaping, then add Fermented Spider Eye."),
        new Recipe("Turtle Master", "Turtle Shell", "Awkward Potion", "Redstone: 0:40", "Glowstone: stronger effects (0:20)", "Applies Slowness and Resistance."),
        new Recipe("Slow Falling", "Phantom Membrane", "Awkward Potion", "Redstone: 4:00", "No stronger version", "Use Phantom Membrane after Nether Wart."),
        new Recipe("Oozing", "Slime Block", "Awkward Potion", "No standard modifier", "No stronger version", "Added in the 1.21 update line."),
        new Recipe("Weaving", "Cobweb", "Awkward Potion", "No standard modifier", "No stronger version", "Added in the 1.21 update line."),
        new Recipe("Infestation", "Stone", "Awkward Potion", "No standard modifier", "No stronger version", "Added in the 1.21 update line."),
        new Recipe("Wind Charging", "Breeze Rod", "Awkward Potion", "No standard modifier", "No stronger version", "Added in the 1.21 update line.")
    );

    private static final int PAGE_SIZE = 3;

    public BrewBookScreen(Screen parent) {
        super(Component.literal("Brewing Recipe Book"));
        this.parent = parent;
    }

    private List<Recipe> filteredRecipes() {
        String query = searchBox == null ? "" : searchBox.getValue().trim().toLowerCase(Locale.ROOT);
        return RECIPES.stream().filter(recipe -> recipe.searchable().contains(query)).toList();
    }

    @Override
    protected void init() {
        searchBox = addRenderableWidget(new EditBox(font, width / 2 - 150, 42, 300, 20,
                Component.literal("Search potions or ingredients")));
        searchBox.setMaxLength(64);
        searchBox.setValue("");
        searchBox.setHint(Component.literal("Search potion, effect, or ingredient..."));

        addRenderableWidget(Button.builder(Component.literal("Previous"), button -> {
            if (page > 0) page--;
        }).bounds(width / 2 - 155, height - 34, 90, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Next"), button -> {
            int maxPage = Math.max(0, (filteredRecipes().size() - 1) / PAGE_SIZE);
            if (page < maxPage) page++;
        }).bounds(width / 2 - 45, height - 34, 90, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Back"), button -> onClose())
                .bounds(width / 2 + 65, height - 34, 90, 20).build());
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().gui.setScreen(parent);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        graphics.centeredText(font, title, width / 2, 14, 0xFFFFFFFF);
        graphics.centeredText(font, Component.literal("Search by potion name or ingredient. Select a result by reading its full brew path."),
                width / 2, 29, 0xFFD8C7A2);
        graphics.text(font, "Brew fuel: Blaze Powder. Each step uses one ingredient in the top slot.", width / 2 - 230, 68, 0xFFFFD875, false);

        List<Recipe> results = filteredRecipes();
        int maxPage = Math.max(0, (results.size() - 1) / PAGE_SIZE);
        page = Math.min(page, maxPage);
        graphics.text(font, "Results: " + results.size() + "   Page " + (page + 1) + " / " + (maxPage + 1),
                width / 2 - 230, 84, 0xFFB8D7FF, false);

        int start = page * PAGE_SIZE;
        int end = Math.min(start + PAGE_SIZE, results.size());
        if (start >= end) {
            graphics.centeredText(font, Component.literal("No matching recipes. Try another search."), width / 2, 125, 0xFFFFFFFF);
            return;
        }

        int y = 103;
        for (int i = start; i < end; i++) {
            Recipe recipe = results.get(i);
            graphics.text(font, recipe.name() + " Potion", width / 2 - 230, y, 0xFFFFFF55, false);
            y += 14;
            if (recipe.base().equals("Water Bottle")) {
                graphics.text(font, "1. Water Bottle + " + recipe.ingredient() + " -> Weakness Potion", width / 2 - 220, y, 0xFFFFFFFF, false);
            } else if (recipe.base().contains(" or ")) {
                graphics.text(font, "1. Make " + recipe.base() + " from its own recipe.", width / 2 - 220, y, 0xFFFFFFFF, false);
                y += 13;
                graphics.text(font, "2. Add " + recipe.ingredient() + " -> " + recipe.name() + " Potion", width / 2 - 220, y, 0xFFFFFFFF, false);
            } else if (recipe.name().equals("Invisibility")) {
                graphics.text(font, "1. Water Bottle + Nether Wart -> Awkward Potion", width / 2 - 220, y, 0xFFFFFFFF, false);
                y += 13;
                graphics.text(font, "2. Awkward Potion + Golden Carrot -> Night Vision", width / 2 - 220, y, 0xFFFFFFFF, false);
                y += 13;
                graphics.text(font, "3. Night Vision + Fermented Spider Eye -> Invisibility", width / 2 - 220, y, 0xFFFFFFFF, false);
            } else {
                graphics.text(font, "1. Water Bottle + Nether Wart -> Awkward Potion", width / 2 - 220, y, 0xFFFFFFFF, false);
                y += 13;
                graphics.text(font, "2. Awkward Potion + " + recipe.ingredient() + " -> " + recipe.name() + " Potion", width / 2 - 220, y, 0xFFFFFFFF, false);
            }
            y += 14;
            graphics.text(font, "Variants: Drinkable = base potion | Splash = add Gunpowder", width / 2 - 220, y, 0xFF8FE3FF, false);
            y += 13;
            graphics.text(font, "Lingering = add Dragon's Breath to Splash | " + recipe.modifier(), width / 2 - 220, y, 0xFF8FE3FF, false);
            y += 13;
            graphics.text(font, recipe.stronger() + " | " + recipe.extra(), width / 2 - 220, y, 0xFFD8C7A2, false);
            y += 22;
        }
    }
}
