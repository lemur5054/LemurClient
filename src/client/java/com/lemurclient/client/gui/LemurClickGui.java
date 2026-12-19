
package com.lemurclient.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Locale;

public class LemurClickGui extends Screen {

    private static final int PANEL_WIDTH = 620;
    private static final int PANEL_HEIGHT = 380;
    private static final int SIDEBAR_WIDTH = 145;

    private static final String[] CATEGORIES = {
            "All", "HUD", "Visual", "Utility", "Player"
    };

    private static final String[] MODULES = {
            "FPS Counter", "Coordinates", "Compass", "Clock"
    };

    private static final String[] DESCRIPTIONS = {
            "Display your current FPS",
            "Show your coordinates",
            "Direction and orientation",
            "Display the current time"
    };

    private static final String[] MODULE_CATEGORIES = {
            "HUD", "HUD", "HUD", "HUD"
    };

    // All modules start disabled.
    private static final boolean[] MODULE_ENABLED = {
            false, false, false, false
    };

    // When enabled, active modules appear first.
    private static boolean enabledModulesOnTop = false;

    private int panelX;
    private int panelY;

    private String selectedCategory = "All";
    private EditBox searchBox;

    public LemurClickGui() {
        super(Component.literal("Lemur Client"));
    }

    @Override
    protected void init() {
        panelX = (width - PANEL_WIDTH) / 2;
        panelY = (height - PANEL_HEIGHT) / 2;

        // Search box in the top-right header.
        searchBox = new EditBox(
                font,
                panelX + PANEL_WIDTH - 240,
                panelY + 11,
                220,
                23,
                Component.literal("Search modules...")
        );

        searchBox.setMaxLength(64);
        searchBox.setHint(Component.literal("Search all modules..."));

        addRenderableWidget(searchBox);
    }

