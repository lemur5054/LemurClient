package com.lemurclient.client.map;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public final class MapDataCache {

    private static final int FORMAT = 1;
    private static final int COLOUR_COUNT = 128 * 128;
    private static final Path ROOT = FabricLoader.getInstance()
            .getGameDir()
            .resolve("lemurclient_map_cache");

    private static final Set<MapId> dirty = new HashSet<>();
    private static final Set<MapId> missing = new HashSet<>();

    private static String serverKey = "unknown";

    private MapDataCache() {
    }

    public static void beginSession(Minecraft minecraft) {
        dirty.clear();
        missing.clear();

        if (minecraft.getCurrentServer() != null) {
            serverKey = sanitise(minecraft.getCurrentServer().ip);
        } else if (minecraft.getSingleplayerServer() != null) {
            serverKey = "singleplayer_" + sanitise(
                    minecraft.getSingleplayerServer().getWorldData().getLevelName()
            );
        } else {
            serverKey = "unknown";
        }
    }

    public static void endSession(ClientLevel level) {
        flush(level);
        dirty.clear();
        missing.clear();
        serverKey = "unknown";
    }

    public static void markDirty(MapId mapId) {
        dirty.add(mapId);
        missing.remove(mapId);
    }

    public static void flush(ClientLevel level) {
        if (level == null || dirty.isEmpty()) {
            return;
        }

        for (MapId mapId : Set.copyOf(dirty)) {
            MapItemSavedData data = level.getMapData(mapId);

            if (data != null) {
                write(mapId, data);
            }
        }

        dirty.clear();
    }

    public static MapItemSavedData restore(ClientLevel level, MapId mapId) {
        if (missing.contains(mapId)) {
            return null;
        }

        Path file = fileFor(mapId);

        if (!Files.exists(file)) {
            missing.add(mapId);
            return null;
        }

        try (DataInputStream input = new DataInputStream(Files.newInputStream(file))) {
            int format = input.readInt();

            if (format != FORMAT) {
                missing.add(mapId);
                return null;
            }

            byte scale = input.readByte();
            boolean locked = input.readBoolean();
            ResourceKey<Level> dimension = ResourceKey.create(
                    Registries.DIMENSION,
                    Identifier.parse(input.readUTF())
            );

            byte[] colours = new byte[COLOUR_COUNT];
            input.readFully(colours);

            MapItemSavedData saved = MapItemSavedData.createForClient(
                    scale,
                    locked,
                    dimension
            );

            System.arraycopy(colours, 0, saved.colors, 0, COLOUR_COUNT);
            level.overrideMapData(mapId, saved);

            return saved;
        } catch (IOException | RuntimeException exception) {
            missing.add(mapId);
            return null;
        }
    }

    private static void write(MapId mapId, MapItemSavedData saved) {
        Path file = fileFor(mapId);

        try {
            Files.createDirectories(file.getParent());

            try (DataOutputStream output = new DataOutputStream(
                    Files.newOutputStream(
                            file,
                            StandardOpenOption.CREATE,
                            StandardOpenOption.TRUNCATE_EXISTING,
                            StandardOpenOption.WRITE
                    )
            )) {
                output.writeInt(FORMAT);
                output.writeByte(saved.scale);
                output.writeBoolean(saved.locked);
                output.writeUTF(saved.dimension.identifier().toString());
                output.write(saved.colors, 0, COLOUR_COUNT);
            }
        } catch (IOException ignored) {
        }
    }

    private static Path fileFor(MapId mapId) {
        return ROOT.resolve(serverKey).resolve("map_" + mapId.id() + ".bin");
    }

    private static String sanitise(String value) {
        String cleaned = value.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9._-]", "_");

        return cleaned.isEmpty() ? "unknown" : cleaned;
    }
}