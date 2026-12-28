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
import com.lemurclient.client.module.impl.ArmorHudModule;
import com.lemurclient.client.module.impl.AutoReconnectModule;
import com.lemurclient.client.module.impl.ClockModule;
import com.lemurclient.client.module.impl.CoordinatesModule;
import com.lemurclient.client.module.impl.FpsCounterModule;
import com.lemurclient.client.module.impl.ZoomModule;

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
                JsonObject settings = root.getAsJsonObject("clock");
                ClockModule clock = findModule(ClockModule.class);

                if (clock != null) {
                    if (settings.has("showRealTime")) {
                        clock.setShowRealTime(settings.get("showRealTime").getAsBoolean());
                    }

                    if (settings.has("showMinecraftTime")) {
                        clock.setShowMinecraftTime(settings.get("showMinecraftTime").getAsBoolean());
                    }

                    if (settings.has("showVillagerStatus")) {
                        clock.setShowVillagerStatus(settings.get("showVillagerStatus").getAsBoolean());
                    }

                    if (settings.has("use24HourTime")) {
                        clock.setUse24HourTime(settings.get("use24HourTime").getAsBoolean());
                    }
                }
            }

            if (root.has("coordinates") && root.get("coordinates").isJsonObject()) {
                JsonObject settings = root.getAsJsonObject("coordinates");
                CoordinatesModule coordinates = findModule(CoordinatesModule.class);

                if (coordinates != null) {
                    if (settings.has("showX")) {
                        coordinates.setShowX(settings.get("showX").getAsBoolean());
                    }

                    if (settings.has("showY")) {
                        coordinates.setShowY(settings.get("showY").getAsBoolean());
                    }

                    if (settings.has("showZ")) {
                        coordinates.setShowZ(settings.get("showZ").getAsBoolean());
                    }
                }
            }

            if (root.has("fps") && root.get("fps").isJsonObject()) {
                JsonObject settings = root.getAsJsonObject("fps");
                FpsCounterModule fps = findModule(FpsCounterModule.class);

                if (fps != null) {
                    if (settings.has("showAverageFps")) {
                        fps.setShowAverageFps(settings.get("showAverageFps").getAsBoolean());
                    }

                    if (settings.has("showOnePercentLow")) {
                        fps.setShowOnePercentLow(settings.get("showOnePercentLow").getAsBoolean());
                    }

                    if (settings.has("showHalfPercentLow")) {
                        fps.setShowHalfPercentLow(settings.get("showHalfPercentLow").getAsBoolean());
                    }
                }
            }

            if (root.has("armorHud") && root.get("armorHud").isJsonObject()) {
                JsonObject settings = root.getAsJsonObject("armorHud");
                ArmorHudModule armor = findModule(ArmorHudModule.class);

                if (armor != null) {
                    if (settings.has("durabilityDisplay")) {
                        try {
                            armor.setDurabilityDisplay(
                                    ArmorHudModule.DurabilityDisplay.valueOf(
                                            settings.get("durabilityDisplay").getAsString()
                                    )
                            );
                        } catch (IllegalArgumentException ignored) {
                        }
                    }

                    if (settings.has("style")) {
                        try {
                            armor.setStyle(
                                    ArmorHudModule.Style.valueOf(
                                            settings.get("style").getAsString()
                                    )
                            );
                        } catch (IllegalArgumentException ignored) {
                        }
                    }

                    if (settings.has("widgetShown")) {
                        try {
                            armor.setWidgetShown(
                                    ArmorHudModule.WidgetShown.valueOf(
                                            settings.get("widgetShown").getAsString()
                                    )
                            );
                        } catch (IllegalArgumentException ignored) {
                        }
                    }

                    if (settings.has("warningEnabled")) {
                        armor.setWarningEnabled(settings.get("warningEnabled").getAsBoolean());
                    }

                    if (settings.has("warningThreshold")) {
                        armor.setWarningThreshold(settings.get("warningThreshold").getAsInt());
                    }

                    if (settings.has("warningBobIntensity")) {
                        armor.setWarningBobIntensity(settings.get("warningBobIntensity").getAsInt());
                    }

                    if (settings.has("reversed")) {
                        armor.setReversed(settings.get("reversed").getAsBoolean());
                    }

                    if (settings.has("iconsShown")) {
                        armor.setIconsShown(settings.get("iconsShown").getAsBoolean());
                    }

                    if (settings.has("playBreakSound")) {
                        armor.setPlayBreakSound(settings.get("playBreakSound").getAsBoolean());
                    }
                }
            }

            if (root.has("zoom") && root.get("zoom").isJsonObject()) {
                JsonObject settings = root.getAsJsonObject("zoom");

                if (settings.has("initialZoom")) {
                    ZoomModule.setInitialZoom(settings.get("initialZoom").getAsFloat());
                }

                if (settings.has("zoomSpeed")) {
                    ZoomModule.setZoomSpeed(settings.get("zoomSpeed").getAsFloat());
                }

                if (settings.has("cameraSmoothing")) {
                    ZoomModule.setCameraSmoothing(
                            settings.get("cameraSmoothing").getAsBoolean()
                    );
                }
            }

            if (root.has("autoReconnect") && root.get("autoReconnect").isJsonObject()) {
                JsonObject settings = root.getAsJsonObject("autoReconnect");

                if (settings.has("delaySeconds")) {
                    AutoReconnectModule.setReconnectDelaySeconds(
                            settings.get("delaySeconds").getAsInt()
                    );
                }
            }

        } catch (Exception exception) {
            System.err.println("Could not load Lemur Client configuration: "
                    + exception.getMessage());
        }
    }

    private static <T extends ClientModule> T findModule(Class<T> type) {
        return ModuleManager.getModules().stream()
                .filter(type::isInstance)
                .map(type::cast)
                .findFirst()
                .orElse(null);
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
            JsonObject armorSettings = new JsonObject();
            JsonObject zoomSettings = new JsonObject();
            JsonObject reconnectSettings = new JsonObject();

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

                if (module instanceof ArmorHudModule armor) {
                    armorSettings.addProperty("durabilityDisplay", armor.getDurabilityDisplay().name());
                    armorSettings.addProperty("style", armor.getStyle().name());
                    armorSettings.addProperty("widgetShown", armor.getWidgetShown().name());
                    armorSettings.addProperty("warningEnabled", armor.isWarningEnabled());
                    armorSettings.addProperty("warningThreshold", armor.getWarningThreshold());
                    armorSettings.addProperty("warningBobIntensity", armor.getWarningBobIntensity());
                    armorSettings.addProperty("reversed", armor.isReversed());
                    armorSettings.addProperty("iconsShown", armor.isIconsShown());
                    armorSettings.addProperty("playBreakSound", armor.isPlayBreakSound());
                }
            }

            zoomSettings.addProperty("initialZoom", ZoomModule.getInitialZoom());
            zoomSettings.addProperty("zoomSpeed", ZoomModule.getZoomSpeed());
            zoomSettings.addProperty("cameraSmoothing", ZoomModule.isCameraSmoothing());

            reconnectSettings.addProperty(
                    "delaySeconds",
                    AutoReconnectModule.getReconnectDelaySeconds()
            );

            root.add("modules", modules);
            root.add("hud", hud);
            root.add("clock", clockSettings);
            root.add("coordinates", coordinateSettings);
            root.add("fps", fpsSettings);
            root.add("armorHud", armorSettings);
            root.add("zoom", zoomSettings);
            root.add("autoReconnect", reconnectSettings);

            try (Writer writer = Files.newBufferedWriter(CONFIG_FILE)) {
                GSON.toJson(root, writer);
            }
        } catch (IOException exception) {
            System.err.println("Could not save Lemur Client configuration: "
                    + exception.getMessage());
        }
    }
}