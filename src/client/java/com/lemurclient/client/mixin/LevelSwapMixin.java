package com.lemurclient.client.mixin;

import com.lemurclient.client.map.MapDataCache;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundRespawnPacket;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class LevelSwapMixin {

    @Inject(method = "handleRespawn", at = @At("HEAD"))
    private void lemurclient$flushBeforeLevelChanges(
            ClientboundRespawnPacket packet,
            CallbackInfo ci
    ) {
        MapDataCache.flush(Minecraft.getInstance().level);
    }
}