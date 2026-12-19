
package com.lemurclient.client.hud.elements;

import com.lemurclient.client.hud.HudElement;
import com.lemurclient.client.module.impl.CoordinatesModule;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

public class CoordinatesHudElement extends HudElement {

    private static final int WHITE = 0xFFFFFFFF;
    private static final int RED = 0xFFFF5555;
    private static final int YELLOW = 0xFFFFFF55;
    private static final int BLUE = 0xFF55AAFF;
    private static final int LINE_GAP = 2;

    private final CoordinatesModule coordinatesModule;

    public CoordinatesHudElement(CoordinatesModule module) {
        super(module);
        this.coordinatesModule = module;
    }

    private int getVisibleLineCount() {
        int count = 0;

        if (coordinatesModule.isShowX()) {
            count++;
        }

        if (coordinatesModule.isShowY()) {
            count++;
        }

        if (coordinatesModule.isShowZ()) {
            count++;
        }

        return count;
    }

    private String getCoordinate(String axis, double value) {
        return axis + ": " + Mth.floor(value);
    }

    @Override
    public int getWidth() {
        Minecraft client = Minecraft.getInstance();

        if (client.player == null) {
            return 0;
        }

        int width = 0;

        if (coordinatesModule.isShowX()) {
            width = Math.max(
                    width,
                    client.font.width(getCoordinate("X", client.player.getX()))
            );
        }

        if (coordinatesModule.isShowY()) {
            width = Math.max(
                    width,
                    client.font.width(getCoordinate("Y", client.player.getY()))
            );
        }

        if (coordinatesModule.isShowZ()) {
            width = Math.max(
                    width,
                    client.font.width(getCoordinate("Z", client.player.getZ()))
            );
        }

        return width;
    }

    @Override
    public int getHeight() {
        int count = getVisibleLineCount();

        if (count == 0) {
            return 0;
        }

        return count * Minecraft.getInstance().font.lineHeight
                + (count - 1) * LINE_GAP;
    }

    private void drawCoordinate(
            GuiGraphics graphics,
            String axis,
            double value,
            int numberColor,
            int y
    ) {
        Minecraft client = Minecraft.getInstance();

        String label = axis + ": ";
        String number = String.valueOf(Mth.floor(value));

        graphics.drawString(
                client.font,
                label,
                0,
                y,
                WHITE,
                true
        );

        graphics.drawString(
                client.font,
                number,
                client.font.width(label),
                y,
                numberColor,
                true
        );
    }

    @Override
    protected void renderContent(GuiGraphics graphics) {
        Minecraft client = Minecraft.getInstance();

        if (client.player == null) {
            return;
        }

        int y = 0;
        int lineHeight = client.font.lineHeight + LINE_GAP;

        if (coordinatesModule.isShowX()) {
            drawCoordinate(
                    graphics,
                    "X",
                    client.player.getX(),
                    RED,
                    y
            );

            y += lineHeight;
        }

        if (coordinatesModule.isShowY()) {
            drawCoordinate(
                    graphics,
                    "Y",
                    client.player.getY(),
                    YELLOW,
                    y
            );

            y += lineHeight;
        }

        if (coordinatesModule.isShowZ()) {
            drawCoordinate(
                    graphics,
                    "Z",
                    client.player.getZ(),
                    BLUE,
                    y
            );
        }
    }
}
