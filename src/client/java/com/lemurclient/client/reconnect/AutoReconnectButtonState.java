
package com.lemurclient.client.reconnect;

import com.lemurclient.client.module.impl.AutoReconnectModule;

import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public final class AutoReconnectButtonState {

    private static Button button;

    private AutoReconnectButtonState() {
    }

    public static void setButton(Button reconnectButton) {
        button = reconnectButton;
        update();
    }

    public static void update() {
        if (button == null) {
            return;
        }

        if (AutoReconnectModule.isReconnectCancelled()
                || !AutoReconnectModule.hasAttemptsRemaining()) {
            button.setMessage(Component.literal("Reconnect now"));
            return;
        }

        button.setMessage(Component.literal(
                "Reconnecting in "
                        + AutoReconnectModule.getCountdownSeconds()
                        + " seconds..."
        ));
    }

    public static void clear() {
        button = null;
    }
}
