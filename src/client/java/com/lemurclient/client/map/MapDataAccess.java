package com.lemurclient.client.map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

public final class MapDataAccess {

    private MapDataAccess() {
    }

    public static MapItemSavedData find(MapId mapId) {
        ClientLevel level = Minecraft.getInstance().level;

        if (level == null) {
            return null;
        }

        MapItemSavedData data = level.getMapData(mapId);

        if (data != null) {
            return data;
        }

        return MapDataCache.restore(level, mapId);
    }
}
