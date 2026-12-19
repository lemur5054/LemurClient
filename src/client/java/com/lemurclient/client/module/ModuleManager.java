
package com.lemurclient.client.module;

import com.lemurclient.client.hud.HudManager;
import com.lemurclient.client.hud.elements.FpsCounterHudElement;
import com.lemurclient.client.module.impl.FpsCounterModule;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ModuleManager {

    private static final List<ClientModule> MODULES = new ArrayList<>();

    private static boolean initialized = false;

    private ModuleManager() {
    }

    public static void initialize() {
        if (initialized) {
            return;
        }

        register(new ClientModule(
                "Clock",
                "Display the current time",
                ModuleCategory.HUD
        ));

        register(new ClientModule(
                "Compass",
                "Display your direction",
                ModuleCategory.HUD
        ));

        register(new ClientModule(
                "Coordinates",
                "Show your coordinates",
                ModuleCategory.HUD
        ));

        FpsCounterModule fpsCounter = new FpsCounterModule();

        register(fpsCounter);
        HudManager.register(new FpsCounterHudElement(fpsCounter));

        initialized = true;
    }

    public static void register(ClientModule module) {
        if (module == null) {
            throw new IllegalArgumentException("Module cannot be null");
        }

        MODULES.add(module);
    }

    public static List<ClientModule> getModules() {
        return Collections.unmodifiableList(MODULES);
    }
}
