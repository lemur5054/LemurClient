
package com.lemurclient.client.gui;

import com.lemurclient.client.config.ClientConfig;
import com.lemurclient.client.module.ClientModule;
import com.lemurclient.client.module.ModuleManager;
import com.lemurclient.client.module.impl.ArmorHudModule;
import com.lemurclient.client.module.impl.AutoReconnectModule;
import com.lemurclient.client.module.impl.ClockModule;
import com.lemurclient.client.module.impl.CompassModule;
import com.lemurclient.client.module.impl.CoordinatesModule;
import com.lemurclient.client.module.impl.FpsCounterModule;
import com.lemurclient.client.module.impl.SpeedModule;
import com.lemurclient.client.module.impl.ZoomModule;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class LemurClickGui extends Screen {

    private static final int MAX_PANEL_WIDTH = 600;
    private static final int MAX_PANEL_HEIGHT = 340;
    private static final int SIDEBAR_WIDTH = 125;
    private static final int SCROLL_AMOUNT = 28;

    private static final String[] CATEGORIES = {
            "All", "HUD", "Overlays", "Utility", "Player"
    };

    private static boolean enabledModulesOnTop = false;

    private final Screen parentScreen;

    private final Map<String, Float> hoverProgress = new HashMap<>();
    private final Map<String, Float> toggleProgress = new HashMap<>();

    private int panelX;
    private int panelY;
    private int panelWidth;
    private int panelHeight;

    private int cardWidth;
    private final int cardHeight = 76;
    private final int cardGapX = 8;
    private final int cardGapY = 6;

    private int scrollOffset;
    private int maxScrollOffset;

    private String selectedCategory = "All";
    private String lastSearch = "";
    private EditBox searchBox;

    public LemurClickGui() {
        this(null);
    }

    public LemurClickGui(Screen parentScreen) {
        super(Component.literal("Lemur Client"));
        this.parentScreen = parentScreen;
        ModuleManager.initialize();
    }

    @Override
    protected void init() {
        panelWidth = Math.min(MAX_PANEL_WIDTH, width - 24);
        panelHeight = Math.min(MAX_PANEL_HEIGHT, height - 24);

        panelX = (width - panelWidth) / 2;
        panelY = (height - panelHeight) / 2;

        int contentWidth = panelWidth - SIDEBAR_WIDTH - 36;
        cardWidth = (contentWidth - cardGapX * 2) / 3;

        searchBox = new EditBox(
                font,
                panelX + SIDEBAR_WIDTH + 16,
                panelY + 13,
                Math.max(100, panelWidth - SIDEBAR_WIDTH - 155),
                23,
                Component.literal("Search modules...")
        );

        searchBox.setMaxLength(64);
        searchBox.setHint(Component.literal("Search all modules..."));

        addRenderableWidget(searchBox);

        scrollOffset = 0;
        maxScrollOffset = 0;
        lastSearch = "";
    }

    private int contentX() {
        return panelX + SIDEBAR_WIDTH + 16;
    }

    private int contentY() {
        return panelY + 55;
    }

    private int contentRight() {
        return panelX + panelWidth - 10;
    }

    private int contentBottom() {
        return panelY + panelHeight - 35;
    }

    private int contentHeight() {
        return Math.max(0, contentBottom() - contentY());
    }

    private int sortX() {
        return panelX + panelWidth - 125;
    }

    private int sortY() {
        return panelY + 13;
    }

    private int cardX(int position) {
        return contentX() + (position % 3) * (cardWidth + cardGapX);
    }

    private int cardY(int position) {
        return contentY()
                + (position / 3) * (cardHeight + cardGapY)
                - scrollOffset;
    }

    private void updateScrollRange(int moduleCount) {
        int rows = (moduleCount + 2) / 3;

        int totalHeight = rows == 0
                ? 0
                : rows * cardHeight + (rows - 1) * cardGapY;

        maxScrollOffset = Math.max(
                0,
                totalHeight - contentHeight()
        );

        scrollOffset = Math.max(
                0,
                Math.min(scrollOffset, maxScrollOffset)
        );
    }

    private void resetScroll() {
        scrollOffset = 0;
        maxScrollOffset = 0;
    }

    private Item getModuleItem(ClientModule module) {
        String name = module.getName().toLowerCase(Locale.ROOT);

        if (name.contains("clock")) return Items.CLOCK;
        if (name.contains("compass")) return Items.COMPASS;
        if (name.contains("coordinates")) return Items.MAP;
        if (name.contains("fps")) return Items.REDSTONE;
        if (name.contains("ping")) return Items.REPEATER;
        if (name.contains("speed")) return Items.LEATHER_BOOTS;
        if (name.contains("status effects")) return Items.POTION;
        if (name.contains("armor")) return Items.IRON_CHESTPLATE;
        if (name.contains("map preview")) return Items.FILLED_MAP;
        if (name.contains("shulker")) return Items.SHULKER_BOX;
        if (name.contains("zoom")) return Items.SPYGLASS;
        if (name.contains("reconnect")) return Items.REPEATER;

        return Items.PAPER;
    }

    private boolean hasSettingsScreen(ClientModule module) {
        return module instanceof ClockModule
                || module instanceof CoordinatesModule
                || module instanceof FpsCounterModule
                || module instanceof ArmorHudModule
                || module instanceof CompassModule
                || module instanceof SpeedModule
                || module instanceof ZoomModule
                || module instanceof AutoReconnectModule;
    }

    private float animate(
            Map<String, Float> values,
            String key,
            float target
    ) {
        float current = values.computeIfAbsent(key, ignored -> target);
        current += (target - current) * 0.18f;

        if (Math.abs(target - current) < 0.005f) {
            current = target;
        }

        values.put(key, current);
        return current;
    }

    private int blend(int first, int second, float amount) {
        amount = Math.max(0.0f, Math.min(1.0f, amount));

        int a = (first >> 24) & 255;
        int r = (first >> 16) & 255;
        int g = (first >> 8) & 255;
        int b = first & 255;

        int a2 = (second >> 24) & 255;
        int r2 = (second >> 16) & 255;
        int g2 = (second >> 8) & 255;
        int b2 = second & 255;

        int resultA = Math.round(a + (a2 - a) * amount);
        int resultR = Math.round(r + (r2 - r) * amount);
        int resultG = Math.round(g + (g2 - g) * amount);
        int resultB = Math.round(b + (b2 - b) * amount);

        return (resultA << 24)
                | (resultR << 16)
                | (resultG << 8)
                | resultB;
    }

    private void drawRect(
            GuiGraphics graphics,
            int x,
            int y,
            int width,
            int height,
            int color
    ) {
        if (width <= 0 || height <= 0) {
            return;
        }

        graphics.fill(x, y, x + width, y + height, color);
    }

    private void drawOutline(
            GuiGraphics graphics,
            int x,
            int y,
            int width,
            int height,
            int borderColor,
            int innerColor
    ) {
        drawRect(graphics, x, y, width, height, borderColor);
        drawRect(
                graphics,
                x + 1,
                y + 1,
                width - 2,
                height - 2,
                innerColor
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
                0,
                0,
                width,
                height,
                0x66080B10
        );

        drawRect(
                graphics,
                panelX,
                panelY,
                panelWidth,
                panelHeight,
                0xFF454B56
        );

        drawRect(
                graphics,
                panelX + 1,
                panelY + 1,
                panelWidth - 2,
                panelHeight - 2,
                0xFF171B21
        );

        renderSidebar(graphics, mouseX, mouseY);
        renderModuleCards(graphics, mouseX, mouseY);
        renderHeader(graphics, mouseX, mouseY);
        renderFooter(graphics);

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void renderSidebar(
            GuiGraphics graphics,
            int mouseX,
            int mouseY
    ) {
        drawRect(
                graphics,
                panelX + 1,
                panelY + 1,
                SIDEBAR_WIDTH,
                panelHeight - 2,
                0xFF1D222A
        );

        graphics.fill(
                panelX + SIDEBAR_WIDTH,
                panelY + 1,
                panelX + SIDEBAR_WIDTH + 1,
                panelY + panelHeight - 1,
                0xFF303741
        );

        graphics.drawString(
                font,
                "LEMUR",
                panelX + 17,
                panelY + 19,
                0xFFFFFFFF
        );

        graphics.drawString(
                font,
                "CLIENT",
                panelX + 17,
                panelY + 31,
                0xFF9DA7B5
        );

        graphics.fill(
                panelX + 14,
                panelY + 53,
                panelX + SIDEBAR_WIDTH - 14,
                panelY + 54,
                0xFF343B46
        );

        graphics.drawString(
                font,
                "CATEGORIES",
                panelX + 15,
                panelY + 66,
                0xFF858F9E
        );

        for (int i = 0; i < CATEGORIES.length; i++) {
            int buttonY = panelY + 83 + i * 31;

            boolean selected = selectedCategory.equals(CATEGORIES[i]);

            boolean hovered = mouseX >= panelX + 9
                    && mouseX <= panelX + SIDEBAR_WIDTH - 9
                    && mouseY >= buttonY
                    && mouseY <= buttonY + 25;

            float hover = animate(
                    hoverProgress,
                    "category_" + CATEGORIES[i],
                    hovered ? 1.0f : 0.0f
            );

            if (selected) {
                drawRect(
                        graphics,
                        panelX + 9,
                        buttonY,
                        SIDEBAR_WIDTH - 18,
                        25,
                        blend(0xFF245B3B, 0xFF306D49, hover)
                );

                drawRect(
                        graphics,
                        panelX + 9,
                        buttonY + 5,
                        3,
                        15,
                        0xFF48D477
                );
            } else if (hover > 0.01f) {
                drawRect(
                        graphics,
                        panelX + 9,
                        buttonY,
                        SIDEBAR_WIDTH - 18,
                        25,
                        blend(0xFF1D222A, 0xFF303742, hover)
                );
            }

            graphics.drawString(
                    font,
                    CATEGORIES[i],
                    panelX + 20,
                    buttonY + 9,
                    selected ? 0xFFFFFFFF : 0xFFADB6C3
            );
        }
    }

    private void renderModuleCards(
            GuiGraphics graphics,
            int mouseX,
            int mouseY
    ) {
        String search = searchBox.getValue()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (!search.equals(lastSearch)) {
            lastSearch = search;
            resetScroll();
        }

        List<ClientModule> visibleModules = getVisibleModules(search);
        updateScrollRange(visibleModules.size());

        graphics.enableScissor(
                contentX(),
                contentY(),
                contentRight(),
                contentBottom()
        );

        for (int position = 0; position < visibleModules.size(); position++) {
            ClientModule module = visibleModules.get(position);

            int x = cardX(position);
            int y = cardY(position);

            if (y + cardHeight < contentY()
                    || y > contentBottom()) {
                continue;
            }

            boolean locked = !module.isToggleable();

            boolean hovered = mouseX >= x
                    && mouseX <= x + cardWidth
                    && mouseY >= y
                    && mouseY <= y + cardHeight
                    && mouseY >= contentY()
                    && mouseY <= contentBottom();

            String key = module.getName();

            float hover = animate(
                    hoverProgress,
                    "card_" + key,
                    hovered && !locked ? 1.0f : 0.0f
            );

            float enabled = animate(
                    toggleProgress,
                    key,
                    module.isEnabled() ? 1.0f : 0.0f
            );

            int background = blend(
                    0xFF242A33,
                    0xFF202D27,
                    enabled
            );

            background = blend(
                    background,
                    0xFF303A47,
                    hover * 0.55f
            );

            int outline = blend(
                    0xFF353E49,
                    0xFF347C50,
                    enabled
            );

            outline = blend(
                    outline,
                    0xFF758397,
                    hover * 0.55f
            );

            if (locked) {
                background = 0xFF202329;
                outline = 0xFF41464F;
            }

            drawOutline(
                    graphics,
                    x,
                    y,
                    cardWidth,
                    cardHeight,
                    outline,
                    background
            );

            graphics.pose().pushMatrix();
            graphics.pose().translate(x + 8, y + 7);
            graphics.pose().scale(1.5f, 1.5f);
            graphics.renderItem(
                    new ItemStack(getModuleItem(module)),
                    0,
                    0
            );
            graphics.pose().popMatrix();

            renderModuleName(graphics, module, x, y);
            renderModuleToggle(graphics, module, x, y, enabled);

            renderSettingsButton(
                    graphics,
                    module,
                    x,
                    y,
                    mouseX,
                    mouseY
            );
        }

        if (visibleModules.isEmpty()) {
            graphics.drawString(
                    font,
                    search.isEmpty()
                            ? "No modules in this category."
                            : "No modules found.",
                    contentX(),
                    contentY() + 12,
                    0xFF9DA6B3
            );
        }

        graphics.disableScissor();

        renderScrollbar(graphics);
    }

    private void renderScrollbar(GuiGraphics graphics) {
        if (maxScrollOffset <= 0) {
            return;
        }

        int trackX = panelX + panelWidth - 7;
        int trackY = contentY();
        int trackHeight = contentHeight();

        int thumbHeight = Math.max(
                22,
                (int) ((float) trackHeight * trackHeight
                        / (trackHeight + maxScrollOffset))
        );

        int thumbTravel = trackHeight - thumbHeight;

        int thumbY = trackY + (int) (
                thumbTravel
                        * ((float) scrollOffset / maxScrollOffset)
        );

        drawRect(
                graphics,
                trackX,
                trackY,
                3,
                trackHeight,
                0xFF303741
        );

        drawRect(
                graphics,
                trackX,
                thumbY,
                3,
                thumbHeight,
                0xFF48D477
        );
    }

    private void renderModuleName(
            GuiGraphics graphics,
            ClientModule module,
            int x,
            int y
    ) {
        String name = module.getName();
        int textX = x + 44;
        int availableWidth = cardWidth - 52;
        int textColor = module.isToggleable()
                ? 0xFFF5F7FA
                : 0xFF858B95;

        String firstLine = name;
        String secondLine = null;

        if (font.width(name) > availableWidth) {
            int split = -1;

            for (int i = name.length() - 1; i > 0; i--) {
                if (name.charAt(i) == ' '
                        && font.width(name.substring(0, i)) <= availableWidth) {
                    split = i;
                    break;
                }
            }

            if (split > 0) {
                firstLine = name.substring(0, split);
                secondLine = name.substring(split + 1);
            } else {
                firstLine = font.plainSubstrByWidth(name, availableWidth);
            }
        }

        if (secondLine != null
                && font.width(secondLine) > availableWidth) {
            secondLine = font.plainSubstrByWidth(
                    secondLine,
                    availableWidth
            );
        }

        if (secondLine == null) {
            graphics.drawString(
                    font,
                    firstLine,
                    textX,
                    y + 17,
                    textColor
            );
        } else {
            graphics.drawString(
                    font,
                    firstLine,
                    textX,
                    y + 10,
                    textColor
            );

            graphics.drawString(
                    font,
                    secondLine,
                    textX,
                    y + 22,
                    textColor
            );
        }
    }

    private void renderModuleToggle(
            GuiGraphics graphics,
            ClientModule module,
            int x,
            int y,
            float enabled
    ) {
        int toggleX = x + 11;
        int toggleY = y + 51;

        if (!module.isToggleable()) {
            drawRect(
                    graphics,
                    toggleX,
                    toggleY,
                    48,
                    18,
                    0xFF343941
            );

            drawRect(
                    graphics,
                    toggleX + 18,
                    toggleY + 3,
                    12,
                    12,
                    0xFF858B95
            );

            graphics.drawString(
                    font,
                    "LOCK",
                    toggleX + 53,
                    toggleY + 5,
                    0xFF858B95
            );

            return;
        }

        int trackColor = blend(
                0xFF414956,
                0xFF279B55,
                enabled
        );

        drawRect(
                graphics,
                toggleX,
                toggleY,
                48,
                18,
                trackColor
        );

        int knobX = toggleX + 3 + Math.round(enabled * 30);

        drawRect(
                graphics,
                knobX,
                toggleY + 3,
                12,
                12,
                0xFFFFFFFF
        );

        graphics.drawString(
                font,
                module.isEnabled() ? "ON" : "OFF",
                module.isEnabled() ? toggleX + 8 : toggleX + 20,
                toggleY + 5,
                0xFFFFFFFF
        );
    }

    private void renderSettingsButton(
            GuiGraphics graphics,
            ClientModule module,
            int x,
            int y,
            int mouseX,
            int mouseY
    ) {
        int buttonX = x + cardWidth - 28;
        int buttonY = y + 49;

        boolean available = hasSettingsScreen(module);

        boolean hovered = available
                && mouseX >= buttonX
                && mouseX <= buttonX + 21
                && mouseY >= buttonY
                && mouseY <= buttonY + 20
                && mouseY >= contentY()
                && mouseY <= contentBottom();

        float hover = animate(
                hoverProgress,
                "settings_" + module.getName(),
                hovered ? 1.0f : 0.0f
        );

        int borderColor = available
                ? blend(0xFF46515F, 0xFF8290A3, hover)
                : 0xFF303640;

        int backgroundColor = available
                ? blend(0xFF303844, 0xFF465365, hover)
                : 0xFF20252C;

        int iconColor = available
                ? 0xFFE0E5EC
                : 0xFF626B78;

        drawOutline(
                graphics,
                buttonX,
                buttonY,
                21,
                20,
                borderColor,
                backgroundColor
        );

        graphics.drawCenteredString(
                font,
                "⚙",
                buttonX + 10,
                buttonY + 6,
                iconColor
        );
    }

    private void renderHeader(
            GuiGraphics graphics,
            int mouseX,
            int mouseY
    ) {
        boolean hovered = mouseX >= sortX()
                && mouseX <= sortX() + 109
                && mouseY >= sortY()
                && mouseY <= sortY() + 23;

        float hover = animate(
                hoverProgress,
                "sort",
                hovered ? 1.0f : 0.0f
        );

        drawOutline(
                graphics,
                sortX(),
                sortY(),
                109,
                23,
                blend(0xFF414955, 0xFF697789, hover),
                blend(0xFF242A33, 0xFF343E4B, hover)
        );

        graphics.drawString(
                font,
                enabledModulesOnTop ? "SORT: ON TOP" : "SORT: A-Z",
                sortX() + 9,
                sortY() + 8,
                0xFFE0E5EC
        );
    }

    private void renderFooter(GuiGraphics graphics) {
        int footerY = panelY + panelHeight - 25;

        drawRect(
                graphics,
                panelX + SIDEBAR_WIDTH + 1,
                footerY,
                panelWidth - SIDEBAR_WIDTH - 2,
                1,
                0xFF303741
        );

        drawRect(
                graphics,
                panelX + 15,
                footerY + 10,
                6,
                6,
                0xFF42D477
        );

        graphics.drawString(
                font,
                "Lemur Client v1.0.0",
                panelX + 28,
                footerY + 9,
                0xFFADB7C4
        );

        graphics.drawString(
                font,
                "Ready to play",
                panelX + panelWidth - 91,
                footerY + 9,
                0xFF929DAA
        );
    }

    private List<ClientModule> getVisibleModules(String search) {
        return ModuleManager.getModules().stream()
                .filter(module -> {
                    boolean categoryMatches =
                            !search.isEmpty()
                                    || selectedCategory.equals("All")
                                    || module.getCategory()
                                    .getDisplayName()
                                    .equals(selectedCategory);

                    boolean searchMatches =
                            search.isEmpty()
                                    || module.getName()
                                    .toLowerCase(Locale.ROOT)
                                    .contains(search)
                                    || module.getDescription()
                                    .toLowerCase(Locale.ROOT)
                                    .contains(search)
                                    || module.getCategory()
                                    .getDisplayName()
                                    .toLowerCase(Locale.ROOT)
                                    .contains(search);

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

    private Screen createSettingsScreen(ClientModule module) {
        if (module instanceof ClockModule clock) {
            return new ClockSettingsScreen(clock, this);
        }

        if (module instanceof CoordinatesModule coordinates) {
            return new CoordinatesSettingsScreen(coordinates, this);
        }

        if (module instanceof FpsCounterModule fps) {
            return new FpsSettingsScreen(fps, this);
        }

        if (module instanceof ArmorHudModule armor) {
            return new ArmorSettingsScreen(armor, this);
        }

        if (module instanceof CompassModule compass) {
            return new CompassSettingsScreen(compass, this);
        }

        if (module instanceof SpeedModule speed) {
            return new SpeedSettingsScreen(speed, this);
        }

        if (module instanceof ZoomModule
                || module instanceof AutoReconnectModule) {
            return new HudModuleSettingsScreen(module, this);
        }

        return null;
    }

    @Override
    public boolean mouseClicked(
            MouseButtonEvent click,
            boolean doubled
    ) {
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
            int buttonY = panelY + 83 + i * 31;

            if (mouseX >= panelX + 9
                    && mouseX <= panelX + SIDEBAR_WIDTH - 9
                    && mouseY >= buttonY
                    && mouseY <= buttonY + 25) {

                selectedCategory = CATEGORIES[i];
                resetScroll();
                return true;
            }
        }

        if (mouseX >= sortX()
                && mouseX <= sortX() + 109
                && mouseY >= sortY()
                && mouseY <= sortY() + 23) {

            enabledModulesOnTop = !enabledModulesOnTop;
            resetScroll();
            return true;
        }

        if (mouseX < contentX()
                || mouseX > contentRight()
                || mouseY < contentY()
                || mouseY > contentBottom()) {
            return false;
        }

        String search = searchBox.getValue()
                .trim()
                .toLowerCase(Locale.ROOT);

        List<ClientModule> visibleModules = getVisibleModules(search);
        updateScrollRange(visibleModules.size());

        for (int position = 0; position < visibleModules.size(); position++) {
            ClientModule module = visibleModules.get(position);

            int x = cardX(position);
            int y = cardY(position);

            if (y + cardHeight < contentY()
                    || y > contentBottom()) {
                continue;
            }

            if (mouseX < x || mouseX > x + cardWidth
                    || mouseY < y || mouseY > y + cardHeight) {
                continue;
            }

            if (!module.isToggleable()) {
                return true;
            }

            int settingsX = x + cardWidth - 28;
            int settingsY = y + 49;

            if (mouseX >= settingsX
                    && mouseX <= settingsX + 21
                    && mouseY >= settingsY
                    && mouseY <= settingsY + 20) {

                if (!hasSettingsScreen(module)) {
                    return true;
                }

                Screen settingsScreen = createSettingsScreen(module);

                if (settingsScreen != null) {
                    minecraft.setScreen(settingsScreen);
                }

                return true;
            }

            module.toggle();
            ClientConfig.save();
            return true;
        }

        return false;
    }

    @Override
    public boolean mouseScrolled(
            double mouseX,
            double mouseY,
            double scrollX,
            double scrollY
    ) {
        if (mouseX >= contentX()
                && mouseX <= contentRight()
                && mouseY >= contentY()
                && mouseY <= contentBottom()) {

            String search = searchBox.getValue()
                    .trim()
                    .toLowerCase(Locale.ROOT);

            List<ClientModule> visibleModules = getVisibleModules(search);
            updateScrollRange(visibleModules.size());

            if (maxScrollOffset > 0 && scrollY != 0) {
                scrollOffset -= (int) Math.round(
                        scrollY * SCROLL_AMOUNT
                );

                scrollOffset = Math.max(
                        0,
                        Math.min(scrollOffset, maxScrollOffset)
                );
            }

            return true;
        }

        return super.mouseScrolled(
                mouseX,
                mouseY,
                scrollX,
                scrollY
        );
    }

    @Override
    public void onClose() {
        if (minecraft != null) {
            minecraft.setScreen(parentScreen);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
