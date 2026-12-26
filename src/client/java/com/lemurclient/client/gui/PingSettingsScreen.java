
package com.lemurclient.client.gui;

import com.lemurclient.client.module.impl.PingModule;

import net.minecraft.client.gui.screens.Screen;

public class PingSettingsScreen extends HudModuleSettingsScreen {

    public PingSettingsScreen(
            PingModule module,
            Screen parent
    ) {
        super(module, parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
