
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

    private static int cinematicCamera = 0;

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

        if (zooming && !isZooming()) {
            zoomLevel = initialZoom;
        }

        wasZooming = zooming;

        float target = zooming ? zoomLevel : 1.0F;

        if (cinematicCamera == 0) {
            zoomFactor = target;
            return;
        }

        zoomFactor += (target - zoomFactor) * SMOOTHING_SPEED;

        if (Math.abs(target - zoomFactor) < 0.01F) {
            zoomFactor = target;
        }
    }

    private static boolean wasZooming;

    public static boolean isZooming() {
        return wasZooming;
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

        if (cinematicCamera == 0) {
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

    public static int getCinematicCamera() {
        return cinematicCamera;
    }

    public static void setCinematicCamera(int value) {
        cinematicCamera = Math.max(0, Math.min(200, value));
    }

    public static boolean isCameraSmoothing() {
        return cinematicCamera > 0;
    }

    public static void setCameraSmoothing(boolean enabled) {
        cinematicCamera = enabled ? 100 : 0;
    }

    public static void resetOptions() {
        initialZoom = 4.0F;
        zoomSpeed = 0.5F;
        cinematicCamera = 0;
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
