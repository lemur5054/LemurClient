package com.lemurclient.client.gui;

import com.lemurclient.client.config.ClientConfig;
import com.lemurclient.client.module.impl.FpsCounterModule;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class FpsSettingsScreen extends Screen {

    private static final int PANEL_WIDTH = 380;
    private static final int PANEL_HEIGHT = 230;

    private final FpsCounterModule module;
    private final Screen parent;

    public FpsSettingsScreen(FpsCounterModule module, Screen parent) {
        super(Component.literal("FPS Options"));
        this.module = module;
        this.parent = parent;
    }

    private int panelX() {
        return (width - PANEL_WIDTH) / 2;
    }

    private int panelY() {
        return (height - PANEL_HEIGHT) / 2;
    }

    private int rowY(int index) {
        return panelY() + 65 + index * 38;
    }

    private void renderOption(
            GuiGraphics graphics,
            String label,
            boolean enabled,
            int y
    ) {
        graphics.drawString(
                font,
                label,
                panelX() + 25,
                y + 8,
                0xFFFFFFFF
        );

        graphics.fill(
                panelX() + PANEL_WIDTH - 100,
                y,
                panelX() + PANEL_WIDTH - 25,
                y + 25,
                enabled ? 0xFF315D3B : 0xFF414141
        );

        graphics.renderOutline(
                panelX() + PANEL_WIDTH - 100,
                y,
                75,
                25,
                0xFF555555
        );

        graphics.drawCenteredString(
                font,
                enabled ? "ON" : "OFF",
                panelX() + PANEL_WIDTH - 62,
                y + 8,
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
                "FPS OPTIONS",
                width / 2,
                top + 20,
                0xFFFFFFFF
        );

        renderOption(graphics, "Average FPS", module.isShowAverageFps(), rowY(0));
        renderOption(graphics, "1% Low FPS", module.isShowOnePercentLow(), rowY(1));
        renderOption(graphics, "0.5% Low FPS", module.isShowHalfPercentLow(), rowY(2));

        int buttonY = top + PANEL_HEIGHT - 38;

        graphics.fill(
                left + 25,
                buttonY,
                left + PANEL_WIDTH - 25,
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

        int buttonX = panelX() + PANEL_WIDTH - 100;

        if (mouseX >= buttonX && mouseX <= buttonX + 75) {
            for (int i = 0; i < 3; i++) {
                int y = rowY(i);

                if (mouseY >= y && mouseY <= y + 25) {
                    switch (i) {
                        case 0 -> module.setShowAverageFps(!module.isShowAverageFps());
                        case 1 -> module.setShowOnePercentLow(!module.isShowOnePercentLow());
                        case 2 -> module.setShowHalfPercentLow(!module.isShowHalfPercentLow());
                    }

                    ClientConfig.save();
                    return true;
                }
            }
        }

        int buttonY = panelY() + PANEL_HEIGHT - 38;

        if (mouseX >= panelX() + 25
                && mouseX <= panelX() + PANEL_WIDTH - 25
                && mouseY >= buttonY
                && mouseY <= buttonY + 25) {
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