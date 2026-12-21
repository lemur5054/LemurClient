
package com.lemurclient.client.hud;

public class HudElementConfig {

    public enum DisplayMode {
        SINGLE_LINE,
        MULTI_LINE
    }

    private HudAnchor anchor = HudAnchor.TOP_LEFT;
    private int offsetX = 5;
    private int offsetY = 5;
    private float scale = 1.0f;
    private boolean background = false;
    private DisplayMode displayMode = DisplayMode.MULTI_LINE;

    public HudAnchor getAnchor() {
        return anchor;
    }

    public void setAnchor(HudAnchor anchor) {
        if (anchor != null) this.anchor = anchor;
    }

    public int getOffsetX() {
        return offsetX;
    }

    public void setOffsetX(int offsetX) {
        this.offsetX = offsetX;
    }

    public int getOffsetY() {
        return offsetY;
    }

    public void setOffsetY(int offsetY) {
        this.offsetY = offsetY;
    }

    public float getScale() {
        return scale;
    }

    public void setScale(float scale) {
        this.scale = Math.max(0.5f, Math.min(3.0f, scale));
    }

    public boolean hasBackground() {
        return background;
    }

    public void setBackground(boolean background) {
        this.background = background;
    }

    public DisplayMode getDisplayMode() {
        return displayMode;
    }

    public void setDisplayMode(DisplayMode displayMode) {
        if (displayMode != null) this.displayMode = displayMode;
    }

    public boolean isSingleLine() {
        return displayMode == DisplayMode.SINGLE_LINE;
    }

    public void reset() {
        anchor = HudAnchor.TOP_LEFT;
        offsetX = 5;
        offsetY = 5;
        scale = 1.0f;
        background = false;
        displayMode = DisplayMode.MULTI_LINE;
    }

    public int getX(int screenWidth, int elementWidth) {
        int hotbarLeft = (screenWidth - 182) / 2;

        return switch (anchor) {
            case TOP_CENTER ->
                    (screenWidth - elementWidth) / 2 + offsetX;
            case TOP_RIGHT, BOTTOM_RIGHT ->
                    screenWidth - elementWidth - offsetX;
            case HOTBAR_LEFT ->
                    hotbarLeft - elementWidth - 4 + offsetX;
            case HOTBAR_RIGHT ->
                    hotbarLeft + 182 + 4 + offsetX;
            default -> offsetX;
        };
    }

    public int getY(int screenHeight, int elementHeight) {
        return switch (anchor) {
            case BOTTOM_LEFT, BOTTOM_RIGHT ->
                    screenHeight - elementHeight - offsetY;
            case HOTBAR_LEFT, HOTBAR_RIGHT ->
                    screenHeight - 22 + (22 - elementHeight) / 2 + offsetY;
            default -> offsetY;
        };
    }
}
