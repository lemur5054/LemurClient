
package com.lemurclient.client.gui;

import com.lemurclient.client.config.ClientConfig;
import com.lemurclient.client.module.impl.CoordinatesModule;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class CoordinatesSettingsScreen extends Screen {

    private final CoordinatesModule module;
    private final Screen parent;

    private static final int PANEL_WIDTH = 300;
    private static final int PANEL_HEIGHT = 220;

    public CoordinatesSettingsScreen(CoordinatesModule module, Screen parent) {
        super(Component.literal("Coordinate Options"));
        this.module = module;
        this.parent = parent;
    }

    private int panelX() {
        return (width - PANEL_WIDTH) / 2;
    }

    private int panelY() {
        return (height - PANEL_HEIGHT) / 2;
    }

    private void renderToggle(
            GuiGraphics graphics,
            String name,
            boolean enabled,
            int color,
            int y
    ) {
        int x = panelX() + 30;

        graphics.drawString(font, name, x, y + 8, 0xFFFFFFFF);

        graphics.fill(
                x + 175,
                y,
                x + 240,
                y + 27,
                enabled ? 0xFF315D3B : 0xFF414141
        );

        graphics.renderOutline(
                x + 175,
                y,
                65,
                27,
                color
        );

        graphics.drawCenteredString(
                font,
                enabled ? "ON" : "OFF",
                x + 207,
                y + 9,
                0xFFFFFFFF
        );
    }

    @Override
    public void render(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float delta
    ) {
        graphics.fill(0, 0, width, height, 0x00000000);

        int left = panelX();
        int top = panelY();

        graphics.fill(
                left,
                top,
                left + PANEL_WIDTH,
                top + PANEL_HEIGHT,
                0xF0181818
        );

        graphics.renderOutline(
                left,
                top,
                PANEL_WIDTH,
                PANEL_HEIGHT,
                0xFF414141
        );

        graphics.drawCenteredString(
                font,
                "Coordinate Options",
                width / 2,
                top + 18,
                0xFFFFFFFF
        );

        renderToggle(graphics, "X Coordinate", module.isShowX(), 0xFFFF5555, top + 55);
        renderToggle(graphics, "Y Coordinate", module.isShowY(), 0xFFFFFF55, top + 90);
        renderToggle(graphics, "Z Coordinate", module.isShowZ(), 0xFF5599FF, top + 125);

        int buttonY = top + PANEL_HEIGHT - 38;

        graphics.fill(
                left + 30,
                buttonY,
                left + PANEL_WIDTH - 30,
                buttonY + 25,
                0xFF414141
        );

        graphics.drawCenteredString(
                font,
                "BACK",
                width / 2,
                buttonY + 8,
                0xFFFFFFFF
        );

        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubleClick) {
        if (click.button() != 0) {
            return super.mouseClicked(click, doubleClick);
        }

        double mouseX = click.x();
        double mouseY = click.y();

        int left = panelX();
        int top = panelY();

        int toggleX1 = left + 205;
        int toggleX2 = left + 270;

        if (mouseX >= toggleX1 && mouseX <= toggleX2) {
            if (mouseY >= top + 55 && mouseY <= top + 82) {
                module.setShowX(!module.isShowX());
                ClientConfig.save();
                return true;
            }

            if (mouseY >= top + 90 && mouseY <= top + 117) {
                module.setShowY(!module.isShowY());
                ClientConfig.save();
                return true;
            }

            if (mouseY >= top + 125 && mouseY <= top + 152) {
                module.setShowZ(!module.isShowZ());
                ClientConfig.save();
                return true;
            }
        }

        int buttonY = top + PANEL_HEIGHT - 38;

        if (mouseX >= left + 30 && mouseX <= left + PANEL_WIDTH - 30
                && mouseY >= buttonY && mouseY <= buttonY + 25) {
            ClientConfig.save();
            minecraft.setScreen(parent);
            return true;
        }

        return super.mouseClicked(click, doubleClick);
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
