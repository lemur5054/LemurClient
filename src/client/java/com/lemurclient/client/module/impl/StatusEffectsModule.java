package com.lemurclient.client.module.impl;

import com.lemurclient.client.module.ClientModule;
import com.lemurclient.client.module.ModuleCategory;

public class StatusEffectsModule extends ClientModule {

    public StatusEffectsModule() {
        super(
                "Status Effects",
                "Shows timers above vanilla effect icons",
                ModuleCategory.OVERLAYS
        );
    }
}