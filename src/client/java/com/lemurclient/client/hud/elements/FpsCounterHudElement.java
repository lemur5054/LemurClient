
package com.lemurclient.client.hud.elements;

import com.lemurclient.client.hud.HudElement;
import com.lemurclient.client.module.ClientModule;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public class FpsCounterHudElement extends HudElement {

    public FpsCounterHudElement(ClientModule module) {
        super(module);
    }

    @Override
    public int getWidth() {
        Minecraft client = Minecraft.getInstance();
        return client.font.width("FPS: " + client.getFps());
    }

    @Override
    public int getHeight() {
        return Minecraft.getInstance().font.lineHeight;
    }

    @Override
    protected void renderContent(GuiGraphics graphics) {
        Minecraft client = Minecraft.getInstance();

        graphics.drawString(
                client.font,
                "FPS: " + client.getFps(),
                0,
                0,
                0xFFFFFFFF,
                true
        );
    }
}
