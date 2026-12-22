
package com.lemurclient.client.gui;

import com.lemurclient.client.module.impl.SpeedModule;

public class SpeedSettingsScreen extends HudModuleSettingsScreen {

    public SpeedSettingsScreen(
            SpeedModule module,
            net.minecraft.client.gui.screens.Screen parent
    ) {
        super(module, parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
