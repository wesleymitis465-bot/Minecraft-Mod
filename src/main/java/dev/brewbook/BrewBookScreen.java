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
        new Recipe("Weakness", "Fermented Spider Eye", "Water Bottle", "Redstone: 4:00", "No stronger version", "This brews directly from a Water Bottle, without Nether Wart."),
        new Recipe("Harming", "Fermented Spider Eye", "Healing Potion or Poison Potion", "No duration extension", "Glowstone: Harming II", "First brew Healing or Poison, then add Fermented Spider Eye."),
        new Recipe("Slowness", "Fermented Spider Eye", "Swiftness Potion or Leaping Potion", "Redstone: 4:00", "Glowstone: Slowness IV (0:20)", "First brew Swiftness or Leaping, then add Fermented Spider Eye."),
        new Recipe("Turtle Master", "Turtle Shell", "Awkward Potion", "Redstone: 0:40", "Glowstone: stronger effects", "Applies Slowness and Resistance."),
        new Recipe("Oozing", "Slime Block", "Awkward Potion", "No standard modifier", "No stronger version", "Added in the 1.21 update line."),
        new Recipe("Weaving", "Cobweb", "Awkward Potion", "No standard modifier", "No stronger version", "Added in the 1.21 update line."),
        new Recipe("Infestation", "Stone", "Awkward Potion", "No standard modifier", "No stronger version", "Added in the 1.21 update line."),
        new Recipe("Wind Charging", "Breeze Rod", "Awkward Potion", "No standard modifier", "No stronger version", "Added in the 1.21 update line.")
    );

    private static final int PAGE_SIZE = 2;
    private static final int PANEL_WIDTH = 340;
    private static final int PANEL_HEIGHT = 230;

    public BrewBookScreen(Screen parent) {
        super(Component.literal("Brewing Recipe Book"));
        this.parent = parent;
    }

    private int left() { return (width - PANEL_WIDTH) / 2; }
    private int top() { return (height - PANEL_HEIGHT) / 2; }

    private List<Recipe> filteredRecipes() {
        String query = searchBox == null ? "" : searchBox.getValue().trim().toLowerCase(Locale.ROOT);
        return RECIPES.stream().filter(recipe -> recipe.searchable().contains(query)).toList();
    }

    @Override
    protected void init() {
        int x = left();
        int y = top();
        searchBox = addRenderableWidget(new EditBox(font, x + 18, y + 34, PANEL_WIDTH - 36, 20,
                Component.literal("Search potions or ingredients")));
        searchBox.setMaxLength(64);
        searchBox.setHint(Component.literal("Search potion or ingredient..."));

        addRenderableWidget(Button.builder(Component.literal("<"), button -> {
            if (page > 0) page--;
        }).bounds(x + 18, y + PANEL_HEIGHT - 28, 42, 20).build());
        addRenderableWidget(Button.builder(Component.literal(">"), button -> {
            int maxPage = Math.max(0, (filteredRecipes().size() - 1) / PAGE_SIZE);
            if (page < maxPage) page++;
        }).bounds(x + 66, y + PANEL_HEIGHT - 28, 42, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
                .bounds(x + PANEL_WIDTH - 78, y + PANEL_HEIGHT - 28, 60, 20).build());
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().gui.setScreen(parent);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        int x = left();
        int y = top();
        // Vanilla-style light recipe-book panel with a dark outline and inset border.
        graphics.fill(x - 2, y - 2, x + PANEL_WIDTH + 2, y + PANEL_HEIGHT + 2, 0xFF202020);
        graphics.fill(x, y, x + PANEL_WIDTH, y + PANEL_HEIGHT, 0xFFC6C6C6);
        graphics.fill(x + 2, y + 2, x + PANEL_WIDTH - 2, y + PANEL_HEIGHT - 2, 0xFFF1F1F1);
        graphics.fill(x + 4, y + 4, x + PANEL_WIDTH - 4, y + 24, 0xFF8B8B8B);
        graphics.centeredText(font, title, width / 2, y + 9, 0xFFFFFFFF);
        graphics.text(font, "Search recipes", x + 18, y + 25, 0xFF404040, false);
        graphics.text(font, "Blaze Powder powers the brewing stand", x + 18, y + 59, 0xFF404040, false);

        List<Recipe> results = filteredRecipes();
        int maxPage = Math.max(0, (results.size() - 1) / PAGE_SIZE);
        page = Math.min(page, maxPage);
        graphics.text(font, "Recipes: " + results.size() + "   Page " + (page + 1) + "/" + (maxPage + 1),
                x + 18, y + 73, 0xFF555555, false);

        int start = page * PAGE_SIZE;
        int end = Math.min(start + PAGE_SIZE, results.size());
        if (start >= end) {
            graphics.centeredText(font, Component.literal("No recipes found"), width / 2, y + 125, 0xFF404040);
            return;
        }

        int cardY = y + 88;
        for (int i = start; i < end; i++) {
            Recipe recipe = results.get(i);
            graphics.fill(x + 12, cardY, x + PANEL_WIDTH - 12, cardY + 58, 0xFFD0D0D0);
            graphics.fill(x + 13, cardY + 1, x + PANEL_WIDTH - 13, cardY + 57, 0xFFFFFFFF);
            graphics.text(font, recipe.name() + " Potion", x + 20, cardY + 5, 0xFF303030, false);
            String first = recipe.base().equals("Water Bottle")
                    ? "1. Water Bottle + " + recipe.ingredient() + " -> Weakness"
                    : "1. Water Bottle + Nether Wart -> Awkward";
            String second = recipe.base().equals("Water Bottle")
                    ? "2. Done"
                    : "2. Awkward + " + recipe.ingredient() + " -> " + recipe.name();
            if (recipe.name().equals("Invisibility")) {
                second = "2. Brew Night Vision; then add Fermented Eye";
            }
            graphics.text(font, first, x + 20, cardY + 19, 0xFF404040, false);
            graphics.text(font, second, x + 20, cardY + 31, 0xFF404040, false);
            graphics.text(font, "Splash: Gunpowder  |  Lingering: Dragon's Breath", x + 20, cardY + 43, 0xFF405B70, false);
            cardY += 64;
        }
        graphics.text(font, "Drinkable is the base potion. " + results.get(start).modifier(),
                x + 18, y + PANEL_HEIGHT - 43, 0xFF404040, false);
    }
}
