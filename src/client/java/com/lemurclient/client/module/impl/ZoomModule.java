
package com.lemurclient.client.module.impl;

import com.lemurclient.client.module.ClientModule;
import com.lemurclient.client.module.ModuleCategory;

import net.minecraft.client.KeyMapping;

public class ZoomModule extends ClientModule {

    private static ZoomModule instance;
    private static KeyMapping zoomKey;

    private static float initialZoom = 4.0F;
    private static float zoomSpeed = 0.5F;
    private static float zoomLevel = 4.0F;
    private static float zoomFactor = 1.0F;

    private static boolean cameraSmoothing;
    private static boolean wasZooming;

    private static final float MIN_ZOOM = 1.0F;
    private static final float MAX_ZOOM = 20.0F;
    private static final float SMOOTHING_SPEED = 0.25F;

    public ZoomModule() {
        super(
                "Zoom",
                "Zoom in while holding your assigned key",
                ModuleCategory.OVERLAYS
        );

        instance = this;
    }

    public static void setZoomKey(KeyMapping key) {
        zoomKey = key;
    }

    public static KeyMapping getZoomKey() {
        return zoomKey;
    }

    public static void tick(boolean screenOpen) {
        boolean zooming = instance != null
                && instance.isEnabled()
                && zoomKey != null
                && zoomKey.isDown()
                && !screenOpen;

        if (zooming && !wasZooming) {
            zoomLevel = initialZoom;
        }

        wasZooming = zooming;

        float target = zooming ? zoomLevel : 1.0F;

        if (!cameraSmoothing) {
            zoomFactor = target;
            return;
        }

        zoomFactor += (target - zoomFactor) * SMOOTHING_SPEED;

        if (Math.abs(target - zoomFactor) < 0.01F) {
            zoomFactor = target;
        }
    }

    public static boolean onMouseScroll(double vertical) {
        if (instance == null
                || !instance.isEnabled()
                || zoomKey == null
                || !zoomKey.isDown()
                || vertical == 0.0) {
            return false;
        }

        zoomLevel = clamp(
                zoomLevel + (float) vertical * zoomSpeed,
                MIN_ZOOM,
                MAX_ZOOM
        );

        if (!cameraSmoothing) {
            zoomFactor = zoomLevel;
        }

        return true;
    }

    public static float getZoomFactor() {
        return zoomFactor;
    }

    public static float getInitialZoom() {
        return initialZoom;
    }

    public static void setInitialZoom(float value) {
        initialZoom = clamp(value, MIN_ZOOM, MAX_ZOOM);
        zoomLevel = initialZoom;
    }

    public static float getZoomSpeed() {
        return zoomSpeed;
    }

    public static void setZoomSpeed(float value) {
        zoomSpeed = clamp(value, 0.1F, 2.0F);
    }

    public static boolean isCameraSmoothing() {
        return cameraSmoothing;
    }

    public static void setCameraSmoothing(boolean enabled) {
        cameraSmoothing = enabled;
    }

    public static void resetOptions() {
        initialZoom = 4.0F;
        zoomSpeed = 0.5F;
        cameraSmoothing = false;
        zoomLevel = initialZoom;
        zoomFactor = 1.0F;
        wasZooming = false;
    }

    private static float clamp(float value, float minimum, float maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }

    @Override
    protected void onDisable() {
        zoomFactor = 1.0F;
        zoomLevel = initialZoom;
        wasZooming = false;
    }
}
