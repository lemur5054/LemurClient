
package com.lemurclient.client.module.impl;

import com.lemurclient.client.module.ClientModule;
import com.lemurclient.client.module.ModuleCategory;

public class CompassModule extends ClientModule {

    public CompassModule() {
        super(
                "Compass",
                "Display a scrolling direction compass",
                ModuleCategory.HUD
        );
    }
}
