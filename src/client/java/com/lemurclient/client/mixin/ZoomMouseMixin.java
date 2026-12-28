
package com.lemurclient.client.mixin;

import com.lemurclient.client.module.impl.ZoomModule;

import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class ZoomMouseMixin {

    @Inject(
            method = "onScroll",
            at = @At("HEAD"),
            cancellable = true
    )
    private void lemurclient$handleZoomScroll(
            long window,
            double horizontal,
            double vertical,
            CallbackInfo ci
    ) {
        if (Minecraft.getInstance().screen != null) {
            return;
        }

        if (ZoomModule.onMouseScroll(vertical)) {
            ci.cancel();
        }
    }

    @ModifyExpressionValue(
            method = "turnPlayer",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/Options;smoothCamera:Z"
            )
    )
    private boolean lemurclient$enableCinematicCamera(boolean original) {
        return original || (
                ZoomModule.isZooming()
                        && ZoomModule.getCinematicCamera() > 0
        );
    }

    @ModifyArg(
            method = "turnPlayer",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/util/SmoothDouble;getNewDeltaValue(DD)D"
            ),
            index = 1
    )
    private double lemurclient$modifyCinematicSmoothness(double smoother) {
        int strength = ZoomModule.getCinematicCamera();

        if (ZoomModule.isZooming() && strength > 0) {
            return smoother / (strength / 100.0);
        }

        return smoother;
    }
}
