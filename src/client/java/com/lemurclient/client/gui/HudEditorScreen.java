
package com.lemurclient.client.gui;

import com.lemurclient.client.hud.HudAnchor;
import com.lemurclient.client.hud.HudElement;
import com.lemurclient.client.hud.HudManager;
import com.lemurclient.client.module.ClientModule;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class HudEditorScreen extends Screen {

    private final ClientModule targetModule;

    private HudElement selectedElement;
    private boolean dragging;

    public HudEditorScreen() {
        this(null);
    }

    public HudEditorScreen(ClientModule targetModule) {
        super(Component.literal("Lemur Client HUD Editor"));
        this.targetModule = targetModule;
    }

    private boolean isVisible(HudElement element) {
        return element.getModule().isEnabled()
                && (targetModule == null
                || element.getModule() == targetModule);
    }

    @Override
    public void render(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float delta
    ) {
        renderBackground(graphics, mouseX, mouseY, delta);

        for (HudElement element : HudManager.getElements()) {
            if (isVisible(element)) {
                element.render(graphics, width, height);
            }
        }

        if (selectedElement != null && isVisible(selectedElement)) {
            int x = selectedElement.getRenderX(width);
            int y = selectedElement.getRenderY(height);
            int w = selectedElement.getScaledWidth();
            int h = selectedElement.getScaledHeight();

            graphics.fill(x - 1, y - 1, x + w + 1, y, 0xFFFFFFFF);
            graphics.fill(x - 1, y + h, x + w + 1, y + h + 1, 0xFFFFFFFF);
            graphics.fill(x - 1, y, x, y + h, 0xFFFFFFFF);
            graphics.fill(x + w, y, x + w + 1, y + h, 0xFFFFFFFF);
        }

        graphics.drawCenteredString(
                font,
                targetModule == null
                        ? "HUD EDITOR - Drag elements to move them"
                        : targetModule.getName() + " - Drag to move",
                width / 2,
                12,
                0xFFFFFFFF
        );

        graphics.drawCenteredString(
                font,
                "Press ESC to close",
                width / 2,
                height - 20,
                0xFFAAAAAA
        );

        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubleClick) {
        if (click.button() == 0) {
            double mouseX = click.x();
            double mouseY = click.y();

            for (int i = HudManager.getElements().size() - 1; i >= 0; i--) {
                HudElement element = HudManager.getElements().get(i);

                if (!isVisible(element)) {
                    continue;
                }

                int x = element.getRenderX(width);
                int y = element.getRenderY(height);
                int w = element.getScaledWidth();
                int h = element.getScaledHeight();

                if (mouseX >= x && mouseX <= x + w
                        && mouseY >= y && mouseY <= y + h) {

                    selectedElement = element;
                    dragging = true;

                    element.getConfig().setAnchor(HudAnchor.TOP_LEFT);
                    element.getConfig().setOffsetX(x);
                    element.getConfig().setOffsetY(y);

                    return true;
                }
            }

            selectedElement = null;
        }

        return super.mouseClicked(click, doubleClick);
    }

    @Override
    public boolean mouseDragged(
            MouseButtonEvent click,
            double dragX,
            double dragY
    ) {
        if (dragging && selectedElement != null) {
            selectedElement.getConfig().setOffsetX(
                    selectedElement.getConfig().getOffsetX()
                            + (int) Math.round(dragX)
            );

            selectedElement.getConfig().setOffsetY(
                    selectedElement.getConfig().getOffsetY()
                            + (int) Math.round(dragY)
            );

            return true;
        }

        return super.mouseDragged(click, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent click) {
        if (click.button() == 0) {
            dragging = false;
        }

        return super.mouseReleased(click);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
