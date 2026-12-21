
package com.lemurclient.client.module.impl;

import com.lemurclient.client.module.ClientModule;
import com.lemurclient.client.module.ModuleCategory;

public class ArmorHudModule extends ClientModule {

    public ArmorHudModule() {
        super(
                "Armor HUD",
                "Displays equipped armor and durability",
                ModuleCategory.HUD
        );
    }
}
