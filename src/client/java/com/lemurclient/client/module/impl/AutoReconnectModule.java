
package com.lemurclient.client.module.impl;

import com.lemurclient.client.reconnect.AutoReconnectButtonState;
import com.lemurclient.client.module.ClientModule;
import com.lemurclient.client.module.ModuleCategory;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;

public class AutoReconnectModule extends ClientModule {

    private static final int[] RETRY_DELAYS = {3, 10, 30, 60};

    private static AutoReconnectModule instance;

    private static ServerData lastServer;
    private static Screen activeDisconnectedScreen;

    private static int retryAttempt;
    private static int countdownTicks;
    private static int reconnectDelaySeconds = 5;

    private static boolean reconnectCancelled;

    public AutoReconnectModule() {
        super(
                "Auto Reconnect",
                "Automatically reconnect after being disconnected",
                ModuleCategory.UTILITY
        );

        instance = this;
    }

    public static int getReconnectDelaySeconds() {
        return reconnectDelaySeconds;
    }

    public static void setReconnectDelaySeconds(int seconds) {
        reconnectDelaySeconds = Math.max(1, Math.min(60, seconds));
    }

    public static void resetOptions() {
        reconnectDelaySeconds = 5;
        reset();
    }

    public static ServerData getLastServer() {
        return lastServer;
    }

    public static int getRetryAttempt() {
        return retryAttempt;
    }

    public static int getCountdownSeconds() {
        return (countdownTicks + 19) / 20;
    }

    public static int getNextDelaySeconds() {
        if (retryAttempt >= RETRY_DELAYS.length) {
            return 0;
        }

        return RETRY_DELAYS[retryAttempt];
    }

    public static int getMaximumAttempts() {
        return RETRY_DELAYS.length;
    }

    public static boolean hasAttemptsRemaining() {
        return retryAttempt < RETRY_DELAYS.length;
    }

    public static boolean isReconnectCancelled() {
        return reconnectCancelled;
    }

    public static boolean isEnabledForReconnect() {
        return instance != null && instance.isEnabled();
    }

    public static void onJoin(Minecraft client) {
        reset();
        lastServer = client.getCurrentServer();
    }

    public static void tick(Minecraft client) {
        if (instance == null || !instance.isEnabled()) {
            reset();
            AutoReconnectButtonState.clear();
            return;
        }

        ServerData currentServer = client.getCurrentServer();

        if (currentServer != null) {
            lastServer = currentServer;
        }

        if (!(client.screen instanceof DisconnectedScreen)) {
            AutoReconnectButtonState.clear();
            return;
        }

        Screen disconnectedScreen = client.screen;

        if (disconnectedScreen != activeDisconnectedScreen) {
            activeDisconnectedScreen = disconnectedScreen;
            reconnectCancelled = false;

            if (lastServer == null) {
                countdownTicks = 0;
                AutoReconnectButtonState.update();
                return;
            }

            if (hasAttemptsRemaining()) {
                countdownTicks = getNextDelaySeconds() * 20;
            } else {
                countdownTicks = 0;
            }
        }

        AutoReconnectButtonState.update();

        if (reconnectCancelled || !hasAttemptsRemaining()) {
            return;
        }

        if (countdownTicks > 0) {
            countdownTicks--;
        }

        AutoReconnectButtonState.update();

        if (countdownTicks <= 0) {
            beginAutomaticReconnect(
                    client,
                    disconnectedScreen,
                    lastServer
            );
        }
    }

    public static void reconnectNow(
            Minecraft client,
            Screen parent,
            ServerData server
    ) {
        if (server == null) {
            return;
        }

        activeDisconnectedScreen = null;
        countdownTicks = 0;
        reconnectCancelled = false;
        lastServer = server;

        AutoReconnectButtonState.clear();

        ConnectScreen.startConnecting(
                parent,
                client,
                ServerAddress.parseString(server.ip),
                server,
                false,
                null
        );
    }

    public static void beginAutomaticReconnect(
            Minecraft client,
            Screen parent,
            ServerData server
    ) {
        if (!hasAttemptsRemaining() || server == null) {
            return;
        }

        retryAttempt++;

        reconnectNow(client, parent, server);
    }

    public static void cancelReconnect(
            Minecraft client,
            Screen parent
    ) {
        activeDisconnectedScreen = parent;
        countdownTicks = 0;
        reconnectCancelled = true;

        AutoReconnectButtonState.update();
    }

    public static void returnToServerList(Minecraft client) {
        reset();

        AutoReconnectButtonState.clear();

        client.setScreen(
                new net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen(
                        new net.minecraft.client.gui.screens.TitleScreen()
                )
        );
    }

    public static void reset() {
        lastServer = null;
        activeDisconnectedScreen = null;
        retryAttempt = 0;
        countdownTicks = 0;
        reconnectCancelled = false;
    }

    @Override
    protected void onDisable() {
        reset();
        AutoReconnectButtonState.clear();
    }
}
