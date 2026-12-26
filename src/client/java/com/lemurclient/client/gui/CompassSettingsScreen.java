
package com.lemurclient.client.gui;

import com.lemurclient.client.module.impl.CompassModule;

public class CompassSettingsScreen extends HudModuleSettingsScreen {

    public CompassSettingsScreen(
            CompassModule module,
            net.minecraft.client.gui.screens.Screen parent
    ) {
        super(module, parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
