
package com.lemurclient.client.gui;

import com.lemurclient.client.config.ClientConfig;
import com.lemurclient.client.module.impl.FpsCounterModule;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.MouseButtonEvent;

public class FpsSettingsScreen extends HudModuleSettingsScreen {

    private final FpsCounterModule fps;

    public FpsSettingsScreen(
            FpsCounterModule module,
            net.minecraft.client.gui.screens.Screen parent
    ) {
        super(module, parent);
        this.fps = module;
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

    @Override
    protected void renderModuleOptions(
            GuiGraphics graphics,
            int mouseX,
            int mouseY
    ) {
    }

    private int optionY(int index) {
        return panelY() + 45 + index * 25;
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
                graphics, font, "AVERAGE FPS",
                fps.isShowAverageFps(),
                rightX(), optionY(0), mouseX, mouseY
        );

        SettingsOptionRenderer.renderBoolean(
                graphics, font, "1% LOW FPS",
                fps.isShowOnePercentLow(),
                rightX(), optionY(1), mouseX, mouseY
        );

        SettingsOptionRenderer.renderBoolean(
                graphics, font, "0.5% LOW FPS",
                fps.isShowHalfPercentLow(),
                rightX(), optionY(2), mouseX, mouseY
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
                        case 0 -> fps.setShowAverageFps(!fps.isShowAverageFps());
                        case 1 -> fps.setShowOnePercentLow(!fps.isShowOnePercentLow());
                        case 2 -> fps.setShowHalfPercentLow(!fps.isShowHalfPercentLow());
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
