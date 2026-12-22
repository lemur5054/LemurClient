package com.lemurclient.client.mixin;

import com.lemurclient.client.map.MapDataAccess;
import com.lemurclient.client.module.ModuleManager;
import com.lemurclient.client.module.impl.MapPreviewModule;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.state.MapRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

import org.joml.Matrix3x2fStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiGraphics.class)
public class MapPreviewSlotMixin {

    @Unique
    private static final MapRenderState lemurclient$mapPreviewState = new MapRenderState();

    @Inject(
            method = "renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;III)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void lemurclient$renderMapPreview(
            LivingEntity entity,
            Level level,
            ItemStack stack,
            int x,
            int y,
            int seed,
            CallbackInfo ci
    ) {
        boolean enabled = ModuleManager.getModules().stream()
                .filter(module -> module instanceof MapPreviewModule)
                .anyMatch(module -> module.isEnabled());

        if (!enabled || !stack.has(DataComponents.MAP_ID)) {
            return;
        }

        Minecraft client = Minecraft.getInstance();

        if (client.level == null) {
            return;
        }

        MapId mapId = stack.get(DataComponents.MAP_ID);

        if (mapId == null) {
            return;
        }

        MapItemSavedData mapData = MapDataAccess.find(mapId);

        if (mapData == null) {
            return;
        }

        float scale = 16.0F / 128.0F;

        client.getMapRenderer().extractRenderState(
                mapId,
                mapData,
                lemurclient$mapPreviewState
        );

        GuiGraphics graphics = (GuiGraphics) (Object) this;
        Matrix3x2fStack pose = graphics.pose();

        pose.pushMatrix();
        pose.translate(x, y);
        pose.scale(scale, scale);

        graphics.submitMapRenderState(lemurclient$mapPreviewState);

        pose.popMatrix();

        ci.cancel();
    }
}