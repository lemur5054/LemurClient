
package com.lemurclient.client.gui;

import com.lemurclient.client.config.ClientConfig;
import com.lemurclient.client.hud.HudAnchor;
import com.lemurclient.client.hud.HudElementConfig;
import com.lemurclient.client.module.impl.ArmorHudModule;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;

public class ArmorSettingsScreen extends HudModuleSettingsScreen {

    private boolean draggingWarningThreshold;
    private boolean draggingWarningBobIntensity;

    public ArmorSettingsScreen(
            ArmorHudModule module,
            Screen parent
    ) {
        super(module, parent);
    }

    private ArmorHudModule getArmorModule() {
        return (ArmorHudModule) module;
    }

    @Override
    protected boolean usesIndependentPositioning() {
        return true;
    }

    @Override
    protected int presetY() {
        return panelY() + 267;
    }

    @Override
    protected int previewY() {
        return panelY() + 218;
    }

    @Override
    protected int previewHeight() {
        return 65;
    }

    private int warningThresholdY() {
        return panelY() + 165;
    }

    private int warningBobIntensityY() {
        return panelY() + 195;
    }

    private void updateWarningThreshold(double mouseX) {
        double progress = Math.max(0.0, Math.min(
                1.0,
                (mouseX - rightX()) / COLUMN_WIDTH
        ));

        getArmorModule().setWarningThreshold(
                1 + (int) Math.round(progress * 99)
        );
    }

    private void updateWarningBobIntensity(double mouseX) {
        double progress = Math.max(0.0, Math.min(
                1.0,
                (mouseX - rightX()) / COLUMN_WIDTH
        ));

        getArmorModule().setWarningBobIntensity(
                (int) Math.round(progress * 6)
        );
    }

    private void cycleDurabilityDisplay() {
        ArmorHudModule armor = getArmorModule();
        ArmorHudModule.DurabilityDisplay[] modes =
                ArmorHudModule.DurabilityDisplay.values();

        int next = (armor.getDurabilityDisplay().ordinal() + 1) % modes.length;
        armor.setDurabilityDisplay(modes[next]);
        ClientConfig.save();
    }

    private void cycleArmorStyle() {
        ArmorHudModule armor = getArmorModule();
        ArmorHudModule.Style[] styles = ArmorHudModule.Style.values();

        int next = (armor.getStyle().ordinal() + 1) % styles.length;
        armor.setStyle(styles[next]);
        ClientConfig.save();
    }

    private void cycleArmorVisibility() {
        ArmorHudModule armor = getArmorModule();
        ArmorHudModule.WidgetShown[] modes =
                ArmorHudModule.WidgetShown.values();

        int next = (armor.getWidgetShown().ordinal() + 1) % modes.length;
        armor.setWidgetShown(modes[next]);
        ClientConfig.save();
    }

    @Override
    protected void resetModuleOptions() {
        getArmorModule().resetOptions();

        if (element != null) {
            element.getConfig().setAnchor(HudAnchor.HOTBAR_LEFT);
            element.getConfig().setOffsetX(0);
            element.getConfig().setOffsetY(0);
            element.getConfig().setDisplayMode(
                    HudElementConfig.DisplayMode.SINGLE_LINE
            );
        }

        draggingWarningThreshold = false;
        draggingWarningBobIntensity = false;
    }

