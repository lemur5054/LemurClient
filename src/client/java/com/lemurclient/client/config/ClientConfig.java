package com.lemurclient.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.lemurclient.client.hud.HudElement;
import com.lemurclient.client.hud.HudElementConfig;
import com.lemurclient.client.hud.HudManager;
import com.lemurclient.client.hud.HudAnchor;
import com.lemurclient.client.module.ClientModule;
import com.lemurclient.client.module.ModuleManager;
import com.lemurclient.client.module.impl.ClockModule;
import com.lemurclient.client.module.impl.CoordinatesModule;
import com.lemurclient.client.module.impl.FpsCounterModule;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ClientConfig {

    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    private static final Path CONFIG_FILE =
            FabricLoader.getInstance()
                    .getConfigDir()
                    .resolve("lemurclient.json");

    private ClientConfig() {
    }

    public static void load() {
        if (!Files.exists(CONFIG_FILE)) {
            save();
            return;
        }

        try (Reader reader = Files.newBufferedReader(CONFIG_FILE)) {
            JsonObject root = GSON.fromJson(reader, JsonObject.class);

            if (root == null) {
                return;
            }

            if (root.has("modules") && root.get("modules").isJsonObject()) {
                JsonObject modules = root.getAsJsonObject("modules");

                for (ClientModule module : ModuleManager.getModules()) {
                    JsonElement value = modules.get(module.getName());

                    if (value != null && value.isJsonPrimitive()) {
                        module.setEnabled(value.getAsBoolean());
                    }
                }
            }

            if (root.has("hud") && root.get("hud").isJsonObject()) {
                JsonObject hud = root.getAsJsonObject("hud");

                for (HudElement element : HudManager.getElements()) {
                    JsonElement value = hud.get(element.getModule().getName());

                    if (value == null || !value.isJsonObject()) {
                        continue;
                    }

                    JsonObject settings = value.getAsJsonObject();

                    if (settings.has("anchor")) {
                        try {
                            element.getConfig().setAnchor(
                                    HudAnchor.valueOf(settings.get("anchor").getAsString())
                            );
                        } catch (IllegalArgumentException ignored) {
                        }
                    }

                    if (settings.has("offsetX")) {
                        element.getConfig().setOffsetX(settings.get("offsetX").getAsInt());
                    }

                    if (settings.has("offsetY")) {
                        element.getConfig().setOffsetY(settings.get("offsetY").getAsInt());
                    }

                    if (settings.has("scale")) {
                        element.getConfig().setScale(settings.get("scale").getAsFloat());
                    }

                    if (settings.has("background")) {
                        element.getConfig().setBackground(settings.get("background").getAsBoolean());
                    }

                    if (settings.has("displayMode")) {
                        try {
                            element.getConfig().setDisplayMode(
                                    HudElementConfig.DisplayMode.valueOf(
                                            settings.get("displayMode").getAsString()
                                    )
                            );
                        } catch (IllegalArgumentException ignored) {
                        }
                    }
                }
            }

            if (root.has("clock") && root.get("clock").isJsonObject()) {
                JsonObject clockSettings = root.getAsJsonObject("clock");

                ClockModule clock = ModuleManager.getModules().stream()
                        .filter(module -> module instanceof ClockModule)
                        .map(module -> (ClockModule) module)
                        .findFirst()
                        .orElse(null);

                if (clock != null) {
                    if (clockSettings.has("showRealTime")) {
                        clock.setShowRealTime(clockSettings.get("showRealTime").getAsBoolean());
                    }

                    if (clockSettings.has("showMinecraftTime")) {
                        clock.setShowMinecraftTime(clockSettings.get("showMinecraftTime").getAsBoolean());
                    }

                    if (clockSettings.has("showVillagerStatus")) {
                        clock.setShowVillagerStatus(clockSettings.get("showVillagerStatus").getAsBoolean());
                    }

                    if (clockSettings.has("use24HourTime")) {
                        clock.setUse24HourTime(clockSettings.get("use24HourTime").getAsBoolean());
                    }
                }
            }

            if (root.has("coordinates") && root.get("coordinates").isJsonObject()) {
                JsonObject coordinateSettings = root.getAsJsonObject("coordinates");

                CoordinatesModule coordinates = ModuleManager.getModules().stream()
                        .filter(module -> module instanceof CoordinatesModule)
                        .map(module -> (CoordinatesModule) module)
                        .findFirst()
                        .orElse(null);

                if (coordinates != null) {
                    if (coordinateSettings.has("showX")) {
                        coordinates.setShowX(coordinateSettings.get("showX").getAsBoolean());
                    }

                    if (coordinateSettings.has("showY")) {
                        coordinates.setShowY(coordinateSettings.get("showY").getAsBoolean());
                    }

                    if (coordinateSettings.has("showZ")) {
                        coordinates.setShowZ(coordinateSettings.get("showZ").getAsBoolean());
                    }
                }
            }

            if (root.has("fps") && root.get("fps").isJsonObject()) {
                JsonObject fpsSettings = root.getAsJsonObject("fps");

                FpsCounterModule fps = ModuleManager.getModules().stream()
                        .filter(module -> module instanceof FpsCounterModule)
                        .map(module -> (FpsCounterModule) module)
                        .findFirst()
                        .orElse(null);

                if (fps != null) {
                    if (fpsSettings.has("showAverageFps")) {
                        fps.setShowAverageFps(fpsSettings.get("showAverageFps").getAsBoolean());
                    }

                    if (fpsSettings.has("showOnePercentLow")) {
                        fps.setShowOnePercentLow(fpsSettings.get("showOnePercentLow").getAsBoolean());
                    }

                    if (fpsSettings.has("showHalfPercentLow")) {
                        fps.setShowHalfPercentLow(fpsSettings.get("showHalfPercentLow").getAsBoolean());
                    }
                }
            }
        } catch (Exception exception) {
            System.err.println("Could not load Lemur Client configuration: "
                    + exception.getMessage());
        }
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_FILE.getParent());

            JsonObject root = new JsonObject();
            JsonObject modules = new JsonObject();
            JsonObject hud = new JsonObject();
            JsonObject clockSettings = new JsonObject();
            JsonObject coordinateSettings = new JsonObject();
            JsonObject fpsSettings = new JsonObject();

            for (ClientModule module : ModuleManager.getModules()) {
                modules.addProperty(module.getName(), module.isEnabled());
            }

            for (HudElement element : HudManager.getElements()) {
                JsonObject settings = new JsonObject();

                settings.addProperty("anchor", element.getConfig().getAnchor().name());
                settings.addProperty("offsetX", element.getConfig().getOffsetX());
                settings.addProperty("offsetY", element.getConfig().getOffsetY());
                settings.addProperty("scale", element.getConfig().getScale());
                settings.addProperty("background", element.getConfig().hasBackground());
                settings.addProperty("displayMode", element.getConfig().getDisplayMode().name());

                hud.add(element.getModule().getName(), settings);
            }

            for (ClientModule module : ModuleManager.getModules()) {
                if (module instanceof ClockModule clock) {
                    clockSettings.addProperty("showRealTime", clock.isShowRealTime());
                    clockSettings.addProperty("showMinecraftTime", clock.isShowMinecraftTime());
                    clockSettings.addProperty("showVillagerStatus", clock.isShowVillagerStatus());
                    clockSettings.addProperty("use24HourTime", clock.isUse24HourTime());
                }

                if (module instanceof CoordinatesModule coordinates) {
                    coordinateSettings.addProperty("showX", coordinates.isShowX());
                    coordinateSettings.addProperty("showY", coordinates.isShowY());
                    coordinateSettings.addProperty("showZ", coordinates.isShowZ());
                }

                if (module instanceof FpsCounterModule fps) {
                    fpsSettings.addProperty("showAverageFps", fps.isShowAverageFps());
                    fpsSettings.addProperty("showOnePercentLow", fps.isShowOnePercentLow());
                    fpsSettings.addProperty("showHalfPercentLow", fps.isShowHalfPercentLow());
                }
            }

            root.add("modules", modules);
            root.add("hud", hud);
            root.add("clock", clockSettings);
            root.add("coordinates", coordinateSettings);
            root.add("fps", fpsSettings);

            try (Writer writer = Files.newBufferedWriter(CONFIG_FILE)) {
                GSON.toJson(root, writer);
            }
        } catch (IOException exception) {
            System.err.println("Could not save Lemur Client configuration: "
                    + exception.getMessage());
        }
    }
}