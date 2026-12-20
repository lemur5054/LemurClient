
package com.lemurclient.client.hud.elements;

import com.google.common.collect.Ordering;
import com.lemurclient.client.hud.HudElement;
import com.lemurclient.client.module.impl.StatusEffectsModule;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.world.effect.MobEffectInstance;

import java.util.List;

public class StatusEffectsHudElement extends HudElement {

    private static final int SLOT_SIZE = 24;
    private static final int ICON_SIZE = 18;

    public StatusEffectsHudElement(StatusEffectsModule module) {
        super(module);
    }

    @Override
    public int getWidth() {
        Minecraft client = Minecraft.getInstance();

        if (client.player == null) {
            return SLOT_SIZE;
        }

        int count = 0;

        for (MobEffectInstance effect : client.player.getActiveEffects()) {
            if (effect.showIcon()) {
                count++;
            }
        }

        return Math.max(1, count) * SLOT_SIZE;
    }

    @Override
    public int getHeight() {
        return SLOT_SIZE;
    }

    @Override
    protected void renderContent(GuiGraphics graphics) {
        Minecraft client = Minecraft.getInstance();

        if (client.player == null) {
            return;
        }

        List<MobEffectInstance> effects =
                Ordering.natural().reverse().sortedCopy(
                        client.player.getActiveEffects()
                );

        int x = 0;

        for (MobEffectInstance effect : effects) {
            if (!effect.showIcon()) {
                continue;
            }

            renderEffect(graphics, client, effect, x);
            x += SLOT_SIZE;
        }
    }

    private void renderEffect(
            GuiGraphics graphics,
            Minecraft client,
            MobEffectInstance effect,
            int x
    ) {
        graphics.fill(x, 0, x + 24, 24, 0xFF080A0E);
        graphics.fill(x + 1, 1, x + 23, 23, 0xFF454B55);
        graphics.fill(x + 2, 2, x + 22, 22, 0xFF202630);

        graphics.blitSprite(
                RenderPipelines.GUI_TEXTURED,
                Gui.getMobEffectSprite(effect.getEffect()),
                x + 3,
                3,
                ICON_SIZE,
                ICON_SIZE
        );

        String duration = formatDuration(effect.getDuration());
        int textWidth = client.font.width(duration);

        graphics.drawString(
                client.font,
                duration,
                x + (SLOT_SIZE - textWidth) / 2,
                14,
                0xFFFFFFFF,
                true
        );
    }

    private String formatDuration(int ticks) {
        if (ticks < 0) {
            return "∞";
        }

        int seconds = (ticks + 19) / 20;

        if (seconds >= 86400) {
            return (seconds + 86399) / 86400 + "d";
        }

        if (seconds >= 3600) {
            return (seconds + 3599) / 3600 + "h";
        }

        if (seconds >= 60) {
            return (seconds + 59) / 60 + "m";
        }

        return seconds + "s";
    }
}
