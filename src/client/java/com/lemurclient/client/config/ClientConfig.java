
package com.lemurclient.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.lemurclient.client.hud.HudElement;
import com.lemurclient.client.hud.HudManager;
import com.lemurclient.client.hud.HudAnchor;
import com.lemurclient.client.module.ClientModule;
import com.lemurclient.client.module.ModuleManager;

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
                        element.getConfig().setOffsetX(
                                settings.get("offsetX").getAsInt()
                        );
                    }

                    if (settings.has("offsetY")) {
                        element.getConfig().setOffsetY(
                                settings.get("offsetY").getAsInt()
                        );
                    }

                    if (settings.has("scale")) {
                        element.getConfig().setScale(
                                settings.get("scale").getAsFloat()
                        );
                    }

                    if (settings.has("background")) {
                        element.getConfig().setBackground(
                                settings.get("background").getAsBoolean()
                        );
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

            for (ClientModule module : ModuleManager.getModules()) {
                modules.addProperty(module.getName(), module.isEnabled());
            }

            for (HudElement element : HudManager.getElements()) {
                JsonObject settings = new JsonObject();

                settings.addProperty(
                        "anchor",
                        element.getConfig().getAnchor().name()
                );

                settings.addProperty(
                        "offsetX",
                        element.getConfig().getOffsetX()
                );

                settings.addProperty(
                        "offsetY",
                        element.getConfig().getOffsetY()
                );

                settings.addProperty(
                        "scale",
                        element.getConfig().getScale()
                );

                settings.addProperty(
                        "background",
                        element.getConfig().hasBackground()
                );

                hud.add(element.getModule().getName(), settings);
            }

            root.add("modules", modules);
            root.add("hud", hud);

            try (Writer writer = Files.newBufferedWriter(CONFIG_FILE)) {
                GSON.toJson(root, writer);
            }
        } catch (IOException exception) {
            System.err.println("Could not save Lemur Client configuration: "
                    + exception.getMessage());
        }
    }
}
