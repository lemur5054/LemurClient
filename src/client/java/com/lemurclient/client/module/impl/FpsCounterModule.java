
package com.lemurclient.client.module.impl;

import com.lemurclient.client.module.ClientModule;
import com.lemurclient.client.module.ModuleCategory;

public class FpsCounterModule extends ClientModule {

    public FpsCounterModule() {
        super(
                "FPS Counter",
                "Display your current FPS",
                ModuleCategory.HUD
        );
    }
}
