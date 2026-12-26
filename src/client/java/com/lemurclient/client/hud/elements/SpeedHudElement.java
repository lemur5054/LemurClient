package com.lemurclient.client.hud.elements;

import com.lemurclient.client.hud.HudElement;
import com.lemurclient.client.module.impl.SpeedModule;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;

import java.util.Locale;

public class SpeedHudElement extends HudElement {

    public SpeedHudElement(SpeedModule module) {
        super(module);
    }

    private String getSpeedText() {
        Minecraft client = Minecraft.getInstance();
        Player player = client.player;

        if (player == null) {
            return "0.00 BPS";
        }

        double x = player.getDeltaMovement().x;
        double z = player.getDeltaMovement().z;
        double speed = Math.sqrt(x * x + z * z) * 20.0;

        return String.format(Locale.ROOT, "%.2f BPS", speed);
    }

    @Override
    public int getWidth() {
        return Minecraft.getInstance().font.width("99.99 BPS");
    }

    @Override
    public int getHeight() {
        return Minecraft.getInstance().font.lineHeight;
    }

    @Override
    protected void renderContent(GuiGraphics graphics) {
        graphics.drawString(
                Minecraft.getInstance().font,
                getSpeedText(),
                0,
                0,
                0xFFFFFFFF,
                true
        );
    }
}