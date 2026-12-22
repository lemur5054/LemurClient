
package com.lemurclient.client.gui;

import com.lemurclient.client.config.ClientConfig;
import com.lemurclient.client.module.impl.CoordinatesModule;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.MouseButtonEvent;

public class CoordinatesSettingsScreen extends HudModuleSettingsScreen {

    private final CoordinatesModule coordinates;

    public CoordinatesSettingsScreen(CoordinatesModule module, net.minecraft.client.gui.screens.Screen parent) {
        super(module, parent);
        this.coordinates = module;
    }

    @Override
    protected int panelX() {
        return (width - 600) / 2;
    }

    @Override
    protected int panelY() {
        return (height - 340) / 2;
    }

    @Override
    protected int rightX() {
        return panelX() + 326;
    }

    private int optionY(int index) {
        return panelY() + 80 + index * 25;
    }

    private void drawOption(
            GuiGraphics graphics,
            String label,
            String value,
            int y,
            int mouseX,
            int mouseY,
            int valueColor
    ) {
        int x = rightX();
        int buttonWidth = 250;
        int buttonHeight = 22;

        boolean hovered = mouseX >= x
                && mouseX <= x + buttonWidth
                && mouseY >= y
                && mouseY <= y + buttonHeight;

        int background = hovered ? 0xFF303A47 : 0xFF242A33;
        int border = hovered ? 0xFF758397 : 0xFF414955;

        graphics.fill(x, y, x + buttonWidth, y + buttonHeight, background);
        graphics.renderOutline(x, y, buttonWidth, buttonHeight, border);

        graphics.drawString(font, label, x + 8, y + 7, 0xFFE5EAF0);
        graphics.drawString(
                font,
                value,
                x + buttonWidth - font.width(value) - 8,
                y + 7,
                valueColor
        );
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);

        drawOption(
                graphics,
                "X COORDINATE",
                coordinates.isShowX() ? "ON" : "OFF",
                optionY(0),
                mouseX,
                mouseY,
                coordinates.isShowX() ? 0xFFFF5555 : 0xFFAAAAAA
        );

        drawOption(
                graphics,
                "Y COORDINATE",
                coordinates.isShowY() ? "ON" : "OFF",
                optionY(1),
                mouseX,
                mouseY,
                coordinates.isShowY() ? 0xFFFFFF55 : 0xFFAAAAAA
        );

        drawOption(
                graphics,
                "Z COORDINATE",
                coordinates.isShowZ() ? "ON" : "OFF",
                optionY(2),
                mouseX,
                mouseY,
                coordinates.isShowZ() ? 0xFF5599FF : 0xFFAAAAAA
        );
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubleClick) {
        if (click.button() == 0) {
            double mouseX = click.x();
            double mouseY = click.y();

            int x = rightX();
            int buttonWidth = 250;

            for (int i = 0; i < 3; i++) {
                int y = optionY(i);

                if (mouseX >= x && mouseX <= x + buttonWidth
                        && mouseY >= y && mouseY <= y + 22) {

                    switch (i) {
                        case 0 -> coordinates.setShowX(!coordinates.isShowX());
                        case 1 -> coordinates.setShowY(!coordinates.isShowY());
                        case 2 -> coordinates.setShowZ(!coordinates.isShowZ());
                    }

                    ClientConfig.save();
                    return true;
                }
            }
        }

        return super.mouseClicked(click, doubleClick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
