package dev.brewbook;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;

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

    private static final FontDescription MONTSERRAT_FONT = new FontDescription.Resource(
            Identifier.fromNamespaceAndPath("brewbook", "montserrat"));
    private static final FontDescription MONTSERRAT_MEDIUM_FONT = new FontDescription.Resource(
            Identifier.fromNamespaceAndPath("brewbook", "montserrat_medium"));

    private static final int PAGE_SIZE = 2;
    private static final int PANEL_WIDTH = 460;
    private static final int PANEL_HEIGHT = 360;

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

        searchBox = addRenderableWidget(new EditBox(font, x + 18, y + 36, PANEL_WIDTH - 36, 22,
                Component.literal("Search potions or ingredients").withStyle(style -> style.withFont(MONTSERRAT_FONT).withBold(true))));
        searchBox.setMaxLength(64);
        searchBox.setHint(Component.literal("Search potion or ingredient...").withStyle(style -> style.withFont(MONTSERRAT_FONT)));
        searchBox.setResponder(value -> page = 0);

        addRenderableWidget(Button.builder(cleanText("Previous"), button -> {
            page = Math.max(0, page - 1);
        }).bounds(x + 16, y + PANEL_HEIGHT - 27, 68, 20).build());

        addRenderableWidget(Button.builder(cleanText("Next"), button -> {
            int maxPage = Math.max(0, (filteredRecipes().size() - 1) / PAGE_SIZE);
            page = Math.min(maxPage, page + 1);
        }).bounds(x + 90, y + PANEL_HEIGHT - 27, 48, 20).build());

        addRenderableWidget(Button.builder(cleanText("Done"), button -> onClose())
                .bounds(x + PANEL_WIDTH - 78, y + PANEL_HEIGHT - 27, 62, 20).build());
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().gui.setScreen(parent);
    }

    private static Component cleanText(String value) {
        return Component.literal(value).withStyle(style -> style.withFont(MONTSERRAT_FONT).withBold(true));
    }

    private void drawText(GuiGraphicsExtractor graphics, String value, int x, int y, int color, boolean shadow) {
        graphics.text(font, cleanText(value), x, y, color, shadow);
    }

    private void drawWrappedText(GuiGraphicsExtractor graphics, String value, int x, int y,
                                 int maxWidth, int color, int maxLines) {
        String remaining = value;
        int lineY = y;
        int lines = 0;
        while (!remaining.isEmpty() && lines < maxLines) {
            String line = font.plainSubstrByWidth(remaining, maxWidth);
            if (line.isEmpty()) {
                line = remaining.substring(0, 1);
            } else if (line.length() < remaining.length()) {
                int lastSpace = line.lastIndexOf(' ');
                if (lastSpace > 0) line = line.substring(0, lastSpace);
            }
            drawText(graphics, line, x, lineY, color, false);
            remaining = remaining.substring(line.length()).stripLeading();
            lineY += 12;
            lines++;
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int x = left();
        int y = top();

        // Draw the panel first so the search field and buttons remain visible above it.
        graphics.fill(x - 2, y - 2, x + PANEL_WIDTH + 2, y + PANEL_HEIGHT + 2, 0xFF46545A);
        graphics.fill(x, y, x + PANEL_WIDTH, y + PANEL_HEIGHT, 0xFFDAD8CE);
        graphics.fill(x + 2, y + 2, x + PANEL_WIDTH - 2, y + PANEL_HEIGHT - 2, 0xFFF8F6EE);
        graphics.fill(x + 4, y + 4, x + PANEL_WIDTH - 4, y + 27, 0xFF465B52);
        graphics.fill(x + 4, y + 27, x + PANEL_WIDTH - 4, y + 29, 0xFFB8C5B9);
        graphics.centeredText(font, title.copy().withStyle(style -> style.withFont(MONTSERRAT_FONT).withBold(true)), width / 2, y + 11, 0xFFFFFFFF);
        drawText(graphics, "Search by potion name or ingredient", x + 18, y + 29, 0xFF080D09, false);

        List<Recipe> results = filteredRecipes();
        int maxPage = Math.max(0, (results.size() - 1) / PAGE_SIZE);
        page = Math.max(0, Math.min(page, maxPage));

        String countText = results.size() + (results.size() == 1 ? " recipe found" : " recipes found");
        drawText(graphics, countText, x + 18, y + 61, 0xFF101510, false);

        if (results.isEmpty()) {
            graphics.centeredText(font, cleanText("No matching recipes"), width / 2, y + 150, 0xFF080D09);
            graphics.centeredText(font, cleanText("Try another potion or ingredient."), width / 2, y + 168, 0xFF18231B);
        } else {
            int startIndex = page * PAGE_SIZE;
            int endIndex = Math.min(startIndex + PAGE_SIZE, results.size());
            int cardY = y + 80;

            for (int i = startIndex; i < endIndex; i++) {
                Recipe recipe = results.get(i);
                graphics.fill(x + 12, cardY, x + PANEL_WIDTH - 12, cardY + 112, 0xFFD4D9D1);
                graphics.fill(x + 13, cardY + 1, x + PANEL_WIDTH - 13, cardY + 111, 0xFFFFFFFF);
                graphics.fill(x + 13, cardY + 1, x + 16, cardY + 111, 0xFF587466);

                graphics.text(font, Component.literal(recipe.name() + " Potion")
                        .withStyle(style -> style.withFont(MONTSERRAT_MEDIUM_FONT)),
                        x + 23, cardY + 7, 0xFF050805, true);
                drawText(graphics, "Ingredient: " + recipe.ingredient(), x + 23, cardY + 23, 0xFF172018, false);

                String baseLine = recipe.base().equals("Water Bottle")
                        ? "Water Bottle + " + recipe.ingredient() + " -> Weakness"
                        : recipe.base() + " + " + recipe.ingredient() + " -> " + recipe.name();
                if (recipe.name().equals("Invisibility")) {
                    baseLine = "Night Vision + Fermented Spider Eye -> Invisibility";
                } else if (recipe.name().equals("Harming")) {
                    baseLine = "Healing/Poison + Fermented Spider Eye -> Harming";
                } else if (recipe.name().equals("Slowness")) {
                    baseLine = "Swiftness/Leaping + Fermented Spider Eye -> Slowness";
                }
                drawWrappedText(graphics, baseLine, x + 23, cardY + 38, PANEL_WIDTH - 48, 0xFF101510, 2);
                drawWrappedText(graphics, "Splash: Gunpowder  |  Lingering: Dragon's Breath",
                        x + 23, cardY + 60, PANEL_WIDTH - 48, 0xFF102D30, 1);
                drawWrappedText(graphics, recipe.modifier() + "  |  " + recipe.stronger(),
                        x + 23, cardY + 75, PANEL_WIDTH - 48, 0xFF26352C, 2);
                drawWrappedText(graphics, recipe.extra(), x + 23, cardY + 96,
                        PANEL_WIDTH - 48, 0xFF202820, 1);
                cardY += 118;
            }
        }

        drawText(graphics, "Page " + (page + 1) + " of " + (maxPage + 1), x + 151, y + PANEL_HEIGHT - 21,
                0xFF101510, false);

        // Render widgets last so the search bar and navigation buttons are not covered by the panel.
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }
}
