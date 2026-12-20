
package com.lemurclient.client.hud.elements;

import com.lemurclient.client.hud.HudElement;
import com.lemurclient.client.module.impl.StatusEffectsModule;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.world.effect.MobEffectInstance;

public class StatusEffectsHudElement extends HudElement {

    private static final int ICON_SIZE = 18;
    private static final int SLOT_SIZE = 26;
    private static final int HEIGHT = 22;

    public StatusEffectsHudElement(StatusEffectsModule module) {
        super(module);
    }

    @Override
    public int getWidth() {
        Minecraft client = Minecraft.getInstance();

        if (client.player == null) {
            return SLOT_SIZE - 4;
        }

        int count = client.player.getActiveEffects().size();

        return count == 0 ? SLOT_SIZE - 4 : count * SLOT_SIZE - 4;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    protected void renderContent(GuiGraphics graphics) {
        Minecraft client = Minecraft.getInstance();

        if (client.player == null) {
            return;
        }

        int x = 0;

        for (MobEffectInstance effect : client.player.getActiveEffects()) {
            graphics.fill(x, 0, x + 22, 22, 0x80000000);

            graphics.blitSprite(
                    RenderPipelines.GUI_TEXTURED,
                    Gui.getMobEffectSprite(effect.getEffect()),
                    x + 2,
                    2,
                    ICON_SIZE,
                    ICON_SIZE
            );

            String duration = formatDuration(effect.getDuration());
            int textWidth = client.font.width(duration);

            graphics.fill(
                    x + 2,
                    10,
                    x + 20,
                    20,
                    0x99000000
            );

            graphics.drawString(
                    client.font,
                    duration,
                    x + 2 + (18 - textWidth) / 2,
                    18,
                    0xFFFFFFFF,
                    true
            );

            x += SLOT_SIZE;
        }
    }

    private String formatDuration(int ticks) {
        if (ticks < 0) {
            return "∞";
        }

        int totalSeconds = (ticks + 19) / 20;
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;

        return minutes + ":" + (seconds < 10 ? "0" : "") + seconds;
    }
}
