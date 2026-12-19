
package com.lemurclient.client.hud;

public class HudElementConfig {

    private HudAnchor anchor = HudAnchor.TOP_LEFT;
    private int offsetX = 8;
    private int offsetY = 8;
    private float scale = 1.0f;
    private boolean background = false;

    public HudAnchor getAnchor() {
        return anchor;
    }

    public void setAnchor(HudAnchor anchor) {
        this.anchor = anchor;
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

    public void reset() {
        anchor = HudAnchor.TOP_LEFT;
        offsetX = 8;
        offsetY = 8;
        scale = 1.0f;
        background = false;
    }

    public int getX(int screenWidth, int elementWidth) {
        return switch (anchor) {
            case TOP_CENTER, CENTER, BOTTOM_CENTER ->
                    (screenWidth - elementWidth) / 2 + offsetX;
            case TOP_RIGHT, MIDDLE_RIGHT, BOTTOM_RIGHT ->
                    screenWidth - elementWidth - offsetX;
            default -> offsetX;
        };
    }

    public int getY(int screenHeight, int elementHeight) {
        return switch (anchor) {
            case MIDDLE_LEFT, CENTER, MIDDLE_RIGHT ->
                    (screenHeight - elementHeight) / 2 + offsetY;
            case BOTTOM_LEFT, BOTTOM_CENTER, BOTTOM_RIGHT ->
                    screenHeight - elementHeight - offsetY;
            default -> offsetY;
        };
    }
}
