package com.lemurclient.client.hud.elements;

import com.lemurclient.client.hud.HudElement;
import com.lemurclient.client.module.impl.CoordinatesModule;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;

public class CoordinatesHudElement extends HudElement {

    private static final int WHITE = 0xFFFFFFFF;
    private static final int RED = 0xFFFF5555;
    private static final int YELLOW = 0xFFFFFF55;
    private static final int BLUE = 0xFF55AAFF;
    private static final int LINE_GAP = 2;
    private static final String SEPARATOR = " | ";
    private static final int SEPARATOR_COLOR = 0xFFAAAAAA;

    private final CoordinatesModule coordinatesModule;

    private record Coordinate(String axis, double value, int color) {
    }

    public CoordinatesHudElement(CoordinatesModule module) {
        super(module);
        this.coordinatesModule = module;
    }

    private List<Coordinate> getCoordinates() {
        Minecraft client = Minecraft.getInstance();
        List<Coordinate> coordinates = new ArrayList<>();

        if (client.player == null) {
            return coordinates;
        }

        if (coordinatesModule.isShowX()) {
            coordinates.add(new Coordinate("X", client.player.getX(), RED));
        }

        if (coordinatesModule.isShowY()) {
            coordinates.add(new Coordinate("Y", client.player.getY(), YELLOW));
        }

        if (coordinatesModule.isShowZ()) {
            coordinates.add(new Coordinate("Z", client.player.getZ(), BLUE));
        }

        return coordinates;
    }

    private String getCoordinateText(Coordinate coordinate) {
        return coordinate.axis() + ": " + Mth.floor(coordinate.value());
    }

    private int getCoordinateWidth(Coordinate coordinate) {
        return Minecraft.getInstance().font.width(getCoordinateText(coordinate));
    }

    @Override
    public int getWidth() {
        Minecraft client = Minecraft.getInstance();
        List<Coordinate> coordinates = getCoordinates();

        if (getConfig().isSingleLine()) {
            int width = 0;

            for (int i = 0; i < coordinates.size(); i++) {
                width += getCoordinateWidth(coordinates.get(i));

                if (i < coordinates.size() - 1) {
                    width += client.font.width(SEPARATOR);
                }
            }

            return width;
        }

        int width = 0;

        for (Coordinate coordinate : coordinates) {
            width = Math.max(width, getCoordinateWidth(coordinate));
        }

        return width;
    }

    @Override
    public int getHeight() {
        int count = getCoordinates().size();

        if (count == 0) {
            return 0;
        }

        int lineHeight = Minecraft.getInstance().font.lineHeight;

        if (getConfig().isSingleLine()) {
            return lineHeight;
        }

        return count * lineHeight + (count - 1) * LINE_GAP;
    }

    private void drawCoordinate(
            GuiGraphics graphics,
            Coordinate coordinate,
            int x,
            int y
    ) {
        Minecraft client = Minecraft.getInstance();

        String label = coordinate.axis() + ": ";
        String number = String.valueOf(Mth.floor(coordinate.value()));

        graphics.drawString(
                client.font,
                label,
                x,
                y,
                WHITE,
                true
        );

        graphics.drawString(
                client.font,
                number,
                x + client.font.width(label),
                y,
                coordinate.color(),
                true
        );
    }

    @Override
    protected void renderContent(GuiGraphics graphics) {
        Minecraft client = Minecraft.getInstance();
        List<Coordinate> coordinates = getCoordinates();

        if (getConfig().isSingleLine()) {
            int x = 0;

            for (int i = 0; i < coordinates.size(); i++) {
                Coordinate coordinate = coordinates.get(i);

                drawCoordinate(graphics, coordinate, x, 0);

                x += getCoordinateWidth(coordinate);

                if (i < coordinates.size() - 1) {
                    graphics.drawString(
                            client.font,
                            SEPARATOR,
                            x,
                            0,
                            SEPARATOR_COLOR,
                            true
                    );

                    x += client.font.width(SEPARATOR);
                }
            }

            return;
        }

        int y = 0;
        int lineHeight = client.font.lineHeight + LINE_GAP;

        for (Coordinate coordinate : coordinates) {
            drawCoordinate(graphics, coordinate, 0, y);
            y += lineHeight;
        }
    }
}