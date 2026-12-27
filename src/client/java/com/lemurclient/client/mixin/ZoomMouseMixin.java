
package com.lemurclient.client.mixin;

import com.lemurclient.client.module.impl.ZoomModule;

import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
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
}
