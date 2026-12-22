
package com.lemurclient.client.gui;

import com.lemurclient.client.config.ClientConfig;
import com.lemurclient.client.hud.HudAnchor;
import com.lemurclient.client.hud.HudElement;
import com.lemurclient.client.hud.HudElementConfig;
import com.lemurclient.client.hud.HudManager;
import com.lemurclient.client.module.ClientModule;
import com.lemurclient.client.module.impl.ArmorHudModule;
import com.lemurclient.client.module.impl.ClockModule;
import com.lemurclient.client.module.impl.CompassModule;
import com.lemurclient.client.module.impl.CoordinatesModule;
import com.lemurclient.client.module.impl.FpsCounterModule;
import com.lemurclient.client.module.impl.StatusEffectsModule;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ModuleSettingsScreen extends Screen {

    private static final int PANEL_WIDTH = 600;
    private static final int PANEL_HEIGHT = 340;
    private static final int COLUMN_WIDTH = 250;

    private static final int ELEMENT_GAP = 5;
    private static final int SCREEN_MARGIN = 5;
    private static final int POSITION_STEP = 4;

    private static final int[] PANEL_COLORS = {
            0xFF171B21,
            0xFF242A33,
            0xFF303741,
            0xFF414955,
            0xFF48D477
    };

    private static final HudAnchor[] POSITIONS = {
            HudAnchor.HOTBAR_LEFT,
            HudAnchor.HOTBAR_RIGHT,
            HudAnchor.TOP_LEFT,
            HudAnchor.TOP_CENTER,
            HudAnchor.TOP_RIGHT,
            HudAnchor.BOTTOM_LEFT,
            HudAnchor.BOTTOM_RIGHT
    };

    private static final String[] POSITION_NAMES = {
            "Hotbar Left",
            "Hotbar Right",
            "Top Left",
            "Top Center",
            "Top Right",
            "Bottom Left",
            "Bottom Right"
    };

    private final ClientModule module;
    private final Screen parent;
    private final HudElement element;

    private final Map<String, Float> toggleProgress = new HashMap<>();

    private boolean draggingScale;
    private boolean draggingWarningThreshold;
    private boolean draggingWarningBobIntensity;

    public ModuleSettingsScreen(ClientModule module, Screen parent) {
        super(Component.literal(module.getName() + " Settings"));

        this.module = module;
        this.parent = parent;

        this.element = HudManager.getElements().stream()
                .filter(existing -> existing.getModule() == module)
                .findFirst()
                .orElse(null);
    }

    private boolean isArmorHud() {
        return module instanceof ArmorHudModule;
    }

    private ArmorHudModule getArmorModule() {
        return isArmorHud() ? (ArmorHudModule) module : null;
    }

    private int panelX() {
        return (width - PANEL_WIDTH) / 2;
    }

    private int panelY() {
        return (height - PANEL_HEIGHT) / 2;
    }

    private int leftX() {
        return panelX() + 24;
    }

    private int rightX() {
        return panelX() + 326;
    }

    private int sliderY() {
        return panelY() + 115;
    }

    private int sliderWidth() {
        return COLUMN_WIDTH;
    }

    private int presetY() {
        return panelY() + (isArmorHud() ? 267 : 225);
    }

    private int configureY() {
        return panelY() + 45;
    }

    private int optionsY() {
        return panelY() + 80;
    }

    private int displayModeY() {
        return panelY() + 145;
    }

    private int backgroundY() {
        return panelY() + 180;
    }

    private int previewY() {
        return panelY() + (isArmorHud() ? 218 : 180);
    }

    private int controlX() {
        return leftX() + 180;
    }

    private int warningThresholdY() {
        return panelY() + (isArmorHud() ? 165 : 137);
    }

    private int warningBobIntensityY() {
        return panelY() + 195;
    }

    private boolean hasOptions() {
        return module instanceof ClockModule
                || module instanceof CoordinatesModule
                || module instanceof FpsCounterModule;
    }

    private float animateToggle(String key, float target) {
        float current = toggleProgress.computeIfAbsent(
                key,
                ignored -> target
        );

        current += (target - current) * 0.18f;

        if (Math.abs(target - current) < 0.005f) {
            current = target;
        }

        toggleProgress.put(key, current);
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

    private void openOptions() {
        if (module instanceof ClockModule clock) {
            minecraft.setScreen(new ClockSettingsScreen(clock, this));
        } else if (module instanceof CoordinatesModule coordinates) {
            minecraft.setScreen(new CoordinatesSettingsScreen(coordinates, this));
        } else if (module instanceof FpsCounterModule fps) {
            minecraft.setScreen(new FpsSettingsScreen(fps, this));
        }
    }

    private String getOptionsLabel() {
        if (module instanceof ClockModule) return "CLOCK OPTIONS";
        if (module instanceof CoordinatesModule) return "COORDINATE OPTIONS";
        if (module instanceof FpsCounterModule) return "FPS OPTIONS";
        return "OPTIONS";
    }

    private Item getModuleItem() {
        String name = module.getName().toLowerCase(Locale.ROOT);

        if (name.contains("clock")) return Items.CLOCK;
        if (name.contains("compass")) return Items.COMPASS;
        if (name.contains("coordinates")) return Items.MAP;
        if (name.contains("fps")) return Items.REDSTONE;
        if (name.contains("speed")) return Items.LEATHER_BOOTS;
        if (name.contains("status effects")) return Items.POTION;
        if (name.contains("armor")) return Items.IRON_CHESTPLATE;
        if (name.contains("map preview")) return Items.FILLED_MAP;
        if (name.contains("shulker")) return Items.SHULKER_BOX;

        return Items.PAPER;
    }

    private record Placement(int x, int y, int width, int height) {
    }

    private boolean overlaps(Placement first, Placement second) {
        return !(first.x() + first.width() + ELEMENT_GAP <= second.x()
                || second.x() + second.width() + ELEMENT_GAP <= first.x()
                || first.y() + first.height() + ELEMENT_GAP <= second.y()
                || second.y() + second.height() + ELEMENT_GAP <= first.y());
    }

    private Placement getElementPlacement(HudElement hud) {
        int screenWidth = minecraft.getWindow().getGuiScaledWidth();
        int screenHeight = minecraft.getWindow().getGuiScaledHeight();

        return new Placement(
                hud.getRenderX(screenWidth),
                hud.getRenderY(screenHeight),
                Math.max(1, hud.getScaledWidth()),
                Math.max(1, hud.getScaledHeight())
        );
    }

    private List<Placement> getOccupiedPlacements() {
        List<Placement> occupied = new ArrayList<>();

        for (HudElement hud : HudManager.getElements()) {
            if (hud == element || !hud.getModule().isEnabled()) {
                continue;
            }

            occupied.add(getElementPlacement(hud));
        }

        return occupied;
    }

    private Placement findNearestAvailablePosition(Placement desired) {
        List<Placement> occupied = getOccupiedPlacements();

        int screenWidth = minecraft.getWindow().getGuiScaledWidth();
        int screenHeight = minecraft.getWindow().getGuiScaledHeight();

        int maxX = Math.max(
                SCREEN_MARGIN,
                screenWidth - SCREEN_MARGIN - desired.width()
        );

        int maxY = Math.max(
                SCREEN_MARGIN,
                screenHeight - SCREEN_MARGIN - desired.height()
        );

        int preferredX = Math.max(
                SCREEN_MARGIN,
                Math.min(maxX, desired.x())
        );

        int preferredY = Math.max(
                SCREEN_MARGIN,
                Math.min(maxY, desired.y())
        );

        Placement preferred = new Placement(
                preferredX,
                preferredY,
                desired.width(),
                desired.height()
        );

        boolean preferredOccupied = false;

        for (Placement existing : occupied) {
            if (overlaps(preferred, existing)) {
                preferredOccupied = true;
                break;
            }
        }

        if (!preferredOccupied) {
            return preferred;
        }

        Placement best = null;
        long bestDistance = Long.MAX_VALUE;

        for (int y = SCREEN_MARGIN; y <= maxY; y += POSITION_STEP) {
            for (int x = SCREEN_MARGIN; x <= maxX; x += POSITION_STEP) {
                Placement candidate = new Placement(
                        x,
                        y,
                        desired.width(),
                        desired.height()
                );

                boolean blocked = false;

                for (Placement existing : occupied) {
                    if (overlaps(candidate, existing)) {
                        blocked = true;
                        break;
                    }
                }

                if (blocked) {
                    continue;
                }

                long dx = (long) x - preferredX;
                long dy = (long) y - preferredY;
                long distance = dx * dx + dy * dy;

                if (distance < bestDistance) {
                    bestDistance = distance;
                    best = candidate;
                }
            }
        }

        return best != null ? best : preferred;
    }

    private void resolveElementPosition() {
        if (element == null || minecraft == null || isArmorHud()) {
            return;
        }

        Placement desired = getElementPlacement(element);
        Placement available = findNearestAvailablePosition(desired);

        if (available.x() != desired.x() || available.y() != desired.y()) {
            element.getConfig().setAnchor(HudAnchor.TOP_LEFT);
            element.getConfig().setOffsetX(available.x());
            element.getConfig().setOffsetY(available.y());
        }
    }

    private void updateScale(double mouseX) {
        if (element == null) return;

        double progress = Math.max(0.0, Math.min(
                1.0,
                (mouseX - leftX()) / sliderWidth()
        ));

        element.getConfig().setScale((float) (0.5 + progress * 2.5));
    }

    private void updateWarningThreshold(double mouseX) {
        ArmorHudModule armor = getArmorModule();

        if (armor == null) {
            return;
        }

        double progress = Math.max(0.0, Math.min(
                1.0,
                (mouseX - rightX()) / COLUMN_WIDTH
        ));

        armor.setWarningThreshold(1 + (int) Math.round(progress * 99));
    }

    private void updateWarningBobIntensity(double mouseX) {
        ArmorHudModule armor = getArmorModule();

        if (armor == null) {
            return;
        }

        double progress = Math.max(0.0, Math.min(
                1.0,
                (mouseX - rightX()) / COLUMN_WIDTH
        ));

        armor.setWarningBobIntensity((int) Math.round(progress * 6));
    }

    private void cycleDurabilityDisplay() {
        ArmorHudModule armor = getArmorModule();

        if (armor == null) {
            return;
        }

        ArmorHudModule.DurabilityDisplay[] modes =
                ArmorHudModule.DurabilityDisplay.values();

        int next = (armor.getDurabilityDisplay().ordinal() + 1) % modes.length;

        armor.setDurabilityDisplay(modes[next]);
        ClientConfig.save();
    }

    private void cycleArmorStyle() {
        ArmorHudModule armor = getArmorModule();

        if (armor == null) return;

        ArmorHudModule.Style[] styles = ArmorHudModule.Style.values();
        int next = (armor.getStyle().ordinal() + 1) % styles.length;

        armor.setStyle(styles[next]);
        ClientConfig.save();
    }

    private void cycleArmorVisibility() {
        ArmorHudModule armor = getArmorModule();

        if (armor == null) return;

        ArmorHudModule.WidgetShown[] modes =
                ArmorHudModule.WidgetShown.values();

        int next = (armor.getWidgetShown().ordinal() + 1) % modes.length;

        armor.setWidgetShown(modes[next]);
        ClientConfig.save();
    }

    private void resetSettings() {
        module.setEnabled(false);

        if (element != null) {
            element.getConfig().reset();

            if (module instanceof CompassModule) {
                element.getConfig().setAnchor(HudAnchor.TOP_CENTER);
                element.getConfig().setOffsetX(0);
                element.getConfig().setOffsetY(8);
            }

            if (module instanceof StatusEffectsModule) {
                element.getConfig().setDisplayMode(
                        HudElementConfig.DisplayMode.SINGLE_LINE
                );
            }

            if (isArmorHud()) {
                element.getConfig().setAnchor(HudAnchor.HOTBAR_LEFT);
                element.getConfig().setOffsetX(0);
                element.getConfig().setOffsetY(0);
                element.getConfig().setDisplayMode(
                        HudElementConfig.DisplayMode.SINGLE_LINE
                );

                getArmorModule().resetOptions();
            } else {
                resolveElementPosition();
            }
        }

        if (module instanceof ClockModule clock) {
            clock.setShowRealTime(true);
            clock.setShowMinecraftTime(true);
            clock.setShowVillagerStatus(true);
            clock.setUse24HourTime(true);
        }

        if (module instanceof CoordinatesModule coordinates) {
            coordinates.resetOptions();
        }

        if (module instanceof FpsCounterModule fps) {
            fps.resetOptions();
        }

        ClientConfig.save();
        draggingScale = false;
        draggingWarningThreshold = false;
        draggingWarningBobIntensity = false;
    }

    private void toggleDisplayMode() {
        if (element == null) return;

        element.getConfig().setDisplayMode(
                element.getConfig().isSingleLine()
                        ? HudElementConfig.DisplayMode.MULTI_LINE
                        : HudElementConfig.DisplayMode.SINGLE_LINE
        );

        if (!isArmorHud()) {
            resolveElementPosition();
        }

        ClientConfig.save();
    }

    private void drawPanel(
            GuiGraphics graphics,
            int x,
            int y,
            int panelWidth,
            int panelHeight
    ) {
        graphics.fill(x, y, x + panelWidth, y + panelHeight, PANEL_COLORS[1]);
        graphics.renderOutline(x, y, panelWidth, panelHeight, PANEL_COLORS[2]);
    }

    private void drawButton(
            GuiGraphics graphics,
            String label,
            int x,
            int y,
            int buttonWidth,
            int buttonHeight,
            boolean selected,
            boolean hovered
    ) {
        int background = selected ? 0xFF245B3B : 0xFF242A33;
        int border = selected ? 0xFF48D477 : 0xFF414955;

        if (hovered) {
            background = selected ? 0xFF306D49 : 0xFF303A47;
            border = selected ? 0xFF65E58D : 0xFF758397;
        }

        graphics.fill(x, y, x + buttonWidth, y + buttonHeight, background);
        graphics.renderOutline(x, y, buttonWidth, buttonHeight, border);

        graphics.drawCenteredString(
                font,
                label,
                x + buttonWidth / 2,
                y + (buttonHeight - 8) / 2,
                0xFFF5F7FA
        );
    }

    private void drawResetButton(
            GuiGraphics graphics,
            int x,
            int y,
            int buttonWidth,
            int buttonHeight,
            boolean hovered
    ) {
        int background = hovered ? 0xFF9F3038 : 0xFF76262D;
        int border = hovered ? 0xFFFF737B : 0xFFB9434C;

        graphics.fill(x, y, x + buttonWidth, y + buttonHeight, background);
        graphics.renderOutline(x, y, buttonWidth, buttonHeight, border);

        graphics.drawCenteredString(
                font,
                "RESET SETTINGS",
                x + buttonWidth / 2,
                y + (buttonHeight - 8) / 2,
                0xFFFFFFFF
        );
    }

    private void renderSwitch(
            GuiGraphics graphics,
            int x,
            int y,
            boolean enabled,
            String animationKey
    ) {
        float progress = animateToggle(
                animationKey,
                enabled ? 1.0f : 0.0f
        );

        int trackColor = blend(0xFF414956, 0xFF279B55, progress);

        graphics.fill(x, y, x + 48, y + 18, trackColor);

        int knobX = x + 3 + Math.round(progress * 30);

        graphics.fill(knobX, y + 3, knobX + 12, y + 15, 0xFFFFFFFF);

        graphics.drawCenteredString(
                font,
                enabled ? "ON" : "OFF",
                x + (enabled ? 9 : 35),
                y + 5,
                0xFFFFFFFF
        );
    }

    private void renderToggle(
            GuiGraphics graphics,
            String label,
            int y,
            boolean enabled,
            String animationKey
    ) {
        graphics.drawString(font, label, leftX(), y + 8, 0xFFE5EAF0);

        renderSwitch(graphics, controlX(), y + 3, enabled, animationKey);
    }

    private void renderSlider(
            GuiGraphics graphics,
            int x,
            int y,
            int sliderWidth,
            int value,
            int maximum
    ) {
        int knobX = x + Math.round(
                (value / (float) maximum) * sliderWidth
        );

        graphics.fill(
                x,
                y,
                x + sliderWidth,
                y + 5,
                0xFF414955
        );

        graphics.fill(
                x,
                y,
                knobX,
                y + 5,
                0xFF279B55
        );

        graphics.fill(
                knobX - 4,
                y - 4,
                knobX + 5,
                y + 9,
                0xFFFFFFFF
        );
    }

    private void renderPositionPresets(
            GuiGraphics graphics,
            int mouseX,
            int mouseY
    ) {
        int x = leftX();
        int y = presetY();

        graphics.drawString(font, "PRESET POSITION", x, y - 17, 0xFF9DA7B5);

        boolean hovered = mouseX >= x
                && mouseX <= x + COLUMN_WIDTH
                && mouseY >= y
                && mouseY <= y + 25;

        drawButton(
                graphics,
                POSITION_NAMES[getSelectedPosition()],
                x,
                y,
                COLUMN_WIDTH,
                25,
                false,
                hovered
        );
    }

    private void renderArmorControls(
            GuiGraphics graphics,
            int mouseX,
            int mouseY
    ) {
        ArmorHudModule armor = getArmorModule();

        if (armor == null) {
            return;
        }

        int styleY = panelY() + 45;
        int visibilityY = panelY() + 73;
        int durabilityY = panelY() + 101;
        int warningY = panelY() + 133;
        int thresholdY = warningThresholdY();
        int bobY = warningBobIntensityY();

        String styleName = switch (armor.getStyle()) {
            case HOTBAR -> "HOTBAR";
            case ROUNDED_CORNERS -> "ROUNDED CORNERS";
            case ROUNDED -> "ROUNDED";
            case NONE -> "NONE";
        };

        String visibilityName = switch (armor.getWidgetShown()) {
            case ALWAYS -> "ALWAYS";
            case IF_ANY_PRESENT -> "ANY PRESENT";
            case NOT_EMPTY -> "NOT EMPTY";
            case DAMAGED_PIECES -> "DAMAGED PIECES";
        };

        String durabilityName = switch (armor.getDurabilityDisplay()) {
            case BAR -> "BAR";
            case NUMERIC -> "NUMERIC";
            case PERCENTAGE -> "PERCENTAGE";
        };

        drawButton(
                graphics,
                "STYLE: " + styleName,
                rightX(),
                styleY,
                COLUMN_WIDTH,
                24,
                false,
                mouseX >= rightX()
                        && mouseX <= rightX() + COLUMN_WIDTH
                        && mouseY >= styleY
                        && mouseY <= styleY + 24
        );

        drawButton(
                graphics,
                "SHOW: " + visibilityName,
                rightX(),
                visibilityY,
                COLUMN_WIDTH,
                24,
                false,
                mouseX >= rightX()
                        && mouseX <= rightX() + COLUMN_WIDTH
                        && mouseY >= visibilityY
                        && mouseY <= visibilityY + 24
        );

        drawButton(
                graphics,
                "DURABILITY: " + durabilityName,
                rightX(),
                durabilityY,
                COLUMN_WIDTH,
                24,
                false,
                mouseX >= rightX()
                        && mouseX <= rightX() + COLUMN_WIDTH
                        && mouseY >= durabilityY
                        && mouseY <= durabilityY + 24
        );

        graphics.drawString(
                font,
                "LOW DURABILITY WARNING",
                rightX(),
                warningY + 5,
                0xFFE5EAF0
        );

        renderSwitch(
                graphics,
                rightX() + COLUMN_WIDTH - 48,
                warningY,
                armor.isWarningEnabled(),
                "armor_warning"
        );

        graphics.drawString(
                font,
                "WARNING THRESHOLD",
                rightX(),
                thresholdY - 13,
                0xFF9DA7B5
        );

        graphics.drawString(
                font,
                armor.getWarningThreshold() + "%",
                rightX() + COLUMN_WIDTH - 32,
                thresholdY - 13,
                0xFFE5EAF0
        );

        renderSlider(
                graphics,
                rightX(),
                thresholdY,
                COLUMN_WIDTH,
                armor.getWarningThreshold() - 1,
                99
        );

        graphics.drawString(
                font,
                "WARNING ANIMATION",
                rightX(),
                bobY - 13,
                0xFF9DA7B5
        );

        graphics.drawString(
                font,
                String.valueOf(armor.getWarningBobIntensity()),
                rightX() + COLUMN_WIDTH - 10,
                bobY - 13,
                0xFFE5EAF0
        );

        renderSlider(
                graphics,
                rightX(),
                bobY,
                COLUMN_WIDTH,
                armor.getWarningBobIntensity(),
                6
        );
    }

    private void renderPreview(
            GuiGraphics graphics,
            int mouseX,
            int mouseY
    ) {
        int previewX = rightX();
        int previewY = previewY();
        int previewWidth = COLUMN_WIDTH;
        int previewHeight = isArmorHud() ? 65 : 115;

        graphics.drawString(font, "HUD PREVIEW", previewX, previewY - 15, 0xFF9DA7B5);

        drawPanel(graphics, previewX, previewY, previewWidth, previewHeight);

        if (element == null) {
            graphics.drawCenteredString(
                    font,
                    "No HUD element",
                    previewX + previewWidth / 2,
                    previewY + previewHeight / 2,
                    0xFF929DAA
            );
            return;
        }

        int originalWidth = element.getWidth();
        int originalHeight = element.getHeight();

        if (originalWidth <= 0 || originalHeight <= 0) return;

        float scale = element.getConfig().getScale();

        float fitScale = Math.min(
                (float) (previewWidth - 20) / originalWidth,
                (float) (previewHeight - 20) / originalHeight
        );

        float displayScale = Math.min(scale, fitScale);

        int displayWidth = Math.round(originalWidth * displayScale);
        int displayHeight = Math.round(originalHeight * displayScale);

        int displayX = previewX + (previewWidth - displayWidth) / 2;
        int displayY = previewY + (previewHeight - displayHeight) / 2;

        graphics.pose().pushMatrix();
        graphics.pose().translate(displayX, displayY);
        graphics.pose().scale(displayScale, displayScale);

        if (element.getConfig().hasBackground()) {
            graphics.fill(-2, -2, originalWidth + 2, originalHeight + 2, 0x80000000);
        }

        element.renderPreview(graphics);
        graphics.pose().popMatrix();
    }

    private void renderSizeSlider(GuiGraphics graphics) {
        float scale = element.getConfig().getScale();
        int percentage = Math.round(scale * 100);

        graphics.drawString(font, "SIZE", leftX(), sliderY() - 20, 0xFF9DA7B5);
        graphics.drawString(
                font,
                percentage + "%",
                leftX() + sliderWidth() - 35,
                sliderY() - 20,
                0xFFE5EAF0
        );

        renderSlider(
                graphics,
                leftX(),
                sliderY(),
                sliderWidth(),
                Math.round((scale - 0.5f) * 100),
                250
        );
    }

    private void renderOptionsButton(
            GuiGraphics graphics,
            int mouseX,
            int mouseY
    ) {
        boolean hovered = mouseX >= rightX()
                && mouseX <= rightX() + COLUMN_WIDTH
                && mouseY >= optionsY()
                && mouseY <= optionsY() + 27;

        drawButton(
                graphics,
                getOptionsLabel(),
                rightX(),
                optionsY(),
                COLUMN_WIDTH,
                27,
                false,
                hovered
        );
    }

    private void renderConfigureButton(
            GuiGraphics graphics,
            int mouseX,
            int mouseY
    ) {
        boolean hovered = mouseX >= rightX()
                && mouseX <= rightX() + COLUMN_WIDTH
                && mouseY >= configureY()
                && mouseY <= configureY() + 27;

        drawButton(
                graphics,
                "EDIT HUD LAYOUT",
                rightX(),
                configureY(),
                COLUMN_WIDTH,
                27,
                false,
                hovered
        );
    }

    private void renderModuleToggle(
            GuiGraphics graphics,
            int mouseX,
            int mouseY
    ) {
        graphics.drawString(font, "MODULE", leftX(), panelY() + 53, 0xFF9DA7B5);

        boolean hovered = mouseX >= leftX()
                && mouseX <= leftX() + COLUMN_WIDTH
                && mouseY >= panelY() + 45
                && mouseY <= panelY() + 72;

        if (hovered) {
            graphics.fill(
                    leftX() - 5,
                    panelY() + 43,
                    leftX() + COLUMN_WIDTH + 5,
                    panelY() + 74,
                    0x332F3945
            );
        }

        renderSwitch(
                graphics,
                controlX(),
                panelY() + 48,
                module.isEnabled(),
                "module"
        );
    }

    private void renderHeader(GuiGraphics graphics) {
        int x = panelX();
        int y = panelY();

        graphics.fill(x + 1, y + 1, x + PANEL_WIDTH - 1, y + 39, 0xFF1D222A);
        graphics.fill(x + 1, y + 39, x + PANEL_WIDTH - 1, y + 40, 0xFF303741);

        graphics.pose().pushMatrix();
        graphics.pose().translate(x + 20, y + 9);
        graphics.pose().scale(1.5f, 1.5f);
        graphics.renderItem(new ItemStack(getModuleItem()), 0, 0);
        graphics.pose().popMatrix();

        int titleAreaX = x + 52;
        int titleAreaWidth = PANEL_WIDTH - 68;
        int titleCenter = titleAreaX + titleAreaWidth / 2;

        graphics.drawCenteredString(font, module.getName(), titleCenter, y + 12, 0xFFF5F7FA);
        graphics.drawCenteredString(font, "MODULE SETTINGS", titleCenter, y + 24, 0xFF929DAA);
    }

    private void renderFooter(
            GuiGraphics graphics,
            int mouseX,
            int mouseY
    ) {
        int buttonY = panelY() + PANEL_HEIGHT - 38;

        boolean resetHovered = mouseX >= leftX()
                && mouseX <= leftX() + COLUMN_WIDTH
                && mouseY >= buttonY
                && mouseY <= buttonY + 25;

        boolean backHovered = mouseX >= rightX()
                && mouseX <= rightX() + COLUMN_WIDTH
                && mouseY >= buttonY
                && mouseY <= buttonY + 25;

        drawResetButton(graphics, leftX(), buttonY, COLUMN_WIDTH, 25, resetHovered);

        drawButton(
                graphics,
                "BACK",
                rightX(),
                buttonY,
                COLUMN_WIDTH,
                25,
                false,
                backHovered
        );
    }

    private int getSelectedPosition() {
        if (element == null) return 0;

        for (int i = 0; i < POSITIONS.length; i++) {
            if (element.getConfig().getAnchor() == POSITIONS[i]) {
                return i;
            }
        }

        return 0;
    }

    private void selectPosition(int index) {
        if (element == null || index < 0 || index >= POSITIONS.length) return;

        HudAnchor anchor = POSITIONS[index];
        element.getConfig().setAnchor(anchor);

        boolean centeredX = anchor == HudAnchor.TOP_CENTER;
        boolean hotbar = anchor == HudAnchor.HOTBAR_LEFT
                || anchor == HudAnchor.HOTBAR_RIGHT;

        element.getConfig().setOffsetX(centeredX || hotbar ? 0 : 8);
        element.getConfig().setOffsetY(hotbar ? 0 : 8);

        if (!isArmorHud()) {
            resolveElementPosition();
        }

        ClientConfig.save();
    }

    private void cyclePosition() {
        if (element == null) return;

        selectPosition((getSelectedPosition() + 1) % POSITIONS.length);
    }

    @Override
    public void render(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float delta
    ) {
        graphics.fill(0, 0, width, height, 0x66080B10);

        int left = panelX();
        int top = panelY();

        graphics.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xFF454B56);
        graphics.fill(
                left + 1,
                top + 1,
                left + PANEL_WIDTH - 1,
                top + PANEL_HEIGHT - 1,
                PANEL_COLORS[0]
        );

        renderHeader(graphics);
        renderModuleToggle(graphics, mouseX, mouseY);

        if (element != null) {
            renderSizeSlider(graphics);

            if (isArmorHud()) {
                renderToggle(
                        graphics,
                        "Vertical Mode",
                        displayModeY(),
                        !element.getConfig().isSingleLine(),
                        "display_mode"
                );

                ArmorHudModule armor = getArmorModule();

                renderToggle(
                        graphics,
                        "Reverse Order",
                        panelY() + 177,
                        armor.isReversed(),
                        "armor_reversed"
                );

                renderToggle(
                        graphics,
                        "Show Icons",
                        panelY() + 207,
                        armor.isIconsShown(),
                        "armor_icons"
                );

                renderToggle(
                        graphics,
                        "Break Sound",
                        panelY() + 237,
                        armor.isPlayBreakSound(),
                        "armor_sound"
                );
            } else {
                renderToggle(
                        graphics,
                        "Single Line",
                        displayModeY(),
                        element.getConfig().isSingleLine(),
                        "display_mode"
                );

                renderToggle(
                        graphics,
                        "Background",
                        backgroundY(),
                        element.getConfig().hasBackground(),
                        "background"
                );

                renderPositionPresets(graphics, mouseX, mouseY);
                renderConfigureButton(graphics, mouseX, mouseY);
            }

            if (isArmorHud()) {
                renderPositionPresets(graphics, mouseX, mouseY);
            }
        } else {
            graphics.drawString(
                    font,
                    "NO CONFIGURABLE HUD ELEMENT",
                    rightX(),
                    panelY() + 55,
                    0xFF929DAA
            );
        }

        if (isArmorHud()) {
            renderArmorControls(graphics, mouseX, mouseY);
        } else if (hasOptions()) {
            renderOptionsButton(graphics, mouseX, mouseY);
        }

        renderPreview(graphics, mouseX, mouseY);
        renderFooter(graphics, mouseX, mouseY);

        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubleClick) {
        if (click.button() != 0) {
            return super.mouseClicked(click, doubleClick);
        }

        double mouseX = click.x();
        double mouseY = click.y();

        int top = panelY();
        int buttonY = top + PANEL_HEIGHT - 38;

        if (mouseX >= leftX() && mouseX <= leftX() + COLUMN_WIDTH
                && mouseY >= top + 43 && mouseY <= top + 74) {
            module.toggle();

            if (module.isEnabled() && !isArmorHud()) {
                resolveElementPosition();
            }

            ClientConfig.save();
            return true;
        }

        if (isArmorHud()) {
            ArmorHudModule armor = getArmorModule();

            int styleY = panelY() + 45;
            int visibilityY = panelY() + 73;
            int durabilityY = panelY() + 101;
            int warningY = panelY() + 133;
            int thresholdY = warningThresholdY();
            int bobY = warningBobIntensityY();

            if (mouseX >= rightX()
                    && mouseX <= rightX() + COLUMN_WIDTH
                    && mouseY >= styleY
                    && mouseY <= styleY + 24) {
                cycleArmorStyle();
                return true;
            }

            if (mouseX >= rightX()
                    && mouseX <= rightX() + COLUMN_WIDTH
                    && mouseY >= visibilityY
                    && mouseY <= visibilityY + 24) {
                cycleArmorVisibility();
                return true;
            }

            if (mouseX >= rightX()
                    && mouseX <= rightX() + COLUMN_WIDTH
                    && mouseY >= durabilityY
                    && mouseY <= durabilityY + 24) {
                cycleDurabilityDisplay();
                return true;
            }

            if (mouseX >= rightX() + COLUMN_WIDTH - 48
                    && mouseX <= rightX() + COLUMN_WIDTH
                    && mouseY >= warningY
                    && mouseY <= warningY + 18) {
                armor.setWarningEnabled(!armor.isWarningEnabled());
                ClientConfig.save();
                return true;
            }

            if (mouseX >= rightX()
                    && mouseX <= rightX() + COLUMN_WIDTH
                    && mouseY >= thresholdY - 6
                    && mouseY <= thresholdY + 10) {
                draggingWarningThreshold = true;
                updateWarningThreshold(mouseX);
                ClientConfig.save();
                return true;
            }

            if (mouseX >= rightX()
                    && mouseX <= rightX() + COLUMN_WIDTH
                    && mouseY >= bobY - 6
                    && mouseY <= bobY + 10) {
                draggingWarningBobIntensity = true;
                updateWarningBobIntensity(mouseX);
                ClientConfig.save();
                return true;
            }
        }

        if (hasOptions()
                && mouseX >= rightX()
                && mouseX <= rightX() + COLUMN_WIDTH
                && mouseY >= optionsY()
                && mouseY <= optionsY() + 27) {
            openOptions();
            return true;
        }

        if (element != null) {
            if (!isArmorHud()
                    && mouseX >= rightX()
                    && mouseX <= rightX() + COLUMN_WIDTH
                    && mouseY >= configureY()
                    && mouseY <= configureY() + 27) {
                minecraft.setScreen(new HudEditorScreen(module));
                return true;
            }

            if (mouseX >= controlX()
                    && mouseX <= controlX() + 48
                    && mouseY >= displayModeY() + 3
                    && mouseY <= displayModeY() + 21) {
                toggleDisplayMode();
                return true;
            }

            if (mouseX >= leftX()
                    && mouseX <= leftX() + sliderWidth()
                    && mouseY >= sliderY() - 8
                    && mouseY <= sliderY() + 13) {
                draggingScale = true;
                updateScale(mouseX);
                return true;
            }

            if (isArmorHud()) {
                ArmorHudModule armor = getArmorModule();

                if (mouseX >= controlX()
                        && mouseX <= controlX() + 48
                        && mouseY >= panelY() + 180
                        && mouseY <= panelY() + 198) {
                    armor.setReversed(!armor.isReversed());
                    ClientConfig.save();
                    return true;
                }

                if (mouseX >= controlX()
                        && mouseX <= controlX() + 48
                        && mouseY >= panelY() + 210
                        && mouseY <= panelY() + 228) {
                    armor.setIconsShown(!armor.isIconsShown());
                    ClientConfig.save();
                    return true;
                }

                if (mouseX >= controlX()
                        && mouseX <= controlX() + 48
                        && mouseY >= panelY() + 240
                        && mouseY <= panelY() + 258) {
                    armor.setPlayBreakSound(!armor.isPlayBreakSound());
                    ClientConfig.save();
                    return true;
                }
            } else if (mouseX >= controlX()
                    && mouseX <= controlX() + 48
                    && mouseY >= backgroundY() + 3
                    && mouseY <= backgroundY() + 21) {
                element.getConfig().setBackground(!element.getConfig().hasBackground());
                ClientConfig.save();
                return true;
            }

            if (mouseX >= leftX()
                    && mouseX <= leftX() + COLUMN_WIDTH
                    && mouseY >= presetY()
                    && mouseY <= presetY() + 25) {
                cyclePosition();
                return true;
            }
        }

        if (mouseX >= leftX()
                && mouseX <= leftX() + COLUMN_WIDTH
                && mouseY >= buttonY
                && mouseY <= buttonY + 25) {
            resetSettings();
            return true;
        }

        if (mouseX >= rightX()
                && mouseX <= rightX() + COLUMN_WIDTH
                && mouseY >= buttonY
                && mouseY <= buttonY + 25) {
            ClientConfig.save();
            minecraft.setScreen(parent);
            return true;
        }

        return super.mouseClicked(click, doubleClick);
    }

    @Override
    public boolean mouseDragged(
            MouseButtonEvent click,
            double dragX,
            double dragY
    ) {
        if (draggingScale) {
            updateScale(click.x());
            return true;
        }

        if (draggingWarningThreshold) {
            updateWarningThreshold(click.x());
            ClientConfig.save();
            return true;
        }

        if (draggingWarningBobIntensity) {
            updateWarningBobIntensity(click.x());
            ClientConfig.save();
            return true;
        }

        return super.mouseDragged(click, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent click) {
        if (click.button() == 0) {
            if (draggingScale) {
                if (!isArmorHud()) {
                    resolveElementPosition();
                }

                ClientConfig.save();
            }

            if (draggingWarningThreshold || draggingWarningBobIntensity) {
                ClientConfig.save();
            }

            draggingScale = false;
            draggingWarningThreshold = false;
            draggingWarningBobIntensity = false;
        }

        return super.mouseReleased(click);
    }

    @Override
    public void onClose() {
        ClientConfig.save();
        minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
