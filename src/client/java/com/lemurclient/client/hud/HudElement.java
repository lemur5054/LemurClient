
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
        return config.getX(screenWidth, (int) (getWidth() * config.getScale()));
    }

    public int getRenderY(int screenHeight) {
        return config.getY(screenHeight, (int) (getHeight() * config.getScale()));
    }

    public int getScaledWidth() {
        return (int) (getWidth() * config.getScale());
    }

    public int getScaledHeight() {
        return (int) (getHeight() * config.getScale());
    }

    public void render(GuiGraphics graphics, int screenWidth, int screenHeight) {
        if (!module.isEnabled()) {
            return;
        }

        float scale = config.getScale();

        graphics.pose().pushMatrix();
        graphics.pose().translate(
                getRenderX(screenWidth),
                getRenderY(screenHeight)
        );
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
