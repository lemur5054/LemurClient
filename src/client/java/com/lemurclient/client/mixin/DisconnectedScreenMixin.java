
package com.lemurclient.client.mixin;

import com.lemurclient.client.module.impl.AutoReconnectModule;
import com.lemurclient.client.reconnect.AutoReconnectButtonState;
import com.lemurclient.client.reconnect.ColoredButton;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.network.chat.Component;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DisconnectedScreen.class)
public abstract class DisconnectedScreenMixin {

    @Unique
    private ColoredButton lemurClient$reconnectButton;

    @Unique
    private ColoredButton lemurClient$cancelButton;

    @Inject(method = "init", at = @At("TAIL"))
    private void lemurClient$addReconnectButtons(CallbackInfo ci) {
        if (!AutoReconnectModule.isEnabledForReconnect()) {
            return;
        }

        Minecraft client = Minecraft.getInstance();
        ServerData server = AutoReconnectModule.getLastServer();

        if (server == null) {
            return;
        }

        Screen screen = (Screen) (Object) this;

        int backButtonY = screen.height / 2 + 60;

        for (GuiEventListener listener : screen.children()) {
            if (listener instanceof AbstractWidget widget) {
                if (widget.getMessage().getString()
                        .equalsIgnoreCase("Back to Server List")) {
                    backButtonY = widget.getY();
                    break;
                }
            }
        }

        int buttonY = backButtonY - 24;
        int rowX = screen.width / 2 - 100;

        lemurClient$reconnectButton = new ColoredButton(
                rowX,
                buttonY,
                176,
                20,
                Component.literal("Reconnect now"),
                button -> AutoReconnectModule.reconnectNow(
                        client,
                        screen,
                        AutoReconnectModule.getLastServer()
                ),
                0xFF55FF55
        );

        lemurClient$cancelButton = new ColoredButton(
                rowX + 180,
                buttonY,
                20,
                20,
                Component.literal("×"),
                button -> AutoReconnectModule.cancelReconnect(
                        client,
                        screen
                ),
                0xFFFF5555
        );

        ((ScreenAccessor) (Object) screen)
                .lemurClient$addRenderableWidget(lemurClient$reconnectButton);

        ((ScreenAccessor) (Object) screen)
                .lemurClient$addRenderableWidget(lemurClient$cancelButton);

        AutoReconnectButtonState.setButton(lemurClient$reconnectButton);
    }
}
