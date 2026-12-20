
package com.lemurclient.client.mixin;

import com.google.common.collect.Ordering;
import com.lemurclient.client.module.ModuleManager;
import com.lemurclient.client.module.impl.StatusEffectsModule;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.effect.MobEffectInstance;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(Gui.class)
public class StatusEffectsHudMixin {

    @Inject(
            method = "renderEffects",
            at = @At("TAIL")
    )
    private void lemurclient$renderEffectTimers(
            GuiGraphics graphics,
            net.minecraft.client.DeltaTracker deltaTracker,
            CallbackInfo ci
    ) {
        boolean enabled = ModuleManager.getModules().stream()
                .filter(module -> module instanceof StatusEffectsModule)
                .anyMatch(module -> module.isEnabled());

        if (!enabled) {
            return;
        }

        Minecraft client = Minecraft.getInstance();

        if (client.player == null) {
            return;
        }

        if (client.screen != null && client.screen.showsActiveEffects()) {
            return;
        }

        List<MobEffectInstance> effects =
                Ordering.natural().reverse().sortedCopy(
                        client.player.getActiveEffects()
                );

        int beneficialCount = 0;
        int harmfulCount = 0;

        for (MobEffectInstance effect : effects) {
            if (!effect.showIcon()) {
                continue;
            }

            boolean beneficial = effect.getEffect().value().isBeneficial();

            int index = beneficial ? beneficialCount++ : harmfulCount++;
            int x = client.getWindow().getGuiScaledWidth() - 25 * (index + 1);
            int y = beneficial ? 1 : 27;

            String duration = getDuration(effect);
            int durationWidth = client.font.width(duration);

            graphics.drawString(
                    client.font,
                    duration,
                    x + 13 - durationWidth / 2,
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
    }

    private static String getDuration(MobEffectInstance effect) {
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
