package com.lemurclient.client.module.impl;

import com.lemurclient.client.module.ClientModule;
import com.lemurclient.client.module.ModuleCategory;
import com.lemurclient.client.network.ServerPingService;

import net.minecraft.client.Minecraft;

public class PingModule extends ClientModule {

    public PingModule() {
        super(
                "Ping",
                "Show server connection latency",
                ModuleCategory.HUD
        );

        setToggleable(false);
    }

    @Override
    protected void onEnable() {
        startForCurrentServer();
    }

    @Override
    protected void onDisable() {
        ServerPingService.stop();
    }

    public void startForCurrentServer() {
        Minecraft client = Minecraft.getInstance();

        if (client.getCurrentServer() == null) {
            ServerPingService.stop();
            return;
        }

        ServerPingService.start(client.getCurrentServer().ip);
    }
}