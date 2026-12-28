
package com.lemurclient.client.hud;

import com.lemurclient.client.module.ClientModule;
import net.minecraft.client.gui.GuiGraphics;

public abstract class HudElement {

    private final ClientModule module;
    private final HudElementConfig config;

    protected HudElement(ClientModule module) {
        this.module = module;
        this.config = new HudElementConfig();
    }

    public ClientModule getModule() {
        return module;
    }

    public HudElementConfig getConfig() {
        return config;
    }

    public int getRenderX(int screenWidth) {
        return config.getX(screenWidth, getScaledWidth());
    }

    public int getRenderY(int screenHeight) {
        return config.getY(screenHeight, getScaledHeight());
    }

    public int getScaledWidth() {
        return (int) (getWidth() * config.getScale());
    }

    public int getScaledHeight() {
        return (int) (getHeight() * config.getScale());
    }

    public void render(GuiGraphics graphics, int screenWidth, int screenHeight) {
        renderAt(
                graphics,
                getRenderX(screenWidth),
                getRenderY(screenHeight)
        );
    }

    public void renderAt(GuiGraphics graphics, int x, int y) {
        if (!module.isEnabled()) {
            return;
        }

        float scale = config.getScale();

        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(scale, scale);

        if (config.hasBackground()) {
            graphics.fill(0, 0, getWidth(), getHeight(), 0x80000000);
        }

        renderContent(graphics);

        graphics.pose().popMatrix();
    }

    public void renderPreview(GuiGraphics graphics) {
        renderContent(graphics);
    }

    public abstract int getWidth();

    public abstract int getHeight();

    protected abstract void renderContent(GuiGraphics graphics);
}
