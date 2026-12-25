
package com.lemurclient.client.gui;

import com.lemurclient.client.config.ClientConfig;
import com.lemurclient.client.module.impl.ClockModule;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.MouseButtonEvent;

public class ClockSettingsScreen extends HudModuleSettingsScreen {

    private final ClockModule clock;

    public ClockSettingsScreen(
            ClockModule module,
            net.minecraft.client.gui.screens.Screen parent
    ) {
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

        SettingsOptionRenderer.renderBoolean(
                graphics, font, "IRL TIME",
                clock.isShowRealTime(),
                rightX(), optionY(0), mouseX, mouseY
        );

        SettingsOptionRenderer.renderBoolean(
                graphics, font, "MINECRAFT TIME",
                clock.isShowMinecraftTime(),
                rightX(), optionY(1), mouseX, mouseY
        );

        SettingsOptionRenderer.renderBoolean(
                graphics, font, "VILLAGER STATUS",
                clock.isShowVillagerStatus(),
                rightX(), optionY(2), mouseX, mouseY
        );

        SettingsOptionRenderer.render(
                graphics,
                font,
                "TIME FORMAT",
                clock.isUse24HourTime() ? "24 HOUR" : "12 HOUR",
                rightX(),
                optionY(3),
                mouseX,
                mouseY,
                0xFF48D477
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

            for (int i = 0; i < 4; i++) {
                if (SettingsOptionRenderer.isHovered(
                        mouseX,
                        mouseY,
                        rightX(),
                        optionY(i)
                )) {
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
