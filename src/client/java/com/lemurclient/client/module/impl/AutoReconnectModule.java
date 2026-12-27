package com.lemurclient.client.module.impl;

import com.lemurclient.client.module.ClientModule;
import com.lemurclient.client.module.ModuleCategory;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;

public class AutoReconnectModule extends ClientModule {

    private static final int DEFAULT_DELAY_SECONDS = 5;
    private static final int MIN_DELAY_SECONDS = 1;
    private static final int MAX_DELAY_SECONDS = 60;

    private static AutoReconnectModule instance;
    private static Screen lastDisconnectedScreen;
    private static int ticksUntilReconnect;

    private static int reconnectDelaySeconds = DEFAULT_DELAY_SECONDS;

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
        reconnectDelaySeconds = Math.max(
                MIN_DELAY_SECONDS,
                Math.min(MAX_DELAY_SECONDS, seconds)
        );

        if (lastDisconnectedScreen != null) {
            ticksUntilReconnect = reconnectDelaySeconds * 20;
        }
    }

    public static void resetOptions() {
        reconnectDelaySeconds = DEFAULT_DELAY_SECONDS;
        reset();
    }

    public static void tick(Minecraft client) {
        if (instance == null || !instance.isEnabled()) {
            reset();
            return;
        }

        if (!(client.screen instanceof DisconnectedScreen)) {
            lastDisconnectedScreen = null;
            ticksUntilReconnect = 0;
            return;
        }

        if (client.screen != lastDisconnectedScreen) {
            lastDisconnectedScreen = client.screen;
            ticksUntilReconnect = reconnectDelaySeconds * 20;
        }

        if (ticksUntilReconnect > 0) {
            ticksUntilReconnect--;
            return;
        }

        ServerData server = client.getCurrentServer();

        if (server == null) {
            return;
        }

        Screen parent = client.screen;
        lastDisconnectedScreen = null;
        ticksUntilReconnect = reconnectDelaySeconds * 20;

        ConnectScreen.startConnecting(
                parent,
                client,
                ServerAddress.parseString(server.ip),
                server,
                false,
                null
        );
    }

    private static void reset() {
        lastDisconnectedScreen = null;
        ticksUntilReconnect = 0;
    }

    @Override
    protected void onDisable() {
        reset();
    }
}