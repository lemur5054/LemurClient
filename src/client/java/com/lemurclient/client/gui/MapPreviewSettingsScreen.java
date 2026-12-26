
package com.lemurclient.client.gui;

import com.lemurclient.client.module.impl.MapPreviewModule;
import net.minecraft.client.gui.screens.Screen;

public class MapPreviewSettingsScreen extends HudModuleSettingsScreen {

    public MapPreviewSettingsScreen(
            MapPreviewModule module,
            Screen parent
    ) {
        super(module, parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
