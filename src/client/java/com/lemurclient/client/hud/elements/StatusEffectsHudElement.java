package com.lemurclient.client.hud.elements;

import com.google.common.collect.Ordering;
import com.lemurclient.client.hud.HudElement;
import com.lemurclient.client.module.impl.StatusEffectsModule;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.world.effect.MobEffectInstance;

import java.util.ArrayList;
import java.util.List;

public class StatusEffectsHudElement extends HudElement {

    private static final int SLOT_WIDTH = 25;
    private static final int SLOT_HEIGHT = 25;
    private static final int ICON_SIZE = 18;

    public StatusEffectsHudElement(StatusEffectsModule module) {
        super(module);
    }

    private List<MobEffectInstance> getEffects() {
        Minecraft client = Minecraft.getInstance();

        if (client.player == null) {
            return List.of();
        }

        List<MobEffectInstance> effects =
                Ordering.natural().reverse().sortedCopy(
                        client.player.getActiveEffects()
                );

        return effects.stream()
                .filter(MobEffectInstance::showIcon)
                .toList();
    }

    private List<MobEffectInstance> getBeneficialEffects() {
        return getEffects().stream()
                .filter(effect -> effect.getEffect().value().isBeneficial())
                .toList();
    }

    private List<MobEffectInstance> getHarmfulEffects() {
        return getEffects().stream()
                .filter(effect -> !effect.getEffect().value().isBeneficial())
                .toList();
    }

    @Override
    public int getWidth() {
        if (getConfig().isSingleLine()) {
            return Math.max(SLOT_WIDTH, getEffects().size() * SLOT_WIDTH);
        }

        return Math.max(
                SLOT_WIDTH,
                Math.max(
                        getBeneficialEffects().size(),
                        getHarmfulEffects().size()
                ) * SLOT_WIDTH
        );
    }

    @Override
    public int getHeight() {
        if (getConfig().isSingleLine()) {
            return SLOT_HEIGHT;
        }

        return SLOT_HEIGHT * 2;
    }

    @Override
    protected void renderContent(GuiGraphics graphics) {
        List<MobEffectInstance> effects = getEffects();

        if (getConfig().isSingleLine()) {
            renderRow(graphics, effects, 0);
            return;
        }

        List<MobEffectInstance> beneficial = new ArrayList<>();
        List<MobEffectInstance> harmful = new ArrayList<>();

        for (MobEffectInstance effect : effects) {
            if (effect.getEffect().value().isBeneficial()) {
                beneficial.add(effect);
            } else {
                harmful.add(effect);
            }
        }

        renderRow(graphics, beneficial, 0);
        renderRow(graphics, harmful, SLOT_HEIGHT);
    }

    private void renderRow(
            GuiGraphics graphics,
            List<MobEffectInstance> effects,
            int y
    ) {
        Minecraft client = Minecraft.getInstance();

        for (int i = 0; i < effects.size(); i++) {
            renderEffect(
                    graphics,
                    client,
                    effects.get(i),
                    i * SLOT_WIDTH,
                    y
            );
        }
    }

    private void renderEffect(
            GuiGraphics graphics,
            Minecraft client,
            MobEffectInstance effect,
            int x,
            int y
    ) {
        graphics.blitSprite(
                RenderPipelines.GUI_TEXTURED,
                Gui.getMobEffectSprite(effect.getEffect()),
                x + 3,
                y + 3,
                ICON_SIZE,
                ICON_SIZE
        );

        String duration = getDuration(effect);
        int durationWidth = client.font.width(duration);

        graphics.drawString(
                client.font,
                duration,
                x + (SLOT_WIDTH - durationWidth) / 2,
                y + 14,
                0x99FFFFFF,
                true
        );

        int amplifier = effect.getAmplifier();

        if (amplifier > 0) {
            String amplifierText = amplifier < 9
                    ? net.minecraft.network.chat.Component.translatable(
                    "enchantment.level." + (amplifier + 1)
            ).getString()
                    : "**";

            int amplifierWidth = client.font.width(amplifierText);

            graphics.drawString(
                    client.font,
                    amplifierText,
                    x + 22 - amplifierWidth,
                    y + 3,
                    0x99FFFFFF,
                    true
            );
        }
    }

    private String getDuration(MobEffectInstance effect) {
        if (effect.isInfiniteDuration()) {
            return "∞";
        }

        int seconds = effect.getDuration() / 20;

        if (seconds >= 86400) {
            return seconds / 86400 + "d";
        }

        if (seconds >= 3600) {
            return seconds / 3600 + "h";
        }

        if (seconds >= 60) {
            return seconds / 60 + "m";
        }

        return String.valueOf(seconds);
    }
}