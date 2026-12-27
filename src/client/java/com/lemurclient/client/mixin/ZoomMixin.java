
package com.lemurclient.client.mixin;

import com.lemurclient.client.module.impl.ZoomModule;

import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class ZoomMixin {

    @Inject(
            method = "getFov",
            at = @At("RETURN"),
            cancellable = true
    )
    private void lemurclient$applyZoom(
            Camera camera,
            float tickProgress,
            boolean changingFov,
            CallbackInfoReturnable<Float> cir
    ) {
        float zoom = ZoomModule.getZoomFactor();

        if (zoom > 1.0F) {
            cir.setReturnValue(cir.getReturnValue() / zoom);
        }
    }
}
