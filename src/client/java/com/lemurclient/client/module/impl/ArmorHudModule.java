
package com.lemurclient.client.module.impl;

import com.lemurclient.client.module.ClientModule;
import com.lemurclient.client.module.ModuleCategory;

public class ArmorHudModule extends ClientModule {

    public enum DurabilityDisplay {
        BAR,
        NUMERIC,
        PERCENTAGE
    }

    public enum Style {
        HOTBAR,
        ROUNDED_CORNERS,
        ROUNDED,
        NONE
    }

    public enum WidgetShown {
        ALWAYS,
        IF_ANY_PRESENT,
        NOT_EMPTY,
        DAMAGED_PIECES
    }

    private DurabilityDisplay durabilityDisplay = DurabilityDisplay.BAR;
    private Style style = Style.HOTBAR;
    private WidgetShown widgetShown = WidgetShown.NOT_EMPTY;

    private boolean warningEnabled = true;
    private int warningThreshold = 10;
    private int warningBobIntensity = 3;

    private boolean reversed;
    private boolean iconsShown = true;
    private boolean playBreakSound = true;

    public ArmorHudModule() {
        super(
                "Armor HUD",
                "Displays equipped armor and durability",
                ModuleCategory.HUD
        );
    }

    public DurabilityDisplay getDurabilityDisplay() {
        return durabilityDisplay;
    }

    public void setDurabilityDisplay(DurabilityDisplay value) {
        if (value != null) {
            durabilityDisplay = value;
        }
    }

    public Style getStyle() {
        return style;
    }

    public void setStyle(Style value) {
        if (value != null) {
            style = value;
        }
    }

    public WidgetShown getWidgetShown() {
        return widgetShown;
    }

    public void setWidgetShown(WidgetShown value) {
        if (value != null) {
            widgetShown = value;
        }
    }

    public boolean isWarningEnabled() {
        return warningEnabled;
    }

    public void setWarningEnabled(boolean value) {
        warningEnabled = value;
    }

    public int getWarningThreshold() {
        return warningThreshold;
    }

    public void setWarningThreshold(int value) {
        warningThreshold = Math.max(1, Math.min(100, value));
    }

    public int getWarningBobIntensity() {
        return warningBobIntensity;
    }

    public void setWarningBobIntensity(int value) {
        warningBobIntensity = Math.max(0, Math.min(6, value));
    }

    public boolean isReversed() {
        return reversed;
    }

    public void setReversed(boolean value) {
        reversed = value;
    }

    public boolean isIconsShown() {
        return iconsShown;
    }

    public void setIconsShown(boolean value) {
        iconsShown = value;
    }

    public boolean isPlayBreakSound() {
        return playBreakSound;
    }

    public void setPlayBreakSound(boolean value) {
        playBreakSound = value;
    }

    public void resetOptions() {
        durabilityDisplay = DurabilityDisplay.BAR;
        style = Style.HOTBAR;
        widgetShown = WidgetShown.NOT_EMPTY;
        warningEnabled = true;
        warningThreshold = 10;
        warningBobIntensity = 3;
        reversed = false;
        iconsShown = true;
        playBreakSound = true;
    }
}
