package com.lemurclient.client.hud.elements;

import com.lemurclient.client.hud.HudAnchor;
import com.lemurclient.client.hud.HudElement;
import com.lemurclient.client.module.ClientModule;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public class CompassHudElement extends HudElement {

    private static final int WIDTH = 200;
    private static final int HEIGHT = 26;
    private static final float PIXELS_PER_DEGREE = 1.0f;
    private static final float VISIBLE_ANGLE = 85.0f;
    private static final float FADE_START = 55.0f;

    private static final String[] DIRECTIONS = {
            "S", "SW", "W", "NW", "N", "NE", "E", "SE"
    };

    public CompassHudElement(ClientModule module) {
        super(module);
        getConfig().setAnchor(HudAnchor.TOP_CENTER);
        getConfig().setOffsetX(0);
        getConfig().setOffsetY(5);
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    protected void renderContent(GuiGraphics graphics) {
        Minecraft client = Minecraft.getInstance();

        if (client.player == null) {
            return;
        }

        float heading = normalize(client.player.getYRot());
        int centerX = WIDTH / 2;

        for (int bearing = 0; bearing < 360; bearing += 45) {
            float difference = normalizeDifference(bearing - heading);
            float distance = Math.abs(difference);

            if (distance > VISIBLE_ANGLE) {
                continue;
            }

            int alpha = getFadeAlpha(distance);

            int x = centerX + Math.round(
                    difference * PIXELS_PER_DEGREE
            );

            int tickColor = (alpha << 24) | 0xFFFFFF;

            graphics.fill(
                    x,
                    8,
                    x + 2,
                    18,
                    tickColor
            );

            String label = DIRECTIONS[bearing / 45];
            int labelWidth = client.font.width(label);

            graphics.drawString(
                    client.font,
                    label,
                    x - labelWidth / 2,
                    19,
                    tickColor,
                    true
            );
        }
    }

    private int getFadeAlpha(float distance) {
        if (distance <= FADE_START) {
            return 255;
        }

        float progress = (VISIBLE_ANGLE - distance) /
                (VISIBLE_ANGLE - FADE_START);

        progress = Math.max(0.0f, Math.min(1.0f, progress));
        progress = progress * progress * (3.0f - 2.0f * progress);

        return Math.round(progress * 255.0f);
    }

    private float normalize(float angle) {
        angle %= 360.0f;

        if (angle < 0.0f) {
            angle += 360.0f;
        }

        return angle;
    }

    private float normalizeDifference(float angle) {
        angle %= 360.0f;

        if (angle >= 180.0f) {
            angle -= 360.0f;
        }

        if (angle < -180.0f) {
            angle += 360.0f;
        }

        return angle;
    }
}