    @Override
    protected void renderHudControls(
            GuiGraphics graphics,
            int mouseX,
            int mouseY
    ) {
        currentMouseX = mouseX;
        currentMouseY = mouseY;

        if (element == null) {
            graphics.drawString(
                    font,
                    "NO CONFIGURABLE HUD ELEMENT",
                    rightX(),
                    panelY() + 55,
                    0xFF929DAA
            );
            return;
        }

        ArmorHudModule armor = getArmorModule();

        renderSizeSlider(graphics);

        renderToggle(
                graphics,
                "Vertical Mode",
                displayModeY(),
                !element.getConfig().isSingleLine(),
                "display_mode"
        );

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

        renderPositionPresets(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderModuleOptions(
            GuiGraphics graphics,
            int mouseX,
            int mouseY
    ) {
        ArmorHudModule armor = getArmorModule();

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
                isInside(mouseX, mouseY, rightX(), styleY, COLUMN_WIDTH, 24)
        );

        drawButton(
                graphics,
                "SHOW: " + visibilityName,
                rightX(),
                visibilityY,
                COLUMN_WIDTH,
                24,
                false,
                isInside(mouseX, mouseY, rightX(), visibilityY, COLUMN_WIDTH, 24)
        );

        drawButton(
                graphics,
                "DURABILITY: " + durabilityName,
                rightX(),
                durabilityY,
                COLUMN_WIDTH,
                24,
                false,
                isInside(mouseX, mouseY, rightX(), durabilityY, COLUMN_WIDTH, 24)
        );

        SettingsOptionRenderer.renderBoolean(
                graphics,
                font,
                "LOW DURABILITY WARNING",
                armor.isWarningEnabled(),
                rightX(),
                warningY,
                mouseX,
                mouseY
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

    @Override
    protected boolean handleHudControlClick(double mouseX, double mouseY) {
        ArmorHudModule armor = getArmorModule();

        if (element != null) {
            if (isInside(
                    mouseX,
                    mouseY,
                    leftX(),
                    displayModeY(),
                    SettingsOptionRenderer.WIDTH,
                    SettingsOptionRenderer.HEIGHT
            )) {
                toggleDisplayMode();
                return true;
            }

            if (isInside(
                    mouseX,
                    mouseY,
                    leftX(),
                    panelY() + 177,
                    SettingsOptionRenderer.WIDTH,
                    SettingsOptionRenderer.HEIGHT
            )) {
                armor.setReversed(!armor.isReversed());
                ClientConfig.save();
                return true;
            }

            if (isInside(
                    mouseX,
                    mouseY,
                    leftX(),
                    panelY() + 207,
                    SettingsOptionRenderer.WIDTH,
                    SettingsOptionRenderer.HEIGHT
            )) {
                armor.setIconsShown(!armor.isIconsShown());
                ClientConfig.save();
                return true;
            }

            if (isInside(
                    mouseX,
                    mouseY,
                    leftX(),
                    panelY() + 237,
                    SettingsOptionRenderer.WIDTH,
                    SettingsOptionRenderer.HEIGHT
            )) {
                armor.setPlayBreakSound(!armor.isPlayBreakSound());
                ClientConfig.save();
                return true;
            }
        }

        return handleCommonScaleAndPresetClick(mouseX, mouseY);
    }

    @Override
    protected boolean handleModuleSpecificClick(double mouseX, double mouseY) {
        int styleY = panelY() + 45;
        int visibilityY = panelY() + 73;
        int durabilityY = panelY() + 101;
        int warningY = panelY() + 133;
        int thresholdY = warningThresholdY();
        int bobY = warningBobIntensityY();

        ArmorHudModule armor = getArmorModule();

        if (isInside(mouseX, mouseY, rightX(), styleY, COLUMN_WIDTH, 24)) {
            cycleArmorStyle();
            return true;
        }

        if (isInside(mouseX, mouseY, rightX(), visibilityY, COLUMN_WIDTH, 24)) {
            cycleArmorVisibility();
            return true;
        }

        if (isInside(mouseX, mouseY, rightX(), durabilityY, COLUMN_WIDTH, 24)) {
            cycleDurabilityDisplay();
            return true;
        }

        if (isInside(
                mouseX,
                mouseY,
                rightX(),
                warningY,
                SettingsOptionRenderer.WIDTH,
                SettingsOptionRenderer.HEIGHT
        )) {
            armor.setWarningEnabled(!armor.isWarningEnabled());
            ClientConfig.save();
            return true;
        }

        if (isInside(
                mouseX,
                mouseY,
                rightX(),
                thresholdY - 6,
                COLUMN_WIDTH,
                16
        )) {
            draggingWarningThreshold = true;
            updateWarningThreshold(mouseX);
            ClientConfig.save();
            return true;
        }

        if (isInside(
                mouseX,
                mouseY,
                rightX(),
                bobY - 6,
                COLUMN_WIDTH,
                16
        )) {
            draggingWarningBobIntensity = true;
            updateWarningBobIntensity(mouseX);
            ClientConfig.save();
            return true;
        }

        return false;
    }

    @Override
    public boolean mouseDragged(
            MouseButtonEvent click,
            double dragX,
            double dragY
    ) {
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
            if (draggingWarningThreshold || draggingWarningBobIntensity) {
                ClientConfig.save();
            }

            draggingWarningThreshold = false;
            draggingWarningBobIntensity = false;
        }

        return super.mouseReleased(click);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
