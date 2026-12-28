
package com.lemurclient.client.gui;

import com.lemurclient.client.config.ClientConfig;
import com.lemurclient.client.module.impl.ZoomModule;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class ZoomSettingsScreen extends Screen {

    private final Screen parent;

    private boolean listeningForKey;
    private boolean draggingInitialZoom;
    private boolean draggingZoomSpeed;

    private static final int PANEL_WIDTH = 380;
    private static final int PANEL_HEIGHT = 250;

    public ZoomSettingsScreen(Screen parent) {
        super(Component.literal("Zoom Options"));
        this.parent = parent;
    }

    private int panelX() {
        return (width - PANEL_WIDTH) / 2;
    }

    private int panelY() {
        return (height - PANEL_HEIGHT) / 2;
    }

    private boolean inside(double mouseX, double mouseY, int x, int y, int w, int h) {
        return mouseX >= x && mouseX <= x + w
                && mouseY >= y && mouseY <= y + h;
    }

    private void drawButton(
            GuiGraphics graphics,
            String label,
            int x,
            int y,
            int w,
            int h,
            boolean hovered
    ) {
        graphics.fill(
                x, y, x + w, y + h,
                hovered ? 0xFF303A47 : 0xFF242A33
        );
        graphics.renderOutline(
                x, y, w, h,
                hovered ? 0xFF758397 : 0xFF414955
        );
        graphics.drawCenteredString(
                font,
                label,
                x + w / 2,
                y + (h - 8) / 2,
                0xFFF5F7FA
        );
    }

    private void renderSlider(
            GuiGraphics graphics,
            int x,
            int y,
            int w,
            float progress
    ) {
        int start = x + 5;
        int end = x + w - 5;
        int knob = start + Math.round((end - start) * progress);

        graphics.fill(start, y, end, y + 6, 0xFF303A47);
        graphics.fill(start, y, knob, y + 6, 0xFF279B55);
        graphics.fill(knob - 5, y - 4, knob + 5, y + 10, 0xFFFFFFFF);
    }

    private void updateInitialZoom(double mouseX) {
        float progress = (float) Math.max(0.0, Math.min(
                1.0,
                (mouseX - (panelX() + 30)) / 320.0
        ));

        ZoomModule.setInitialZoom(1.0F + progress * 19.0F);
        ClientConfig.save();
    }

    private void updateZoomSpeed(double mouseX) {
        float progress = (float) Math.max(0.0, Math.min(
                1.0,
                (mouseX - (panelX() + 30)) / 320.0
        ));

        ZoomModule.setZoomSpeed(0.1F + progress * 1.9F);
        ClientConfig.save();
    }

    @Override
    public void render(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float delta
    ) {
        graphics.fill(0, 0, width, height, 0x99080B10);

        int x = panelX();
        int y = panelY();

        graphics.fill(x, y, x + PANEL_WIDTH, y + PANEL_HEIGHT, 0xFF454B56);
        graphics.fill(
                x + 1, y + 1,
                x + PANEL_WIDTH - 1, y + PANEL_HEIGHT - 1,
                0xFF171B21
        );

        graphics.drawCenteredString(
                font,
                "ZOOM OPTIONS",
                width / 2,
                y + 14,
                0xFFF5F7FA
        );

        graphics.drawString(font, "Initial Zoom", x + 25, y + 53, 0xFF9DA7B5);
        graphics.drawString(
                font,
                String.format("%.1fx", ZoomModule.getInitialZoom()),
                x + PANEL_WIDTH - 65,
                y + 53,
                0xFFE5EAF0
        );

        renderSlider(
                graphics,
                x + 25,
                y + 75,
                330,
                (ZoomModule.getInitialZoom() - 1.0F) / 19.0F
        );

        graphics.drawString(font, "Zoom Speed", x + 25, y + 100, 0xFF9DA7B5);
        graphics.drawString(
                font,
                String.format("%.1f", ZoomModule.getZoomSpeed()),
                x + PANEL_WIDTH - 65,
                y + 100,
                0xFFE5EAF0
        );

        renderSlider(
                graphics,
                x + 25,
                y + 122,
                330,
                (ZoomModule.getZoomSpeed() - 0.1F) / 1.9F
        );

        graphics.drawString(font, "Camera Smoothing", x + 25, y + 151, 0xFF9DA7B5);

        drawButton(
                graphics,
                ZoomModule.isCameraSmoothing() ? "ON" : "OFF",
                x + PANEL_WIDTH - 105,
                y + 143,
                80,
                25,
                inside(mouseX, mouseY, x + PANEL_WIDTH - 105, y + 143, 80, 25)
        );

        graphics.drawString(font, "Zoom Keybind", x + 25, y + 184, 0xFF9DA7B5);

        KeyMapping key = ZoomModule.getZoomKey();
        String keyName = listeningForKey
                ? "Press a key..."
                : key == null
                ? "Unbound"
                : key.getTranslatedKeyMessage().getString();

        drawButton(
                graphics,
                keyName,
                x + 145,
                y + 176,
                210,
                25,
                inside(mouseX, mouseY, x + 145, y + 176, 210, 25)
        );

        drawButton(
                graphics,
                "BACK",
                x + 25,
                y + PANEL_HEIGHT - 39,
                330,
                25,
                inside(mouseX, mouseY, x + 25, y + PANEL_HEIGHT - 39, 330, 25)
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

        int x = panelX();
        int y = panelY();

        if (inside(mouseX, mouseY, x + 25, y + 71, 330, 18)) {
            draggingInitialZoom = true;
            updateInitialZoom(mouseX);
            return true;
        }

        if (inside(mouseX, mouseY, x + 25, y + 118, 330, 18)) {
            draggingZoomSpeed = true;
            updateZoomSpeed(mouseX);
            return true;
        }

        if (inside(mouseX, mouseY, x + PANEL_WIDTH - 105, y + 143, 80, 25)) {
            ZoomModule.setCameraSmoothing(!ZoomModule.isCameraSmoothing());
            ClientConfig.save();
            return true;
        }

        if (inside(mouseX, mouseY, x + 145, y + 176, 210, 25)) {
            listeningForKey = true;
            return true;
        }

        if (inside(mouseX, mouseY, x + 25, y + PANEL_HEIGHT - 39, 330, 25)) {
            ClientConfig.save();
            minecraft.setScreen(parent);
            return true;
        }

        return super.mouseClicked(click, doubleClick);
    }

    @Override
    public boolean mouseDragged(
            MouseButtonEvent click,
            double dragX,
            double dragY
    ) {
        if (draggingInitialZoom) {
            updateInitialZoom(click.x());
            return true;
        }

        if (draggingZoomSpeed) {
            updateZoomSpeed(click.x());
            return true;
        }

        return super.mouseDragged(click, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent click) {
        if (click.button() == 0) {
            draggingInitialZoom = false;
            draggingZoomSpeed = false;
            ClientConfig.save();
        }

        return super.mouseReleased(click);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (listeningForKey) {
            KeyMapping key = ZoomModule.getZoomKey();

            if (key != null) {
                InputConstants.Key pressedKey = InputConstants.getKey(event);
                key.setKey(pressedKey);
                KeyMapping.resetMapping();
                minecraft.options.save();
            }

            listeningForKey = false;
            ClientConfig.save();
            return true;
        }

        return super.keyPressed(event);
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
