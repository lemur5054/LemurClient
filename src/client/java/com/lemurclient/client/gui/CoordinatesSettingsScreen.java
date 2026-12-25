
package com.lemurclient.client.gui;

import com.lemurclient.client.config.ClientConfig;
import com.lemurclient.client.module.impl.CoordinatesModule;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.MouseButtonEvent;

public class CoordinatesSettingsScreen extends HudModuleSettingsScreen {

    private final CoordinatesModule coordinates;

    public CoordinatesSettingsScreen(
            CoordinatesModule module,
            net.minecraft.client.gui.screens.Screen parent
    ) {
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
        return panelY() + 80 + index * 26;
    }

    @Override
    protected void renderModuleOptions(
            GuiGraphics graphics,
            int mouseX,
            int mouseY
    ) {
    }

    @Override
    public void render(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float delta
    ) {
        super.render(graphics, mouseX, mouseY, delta);

        SettingsOptionRenderer.render(
                graphics, font, "X COORDINATE",
                coordinates.isShowX() ? "ON" : "OFF",
                rightX(), optionY(0), mouseX, mouseY,
                coordinates.isShowX() ? 0xFFFF5555 : 0xFFAAAAAA
        );

        SettingsOptionRenderer.render(
                graphics, font, "Y COORDINATE",
                coordinates.isShowY() ? "ON" : "OFF",
                rightX(), optionY(1), mouseX, mouseY,
                coordinates.isShowY() ? 0xFFFFFF55 : 0xFFAAAAAA
        );

        SettingsOptionRenderer.render(
                graphics, font, "Z COORDINATE",
                coordinates.isShowZ() ? "ON" : "OFF",
                rightX(), optionY(2), mouseX, mouseY,
                coordinates.isShowZ() ? 0xFF5599FF : 0xFFAAAAAA
        );
    }

    @Override
    public boolean mouseClicked(
            MouseButtonEvent click,
            boolean doubleClick
    ) {
        if (click.button() == 0) {
            double mouseX = click.x();
            double mouseY = click.y();

            for (int i = 0; i < 3; i++) {
                if (SettingsOptionRenderer.isHovered(
                        mouseX,
                        mouseY,
                        rightX(),
                        optionY(i)
                )) {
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
