
package com.lemurclient.client.gui;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

public final class SettingsOptionRenderer {

    public static final int WIDTH = 250;
    public static final int HEIGHT = 22;

    private SettingsOptionRenderer() {
    }

    public static void render(
            GuiGraphics graphics,
            Font font,
            String label,
            String value,
            int x,
            int y,
            int mouseX,
            int mouseY,
            int valueColor
    ) {
        boolean hovered = mouseX >= x
                && mouseX <= x + WIDTH
                && mouseY >= y
                && mouseY <= y + HEIGHT;

        int background = hovered ? 0xFF303A47 : 0xFF242A33;
        int border = hovered ? 0xFF758397 : 0xFF414955;

        graphics.fill(x, y, x + WIDTH, y + HEIGHT, background);
        graphics.renderOutline(x, y, WIDTH, HEIGHT, border);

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
                x + WIDTH - font.width(value) - 8,
                y + 7,
                valueColor
        );
    }

    public static void renderBoolean(
            GuiGraphics graphics,
            Font font,
            String label,
            boolean enabled,
            int x,
            int y,
            int mouseX,
            int mouseY
    ) {
        render(
                graphics,
                font,
                label,
                enabled ? "ON" : "OFF",
                x,
                y,
                mouseX,
                mouseY,
                enabled ? 0xFF48D477 : 0xFFAAAAAA
        );
    }

    public static boolean isHovered(
            double mouseX,
            double mouseY,
            int x,
            int y
    ) {
        return mouseX >= x
                && mouseX <= x + WIDTH
                && mouseY >= y
                && mouseY <= y + HEIGHT;
    }
}
