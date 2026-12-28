
package com.lemurclient.client.module;

import com.lemurclient.client.hud.HudManager;
import com.lemurclient.client.hud.elements.ArmorHudElement;
import com.lemurclient.client.hud.elements.ClockHudElement;
import com.lemurclient.client.hud.elements.CompassHudElement;
import com.lemurclient.client.hud.elements.CoordinatesHudElement;
import com.lemurclient.client.hud.elements.FpsCounterHudElement;
import com.lemurclient.client.hud.elements.SpeedHudElement;
import com.lemurclient.client.module.impl.ArmorHudModule;
import com.lemurclient.client.module.impl.AutoReconnectModule;
import com.lemurclient.client.module.impl.ClockModule;
import com.lemurclient.client.module.impl.CompassModule;
import com.lemurclient.client.module.impl.CoordinatesModule;
import com.lemurclient.client.module.impl.FpsCounterModule;
import com.lemurclient.client.module.impl.MapPreviewModule;
import com.lemurclient.client.module.impl.PingModule;
import com.lemurclient.client.module.impl.SpeedModule;
import com.lemurclient.client.module.impl.StatusEffectsModule;
import com.lemurclient.client.module.impl.ZoomModule;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ModuleManager {

    private static final List<ClientModule> MODULES = new ArrayList<>();

    private static boolean initialized = false;
    private static PingModule pingModule;

    private ModuleManager() {
    }

    public static void initialize() {
        if (initialized) {
            return;
        }

        register(new MapPreviewModule());

        ClockModule clock = new ClockModule();
        register(clock);
        HudManager.register(new ClockHudElement(clock));

        CompassModule compass = new CompassModule();
        register(compass);
        HudManager.register(new CompassHudElement(compass));

        CoordinatesModule coordinates = new CoordinatesModule();
        register(coordinates);
        HudManager.register(new CoordinatesHudElement(coordinates));

        FpsCounterModule fpsCounter = new FpsCounterModule();
        register(fpsCounter);
        HudManager.register(new FpsCounterHudElement(fpsCounter));

        pingModule = new PingModule();
        register(pingModule);

        SpeedModule speed = new SpeedModule();
        register(speed);
        HudManager.register(new SpeedHudElement(speed));

        register(new StatusEffectsModule());
        register(new ZoomModule());
        register(new AutoReconnectModule());

        ArmorHudModule armorHud = new ArmorHudModule();
        register(armorHud);
        HudManager.register(new ArmorHudElement(armorHud));

        initialized = true;
    }

    public static PingModule getPingModule() {
        return pingModule;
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
