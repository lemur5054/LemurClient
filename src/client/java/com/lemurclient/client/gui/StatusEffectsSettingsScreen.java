
package com.lemurclient.client.gui;

import com.lemurclient.client.module.impl.StatusEffectsModule;
import net.minecraft.client.gui.screens.Screen;

public class StatusEffectsSettingsScreen extends HudModuleSettingsScreen {

    public StatusEffectsSettingsScreen(
            StatusEffectsModule module,
            Screen parent
    ) {
        super(module, parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
