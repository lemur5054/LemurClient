
package com.lemurclient.client.gui;

import com.lemurclient.client.config.ClientConfig;
import com.lemurclient.client.hud.HudAnchor;
import com.lemurclient.client.hud.HudElementConfig;
import com.lemurclient.client.module.impl.ArmorHudModule;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;

public class ArmorSettingsScreen extends HudModuleSettingsScreen {

    private static final int VERTICAL_MODE_Y = 80;
    private static final int REVERSE_ORDER_Y = 112;
    private static final int BREAK_SOUND_Y = 144;
    private static final int WARNING_THRESHOLD_Y = 181;
    private static final int WARNING_BOB_INTENSITY_Y = 211;

    private static final int STYLE_Y = 55;
    private static final int VISIBILITY_Y = 87;
    private static final int DURABILITY_Y = 119;
    private static final int WARNING_Y = 151;

    private boolean draggingWarningThreshold;
    private boolean draggingWarningBobIntensity;

    public ArmorSettingsScreen(
            ArmorHudModule module,
            Screen parent
    ) {
        super(module, parent);
        module.setIconsShown(true);
        ClientConfig.save();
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
        return panelY() + WARNING_THRESHOLD_Y;
    }

    private int warningBobIntensityY() {
        return panelY() + WARNING_BOB_INTENSITY_Y;
    }

    private void updateWarningThreshold(double mouseX) {
        double progress = Math.max(0.0, Math.min(
                1.0,
                (mouseX - leftX()) / COLUMN_WIDTH
        ));

        getArmorModule().setWarningThreshold(
                1 + (int) Math.round(progress * 99)
        );
    }

    private void updateWarningBobIntensity(double mouseX) {
        double progress = Math.max(0.0, Math.min(
                1.0,
                (mouseX - leftX()) / COLUMN_WIDTH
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
        getArmorModule().setIconsShown(true);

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

        ClientConfig.save();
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

        renderToggle(
                graphics,
                "Vertical Mode",
                panelY() + VERTICAL_MODE_Y,
                !element.getConfig().isSingleLine(),
                "display_mode"
        );

        renderToggle(
                graphics,
                "Reverse Order",
                panelY() + REVERSE_ORDER_Y,
                armor.isReversed(),
                "armor_reversed"
        );

        renderToggle(
                graphics,
                "Break Sound",
                panelY() + BREAK_SOUND_Y,
                armor.isPlayBreakSound(),
                "armor_sound"
        );

        renderWarningSliders(graphics, armor);

        renderPositionPresets(graphics, mouseX, mouseY);
    }

    private void renderWarningSliders(
            GuiGraphics graphics,
            ArmorHudModule armor
    ) {
        int thresholdY = warningThresholdY();
        int bobY = warningBobIntensityY();

        graphics.drawString(
                font,
                "WARNING THRESHOLD",
                leftX(),
                thresholdY - 13,
                0xFF9DA7B5
        );

        graphics.drawString(
                font,
                armor.getWarningThreshold() + "%",
                leftX() + COLUMN_WIDTH - 32,
                thresholdY - 13,
                0xFFE5EAF0
        );

        renderSlider(
                graphics,
                leftX(),
                thresholdY,
                COLUMN_WIDTH,
                armor.getWarningThreshold() - 1,
                99
        );

        graphics.drawString(
                font,
                "WARNING ANIMATION",
                leftX(),
                bobY - 13,
                0xFF9DA7B5
        );

        graphics.drawString(
                font,
                String.valueOf(armor.getWarningBobIntensity()),
                leftX() + COLUMN_WIDTH - 10,
                bobY - 13,
                0xFFE5EAF0
        );

        renderSlider(
                graphics,
                leftX(),
                bobY,
                COLUMN_WIDTH,
                armor.getWarningBobIntensity(),
                6
        );
    }

    @Override
    protected void renderModuleOptions(
            GuiGraphics graphics,
            int mouseX,
            int mouseY
    ) {
        ArmorHudModule armor = getArmorModule();

        int styleY = panelY() + STYLE_Y;
        int visibilityY = panelY() + VISIBILITY_Y;
        int durabilityY = panelY() + DURABILITY_Y;
        int warningY = panelY() + WARNING_Y;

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
    }

    @Override
    protected boolean handleHudControlClick(double mouseX, double mouseY) {
        ArmorHudModule armor = getArmorModule();

        if (element != null) {
            if (isInside(
                    mouseX,
                    mouseY,
                    leftX(),
                    panelY() + VERTICAL_MODE_Y,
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
                    panelY() + REVERSE_ORDER_Y,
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
                    panelY() + BREAK_SOUND_Y,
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
        int styleY = panelY() + STYLE_Y;
        int visibilityY = panelY() + VISIBILITY_Y;
        int durabilityY = panelY() + DURABILITY_Y;
        int warningY = panelY() + WARNING_Y;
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
                leftX(),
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
                leftX(),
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
