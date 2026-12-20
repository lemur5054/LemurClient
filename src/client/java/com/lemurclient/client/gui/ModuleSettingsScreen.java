
package com.lemurclient.client.gui;

import com.lemurclient.client.config.ClientConfig;
import com.lemurclient.client.hud.HudAnchor;
import com.lemurclient.client.hud.HudElement;
import com.lemurclient.client.hud.HudElementConfig;
import com.lemurclient.client.hud.HudManager;
import com.lemurclient.client.module.ClientModule;
import com.lemurclient.client.module.impl.ClockModule;
import com.lemurclient.client.module.impl.CompassModule;
import com.lemurclient.client.module.impl.CoordinatesModule;
import com.lemurclient.client.module.impl.FpsCounterModule;
import com.lemurclient.client.module.impl.StatusEffectsModule;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class ModuleSettingsScreen extends Screen {

    private final ClientModule module;
    private final Screen parent;
    private final HudElement element;

    private boolean draggingScale;

    private static final int PANEL_WIDTH = 540;
    private static final int PANEL_HEIGHT = 350;
    private static final int CONTROL_WIDTH = 70;
    private static final int CONTROL_HEIGHT = 25;

    private static final HudAnchor[] POSITIONS = {
            HudAnchor.TOP_LEFT,
            HudAnchor.TOP_CENTER,
            HudAnchor.TOP_RIGHT,
            HudAnchor.MIDDLE_LEFT,
            HudAnchor.CENTER,
            HudAnchor.MIDDLE_RIGHT,
            HudAnchor.BOTTOM_LEFT,
            HudAnchor.BOTTOM_CENTER,
            HudAnchor.BOTTOM_RIGHT
    };

    private static final String[] POSITION_NAMES = {
            "Top Left",
            "Top Center",
            "Top Right",
            "Middle Left",
            "Center",
            "Middle Right",
            "Bottom Left",
            "Bottom Center",
            "Bottom Right"
    };

    public ModuleSettingsScreen(ClientModule module, Screen parent) {
        super(Component.literal(module.getName() + " Settings"));
        this.module = module;
        this.parent = parent;

        this.element = HudManager.getElements().stream()
                .filter(existing -> existing.getModule() == module)
                .findFirst()
                .orElse(null);
    }

    private int panelX() {
        return (width - PANEL_WIDTH) / 2;
    }

    private int panelY() {
        return (height - PANEL_HEIGHT) / 2;
    }

    private int leftX() {
        return panelX() + 30;
    }

    private int rightX() {
        return panelX() + 290;
    }

    private int sliderY() {
        return panelY() + 115;
    }

    private int sliderWidth() {
        return 220;
    }

    private int presetY() {
        return panelY() + 235;
    }

    private int presetCellWidth() {
        return 220 / 3;
    }

    private int presetCellHeight() {
        return 23;
    }

    private int configureY() {
        return panelY() + 45;
    }

    private int optionsY() {
        return configureY() + 35;
    }

    private int displayModeY() {
        return panelY() + 145;
    }

    private int backgroundY() {
        return panelY() + 180;
    }

    private int previewY() {
        return panelY() + 180;
    }

    private int controlX() {
        return leftX() + 150;
    }

    private boolean hasOptions() {
        return module instanceof ClockModule
                || module instanceof CoordinatesModule
                || module instanceof FpsCounterModule;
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

    private void updateScale(double mouseX) {
        if (element == null) return;

        double progress = Math.max(0.0, Math.min(
                1.0,
                (mouseX - leftX()) / sliderWidth()
        ));

        element.getConfig().setScale((float) (0.5 + progress * 2.5));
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
    }

    private void toggleDisplayMode() {
        if (element == null) return;

        element.getConfig().setDisplayMode(
                element.getConfig().isSingleLine()
                        ? HudElementConfig.DisplayMode.MULTI_LINE
                        : HudElementConfig.DisplayMode.SINGLE_LINE
        );

        ClientConfig.save();
    }

    private void renderToggle(
            GuiGraphics graphics,
            String label,
            int y,
            boolean enabled
    ) {
        graphics.drawString(
                font,
                label,
                leftX(),
                y + (CONTROL_HEIGHT - 9) / 2,
                0xFFFFFFFF
        );

        graphics.fill(
                controlX(),
                y,
                controlX() + CONTROL_WIDTH,
                y + CONTROL_HEIGHT,
                enabled ? 0xFF315D3B : 0xFF414141
        );

        graphics.renderOutline(
                controlX(),
                y,
                CONTROL_WIDTH,
                CONTROL_HEIGHT,
                0xFF555555
        );

        graphics.drawCenteredString(
                font,
                enabled ? "ON" : "OFF",
                controlX() + CONTROL_WIDTH / 2,
                y + (CONTROL_HEIGHT - 8) / 2,
                0xFFFFFFFF
        );
    }

    private void selectPosition(int index) {
        if (element == null || index < 0 || index >= POSITIONS.length) return;

        HudAnchor anchor = POSITIONS[index];
        element.getConfig().setAnchor(anchor);

        boolean centeredX =
                anchor == HudAnchor.TOP_CENTER
                        || anchor == HudAnchor.CENTER
                        || anchor == HudAnchor.BOTTOM_CENTER;

        boolean centeredY =
                anchor == HudAnchor.MIDDLE_LEFT
                        || anchor == HudAnchor.CENTER
                        || anchor == HudAnchor.MIDDLE_RIGHT;

        element.getConfig().setOffsetX(centeredX ? 0 : 8);
        element.getConfig().setOffsetY(centeredY ? 0 : 8);
    }

    private int getSelectedPosition() {
        if (element == null) return 0;

        for (int i = 0; i < POSITIONS.length; i++) {
            if (element.getConfig().getAnchor() == POSITIONS[i]) return i;
        }

        return 0;
    }

    private void renderPositionPresets(GuiGraphics graphics) {
        int x = leftX();
        int y = presetY();
        int cellWidth = presetCellWidth();
        int cellHeight = presetCellHeight();

        graphics.drawString(font, "Preset Position", x, y - 17, 0xFFFFFFFF);

        for (int i = 0; i < POSITIONS.length; i++) {
            int column = i % 3;
            int row = i / 3;

            int cellX = x + column * cellWidth;
            int cellY = y + row * cellHeight;

            boolean selected = getSelectedPosition() == i;

            graphics.fill(
                    cellX,
                    cellY,
                    cellX + cellWidth,
                    cellY + cellHeight,
                    selected ? 0xFF315D3B : 0xFF303030
            );

            graphics.renderOutline(
                    cellX,
                    cellY,
                    cellWidth,
                    cellHeight,
                    selected ? 0xFF65B875 : 0xFF555555
            );

            graphics.drawCenteredString(
                    font,
                    POSITION_NAMES[i],
                    cellX + cellWidth / 2,
                    cellY + 8,
                    0xFFFFFFFF
            );
        }
    }

    private void renderPreview(GuiGraphics graphics) {
        int previewX = rightX();
        int previewY = previewY();
        int previewWidth = 220;
        int previewHeight = 115;

        graphics.drawString(font, "HUD Preview", previewX, previewY - 17, 0xFFFFFFFF);

        graphics.fill(
                previewX,
                previewY,
                previewX + previewWidth,
                previewY + previewHeight,
                0xFF252525
        );

        graphics.renderOutline(
                previewX,
                previewY,
                previewWidth,
                previewHeight,
                0xFF555555
        );

        if (element == null) {
            graphics.drawCenteredString(
                    font,
                    "No HUD element",
                    previewX + previewWidth / 2,
                    previewY + previewHeight / 2,
                    0xFFAAAAAA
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

        graphics.drawString(font, "Size", leftX(), sliderY() - 20, 0xFFFFFFFF);
        graphics.drawString(font, percentage + "%", leftX() + 190, sliderY() - 20, 0xFFAAAAAA);

        int trackX = leftX();
        int trackY = sliderY();
        int trackWidth = sliderWidth();

        graphics.fill(trackX, trackY, trackX + trackWidth, trackY + 5, 0xFF555555);

        int knobX = trackX + Math.round(((scale - 0.5f) / 2.5f) * trackWidth);

        graphics.fill(trackX, trackY, knobX, trackY + 5, 0xFF55AAFF);
        graphics.fill(knobX - 4, trackY - 4, knobX + 5, trackY + 9, 0xFFFFFFFF);
    }

    private void renderOptionsButton(GuiGraphics graphics) {
        graphics.fill(rightX(), optionsY(), rightX() + 220, optionsY() + 25, 0xFF303F55);
        graphics.renderOutline(rightX(), optionsY(), 220, 25, 0xFF555555);
        graphics.drawCenteredString(
                font,
                getOptionsLabel(),
                rightX() + 110,
                optionsY() + 8,
                0xFFFFFFFF
        );
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        graphics.fill(0, 0, width, height, 0x00000000);

        int left = panelX();
        int top = panelY();

        graphics.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xF0181818);
        graphics.renderOutline(left, top, PANEL_WIDTH, PANEL_HEIGHT, 0xFF414141);

        graphics.drawCenteredString(font, module.getName() + " Settings", width / 2, top + 18, 0xFFFFFFFF);

        int toggleY = top + 45;

        graphics.fill(leftX(), toggleY, leftX() + 220, toggleY + 27, module.isEnabled() ? 0xFF315D3B : 0xFF414141);
        graphics.renderOutline(leftX(), toggleY, 220, 27, 0xFF555555);
        graphics.drawCenteredString(font, module.isEnabled() ? "MODULE: ON" : "MODULE: OFF", leftX() + 110, toggleY + 9, 0xFFFFFFFF);

        if (element != null) {
            renderSizeSlider(graphics);

            renderToggle(
                    graphics,
                    "Single Line",
                    displayModeY(),
                    element.getConfig().isSingleLine()
            );

            renderToggle(
                    graphics,
                    "Background",
                    backgroundY(),
                    element.getConfig().hasBackground()
            );

            renderPositionPresets(graphics);

            graphics.fill(rightX(), configureY(), rightX() + 220, configureY() + 27, 0xFF303F55);
            graphics.renderOutline(rightX(), configureY(), 220, 27, 0xFF555555);
            graphics.drawCenteredString(font, "Edit HUD Layout", rightX() + 110, configureY() + 9, 0xFFFFFFFF);
        } else {
            graphics.drawCenteredString(font, "No configurable HUD element", rightX() + 110, top + 105, 0xFFAAAAAA);
        }

        if (hasOptions()) {
            renderOptionsButton(graphics);
        }

        renderPreview(graphics);

        int buttonY = top + PANEL_HEIGHT - 38;

        graphics.fill(leftX(), buttonY, leftX() + 220, buttonY + 25, 0xFF713535);
        graphics.drawCenteredString(font, "RESET SETTINGS", leftX() + 110, buttonY + 8, 0xFFFFFFFF);

        graphics.fill(rightX(), buttonY, rightX() + 220, buttonY + 25, 0xFF414141);
        graphics.drawCenteredString(font, "BACK", rightX() + 110, buttonY + 8, 0xFFFFFFFF);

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
        int toggleY = top + 45;

        if (mouseX >= leftX() && mouseX <= leftX() + 220
                && mouseY >= toggleY && mouseY <= toggleY + 27) {
            module.toggle();
            ClientConfig.save();
            return true;
        }

        if (hasOptions()
                && mouseX >= rightX() && mouseX <= rightX() + 220
                && mouseY >= optionsY() && mouseY <= optionsY() + 25) {
            openOptions();
            return true;
        }

        if (element != null) {
            if (mouseX >= rightX() && mouseX <= rightX() + 220
                    && mouseY >= configureY() && mouseY <= configureY() + 27) {
                minecraft.setScreen(new HudEditorScreen(module));
                return true;
            }

            if (mouseX >= controlX() && mouseX <= controlX() + CONTROL_WIDTH
                    && mouseY >= displayModeY() && mouseY <= displayModeY() + CONTROL_HEIGHT) {
                toggleDisplayMode();
                return true;
            }

            if (mouseX >= leftX() && mouseX <= leftX() + sliderWidth()
                    && mouseY >= sliderY() - 8 && mouseY <= sliderY() + 13) {
                draggingScale = true;
                updateScale(mouseX);
                return true;
            }

            if (mouseX >= controlX() && mouseX <= controlX() + CONTROL_WIDTH
                    && mouseY >= backgroundY() && mouseY <= backgroundY() + CONTROL_HEIGHT) {
                element.getConfig().setBackground(!element.getConfig().hasBackground());
                ClientConfig.save();
                return true;
            }

            int presetX = leftX();
            int presetY = presetY();
            int cellWidth = presetCellWidth();
            int cellHeight = presetCellHeight();

            for (int i = 0; i < POSITIONS.length; i++) {
                int column = i % 3;
                int row = i / 3;

                int cellX = presetX + column * cellWidth;
                int cellY = presetY + row * cellHeight;

                if (mouseX >= cellX && mouseX <= cellX + cellWidth
                        && mouseY >= cellY && mouseY <= cellY + cellHeight) {
                    selectPosition(i);
                    ClientConfig.save();
                    return true;
                }
            }
        }

        int buttonY = top + PANEL_HEIGHT - 38;

        if (mouseX >= leftX() && mouseX <= leftX() + 220
                && mouseY >= buttonY && mouseY <= buttonY + 25) {
            resetSettings();
            return true;
        }

        if (mouseX >= rightX() && mouseX <= rightX() + 220
                && mouseY >= buttonY && mouseY <= buttonY + 25) {
            ClientConfig.save();
            minecraft.setScreen(parent);
            return true;
        }

        return super.mouseClicked(click, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent click, double dragX, double dragY) {
        if (draggingScale) {
            updateScale(click.x());
            return true;
        }

        return super.mouseDragged(click, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent click) {
        if (click.button() == 0) {
            draggingScale = false;
            ClientConfig.save();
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