    @Override
    public void render(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float partialTick
    ) {
        renderBackground(graphics, mouseX, mouseY, partialTick);

        // Main panel.
        graphics.fill(
                panelX, panelY,
                panelX + PANEL_WIDTH, panelY + PANEL_HEIGHT,
                0xF0181818
        );

        graphics.renderOutline(
                panelX, panelY,
                PANEL_WIDTH, PANEL_HEIGHT,
                0xFF414141
        );

        // Header.
        graphics.fill(
                panelX, panelY,
                panelX + PANEL_WIDTH, panelY + 45,
                0xFF202020
        );

        graphics.drawString(
                font, "LEMUR CLIENT",
                panelX + 18, panelY + 17,
                0xFFFFFFFF
        );

        // Sidebar.
        graphics.fill(
                panelX, panelY + 45,
                panelX + SIDEBAR_WIDTH, panelY + PANEL_HEIGHT,
                0xFF202020
        );

        graphics.fill(
                panelX + SIDEBAR_WIDTH, panelY + 45,
                panelX + SIDEBAR_WIDTH + 1, panelY + PANEL_HEIGHT,
                0xFF414141
        );

        graphics.drawString(
                font, "CATEGORIES",
                panelX + 18, panelY + 51,
                0xFF888888
        );

        // Category buttons.
        for (int i = 0; i < CATEGORIES.length; i++) {
            int buttonY = panelY + 65 + i * 31;

            boolean selected = selectedCategory.equals(CATEGORIES[i]);

            graphics.fill(
                    panelX + 10, buttonY,
                    panelX + SIDEBAR_WIDTH - 10, buttonY + 25,
                    selected ? 0xFF383838 : 0xFF252525
            );

            graphics.drawString(
                    font, CATEGORIES[i],
                    panelX + 20, buttonY + 9,
                    selected ? 0xFFFFFFFF : 0xFFAAAAAA
            );
        }

        String search = searchBox.getValue()
                .trim()
                .toLowerCase(Locale.ROOT);

        // Content heading.
        graphics.drawString(
                font,
                search.isEmpty() ? selectedCategory : "Search results",
                panelX + SIDEBAR_WIDTH + 20,
                panelY + 60,
                0xFFFFFFFF
        );

        graphics.drawString(
                font,
                search.isEmpty()
                        ? "Manage your client modules"
                        : "Searching every Lemur Client module",
                panelX + SIDEBAR_WIDTH + 20,
                panelY + 76,
                0xFF999999
        );

        // ON TOP toggle.
        int sortX = panelX + PANEL_WIDTH - 145;
        int sortY = panelY + 58;

        int sortColor = enabledModulesOnTop
                ? 0xFF315D3B
                : 0xFF303030;

        graphics.fill(
                sortX, sortY,
                sortX + 125, sortY + 22,
                sortColor
        );

        graphics.renderOutline(
                sortX, sortY,
                125, 22,
                0xFF505050
        );

        graphics.drawString(
                font,
                enabledModulesOnTop ? "ON TOP: ON" : "ON TOP: OFF",
                sortX + 8,
                sortY + 7,
                0xFFFFFFFF
        );

        // Module cards.
        int contentX = panelX + SIDEBAR_WIDTH + 20;
        int contentY = panelY + 100;

        int cardWidth = 205;
        int cardHeight = 90;
        int horizontalGap = 15;
        int verticalGap = 15;

        Integer[] visibleModules = getVisibleModules(search);

        for (int position = 0; position < visibleModules.length; position++) {
            int i = visibleModules[position];

            int column = position % 2;
            int row = position / 2;

            int cardX = contentX + column * (cardWidth + horizontalGap);
            int cardY = contentY + row * (cardHeight + verticalGap);

            graphics.fill(
                    cardX, cardY,
                    cardX + cardWidth, cardY + cardHeight,
                    0xFF252525
            );

            graphics.renderOutline(
                    cardX, cardY,
                    cardWidth, cardHeight,
                    0xFF454545
            );

            graphics.drawString(
                    font, MODULES[i],
                    cardX + 12, cardY + 13,
                    0xFFFFFFFF
            );

            graphics.drawString(
                    font, DESCRIPTIONS[i],
                    cardX + 12, cardY + 30,
                    0xFF999999
            );

            graphics.fill(
                    cardX + cardWidth - 65, cardY + 55,
                    cardX + cardWidth - 13, cardY + 78,
                    MODULE_ENABLED[i] ? 0xFF315D3B : 0xFF414141
            );

            graphics.drawString(
                    font,
                    MODULE_ENABLED[i] ? "ON" : "OFF",
                    cardX + cardWidth - 49,
                    cardY + 63,
                    0xFFFFFFFF
            );
        }

        if (visibleModules.length == 0) {
            graphics.drawString(
                    font,
                    search.isEmpty()
                            ? "No modules in this category yet."
                            : "No modules found.",
                    contentX, contentY + 10,
                    0xFF999999
            );
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private boolean matchesModule(int index, String search) {
        boolean matchesCategory = search.isEmpty()
                ? selectedCategory.equals("All")
                || MODULE_CATEGORIES[index].equals(selectedCategory)
                : true;

        boolean matchesSearch = search.isEmpty()
                || MODULES[index].toLowerCase(Locale.ROOT).contains(search)
                || DESCRIPTIONS[index].toLowerCase(Locale.ROOT).contains(search)
                || MODULE_CATEGORIES[index].toLowerCase(Locale.ROOT).contains(search);

        return matchesCategory && matchesSearch;
    }

    private Integer[] getVisibleModules(String search) {
        Integer[] visible = new Integer[MODULES.length];
        int count = 0;

        for (int i = 0; i < MODULES.length; i++) {
            if (matchesModule(i, search)) {
                visible[count++] = i;
            }
        }

        visible = Arrays.copyOf(visible, count);

        Comparator<Integer> alphabetical =
                Comparator.comparing(
                        index -> MODULES[index],
                        String.CASE_INSENSITIVE_ORDER
                );

        if (enabledModulesOnTop) {
            Arrays.sort(
                    visible,
                    Comparator.<Integer, Boolean>comparing(
                            index -> !MODULE_ENABLED[index]
                    ).thenComparing(alphabetical)
            );
        } else {
            Arrays.sort(visible, alphabetical);
        }

        return visible;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
        double mouseX = click.x();
        double mouseY = click.y();

        // Let Minecraft process the click first.
        boolean handled = super.mouseClicked(click, doubled);

        // If the click was outside the search box, remove its focus.
        boolean clickedSearch =
                mouseX >= searchBox.getX()
                        && mouseX <= searchBox.getX() + searchBox.getWidth()
                        && mouseY >= searchBox.getY()
                        && mouseY <= searchBox.getY() + searchBox.getHeight();

        if (!clickedSearch) {
            searchBox.setFocused(false);
            setFocused(null);
        }

        if (handled) {
            return true;
        }

        if (click.button() != 0) {
            return false;
        }

        // Category selection.
        for (int i = 0; i < CATEGORIES.length; i++) {
            int buttonY = panelY + 65 + i * 31;

            if (mouseX >= panelX + 10
                    && mouseX <= panelX + SIDEBAR_WIDTH - 10
                    && mouseY >= buttonY
                    && mouseY <= buttonY + 25) {

                selectedCategory = CATEGORIES[i];
                return true;
            }
        }

        // ON TOP toggle.
        int sortX = panelX + PANEL_WIDTH - 145;
        int sortY = panelY + 58;

        if (mouseX >= sortX && mouseX <= sortX + 125
                && mouseY >= sortY && mouseY <= sortY + 22) {

            enabledModulesOnTop = !enabledModulesOnTop;
            return true;
        }

        // Module toggles.
        String search = searchBox.getValue()
                .trim()
                .toLowerCase(Locale.ROOT);

        Integer[] visibleModules = getVisibleModules(search);

        int contentX = panelX + SIDEBAR_WIDTH + 20;
        int contentY = panelY + 100;

        int cardWidth = 205;
        int horizontalGap = 15;
        int verticalGap = 15;

        for (int position = 0; position < visibleModules.length; position++) {
            int i = visibleModules[position];

            int column = position % 2;
            int row = position / 2;

            int cardX = contentX + column * (cardWidth + horizontalGap);
            int cardY = contentY + row * (90 + verticalGap);

            if (mouseX >= cardX + cardWidth - 65
                    && mouseX <= cardX + cardWidth - 13
                    && mouseY >= cardY + 55
                    && mouseY <= cardY + 78) {

                MODULE_ENABLED[i] = !MODULE_ENABLED[i];
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
