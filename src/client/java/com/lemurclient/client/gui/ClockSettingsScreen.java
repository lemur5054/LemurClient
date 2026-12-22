
package com.lemurclient.client.gui;

import com.lemurclient.client.config.ClientConfig;
import com.lemurclient.client.module.impl.ClockModule;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class ClockSettingsScreen extends HudModuleSettingsScreen {

    private final ClockModule clock;

    public ClockSettingsScreen(ClockModule module, net.minecraft.client.gui.screens.Screen parent) {
        super(module, parent);
        this.clock = module;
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
            int mouseY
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

        graphics.drawString(
                font,
                label,
                x + 8,
                y + 7,
                0xFFE5EAF0
        );

        graphics.drawString(
                font,
                value,
                x + buttonWidth - font.width(value) - 8,
                y + 7,
                0xFF48D477
        );
    }

    @Override
    public void render(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float delta
    ) {
        super.render(graphics, mouseX, mouseY, delta);

        drawOption(
                graphics,
                "IRL TIME",
                clock.isShowRealTime() ? "ON" : "OFF",
                optionY(0),
                mouseX,
                mouseY
        );

        drawOption(
                graphics,
                "MINECRAFT TIME",
                clock.isShowMinecraftTime() ? "ON" : "OFF",
                optionY(1),
                mouseX,
                mouseY
        );

        drawOption(
                graphics,
                "VILLAGER STATUS",
                clock.isShowVillagerStatus() ? "ON" : "OFF",
                optionY(2),
                mouseX,
                mouseY
        );

        drawOption(
                graphics,
                "TIME FORMAT",
                clock.isUse24HourTime() ? "24 HOUR" : "12 HOUR",
                optionY(3),
                mouseX,
                mouseY
        );
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubleClick) {
        if (click.button() == 0) {
            double mouseX = click.x();
            double mouseY = click.y();

            int x = rightX();

            for (int i = 0; i < 4; i++) {
                int y = optionY(i);

                if (mouseX >= x
                        && mouseX <= x + 250
                        && mouseY >= y
                        && mouseY <= y + 22) {

                    switch (i) {
                        case 0 -> clock.setShowRealTime(!clock.isShowRealTime());
                        case 1 -> clock.setShowMinecraftTime(!clock.isShowMinecraftTime());
                        case 2 -> clock.setShowVillagerStatus(!clock.isShowVillagerStatus());
                        case 3 -> clock.setUse24HourTime(!clock.isUse24HourTime());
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
