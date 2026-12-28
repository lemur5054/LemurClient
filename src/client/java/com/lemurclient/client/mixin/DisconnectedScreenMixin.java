
package com.lemurclient.client.mixin;

import com.lemurclient.client.module.impl.AutoReconnectModule;
import com.lemurclient.client.reconnect.AutoReconnectButtonState;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.client.multiplayer.ServerData;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DisconnectedScreen.class)
public abstract class DisconnectedScreenMixin {

    @Shadow
    @Final
    private LinearLayout layout;

    @Inject(
            method = "init",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/layouts/LinearLayout;addChild(Lnet/minecraft/client/gui/layouts/LayoutElement;)Lnet/minecraft/client/gui/layouts/LayoutElement;",
                    ordinal = 2
            )
    )
    private void lemurClient$addReconnectButtons(CallbackInfo ci) {
        if (!AutoReconnectModule.isEnabledForReconnect()) {
            return;
        }

        Minecraft client = Minecraft.getInstance();
        ServerData server = AutoReconnectModule.getLastServer();

        if (server == null) {
            return;
        }

        Button reconnectButton = Button.builder(
                Component.literal("Reconnect now")
                        .withStyle(style -> style.withColor(0x55FF55)),
                button -> AutoReconnectModule.reconnectNow(
                        client,
                        (DisconnectedScreen) (Object) this,
                        AutoReconnectModule.getLastServer()
                )
        ).bounds(0, 0, 176, 20).build();

        Button cancelButton = Button.builder(
                Component.literal("×")
                        .withStyle(style -> style.withColor(0xFF5555)),
                button -> AutoReconnectModule.cancelReconnect(
                        client,
                        (DisconnectedScreen) (Object) this
                )
        ).bounds(0, 0, 20, 20).build();

        LinearLayout buttonRow = LinearLayout.horizontal()
                .spacing(4);

        buttonRow.addChild(reconnectButton);
        buttonRow.addChild(cancelButton);

        layout.addChild(buttonRow);

        AutoReconnectButtonState.setButton(reconnectButton);
    }
}
