
package com.lemurclient.client.gui;

import com.lemurclient.client.config.ClientConfig;
import com.lemurclient.client.hud.HudAnchor;
import com.lemurclient.client.hud.HudElement;
import com.lemurclient.client.hud.HudElementConfig;
import com.lemurclient.client.hud.HudManager;
import com.lemurclient.client.module.ClientModule;
import com.lemurclient.client.module.impl.AutoReconnectModule;
import com.lemurclient.client.module.impl.ClockModule;
import com.lemurclient.client.module.impl.CompassModule;
import com.lemurclient.client.module.impl.CoordinatesModule;
import com.lemurclient.client.module.impl.FpsCounterModule;
import com.lemurclient.client.module.impl.StatusEffectsModule;
import com.lemurclient.client.module.impl.ZoomModule;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class HudModuleSettingsScreen extends Screen {

    protected static final int PANEL_WIDTH = 600;
    protected static final int PANEL_HEIGHT = 340;
    protected static final int COLUMN_WIDTH = 250;

    protected static final int[] PANEL_COLORS = {
            0xFF171B21,
            0xFF242A33,
            0xFF303741,
            0xFF414955,
            0xFF48D477
    };

    protected static final HudAnchor[] POSITIONS = {
            HudAnchor.TOP_LEFT,
            HudAnchor.TOP_CENTER,
            HudAnchor.TOP_RIGHT,
            HudAnchor.BOTTOM_LEFT,
            HudAnchor.BOTTOM_RIGHT,
            HudAnchor.HOTBAR_LEFT,
            HudAnchor.HOTBAR_RIGHT
    };

    protected static final String[] POSITION_NAMES = {
            "Top Left",
            "Top Center",
            "Top Right",
            "Bottom Left",
            "Bottom Right",
            "Hotbar Left",
            "Hotbar Right"
    };

    private static final int HUD_GAP = 5;
    private static final int PRESET_OFFSET = 8;

    private static final float MIN_ZOOM = 1.0F;
    private static final float MAX_ZOOM = 20.0F;
    private static final float MIN_ZOOM_SPEED = 0.1F;
    private static final float MAX_ZOOM_SPEED = 2.0F;

    protected final ClientModule module;
    protected final Screen parent;
    protected final HudElement element;

    private final Map<String, Float> toggleProgress = new HashMap<>();

    protected boolean draggingScale;
    protected int currentMouseX;
    protected int currentMouseY;

    private boolean draggingInitialZoom;
    private boolean draggingZoomSpeed;
    private boolean draggingReconnectDelay;
    private boolean draggingCinematicCamera;
    private boolean waitingForZoomKey;

    public HudModuleSettingsScreen(ClientModule module, Screen parent) {
        super(Component.literal(module.getName() + " Settings"));

        this.module = module;
        this.parent = parent;

        this.element = HudManager.getElements().stream()
                .filter(existing -> existing.getModule() == module)
                .findFirst()
                .orElse(null);
    }

    protected boolean usesIndependentPositioning() {
        return false;
    }

    protected int presetY() {
        return panelY() + 225;
    }

    protected int previewY() {
        return panelY() + 180;
    }

    protected int previewHeight() {
        return 115;
    }

    protected int panelX() {
        return (width - PANEL_WIDTH) / 2;
    }

    protected int panelY() {
        return (height - PANEL_HEIGHT) / 2;
    }

    protected int leftX() {
        return panelX() + 24;
    }

    protected int rightX() {
        return panelX() + 326;
    }

    protected int sliderY() {
        return panelY() + 115;
    }

    protected int sliderWidth() {
        return COLUMN_WIDTH;
    }

    protected int configureY() {
        return panelY() + 45;
    }

    protected int optionsY() {
        return panelY() + 45;
    }

    protected int displayModeY() {
        return panelY() + 145;
    }

    protected int backgroundY() {
        return panelY() + 180;
    }

    protected int controlX() {
        return leftX() + 180;
    }

    protected float animateToggle(String key, float target) {
        float current = toggleProgress.computeIfAbsent(key, ignored -> target);
        current += (target - current) * 0.18f;

        if (Math.abs(target - current) < 0.005f) {
            current = target;
        }

        toggleProgress.put(key, current);
        return current;
    }

    protected int blend(int first, int second, float amount) {
        amount = Math.max(0.0f, Math.min(1.0f, amount));

        int a = (first >> 24) & 255;
        int r = (first >> 16) & 255;
        int g = (first >> 8) & 255;
        int b = first & 255;

        int a2 = (second >> 24) & 255;
        int r2 = (second >> 16) & 255;
        int g2 = (second >> 8) & 255;
        int b2 = second & 255;

        int resultA = Math.round(a + (a2 - a) * amount);
        int resultR = Math.round(r + (r2 - r) * amount);
        int resultG = Math.round(g + (g2 - g) * amount);
        int resultB = Math.round(b + (b2 - b) * amount);

        return (resultA << 24)
                | (resultR << 16)
                | (resultG << 8)
                | resultB;
    }

    protected Item getModuleItem() {
        String name = module.getName().toLowerCase(Locale.ROOT);

        if (name.contains("clock")) return Items.CLOCK;
        if (name.contains("compass")) return Items.COMPASS;
        if (name.contains("coordinates")) return Items.MAP;
        if (name.contains("fps")) return Items.REDSTONE;
        if (name.contains("speed")) return Items.LEATHER_BOOTS;
        if (name.contains("status effects")) return Items.POTION;
        if (name.contains("armor")) return Items.IRON_CHESTPLATE;
        if (name.contains("map preview")) return Items.FILLED_MAP;
        if (name.contains("shulker")) return Items.SHULKER_BOX;
        if (name.contains("zoom")) return Items.SPYGLASS;

        return Items.PAPER;
    }

    protected void resolveElementPosition() {
        if (element == null || usesIndependentPositioning()) {
            return;
        }

        int screenWidth = minecraft.getWindow().getGuiScaledWidth();
        int screenHeight = minecraft.getWindow().getGuiScaledHeight();

        int elementWidth = element.getScaledWidth();
        int elementHeight = element.getScaledHeight();

        if (elementWidth <= 0 || elementHeight <= 0) {
            return;
        }

        boolean bottomAnchored =
                element.getConfig().getAnchor() == HudAnchor.BOTTOM_LEFT
                        || element.getConfig().getAnchor() == HudAnchor.BOTTOM_RIGHT;

        int minimumY = HUD_GAP;
        int maximumY = screenHeight - elementHeight - HUD_GAP;

        if (maximumY < minimumY) {
            return;
        }

        int desiredY = bottomAnchored
                ? screenHeight - elementHeight - element.getConfig().getOffsetY()
                : element.getConfig().getOffsetY();

        desiredY = Math.max(minimumY, Math.min(desiredY, maximumY));

        int elementX = element.getRenderX(screenWidth);

        List<Integer> candidates = new ArrayList<>();
        candidates.add(desiredY);
        candidates.add(minimumY);
        candidates.add(maximumY);

        for (HudElement other : HudManager.getElements()) {
            if (other == element || !other.getModule().isEnabled()) {
                continue;
            }

            int otherWidth = other.getScaledWidth();
            int otherHeight = other.getScaledHeight();

            if (otherWidth <= 0 || otherHeight <= 0) {
                continue;
            }

            int otherX = other.getRenderX(screenWidth);

            boolean horizontalOverlap =
                    elementX < otherX + otherWidth + HUD_GAP
                            && elementX + elementWidth + HUD_GAP > otherX;

            if (!horizontalOverlap) {
                continue;
            }

            int otherY = other.getRenderY(screenHeight);

            candidates.add(otherY - elementHeight - HUD_GAP);
            candidates.add(otherY + otherHeight + HUD_GAP);
        }

        final int targetY = desiredY;

        candidates.sort(
                Comparator.comparingInt(y -> Math.abs(y - targetY))
        );

        int selectedY = desiredY;

        for (int candidateY : candidates) {
            if (candidateY < minimumY || candidateY > maximumY) {
                continue;
            }

            boolean collision = false;

            for (HudElement other : HudManager.getElements()) {
                if (other == element || !other.getModule().isEnabled()) {
                    continue;
                }

                int otherWidth = other.getScaledWidth();
                int otherHeight = other.getScaledHeight();

                if (otherWidth <= 0 || otherHeight <= 0) {
                    continue;
                }

                int otherX = other.getRenderX(screenWidth);
                int otherY = other.getRenderY(screenHeight);

                boolean horizontalOverlap =
                        elementX < otherX + otherWidth + HUD_GAP
                                && elementX + elementWidth + HUD_GAP > otherX;

                boolean verticalOverlap =
                        candidateY < otherY + otherHeight + HUD_GAP
                                && candidateY + elementHeight + HUD_GAP > otherY;

                if (horizontalOverlap && verticalOverlap) {
                    collision = true;
                    break;
                }
            }

            if (!collision) {
                selectedY = candidateY;
                break;
            }
        }

        setCandidateY(
                selectedY,
                screenHeight,
                elementHeight,
                bottomAnchored
        );
    }

    private void setCandidateY(
            int y,
            int screenHeight,
            int elementHeight,
            boolean bottomAnchored
    ) {
        int offsetY = bottomAnchored
                ? screenHeight - elementHeight - y
                : y;

        element.getConfig().setOffsetY(offsetY);
    }

    protected void updateScale(double mouseX) {
        if (element == null) return;

        double progress = Math.max(0.0, Math.min(
                1.0,
                (mouseX - leftX()) / sliderWidth()
        ));

        element.getConfig().setScale((float) (0.5 + progress * 2.5));
    }

    private float getSliderProgress(double mouseX) {
        return (float) Math.max(0.0, Math.min(
                1.0,
                (mouseX - leftX()) / sliderWidth()
        ));
    }

    private void updateInitialZoom(double mouseX) {
        if (!(module instanceof ZoomModule)) return;

        float progress = getSliderProgress(mouseX);
        float value = MIN_ZOOM + progress * (MAX_ZOOM - MIN_ZOOM);

        ZoomModule.setInitialZoom(Math.round(value * 10.0F) / 10.0F);
    }

    private void updateZoomSpeed(double mouseX) {
        if (!(module instanceof ZoomModule)) return;

        float progress = getSliderProgress(mouseX);
        float value = MIN_ZOOM_SPEED
                + progress * (MAX_ZOOM_SPEED - MIN_ZOOM_SPEED);

        ZoomModule.setZoomSpeed(Math.round(value * 10.0F) / 10.0F);
    }

    private void updateCinematicCamera(double mouseX) {
        if (!(module instanceof ZoomModule)) return;

        float progress = getSliderProgress(mouseX);
        int value = Math.round(progress * 200.0F);

        ZoomModule.setCinematicCamera(value);
    }

    private void updateReconnectDelay(double mouseX) {
        if (!(module instanceof AutoReconnectModule)) return;

        float progress = getSliderProgress(mouseX);
        int seconds = Math.round(1.0F + progress * 59.0F);

        AutoReconnectModule.setReconnectDelaySeconds(seconds);
    }

    protected void resetModuleOptions() {
    }

    protected void renderModuleOptions(
            GuiGraphics graphics,
            int mouseX,
            int mouseY
    ) {
        if (module instanceof ClockModule
                || module instanceof CoordinatesModule
                || module instanceof FpsCounterModule) {
            renderOptionsButton(graphics, mouseX, mouseY);
        }
    }

    protected boolean handleModuleSpecificClick(double mouseX, double mouseY) {
        if (module instanceof ClockModule clock
                && isInside(mouseX, mouseY, rightX(), optionsY(), COLUMN_WIDTH, 27)) {
            minecraft.setScreen(new ClockSettingsScreen(clock, this));
            return true;
        }

        if (module instanceof CoordinatesModule coordinates
                && isInside(mouseX, mouseY, rightX(), optionsY(), COLUMN_WIDTH, 27)) {
            minecraft.setScreen(new CoordinatesSettingsScreen(coordinates, this));
            return true;
        }

        if (module instanceof FpsCounterModule fps
                && isInside(mouseX, mouseY, rightX(), optionsY(), COLUMN_WIDTH, 27)) {
            minecraft.setScreen(new FpsSettingsScreen(fps, this));
            return true;
        }

        if (module instanceof ZoomModule
                && isInside(mouseX, mouseY, rightX(), optionsY(), COLUMN_WIDTH, 30)) {
            waitingForZoomKey = true;
            return true;
        }

        return false;
    }

    protected boolean handleHudControlClick(double mouseX, double mouseY) {
        if (element == null) {
            return false;
        }

        int configureX = panelX() + PANEL_WIDTH - 126;
        int configureButtonY = panelY() + 9;

        if (isInside(
                mouseX,
                mouseY,
                configureX,
                configureButtonY,
                116,
                22
        )) {
            minecraft.setScreen(new HudEditorScreen());
            return true;
        }

        if (isInside(
                mouseX, mouseY,
                leftX(), displayModeY(),
                SettingsOptionRenderer.WIDTH,
                SettingsOptionRenderer.HEIGHT
        )) {
            toggleDisplayMode();
            return true;
        }

        if (isInside(mouseX, mouseY, leftX(), sliderY() - 8, sliderWidth(), 21)) {
            draggingScale = true;
            updateScale(mouseX);
            return true;
        }

        if (isInside(
                mouseX, mouseY,
                leftX(), backgroundY(),
                SettingsOptionRenderer.WIDTH,
                SettingsOptionRenderer.HEIGHT
        )) {
            element.getConfig().setBackground(!element.getConfig().hasBackground());
            ClientConfig.save();
            return true;
        }

        if (isInside(mouseX, mouseY, leftX(), presetY(), COLUMN_WIDTH, 25)) {
            cyclePosition();
            return true;
        }

        return false;
    }

    protected boolean handleCommonScaleAndPresetClick(double mouseX, double mouseY) {
        if (element == null) {
            return false;
        }

        if (isInside(mouseX, mouseY, leftX(), sliderY() - 8, sliderWidth(), 21)) {
            draggingScale = true;
            updateScale(mouseX);
            return true;
        }

        if (isInside(mouseX, mouseY, leftX(), presetY(), COLUMN_WIDTH, 25)) {
            cyclePosition();
            return true;
        }

        return false;
    }

    protected boolean isInside(
            double mouseX,
            double mouseY,
            int x,
            int y,
            int buttonWidth,
            int buttonHeight
    ) {
        return mouseX >= x
                && mouseX <= x + buttonWidth
                && mouseY >= y
                && mouseY <= y + buttonHeight;
    }

    protected void resetSettings() {
        module.setEnabled(false);

        if (element != null) {
            element.getConfig().reset();

            if (module instanceof CompassModule) {
                element.getConfig().setAnchor(HudAnchor.TOP_CENTER);
                element.getConfig().setOffsetX(0);
                element.getConfig().setOffsetY(8);
            }

            if (module instanceof StatusEffectsModule) {
                element.getConfig().setDisplayMode(
                        HudElementConfig.DisplayMode.SINGLE_LINE
                );
            }
        }

        if (module instanceof ClockModule clock) {
            clock.setShowRealTime(true);
            clock.setShowMinecraftTime(true);
            clock.setShowVillagerStatus(true);
            clock.setUse24HourTime(true);
        }

        if (module instanceof CoordinatesModule coordinates) {
            coordinates.resetOptions();
        }

        if (module instanceof FpsCounterModule fps) {
            fps.resetOptions();
        }

        if (module instanceof ZoomModule) {
            ZoomModule.resetOptions();
            waitingForZoomKey = false;
        }

        if (module instanceof AutoReconnectModule) {
            AutoReconnectModule.resetOptions();
        }

        resetModuleOptions();

        ClientConfig.save();
        draggingScale = false;
        draggingInitialZoom = false;
        draggingZoomSpeed = false;
        draggingReconnectDelay = false;
        draggingCinematicCamera = false;
    }

    protected void toggleDisplayMode() {
        if (element == null) return;

        element.getConfig().setDisplayMode(
                element.getConfig().isSingleLine()
                        ? HudElementConfig.DisplayMode.MULTI_LINE
                        : HudElementConfig.DisplayMode.SINGLE_LINE
        );

        ClientConfig.save();
    }

    protected void drawPanel(
            GuiGraphics graphics,
            int x,
            int y,
            int panelWidth,
            int panelHeight
    ) {
        graphics.fill(x, y, x + panelWidth, y + panelHeight, PANEL_COLORS[1]);
        graphics.renderOutline(x, y, panelWidth, panelHeight, PANEL_COLORS[2]);
    }

    protected void drawButton(
            GuiGraphics graphics,
            String label,
            int x,
            int y,
            int buttonWidth,
            int buttonHeight,
            boolean selected,
            boolean hovered
    ) {
        int background = selected ? 0xFF245B3B : 0xFF242A33;
        int border = selected ? 0xFF48D477 : 0xFF414955;

        if (hovered) {
            background = selected ? 0xFF306D49 : 0xFF303A47;
            border = selected ? 0xFF65E58D : 0xFF758397;
        }

        graphics.fill(x, y, x + buttonWidth, y + buttonHeight, background);
        graphics.renderOutline(x, y, buttonWidth, buttonHeight, border);

        graphics.drawCenteredString(
                font,
                label,
                x + buttonWidth / 2,
                y + (buttonHeight - 8) / 2,
                0xFFF5F7FA
        );
    }

    protected void drawResetButton(
            GuiGraphics graphics,
            int x,
            int y,
            int buttonWidth,
            int buttonHeight,
            boolean hovered
    ) {
        int background = hovered ? 0xFF9F3038 : 0xFF76262D;
        int border = hovered ? 0xFFFF737B : 0xFFB9434C;

        graphics.fill(x, y, x + buttonWidth, y + buttonHeight, background);
        graphics.renderOutline(x, y, buttonWidth, buttonHeight, border);

        graphics.drawCenteredString(
                font,
                "RESET SETTINGS",
                x + buttonWidth / 2,
                y + (buttonHeight - 8) / 2,
                0xFFFFFFFF
        );
    }

    protected void renderSwitch(
            GuiGraphics graphics,
            int x,
            int y,
            boolean enabled,
            String animationKey
    ) {
        float progress = animateToggle(animationKey, enabled ? 1.0f : 0.0f);
        int trackColor = blend(0xFF414956, 0xFF279B55, progress);

        graphics.fill(x, y, x + 48, y + 18, trackColor);

        int knobX = x + 3 + Math.round(progress * 30);
        graphics.fill(knobX, y + 3, knobX + 12, y + 15, 0xFFFFFFFF);

        graphics.drawCenteredString(
                font,
                enabled ? "ON" : "OFF",
                x + (enabled ? 9 : 35),
                y + 5,
                0xFFFFFFFF
        );
    }

    protected void renderToggle(
            GuiGraphics graphics,
            String label,
            int y,
            boolean enabled,
            String animationKey
    ) {
        SettingsOptionRenderer.renderBoolean(
                graphics,
                font,
                label,
                enabled,
                leftX(),
                y,
                currentMouseX,
                currentMouseY
        );
    }

    protected void renderSlider(
            GuiGraphics graphics,
            int x,
            int y,
            int sliderWidth,
            int value,
            int maximum
    ) {
        int safeMaximum = Math.max(1, maximum);
        int safeValue = Math.max(0, Math.min(value, safeMaximum));

        int trackStart = x + 5;
        int trackEnd = x + sliderWidth - 5;
        int trackWidth = trackEnd - trackStart;

        int knobX = trackStart
                + Math.round((safeValue / (float) safeMaximum) * trackWidth);

        graphics.fill(trackStart, y, trackEnd, y + 6, 0xFF303A47);
        graphics.fill(trackStart, y, knobX, y + 6, 0xFF279B55);
        graphics.fill(knobX - 5, y - 4, knobX + 5, y + 10, 0xFF414955);
        graphics.fill(knobX - 3, y - 2, knobX + 3, y + 8, 0xFFFFFFFF);
    }

    private void renderZoomSlider(
            GuiGraphics graphics,
            String label,
            String value,
            int y,
            float progress
    ) {
        graphics.drawString(font, label, leftX(), y - 22, 0xFF9DA7B5);

        graphics.drawString(
                font,
                value,
                leftX() + sliderWidth() - font.width(value),
                y - 22,
                0xFFE5EAF0
        );

        renderSlider(
                graphics,
                leftX(),
                y,
                sliderWidth(),
                Math.round(progress * 100),
                100
        );
    }

    private void renderZoomSettings(GuiGraphics graphics, int mouseX, int mouseY) {
        if (!(module instanceof ZoomModule)) return;

        float initialProgress =
                (ZoomModule.getInitialZoom() - MIN_ZOOM) / (MAX_ZOOM - MIN_ZOOM);

        float speedProgress =
                (ZoomModule.getZoomSpeed() - MIN_ZOOM_SPEED)
                        / (MAX_ZOOM_SPEED - MIN_ZOOM_SPEED);

        int cinematicCamera = ZoomModule.getCinematicCamera();

        renderZoomSlider(
                graphics,
                "INITIAL ZOOM",
                String.format(Locale.ROOT, "%.1fx", ZoomModule.getInitialZoom()),
                panelY() + 119,
                initialProgress
        );

        renderZoomSlider(
                graphics,
                "ZOOM SPEED",
                String.format(Locale.ROOT, "%.1f", ZoomModule.getZoomSpeed()),
                panelY() + 184,
                speedProgress
        );

        renderZoomSlider(
                graphics,
                "CINEMATIC CAMERA",
                cinematicCamera + "%",
                panelY() + 249,
                cinematicCamera / 200.0F
        );

        graphics.drawString(
                font,
                "0% = OFF  |  100% = Normal",
                leftX(),
                panelY() + 275,
                0xFF929DAA
        );

        boolean hovered = isInside(
                mouseX,
                mouseY,
                rightX(),
                optionsY(),
                COLUMN_WIDTH,
                30
        );

        String keyName = waitingForZoomKey
                ? "PRESS A KEY..."
                : getZoomKeyName();

        drawButton(
                graphics,
                "ZOOM KEY: " + keyName,
                rightX(),
                optionsY(),
                COLUMN_WIDTH,
                30,
                waitingForZoomKey,
                hovered
        );

        graphics.drawString(
                font,
                "Also available in Controls",
                rightX(),
                optionsY() + 39,
                0xFF929DAA
        );

        graphics.drawString(
                font,
                "Press ESC while rebinding to unbind",
                rightX(),
                optionsY() + 53,
                0xFF929DAA
        );
    }

    private void renderReconnectSettings(
            GuiGraphics graphics,
            int mouseX,
            int mouseY
    ) {
        if (!(module instanceof AutoReconnectModule)) return;

        int seconds = AutoReconnectModule.getReconnectDelaySeconds();
        String delayText = seconds + (seconds == 1 ? " second" : " seconds");

        graphics.drawString(
                font,
                "RECONNECT DELAY",
                leftX(),
                panelY() + 97,
                0xFF9DA7B5
        );

        graphics.drawString(
                font,
                delayText,
                leftX() + sliderWidth() - font.width(delayText),
                panelY() + 97,
                0xFFE5EAF0
        );

        renderSlider(
                graphics,
                leftX(),
                panelY() + 127,
                sliderWidth(),
                seconds - 1,
                59
        );

        graphics.drawString(
                font,
                "Minimum: 1 second",
                leftX(),
                panelY() + 148,
                0xFF929DAA
        );

        graphics.drawString(
                font,
                "Maximum: 60 seconds",
                leftX(),
                panelY() + 160,
                0xFF929DAA
        );

        graphics.drawString(
                font,
                "Reconnects to your previous server",
                rightX(),
                optionsY(),
                0xFF929DAA
        );

        graphics.drawString(
                font,
                "when a disconnect occurs.",
                rightX(),
                optionsY() + 13,
                0xFF929DAA
        );

        graphics.drawString(
                font,
                "Requires Auto Reconnect to be ON.",
                rightX(),
                optionsY() + 39,
                0xFF929DAA
        );
    }

    private String getZoomKeyName() {
        KeyMapping key = ZoomModule.getZoomKey();

        if (key == null || key.isUnbound()) {
            return "UNBOUND";
        }

        return key.getTranslatedKeyMessage().getString();
    }

    private boolean handleZoomClick(double mouseX, double mouseY) {
        if (!(module instanceof ZoomModule)) return false;

        int initialY = panelY() + 119;
        int speedY = panelY() + 184;
        int cinematicY = panelY() + 249;

        if (isInside(mouseX, mouseY, leftX(), initialY - 8, sliderWidth(), 21)) {
            draggingInitialZoom = true;
            updateInitialZoom(mouseX);
            return true;
        }

        if (isInside(mouseX, mouseY, leftX(), speedY - 8, sliderWidth(), 21)) {
            draggingZoomSpeed = true;
            updateZoomSpeed(mouseX);
            return true;
        }

        if (isInside(mouseX, mouseY, leftX(), cinematicY - 8, sliderWidth(), 21)) {
            draggingCinematicCamera = true;
            updateCinematicCamera(mouseX);
            return true;
        }

        return false;
    }

    private boolean handleReconnectClick(double mouseX, double mouseY) {
        if (!(module instanceof AutoReconnectModule)) return false;

        if (isInside(
                mouseX,
                mouseY,
                leftX(),
                panelY() + 119,
                sliderWidth(),
                21
        )) {
            draggingReconnectDelay = true;
            updateReconnectDelay(mouseX);
            return true;
        }

        return false;
    }

    protected void renderPositionPresets(
            GuiGraphics graphics,
            int mouseX,
            int mouseY
    ) {
        int x = leftX();
        int y = presetY();

        graphics.drawString(font, "PRESET POSITION", x, y - 17, 0xFF9DA7B5);

        boolean hovered = isInside(mouseX, mouseY, x, y, COLUMN_WIDTH, 25);

        drawButton(
                graphics,
                POSITION_NAMES[getSelectedPosition()],
                x,
                y,
                COLUMN_WIDTH,
                25,
                false,
                hovered
        );
    }

    protected void renderPreview(
            GuiGraphics graphics,
            int mouseX,
            int mouseY
    ) {
        int previewX = rightX();
        int previewY = previewY();
        int previewWidth = COLUMN_WIDTH;
        int previewHeight = previewHeight();

        graphics.drawString(font, "HUD PREVIEW", previewX, previewY - 15, 0xFF9DA7B5);
        drawPanel(graphics, previewX, previewY, previewWidth, previewHeight);

        if (element == null) {
            graphics.drawCenteredString(
                    font,
                    "No HUD element",
                    previewX + previewWidth / 2,
                    previewY + previewHeight / 2,
                    0xFF929DAA
            );
            return;
        }

        int originalWidth = element.getWidth();
        int originalHeight = element.getHeight();

        if (originalWidth <= 0 || originalHeight <= 0) return;

        float scale = element.getConfig().getScale();

        float fitScale = Math.min(
                (float) (previewWidth - 20) / originalWidth,
                (float) (previewHeight - 20) / originalHeight
        );

        float displayScale = Math.min(scale, fitScale);

        int displayWidth = Math.round(originalWidth * displayScale);
        int displayHeight = Math.round(originalHeight * displayScale);

        int displayX = previewX + (previewWidth - displayWidth) / 2;
        int displayY = previewY + (previewHeight - displayHeight) / 2;

        graphics.pose().pushMatrix();
        graphics.pose().translate(displayX, displayY);
        graphics.pose().scale(displayScale, displayScale);

        if (element.getConfig().hasBackground()) {
            graphics.fill(-2, -2, originalWidth + 2, originalHeight + 2, 0x80000000);
        }

        element.renderPreview(graphics);
        graphics.pose().popMatrix();
    }

    protected void renderSizeSlider(GuiGraphics graphics) {
        float scale = element.getConfig().getScale();
        int percentage = Math.round(scale * 100);

        graphics.drawString(font, "SIZE", leftX(), sliderY() - 20, 0xFF9DA7B5);
        graphics.drawString(
                font,
                percentage + "%",
                leftX() + sliderWidth() - 35,
                sliderY() - 20,
                0xFFE5EAF0
        );

        renderSlider(
                graphics,
                leftX(),
                sliderY(),
                sliderWidth(),
                Math.round((scale - 0.5f) * 100),
                250
        );
    }

    protected void renderOptionsButton(
            GuiGraphics graphics,
            int mouseX,
            int mouseY
    ) {
        boolean hovered = isInside(
                mouseX,
                mouseY,
                rightX(),
                optionsY(),
                COLUMN_WIDTH,
                27
        );

        drawButton(
                graphics,
                getOptionsLabel(),
                rightX(),
                optionsY(),
                COLUMN_WIDTH,
                27,
                false,
                hovered
        );
    }

    private String getOptionsLabel() {
        if (module instanceof ClockModule) return "CLOCK OPTIONS";
        if (module instanceof CoordinatesModule) return "COORDINATE OPTIONS";
        if (module instanceof FpsCounterModule) return "FPS OPTIONS";
        return "OPTIONS";
    }

    protected void renderConfigureButton(
            GuiGraphics graphics,
            int mouseX,
            int mouseY
    ) {
        if (element == null) {
            return;
        }

        int x = panelX() + PANEL_WIDTH - 126;
        int y = panelY() + 9;

        boolean hovered = isInside(mouseX, mouseY, x, y, 116, 22);

        drawButton(
                graphics,
                "EDIT HUD LAYOUT",
                x,
                y,
                116,
                22,
                false,
                hovered
        );
    }

    protected void renderModuleToggle(
            GuiGraphics graphics,
            int mouseX,
            int mouseY
    ) {
        graphics.drawString(font, "MODULE", leftX(), panelY() + 53, 0xFF9DA7B5);

        boolean hovered = isInside(
                mouseX,
                mouseY,
                leftX(),
                panelY() + 45,
                COLUMN_WIDTH,
                27
        );

        if (hovered) {
            graphics.fill(
                    leftX() - 5,
                    panelY() + 43,
                    leftX() + COLUMN_WIDTH + 5,
                    panelY() + 74,
                    0x332F3945
            );
        }

        renderSwitch(
                graphics,
                controlX(),
                panelY() + 48,
                module.isEnabled(),
                "module"
        );
    }

    protected void renderHudControls(
            GuiGraphics graphics,
            int mouseX,
            int mouseY
    ) {
        currentMouseX = mouseX;
        currentMouseY = mouseY;

        if (module instanceof ZoomModule) {
            renderZoomSettings(graphics, mouseX, mouseY);
            return;
        }

        if (module instanceof AutoReconnectModule) {
            renderReconnectSettings(graphics, mouseX, mouseY);
            return;
        }

        if (element == null) {
            graphics.drawString(
                    font,
                    "NO CONFIGURABLE HUD ELEMENT",
                    rightX(),
                    panelY() + 55,
                    0xFF929DAA
            );
            return;
        }

        renderSizeSlider(graphics);

        renderToggle(
                graphics,
                "Single Line",
                displayModeY(),
                element.getConfig().isSingleLine(),
                "display_mode"
        );

        renderToggle(
                graphics,
                "Background",
                backgroundY(),
                element.getConfig().hasBackground(),
                "background"
        );

        renderPositionPresets(graphics, mouseX, mouseY);
    }

    protected void renderHeader(
            GuiGraphics graphics,
            int mouseX,
            int mouseY
    ) {
        int x = panelX();
        int y = panelY();

        graphics.fill(x + 1, y + 1, x + PANEL_WIDTH - 1, y + 39, 0xFF1D222A);
        graphics.fill(x + 1, y + 39, x + PANEL_WIDTH - 1, y + 40, 0xFF303741);

        graphics.pose().pushMatrix();
        graphics.pose().translate(x + 20, y + 9);
        graphics.pose().scale(1.5f, 1.5f);
        graphics.renderItem(new ItemStack(getModuleItem()), 0, 0);
        graphics.pose().popMatrix();

        int titleAreaX = x + 52;
        int titleAreaWidth = PANEL_WIDTH - 68;
        int titleCenter = titleAreaX + titleAreaWidth / 2;

        graphics.drawCenteredString(font, module.getName(), titleCenter, y + 12, 0xFFF5F7FA);
        graphics.drawCenteredString(font, "MODULE SETTINGS", titleCenter, y + 24, 0xFF929DAA);

        renderConfigureButton(graphics, mouseX, mouseY);
    }

    protected void renderFooter(
            GuiGraphics graphics,
            int mouseX,
            int mouseY
    ) {
        int buttonY = panelY() + PANEL_HEIGHT - 38;

        boolean resetHovered = isInside(
                mouseX,
                mouseY,
                leftX(),
                buttonY,
                COLUMN_WIDTH,
                25
        );

        boolean backHovered = isInside(
                mouseX,
                mouseY,
                rightX(),
                buttonY,
                COLUMN_WIDTH,
                25
        );

        drawResetButton(graphics, leftX(), buttonY, COLUMN_WIDTH, 25, resetHovered);

        drawButton(
                graphics,
                "BACK",
                rightX(),
                buttonY,
                COLUMN_WIDTH,
                25,
                false,
                backHovered
        );
    }

    protected int getSelectedPosition() {
        if (element == null) return 0;

        for (int i = 0; i < POSITIONS.length; i++) {
            if (element.getConfig().getAnchor() == POSITIONS[i]) {
                return i;
            }
        }

        return 0;
    }

    protected void selectPosition(int index) {
        if (element == null || index < 0 || index >= POSITIONS.length) return;

        HudAnchor anchor = POSITIONS[index];
        element.getConfig().setAnchor(anchor);

        boolean centeredX = anchor == HudAnchor.TOP_CENTER;

        element.getConfig().setOffsetX(centeredX ? 0 : PRESET_OFFSET);
        element.getConfig().setOffsetY(PRESET_OFFSET);

        resolveElementPosition();

        ClientConfig.save();
    }

    protected void cyclePosition() {
        if (element == null) return;
        selectPosition((getSelectedPosition() + 1) % POSITIONS.length);
    }

    @Override
    public void render(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float delta
    ) {
        graphics.fill(0, 0, width, height, 0x66080B10);

        int left = panelX();
        int top = panelY();

        graphics.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xFF454B56);
        graphics.fill(
                left + 1,
                top + 1,
                left + PANEL_WIDTH - 1,
                top + PANEL_HEIGHT - 1,
                PANEL_COLORS[0]
        );

        renderHeader(graphics, mouseX, mouseY);
        renderModuleToggle(graphics, mouseX, mouseY);
        renderHudControls(graphics, mouseX, mouseY);
        renderModuleOptions(graphics, mouseX, mouseY);
        renderPreview(graphics, mouseX, mouseY);
        renderFooter(graphics, mouseX, mouseY);

        if (waitingForZoomKey) {
            graphics.drawCenteredString(
                    font,
                    "Press a key to assign Zoom. ESC to unbind.",
                    width / 2,
                    panelY() + PANEL_HEIGHT + 8,
                    0xFFFFFFFF
            );
        }

        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (waitingForZoomKey && module instanceof ZoomModule) {
            KeyMapping zoomKey = ZoomModule.getZoomKey();

            if (zoomKey != null) {
                InputConstants.Key newKey = event.key() == GLFW.GLFW_KEY_ESCAPE
                        ? InputConstants.UNKNOWN
                        : InputConstants.getKey(event);

                zoomKey.setKey(newKey);
                KeyMapping.resetMapping();

                waitingForZoomKey = false;
                ClientConfig.save();
            }

            return true;
        }

        return super.keyPressed(event);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubleClick) {
        if (click.button() != 0) {
            return super.mouseClicked(click, doubleClick);
        }

        double mouseX = click.x();
        double mouseY = click.y();

        int top = panelY();
        int buttonY = top + PANEL_HEIGHT - 38;

        int configureX = panelX() + PANEL_WIDTH - 126;
        int configureButtonY = panelY() + 9;

        if (element != null && isInside(
                mouseX,
                mouseY,
                configureX,
                configureButtonY,
                116,
                22
        )) {
            minecraft.setScreen(new HudEditorScreen());
            return true;
        }

        if (isInside(mouseX, mouseY, leftX(), top + 43, COLUMN_WIDTH, 31)) {
            module.toggle();

            if (module.isEnabled()) {
                resolveElementPosition();
            }

            ClientConfig.save();
            return true;
        }

        if (handleModuleSpecificClick(mouseX, mouseY)) {
            return true;
        }

        if (handleZoomClick(mouseX, mouseY)) {
            return true;
        }

        if (handleReconnectClick(mouseX, mouseY)) {
            return true;
        }

        if (handleHudControlClick(mouseX, mouseY)) {
            return true;
        }

        if (isInside(mouseX, mouseY, leftX(), buttonY, COLUMN_WIDTH, 25)) {
            resetSettings();
            return true;
        }

        if (isInside(mouseX, mouseY, rightX(), buttonY, COLUMN_WIDTH, 25)) {
            ClientConfig.save();
            minecraft.setScreen(parent);
            return true;
        }

        return super.mouseClicked(click, doubleClick);
    }

    @Override
    public boolean mouseDragged(
            MouseButtonEvent click,
            double dragX,
            double dragY
    ) {
        if (draggingScale) {
            updateScale(click.x());
            return true;
        }

        if (draggingInitialZoom) {
            updateInitialZoom(click.x());
            return true;
        }

        if (draggingZoomSpeed) {
            updateZoomSpeed(click.x());
            return true;
        }

        if (draggingReconnectDelay) {
            updateReconnectDelay(click.x());
            return true;
        }

        if (draggingCinematicCamera) {
            updateCinematicCamera(click.x());
            return true;
        }

        return super.mouseDragged(click, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent click) {
        if (click.button() == 0) {
            if (draggingScale
                    || draggingInitialZoom
                    || draggingZoomSpeed
                    || draggingReconnectDelay
                    || draggingCinematicCamera) {
                ClientConfig.save();
            }

            draggingScale = false;
            draggingInitialZoom = false;
            draggingZoomSpeed = false;
            draggingReconnectDelay = false;
            draggingCinematicCamera = false;
        }

        return super.mouseReleased(click);
    }

    @Override
    public void onClose() {
        waitingForZoomKey = false;
        ClientConfig.save();
        minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
