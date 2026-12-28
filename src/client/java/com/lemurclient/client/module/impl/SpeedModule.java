package com.lemurclient.client.module.impl;

import com.lemurclient.client.module.ClientModule;
import com.lemurclient.client.module.ModuleCategory;

public class SpeedModule extends ClientModule {

    public SpeedModule() {
        super(
                "Speed",
                "Show movement speed in BPS",
                ModuleCategory.HUD
        );
    }
}