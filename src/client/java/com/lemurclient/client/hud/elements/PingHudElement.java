
package com.lemurclient.client.hud.elements;

import com.lemurclient.client.hud.HudElement;
import com.lemurclient.client.module.impl.PingModule;
import com.lemurclient.client.network.ServerPingService;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public class PingHudElement extends HudElement {

    public PingHudElement(PingModule module) {
        super(module);
    }

    private String getPingText() {
        int ping = ServerPingService.getPing();

        return ping >= 0
                ? "Ping: " + ping + "ms"
                : "Ping: --";
    }

    @Override
    public int getWidth() {
        return Minecraft.getInstance().font.width(getPingText());
    }

    @Override
    public int getHeight() {
        return Minecraft.getInstance().font.lineHeight;
    }

    @Override
    protected void renderContent(GuiGraphics graphics) {
        graphics.drawString(
                Minecraft.getInstance().font,
                getPingText(),
                0,
                0,
                0xFFFFFFFF,
                true
        );
    }
}
