
package com.lemurclient.client.gui;

import com.lemurclient.client.module.ClientModule;
import com.lemurclient.client.module.ModuleManager;
import com.lemurclient.client.module.impl.ClockModule;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class LemurClickGui extends Screen {

    private static final int PANEL_WIDTH = 620;
    private static final int PANEL_HEIGHT = 380;
    private static final int SIDEBAR_WIDTH = 145;

    private static final int CARD_WIDTH = 205;
    private static final int CARD_HEIGHT = 90;
    private static final int HORIZONTAL_GAP = 15;
    private static final int VERTICAL_GAP = 15;
    private static final int SCROLL_SPEED = 25;

    private static final String[] CATEGORIES = {
            "All", "HUD", "Visual", "Utility", "Player"
    };

    private static boolean enabledModulesOnTop = false;

    private int panelX;
    private int panelY;
    private int scrollOffset;

    private String selectedCategory = "All";
    private String previousSearch = "";

    private EditBox searchBox;

    public LemurClickGui() {
        super(Component.literal("Lemur Client"));
        ModuleManager.initialize();
    }

    @Override
    protected void init() {
        panelX = (width - PANEL_WIDTH) / 2;
        panelY = (height - PANEL_HEIGHT) / 2;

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

    private int getContentX() {
        return panelX + SIDEBAR_WIDTH + 20;
    }

    private int getContentY() {
        return panelY + 100;
    }

    private int getContentBottom() {
        return panelY + PANEL_HEIGHT - 15;
    }

    private int getContentHeight() {
        return Math.max(1, getContentBottom() - getContentY());
    }

    private int getMaximumScroll(List<ClientModule> modules) {
        int rows = (modules.size() + 1) / 2;

        int totalHeight = rows == 0
                ? 0
                : rows * (CARD_HEIGHT + VERTICAL_GAP) - VERTICAL_GAP;

        return Math.max(0, totalHeight - getContentHeight());
    }

    private void clampScroll(List<ClientModule> modules) {
        scrollOffset = Math.max(
                0,
                Math.min(scrollOffset, getMaximumScroll(modules))
        );
    }

    @Override
    public void render(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float partialTick
    ) {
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

        int editorX = panelX + 10;
        int editorY = panelY + 65 + CATEGORIES.length * 31 + 10;

        graphics.fill(
                editorX, editorY,
                editorX + SIDEBAR_WIDTH - 20, editorY + 25,
                0xFF303F55
        );

        graphics.renderOutline(
                editorX, editorY,
                SIDEBAR_WIDTH - 20, 25,
                0xFF505050
        );

        graphics.drawCenteredString(
                font,
                "HUD EDITOR",
                editorX + (SIDEBAR_WIDTH - 20) / 2,
                editorY + 9,
                0xFFFFFFFF
        );

        String search = searchBox.getValue()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (!search.equals(previousSearch)) {
            previousSearch = search;
            scrollOffset = 0;
        }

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

        int sortX = panelX + PANEL_WIDTH - 145;
        int sortY = panelY + 58;

        graphics.fill(
                sortX, sortY,
                sortX + 125, sortY + 22,
                enabledModulesOnTop ? 0xFF315D3B : 0xFF303030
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

        List<ClientModule> visibleModules = getVisibleModules(search);
        clampScroll(visibleModules);

        int contentX = getContentX();
        int contentY = getContentY();
        int contentBottom = getContentBottom();

        graphics.enableScissor(
                contentX,
                contentY,
                panelX + PANEL_WIDTH - 12,
                contentBottom
        );

        for (int position = 0; position < visibleModules.size(); position++) {
            ClientModule module = visibleModules.get(position);

            int column = position % 2;
            int row = position / 2;

            int cardX = contentX + column * (CARD_WIDTH + HORIZONTAL_GAP);
            int cardY = contentY
                    + row * (CARD_HEIGHT + VERTICAL_GAP)
                    - scrollOffset;

            graphics.fill(
                    cardX, cardY,
                    cardX + CARD_WIDTH, cardY + CARD_HEIGHT,
                    0xFF252525
            );

            graphics.renderOutline(
                    cardX, cardY,
                    CARD_WIDTH, CARD_HEIGHT,
                    0xFF454545
            );

            graphics.drawString(
                    font,
                    module.getName(),
                    cardX + 12,
                    cardY + 13,
                    0xFFFFFFFF
            );

            String description = module instanceof ClockModule
                    ? "Time, MC clock and villager activity"
                    : module.getDescription();

            graphics.drawString(
                    font,
                    description,
                    cardX + 12,
                    cardY + 30,
                    0xFF999999
            );

            graphics.fill(
                    cardX + 12,
                    cardY + 55,
                    cardX + 82,
                    cardY + 78,
                    0xFF414141
            );

            graphics.drawCenteredString(
                    font,
                    "SETTINGS",
                    cardX + 47,
                    cardY + 63,
                    0xFFFFFFFF
            );

            graphics.fill(
                    cardX + CARD_WIDTH - 65,
                    cardY + 55,
                    cardX + CARD_WIDTH - 13,
                    cardY + 78,
                    module.isEnabled() ? 0xFF315D3B : 0xFF414141
            );

            graphics.drawCenteredString(
                    font,
                    module.isEnabled() ? "ON" : "OFF",
                    cardX + CARD_WIDTH - 39,
                    cardY + 63,
                    0xFFFFFFFF
            );
        }

        if (visibleModules.isEmpty()) {
            graphics.drawString(
                    font,
                    search.isEmpty()
                            ? "No modules in this category yet."
                            : "No modules found.",
                    contentX,
                    contentY + 10,
                    0xFF999999
            );
        }

        graphics.disableScissor();

        if (getMaximumScroll(visibleModules) > 0) {
            int scrollbarX = panelX + PANEL_WIDTH - 9;
            int scrollbarY = contentY;
            int scrollbarHeight = getContentHeight();

            int thumbHeight = Math.max(
                    25,
                    scrollbarHeight * scrollbarHeight
                            / (scrollbarHeight + getMaximumScroll(visibleModules))
            );

            int thumbTravel = scrollbarHeight - thumbHeight;

            int thumbY = scrollbarY
                    + (getMaximumScroll(visibleModules) == 0
                    ? 0
                    : thumbTravel * scrollOffset
                    / getMaximumScroll(visibleModules));

            graphics.fill(
                    scrollbarX,
                    scrollbarY,
                    scrollbarX + 3,
                    scrollbarY + scrollbarHeight,
                    0xFF303030
            );

            graphics.fill(
                    scrollbarX,
                    thumbY,
                    scrollbarX + 3,
                    thumbY + thumbHeight,
                    0xFF888888
            );
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private List<ClientModule> getVisibleModules(String search) {
        return ModuleManager.getModules().stream()
                .filter(module -> {
                    boolean categoryMatches =
                            !search.isEmpty()
                                    || selectedCategory.equals("All")
                                    || module.getCategory().getDisplayName()
                                    .equals(selectedCategory);

                    boolean searchMatches =
                            search.isEmpty()
                                    || module.getName().toLowerCase(Locale.ROOT).contains(search)
                                    || module.getDescription().toLowerCase(Locale.ROOT).contains(search)
                                    || module.getCategory().getDisplayName()
                                    .toLowerCase(Locale.ROOT).contains(search);

                    return categoryMatches && searchMatches;
                })
                .sorted(
                        Comparator.comparing(
                                (ClientModule module) ->
                                        enabledModulesOnTop && !module.isEnabled()
                        ).thenComparing(
                                ClientModule::getName,
                                String.CASE_INSENSITIVE_ORDER
                        )
                )
                .toList();
    }

    @Override
    public boolean mouseScrolled(
            double mouseX,
            double mouseY,
            double scrollX,
            double scrollY
    ) {
        int contentX = getContentX();
        int contentY = getContentY();
        int contentRight = panelX + PANEL_WIDTH - 12;
        int contentBottom = getContentBottom();

        if (mouseX >= contentX && mouseX <= contentRight
                && mouseY >= contentY && mouseY <= contentBottom) {

            List<ClientModule> modules = getVisibleModules(
                    searchBox.getValue().trim().toLowerCase(Locale.ROOT)
            );

            int oldOffset = scrollOffset;

            scrollOffset -= (int) (scrollY * SCROLL_SPEED);
            clampScroll(modules);

            return oldOffset != scrollOffset || getMaximumScroll(modules) > 0;
        }

        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
        double mouseX = click.x();
        double mouseY = click.y();

        boolean handled = super.mouseClicked(click, doubled);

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

        for (int i = 0; i < CATEGORIES.length; i++) {
            int buttonY = panelY + 65 + i * 31;

            if (mouseX >= panelX + 10
                    && mouseX <= panelX + SIDEBAR_WIDTH - 10
                    && mouseY >= buttonY
                    && mouseY <= buttonY + 25) {

                selectedCategory = CATEGORIES[i];
                scrollOffset = 0;
                return true;
            }
        }

        int editorX = panelX + 10;
        int editorY = panelY + 65 + CATEGORIES.length * 31 + 10;

        if (mouseX >= editorX
                && mouseX <= editorX + SIDEBAR_WIDTH - 20
                && mouseY >= editorY
                && mouseY <= editorY + 25) {

            minecraft.setScreen(new HudEditorScreen());
            return true;
        }

        int sortX = panelX + PANEL_WIDTH - 145;
        int sortY = panelY + 58;

        if (mouseX >= sortX && mouseX <= sortX + 125
                && mouseY >= sortY && mouseY <= sortY + 22) {

            enabledModulesOnTop = !enabledModulesOnTop;
            return true;
        }

        int contentX = getContentX();
        int contentY = getContentY();

        if (mouseX < contentX
                || mouseX > panelX + PANEL_WIDTH - 12
                || mouseY < contentY
                || mouseY > getContentBottom()) {
            return false;
        }

        String search = searchBox.getValue()
                .trim()
                .toLowerCase(Locale.ROOT);

        List<ClientModule> visibleModules = getVisibleModules(search);

        for (int position = 0; position < visibleModules.size(); position++) {
            ClientModule module = visibleModules.get(position);

            int column = position % 2;
            int row = position / 2;

            int cardX = contentX + column * (CARD_WIDTH + HORIZONTAL_GAP);
            int cardY = contentY
                    + row * (CARD_HEIGHT + VERTICAL_GAP)
                    - scrollOffset;

            if (mouseX >= cardX + 12 && mouseX <= cardX + 82
                    && mouseY >= cardY + 55 && mouseY <= cardY + 78) {

                minecraft.setScreen(new ModuleSettingsScreen(module, this));
                return true;
            }

            if (mouseX >= cardX + CARD_WIDTH - 65
                    && mouseX <= cardX + CARD_WIDTH - 13
                    && mouseY >= cardY + 55
                    && mouseY <= cardY + 78) {

                module.toggle();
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
