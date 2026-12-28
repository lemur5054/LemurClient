
package com.lemurclient.client.module.impl;

import com.lemurclient.client.module.ClientModule;
import com.lemurclient.client.module.ModuleCategory;

public class MapPreviewModule extends ClientModule {

    public MapPreviewModule() {
        super(
                "Map Preview",
                "Shows map artwork inside inventory slots",
                ModuleCategory.OVERLAYS
        );
    }
}
