
package com.lemurclient.client.mixin;

import com.google.common.collect.Ordering;
import com.lemurclient.client.module.ModuleManager;
import com.lemurclient.client.module.impl.StatusEffectsModule;

import net.minecraft.client.Minecraft;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.effect.MobEffectInstance;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class StatusEffectsHudMixin {

    @Inject(
            method = "renderEffects",
            at = @At("TAIL")
    )
    private void lemurclient$renderEffectTimers(
            GuiGraphics graphics,
            DeltaTracker deltaTracker,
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

        int beneficialCount = 0;
        int harmfulCount = 0;

        for (MobEffectInstance effect :
                Ordering.natural().reverse().sortedCopy(
                        client.player.getActiveEffects()
                )) {

            if (!effect.showIcon()) {
                continue;
            }

            int x;
            int y = 1;

            if (client.isDemo()) {
                y += 15;
            }

            if (effect.getEffect().value().isBeneficial()) {
                beneficialCount++;
                x = graphics.guiWidth() - 25 * beneficialCount;
            } else {
                harmfulCount++;
                x = graphics.guiWidth() - 25 * harmfulCount;
                y += 26;
            }

            String duration = getDuration(effect);
            int textWidth = client.font.width(duration);

            graphics.drawString(
                    client.font,
                    duration,
                    x + (24 - textWidth) / 2,
                    y + 14,
                    0xFFFFFFFF,
                    true
            );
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
