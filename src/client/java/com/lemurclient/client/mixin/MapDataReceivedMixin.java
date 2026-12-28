package com.lemurclient.client.mixin;

import com.lemurclient.client.map.MapDataCache;

import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundMapItemDataPacket;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class MapDataReceivedMixin {

    @Inject(method = "handleMapItemData", at = @At("TAIL"))
    private void lemurclient$cacheMap(
            ClientboundMapItemDataPacket packet,
            CallbackInfo ci
    ) {
        MapDataCache.markDirty(packet.mapId());
    }
}