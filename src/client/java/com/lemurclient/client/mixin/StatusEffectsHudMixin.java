package com.lemurclient.client.mixin;

import com.lemurclient.client.module.ModuleManager;
import com.lemurclient.client.module.impl.StatusEffectsModule;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.DeltaTracker;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class StatusEffectsHudMixin {

    @Inject(
            method = "renderEffects",
            at = @At("HEAD"),
            cancellable = true
    )
    private void lemurclient$replaceVanillaEffects(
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

        if (client.screen != null && client.screen.showsActiveEffects()) {
            return;
        }

        ci.cancel();
    }
}