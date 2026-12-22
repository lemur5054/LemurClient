
package com.lemurclient.client.gui;

import com.lemurclient.client.config.ClientConfig;
import com.lemurclient.client.module.impl.FpsCounterModule;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.MouseButtonEvent;

public class FpsSettingsScreen extends HudModuleSettingsScreen {

    private final FpsCounterModule fps;

    public FpsSettingsScreen(FpsCounterModule module, net.minecraft.client.gui.screens.Screen parent) {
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

    private int optionY(int index) {
        return panelY() + 80 + index * 25;
    }

    private void drawOption(
            GuiGraphics graphics,
            String label,
            boolean enabled,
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

        graphics.drawString(font, label, x + 8, y + 7, 0xFFE5EAF0);

        String value = enabled ? "ON" : "OFF";

        graphics.drawString(
                font,
                value,
                x + buttonWidth - font.width(value) - 8,
                y + 7,
                enabled ? 0xFF48D477 : 0xFFAAAAAA
        );
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);

        drawOption(graphics, "AVERAGE FPS", fps.isShowAverageFps(), optionY(0), mouseX, mouseY);
        drawOption(graphics, "1% LOW FPS", fps.isShowOnePercentLow(), optionY(1), mouseX, mouseY);
        drawOption(graphics, "0.5% LOW FPS", fps.isShowHalfPercentLow(), optionY(2), mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubleClick) {
        if (click.button() == 0) {
            double mouseX = click.x();
            double mouseY = click.y();

            int x = rightX();

            for (int i = 0; i < 3; i++) {
                int y = optionY(i);

                if (mouseX >= x && mouseX <= x + 250
                        && mouseY >= y && mouseY <= y + 22) {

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
